// SPDX-License-Identifier: (GPL-3.0-only WITH LicenseRef-Compiler-Runtime-Exception) OR LicenseRef-Commercial
package ASM_3osheet.Compile;

import ASM_3osheet.CPU.InstructionGroup;
import ASM_3osheet.CPU.TypeInstruction;
import ASM_3osheet.ISA.ISA;
import ASM_3osheet.ISA.OpcodeWideImmediate;
import ASM_3osheet.ISA.RR4bitImmediate;
import ASM_3osheet.ISA.RR5bitImmediate;
import ASM_3osheet.ISA.RWCNTX;
import ASM_3osheet.ISA.Register1ValueDirective;
import ASM_3osheet.ISA.RegisterBitLabel;
import ASM_3osheet.ISA.RegisterShiftValue;
import ASM_3osheet.ISA.RegisterWideImmediate;
import ASM_3osheet.ISA.Registers3;

public class DecodeInstruction {

    private Pipeline pipeline;

   public DecodeInstruction(Pipeline pipeline)
   {
            this.pipeline=pipeline;
   }

public static String Decode(int bin) {

        String str = TypeInstruction.getName(bin>>24);

    str += DecodeArg(bin);
    return str;
}

    private static String DecodeArg(int arg)
    {
        String str=" NaN";

        InstructionGroup ig = TypeInstruction.GROUP_MAP.get(arg>>TypeInstruction.Opcode);

        ISA isa = null;

        if(ig==null)
        {
            return str;
        }

        switch (ig)
        {
            case OpcodeWideImmediate:          isa = new OpcodeWideImmediate(arg>>TypeInstruction.Opcode);         break;
            case Register1ValueDirective:     isa = new Register1ValueDirective(arg>>TypeInstruction.Opcode);    break;
            case RR4bitImmediate:             isa = new RR4bitImmediate(arg>>TypeInstruction.Opcode);            break;
            case RegisterBitLabel:            isa = new RegisterBitLabel(arg>>TypeInstruction.Opcode);           break;
            case RegisterWideImmediate:       isa = new RegisterWideImmediate(arg>>TypeInstruction.Opcode);      break;
            case RR5bitImmediate:             isa = new RR5bitImmediate(arg>>TypeInstruction.Opcode);   break;
            case Registers3:                  isa = new Registers3(arg>>TypeInstruction.Opcode);                 break;
            case RegisterShiftValue:          isa = new RegisterShiftValue(arg>>TypeInstruction.Opcode);         break;
            case RegisterValueF:                       break;
            case RWCNTX:                      isa = new RWCNTX(arg>>TypeInstruction.Opcode);                     break;

            default:               break;
        }
        if(isa!=null)
        {
           isa.Decode(arg);
           str=  isa.Log();
        }

        return str;
    }

}
