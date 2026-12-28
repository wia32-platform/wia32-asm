// SPDX-License-Identifier: (GPL-3.0-only WITH LicenseRef-Compiler-Runtime-Exception) OR LicenseRef-Commercial
package ASM_3osheet.ANTRL.Visitor;

import java.util.List;

import ASM_3osheet.ANTRL.Instruction.ASM;
import ASM_3osheet.ANTRL.Instruction.ASM.LineContext;
import ASM_3osheet.ANTRL.Instruction.ASMBaseVisitor;
import ASM_3osheet.ANTRL.Visitor.ASMExpressionVisitor.MemoryInstructionData;
import ASM_3osheet.CPU.ImmediateType;
import ASM_3osheet.CPU.TypeInstruction;
import ASM_3osheet.Compile.CompileException;
import ASM_3osheet.ISA.ISA;
import ASM_3osheet.ISA.OpcodeWideImmediate;
import ASM_3osheet.ISA.REGISTER;
import ASM_3osheet.ISA.RR4bitImmediate;
import ASM_3osheet.ISA.RR5bitImmediate;
import ASM_3osheet.ISA.RWCNTX;
import ASM_3osheet.ISA.Register1ValueDirective;
import ASM_3osheet.ISA.RegisterBitLabel;
import ASM_3osheet.ISA.RegisterWideImmediate;
import ASM_3osheet.ISA.RegisterShiftValue;
import ASM_3osheet.ISA.RegisterValueF;
import ASM_3osheet.ISA.Registers3;
import ASM_3osheet.Memory.AddressManager;
import ASM_3osheet.Types.DataValue;
import ASM_3osheet.Types.DirectiveParameter;
import ASM_3osheet.Types.ImmediateOperand;
import ASM_3osheet.Types.InnerValueF;

public class ASMCommandVisitor extends ASMBaseVisitor<ISA> {
    private final AddressManager addressManager;
    private final ASMExpressionVisitor exprVisitor;
    private final ASM_3osheet.TypeVariable.SymbolTable symbolTable;
    private final List<ISA> instrlist;
    private final List<DataValue> datainit;

    public ASMCommandVisitor(

        List<ISA> instrlist,

        ASM_3osheet.TypeVariable.SymbolTable symbolTable,

        List<DataValue> datainit

    )
    {
        this.datainit=datainit;
        this.instrlist=instrlist;
        this.symbolTable = symbolTable;
        this.addressManager = new AddressManager(symbolTable);
        this.exprVisitor = new ASMExpressionVisitor(symbolTable);
    }

     @Override
    public ISA visitProgramBlock(ASM.ProgramBlockContext ctx)
    {
        List<LineContext> list = ctx.line();

        if (list!= null)
        {

            for (ASM.LineContext lineCtx : list)
            {

                ISA instr = visitLine(lineCtx);

                if (instr != null)
                {

                    instrlist.add(instr);

                    instr.numLine = lineCtx.getStart().getLine();

                    if(lineCtx.labelDef()!=null)
                    {
                        String str      =                             lineCtx.labelDef().getText();
                        instr.codeLabel = new ImmediateOperand(str.replace(":",""), ImmediateType.Symbol);
                        symbolTable.addLabel(instr);
                    }
                }
            }
        }
        return null;
    }

    @Override
    public ISA visitNop(ASM.NopContext ctx) {
        Registers3 instr = new Registers3(TypeInstruction.NOP,0,0,0,0);
        instr.txtLine = ctx.getText();

        return instr;
    }

    @Override
    public ISA visitAddrh(ASM.AddrhContext ctx) {
        ASMExpressionVisitor.ImmediateAddress data = exprVisitor.parseImmediateAddress(ctx.register(), ctx.INT(), ctx.complexId(),ctx.directive(),addressManager);
        RegisterWideImmediate instr = new RegisterWideImmediate(TypeInstruction.ADDRH,data.ra, data.immediateOperand, symbolTable,datainit);
        instr.txtLine = ctx.getText();
        return instr;
    }
        @Override
    public ISA visitAddrl(ASM.AddrlContext ctx) {
        ASMExpressionVisitor.ImmediateAddress data = exprVisitor.parseImmediateAddress(ctx.register(), ctx.INT(), ctx.complexId(),ctx.directive(),addressManager);
        RegisterWideImmediate instr = new RegisterWideImmediate(TypeInstruction.ADDRL,data.ra, data.immediateOperand,  symbolTable,datainit);
        instr.txtLine = ctx.getText();
        return instr;
    }

    /** The operands after the two registers of LDR/LDW/LDB/SDR/SDW/SDB: a number or a directive and ++ / -- in either order. */
    private ASMExpressionVisitor.MemoryInstructionData parseMem(java.util.List<ASM.RegisterContext> registers, ASM.MemargContext m)
    {
        org.antlr.v4.runtime.tree.TerminalNode number = null, inc = null, dec = null;
        ASM.DirectiveContext directive = null;
        if (m != null)
        {
            ASM.OffsetContext o = m.offset();
            if (o != null)
            {
                if (o.INT() != null)       number = o.INT();
                if (o.directive() != null) directive = o.directive();
            }
            ASM.StepopContext st = m.stepop();
            if (st != null)
            {
                if (st.INCREMENT() != null) inc = st.INCREMENT();
                if (st.DECREMENT() != null) dec = st.DECREMENT();
            }
        }
        return exprVisitor.parseMemoryData(registers, number, directive, inc, dec, addressManager);
    }

