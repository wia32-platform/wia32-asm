// SPDX-License-Identifier: (GPL-3.0-only WITH LicenseRef-Compiler-Runtime-Exception) OR LicenseRef-Commercial
package ASM_3osheet.ISA;

import ASM_3osheet.CPU.InstructionGroup;
import ASM_3osheet.CPU.TypeInstruction;

public class Registers3 extends ISA{

    public int                      Type;
    public Integer                    RA;
    public Integer                    RB;
    public Integer                    RC;
    public int                     Value;

    public Registers3(int Type,int RA, int RB, int RC,int Value)
    {
          this.Type=Type;
          this.RA=RA;
          this.RB=RB;
          this.RC=RC;
          this.Value=Value;
                    this.SetGroup(TypeInstruction.GROUP_MAP.get(Type));

    }
    public Registers3(int Type)
    {
          this.Type=Type;
          this.SetGroup(TypeInstruction.GROUP_MAP.get(Type));
    }
    @Override
    public  int  Bin()
    {

                  Binary = ((Type<<TypeInstruction.Opcode)|(RA<<TypeInstruction.RA5bit)|(RB<<TypeInstruction.RB5bit)|(RC<<TypeInstruction.RC5bit)|Value);

                  return Binary;
    }

        @Override
      public void Decode(int bin)
      {
              RA = (bin>>TypeInstruction.RA5bit)&0x1F;
              RB = (bin>>TypeInstruction.RB5bit)&0x1F;
              RC = (bin>>TypeInstruction.RC5bit)&0x1F;
              Value = (bin&0b111111111);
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

                  return " R"+RA+" R"+RB+" R"+RC;
    }

        @Override
    public  void  SetGroup(InstructionGroup InstructionGroup)
    {
              this.InstructionGroup=InstructionGroup;
    }

}
