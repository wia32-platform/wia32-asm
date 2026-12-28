// SPDX-License-Identifier: (GPL-3.0-only WITH LicenseRef-Compiler-Runtime-Exception) OR LicenseRef-Commercial
package ASM_3osheet.Compile;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.zip.CRC32;

/**
 * WIA32 firmware file: metadata + binary image in a single container.
 *
 *
 * File layout (all multi-byte fields are little-endian):
 *
 *   offset size    field
 *   0      4       magic        "WIAI"
 *   4      2       version      = 1
 *   6      2       header_size  = 32 (the image starts at this offset)
 *   8      4       image_size   image size in bytes
 *   12     4       ro_end       end of the read-only area (Flash), a multiple of 4
 *   16     4       ram_need     required size of the virtual RAM
 *   20     4       image_crc32  CRC-32 (IEEE) of the image bytes
 *   24     4       flags        reserved, = 0
 *   28     4       header_crc32 CRC-32 of the header bytes [0..27]
 *   32     N       image        the binary image
 *
 * The same format is read by the IDE (org.wia32ide.LinkUtil.WiaImage). If you change
 * the format, change both copies and bump the version.
 */
public final class WiaImage {

    public static final byte[] MAGIC = { 'W', 'I', 'A', 'I' };
    public static final int VERSION = 1;
    public static final int HEADER_SIZE = 32;

    private WiaImage() {
    }

    /** Builds the file contents: header + image. */
    public static byte[] build(byte[] image, int roEnd, int ramNeed) {
        validate(image == null ? 0 : image.length, roEnd, ramNeed);

        ByteBuffer b = ByteBuffer.allocate(HEADER_SIZE + image.length).order(ByteOrder.LITTLE_ENDIAN);
        b.put(MAGIC);
        b.putShort((short) VERSION);
        b.putShort((short) HEADER_SIZE);
        b.putInt(image.length);
        b.putInt(roEnd);
        b.putInt(ramNeed);
        b.putInt((int) crc32(image, 0, image.length));
        b.putInt(0);                                         // flags
        b.putInt((int) crc32(b.array(), 0, HEADER_SIZE - 4)); // header_crc32
        b.put(image);
        return b.array();
    }

    public static void write(Path file, byte[] image, int roEnd, int ramNeed) throws IOException {
        Files.write(file, build(image, roEnd, ramNeed));
    }

    /** A parsed file. */
    public static final class Parsed {
        public final byte[] image;
        public final int roEnd;
        public final int ramNeed;

        Parsed(byte[] image, int roEnd, int ramNeed) {
            this.image = image;
            this.roEnd = roEnd;
            this.ramNeed = ramNeed;
        }
    }

    /** True if the data starts with the container signature. */
    public static boolean isContainer(byte[] data) {
        if (data == null || data.length < MAGIC.length) {
            return false;
        }
        for (int i = 0; i < MAGIC.length; i++) {
            if (data[i] != MAGIC[i]) {
                return false;
            }
        }
        return true;
    }

    /** Parses and fully validates a file. Throws IllegalArgumentException describing the problem. */
    public static Parsed parse(byte[] data) {
        if (!isContainer(data)) {
            throw new IllegalArgumentException("not a WIA image (bad magic)");
        }
        if (data.length < HEADER_SIZE) {
            throw new IllegalArgumentException("truncated header: " + data.length + " bytes");
        }
        ByteBuffer b = ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN);
        b.position(4);
        int version = b.getShort() & 0xFFFF;
        int headerSize = b.getShort() & 0xFFFF;
        long imageSize = b.getInt() & 0xFFFFFFFFL;
        int roEnd = b.getInt();
        int ramNeed = b.getInt();
        long imageCrc = b.getInt() & 0xFFFFFFFFL;
        b.getInt();                                           // flags
        long headerCrc = b.getInt() & 0xFFFFFFFFL;

        if (version != VERSION) {
            throw new IllegalArgumentException("unsupported image version " + version
                    + " (this tool understands " + VERSION + ")");
        }
        if (headerSize < HEADER_SIZE || headerSize > data.length) {
            throw new IllegalArgumentException("bad header size: " + headerSize);
        }
        if (crc32(data, 0, HEADER_SIZE - 4) != headerCrc) {
            throw new IllegalArgumentException("header CRC mismatch");
        }
        if (imageSize != (long) data.length - headerSize) {
            throw new IllegalArgumentException("image size in header is " + imageSize
                    + ", file holds " + (data.length - headerSize));
        }
        validate((int) imageSize, roEnd, ramNeed);
        if (crc32(data, headerSize, (int) imageSize) != imageCrc) {
            throw new IllegalArgumentException("image CRC mismatch (file is corrupted)");
        }

        byte[] image = new byte[(int) imageSize];
        System.arraycopy(data, headerSize, image, 0, image.length);
        return new Parsed(image, roEnd, ramNeed);
    }

    public static Parsed read(Path file) throws IOException {
        return parse(Files.readAllBytes(file));
    }

    private static void validate(int imageSize, int roEnd, int ramNeed) {
        if (imageSize <= 0 || roEnd <= 0 || (roEnd & 3) != 0 || roEnd > imageSize || ramNeed < 0) {
            throw new IllegalArgumentException("invalid image metadata: size=" + imageSize
                    + ", ro_end=" + roEnd + ", ram_need=" + ramNeed
                    + " (ro_end must be >0, 4-byte aligned, <= size; ram_need >= 0)");
        }
    }

    private static long crc32(byte[] data, int off, int len) {
        CRC32 c = new CRC32();
        c.update(data, off, len);
        return c.getValue();
    }
}