    private static boolean memHasNumber(ASM.MemargContext m)
    {
        if (m == null) return false;
        return m.offset() != null && m.offset().INT() != null;
    }

    @Override
    public ISA visitLdr(ASM.LdrContext ctx)
    {
       MemoryInstructionData mid = parseMem(ctx.register(),ctx.memarg());
       RR5bitImmediate ldr = new RR5bitImmediate(TypeInstruction.LDR,mid.ra, mid.rb,mid.isIncrement, mid.isDecrement,mid.value, mid.directiveParameter);
       ldr.txtLine = ctx.getText();
       ldr.hasValue = memHasNumber(ctx.memarg());
       return ldr;
    }
        @Override
    public ISA visitLdw(ASM.LdwContext ctx)
    {
       MemoryInstructionData mid = parseMem(ctx.register(),ctx.memarg());
       RR5bitImmediate ldr = new RR5bitImmediate(TypeInstruction.LDW,mid.ra, mid.rb,mid.isIncrement, mid.isDecrement,mid.value, mid.directiveParameter);
       ldr.txtLine = ctx.getText();
       ldr.hasValue = memHasNumber(ctx.memarg());
       return ldr;
    }

    @Override
    public ISA visitLdb(ASM.LdbContext ctx)
    {
       MemoryInstructionData mid = parseMem(ctx.register(),ctx.memarg());
       RR5bitImmediate ldr = new RR5bitImmediate(TypeInstruction.LDB,mid.ra, mid.rb,mid.isIncrement, mid.isDecrement,mid.value, mid.directiveParameter);
       ldr.txtLine = ctx.getText();
       ldr.hasValue = memHasNumber(ctx.memarg());
       return ldr;
    }
        @Override
    public ISA visitSdr(ASM.SdrContext ctx)
    {
       MemoryInstructionData mid = parseMem(ctx.register(),ctx.memarg());
       RR5bitImmediate ldr = new RR5bitImmediate(TypeInstruction.SDR,mid.ra, mid.rb,mid.isIncrement, mid.isDecrement,mid.value, mid.directiveParameter);
       ldr.txtLine = ctx.getText();
       ldr.hasValue = memHasNumber(ctx.memarg());
       return ldr;
    }
        @Override
    public ISA visitSdw(ASM.SdwContext ctx)
    {
       MemoryInstructionData mid = parseMem(ctx.register(),ctx.memarg());
       RR5bitImmediate ldr = new RR5bitImmediate(TypeInstruction.SDW,mid.ra, mid.rb,mid.isIncrement, mid.isDecrement,mid.value, mid.directiveParameter);
       ldr.txtLine = ctx.getText();
       ldr.hasValue = memHasNumber(ctx.memarg());
       return ldr;
    }

    @Override
    public ISA visitSdb(ASM.SdbContext ctx)
    {
       MemoryInstructionData mid = parseMem(ctx.register(),ctx.memarg());
       RR5bitImmediate ldr = new RR5bitImmediate(TypeInstruction.SDB,mid.ra, mid.rb,mid.isIncrement, mid.isDecrement,mid.value, mid.directiveParameter);
       ldr.txtLine = ctx.getText();
       ldr.hasValue = memHasNumber(ctx.memarg());
       return ldr;
    }

    @Override
    public ISA visitLdri(ASM.LdriContext ctx) {
        ASMExpressionVisitor.ImmediateAddress data = exprVisitor.parseImmediateAddress (ctx.register(), ctx.INT(), ctx.complexId(), null,null);
        RegisterWideImmediate instr = new RegisterWideImmediate(TypeInstruction.LDRI,data.ra, data.immediateOperand,  symbolTable,datainit);
        instr.txtLine = ctx.getText();
        return instr;
    }

    @Override
    public ISA visitLdwi(ASM.LdwiContext ctx) {
        ASMExpressionVisitor.ImmediateAddress data = exprVisitor.parseImmediateAddress(ctx.register(), ctx.INT(), ctx.complexId(),null,null);
        RegisterWideImmediate instr = new RegisterWideImmediate(TypeInstruction.LDWI,data.ra, data.immediateOperand,  symbolTable,datainit);
        instr.txtLine = ctx.getText();
        return instr;
    }

    @Override
    public ISA visitLdbi(ASM.LdbiContext ctx) {
        ASMExpressionVisitor.ImmediateAddress data = exprVisitor.parseImmediateAddress(ctx.register(), ctx.INT(), ctx.complexId(),null,null);
        RegisterWideImmediate instr = new RegisterWideImmediate(TypeInstruction.LDBI,data.ra, data.immediateOperand,  symbolTable,datainit);
        instr.txtLine = ctx.getText();
        return instr;
    }

    @Override
    public ISA visitSdri(ASM.SdriContext ctx) {
        ASMExpressionVisitor.ImmediateAddress data = exprVisitor.parseImmediateAddress(ctx.register(), ctx.INT(), ctx.complexId(),null,null);
        RegisterWideImmediate instr = new RegisterWideImmediate(TypeInstruction.SDRI,data.ra, data.immediateOperand,  symbolTable,datainit);
        instr.txtLine = ctx.getText();
        return instr;
    }

