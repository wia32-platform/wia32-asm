// SPDX-License-Identifier: (GPL-3.0-only WITH LicenseRef-Compiler-Runtime-Exception) OR LicenseRef-Commercial
package ASM_3osheet.ISA;

import ASM_3osheet.CPU.InstructionGroup;
import ASM_3osheet.CPU.TypeInstruction;
import ASM_3osheet.Types.DirectiveParameter;

public class RR5bitImmediate extends ISA{

    public int Type;
    public Integer                RA;
    public Integer                RB;
    public int                 Value;
    public DirectiveParameter directive;
    public boolean IsIncrement;
    public boolean IsDecrement;
    /** True when the instruction has an explicit number (a step of ++ / -- without it is the size of the access). */
    public boolean hasValue = true;

    public RR5bitImmediate(int Type, int RA, int RB, boolean IsIncrement,boolean IsDecrement,int Value, DirectiveParameter directive)
    {
          this.Type=Type;
          this.RA=RA;
          this.RB=RB;
          this.IsIncrement=IsIncrement;
          this.IsDecrement=IsDecrement;
          this.Value       =     Value;
          this.directive   = directive;
          this.SetGroup(TypeInstruction.GROUP_MAP.get(Type));
    }
    public RR5bitImmediate(int Type)
    {
        this.Type=Type;
         this.SetGroup(TypeInstruction.GROUP_MAP.get(Type));
    }
    @Override
    public  int  Bin()
    {
              if(directive!=null)
              {
                    Value = directive.getAddress();
              }

              boolean step = IsIncrement || IsDecrement;
              if(step && !hasValue && directive==null)
              {
                    // "++" / "--" without a number: move by the size of what is loaded or stored
                    switch(Type)
                    {
                        case TypeInstruction.LDR: case TypeInstruction.SDR: Value = 4; break;
                        case TypeInstruction.LDW: case TypeInstruction.SDW: Value = 2; break;
                        default:                                            Value = 1; break;
                    }
              }
              if(Value<0 || Value>4095)
              {
                    // the offset / step field is 12 bits; larger values would overlap the flag bits
                    throw new ASM_3osheet.Compile.CompileException("Error: line " + numLine + ": " + txtLine + ".  the offset/step " + Value
                            + " does not fit into 12 bits (0..4095)");
              }
              if(step && RA.equals(RB) && (Type==TypeInstruction.LDR || Type==TypeInstruction.LDW || Type==TypeInstruction.LDB))
              {
                    throw new ASM_3osheet.Compile.CompileException("Error: line " + numLine + ": " + txtLine
                            + ".  the loaded value would be overwritten by the " + (IsIncrement ? "++" : "--") + " of the same register");
              }

               Binary= ((Type<<TypeInstruction.Opcode)|(RA<<TypeInstruction.RA5bit)|(RB<<TypeInstruction.RB5bit)|Value);

              if(IsDecrement)
              {
                 Binary|=1<<TypeInstruction.SLDecrement;
              }
              else if(IsIncrement)
              {
                 Binary|=1<<TypeInstruction.SLDIncrement;
              }

              return Binary;
    }

     @Override
      public void Decode(int bin)
      {
              RA = (bin>>TypeInstruction.RA5bit)&0x1F;
              RB = (bin>>TypeInstruction.RB5bit)&0x1F;
              if(((bin>>TypeInstruction.SLDecrement) & 0x1) != 0)
              {
                       IsDecrement =  true;
              }
              if(((bin>>TypeInstruction.SLDIncrement) & 0x1) != 0)
              {
                       IsIncrement =  true;
              }
              Value = (bin&0xFFF);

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

                   String isIncDec="";
                   if(IsDecrement)
                   {
                     isIncDec+="--";
                   }
                   if(IsIncrement)
                   {
                     isIncDec+="++";
                   }

                  return  " R"+RA+" R"+RB+" Shift:"+Value +isIncDec;
    }

        @Override
    public  void  SetGroup(InstructionGroup InstructionGroup)
    {
              this.InstructionGroup=InstructionGroup;
    }

}
