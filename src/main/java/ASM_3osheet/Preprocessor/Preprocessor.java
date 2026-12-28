// SPDX-License-Identifier: (GPL-3.0-only WITH LicenseRef-Compiler-Runtime-Exception) OR LicenseRef-Commercial
package ASM_3osheet.Preprocessor;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import ASM_3osheet.Compile.CompileException;

public final class Preprocessor {

    private static final int MAX_DEPTH = 64;

    private static final Pattern BLOCK = Pattern.compile(
            "\\.Preprocessor\\b(.*?)\\.EndPreprocessor\\b",
            Pattern.DOTALL | Pattern.CASE_INSENSITIVE);

    /**
     * "#define NAME body"  or  "#define NAME(p1, p2) body".
     * The last parameter may be written "name..." - such a macro accepts any number of arguments
     * there (including none), and its body is repeated once for each of them:
     * <pre>
     *   #define PUSHALL(v...)  LDRI R1 v; PUSH R1
     *   PUSHALL(a, b)    ->    LDRI R1 a; PUSH R1; LDRI R1 b; PUSH R1;
     * </pre>
     */
    private static final Pattern DEFINE = Pattern.compile(
            "^(?:#define|define)\\s+([A-Za-z_][A-Za-z0-9_]*)(?:\\(([^)]*)\\))?\\s+(.+)$",
            Pattern.CASE_INSENSITIVE);

    private Preprocessor() { }

    public static final class Result {

        public final String text;
        private final int[] origin;

        Result(String text, List<Integer> origin) {
            this.text = text;
            this.origin = origin.stream().mapToInt(Integer::intValue).toArray();
        }

        public int originalLine(int outLine) {
            return (outLine >= 1 && outLine <= origin.length) ? origin[outLine - 1] : outLine;
        }
    }

    private static final class Macro {
        final String name;
        final List<String> params;   // fixed parameters; null for an object-like macro (no parentheses)
        final String variadic;       // name of the trailing "name..." parameter, or null
        final String body;
        final boolean multi;

        Macro(String name, List<String> params, String variadic, String body) {
            this.name = name;
            this.params = params;
            this.variadic = variadic;
            this.body = body;
            this.multi = params != null || splitStatements(body).indexOf('\n') >= 0;
        }
    }

    private static final class Trace {
        final Set<String> used = new LinkedHashSet<>();
        boolean split;
    }

    public static Result preprocess(String source) {
        String code = removeComments(source.replace("\r\n", "\n").replace('\r', '\n'));

        Map<String, Macro> macros = new HashMap<>();
        code = extractDefines(code, macros);
        Engine engine = new Engine(macros);

        StringBuilder out = new StringBuilder();
        List<Integer> origin = new ArrayList<>();
        int srcLine = 1;

        for (String logical : splitLogicalLines(code)) {
            int lineCount = count(logical, '\n') + 1;
            Trace t = new Trace();
            String res = engine.expand(logical, new ArrayDeque<>(), 0, srcLine, t);
            if (t.split) res = splitStatements(res);
            boolean expanded = !t.used.isEmpty();

            String[] parts = res.split("\n", -1);
            for (int k = 0; k < parts.length; k++) {
                out.append(parts[k]).append('\n');
                origin.add(expanded ? srcLine : srcLine + Math.min(k, lineCount - 1));
            }
            srcLine += lineCount;
        }
        return new Result(out.toString(), origin);
    }

    private static final class Engine {
        private final Map<String, Macro> macros;

        Engine(Map<String, Macro> macros) { this.macros = macros; }