    @Override
    public ISA visitSdwi(ASM.SdwiContext ctx) {
        ASMExpressionVisitor.ImmediateAddress data = exprVisitor.parseImmediateAddress(ctx.register(), ctx.INT(), ctx.complexId(),null,null);

        RegisterWideImmediate instr = new RegisterWideImmediate(TypeInstruction.SDWI,data.ra, data.immediateOperand,  symbolTable,datainit);
        instr.txtLine = ctx.getText();
        return instr;
    }

    @Override
    public ISA visitSdbi(ASM.SdbiContext ctx) {
        ASMExpressionVisitor.ImmediateAddress data = exprVisitor.parseImmediateAddress(ctx.register(), ctx.INT(), ctx.complexId(),null,null);
        RegisterWideImmediate instr = new RegisterWideImmediate(TypeInstruction.SDBI,data.ra, data.immediateOperand,  symbolTable,datainit);
        instr.txtLine = ctx.getText();
        return instr;
    }

    @Override
    public ISA visitLdphy(ASM.LdphyContext ctx) {
        int[] r = exprVisitor.parseRegisters(ctx.register());
        Registers3 instr = new Registers3(TypeInstruction.LDPHY, r[0], r[1],0,0);
        instr.txtLine = ctx.getText();
        return instr;
    }

    @Override
    public ISA visitSdphy(ASM.SdphyContext ctx) {
        int[] r = exprVisitor.parseRegisters(ctx.register());
        Registers3 instr = new Registers3(TypeInstruction.SDPHY, r[0], r[1],0,0);
        instr.txtLine = ctx.getText();
        return instr;
    }

    @Override
    public ISA visitAdd_(ASM.Add_Context ctx) {
        int[] r = exprVisitor.parseRegisters(ctx.register());
        if (r.length < 3) throw new CompileException("ADD instruction requires 3 registers");
        Registers3 instr = new Registers3(TypeInstruction.ADD, r[0], r[1], r[2],0);
        instr.txtLine = ctx.getText();
        return instr;
    }

    @Override
    public ISA visitAddi(ASM.AddiContext ctx) {
        ASMExpressionVisitor.RegisterInnerBuilder data = exprVisitor.parseITypeData(ctx.signedInt(), ctx.register(), ctx.directive(), addressManager);
        Register1ValueDirective instr = new Register1ValueDirective(TypeInstruction.ADDI,data.ra, data.value, data.directiveParameter);
        instr.txtLine = ctx.getText();
        return instr;
    }

    @Override
    public ISA visitAddm(ASM.AddmContext ctx) {
        ASMExpressionVisitor.ImmediateAddress data = exprVisitor.parseImmediateAddress(ctx.register(), ctx.INT(), ctx.complexId(),null,null);
        RegisterWideImmediate instr = new RegisterWideImmediate(TypeInstruction.ADDM,data.ra, data.immediateOperand,  symbolTable,datainit);
        instr.txtLine = ctx.getText();
        return instr;
    }

    @Override
    public ISA visitSub_(ASM.Sub_Context ctx) {
        int[] r = exprVisitor.parseRegisters(ctx.register());
        if (r.length < 3) throw new CompileException("SUB instruction requires 3 registers");
        Registers3 instr = new Registers3(TypeInstruction.SUB, r[0], r[1], r[2],0);
        instr.txtLine = ctx.getText();
        return instr;
    }

    @Override
    public ISA visitSubi(ASM.SubiContext ctx) {
        ASMExpressionVisitor.RegisterInnerBuilder data = exprVisitor.parseITypeData(ctx.signedInt(), ctx.register(), ctx.directive(), addressManager);
        Register1ValueDirective instr = new Register1ValueDirective(TypeInstruction.SUBI,data.ra, data.value, data.directiveParameter);
        instr.txtLine = ctx.getText();
        return instr;
    }

    @Override
    public ISA visitSubm(ASM.SubmContext ctx) {
        ASMExpressionVisitor.ImmediateAddress data = exprVisitor.parseImmediateAddress(ctx.register(), ctx.INT(), ctx.complexId(),null,null);
        RegisterWideImmediate instr = new RegisterWideImmediate(TypeInstruction.SUBM,data.ra, data.immediateOperand,  symbolTable,datainit);
        instr.txtLine = ctx.getText();
        return instr;
    }

    @Override
    public ISA visitMul_(ASM.Mul_Context ctx) {
        int[] r = exprVisitor.parseRegisters(ctx.register());
        if (r.length < 3) throw new CompileException("MUL instruction requires 3 registers");
        Registers3 instr = new Registers3(TypeInstruction.MUL, r[0], r[1], r[2],0);
        instr.txtLine = ctx.getText();
        return instr;
    }

    @Override
    public ISA visitMuli(ASM.MuliContext ctx) {
        ASMExpressionVisitor.RegisterInnerBuilder data = exprVisitor.parseITypeData(ctx.signedInt(), ctx.register(), ctx.directive(), addressManager);
        Register1ValueDirective instr = new Register1ValueDirective(TypeInstruction.MULI,data.ra, data.value, data.directiveParameter);
        instr.txtLine = ctx.getText();
        return instr;
    }

