// SPDX-License-Identifier: (GPL-3.0-only WITH LicenseRef-Compiler-Runtime-Exception) OR LicenseRef-Commercial
package ASM_3osheet.Memory;
import java.util.List;

import ASM_3osheet.ANTRL.PathVariable.CustomPathListener;
import ASM_3osheet.ANTRL.PathVariable.PathItem;
import ASM_3osheet.ANTRL.Visitor.ParseInfo;
import ASM_3osheet.Compile.CompileException;
import ASM_3osheet.TypeVariable.Symbol;
import ASM_3osheet.Types.ComplexId;
import ASM_3osheet.Types.InnerValue;

public class DataInfo
{

    ASM_3osheet.TypeVariable.SymbolTable SymbolTable;

    public DataInfo(ASM_3osheet.TypeVariable.SymbolTable SymbolTable)
    {
         this.SymbolTable=SymbolTable;
    }

    public int getSize(String TextCode,Symbol symbol)
    {
                int Size=0;

                if(symbol==null)
                {
                    throw new CompileException(TextCode+" undefined");
                }

                switch (symbol.getType())
                {
                    case      "byte":  Size=1;                          break;
                    case      "word":  Size=2;                          break;
                    case     "dword":  Size=4;                          break;
                    case   "pointer":  Size=4;                          break;
                    case      "real":  Size=4;                          break;
                    case    "ddword":  Size=8;                          break;
                    case    "quword":  Size=8;                          break;

                    default:

                              Symbol  sym = SymbolTable.getType(symbol.getType());
                              if(sym!=null)
                              {
                                        Size+=sym.getTypeSize();
                              }
                              else
                              {
                                        sym = SymbolTable.getType(symbol.getName());
                                        if(sym!=null)
                                        {
                                            Size+=sym.getTypeSize();
                                        }
                                        else{
                                            throw new CompileException(symbol.getTextCode()+" Symbol : "+symbol.getName()+" not found.");
                                        }
                              }

                    break;
                }
                if(symbol.getArray()!=null){Size    *=arrXYZ(symbol.getArray());}

                return Size;
    }

    public int getSize(String TextCode,String symbol)
    {
            Symbol sm =    SymbolTable.getVar(symbol);

            if(sm==null)
            {
                 sm =    SymbolTable.getType(symbol);
            }

                return this.getSize(TextCode,sm);
    }

    public int arrXYZ(List<InnerValue> Array)
    {
        int xyz = 1;
        for (InnerValue iv : Array){xyz*=iv.value;}
        return xyz;
    }

    /**
     * Type and sizes of what an access path names. Uses {@link PathResolver}: the indices are checked, a field of an
     * array element and an element of an array inside a structure can be reached. {@code FullSize} is the size of the
     * part that the path names (one element, or the rest of the array when it is not fully indexed).
     */
    public ComplexId getType(String TextCode,String path)
    {
        PathResolver.Result r = PathResolver.resolve(SymbolTable, TextCode, path);
        return new ComplexId(r.rootName, path, r.leafType, r.itemSize, r.size, r.offset);
    }

}
