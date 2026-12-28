// SPDX-License-Identifier: (GPL-3.0-only WITH LicenseRef-Compiler-Runtime-Exception) OR LicenseRef-Commercial
package ASM_3osheet.ANTRL.Visitor;

import ASM_3osheet.ANTRL.Instruction.ASM;
import ASM_3osheet.ANTRL.Instruction.ASM.SignedIntContext;
import ASM_3osheet.ANTRL.Instruction.ASMBaseVisitor;
import ASM_3osheet.CPU.ImmediateType;
import ASM_3osheet.ISA.REGISTER;
import ASM_3osheet.Memory.AddressManager;
import ASM_3osheet.TypeVariable.SymbolTable;
import ASM_3osheet.Types.DirectiveParameter;
import ASM_3osheet.Types.ImmediateOperand;
import ASM_3osheet.Types.InnerValueF;
import java.util.List;
import org.antlr.v4.runtime.tree.TerminalNode;

public class ASMExpressionVisitor extends ASMBaseVisitor<Object> {

    SymbolTable symbolTable;

    public ASMExpressionVisitor(SymbolTable symbolTable)
    {
        this.symbolTable=symbolTable;
    }

    public int[] parseRegisters(List<ASM.RegisterContext> regCtxs) {
        int[] registers = new int[regCtxs.size()];
        for (int i = 0; i < regCtxs.size(); i++) {
            registers[i] = REGISTER.get(regCtxs.get(i).getText());
        }
        return registers;
    }

    public DirectiveParameter parseDirectiveContext(ASM.DirectiveContext directiveCtx) {
        if (directiveCtx == null) return null;

        boolean isIncrement = false;
        boolean isDecrement = false;
        ImmediateType type=null;

                    if(directiveCtx.DIR_INC()!=null)
                    {
                        isIncrement=true;
                    }
                    else if(directiveCtx.DIR_DEC()!=null)
                    {
                        isDecrement=true;
                    }

        if(directiveCtx.DIR_LABADDR()!=null)
        {
            type = ImmediateType.LabelAddress;
        }
        else  if(directiveCtx.DIR_SYMADDR()!=null)
        {
            type = ImmediateType.Symbol;
        }
        else if(directiveCtx.DIR_SIZE()!=null)
        {
            type = ImmediateType.Size;
        }
        String var = null;
        String intVal = null;
        var expressive = directiveCtx;

        if (expressive.complexId() != null) {
            var = expressive.complexId().getText();
        }
        if (expressive.register() != null) {
            var = expressive.register().getText();
        }
        if (expressive.INT() != null) {
            intVal = expressive.INT().getText();
        }
        DirectiveParameter dp = new DirectiveParameter(type, var, intVal, symbolTable);
        dp.isDecrement = isDecrement;
        dp.isIncrement = isIncrement;
        return dp;
    }

    public MemoryInstructionData parseMemoryData(
        List<ASM.RegisterContext> registers,
        TerminalNode intNode,
        ASM.DirectiveContext directiveCtx,
        TerminalNode incNode,
        TerminalNode decNode,
        AddressManager addressManager
    ) {
        int ra = REGISTER.get(registers.get(0).getText());
        int rb = REGISTER.get(registers.get(1).getText());
        int value = 0;
        // "++" / "--" after the load or store: the address register is moved by the step after the access
        boolean isIncrement = incNode != null;
        boolean isDecrement = decNode != null;
        DirectiveParameter directiveParameter = null;

        if (intNode != null) {
            value = Integer.parseInt(intNode.getText());
        }
        else if (directiveCtx != null)
        {
            directiveParameter = parseDirectiveContext(directiveCtx);

        }

        return new MemoryInstructionData(ra, rb, isIncrement,isDecrement,value, directiveParameter);
    }

    public ShiftInstructionData parseShiftData(ASM.RegisterContext registerCtx, List<org.antlr.v4.runtime.tree.TerminalNode> intNodes) {
        int ra = REGISTER.get(registerCtx.getText());
        int shift = 0;
        int value = 0;

        if (intNodes != null && intNodes.size() > 0 && intNodes.get(0) != null) {
            shift = Integer.parseInt(intNodes.get(0).getText());
        }
        if (intNodes != null && intNodes.size() > 1 && intNodes.get(1) != null) {
            value = Integer.parseInt(intNodes.get(1).getText());
        }

        return new ShiftInstructionData(ra, shift, value);
    }

    public ImmediateAddress parseImmediateAddress(ASM.RegisterContext registerCtx,
        org.antlr.v4.runtime.tree.TerminalNode intNode,
        ASM.ComplexIdContext complexIdCtx,
        ASM.DirectiveContext directiveContext,
        AddressManager addressManager)