    @Override
    public ISA visitMulm(ASM.MulmContext ctx) {
        ASMExpressionVisitor.ImmediateAddress data = exprVisitor.parseImmediateAddress(ctx.register(), ctx.INT(), ctx.complexId(),null,null);
        RegisterWideImmediate instr = new RegisterWideImmediate(TypeInstruction.MULM,data.ra, data.immediateOperand,  symbolTable,datainit);
        instr.txtLine = ctx.getText();
        return instr;
    }

    @Override
    public ISA visitDiv_(ASM.Div_Context ctx) {
        int[] r = exprVisitor.parseRegisters(ctx.register());
        if (r.length < 3) throw new CompileException("DIV instruction requires 3 registers");
        Registers3 instr = new Registers3(TypeInstruction.DIV, r[0], r[1], r[2],0);
        instr.txtLine = ctx.getText();
        return instr;
    }

    @Override
    public ISA visitDivi(ASM.DiviContext ctx) {
        ASMExpressionVisitor.RegisterInnerBuilder data = exprVisitor.parseITypeData(ctx.signedInt(), ctx.register(), ctx.directive(), addressManager);
        Register1ValueDirective instr = new Register1ValueDirective(TypeInstruction.DIVI,data.ra, data.value, data.directiveParameter);
        instr.txtLine = ctx.getText();
        return instr;
    }

    @Override
    public ISA visitDivm(ASM.DivmContext ctx) {
        ASMExpressionVisitor.ImmediateAddress data = exprVisitor.parseImmediateAddress(ctx.register(), ctx.INT(), ctx.complexId(),null,null);
        RegisterWideImmediate instr = new RegisterWideImmediate(TypeInstruction.DIVM,data.ra, data.immediateOperand,  symbolTable,datainit);
        instr.txtLine = ctx.getText();
        return instr;
    }

    @Override
    public ISA visitAddf(ASM.AddfContext ctx) {
        int[] r = exprVisitor.parseRegisters(ctx.register());
        if (r.length < 3) throw new CompileException("ADDF instruction requires 3 registers");
        Registers3 instr = new Registers3(TypeInstruction.ADDF, r[0], r[1], r[2],0);
        instr.txtLine = ctx.getText();
        return instr;
    }

    @Override
    public ISA visitAddfi(ASM.AddfiContext ctx) {
        int ra = REGISTER.get(ctx.register().getText());
        InnerValueF innerValue = exprVisitor.parseInnerValueF(ctx.FLOAT());

        RegisterValueF instr = new RegisterValueF(TypeInstruction.ADDFI,ra, innerValue);
        instr.txtLine = ctx.getText();
        return instr;
    }

    @Override
    public ISA visitSubf(ASM.SubfContext ctx) {
        int[] r = exprVisitor.parseRegisters(ctx.register());
        if (r.length < 3) throw new CompileException("SUBF instruction requires 3 registers");
        Registers3 instr = new Registers3(TypeInstruction.SUBF,r[0], r[1], r[2],0);
        instr.txtLine = ctx.getText();
        return instr;
    }

    @Override
    public ISA visitSubfi(ASM.SubfiContext ctx) {
        int ra = REGISTER.get(ctx.register().getText());
        InnerValueF innerValue = exprVisitor.parseInnerValueF(ctx.FLOAT());

        RegisterValueF instr = new RegisterValueF(TypeInstruction.SUBFI,ra, innerValue);
        instr.txtLine = ctx.getText();
        return instr;
    }

    @Override
    public ISA visitMulf(ASM.MulfContext ctx) {
        int[] r = exprVisitor.parseRegisters(ctx.register());
        if (r.length < 3) throw new CompileException("MULF instruction requires 3 registers");
        Registers3 instr = new Registers3(TypeInstruction.MULF,r[0], r[1], r[2],0);
        instr.txtLine = ctx.getText();
        return instr;
    }

    @Override
    public ISA visitMulfi(ASM.MulfiContext ctx) {
        int ra = REGISTER.get(ctx.register().getText());
        InnerValueF innerValue = exprVisitor.parseInnerValueF(ctx.FLOAT());

        RegisterValueF instr = new RegisterValueF(TypeInstruction.MULFI,ra, innerValue);
        instr.txtLine = ctx.getText();
        return instr;
    }

    @Override
    public ISA visitDivf(ASM.DivfContext ctx) {
        int[] r = exprVisitor.parseRegisters(ctx.register());
        if (r.length < 3) throw new CompileException("DIVF instruction requires 3 registers");
        Registers3 instr = new Registers3(TypeInstruction.DIVF,r[0], r[1], r[2],0);
        instr.txtLine = ctx.getText();
        return instr;
    }

    @Override
    public ISA visitDivfi(ASM.DivfiContext ctx) {
        int ra = REGISTER.get(ctx.register().getText());
        InnerValueF innerValue = exprVisitor.parseInnerValueF(ctx.FLOAT());

        RegisterValueF instr = new RegisterValueF(TypeInstruction.DIVFI,ra, innerValue);
        instr.txtLine = ctx.getText();
        return instr;
    }

    @Override
    public ISA visitAnd_(ASM.And_Context ctx) {
        int[] r = exprVisitor.parseRegisters(ctx.register());
        if (r.length < 3) throw new CompileException("AND instruction requires 3 registers");
        Registers3 instr = new Registers3(TypeInstruction.AND, r[0], r[1], r[2],0);
        instr.txtLine = ctx.getText();
        return instr;
    }