        String expand(String s, Deque<Macro> active, int depth, int line, Trace t) {
            if (depth > MAX_DEPTH) {
                throw new CompileException("line " + line + ": macro nesting deeper than "
                        + MAX_DEPTH + ": " + chain(active));
            }
            StringBuilder sb = new StringBuilder();
            int i = 0, n = s.length();
            while (i < n) {
                char c = s.charAt(i);
                if (c == '"') {
                    int e = stringEnd(s, i);
                    sb.append(s, i, e);
                    i = e;
                    continue;
                }
                if (isIdentStart(c) && (i == 0 || !isIdentPart(s.charAt(i - 1)))) {
                    int j = i + 1;
                    while (j < n && isIdentPart(s.charAt(j))) j++;
                    String id = s.substring(i, j);
                    Macro m = macros.get(id);
                    if (m == null) { sb.append(id); i = j; continue; }

                    if (active.contains(m)) {
                        throw new CompileException("line " + line + ": recursive macro "
                                + chain(active) + " -> " + m.name);
                    }

                    if (m.params == null) {
                        t.used.add(m.name);
                        t.split |= m.multi;
                        active.push(m);
                        sb.append(expand(m.body, active, depth + 1, line, t));
                        active.pop();
                        i = j;
                        continue;
                    }

                    int p = j;
                    while (p < n && (s.charAt(p) == ' ' || s.charAt(p) == '\t')) p++;
                    if (p >= n || s.charAt(p) != '(') {
                        sb.append(id);
                        i = j;
                        continue;
                    }
                    int close = matchParen(s, p, line, m.name);
                    List<String> args = splitArgs(s.substring(p + 1, close));
                    boolean wrongCount = (m.variadic == null)
                            ? args.size() != m.params.size()
                            : args.size() < m.params.size();
                    if (wrongCount) {
                        throw new CompileException("line " + line + ": macro " + m.name + " expects "
                                + (m.variadic == null ? "" : "at least ")
                                + m.params.size() + " argument(s), got " + args.size());
                    }
                    if (m.variadic != null) {
                        for (int k = m.params.size(); k < args.size(); k++) {
                            if (args.get(k).isEmpty()) {
                                throw new CompileException("line " + line + ": empty argument " + (k + 1)
                                        + " in call of macro " + m.name);
                            }
                        }
                    }
                    t.used.add(m.name);
                    t.split = true;
                    for (int k = 0; k < args.size(); k++) {
                        args.set(k, expand(args.get(k), active, depth + 1, line, t));
                    }
                    active.push(m);
                    sb.append(expand(substitute(m, args), active, depth + 1, line, t));
                    active.pop();

                    i = close + 1;
                    int q = i;
                    while (q < n && (s.charAt(q) == ' ' || s.charAt(q) == '\t')) q++;
                    if (q < n && s.charAt(q) == ';') {
                        i = q + 1;
                        sb.append(';');   // keep it as the statement separator: the expansion has none of its own
                    }
                    continue;
                }
                sb.append(c);
                i++;
            }
            return sb.toString();
        }
    }

    /**
     * Substitutes the arguments into the macro body. For a variadic macro ("name...") the body is
     * repeated once for every argument beyond the fixed ones; with no such arguments the result is empty.
     */
    private static String substitute(Macro m, List<String> args) {
        Map<String, String> map = new HashMap<>();
        for (int i = 0; i < m.params.size(); i++) map.put(m.params.get(i), args.get(i));

        if (m.variadic == null) return replaceIdentifiers(m.body, map);

        String template = m.body.trim();
        while (template.endsWith(";")) template = template.substring(0, template.length() - 1).trim();
        List<String> copies = new ArrayList<>();
        for (int k = m.params.size(); k < args.size(); k++) {
            map.put(m.variadic, args.get(k));
            copies.add(replaceIdentifiers(template, map));
        }
        return String.join("; ", copies);
    }

    private static String replaceIdentifiers(String b, Map<String, String> map) {
        StringBuilder sb = new StringBuilder();
        int i = 0;
        while (i < b.length()) {
            char c = b.charAt(i);
            if (c == '"') {
                int e = stringEnd(b, i);
                sb.append(b, i, e);
                i = e;
            } else if (isIdentStart(c) && (i == 0 || !isIdentPart(b.charAt(i - 1)))) {
                int j = i + 1;
                while (j < b.length() && isIdentPart(b.charAt(j))) j++;
                String id = b.substring(i, j);
                sb.append(map.getOrDefault(id, id));
                i = j;
            } else {
                sb.append(c);
                i++;
            }
        }
        return sb.toString();
    }

    private static String extractDefines(String code, Map<String, Macro> macros) {
        StringBuilder sb = new StringBuilder();
        Matcher bm = BLOCK.matcher(code);
        while (bm.find()) {
            int firstLine = count(code.substring(0, bm.start()), '\n') + 1;
            parseDefines(bm.group(1), firstLine, macros);
            bm.appendReplacement(sb, Matcher.quoteReplacement("\n".repeat(count(bm.group(), '\n'))));
        }
        bm.appendTail(sb);
        return sb.toString();
    }

    private static void parseDefines(String block, int firstLine, Map<String, Macro> macros) {
        String[] lines = block.split("\n", -1);
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i].trim();
            if (line.isEmpty() || line.startsWith(";")) continue;
            int ln = firstLine + i;

