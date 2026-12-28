// SPDX-License-Identifier: (GPL-3.0-only WITH LicenseRef-Compiler-Runtime-Exception) OR LicenseRef-Commercial
package ASM_3osheet.Types;

import ASM_3osheet.CPU.ImmediateType;
import ASM_3osheet.Compile.CompileException;
import ASM_3osheet.Memory.AddressManager;
import ASM_3osheet.Memory.DataInfo;
import ASM_3osheet.TypeVariable.Symbol;

public class DirectiveParameter {

    public ImmediateType Type;
    public String  Var;
    public String  Num;
    public boolean isIncrement=false;
    public boolean isDecrement=false;
    ASM_3osheet.TypeVariable.SymbolTable symbolTable;

     public DirectiveParameter(ASM_3osheet.TypeVariable.SymbolTable symbolTable)
    {
        this.symbolTable  =  symbolTable;

    }

    public DirectiveParameter(ImmediateType Type,String Var, String Num, ASM_3osheet.TypeVariable.SymbolTable symbolTable)
    {
        this.Type     =     Type;
        this.Var      =      Var;
        this.Num      =      Num;
        this.symbolTable  =  symbolTable;

    }
    public DirectiveParameter()
    {

    }

    public int getAddress()
    {
         String ID=null;

         if(Var!=null)      {ID =Var;}
         else if(Num!=null) {ID =Num;}

         Symbol vb=null;
         String ln=" ";

        switch (Type)
        {

            case Size:

            vb =  symbolTable.getType(ID);
            if(vb!=null)
            {
                return new DataInfo(symbolTable).getSize(ln,vb);        // a type name: @size(Cell)
            }

            // a variable or a part of one: @size(rk), @size(rk.cells), @size(vs[3]) (an unindexed array is the whole array)
            try
            {
                return ASM_3osheet.Memory.PathResolver.resolve(symbolTable, ln, ID).size;
            }
            catch (CompileException e)
            {
                throw new CompileException("@size("+ID+"): "+e.getMessage());
            }

            case LabelAddress:

            if(vb!=null){ln = vb.getTextCode();}

            int ad =  new AddressManager(symbolTable).getAddress(ln,ID);
            if(ad < 0){

                throw  new CompileException("@labaddr: "+" "+ID);
            }

            return ad;

            case Symbol:

            if(vb!=null){ln = vb.getTextCode();}
            int sad =  new AddressManager(symbolTable).getAddress(ln,ID);
            if(sad < 0){

                throw  new CompileException("@syblol address: "+" "+ID);
            }

            return sad;

            case Increment:

            return  Integer.parseInt(ID);

            case Decrement:

            return  Integer.parseInt(ID);

            default:
                break;
        }

         throw  new CompileException(Type+"("+ID+")");

    }

}
