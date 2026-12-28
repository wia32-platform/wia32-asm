// SPDX-License-Identifier: (GPL-3.0-only WITH LicenseRef-Compiler-Runtime-Exception) OR LicenseRef-Commercial
package ASM_3osheet.CPU;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class TypeInstruction {

    static
    {
        Map<String, Integer> basetype = new HashMap<>(160);
        basetype.put("byte",    1);
        basetype.put("word",    2);
        basetype.put("dword",   4);
        basetype.put("long",    8);
        basetype.put("pointer", 4);
        basetype.put("real",    4);
    }

    public static final int R0 = 0, R1 = 1, R2 = 2, R3 = 3;
    public static final int R4 = 4, R5 = 5, R6 = 6, R7 = 7;
    public static final int CNXT = 8, PC = 9, FP = 10, SP = 11, LP = 12;
    public static final int R13 = 13, R14 = 14, R15 = 15;
    public static final int R16 = 16, R17 = 17, R18 = 18;
    public static final int R19 = 19;
    public static final int R20 = 20, R21 = 21, R22 = 22;
    public static final int R23 = 23, R24 = 24, R25 = 25;
    public static final int R26 = 26, R27 = 27, R28 = 28;
    public static final int R29 = 29, R30 = 30, R31 = 31;

    public static final int Opcode = 24;
    public static final int RA4bit = 20;
    public static final int RB4bit = 16;
    public static final int RC4bit = 12;
    public static final int RA5bit = 19;
    public static final int RB5bit = 14;
    public static final int RC5bit = 9;
    public static final int SLDIncrement = 13;
    public static final int SLDecrement = 12;
    public static final int JMPInnerNegative = 15;
    public static final int JMPInnerNegative16 = 16;
    public static final int CodeOperation = 20;
    public static final int BinnerShift = 16;
    public static final int BitNum= 15;
    public static final int JmpiNegative= 23;
    public static final int JmpiNegative14= 14;
    public static final int SignedWideImmediate = 19;
    public static final int SignedDataImmediate = 18;

    public static final int JTrueFalse= 19;

public static final int NOP=0;
public static final int ADDRH=1;
public static final int ADDRL=2;

public static final int LDR=3;
public static final int LDW=4;
public static final int LDB=5;
public static final int LDRI=6;
public static final int LDWI=7;
public static final int LDBI=8;
public static final int LDPHY=9;
public static final int SDR=10;
public static final int SDW=11;
public static final int SDB=12;
public static final int SDRI=13;
public static final int SDWI=14;
public static final int SDBI=15;
public static final int SDPHY=16;

public static final int AND=17;
public static final int ANDI=18;
public static final int ANDM=19;
public static final int NANDM=20;
public static final int OR=21;
public static final int ORI=22;
public static final int ORM=23;
public static final int XOR=24;
public static final int XORI=25;
public static final int XORM=26;
public static final int NOT=27;
public static final int SHL=28;
public static final int SHLI=29;
public static final int SHR=30;
public static final int SHRI=31;
public static final int SAR=32;
public static final int SARI=33;
public static final int SBIT=34;
public static final int CBIT=35;
public static final int RBIT=36;

public static final int ADD=37;
public static final int ADDI=38;
public static final int ADDM=39;
public static final int SUB=40;
public static final int SUBI=41;
public static final int SUBM=42;
public static final int MUL=43;
public static final int MULI=44;
public static final int MULM=45;
public static final int DIV=46;
public static final int DIVI=47;
public static final int DIVM=48;
public static final int ADDF=49;
public static final int ADDFI=50;
public static final int ADDFM=51;
public static final int SUBF=52;
public static final int SUBFI=53;
public static final int SUBFM=54;
public static final int MULF=55;
public static final int MULFI=56;
public static final int MULFM=57;
public static final int DIVF=58;
public static final int DIVFI=59;
public static final int DIVFM=60;

public static final int MOV=61;
public static final int MOVI=62;
public static final int MOVF=63;
public static final int MOVIF=64;
public static final int MOVRF=65;
public static final int MOVFR=66;
public static final int MOVARR=67;
public static final int JMPI=68;
public static final int JMP=69;
public static final int JTRUE=70;
public static final int JFLSE=71;
public static final int JISBIT=72;
public static final int JNOBIT=73;
public static final int JISMSK=74;
public static final int JNEQL=75;
public static final int JGRE=76;
public static final int JGREF=77;
public static final int JGEQ=78;
public static final int JGEQF=79;
public static final int JLEQ=80;
public static final int JLEQF=81;
public static final int RWCNTX=82;
public static final int PUSH=83;
public static final int POP=84;
public static final int CALL=85;
public static final int RET=86;
public static final int EXTFN=87;
public static final int MODE=88;

public static final int GET_CONTEXT_FROM_MEMORY=0;
public static final int SET_CONTEXT_TO_MEMORY=1;
public static final int GETSTATUS=2;
public static final int SETSTATUS=3;
public static final int PSHR=4;
public static final int POPR=5;

    public static final Map<String, Integer>                  TYPE_MAP;
    public static final Map<Integer,InstructionGroup>        GROUP_MAP;
    public static final Map<Integer, String>          REVERSE_TYPE_MAP;

    static
    {
        Map<Integer,InstructionGroup> groupmap = new HashMap<>(160);
        Map<String, Integer> map = new HashMap<>(160);
        map.put("NOP", NOP);

        map.put("ADDRH", ADDRH);
        map.put("ADDRL", ADDRL);

        map.put("LDR", LDR);
        map.put("LDW", LDW);
        map.put("LDB", LDB);

        map.put("LDRI", LDRI);
        map.put("LDWI", LDWI);
        map.put("LDBI", LDBI);
        map.put("LDPHY", LDPHY);

        map.put("SDR", SDR);
        map.put("SDW", SDW);
        map.put("SDB", SDB);

        map.put("SDRI", SDRI);
        map.put("SDWI", SDWI);
        map.put("SDBI", SDBI);
        map.put("SDPHY", SDPHY);
        map.put("AND", AND);
        map.put("ANDI", ANDI);
        map.put("ANDM", ANDM);
        map.put("NANDM", NANDM);
        map.put("OR", OR);
        map.put("ORI", ORI);
        map.put("ORM", ORM);
        map.put("XOR", XOR);
        map.put("XORI", XORI);
        map.put("XORM", XORM);
        map.put("NOT", NOT);
        map.put("SHL", SHL);
        map.put("SHLI", SHLI);
        map.put("SHR", SHR);
        map.put("SHRI", SHRI);
        map.put("SAR", SAR);
        map.put("SARI", SARI);
        map.put("SBIT", SBIT);
        map.put("CBIT", CBIT);
        map.put("RBIT", RBIT);
        map.put("ADD", ADD);
        map.put("ADDI", ADDI);
        map.put("ADDM", ADDM);
        map.put("SUB", SUB);
        map.put("SUBI", SUBI);
        map.put("SUBM", SUBM);
        map.put("MUL", MUL);
        map.put("MULI", MULI);
        map.put("MULM", MULM);
        map.put("DIV", DIV);
        map.put("DIVI", DIVI);
        map.put("DIVM", DIVM);
        map.put("ADDF", ADDF);
        map.put("ADDFI", ADDFI);
        map.put("SUBF", SUBF);
        map.put("SUBFI", SUBFI);
        map.put("MULF", MULF);
        map.put("MULFI", MULFI);
        map.put("DIVF", DIVF);
        map.put("DIVFI", DIVFI);
        map.put("MOV", MOV);
        map.put("MOVI", MOVI);
        map.put("MOVF", MOVF);
        map.put("MOVIF", MOVIF);
        map.put("MOVRF", MOVRF);
        map.put("MOVFR", MOVFR);
        map.put("MOVARR", MOVARR);
        map.put("JMPI", JMPI);
        map.put("JMP", JMP);
        map.put("JTRUE", JTRUE);
        map.put("JFLSE", JFLSE);
        map.put("JISBIT", JISBIT);
        map.put("JNOBIT", JNOBIT);
        map.put("JISMSK", JISMSK);
        map.put("JNEQL", JNEQL);
        map.put("JGRE", JGRE);
        map.put("JGREF", JGREF);
        map.put("JGEQ", JGEQ);
        map.put("JGEQF", JGEQF);
        map.put("JLEQ", JLEQ);
        map.put("JLEQF", JLEQF);
        map.put("RWCNTX", RWCNTX);
        map.put("PUSH", PUSH);
        map.put("POP", POP);
        map.put("CALL", CALL);
        map.put("RET", RET);
        map.put("EXTFN", EXTFN);
        map.put("MODE", MODE);

        // Group: Registers3
        groupmap.put(NOP,    InstructionGroup.Registers3);
        groupmap.put(LDPHY,  InstructionGroup.Registers3);
        groupmap.put(SDPHY,  InstructionGroup.Registers3);
        groupmap.put(ADD,    InstructionGroup.Registers3);
        groupmap.put(SUB,    InstructionGroup.Registers3);
        groupmap.put(MUL,    InstructionGroup.Registers3);
        groupmap.put(DIV,    InstructionGroup.Registers3);
        groupmap.put(ADDF,   InstructionGroup.Registers3);
        groupmap.put(SUBF,   InstructionGroup.Registers3);
        groupmap.put(MULF,   InstructionGroup.Registers3);
        groupmap.put(DIVF,   InstructionGroup.Registers3);
        groupmap.put(AND,    InstructionGroup.Registers3);
        groupmap.put(OR,     InstructionGroup.Registers3);
        groupmap.put(XOR,    InstructionGroup.Registers3);
        groupmap.put(NOT,    InstructionGroup.Registers3);
        groupmap.put(SHL,    InstructionGroup.Registers3);
        groupmap.put(SHR,    InstructionGroup.Registers3);
        groupmap.put(SAR,    InstructionGroup.Registers3);
        groupmap.put(MOV,    InstructionGroup.Registers3);
        groupmap.put(MOVF,   InstructionGroup.Registers3);
        groupmap.put(MOVRF,  InstructionGroup.Registers3);
        groupmap.put(MOVFR,  InstructionGroup.Registers3);
        groupmap.put(MOVARR, InstructionGroup.Registers3);
        groupmap.put(JMP,    InstructionGroup.Registers3);
        groupmap.put(PUSH,   InstructionGroup.Registers3);
        groupmap.put(POP,    InstructionGroup.Registers3);
        groupmap.put(EXTFN,  InstructionGroup.Registers3);

        // Group: Registers2ValueDirective
        groupmap.put(LDR,    InstructionGroup.RR5bitImmediate);
        groupmap.put(LDW,    InstructionGroup.RR5bitImmediate);
        groupmap.put(LDB,    InstructionGroup.RR5bitImmediate);
        groupmap.put(SDR,    InstructionGroup.RR5bitImmediate);
        groupmap.put(SDW,    InstructionGroup.RR5bitImmediate);
        groupmap.put(SDB,    InstructionGroup.RR5bitImmediate);

        // Group: RegisterImmediateVar
        groupmap.put(ADDRH,  InstructionGroup.RegisterWideImmediate);
        groupmap.put(ADDRL,  InstructionGroup.RegisterWideImmediate);
        groupmap.put(LDRI,   InstructionGroup.RegisterWideImmediate);
        groupmap.put(LDWI,   InstructionGroup.RegisterWideImmediate);
        groupmap.put(LDBI,   InstructionGroup.RegisterWideImmediate);
        groupmap.put(SDRI,   InstructionGroup.RegisterWideImmediate);
        groupmap.put(SDWI,   InstructionGroup.RegisterWideImmediate);
        groupmap.put(SDBI,   InstructionGroup.RegisterWideImmediate);
        groupmap.put(ADDM,   InstructionGroup.RegisterWideImmediate);
        groupmap.put(SUBM,   InstructionGroup.RegisterWideImmediate);
        groupmap.put(MULM,   InstructionGroup.RegisterWideImmediate);
        groupmap.put(DIVM,   InstructionGroup.RegisterWideImmediate);
        groupmap.put(ANDM,   InstructionGroup.RegisterWideImmediate);
        groupmap.put(NANDM,   InstructionGroup.RegisterWideImmediate);
        groupmap.put(ORM,    InstructionGroup.RegisterWideImmediate);
        groupmap.put(XORM,   InstructionGroup.RegisterWideImmediate);

        // Group: Register1ValueDirective
        groupmap.put(ADDI,   InstructionGroup.Register1ValueDirective);
        groupmap.put(SUBI,   InstructionGroup.Register1ValueDirective);
        groupmap.put(MULI,   InstructionGroup.Register1ValueDirective);
        groupmap.put(DIVI,   InstructionGroup.Register1ValueDirective);
        groupmap.put(MOVI,   InstructionGroup.Register1ValueDirective);

        // Group: RegisterValueF
        groupmap.put(ADDFI,  InstructionGroup.RegisterValueF);
        groupmap.put(SUBFI,  InstructionGroup.RegisterValueF);
        groupmap.put(MULFI,  InstructionGroup.RegisterValueF);
        groupmap.put(DIVFI,  InstructionGroup.RegisterValueF);
        groupmap.put(MOVIF,  InstructionGroup.RegisterValueF);

        // Group: RegisterShiftValue
        groupmap.put(ANDI,   InstructionGroup.RegisterShiftValue);
        groupmap.put(ORI,    InstructionGroup.RegisterShiftValue);
        groupmap.put(XORI,   InstructionGroup.RegisterShiftValue);
        groupmap.put(SHLI,   InstructionGroup.RegisterShiftValue);
        groupmap.put(SHRI,   InstructionGroup.RegisterShiftValue);
        groupmap.put(SARI,   InstructionGroup.RegisterShiftValue);

        // Group: RegisterBitLabel
        groupmap.put(SBIT,   InstructionGroup.RegisterShiftValue);
        groupmap.put(CBIT,   InstructionGroup.RegisterShiftValue);
        groupmap.put(RBIT,   InstructionGroup.RegisterShiftValue);
        groupmap.put(JISBIT, InstructionGroup.RegisterBitLabel);
        groupmap.put(JNOBIT, InstructionGroup.RegisterBitLabel);

        // Group: OpcodeImmediateLab
        groupmap.put(JMPI,   InstructionGroup.OpcodeWideImmediate);
        groupmap.put(CALL,   InstructionGroup.OpcodeWideImmediate);
        groupmap.put(RET,    InstructionGroup.OpcodeWideImmediate);

        // Group: RegisterImmediateLabel
        groupmap.put(JTRUE,  InstructionGroup.RegisterWideImmediate);
        groupmap.put(JFLSE,  InstructionGroup.RegisterWideImmediate);

        // Group: Register2ImmediateLab
        groupmap.put(JISMSK, InstructionGroup.RR4bitImmediate);
        groupmap.put(JNEQL,  InstructionGroup.RR4bitImmediate);
        groupmap.put(JGRE,   InstructionGroup.RR4bitImmediate);
        groupmap.put(JGREF,  InstructionGroup.RR4bitImmediate);
        groupmap.put(JGEQ,   InstructionGroup.RR4bitImmediate);
        groupmap.put(JGEQF,  InstructionGroup.RR4bitImmediate);
        groupmap.put(JLEQ,   InstructionGroup.RR4bitImmediate);
        groupmap.put(JLEQF,  InstructionGroup.RR4bitImmediate);

        groupmap.put(RWCNTX, InstructionGroup.RWCNTX);
        groupmap.put(MODE,  InstructionGroup.OpcodeWideImmediate);

        TYPE_MAP = Collections.unmodifiableMap(map);
        GROUP_MAP = Collections.unmodifiableMap(groupmap);

        Map<Integer, String> reverseMap = new HashMap<>(160);
        for (Map.Entry<String, Integer> entry : map.entrySet()) {
            reverseMap.put(entry.getValue(), entry.getKey());
        }
        REVERSE_TYPE_MAP = Collections.unmodifiableMap(reverseMap);
    }

    public static String getName(int type) {
        String mnemonic = REVERSE_TYPE_MAP.get(type);
        if(mnemonic==null)
        {
            String f="";
        }
        return mnemonic != null ? mnemonic : "UNKNOWN";
    }

}
