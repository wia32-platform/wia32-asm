// SPDX-License-Identifier: (GPL-3.0-only WITH LicenseRef-Compiler-Runtime-Exception) OR LicenseRef-Commercial
package ASM_3osheet.ISA;

import ASM_3osheet.CPU.ImmediateType;
import ASM_3osheet.CPU.InstructionGroup;
import ASM_3osheet.CPU.TypeInstruction;
import ASM_3osheet.TypeVariable.SymbolTable;
import ASM_3osheet.Types.ImmediateOperand;

public class RR4bitImmediate extends ISA{

    public int                    Type;
    public Integer                  RA;
    public Integer                  RB;
    public ImmediateOperand immediateOperand;
    int AbsAddr;
    int Offset;
     SymbolTable symbolTable;
    public RR4bitImmediate(int Type,int RA, int RB, ImmediateOperand immediateOperand, SymbolTable symbolTable)
    {
          this.Type=Type;
          this.RA=RA;
          this.RB=RB;
          this.immediateOperand = immediateOperand;

          this.symbolTable=symbolTable;
          this.SetGroup(TypeInstruction.GROUP_MAP.get(Type));
    }
    public RR4bitImmediate(int Type)
    {
          this.Type=Type;
          this.SetGroup(TypeInstruction.GROUP_MAP.get(Type));
    }
    @Override
public int Bin()
{
    if (immediateOperand.typeSymbolProgram == ImmediateType.LabelOffset)
    {
        AbsAddr = symbolTable.getLabel("line:"+numLine+". "+txtLine,immediateOperand.Symbol).Address;
        Offset = (AbsAddr - Address) / 4;
    }
    else if (immediateOperand.typeSymbolProgram == ImmediateType.Address)
    {
        Offset = immediateOperand.integer;
    }

    if(Offset<0)
    {
        Offset = (-Offset) | (1 << TypeInstruction.JMPInnerNegative) ;
    }

    Binary = (Type<<TypeInstruction.Opcode) |(RA<<TypeInstruction.RA4bit) | (RB<<TypeInstruction.RB4bit) | Offset;

    return Binary;
}

        @Override
      public void Decode(int bin)
      {
              RA = (bin>>TypeInstruction.RA4bit)&0xF;
              RB = (bin>>TypeInstruction.RB4bit)&0xF;
              Offset = (bin&0xFFFF);

      }

        @Override
    public  String  Log()
    {
                  String str = "";
                  if(codeLabel!=null)
                  {
                    str+=codeLabel.Symbol+"\n";
                  }
                  String sign="";

                  if( (Offset &  (1 << TypeInstruction.JMPInnerNegative))>0)
                  {
                        sign="-";
                        Offset = Offset & ~(1 <<TypeInstruction.JMPInnerNegative);
                  }
                  return " R"+RA+" R"+RB+ "  Offset["+sign+Offset+"]";
    }

        @Override
    public  void  SetGroup(InstructionGroup InstructionGroup)
    {
              this.InstructionGroup=InstructionGroup;
    }

}