    @Override
    public ISA visitAndi(ASM.AndiContext ctx) {
        ASMExpressionVisitor.ShiftInstructionData data = exprVisitor.parseShiftData(ctx.register(), ctx.INT());
        RegisterShiftValue instr = new RegisterShiftValue(TypeInstruction.ANDI,data.ra, data.shift, data.value);
        instr.txtLine = ctx.getText();
        return instr;
    }

    @Override
    public ISA visitAndm(ASM.AndmContext ctx) {
        ASMExpressionVisitor.ImmediateAddress data = exprVisitor.parseImmediateAddress(ctx.register(), ctx.INT(), ctx.complexId(),null,null);
        RegisterWideImmediate instr = new RegisterWideImmediate(TypeInstruction.ANDM,data.ra, data.immediateOperand,  symbolTable,datainit);
        instr.txtLine = ctx.getText();
        return instr;
    }

        @Override
    public ISA visitNandm(ASM.NandmContext ctx)  {
        ASMExpressionVisitor.ImmediateAddress data = exprVisitor.parseImmediateAddress(ctx.register(), ctx.INT(), ctx.complexId(),null,null);
        RegisterWideImmediate instr = new RegisterWideImmediate(TypeInstruction.NANDM,data.ra, data.immediateOperand,  symbolTable,datainit);
        instr.txtLine = ctx.getText();
        return instr;
    }

    @Override
    public ISA visitOr_(ASM.Or_Context ctx) {
        int[] r = exprVisitor.parseRegisters(ctx.register());
        if (r.length < 3) throw new CompileException("OR instruction requires 3 registers");
        Registers3 instr = new Registers3(TypeInstruction.OR, r[0], r[1], r[2],0);
        instr.txtLine = ctx.getText();
        return instr;
    }

    @Override
    public ISA visitOri(ASM.OriContext ctx) {
        ASMExpressionVisitor.ShiftInstructionData data = exprVisitor.parseShiftData(ctx.register(), ctx.INT());
        RegisterShiftValue instr = new RegisterShiftValue(TypeInstruction.ORI,data.ra, data.shift, data.value);
        instr.txtLine = ctx.getText();
        return instr;
    }

    @Override
    public ISA visitOrm(ASM.OrmContext ctx) {
        ASMExpressionVisitor.ImmediateAddress data = exprVisitor.parseImmediateAddress(ctx.register(), ctx.INT(), ctx.complexId(),null,null);
        RegisterWideImmediate instr = new RegisterWideImmediate(TypeInstruction.ORM,data.ra, data.immediateOperand,  symbolTable,datainit);
        instr.txtLine = ctx.getText();
        return instr;
    }

    @Override
    public ISA visitXor_(ASM.Xor_Context ctx) {
        int[] r = exprVisitor.parseRegisters(ctx.register());
        if (r.length < 3) throw new CompileException("XOR instruction requires 3 registers");
        Registers3 instr = new Registers3(TypeInstruction.XOR, r[0], r[1], r[2],0);
        instr.txtLine = ctx.getText();
        return instr;
    }

    @Override
    public ISA visitXori(ASM.XoriContext ctx) {
        ASMExpressionVisitor.ShiftInstructionData data = exprVisitor.parseShiftData(ctx.register(), ctx.INT());
        RegisterShiftValue instr = new RegisterShiftValue(TypeInstruction.XORI,data.ra, data.shift, data.value);
        instr.txtLine = ctx.getText();
        return instr;
    }

    @Override
    public ISA visitXorm(ASM.XormContext ctx) {
        ASMExpressionVisitor.ImmediateAddress data = exprVisitor.parseImmediateAddress(ctx.register(), ctx.INT(), ctx.complexId(),null,addressManager);
        RegisterWideImmediate instr = new RegisterWideImmediate(TypeInstruction.XORM,data.ra, data.immediateOperand,  symbolTable,datainit);
        instr.txtLine = ctx.getText();
        return instr;
    }

    @Override
    public ISA visitNot_(ASM.Not_Context ctx) {
        int[] r = exprVisitor.parseRegisters(ctx.register());
        if (r.length < 2) throw new CompileException("NOT instruction requires 2 registers");
        Registers3 instr = new Registers3(TypeInstruction.NOT,r[0], r[1],0,0);
        instr.txtLine = ctx.getText();
        return instr;
    }

    @Override
    public ISA visitShl(ASM.ShlContext ctx) {
        int[] r = exprVisitor.parseRegisters(ctx.register());
        if (r.length < 3) throw new CompileException("SHL instruction requires 3 registers");
        Registers3 instr = new Registers3(TypeInstruction.SHL, r[0], r[1], r[2],0);
        instr.txtLine = ctx.getText();
        return instr;
    }

    @Override
    public ISA visitShli(ASM.ShliContext ctx) {
        ASMExpressionVisitor.ShiftInstructionData data = exprVisitor.parseShiftData(ctx.register(), ctx.INT());
        RegisterShiftValue instr = new RegisterShiftValue(TypeInstruction.SHLI,data.ra, data.shift, data.value);
        instr.txtLine = ctx.getText();
        return instr;
    }

    @Override
    public ISA visitShr(ASM.ShrContext ctx) {
        int[] r = exprVisitor.parseRegisters(ctx.register());
        if (r.length < 3) throw new CompileException("SHR instruction requires 3 registers");
        Registers3 instr = new Registers3(TypeInstruction.SHR, r[0], r[1], r[2],0);
        instr.txtLine = ctx.getText();
        return instr;
    }

