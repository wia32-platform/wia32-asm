// SPDX-License-Identifier: (GPL-3.0-only WITH LicenseRef-Compiler-Runtime-Exception) OR LicenseRef-Commercial
package ASM_3osheet.ANTRL.Visitor;

import ASM_3osheet.Compile.CompileException;
import java.util.List;

import ASM_3osheet.ANTRL.Instruction.ASM.DataBlockContext;
import ASM_3osheet.ANTRL.Instruction.ASM.DataSectionElementContext;
import ASM_3osheet.ANTRL.Instruction.ASM.InitialDataContext;
import ASM_3osheet.ANTRL.Instruction.ASM.ProgramContext;
import ASM_3osheet.ANTRL.Instruction.ASM.ValueContext;
import ASM_3osheet.ANTRL.Instruction.ASMBaseVisitor;
import ASM_3osheet.CPU.DataType;
import ASM_3osheet.Memory.DataInfo;
import ASM_3osheet.Types.ComplexId;
import ASM_3osheet.Types.DataValue;

public class InitDataVisitor extends ASMBaseVisitor<Void>
{
    private List<DataValue> datainit;
    private ASM_3osheet.TypeVariable.SymbolTable symbolTable;

    public InitDataVisitor(ASM_3osheet.TypeVariable.SymbolTable symbolTable,List<DataValue> datainit)
    {
        this.datainit   =     datainit;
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
public Void visitInitialData(InitialDataContext ctx)
{
    DataInfo di = new DataInfo(symbolTable);
    String varName = ctx.complexId(0).getText();

        String textline = "line: "+ctx.start.getLine()+". "+ctx.getText();

                System.out.println(varName);
    ComplexId cmplx = di.getType(textline,varName);

    cmplx.setTextCode(textline);

    DataType datatype = cmplx.getDataType();

    if (ctx.value() != null)
    {
        ValueContext val = ctx.value();

        if (val.signedInt() != null || val.HEX() != null)
        {

            int prm = 0;
            if(val.signedInt() != null)
            {prm = Integer.parseInt(val.signedInt().getText());}
            else if(val.HEX() != null)
            {   String hexText = val.HEX().getText().substring(2);
                prm = Integer.parseInt(hexText, 16);
            }

            switch (datatype)
            {
                case _byte:  datainit.add(new DataValue(cmplx,(byte)prm)); break;
                case _word:   datainit.add(new DataValue(cmplx,(short)prm)); break;
                case _dword:   datainit.add(new DataValue(cmplx,prm)); break;
                case _pointer:  datainit.add(new DataValue(cmplx,prm)); break;
                case _real:     datainit.add(new DataValue(cmplx,(float)prm)); break;     // an integer literal for a real variable
                case _qword:    datainit.add(new DataValue(cmplx,(long)prm)); break;
                default:
                    throw new CompileException(textline + ": '" + varName + "' has type " + cmplx.getType()
                            + ", a number cannot be assigned to it (initialize its fields one by one)");
            }
        }
        else if (val.signedFloat() != null)
        {
            float fl = Float.parseFloat(val.signedFloat().getText());
            switch (datatype)
            {
                case _real:  datainit.add(new DataValue(cmplx,(float)fl)); break;

                default:
                    throw new CompileException(textline + ": '" + varName + "' has type " + cmplx.getType()
                            + ", a number with a fraction can only be assigned to a real variable");
            }

        }

        if (val.ID() != null)
        {
            // "name = other_name;" parses as an ID value, which is not implemented
            throw new CompileException(textline + ": initialization by another variable is not supported, use a number or a string");
        }

        if (val.STRING_LITERAL() != null)
        {
            String str = val.STRING_LITERAL().getText();

             str = cleanString(str);
             datainit.add(new DataValue(cmplx,str));
        }
    }
    else
    {
        // "name = other_name;" is accepted by the grammar but not implemented
        throw new CompileException(textline + ": initialization by another variable is not supported, use a number or a string");
    }

    return null;
}

    public static String cleanString(String input) {
        if (input == null) return null;
        String cleanedBounds = input.replaceAll("^['\"]{1,2}|['\"]{1,2}$", "");
        return cleanedBounds.replace("\\\"", "\"").replace("\\'", "'");
    }

}
