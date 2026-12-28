// SPDX-License-Identifier: (GPL-3.0-only WITH LicenseRef-Compiler-Runtime-Exception) OR LicenseRef-Commercial
package ASM_3osheet;

import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.EOFException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;

import ASM_3osheet.Compile.DecodeInstruction;

/**
 * Disassembler helper process for IDE integration.
 *
 * Protocol (stdin/stdout):
 * <ol>
 *   <li>The daemon prints {@code READY} when it is ready to accept input.</li>
 *   <li>The client sends 32-bit instruction words (4 bytes each, big-endian).</li>
 *   <li>For every word the daemon prints one line: the decoded instruction,
 *       or {@code ERR: <message>} if the word cannot be decoded.</li>
 *   <li>The daemon exits when stdin is closed.</li>
 * </ol>
 *
 * Run it with: {@code java -cp asm-compiler.jar ASM_3osheet.DisasmDaemon}
 */
public class DisasmDaemon {

    public static void main(String[] args) {
        new DisasmDaemon().run();
    }

    private final DataInputStream in;
    private final PrintWriter out;

    public DisasmDaemon() {
        this.in = new DataInputStream(new BufferedInputStream(System.in));
        this.out = new PrintWriter(System.out, true, StandardCharsets.UTF_8);
    }

    public void run() {
        // Tell the client that the process is up and ready to receive bytes
        out.println("READY");

        try {
            while (true) {
                // Blocking read of exactly 4 bytes (a 32-bit big-endian int)
                int instructionWord = in.readInt();

                try {
                    String decoded = DecodeInstruction.Decode(instructionWord);
                    out.println(decoded);
                } catch (Exception e) {
                    out.println("ERR: " + e.getMessage());
                }
            }
        } catch (EOFException e) {
            // Normal shutdown: the client closed the input stream (stdin) or exited
        } catch (Exception e) {
            System.err.println("DisasmDaemon I/O error: " + e.getMessage());
        }
    }
}
