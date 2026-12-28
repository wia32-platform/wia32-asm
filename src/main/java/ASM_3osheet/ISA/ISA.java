// SPDX-License-Identifier: (GPL-3.0-only WITH LicenseRef-Compiler-Runtime-Exception) OR LicenseRef-Commercial
package ASM_3osheet.ISA;

import java.util.UUID;

import ASM_3osheet.CPU.InstructionGroup;
import ASM_3osheet.CPU.TypeInstruction;
import ASM_3osheet.Types.ImmediateOperand;
import ASM_3osheet.Types.InnerConstantString;

public abstract class ISA
{
    public TypeInstruction Type;
    public int Address;
    public String Name;
    public String ID = UUID.randomUUID().toString();
    public ImmediateOperand         codeLabel;
    public InnerConstantString innerConstantString;
    public int Binary;
    public String txtLine;
    public int numLine;
    public InstructionGroup InstructionGroup;

    public abstract int    Bin();
    public abstract void Decode(int bin);
    public abstract String Log();
    public abstract void SetGroup(InstructionGroup InstructionGroup);

}
