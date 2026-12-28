// SPDX-License-Identifier: (GPL-3.0-only WITH LicenseRef-Compiler-Runtime-Exception) OR LicenseRef-Commercial
package ASM_3osheet;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class DebugBuild {

    public int sizeprogram;

    public List<Symbol> instructions;
    public List<Symbol> symbols;
    public List<Symbol> watchSymbols;

    public String Text;

    public static final String XML_BEGIN_MARKER =
            "#####XML_SYMBOLS_BEGIN#####";

    public static final String XML_END_MARKER =
            "#####XML_SYMBOLS_END#####";

    public class Symbol {

        public int Address;
        public String complexid;
        public String Type;
        public int size;

        public byte[] Value;

        public Symbol(int Address,
                      String complexid,
                      String Type,
                      int size) {

            this.Address = Address;
            this.complexid = complexid;
            this.Type = Type;
            this.size = size;
            this.Value = new byte[Math.max(8, size)];
        }

        public String getValueAsHex() {

            if (size <= 0)
                return "";

            StringBuilder sb = new StringBuilder();

            for (int i = 0;
                 i < Math.min(size, Value.length);
                 i++) {

                sb.append(String.format(
                        Locale.ROOT,
                        "%02X ",
                        Value[i] & 0xFF));
            }

            return sb.toString().trim();
        }
    }

    public DebugBuild(int sizeprogram) {

        this.symbols = new ArrayList<>();
        this.watchSymbols = new ArrayList<>();
        this.instructions = new ArrayList<>();
        this.sizeprogram = sizeprogram;

        this.Text = "";
    }

    private static String xmlEscape(String s) {

        if (s == null)
            return "";

        StringBuilder r =
                new StringBuilder(s.length() + 8);

        for (int i = 0; i < s.length(); i++) {

            char c = s.charAt(i);

            switch (c) {

                case '&':
                    r.append("&amp;");
                    break;

                case '<':
                    r.append("&lt;");
                    break;

                case '>':
                    r.append("&gt;");
                    break;

                case '"':
                    r.append("&quot;");
                    break;

                case '\'':
                    r.append("&apos;");
                    break;

                default:
                    r.append(c);
            }
        }

        return r.toString();
    }

    public String buildSymbolsXml() {

        StringBuilder x = new StringBuilder();

        x.append(
                "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");

        x.append("<symbols>\n");

        List<Symbol> source = (watchSymbols != null && !watchSymbols.isEmpty())
                ? watchSymbols : symbols;

        for (Symbol sym : source) {

            x.append("  <symbol name=\"")
             .append(xmlEscape(
                     sym.complexid != null
                             ? sym.complexid : "UNNAMED"))

             .append("\" type=\"")
             .append(xmlEscape(
                     sym.Type != null
                             ? sym.Type : "NONE"))

             .append("\" address=\"")
             .append(sym.Address)

             .append("\" size=\"")
             .append(sym.size)

             .append("\"/>\n");
        }

        x.append("</symbols>\n");

        return x.toString();
    }

    public String serializeSymbolsToText() {
        StringBuilder sb = new StringBuilder();
        appendSymbolsBlock(sb, "MAP", symbols);
        if (watchSymbols != null && !watchSymbols.isEmpty()) {
            appendSymbolsBlock(sb, "WATCH", watchSymbols);
        }
        return sb.toString();
    }

    private void appendSymbolsBlock(StringBuilder sb, String kind, List<Symbol> list) {
        if (list == null) return;

        for (Symbol sym : list) {
            sb.append(kind).append("\t");
            sb.append(sym.Address).append("\t");

            sb.append(
                    sym.complexid != null
                            ? sym.complexid : "UNNAMED");

            sb.append("\t");

            sb.append(
                    sym.Type != null
                            ? sym.Type : "NONE");

            sb.append("\t");

            sb.append(sym.size).append("\t");

            StringBuilder hex = new StringBuilder();

            for (int i = 0;
                 i < Math.min(sym.size, sym.Value.length);
                 i++) {

                hex.append(String.format(
                        Locale.ROOT,
                        "%02X",
                        sym.Value[i] & 0xFF));
            }

            sb.append(
                    hex.length() == 0
                            ? "-" : hex.toString());

            sb.append("\n");
        }
    }

    public List<Symbol> deserializeSymbolsFromText(String text) {

        List<Symbol> mapResult = new ArrayList<>();
        List<Symbol> watchResult = new ArrayList<>();

        if (text == null ||
            text.trim().isEmpty()) {

            this.symbols = mapResult;
            this.watchSymbols = watchResult;
            return mapResult;
        }

        String[] lines = text.split("\\r?\\n");

        for (String line : lines) {

            if (line.trim().isEmpty())
                continue;

            String[] tokens = line.split("\t", -1);

            String kind = "MAP";
            int offset = 0;

            if (tokens.length >= 6 && ("MAP".equals(tokens[0]) || "WATCH".equals(tokens[0]))) {
                kind = tokens[0];
                offset = 1;
            } else if (tokens.length < 5) {
                throw new IllegalArgumentException(
                        "Invalid symbol record: " + line);
            }

            int address =
                    Integer.parseInt(tokens[offset]);

            String name =
                    tokens[offset + 1].equals("UNNAMED")
                            ? null : tokens[offset + 1];

            String type =
                    tokens[offset + 2].equals("NONE")
                            ? null : tokens[offset + 2];

            int size =
                    Integer.parseInt(tokens[offset + 3]);

            if (size < 0) {

                throw new IllegalArgumentException(
                        "Invalid symbol size");
            }

            Symbol sym = new Symbol(
                    address,
                    name,
                    type,
                    size);

            String hex = tokens[offset + 4];

            if (!hex.equals("-")) {

                if ((hex.length() & 1) != 0) {

                    throw new IllegalArgumentException(
                            "Invalid symbol HEX data");
                }

                int byteCount = hex.length() / 2;

                for (int i = 0;
                     i < Math.min(byteCount, sym.Value.length);
                     i++) {

                    sym.Value[i] = (byte)
                            Integer.parseInt(
                                    hex.substring(
                                            i * 2,
                                            i * 2 + 2),
                                    16);
                }
            }

            if ("WATCH".equals(kind)) {
                watchResult.add(sym);
            } else {
                mapResult.add(sym);
            }
        }

        this.symbols = mapResult;
        this.watchSymbols = watchResult;
        return mapResult;
    }

    public void getText() {

        StringBuilder sb = new StringBuilder();

        for (Symbol inst : instructions) {

            sb.append(inst.complexid != null
                    ? inst.complexid : "");

            sb.append("\n");
        }

        for (Symbol sym : symbols) {

            sb.append(String.format(
                    Locale.ROOT,
                    "0x%08X | %-30s | %-15s | %-8d\n",
                    sym.Address,
                    sym.complexid != null
                            ? sym.complexid : "UNNAMED",
                    sym.Type != null
                            ? sym.Type : "NONE",
                    sym.size));
        }

        sb.append("\n");
        sb.append(XML_BEGIN_MARKER).append("\n");
        sb.append(buildSymbolsXml());
        sb.append(XML_END_MARKER).append("\n");

        this.Text = sb.toString();
    }
}