    @Override
    public ISA visitShri(ASM.ShriContext ctx) {
        ASMExpressionVisitor.ShiftInstructionData data = exprVisitor.parseShiftData(ctx.register(), ctx.INT());
        RegisterShiftValue instr = new RegisterShiftValue(TypeInstruction.SHRI,data.ra, data.shift, data.value);
        instr.txtLine = ctx.getText();
        return instr;
    }

    @Override
    public ISA visitSar(ASM.SarContext ctx) {
        int[] r = exprVisitor.parseRegisters(ctx.register());
        if (r.length < 3) throw new CompileException("SAR instruction requires 3 registers");
        Registers3 instr = new Registers3(TypeInstruction.SAR, r[0], r[1], r[2],0);
        instr.txtLine = ctx.getText();
        return instr;
    }

    @Override
    public ISA visitSari(ASM.SariContext ctx) {
        ASMExpressionVisitor.ShiftInstructionData data = exprVisitor.parseShiftData(ctx.register(), ctx.INT());
        RegisterShiftValue instr = new RegisterShiftValue(TypeInstruction.SARI,data.ra, data.shift, data.value);
        instr.txtLine = ctx.getText();
        return instr;
    }

    @Override
    public ISA visitSbit(ASM.SbitContext ctx) {
        ASMExpressionVisitor.BitInstructionData data = exprVisitor.parseBitData(ctx.register(), ctx.bit());
        RegisterShiftValue instr = new RegisterShiftValue(TypeInstruction.SBIT,data.ra, 0,data.bit);
        instr.txtLine = ctx.getText();
        return instr;
    }

    @Override
    public ISA visitCbit(ASM.CbitContext ctx) {
        ASMExpressionVisitor.BitInstructionData data = exprVisitor.parseBitData(ctx.register(), ctx.bit());
        RegisterShiftValue instr = new RegisterShiftValue(TypeInstruction.CBIT,data.ra, 0,data.bit);
        instr.txtLine = ctx.getText();
        return instr;
    }

    @Override
    public ISA visitRbit(ASM.RbitContext ctx) {
        ASMExpressionVisitor.BitInstructionData data = exprVisitor.parseBitData(ctx.register(), ctx.bit());
        RegisterShiftValue instr = new RegisterShiftValue(TypeInstruction.RBIT,data.ra, 0,data.bit);
        instr.txtLine = ctx.getText();
        return instr;
    }

    @Override
    public ISA visitMov(ASM.MovContext ctx) {
        int[] r = exprVisitor.parseRegisters(ctx.register());
        if (r.length < 2) throw new CompileException("MOV instruction requires at least 2 registers");
        Registers3 instr = new Registers3(TypeInstruction.MOV,r[0], r[1],0,0);
        instr.txtLine = ctx.getText();
        return instr;
    }

    @Override
    public ISA visitMovi(ASM.MoviContext ctx) {
        ASMExpressionVisitor.RegisterInnerBuilder data = exprVisitor.parseITypeData(ctx.signedInt(), ctx.register(), ctx.directive(), addressManager);
        Register1ValueDirective instr = new Register1ValueDirective(TypeInstruction.MOVI,data.ra, data.value, data.directiveParameter);
        instr.txtLine = ctx.getText();
        return instr;
    }

    @Override
    public ISA visitMovf(ASM.MovfContext ctx) {
        int[] r = exprVisitor.parseRegisters(ctx.register());
        if (r.length < 2) throw new CompileException("MOVF instruction requires at least 2 registers");
        Registers3 instr = new Registers3(TypeInstruction.MOVF,r[0], r[1],0,0);
        instr.txtLine = ctx.getText();
        return instr;
    }

        @Override
    public ISA visitMovif(ASM.MovifContext ctx)
    {
        int ra = REGISTER.get(ctx.register().getText());
        InnerValueF innerValue = exprVisitor.parseInnerValueF(ctx.FLOAT());
        RegisterValueF instr = new RegisterValueF(TypeInstruction.MOVIF,ra, innerValue);
        instr.txtLine = ctx.getText();
        return instr;
    }

    @Override
    public ISA visitMovrf(ASM.MovrfContext ctx) {
        int[] r = exprVisitor.parseRegisters(ctx.register());
        if (r.length < 2) throw new CompileException("MOVRF instruction requires at least 2 registers");
        Registers3 instr = new Registers3(TypeInstruction.MOVRF,r[0], r[1],0,0);
        instr.txtLine = ctx.getText();
        return instr;
    }

    @Override
    public ISA visitMovfr(ASM.MovfrContext ctx) {
        int[] r = exprVisitor.parseRegisters(ctx.register());
        if (r.length < 2) throw new CompileException("MOVFR instruction requires at least 2 registers");
        Registers3 instr = new Registers3(TypeInstruction.MOVFR,r[0], r[1],0,0);
        instr.txtLine = ctx.getText();
        return instr;
    }

    @Override
    public ISA visitMovarr(ASM.MovarrContext ctx) {
        int[] r = exprVisitor.parseRegisters(ctx.register());
        if (r.length < 3) throw new CompileException("MOVARR instruction requires exactly 3 registers");
        Registers3 instr = new Registers3(TypeInstruction.MOVARR,r[0], r[1], r[2],0);
        instr.txtLine = ctx.getText();
        return instr;
    }

