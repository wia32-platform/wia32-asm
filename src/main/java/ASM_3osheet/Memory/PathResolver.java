// SPDX-License-Identifier: (GPL-3.0-only WITH LicenseRef-Compiler-Runtime-Exception) OR LicenseRef-Commercial
package ASM_3osheet.Memory;

import java.util.ArrayList;
import java.util.List;

import ASM_3osheet.ANTRL.PathVariable.CustomPathListener;
import ASM_3osheet.ANTRL.PathVariable.PathItem;
import ASM_3osheet.ANTRL.Visitor.ParseInfo;
import ASM_3osheet.Compile.CompileException;
import ASM_3osheet.TypeVariable.Symbol;
import ASM_3osheet.TypeVariable.SymbolTable;

/**
 * The one place that turns an access path ({@code rk.cells[2].pos.y}, {@code mat[1][2]}, {@code Cell.hist}) into an
 * offset, a type and a size. Before, three places walked a path on their own (type check, address, debug list) and none
 * of them checked the indices.
 *
 * <p>Rules (every violation is a {@link CompileException} that names the path, never a crash and never a silent
 * wrong address):
 * <ul>
 *   <li>an index may only follow an array, and there may not be more indices than dimensions;</li>
 *   <li>every index is a constant and has to be inside its dimension (0 .. size-1);</li>
 *   <li>to go on to a field of an array element all the indices of that array are needed ({@code arr[1][0].id});</li>
 *   <li>at the end of a path fewer indices than dimensions are allowed: the path then names the rest of the array
 *       (a row of a matrix), and {@link Result#size} is the size of that part;</li>
 *   <li>the root may be a variable, or a type name (the offset of a field inside the type, {@code RtThread.Period}).
 *       A type name may be indexed once: the type then stands for an array of its elements and the offset is the one of the
 *       field in that element, {@code RtThread[1].Priority} = size of RtThread + offset of Priority. There is no upper
 *       limit for such an index (a type has no extent), and several indices are not allowed (the dimensions are unknown).</li>
 * </ul>
 * Layout: fields follow each other without padding, arrays are row-major (the last index runs fastest).
 */
public final class PathResolver {

    private PathResolver() {}

    public static final class Result {
        /** The variable the path starts with, or null when it starts with a type name. */
        public final Symbol rootVar;
        public final String rootName;
        /** Type of the last element of the path. */
        public final String leafType;
        /** Offset from the start of the variable (or of the type) to the element. */
        public final int offset;
        /** Size of one element of {@link #leafType}. */
        public final int itemSize;
        /** Size of the part that the path names: one element, or the rest of the array when it is not fully indexed. */
        public final int size;
        /** True when the path has at least one index. */
        public final boolean indexed;

        Result(Symbol rootVar, String rootName, String leafType, int offset, int itemSize, int size, boolean indexed) {
            this.rootVar = rootVar;
            this.rootName = rootName;
            this.leafType = leafType;
            this.offset = offset;
            this.itemSize = itemSize;
            this.size = size;
            this.indexed = indexed;
        }

        /** Absolute address once the variable has been placed. */
        public int address() {
            return (rootVar == null ? 0 : rootVar.getImmediateOperand().integer) + offset;
        }
    }