            Matcher lm = DEFINE.matcher(line);
            if (!lm.matches()) {
                throw new CompileException("line " + ln + ": bad #define: " + line);
            }
            String name = lm.group(1);
            if (macros.containsKey(name)) {
                throw new CompileException("line " + ln + ": macro " + name + " is already defined");
            }
            List<String> params = null;
            String variadic = null;
            if (lm.group(2) != null) {
                params = new ArrayList<>();
                for (String p : lm.group(2).split(",")) {
                    p = p.trim();
                    if (p.isEmpty()) continue;
                    if (variadic != null) {
                        throw new CompileException("line " + ln + ": in macro " + name + " the parameter '"
                                + variadic + "...' must be the last one");
                    }
                    boolean rest = p.endsWith("...");          // "name..." = any number of arguments
                    String id = rest ? p.substring(0, p.length() - 3).trim() : p;
                    if (!id.matches("[A-Za-z_][A-Za-z0-9_]*") || params.contains(id)) {
                        throw new CompileException("line " + ln + ": bad parameter '" + p
                                + "' in macro " + name);
                    }
                    if (rest) variadic = id; else params.add(id);
                }
            }
            macros.put(name, new Macro(name, params, variadic, lm.group(3).trim()));
        }
    }

    public static String removeComments(String code) {
        StringBuilder sb = new StringBuilder(code.length());
        int n = code.length();
        boolean inStr = false;
        int strLine = 0, line = 1;
        for (int i = 0; i < n; i++) {
            char c = code.charAt(i);
            char nx = (i + 1 < n) ? code.charAt(i + 1) : '\0';
            if (c == '\n') line++;
            if (inStr) {
                sb.append(c);
                if (c == '\\' && i + 1 < n) {
                    char e = code.charAt(++i);
                    if (e == '\n') line++;
                    sb.append(e);
                } else if (c == '"') {
                    inStr = false;
                }
            } else if (c == '"') {
                inStr = true;
                strLine = line;
                sb.append(c);
            } else if (c == '/' && nx == '*') {
                int start = line;
                i += 2;
                while (i < n && !(code.charAt(i) == '*' && i + 1 < n && code.charAt(i + 1) == '/')) {
                    if (code.charAt(i) == '\n') { sb.append('\n'); line++; }
                    i++;
                }
                if (i >= n) throw new CompileException("line " + start + ": unterminated /* comment");
                i++;
            } else if (c == '/' && nx == '/') {
                while (i < n && code.charAt(i) != '\n') i++;
                i--;
            } else {
                sb.append(c);
            }
        }
        if (inStr) throw new CompileException("line " + strLine + ": unterminated string literal");
        return sb.toString();
    }

    private static List<String> splitLogicalLines(String code) {
        List<String> res = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        boolean inStr = false;
        for (int i = 0; i < code.length(); i++) {
            char c = code.charAt(i);
            if (inStr) {
                cur.append(c);
                if (c == '\\' && i + 1 < code.length()) cur.append(code.charAt(++i));
                else if (c == '"') inStr = false;
                continue;
            }
            if (c == '"') inStr = true;
            if (c == '\n') { res.add(cur.toString()); cur.setLength(0); }
            else cur.append(c);
        }
        res.add(cur.toString());
        return res;
    }

    private static String splitStatements(String s) {
        StringBuilder out = new StringBuilder();
        StringBuilder cur = new StringBuilder();
        boolean inStr = false;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (inStr) {
                cur.append(c);
                if (c == '\\' && i + 1 < s.length()) cur.append(s.charAt(++i));
                else if (c == '"') inStr = false;
            } else if (c == '"') {
                inStr = true;
                cur.append(c);
            } else if (c == ';') {
                flush(cur, out);
            } else {
                cur.append(c);
            }
        }
        flush(cur, out);
        return out.length() > 0 ? out.substring(0, out.length() - 1) : "";
    }

    private static void flush(StringBuilder cur, StringBuilder out) {
        String t = cur.toString().trim();
        if (!t.isEmpty()) out.append(t).append(";\n");
        cur.setLength(0);
    }

    private static List<String> splitArgs(String s) {
        List<String> r = new ArrayList<>();
        int depth = 0, start = 0;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '"') { i = stringEnd(s, i) - 1; continue; }
            if (c == '(' || c == '[' || c == '{') depth++;
            else if (c == ')' || c == ']' || c == '}') depth--;
            else if (c == ',' && depth == 0) { r.add(s.substring(start, i).trim()); start = i + 1; }
        }
        r.add(s.substring(start).trim());
        if (r.size() == 1 && r.get(0).isEmpty()) r.clear();
        return r;
    }

    private static int matchParen(String s, int open, int line, String name) {
        int depth = 0;
        for (int i = open; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '"') { i = stringEnd(s, i) - 1; continue; }
            if (c == '(') depth++;
            else if (c == ')' && --depth == 0) return i;
        }
        throw new CompileException("line " + line + ": missing ')' in call of macro " + name
                + " (a macro call must fit on one line)");
    }

    private static int stringEnd(String s, int start) {
        int i = start + 1;
        while (i < s.length()) {
            char c = s.charAt(i);
            if (c == '\\') { i += 2; continue; }
            if (c == '"') return i + 1;
            i++;
        }
        return s.length();
    }

    private static String chain(Deque<Macro> active) {
        List<String> names = new ArrayList<>();
        active.descendingIterator().forEachRemaining(m -> names.add(m.name));
        return String.join(" -> ", names);
    }

    private static int count(String s, char ch) {
        int n = 0;
        for (int i = 0; i < s.length(); i++) if (s.charAt(i) == ch) n++;
        return n;
    }

    private static boolean isIdentStart(char c) { return Character.isLetter(c) || c == '_'; }
    private static boolean isIdentPart(char c)  { return Character.isLetterOrDigit(c) || c == '_'; }
}
