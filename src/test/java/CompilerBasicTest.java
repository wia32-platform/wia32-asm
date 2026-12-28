import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

import ASM_3osheet.CPU.ImmediateType;
import ASM_3osheet.CPU.TypeInstruction;
import ASM_3osheet.Compile.CompileException;
import ASM_3osheet.ISA.Register1ValueDirective;
import ASM_3osheet.ISA.RR4bitImmediate;
import ASM_3osheet.ISA.RR5bitImmediate;
import ASM_3osheet.ISA.RegisterBitLabel;
import ASM_3osheet.Types.DirectiveParameter;
import ASM_3osheet.Types.ImmediateOperand;

class CompilerBasicTest {

        @Test
    void JISBIT()
    {
        int RA=7;
        int BIT=28;
        int Address = -16;
        RegisterBitLabel jmp = new RegisterBitLabel(TypeInstruction.JISBIT,RA,BIT,new ImmediateOperand(Address,ImmediateType.Address),null);
        int jmpbin = jmp.Bin();
        int expected = (TypeInstruction.JISBIT << TypeInstruction.Opcode) | (RA<<TypeInstruction.RA4bit)|(BIT << TypeInstruction.BitNum) |(1 << TypeInstruction.JmpiNegative14) | 16;
        assertEquals(expected, jmpbin);
    }

    @Test
    void JISMASK()
    {
        int RA=5;
        int RB=6;
        int Address = -164;
        RR4bitImmediate jmp = new RR4bitImmediate(TypeInstruction.JISMSK,RA,RB,new ImmediateOperand(Address,ImmediateType.Address), null);
        int jmpbin = jmp.Bin();
        int expected = (TypeInstruction.JISMSK << TypeInstruction.Opcode) | (RA<<TypeInstruction.RA4bit)| (RB<<TypeInstruction.RB4bit)|(1 << TypeInstruction.JMPInnerNegative) | 164;
        assertEquals(expected, jmpbin);
    }

    // Signed immediates of MOVI / ADDI / SUBI / MULI / DIVI:  | opcode | RA | S | magnitude(18) |

    private static int signMagnitude(int type, int ra, boolean negative, int magnitude)
    {
        return (type << TypeInstruction.Opcode) | (ra << TypeInstruction.RA5bit)
             | ((negative ? 1 : 0) << TypeInstruction.SignedDataImmediate) | magnitude;
    }

    @Test
    void MOVINegativeImmediate()
    {
        Register1ValueDirective movi = new Register1ValueDirective(TypeInstruction.MOVI, 1, -5, null);
        assertEquals(signMagnitude(TypeInstruction.MOVI, 1, true, 5), movi.Bin());
    }

    @Test
    void MOVIPositiveImmediateIsUnchanged()
    {
        Register1ValueDirective movi = new Register1ValueDirective(TypeInstruction.MOVI, 3, 30000, null);
        assertEquals(signMagnitude(TypeInstruction.MOVI, 3, false, 30000), movi.Bin());
    }

    @Test
    void MOVIZeroHasNoSignBit()
    {
        Register1ValueDirective movi = new Register1ValueDirective(TypeInstruction.MOVI, 2, 0, null);
        assertEquals(signMagnitude(TypeInstruction.MOVI, 2, false, 0), movi.Bin());
    }

    @Test
    void SignedImmediateAllInstructions()
    {
        int[] types = { TypeInstruction.ADDI, TypeInstruction.SUBI, TypeInstruction.MULI, TypeInstruction.DIVI };
        for (int type : types)
        {
            Register1ValueDirective instr = new Register1ValueDirective(type, 7, -123, null);
            assertEquals(signMagnitude(type, 7, true, 123), instr.Bin());
        }
    }

    @Test
    void SignedImmediateLimits()
    {
        int max = Register1ValueDirective.MAX_MAGNITUDE;           // 262143
        assertEquals(262143, max);
        assertEquals(signMagnitude(TypeInstruction.MOVI, 1, false, max),
                     new Register1ValueDirective(TypeInstruction.MOVI, 1,  max, null).Bin());
        assertEquals(signMagnitude(TypeInstruction.MOVI, 1, true,  max),
                     new Register1ValueDirective(TypeInstruction.MOVI, 1, -max, null).Bin());
    }

    @Test
    void SignedImmediateOutOfRange()
    {
        int max = Register1ValueDirective.MAX_MAGNITUDE;
        assertThrows(CompileException.class, () -> new Register1ValueDirective(TypeInstruction.MOVI, 1,  max + 1, null).Bin());
        assertThrows(CompileException.class, () -> new Register1ValueDirective(TypeInstruction.MOVI, 1, -max - 1, null).Bin());
        assertThrows(CompileException.class, () -> new Register1ValueDirective(TypeInstruction.ADDI, 1, Integer.MIN_VALUE, null).Bin());
    }

    @Test
    void SignedImmediateDecodeRoundTrip()
    {
        int[] values = { 0, 1, -1, 5, -5, 30000, -30000, 262143, -262143 };
        for (int value : values)
        {
            int bin = new Register1ValueDirective(TypeInstruction.MOVI, 9, value, null).Bin();
            Register1ValueDirective decoded = new Register1ValueDirective(TypeInstruction.MOVI);
            decoded.Decode(bin);
            assertEquals(9, (int) decoded.RA);
            assertEquals(value, decoded.Value);
        }
    }
}
