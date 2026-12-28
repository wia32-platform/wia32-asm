// SPDX-License-Identifier: (GPL-3.0-only WITH LicenseRef-Compiler-Runtime-Exception) OR LicenseRef-Commercial
package ASM_3osheet.ISA;

import ASM_3osheet.CPU.InstructionGroup;
import ASM_3osheet.CPU.TypeInstruction;

public class RegisterShiftValue extends ISA{

    public int                  Type;
    public Integer                RA;
    public int                 Shift;
    public int                 Value;
    public RegisterShiftValue(int Type, int RA, int Shift, int Value)
    {
          this.Type=Type;
          this.RA=RA;
          this.Shift = Shift;
          this.Value = Value;
          this.SetGroup(TypeInstruction.GROUP_MAP.get(Type));
    }
        public RegisterShiftValue(int Type)
    {
          this.Type=Type;
          this.SetGroup(TypeInstruction.GROUP_MAP.get(Type));
    }
    @Override
    public  int  Bin()
    {
        Binary = ((Type<<TypeInstruction.Opcode)|(RA<<TypeInstruction.RA5bit)|(Shift<<TypeInstruction.BinnerShift)|Value);
        return Binary;
    }

        @Override
      public void Decode(int bin)
      {
              RA = (bin>>TypeInstruction.RA5bit)&0x1F;
              Shift = (bin>>TypeInstruction.BinnerShift)&0x3;
              Value = bin&0xFFFF;
      }
    @Override
    public  String  Log()
    {
                  String str = "";
                  if(codeLabel!=null)
                  {
                    str+=codeLabel.Symbol+"\n";
                  }
                  String Name = TypeInstruction.getName(Type);
                  return " R"+RA +" Shift:"+Shift+" imm: "+Value;
    }

        @Override
    public  void  SetGroup(InstructionGroup InstructionGroup)
    {
              this.InstructionGroup=InstructionGroup;
    }

}