    @Override
    public ISA visitJmpi(ASM.JmpiContext ctx) {
        ASMExpressionVisitor.TargetJumpData target = exprVisitor.parseTargetJump(ctx.ID(), ctx.INT());
        OpcodeWideImmediate instr = new OpcodeWideImmediate(TypeInstruction.JMPI,target.immediateOperand,  symbolTable);
        instr.txtLine = ctx.getText();
        return instr;
    }

    @Override
    public ISA visitJmp(ASM.JmpContext ctx) {
        int ra = REGISTER.get(ctx.register().getText());
        Registers3 instr = new Registers3(TypeInstruction.JMP,ra,0,0,0);
        instr.txtLine = ctx.getText();
        return instr;
    }

    @Override
    public ISA visitJtrue(ASM.JtrueContext ctx) {
        int ra = REGISTER.get(ctx.register().getText());
        ASMExpressionVisitor.TargetJumpData target = exprVisitor.parseTargetJump(ctx.ID(), ctx.INT());

        RegisterWideImmediate instr = new RegisterWideImmediate(TypeInstruction.JTRUE,ra, target.immediateOperand, symbolTable,datainit);
        instr.txtLine = ctx.getText();
        return instr;
    }

    @Override
    public ISA visitJflse(ASM.JflseContext ctx) {
        int ra = REGISTER.get(ctx.register().getText());
        ASMExpressionVisitor.TargetJumpData target = exprVisitor.parseTargetJump(ctx.ID(), ctx.INT());

        RegisterWideImmediate instr = new RegisterWideImmediate(TypeInstruction.JFLSE,ra, target.immediateOperand,symbolTable,datainit);
        instr.txtLine = ctx.getText();
        return instr;
    }

    @Override
    public ISA visitJisbit(ASM.JisbitContext ctx) {
        int ra = REGISTER.get(ctx.register().getText());
        int bits = Integer.parseInt(ctx.bit().INT().getText());
        ASMExpressionVisitor.TargetJumpData target = exprVisitor.parseTargetJump(ctx.ID(), ctx.INT());

        RegisterBitLabel instr = new RegisterBitLabel(TypeInstruction.JISBIT, ra, bits, target.immediateOperand, symbolTable);
        instr.txtLine = ctx.getText();
        return instr;
    }

    @Override
    public ISA visitJnobit(ASM.JnobitContext ctx) {
        int ra = REGISTER.get(ctx.register().getText());
        int bits = Integer.parseInt(ctx.bit().INT().getText());
        ASMExpressionVisitor.TargetJumpData target = exprVisitor.parseTargetJump(ctx.ID(), ctx.INT());
        RegisterBitLabel instr = new RegisterBitLabel(TypeInstruction.JNOBIT, ra, bits, target.immediateOperand, symbolTable);
        instr.txtLine = ctx.getText();
        return instr;
    }

    @Override
    public ISA visitJismsk(ASM.JismskContext ctx) {
        ASMExpressionVisitor.BranchData data = exprVisitor.parseBranchData(ctx.register(), ctx.ID(), ctx.INT());
        RR4bitImmediate instr = new RR4bitImmediate(TypeInstruction.JISMSK,data.ra, data.rb, data.immediateOperand, symbolTable);
        instr.txtLine = ctx.getText();
        return instr;
    }

    @Override
    public ISA visitJneql(ASM.JneqlContext ctx) {
        ASMExpressionVisitor.BranchData data = exprVisitor.parseBranchData(ctx.register(), ctx.ID(), ctx.INT());
        RR4bitImmediate instr = new RR4bitImmediate(TypeInstruction.JNEQL,data.ra, data.rb, data.immediateOperand, symbolTable);
        instr.txtLine = ctx.getText();
        return instr;
    }

    @Override
    public ISA visitJgre(ASM.JgreContext ctx) {
        ASMExpressionVisitor.BranchData data = exprVisitor.parseBranchData(ctx.register(), ctx.ID(), ctx.INT());
        RR4bitImmediate instr = new RR4bitImmediate(TypeInstruction.JGRE,data.ra, data.rb, data.immediateOperand, symbolTable);
        instr.txtLine = ctx.getText();
        return instr;
    }

    @Override
    public ISA visitJgref(ASM.JgrefContext ctx) {
        ASMExpressionVisitor.BranchData data = exprVisitor.parseBranchData(ctx.register(), ctx.ID(), ctx.INT());
        RR4bitImmediate instr = new RR4bitImmediate(TypeInstruction.JGREF,data.ra, data.rb, data.immediateOperand, symbolTable);
        instr.txtLine = ctx.getText();
        return instr;
    }

    @Override
    public ISA visitJgeq(ASM.JgeqContext ctx) {
        ASMExpressionVisitor.BranchData data = exprVisitor.parseBranchData(ctx.register(), ctx.ID(), ctx.INT());
        RR4bitImmediate instr = new RR4bitImmediate(TypeInstruction.JGEQ,data.ra, data.rb, data.immediateOperand, symbolTable);
        instr.txtLine = ctx.getText();
        return instr;
    }

