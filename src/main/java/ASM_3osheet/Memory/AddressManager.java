// SPDX-License-Identifier: (GPL-3.0-only WITH LicenseRef-Compiler-Runtime-Exception) OR LicenseRef-Commercial
package ASM_3osheet.Memory;

import java.util.ArrayList;
import java.util.List;

import ASM_3osheet.ANTRL.PathVariable.CustomPathListener;
import ASM_3osheet.ANTRL.PathVariable.PathItem;
import ASM_3osheet.ANTRL.Visitor.ParseInfo;
import ASM_3osheet.Compile.CompileException;
import ASM_3osheet.ISA.ISA;
import ASM_3osheet.ISA.REGISTER;
import ASM_3osheet.TypeVariable.Symbol;

public class AddressManager
{
   public  ASM_3osheet.TypeVariable.SymbolTable symbolTable;
   public List<ISA> StartUp;
   private ParseInfo parsi;

    public AddressManager(ASM_3osheet.TypeVariable.SymbolTable symbolTable)
    {
         this.symbolTable=symbolTable;
         this.StartUp = new ArrayList<>();
         parsi = new ParseInfo();
    }

    public int getAddress(String Linecode,String str)
    {

        if(str==null){ throw new CompileException("null Argument"+str);}

        int reg = REGISTER.get(str);

        if(reg>=0){ return reg*4;}

        Symbol varb =   symbolTable.getType(str);
        if(varb!=null){
            symbolTable.addUseData(str);
            return varb.getImmediateOperand().integer;
        }

        // the offset and the checks of the indices are in PathResolver
        PathResolver.Result r = PathResolver.resolve(symbolTable, Linecode, str);

        symbolTable.addUseData(str);

        return r.address();
    }

    public int getShift(String Linecode, List<Integer> acc, Symbol symbol)
    {
        if(symbol==null){return 0;}
        DataInfo ma = new DataInfo(symbolTable);
        int shift=0;
        int itemsizearray = ma.getType(Linecode,symbol.getType()).getItemSize();

         if(acc!=null && acc.size()>0)
        {
            int[] array = symbol.getArrayAsIntArray();
            shift+=(itemsizearray*getLinearIndex(acc,array));
        }

        return shift;
    }

        public  int  getLinearIndex( List<Integer> indices, int[] sizes) // address // size massive
        {
            if(indices==null || sizes==null){ return 0;}
                int linearIndex = 0;
                int multiplier = 1;

                if(indices.size()!=sizes.length){ throw new CompileException("indices "+indices+" do not fit the array of "+sizes.length+" dimension(s)"); }
                for (int i = sizes.length - 1; i >= 0; i--)
                {
                    linearIndex += indices.get(i)* multiplier;
                    multiplier *= sizes[i];
                }
                return linearIndex;
        }

}
