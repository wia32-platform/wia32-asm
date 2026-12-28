// SPDX-License-Identifier: (GPL-3.0-only WITH LicenseRef-Compiler-Runtime-Exception) OR LicenseRef-Commercial
package ASM_3osheet.Types;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import ASM_3osheet.Memory.AddressManager;

public class InnerConstantString {

    public byte[] bytes;
    public int addr;
    public String str;
    public String ID;
    public String TextCode;

    public InnerConstantString( String TextCode,String str, String ID) {
        if (str != null) {
            str = str.replaceAll("^['\"]{1,2}|['\"]{1,2}$", "");
        }
        this.TextCode = TextCode;
        this.str = str;
        this.ID = ID;
    }

    public InnerConstantString( String TextCode,byte[] bytes) {
        this.bytes = bytes;
        this.str = new String(bytes, StandardCharsets.UTF_8);
        this.TextCode = TextCode;
    }

    public byte[] getbyte(AddressManager addressManager) {
        if (str == null) { return null; }

        String processingStr = expandEscapes(str);

        Pattern pattern = Pattern.compile("%([db])\\(([^)]+)\\)");
        Matcher matcher = pattern.matcher(processingStr);

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        int lastIndex = 0;

        while (matcher.find()) {

            String textBefore = processingStr.substring(lastIndex, matcher.start());
            byte[] textBytes = textBefore.getBytes(StandardCharsets.ISO_8859_1);
            outputStream.write(textBytes, 0, textBytes.length);

            String fmt = matcher.group(1);
            String varName = matcher.group(2);

            int varAddress = addressManager.getAddress(TextCode,varName);

            String prefix = "%" + fmt + "(";
            byte[] prefixBytes = prefix.getBytes(StandardCharsets.ISO_8859_1);
            outputStream.write(prefixBytes, 0, prefixBytes.length);

            outputStream.write((varAddress >> 24) & 0xFF);
            outputStream.write((varAddress >> 16) & 0xFF);
            outputStream.write((varAddress >> 8)  & 0xFF);
            outputStream.write( varAddress        & 0xFF);

            outputStream.write(')');

            lastIndex = matcher.end();
        }

        String textAfter = processingStr.substring(lastIndex);
        byte[] afterBytes = textAfter.getBytes(StandardCharsets.ISO_8859_1);
        outputStream.write(afterBytes, 0, afterBytes.length);
        outputStream.write(0);

        this.bytes = outputStream.toByteArray();
        return this.bytes;
    }

    private static String expandEscapes(String s) {
        if (s == null) return "";
        StringBuilder out = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '\\' && i + 1 < s.length()) {
                char n = s.charAt(i + 1);
                switch (n) {
                    case 'n':  out.append('\n'); i++; break;
                    case 'r':  out.append('\r'); i++; break;
                    case 't':  out.append('\t'); i++; break;
                    case '0':  out.append('\0'); i++; break;
                    case '\\': out.append('\\'); i++; break;
                    case '"':  out.append('"');  i++; break;
                    case '\'': out.append('\''); i++; break;
                    default:   out.append(c);
                }
            } else {
                out.append(c);
            }
        }
        return out.toString();
    }
}
