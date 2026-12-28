# WIA32 Assembler

Assembler for the WIA32 virtual machine. It turns an `.asm` source file into a `.wia` firmware image and a `.txt` disassembly listing with a symbol map.

## Build

Requires JDK 17 or newer. The build script downloads ANTLR from Maven Central on the first run.

    ./build.sh          # Linux, macOS (needs curl)
    .\build.ps1         # Windows PowerShell

Add `test` to also run the tests.

## Usage

    java -jar dist/asm-compiler.jar <source.asm> <output_dir> [image_name]

Keep the `lib` folder next to `dist`: the jar loads the ANTLR runtime from it.

Example:

    java -jar dist/asm-compiler.jar examples/negative_immediates.asm out demo.wia

This produces `demo.wia` (binary firmware image) and `demo.txt` (instruction listing, memory layout, and XML symbol table) in the output directory.

## VS Code highlighting

The `my-language` folder is a small VS Code extension. Copy it into your VS Code extensions folder.

## License

WIA32 Assembler is dual-licensed:

1. **Open Source — GNU General Public License v3.0 (GPLv3)** with the **WIA32 Output Exception**. See [LICENSE](LICENSE) and [RUNTIME-EXCEPTION.md](RUNTIME-EXCEPTION.md).
   - **Generated Output (`.wia` and `.txt`):** Firmware images (`.wia`), symbol maps, and listings (`.txt`) produced by this assembler are **not** covered by the GPLv3. You may freely use, embed, and distribute generated outputs in commercial and closed-source devices under any terms.
   - **Assembler Source Code:** Any modifications to `wia32-asm` or software that embeds/links it must be distributed under the GNU GPLv3.

2. **Commercial License:** Available for organizations that wish to embed `wia32-asm` into proprietary IDEs/toolchains or distribute closed-source modifications without GPLv3 copyleft obligations. See [COMMERCIAL.md](COMMERCIAL.md) or contact `wia32plc@gmail.com` for details.
