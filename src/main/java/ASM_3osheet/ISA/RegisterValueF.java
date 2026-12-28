// SPDX-License-Identifier: (GPL-3.0-only WITH LicenseRef-Compiler-Runtime-Exception) OR LicenseRef-Commercial
package ASM_3osheet.ISA;

import ASM_3osheet.CPU.InstructionGroup;
import ASM_3osheet.CPU.TypeInstruction;
import ASM_3osheet.Types.InnerValueF;

public class RegisterValueF extends ISA {
    public int LocalType;
    public int RA;
    public InnerValueF innerValue;

    private static final int SCALE_SHIFT = 17;

    public RegisterValueF(int LocalType,int RA, InnerValueF innerValue) {
        this.RA = RA;
        this.innerValue = innerValue;
        this.LocalType = LocalType;
                  this.SetGroup(TypeInstruction.GROUP_MAP.get(LocalType));
    }

    @Override
    public int Bin() {
        int scale = 0;
        int imm17 = 0;

        if (innerValue != null) {
            scale = innerValue.getScale();
            imm17 = innerValue.getImm17();
        }

       Binary = (LocalType << TypeInstruction.Opcode) | (RA << TypeInstruction.RA5bit) | (scale << SCALE_SHIFT)  | imm17;

        return Binary;
    }

    @Override
    public void Decode(int bin)
    {
        int op = bin >>> TypeInstruction.Opcode;
        this.Name = TypeInstruction.getName(op);
        InstructionGroup group = TypeInstruction.GROUP_MAP.get(op);
        if (group != null) { this.SetGroup(group); }
    }

    @Override
    public String Log() {
        String str = "";
        if (codeLabel != null) { str += codeLabel.Symbol + "\n";  }
        float displayValue = (innerValue != null) ? innerValue.value : 0.0f;

         String Name = TypeInstruction.getName(LocalType);

        return str + Address + "]"+Name + " R" + RA + " imm:" + displayValue;
    }

        @Override
    public  void  SetGroup(InstructionGroup InstructionGroup)
    {
              this.InstructionGroup=InstructionGroup;
    }
}
