// SPDX-License-Identifier: (GPL-3.0-only WITH LicenseRef-Compiler-Runtime-Exception) OR LicenseRef-Commercial
package ASM_3osheet.ISA;

import ASM_3osheet.CPU.ImmediateType;
import ASM_3osheet.CPU.InstructionGroup;
import ASM_3osheet.CPU.TypeInstruction;
import ASM_3osheet.Memory.AddressManager;
import ASM_3osheet.TypeVariable.SymbolTable;
import ASM_3osheet.Types.ImmediateOperand;

public class RegisterBitLabel extends ISA{

    public Integer                  Type;
    public Integer                    RA;
    public int                       bit;
    public    ImmediateOperand immediateOperand;
    SymbolTable symbolTable;
    int AbsAddr;
    int Offset;
    public RegisterBitLabel(int Type,int RA, int bit,ImmediateOperand immediateOperand,SymbolTable symbolTable)
    {
          this.Type=Type;
          this.RA=RA;
          this.bit = bit;
          this.immediateOperand = immediateOperand;
          this.symbolTable=symbolTable;
          this.SetGroup(TypeInstruction.GROUP_MAP.get(Type));
    }
    public RegisterBitLabel(int Type)
    {
          this.Type=Type;
          this.SetGroup(TypeInstruction.GROUP_MAP.get(Type));
    }
    @Override
    public  int  Bin()
    {
                 if(immediateOperand!=null)
             {
                  if(immediateOperand.typeSymbolProgram==ImmediateType.LabelOffset)
                  {

                              AbsAddr = symbolTable.getLabel(txtLine,immediateOperand.Symbol).Address;
                              Offset = (AbsAddr-Address)/4;

                  }
                  else if(immediateOperand.typeSymbolProgram==ImmediateType.Address)
                  {
                        Offset = immediateOperand.integer;
                  }
            }

                  if(Offset<0)
                  {
                    Offset = (-Offset) | (1 << TypeInstruction.JmpiNegative14) ;
                  }
                  int i = ((Type<<TypeInstruction.Opcode)|(RA<<TypeInstruction.RA4bit)|(bit<<TypeInstruction.BitNum)|Offset);

                  return i;
    }
        @Override
      public void Decode(int bin)
      {
              RA = (bin>>TypeInstruction.RA4bit)&0xF;
              bit = (bin>>TypeInstruction.BitNum)&0x1F;
              Offset = (bin&0x7FFF);
      }

    @Override
    public  String  Log()
    {
                        String str = "";
                  if(codeLabel!=null)
                  {
                    str+=codeLabel.integer+"\n";
                  }

                   String isnegative="";
                   if(((Offset >> TypeInstruction.JmpiNegative14)&0x1)!=0)
                   {
                        isnegative+="-";
                        Offset = (Offset&0x1FFF);
                   }

                  return " R"+RA+" bit "+bit +"  Offset["+isnegative+Offset+"]";
    }

        @Override
    public  void  SetGroup(InstructionGroup InstructionGroup)
    {
              this.InstructionGroup=InstructionGroup;
    }

}
