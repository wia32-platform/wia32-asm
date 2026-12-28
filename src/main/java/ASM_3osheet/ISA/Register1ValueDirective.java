// SPDX-License-Identifier: (GPL-3.0-only WITH LicenseRef-Compiler-Runtime-Exception) OR LicenseRef-Commercial
package ASM_3osheet.ISA;

import ASM_3osheet.CPU.InstructionGroup;
import ASM_3osheet.CPU.TypeInstruction;
import ASM_3osheet.Compile.CompileException;
import ASM_3osheet.Types.DirectiveParameter;

/**
 * MOVI / ADDI / SUBI / MULI / DIVI:  | opcode(8) | RA(5) | S(1) | magnitude(18) |
 *
 * The immediate is stored as sign + magnitude: bit {@link TypeInstruction#SignedDataImmediate} (18) is the sign,
 * bits 0..17 are the absolute value. Range of the immediate: -262143 .. 262143.
 * The VM (MOVI/ADDI/SUBI/MULI/DIVI, macro IMMVAL_SM19) decodes it the same way.
 */
public class Register1ValueDirective extends ISA{

    /** Largest absolute value that fits into the 18 magnitude bits. */
    public static final int MAX_MAGNITUDE = (1 << TypeInstruction.SignedDataImmediate) - 1;

    public int                  Type;
    public Integer                RA;
    public int                 Value;
    public int                 signed;
    public DirectiveParameter directive;

    public Register1ValueDirective(int Type,int RA,int Value, DirectiveParameter directive)
    {
          this.Type=Type;
          this.RA=RA;
          this.Value       =     Value;
          this.directive   = directive;
          this.SetGroup(TypeInstruction.GROUP_MAP.get(Type));
    }
    public Register1ValueDirective(int Type)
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

               // Value keeps its sign (Log() prints it); only the encoded magnitude is absolute.
               long magnitude = Math.abs((long)Value);
               if(magnitude > MAX_MAGNITUDE)
               {
                    throw new CompileException(TypeInstruction.getName(Type) + ": immediate " + Value
                            + " is out of range -" + MAX_MAGNITUDE + ".." + MAX_MAGNITUDE
                            + (txtLine != null ? "   [" + txtLine + "]" : ""));
               }
               signed = (Value < 0) ? 1 : 0;
               Binary= ((Type<<TypeInstruction.Opcode)|(RA<<TypeInstruction.RA5bit)|(signed<<TypeInstruction.SignedDataImmediate)|(int)magnitude);

              return Binary;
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

                  return " R"+RA+" Value "+Value;
    }

        @Override
      public void Decode(int bin)
      {
              RA = (bin>>TypeInstruction.RA5bit)&0x1F;
              signed = (bin>>TypeInstruction.SignedDataImmediate)&1;
              int magnitude = bin & MAX_MAGNITUDE;
              Value = (signed==1) ? -magnitude : magnitude;

      }

        @Override
    public  void  SetGroup(InstructionGroup InstructionGroup)
    {
              this.InstructionGroup=InstructionGroup;
    }

}
