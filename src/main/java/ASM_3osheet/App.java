// SPDX-License-Identifier: (GPL-3.0-only WITH LicenseRef-Compiler-Runtime-Exception) OR LicenseRef-Commercial
package ASM_3osheet;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

import ASM_3osheet.ANTRL.Instruction.Literals;
import ASM_3osheet.ANTRL.PathVariable.CustomPathListener;
import ASM_3osheet.ANTRL.PathVariable.PathItem;
import ASM_3osheet.ANTRL.Visitor.ParseInfo;
import ASM_3osheet.CPU.BinaryRegion;
import ASM_3osheet.Compile.CompileException;
import ASM_3osheet.Compile.CompileStates;
import ASM_3osheet.Compile.DecodeInstruction;
import ASM_3osheet.Compile.IntArrayToHexFile;
import ASM_3osheet.Compile.Pipeline;
import ASM_3osheet.Compile.WiaImage;
import ASM_3osheet.ISA.REGISTER;
import ASM_3osheet.Memory.AddressManager;
import ASM_3osheet.Memory.PathResolver;
import ASM_3osheet.TypeVariable.Symbol;
import ASM_3osheet.TypeVariable.SymbolTable;

/**
 * Command-line entry point of the WIA32 assembler.
 *
 * <pre>
 * java -jar asm-compiler.jar &lt;source.asm&gt; &lt;output_dir&gt; [image_name]
 * </pre>
 */
public class App {

    static final String DEFAULT_IMAGE_NAME = "output.wia";

    static final String USAGE =
        "WIA32 assembler\n"
      + "\n"
      + "Usage:\n"
      + "  java -jar asm-compiler.jar <source.asm> <output_dir> [image_name]\n"
      + "\n"
      + "Arguments:\n"
      + "  source.asm   assembly source file\n"
      + "  output_dir   directory for the results (created if it does not exist)\n"
      + "  image_name   name of the image file (default: " + DEFAULT_IMAGE_NAME + ")\n"
      + "\n"
      + "Output files:\n"
      + "  <output_dir>/<image_name>            firmware image (WIA container)\n"
      + "  <output_dir>/<image_name>_dump.txt   disassembly + symbol table\n";

    public static void main(String[] args) {
        int exitCode = run(args);
        if (exitCode != 0) {
            System.exit(exitCode);
        }
    }

    /**
     * Runs the compiler.
     *
     * @return the process exit code: 0 - success, 1 - compilation or I/O error, 2 - bad usage
     */
    public static int run(String[] args) {

        if (args.length == 1 && (args[0].equals("-h") || args[0].equals("--help"))) {
            System.out.println(USAGE);
            return 0;
        }
        if (args.length < 2) {
            System.err.println(USAGE);
            return 2;
        }

        Path sourcePath = Paths.get(args[0]);
        Path outputDir  = Paths.get(args[1]);
        String imageName = (args.length >= 3) ? args[2] : DEFAULT_IMAGE_NAME;

        try {
            String rawContent = new String(Files.readAllBytes(sourcePath), StandardCharsets.UTF_8);

            Pipeline pip = new Pipeline(null, rawContent);
            pip.Preproc();
            pip.AST_Walking();
            pip.Optimisation();
            BinaryRegion instrregion = pip.ProgramAllocate(0);
            BinaryRegion constregion = pip.DataConstantInit(0);
            BinaryRegion dataregion = pip.DataAllocate(constregion.EndAddress());
            pip.RebuildData();
            pip.BinaryOBJ(outputDir.toString());

            Files.createDirectories(outputDir);
            Path imagePath = outputDir.resolve(imageName);

            int roEnd      = instrregion.EndAddress();
            int dataSize   = constregion.EndAddress();
            int ramNeed    = dataregion.EndAddress();
            int fullbinary = roEnd + ramNeed;

            byte[] result = new byte[roEnd + dataSize];
            System.arraycopy(pip.instructionmemory, 0, result, 0, roEnd);
            System.arraycopy(pip.datamemory, 0, result, roEnd, dataSize);

            Files.deleteIfExists(imagePath);
            WiaImage.write(imagePath, result, roEnd, ramNeed);

            System.out.println("\n Image written: " + imagePath
                    + " (" + Files.size(imagePath) + " bytes, \n binary "
                    + fullbinary + " bytes, ro_end=0x"
                    + Integer.toHexString(roEnd)
                    + ", \n ram_need=0x"
                    + Integer.toHexString(ramNeed) + ")");

            DebugBuild debugmap = DecodeBinary(pip, fullbinary);

            IntArrayToHexFile.setFileCode(
                outputDir.resolve(imageName + "_dump.txt").toString(),
                debugmap.Text
            );
            return 0;

        } catch (CompileException e) {
            System.err.println("\n Compilation error: " + e.getMessage());
            return 1;
        } catch (IOException e) {
            System.err.println("\n I/O error: " + e);
            return 1;
        } catch (Exception e) {
            System.err.println("\n Unexpected error:");
            e.printStackTrace();
            return 1;
        }
    }

