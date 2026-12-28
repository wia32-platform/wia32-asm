// SPDX-License-Identifier: (GPL-3.0-only WITH LicenseRef-Compiler-Runtime-Exception) OR LicenseRef-Commercial
package ASM_3osheet.Compile;

import java.io.BufferedWriter;
import java.io.DataOutputStream;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.concurrent.TimeUnit;

public class IntArrayToHexFile {

    public static void setFile(int[] data) {
        String filename = "output.hex";

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filename))) {
            for (int value : data) {
                String hexValue = Integer.toHexString(value);
                writer.write(hexValue);
                writer.newLine();
            }
            System.out.println("Success: " + filename);
        } catch (IOException e) {
            System.err.println("Error: " + e.getMessage());
        }
    }

    public static void writeIntArrayAsBytes(int[] intArray, String filePath) {
        try (DataOutputStream dos = new DataOutputStream(new FileOutputStream(filePath))) {
            for (int value : intArray) {
                dos.writeInt(value);
            }
            System.out.println("Integer array successfully written to " + filePath);
        } catch (IOException e) {
            System.err.println("Error writing integer array to file: " + e.getMessage());
        }
    }

public static void writeByteArray(byte[] byteArray, String filePath) {
    try {

        Files.deleteIfExists(Paths.get(filePath));

        TimeUnit.MILLISECONDS.sleep(50);

        try (FileOutputStream fos = new FileOutputStream(filePath)) {
            fos.write(byteArray);
            System.out.println("Byte array successfully written to " + filePath);
        }
    } catch (IOException | InterruptedException e) {
        System.err.println("Error writing byte array to file: " + e.getMessage());
        if (e instanceof InterruptedException) {
            Thread.currentThread().interrupt();
        }
    }
}

    public static boolean isFileWritable(String filePath) {
        try {
            Files.createDirectories(Paths.get(filePath).getParent());
            return true;
        } catch (IOException e) {
            System.err.println("Cannot create directories for file: " + e.getMessage());
            return false;
        }
    }

public static void setFileCode(String filename, String data) throws InterruptedException {
        try {

            Files.deleteIfExists(Paths.get(filename));

             TimeUnit.MILLISECONDS.sleep(50);

            try (BufferedWriter writer = new BufferedWriter(new FileWriter(filename))) {
                writer.write(data);
                System.out.println("Success: " + filename);
            }
        } catch (IOException e) {
            System.err.println("Error: " + e.getMessage());
        }
    }
}