        {
        int ra = REGISTER.get(registerCtx.getText());
        ImmediateOperand immediateOperand = null;
        DirectiveParameter directiveParameter = null;

        if (intNode != null) {
            immediateOperand = new ImmediateOperand(Integer.parseInt(intNode.getText()),ImmediateType.Address);
        }
        if (complexIdCtx != null) {
            immediateOperand = new ImmediateOperand(complexIdCtx.getText(),ImmediateType.Symbol);
        }
        if (directiveContext != null)
        {
                        directiveParameter = parseDirectiveContext(directiveContext);
                    if(directiveContext.DIR_LABOFFSET()!=null)
                    {
                          immediateOperand = new ImmediateOperand(directiveContext.ID().getText(),ImmediateType.LabelOffset);
                    }

                    if(directiveContext.DIR_LABADDR()!=null)
                    {
                          immediateOperand = new ImmediateOperand(directiveContext.ID().getText(),ImmediateType.LabelAddress);
                    }
                    if(directiveContext.DIR_SYMADDR()!=null)
                    {
                          immediateOperand = new ImmediateOperand(directiveContext.complexId().getText(),ImmediateType.Symbol);
                    }

        }

        return new ImmediateAddress(ra, immediateOperand);
    }

    public BitInstructionData parseBitData(ASM.RegisterContext registerCtx, ASM.BitContext bitCtx) {
        int ra = REGISTER.get(registerCtx.getText());
        int bit = 0;

        if (bitCtx != null) {
            bit = Integer.parseInt(bitCtx.getText());
        }

        return new BitInstructionData(ra, bit);
    }

    public InnerValueF parseInnerValueF(org.antlr.v4.runtime.tree.TerminalNode floatNode) {
        if (floatNode != null) {
            return new InnerValueF(Float.parseFloat(floatNode.getText()));
        }
        return null;
    }

    public RegisterInnerBuilder parseITypeData(SignedIntContext intNode, ASM.RegisterContext regCtx, ASM.DirectiveContext dirCtx, AddressManager addressManager) {
        int ra = REGISTER.get(regCtx.getText());
        DirectiveParameter directiveParameter = null;
        int value = 0;

        if (intNode != null) {
            value = Integer.parseInt(intNode.getText());
        } else if (dirCtx != null) {
            directiveParameter = parseDirectiveContext(dirCtx);
        }
        return new RegisterInnerBuilder(ra, value, directiveParameter);
    }

    public TargetJumpData parseTargetJump(org.antlr.v4.runtime.tree.TerminalNode idNode, org.antlr.v4.runtime.tree.TerminalNode intNode) {
        ImmediateOperand immediateOperand=null;

        if (intNode != null) {
            immediateOperand = new ImmediateOperand(Integer.parseInt(intNode.getText()),ImmediateType.Address);
        }
        if (idNode != null) {
            immediateOperand = new ImmediateOperand(idNode.getText(), ImmediateType.LabelOffset);
        }
        return new TargetJumpData(immediateOperand);
    }

    public BranchData parseBranchData(List<ASM.RegisterContext> registers, org.antlr.v4.runtime.tree.TerminalNode idNode, org.antlr.v4.runtime.tree.TerminalNode intNode) {
        int ra = REGISTER.get(registers.get(0).getText());
        int rb = REGISTER.get(registers.get(1).getText());

        TargetJumpData target = parseTargetJump(idNode, intNode);
        return new BranchData(ra, rb, target.immediateOperand);
    }

    public static class TargetJumpData {
        public final ImmediateOperand immediateOperand;

        public TargetJumpData(ImmediateOperand immediateOperand) {
            this.immediateOperand = immediateOperand;
        }
    }

    public static class RegisterInnerBuilder {
        public final int ra;
        public final int value;
        public final DirectiveParameter directiveParameter;

        public RegisterInnerBuilder(int ra, int value, DirectiveParameter dp) {
            this.ra = ra; this.value = value; this.directiveParameter = dp;
        }
    }

    public static class BranchData {
        public final int ra;
        public final int rb;
        public final ImmediateOperand immediateOperand;

        public BranchData(int ra, int rb, ImmediateOperand immediateOperand) {
            this.ra = ra; this.rb = rb; this.immediateOperand = immediateOperand;
        }
    }

    public static class MemoryInstructionData {
        public final int ra;
        public final int rb;
        public final int value;
        public final boolean isIncrement;
        public final boolean isDecrement;
        public final DirectiveParameter directiveParameter;

        public MemoryInstructionData(int ra, int rb, boolean isIncrement,  boolean isDecrement,int value, DirectiveParameter dp) {
            this.ra = ra;
            this.rb = rb;
            this.value = value;
            this.directiveParameter = dp;
            this.isIncrement = isIncrement;
            this.isDecrement = isDecrement;
        }
    }

    public static class ImmediateAddress {
        public final int ra;
        public final ImmediateOperand immediateOperand;
        public ImmediateAddress(int ra,ImmediateOperand immediateOperand)
        {
            this.ra = ra;
            this.immediateOperand = immediateOperand;
        }
    }

    public static class ShiftInstructionData {
        public final int ra;
        public final int shift;
        public final int value;

        public ShiftInstructionData(int ra, int shift, int value) {
            this.ra = ra; this.shift = shift; this.value = value;
        }
    }

    public static class BitInstructionData {
        public final int ra;
        public final int bit;

        public BitInstructionData(int ra, int bit) {
            this.ra = ra; this.bit = bit;
        }
    }
}
