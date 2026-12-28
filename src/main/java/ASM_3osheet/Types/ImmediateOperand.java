// SPDX-License-Identifier: (GPL-3.0-only WITH LicenseRef-Compiler-Runtime-Exception) OR LicenseRef-Commercial
package ASM_3osheet.Types;

import ASM_3osheet.CPU.ImmediateType;

public class ImmediateOperand {

    public String Symbol;
    public int   integer;
    public float    real;
    public ImmediateType typeSymbolProgram = ImmediateType.Nan;

    public ImmediateOperand(String str,ImmediateType  typeSymbolProgram)
    {
        this.Symbol=str;
        this.typeSymbolProgram = typeSymbolProgram;
    }
    public ImmediateOperand(int integer,ImmediateType  typeSymbolProgram)
    {
        this.integer=integer;
        this.typeSymbolProgram = typeSymbolProgram;
    }
    public ImmediateOperand(float    real,ImmediateType  typeSymbolProgram)
    {
        this.real=real;
        this.typeSymbolProgram = typeSymbolProgram;
    }

}
