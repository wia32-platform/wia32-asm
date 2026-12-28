// SPDX-License-Identifier: (GPL-3.0-only WITH LicenseRef-Compiler-Runtime-Exception) OR LicenseRef-Commercial
package ASM_3osheet.ANTRL.Visitor;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;

import ASM_3osheet.ANTRL.Instruction.ASM;
import ASM_3osheet.ANTRL.Instruction.ASM.ArrayMatrixContext;
import ASM_3osheet.ANTRL.Instruction.ASM.ValueOrArrayContext;
import ASM_3osheet.ANTRL.Instruction.ASMBaseVisitor;
import ASM_3osheet.CPU.DataType;
import ASM_3osheet.Compile.CompileException;
import ASM_3osheet.Memory.DataInfo;
import ASM_3osheet.Types.ComplexId;
import ASM_3osheet.Types.DataValue;

public class ArraysDataInitVisitor extends ASMBaseVisitor<Void>
{
    private final ASM_3osheet.TypeVariable.SymbolTable symbolTable;
    private List<DataValue> datainit;

    public ArraysDataInitVisitor(ASM_3osheet.TypeVariable.SymbolTable symbolTable,List<DataValue> datainit)
    {
        this.symbolTable = symbolTable;
        this.datainit    =    datainit;
    }

    @Override
    public Void visitArrayInit(ASM.ArrayInitContext ctx)
    {
        if (ctx == null || ctx.complexId() == null || ctx.arrayMatrix() == null)
        {
            return null;
        }

        DataInfo di = new DataInfo(symbolTable);
        String    complexIdText = ctx.complexId().getText();
        ComplexId complexId     = di.getType(ctx.start.getText() + " " + ctx.getText(), complexIdText);

        int elementSize   = complexId.getItemSize();
        if (complexId.isStructure())
        {
            throw new ASM_3osheet.Compile.CompileException(ctx.start.getText() + " " + ctx.getText()
                    + ": '" + complexIdText + "' is a structure (type " + complexId.getType() + "), an array initializer cannot fill it: initialize its fields");
        }
        DataType baseType = complexId.getDataType();

        byte[] finalDatapool;

        if (baseType == DataType._real)
        {
            List<Float> floatList = new ArrayList<>();
            parseArrayToFloatList(ctx.arrayMatrix(), floatList);

            float[] floatArray = new float[floatList.size()];
            for (int i = 0; i < floatList.size(); i++) {
                floatArray[i] = floatList.get(i);
            }

            finalDatapool = new byte[floatArray.length * 4];
            ByteBuffer.wrap(finalDatapool).asFloatBuffer().put(floatArray);

        }
        else {
            List<Integer> intList = new ArrayList<>();
            parseArrayToIntList(ctx.arrayMatrix(), intList);
            int[] intArray = new int[intList.size()];
            for (int i = 0; i < intList.size(); i++) {
                intArray[i] = intList.get(i);
            }
            finalDatapool = new byte[intArray.length * elementSize];
            ByteBuffer buffer = ByteBuffer.wrap(finalDatapool);

            for (int val : intArray)
            {
                switch (elementSize) {
                    case 1:
                        buffer.put((byte) (val & 0xFF));
                        break;
                    case 2:
                        buffer.putShort((short) (val & 0xFFFF));
                        break;
                    case 8:
                        buffer.putLong((long) val);
                        break;
                    case 4:
                    default:
                        buffer.putInt(val);
                        break;
                }
            }
        }
        if (finalDatapool.length > complexId.getFullSize())
        {
            throw new ASM_3osheet.Compile.CompileException(ctx.start.getText() + " " + ctx.getText()
                    + ": the initializer has " + finalDatapool.length + " bytes, " + complexId.getSymbol() + " has " + complexId.getFullSize());
        }
        DataValue dv = new DataValue(complexId, finalDatapool);
        datainit.add(dv);

        return null;
    }

    private void parseArrayToIntList(ArrayMatrixContext matrixCtx, List<Integer> results) {
        if (matrixCtx == null || matrixCtx.valueList() == null) return;

        for (ValueOrArrayContext voa : matrixCtx.valueList().valueOrArray()) {
            if (voa == null) continue;

            if (voa.arrayMatrix() != null) {
                parseArrayToIntList(voa.arrayMatrix(), results);
            } else if (voa.value() != null) {
                results.add(parseIntValue(voa.value()));
            }
        }
    }

    private void parseArrayToFloatList(ArrayMatrixContext matrixCtx, List<Float> results) {
        if (matrixCtx == null || matrixCtx.valueList() == null) return;

        for (ValueOrArrayContext voa : matrixCtx.valueList().valueOrArray()) {
            if (voa == null) continue;

            if (voa.arrayMatrix() != null) {
                parseArrayToFloatList(voa.arrayMatrix(), results);
            } else if (voa.value() != null) {
                results.add(parseFloatValue(voa.value()));
            }
        }
    }

    private int parseIntValue(ASM.ValueContext valCtx) {
        if (valCtx == null) return 0;
        String text = valCtx.getText();

        if (valCtx.signedInt() != null) {
            return Integer.parseInt(text);
        } else if (valCtx.HEX() != null) {
            String hexClean = text.startsWith("0x") || text.startsWith("0X") ? text.substring(2) : text;
            try {
                return (int) Long.parseLong(hexClean, 16);
            } catch (NumberFormatException e) {
                throw new CompileException("Error array init: "+valCtx.start.getLine()+"]"+valCtx.getText());
            }
        } else if (valCtx.signedFloat() != null) {
            return (int) Float.parseFloat(text);
        }

        throw new CompileException("Error array init: "+valCtx.start.getLine()+"]"+valCtx.getText());

    }

    private float parseFloatValue(ASM.ValueContext valCtx) {
        if (valCtx == null) return 0.0f;
        String text = valCtx.getText();

        if (valCtx.signedFloat() != null || valCtx.signedInt() != null) {
            return Float.parseFloat(text);
        } else if (valCtx.HEX() != null) {
            String hexClean = text.startsWith("0x") || text.startsWith("0X") ? text.substring(2) : text;
            try {
                return (float) Long.parseLong(hexClean, 16);
            } catch (NumberFormatException e) {
                throw new CompileException("Error array init: "+valCtx.start.getLine()+"]"+valCtx.getText());
            }
        }
       throw new CompileException("Error array init: "+valCtx.start.getLine()+"]"+valCtx.getText());
    }
}
