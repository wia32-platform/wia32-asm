// SPDX-License-Identifier: (GPL-3.0-only WITH LicenseRef-Compiler-Runtime-Exception) OR LicenseRef-Commercial
package ASM_3osheet.ISA;

import ASM_3osheet.CPU.ImmediateType;
import ASM_3osheet.CPU.InstructionGroup;
import ASM_3osheet.CPU.TypeInstruction;
import ASM_3osheet.Memory.AddressManager;
import ASM_3osheet.TypeVariable.SymbolTable;
import ASM_3osheet.Types.ImmediateOperand;

public class OpcodeWideImmediate extends ISA{

    public int Type;
    public ImmediateOperand immediateOperand;
    SymbolTable symbolTable;
    int AbsAddr;
    int Offset;
    public OpcodeWideImmediate(int Type,ImmediateOperand immediateOperand, SymbolTable symbolTable)
    {
          this.Type = Type;
          this.immediateOperand = immediateOperand;
          this.symbolTable=symbolTable;
          this.SetGroup(TypeInstruction.GROUP_MAP.get(Type));
    }
        public OpcodeWideImmediate(int Type)
    {
          this.Type = Type;
          this.SetGroup(TypeInstruction.GROUP_MAP.get(Type));
    }
    @Override
    public  int  Bin()
    {
                if(immediateOperand!=null)
             {

                   if(immediateOperand.typeSymbolProgram==ImmediateType.LabelOffset)
                  {
                        AbsAddr = symbolTable.getLabel("line:"+numLine+". "+txtLine,immediateOperand.Symbol).Address;
                        Offset = (AbsAddr-Address)/4;
                  }
                  else if(immediateOperand.typeSymbolProgram==ImmediateType.Address)
                  {
                        Offset = immediateOperand.integer;
                  }
            }

                  if(Offset<0)
                  {
                    Offset = (-Offset) | (1 << TypeInstruction.JmpiNegative);
                  }
                  Binary = ((Type<<TypeInstruction.Opcode)|(Offset));

                  return Binary;
    }
    @Override
      public void Decode(int bin)
      {

              Offset = (bin&0xFFFFFF);

      }

    @Override
    public  String  Log()
    {
                  String str = "";
                  String lab="";
                  if(codeLabel!=null)
                  {
                    str+=codeLabel.Symbol+"\n";
                  }

                   String Name = TypeInstruction.getName(Type);

                   if(symbolTable!=null)
                   {

                   }
                   String isnegative="";
                   if(((Offset >> TypeInstruction.JmpiNegative)&0x1)!=0)
                   {
                        isnegative+="-";
                        Offset = (Offset&0xFFFFF);
                   }
                  return " Offset["+isnegative+Offset+"]";
    }

    @Override
    public  void  SetGroup(InstructionGroup InstructionGroup)
    {
              this.InstructionGroup=InstructionGroup;
    }

}
