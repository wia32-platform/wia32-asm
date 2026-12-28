// SPDX-License-Identifier: (GPL-3.0-only WITH LicenseRef-Compiler-Runtime-Exception) OR LicenseRef-Commercial
package ASM_3osheet.ANTRL.Visitor;

import java.util.ArrayList;
import java.util.List;

import org.antlr.v4.runtime.tree.TerminalNode;

import ASM_3osheet.ANTRL.Instruction.ASM.ArraySpecifierContext;
import ASM_3osheet.ANTRL.Instruction.ASM.DataBlockContext;
import ASM_3osheet.ANTRL.Instruction.ASM.DataSectionElementContext;
import ASM_3osheet.ANTRL.Instruction.ASM.ProgramContext;
import ASM_3osheet.ANTRL.Instruction.ASM.TypeDefDeclContext;
import ASM_3osheet.ANTRL.Instruction.ASM.TypeFieldDeclContext;
import ASM_3osheet.ANTRL.Instruction.ASMBaseVisitor;
import ASM_3osheet.Memory.DataInfo;
import ASM_3osheet.TypeVariable.Symbol;
import ASM_3osheet.Types.InnerValue;

public class DataTypesVisitor extends ASMBaseVisitor<Void>
{
    private final DataInfo memoryAllocator;
    ASM_3osheet.TypeVariable.SymbolTable SymbolTable;

    public DataTypesVisitor(ASM_3osheet.TypeVariable.SymbolTable SymbolTable)
    {
        this.SymbolTable = SymbolTable;

        SymbolTable.addType(new Symbol("byte",       "byte"));
        SymbolTable.addType(new Symbol("word",       "word"));
        SymbolTable.addType(new Symbol("dword",     "dword"));
        SymbolTable.addType(new Symbol("quword",   "quword"));
        SymbolTable.addType(new Symbol("ddword",   "ddword"));      // alias of the same 8-byte type
        SymbolTable.addType(new Symbol("pointer", "pointer"));
        SymbolTable.addType(new Symbol("real",       "real"));

        this.memoryAllocator = new DataInfo(SymbolTable);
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
    public Void visitTypeDefDecl(TypeDefDeclContext ctx)
    {
        int offset = 0;
        Symbol symbol = new Symbol(ctx.ID().getText(), ctx.TYPEDEF().getText());
        SymbolTable.addType(symbol);
        symbol.getImmediateOperand().integer = offset;

        List<TypeFieldDeclContext> cnts = ctx.typeFieldDecl();
        if (cnts != null)
        {
            for (TypeFieldDeclContext item : cnts)
            {
                Symbol fields = new Symbol(item.ID().getText(), item.typeDirective().getText());
                symbol.addField(fields);
                fields.getImmediateOperand().integer  = offset;

                ArraySpecifierContext array = item.arraySpecifier();
                if (array != null)
                {
                    List<InnerValue> inners = new ArrayList<>();
                    List<TerminalNode> tmnds = array.INT();
                    for (TerminalNode ittmnds : tmnds)
                    {
                        inners.add(new InnerValue(Integer.parseInt(ittmnds.getText())));
                    }
                    fields.setArray(inners);
                }

                int lockset = memoryAllocator.getSize("line: "+ctx.start.getLine(),fields);
                offset += lockset;
            }
        }
        symbol.setTypeSize(offset);
        return null;
    }

}
