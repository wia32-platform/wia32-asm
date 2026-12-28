// SPDX-License-Identifier: (GPL-3.0-only WITH LicenseRef-Compiler-Runtime-Exception) OR LicenseRef-Commercial
package ASM_3osheet.ISA;

import ASM_3osheet.CPU.ImmediateType;
import ASM_3osheet.CPU.InstructionGroup;
import ASM_3osheet.CPU.TypeInstruction;
import ASM_3osheet.Memory.AddressManager;
import ASM_3osheet.Types.DirectiveParameter;
import ASM_3osheet.Types.ImmediateOperand;

public class RWCNTX extends ISA{

    int Value;
    public ImmediateOperand immediateOperand;
    public DirectiveParameter            dt;
    AddressManager addressManager;
    int rdwr = 0;
    int vl=-1;
    public RWCNTX(int rdwr,int Value,ImmediateOperand immediateOperand, DirectiveParameter  dt, AddressManager addressManager)
    {
          this.rdwr             =                  rdwr;
          this.Value            =                 Value;
          this.immediateOperand =      immediateOperand;
          this.dt               =                    dt;
          this.addressManager   =        addressManager;
          this.SetGroup(TypeInstruction.GROUP_MAP.get(TypeInstruction.RWCNTX));

    }
     public RWCNTX(int rdwr)
    {
          this.rdwr             =           rdwr;
          this.SetGroup(TypeInstruction.GROUP_MAP.get(TypeInstruction.RWCNTX));

    }
    @Override
    public  int  Bin()
    {
              vl = Value;
              if (immediateOperand!=null && (immediateOperand.typeSymbolProgram == ImmediateType.Symbol))
              {vl = addressManager.getAddress("",immediateOperand.Symbol);}

           Binary = ((TypeInstruction.RWCNTX<<TypeInstruction.Opcode)|(rdwr<<TypeInstruction.RA4bit)|(vl&0xFFFFF));

            return Binary;
    }

        @Override
      public void Decode(int bin)
      {
              rdwr = (bin>>TypeInstruction.RA4bit)&0xF;
              vl = bin&0xFFFFF;
      }
        @Override
    public  String  Log()
    {

                          String str = "";
                  if(codeLabel!=null)
                  {
                    str+=codeLabel.Symbol+"\n";
                  }
                  String status="";

                  switch (rdwr) {
                    case 0:  status=" Get Context from memory ";  break;
                    case 1:  status=" Save Context to memory ";  break;
                    case 2:  status=" Read Status ";  break;
                    case 3:  status=" Write Status ";  break;
                    case TypeInstruction.PSHR:  status=" Push R0-R15 to stack ";  break;
                    case TypeInstruction.POPR:  status=" Pop R0-R15 from stack ";  break;

                    default:
                        break;
                  }

                  return  status+vl;
    }

        @Override
    public  void  SetGroup(InstructionGroup InstructionGroup)
    {
              this.InstructionGroup=InstructionGroup;
    }

}