    public static Result resolve(SymbolTable st, String textCode, String path) {
        String where = (textCode == null || textCode.isBlank() ? "" : textCode + " ");
        if (path == null || path.isBlank()) {
            throw new CompileException(where + "empty path");
        }
        CustomPathListener cpl = new ParseInfo().GetPath(textCode, path);
        List<PathItem> items = cpl.pathItems;
        if (items.isEmpty() || items.get(0).getName() == null) {
            throw new CompileException(where + path + " undefined.");
        }

        String rootName = items.get(0).getName();
        Symbol rootVar = st.getVar(rootName);
        Symbol typeRoot = null;                 // the type definition when the path starts with a type name
        if (rootVar == null) {
            if (!isPrimitive(rootName)) {
                typeRoot = st.getType(rootName);
                if (typeRoot == null) {
                    throw new CompileException(where + path + " undefined.");
                }
            }
        }

        Symbol cur = rootVar;                   // the variable or the field reached so far (null: still the type root)
        String curType = rootVar != null ? rootVar.getType() : rootName;
        int offset = 0;
        boolean indexed = false;
        boolean typeIndexed = false;
        List<Integer> acc = new ArrayList<>();
        int size = -1;

        for (int i = 1; i <= items.size(); i++) {
            PathItem pi = i < items.size() ? items.get(i) : null;

            if (pi != null && pi.getName() == null) {                 // an index
                if (pi.getArrayCols() == null) {
                    throw new CompileException(where + path + ": only a number can be used as an index");
                }
                if (cur == null) {
                    // a type is an array of its elements without an end: T[i].field = i * sizeof(T) + offset of the field
                    if (typeIndexed) {
                        throw new CompileException(where + path + ": the type '" + rootName
                                + "' can be indexed once (it has no dimensions)");
                    }
                    typeIndexed = true;
                    indexed = true;
                    offset += pi.getArrayCols() * typeSize(st, where, path, rootName);
                    continue;
                }
                acc.add(pi.getArrayCols());
                indexed = true;
                continue;
            }

            boolean descending = pi != null;
            if (cur != null) {
                offset += shift(st, where, path, cur, acc, descending);
                if (!descending) {
                    size = typeSize(st, where, path, cur.getType()) * remaining(cur, acc.size());
                }
            } else if (!descending) {
                size = typeSize(st, where, path, curType);
            }
            if (!descending) {
                break;
            }

            Symbol tsym = (cur != null) ? st.getType(cur.getType()) : typeRoot;
            if (tsym == null) {
                throw new CompileException(where + " Field: " + path + " Not found.");
            }
            Symbol field = tsym.getField(pi.getName());
            if (field == null) {
                throw new CompileException(where + " Field: " + path + " Not found.");
            }
            offset += field.getImmediateOperand().integer;
            cur = field;
            curType = field.getType();
            acc = new ArrayList<>();
        }

        int itemSize = typeSize(st, where, path, curType);
        return new Result(rootVar, rootName, curType, offset, itemSize, size < 0 ? itemSize : size, indexed);
    }

    /** Byte offset of the element {@code acc} of the array {@code sym}; checks the indices. */
    private static int shift(SymbolTable st, String where, String path, Symbol sym, List<Integer> acc, boolean descending) {
        int[] dims = sym.getArrayAsIntArray();
        String name = sym.getName();
        if (dims == null) {
            if (!acc.isEmpty()) {
                throw new CompileException(where + path + ": '" + name + "' is not an array, it cannot be indexed");
            }
            return 0;
        }
        if (acc.size() > dims.length) {
            throw new CompileException(where + path + ": '" + name + "' has " + dims.length
                    + " dimension(s), " + acc.size() + " indices are given");
        }
        for (int k = 0; k < acc.size(); k++) {
            if (acc.get(k) < 0 || acc.get(k) >= dims[k]) {
                throw new CompileException(where + path + ": index " + acc.get(k) + " of '" + name
                        + "' is out of range (dimension " + (k + 1) + " has " + dims[k] + " elements, valid 0.." + (dims[k] - 1) + ")");
            }
        }
        if (descending && acc.size() < dims.length) {
            throw new CompileException(where + path + ": '" + name + "' is an array of " + dims.length
                    + " dimension(s), all the indices are needed to reach a field of its element");
        }
        int linear = 0;
        for (int k = 0; k < acc.size(); k++) {
            int stride = 1;
            for (int j = k + 1; j < dims.length; j++) stride *= dims[j];
            linear += acc.get(k) * stride;
        }
        return typeSize(st, where, path, sym.getType()) * linear;
    }

    /** Number of elements of the array that are not covered by the {@code given} indices. */
    private static int remaining(Symbol sym, int given) {
        int[] dims = sym.getArrayAsIntArray();
        if (dims == null) return 1;
        int n = 1;
        for (int j = given; j < dims.length; j++) n *= dims[j];
        return n;
    }

    private static boolean isPrimitive(String type) {
        switch (type) {
            case "byte": case "word": case "dword": case "pointer": case "real": case "ddword": case "quword":
                return true;
            default:
                return false;
        }
    }

    /** Size of one value of a type: a built-in one or a structure defined in .Types. */
    static int typeSize(SymbolTable st, String where, String path, String type) {
        switch (type) {
            case "byte":    return 1;
            case "word":    return 2;
            case "dword":
            case "pointer":
            case "real":    return 4;
            case "ddword":
            case "quword":  return 8;
            default:
                Symbol t = st.getType(type);
                if (t == null) {
                    throw new CompileException(where + path + " Type not found: " + type);
                }
                return t.getTypeSize();
        }
    }
}
