// SPDX-License-Identifier: (GPL-3.0-only WITH LicenseRef-Compiler-Runtime-Exception) OR LicenseRef-Commercial
package ASM_3osheet.Types;

import ASM_3osheet.CPU.DataType;
import ASM_3osheet.CPU.TypeInstruction;

public class ComplexId {
    private String RootSymbol;
    private String Symbol;
    private String Type;
    private int    ItemSize;
    private int    FullSize;
    private int    Offset;
    private String TextCode;

    public ComplexId(String RootSymbol, String Symbol, String Type, int    ItemSize, int FullSize,int offset)
    {
       this.RootSymbol = RootSymbol;
       this.Symbol = Symbol;
       this.Type = Type;
       this.ItemSize = ItemSize;
       this.FullSize = FullSize;
       this.Offset = offset;
    }
    public void   setTextCode(String TextCode){ this.TextCode = TextCode;}
    public String getTextCode(){ return this.TextCode; }
    public String getRootSymbol()
    {
        if(this.RootSymbol==null)
        {
            this.RootSymbol = Symbol;
        }
        return this.RootSymbol;
    }
    public String getSymbol()
    {
        return this.Symbol;
    }
    public String getType()
    {
        return this.Type;
    }
    public int getItemSize()
    {
        return this.ItemSize;
    }
    public int getFullSize()
    {
        return this.FullSize;
    }
    public int getOffset()
    {
        return this.Offset;
    }

    public DataType getDataType()
    {
        switch (Type) {
            case "byte":     return DataType._byte;
            case "word":     return DataType._word;
            case "dword":    return DataType._dword;
            case "qword":    return DataType._qword;
            case "quword":   return DataType._qword;
            case "ddword":   return DataType._qword;
            case "pointer":  return DataType._pointer;
            case "real":     return DataType._real;
            default:
                return DataType.None;

        }
    }

    /** True if the type is a user-defined structure rather than one of the built-in scalar types. */
    public boolean isStructure()
    {
        switch (Type) {
            case "byte": case "word": case "dword": case "qword":
            case "pointer": case "real": case "ddword": case "quword":
                return false;
            default:
                return true;
        }
    }

    /**
     * Instructions that can access a variable of this type directly.
     * Returns null if no instruction can (a structure, or a type without load/store support).
     */
    public int[] InstructionHandler()
    {
        int[] res=null;
        switch (Type) {
            case "byte"   :   res = new int[]{TypeInstruction.ADDRH,TypeInstruction.ADDRL,TypeInstruction.LDBI,TypeInstruction.SDBI,TypeInstruction.ANDM,TypeInstruction.NANDM,TypeInstruction.ORM,TypeInstruction.XORM};    break;
            case "word"   :   res = new int[]{TypeInstruction.ADDRH,TypeInstruction.ADDRL,TypeInstruction.LDWI,TypeInstruction.SDWI};    break;
            case "dword"  :   res = new int[]{TypeInstruction.ADDRH,TypeInstruction.ADDRL,TypeInstruction.LDRI,TypeInstruction.SDRI};    break;
            case "pointer"  : res = new int[]{TypeInstruction.ADDRH,TypeInstruction.ADDRL,TypeInstruction.LDRI,TypeInstruction.SDRI};    break;
            default:
                break;
        }
        return res;
    }

}
