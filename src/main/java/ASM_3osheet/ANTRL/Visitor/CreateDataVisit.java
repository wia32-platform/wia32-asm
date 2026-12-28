// SPDX-License-Identifier: (GPL-3.0-only WITH LicenseRef-Compiler-Runtime-Exception) OR LicenseRef-Commercial
package ASM_3osheet.ANTRL.Visitor;

import java.util.ArrayList;
import java.util.List;

import org.antlr.v4.runtime.tree.TerminalNode;

import ASM_3osheet.ANTRL.Instruction.ASM.ArraySpecifierContext;
import ASM_3osheet.ANTRL.Instruction.ASM.DataBlockContext;
import ASM_3osheet.ANTRL.Instruction.ASM.DataSectionElementContext;
import ASM_3osheet.ANTRL.Instruction.ASM.DeclarationFieldContext;
import ASM_3osheet.ANTRL.Instruction.ASM.ProgramContext;
import ASM_3osheet.ANTRL.Instruction.ASMBaseVisitor;
import ASM_3osheet.TypeVariable.Symbol;
import ASM_3osheet.Types.InnerValue;

public class CreateDataVisit extends ASMBaseVisitor<Void>
{
    private final ASM_3osheet.TypeVariable.SymbolTable symbolTable;

    public CreateDataVisit(ASM_3osheet.TypeVariable.SymbolTable symbolTable)
    {
        this.symbolTable = symbolTable;
    }

    @Override
    public Void visitProgram(ProgramContext ctx)
    {
        if (ctx.dataBlock() != null)
        {
            for (DataBlockContext dataCtx : ctx.dataBlock()) {     visit(dataCtx);      }
        }
        return null;
    }
    @Override
    public Void visitDataBlock(DataBlockContext ctx)
    {
        if (ctx.dataSectionElement() != null)
        {
            for (DataSectionElementContext elementCtx : ctx.dataSectionElement())
            {
                visit(elementCtx);
            }
        }
        return null;
    }

    @Override
    public Void visitDeclarationField(DeclarationFieldContext ctx)
    {
        String typeStr = "";
        if (ctx.typeDirective() != null)
        {
            typeStr = ctx.typeDirective().getText();
        }

        Symbol symbol = new Symbol(ctx.complexId().getText(), typeStr);

        symbol.setTextCode("line: "+ctx.start.getLine()+"; "+ctx.getText());

        ArraySpecifierContext asc = ctx.arraySpecifier();
        if (asc != null)
        {
            List<InnerValue> inners = new ArrayList<>();
            List<TerminalNode> tmnds = asc.INT();
            for (TerminalNode ittmnds : tmnds)
            {
                inners.add(new InnerValue(Integer.parseInt(ittmnds.getText())));
            }
            symbol.setArray(inners);
        }

        symbolTable.addVar(symbol);
        return null;
    }

}
