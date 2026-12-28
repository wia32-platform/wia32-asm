// SPDX-License-Identifier: (GPL-3.0-only WITH LicenseRef-Compiler-Runtime-Exception) OR LicenseRef-Commercial
package ASM_3osheet.TypeVariable;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import ASM_3osheet.Compile.CompileException;
import ASM_3osheet.ISA.ISA;

public class SymbolTable {

    private final List<ISA>    labels    = new ArrayList<>();
    private final List<Symbol> types     = new ArrayList<>();
    private final List<Symbol> vars      = new ArrayList<>();
    private final Set<String> usedata    = new LinkedHashSet<>();

    public SymbolTable() {
    }

    public void addLabel(ISA labelInstruction) {
        // getLabel() returns the first label with a given name, so a second definition would silently
        // redirect every jump to the first one: refuse it.
        String name = labelInstruction.codeLabel != null ? labelInstruction.codeLabel.Symbol : null;
        if (name != null) {
            for (ISA existing : labels) {
                if (existing.codeLabel != null && name.equals(existing.codeLabel.Symbol)) {
                    throw new CompileException("Duplicate label: " + name
                        + " (line " + labelInstruction.numLine + ", first defined at line " + existing.numLine + ")");
                }
            }
        }
        this.labels.add(labelInstruction);
    }

    public void addType(Symbol type) {
        this.types.add(type);
    }

    public void addVar(Symbol variable) {
        this.vars.add(variable);
    }

    public void addUseData(String variable) {
        this.usedata.add(variable);
    }
    public Set<String> getUseData() {
        return this.usedata;
    }
    public List<ISA> getLabels() {
        return labels;
    }
    public Symbol getType(String typeName)
    {
        if (typeName == null) {
            return null;
        }
        for (Symbol typeSymbol : types) {
            if (typeName.equals(typeSymbol.getName())) {
                return typeSymbol;
            }
        }
        return null;
    }

    public List<Symbol> getTypes() {
        return types;
    }

public Symbol getVar(String varname) {
    if (varname == null) {
        return null;
    }

    if (varname.matches("[^\\[\\]]+(\\[\\d+\\])+")) {
        varname = varname.substring(0, varname.indexOf('['));
    }

    for (Symbol itemvar : vars) {
        if (varname.equals(itemvar.getName())) {
            return itemvar;
        }
    }
    return null;
}

    public List<Symbol> getVars() {
        return vars;
    }

    public ISA getLabel(String TextCode, String textLine) {
        for (ISA instr : labels) {
            if (instr.codeLabel.Symbol!= null &&instr.codeLabel.Symbol.equals(textLine)) {
                return instr;
            }
        }
        throw new CompileException(TextCode+" No labe: "+textLine);
    }
}