    @Override
    public ISA visitJgeqf(ASM.JgeqfContext ctx) {

        ASMExpressionVisitor.BranchData target = exprVisitor.parseBranchData(ctx.register(), ctx.ID(), ctx.INT());

        RR4bitImmediate instr = new RR4bitImmediate(TypeInstruction.JGEQF,target.ra, target.rb, target.immediateOperand, symbolTable);
        instr.txtLine = ctx.getText();
        return instr;
    }

    @Override
    public ISA visitJleq(ASM.JleqContext ctx) {
        ASMExpressionVisitor.BranchData data = exprVisitor.parseBranchData(ctx.register(), ctx.ID(), ctx.INT());
        RR4bitImmediate instr = new RR4bitImmediate(TypeInstruction.JLEQ,data.ra, data.rb, data.immediateOperand, symbolTable);
        instr.txtLine = ctx.getText();
        return instr;
    }

     @Override
    public ISA visitJleqf(ASM.JleqfContext ctx) {
        ASMExpressionVisitor.BranchData data = exprVisitor.parseBranchData(ctx.register(), ctx.ID(), ctx.INT());
        RR4bitImmediate instr = new RR4bitImmediate(TypeInstruction.JLEQF,data.ra, data.rb, data.immediateOperand, symbolTable);
        instr.txtLine = ctx.getText();
        return instr;
    }

    @Override
    public ISA visitRwcntx(ASM.RwcntxContext ctx) {
        int rdwr = 0;
        DirectiveParameter dt = null;
        ImmediateOperand immediateOperand = null;
        int value = 0;

        if (ctx.READ() != null) { rdwr = TypeInstruction.GET_CONTEXT_FROM_MEMORY; }
        else if (ctx.WRITE() != null) { rdwr = TypeInstruction.SET_CONTEXT_TO_MEMORY; }
        else if (ctx.RDCD() != null) { rdwr = TypeInstruction.GETSTATUS; }
        else if (ctx.WRCD() != null) { rdwr = TypeInstruction.SETSTATUS; }
        else if (ctx.PSHR() != null) { rdwr = TypeInstruction.PSHR; }
        else if (ctx.POPR() != null) { rdwr = TypeInstruction.POPR; }

        if (ctx.register() != null) {
            value = REGISTER.get(ctx.register().getText());
        }
        if (ctx.INT() != null) {
            value = Integer.parseInt(ctx.INT().getText());
        }
        if (ctx.directive() != null) {
            dt = exprVisitor.parseDirectiveContext(ctx.directive());
        }
        if (ctx.complexId() != null) {
            immediateOperand = new ImmediateOperand(ctx.complexId().getText(), ImmediateType.Symbol);
        }

        RWCNTX instr = new RWCNTX(rdwr, value, immediateOperand, dt, addressManager);
        instr.txtLine = ctx.getText();
        return instr;
    }

    @Override
    public ISA visitPush(ASM.PushContext ctx) {
        if (ctx.register() == null) {
            throw new CompileException("Register error in PUSH instruction");
        }
        int ra = REGISTER.get(ctx.register().getText());
        Registers3 instr = new Registers3(TypeInstruction.PUSH,ra,0,0,0);
        instr.txtLine = ctx.getText();
        return instr;
    }

    @Override
    public ISA visitPop(ASM.PopContext ctx) {
        if (ctx.register() == null) {
            throw new CompileException("Register error in POP instruction");
        }
        int ra = REGISTER.get(ctx.register().getText());
        Registers3 instr = new Registers3(TypeInstruction.POP,ra,0,0,0);
        instr.txtLine = ctx.getText();
        return instr;
    }

    @Override
    public ISA visitCall(ASM.CallContext ctx) {
        OpcodeWideImmediate instr = new OpcodeWideImmediate(TypeInstruction.CALL,new ImmediateOperand(ctx.ID().getText(),ImmediateType.LabelOffset), symbolTable);
        instr.txtLine = ctx.getText();
        return instr;
    }

    @Override
    public ISA visitRet(ASM.RetContext ctx) {
        OpcodeWideImmediate instr = new OpcodeWideImmediate(TypeInstruction.RET,null,null);
        instr.txtLine = ctx.getText();
        return instr;
    }

    @Override
    public ISA visitExtfn(ASM.ExtfnContext ctx) {
        int ra = -1;
        int rb = -1;
        int rc = -1;
        int num = -1;

        if (ctx.register() != null && ctx.register().size() > 0 && ctx.register(0) != null) {
            ra = REGISTER.get(ctx.register(0).getText());
        }
        if (ctx.register() != null && ctx.register().size() > 1 && ctx.register(1) != null) {
            rb = REGISTER.get(ctx.register(1).getText());
        }
        if (ctx.register() != null && ctx.register().size() > 2 && ctx.register(2) != null) {
            rc = REGISTER.get(ctx.register(2).getText());
        }
        if (ctx.INT() != null) {
            num = Integer.parseInt(ctx.INT().getText());
        }

        Registers3 instr = new Registers3(TypeInstruction.EXTFN,ra, rb, rc, num);
        instr.txtLine = ctx.getText();
        return instr;
    }

    @Override
    public ISA visitModeInstr(ASM.ModeInstrContext ctx) {
        ASMExpressionVisitor.TargetJumpData target = exprVisitor.parseTargetJump(null, ctx.INT());
        OpcodeWideImmediate instr = new OpcodeWideImmediate(TypeInstruction.MODE,target.immediateOperand, symbolTable);
        instr.txtLine = ctx.getText();
        return instr;
    }

}