    private static DebugBuild DecodeBinary(Pipeline pip, int sizeprogram) {

        DebugBuild debugmap = new DebugBuild(sizeprogram);

        for (String used : new ArrayList<>(pip.getSymbolTable().getUseData())) {
            addUsedSymbol(debugmap, pip, used);
        }

        for (int i = 0; i < pip.instructionmemory.length; i += 4) {
            int ds = ((pip.instructionmemory[i]     & 0xFF) << 24) |
                     ((pip.instructionmemory[i + 1] & 0xFF) << 16) |
                     ((pip.instructionmemory[i + 2] & 0xFF) <<  8) |
                     ((pip.instructionmemory[i + 3] & 0xFF));

            String instructionText = String.format("%d] %s", i, DecodeInstruction.Decode(ds));
            String rawBits = String.format("%32s", Integer.toBinaryString(ds)).replace(' ', '0');

            String formattedBits = String.format("%s %s %s %s",
                rawBits.substring(0, 8),
                rawBits.substring(8, 16),
                rawBits.substring(16, 24),
                rawBits.substring(24, 32)
            );

            String fullDescription = String.format("%-45s | %s", instructionText, formattedBits);
            debugmap.instructions.add(debugmap.new Symbol(i, fullDescription, "CODE", 4));
        }

        debugmap.getText();
        return debugmap;
    }

private static void addUsedSymbol(DebugBuild debugmap, Pipeline pip, String rawPath) {
    if (rawPath == null || rawPath.isEmpty()) return;

    try {
        SymbolTable st = pip.getSymbolTable();
        if (REGISTER.get(rawPath) >= 0) return;

        // 1. XML for the debugger: the exact access with its indices (rk.cells[2].pos.y, __ALIGN__ModbusRegister[6]).
        //    The address and the size come from the same PathResolver as the code of the instruction, so they cannot differ.
        PathResolver.Result acc = PathResolver.resolve(st, "", rawPath);
        if (acc.rootVar == null) return;
        int exactAddress = acc.address();
        Symbol rawCur = acc.rootVar;
        int watchSize = acc.size;

        boolean existsWatch = false;
        for (DebugBuild.Symbol e : debugmap.watchSymbols) {
            if (e.Address == exactAddress && rawPath.equals(e.complexid)) {
                existsWatch = true;
                break;
            }
        }
        if (!existsWatch) {

            DebugBuild.Symbol watchSym = debugmap.new Symbol(exactAddress, rawPath, acc.leafType, watchSize);
            fillSymbolValue(watchSym, exactAddress, pip.datamemory);
            debugmap.watchSymbols.add(watchSym);
        }

        // 2. The map of the objects: the whole array that the access belongs to (no indices): tbl[3] -> tbl, rk.cells[2].pos.y -> rk.cells
        int bracket = rawPath.indexOf('[');
        String basePath = bracket < 0 ? rawPath : rawPath.substring(0, bracket);
        if (basePath.isEmpty()) return;

        PathResolver.Result base = PathResolver.resolve(st, "", basePath);
        if (base.rootVar == null) return;
        int baseAddress = base.address();
        int baseSize = base.size;

        for (DebugBuild.Symbol e : debugmap.symbols) {
            if (e.Address == baseAddress && basePath.equals(e.complexid)) return;
        }
        DebugBuild.Symbol tableSym = debugmap.new Symbol(baseAddress, basePath, base.leafType, baseSize);
        fillSymbolValue(tableSym, baseAddress, pip.datamemory);
        debugmap.symbols.add(tableSym);

    } catch (CompileException ex) {
        System.err.println("Debug symbol skipped: " + rawPath + " (" + ex.getMessage() + ")");
    }
}

private static void fillSymbolValue(DebugBuild.Symbol dbs, int address, byte[] datamemory) {
    for (int b = 0; b < Math.min(dbs.size, dbs.Value.length); b++) {
        if (address + b < datamemory.length) {
            dbs.Value[b] = datamemory[address + b];
        }
    }
}

    /**
     * Developer helper: generates the C/Java instruction-table snippets (opcode constants,
     * handler prototypes and dispatch-table assignments) from the lexer's instruction names.
     * Used when keeping the VM core in sync with the instruction set.
     */
    public static String CGenerate() {

        String[] ft = Literals.ruleNames;
        List<String> instr = new ArrayList<>();
        boolean start = false;
        String strres = "";
        for (String string : ft) {
            if (string.equals("NOP")) {
                start = true;
            }
            if (start) {
                instr.add(string);
            }
            if (string.equals("EXTFN")) {
                start = false;
                instr.add(string);
            }
        }

        for (int i = 0; i < instr.size(); i++) {
            String d = instr.get(i);
            strres += "public static final int " + d + "=" + i + ";\n";
        }

        for (int i = 0; i < instr.size(); i++) {
            String d = instr.get(i);
            strres += "#define " + d + "_ " + i + "\n";
        }

        for (int i = 0; i < instr.size(); i++) {
            String d = instr.get(i);
            strres += "void " + d + "(void);\n";
        }

        for (int i = 0; i < instr.size(); i++) {
            String d = instr.get(i);
            strres += "cpu.instruction[" + d + "_]=(void*)" + d + ";\n";
        }

        return strres;
    }
}
