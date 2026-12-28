// SPDX-License-Identifier: (GPL-3.0-only WITH LicenseRef-Compiler-Runtime-Exception) OR LicenseRef-Commercial
package ASM_3osheet.ISA;

import java.util.List;

import ASM_3osheet.CPU.ImmediateType;
import ASM_3osheet.CPU.InstructionGroup;
import ASM_3osheet.CPU.TypeInstruction;
import ASM_3osheet.Compile.CompileException;
import ASM_3osheet.Memory.AddressManager;
import ASM_3osheet.Memory.DataInfo;
import ASM_3osheet.TypeVariable.Symbol;
import ASM_3osheet.TypeVariable.SymbolTable;
import ASM_3osheet.Types.ComplexId;
import ASM_3osheet.Types.DataValue;
import ASM_3osheet.Types.ImmediateOperand;

public class RegisterWideImmediate extends ISA{

    public int Type;
    public Integer                    RA;
    public ImmediateOperand immediateOperand;
    int vl=-1;
    SymbolTable symbolTable;
    AddressManager addressManager = null;
    List<DataValue> datainit;
    public RegisterWideImmediate(int Type,
        int RA,
        ImmediateOperand immediateOperand,
        SymbolTable symbolTable,
        List<DataValue> datainit)
    {
          this.Type=Type;
          this.RA=RA;
          this.immediateOperand = immediateOperand;
          this.symbolTable=symbolTable;
          this.SetGroup(TypeInstruction.GROUP_MAP.get(Type));
          this.addressManager = new AddressManager(symbolTable);
          this.datainit=datainit;
    }
        public RegisterWideImmediate(int Type)
    {
          this.Type=Type;
          this.SetGroup(TypeInstruction.GROUP_MAP.get(Type));
    }
    @Override
    public  int  Bin()
    {

             if(immediateOperand!=null)
             {
                 if (immediateOperand.typeSymbolProgram == ImmediateType.Symbol)
                {
                    vl = addressManager.getAddress(txtLine,immediateOperand.Symbol);
                    if (vl < 0 || vl > 262143)
                    {
                        // the address field of the instruction is 19 bits
                        throw new CompileException("Error: line " + numLine + ": " + txtLine + ".  the address " + vl + " of '"
                                + immediateOperand.Symbol + "' does not fit into the instruction (0..262143): the data is too big");
                    }
                     DataInfo di = new DataInfo(symbolTable);

                    ComplexId ci = di.getType(txtLine,immediateOperand.Symbol);

                    int[] typehan = ci.InstructionHandler();
                    boolean addressOnly = (Type == TypeInstruction.ADDRL || Type == TypeInstruction.ADDRH);
                    if (addressOnly)
                    {
                        // the address of an object does not depend on its type (a structure, a real, an 8-byte value ...);
                        // the path itself has been checked by getAddress / getType above
                        typehan = new int[]{Type};
                    }
                    if (typehan == null)
                    {
                        String where = "Error: line " + numLine + ": " + txtLine + ".  ";
                        if (ci.isStructure())
                        {
                            throw new CompileException(where + "'" + immediateOperand.Symbol + "' is a structure (type "
                                    + ci.getType() + "): the instruction needs a single value, "
                                    + "use one of its fields, e.g. " + immediateOperand.Symbol + ".<field>");
                        }
                        throw new CompileException(where + "type '" + ci.getType()
                                + "' of '" + immediateOperand.Symbol + "' is not supported by this instruction");
                    }
                    boolean iscorrect=false;
                    for (int tps  : typehan) {
                           if(Type==tps)
                           {
                               iscorrect = true;
                               break;
                           }
                    }

                            if(!iscorrect)
                            {
                                throw new CompileException("Error: "+txtLine+".  the instruction does not correspond to the variable type");
                            }

                }
                if (immediateOperand.typeSymbolProgram == ImmediateType.LabelOffset)
                {
                    vl = symbolTable.getLabel("line:"+numLine+". "+txtLine,immediateOperand.Symbol).Address;

                    vl = (vl - (Address))/4;

                    if(vl<0)
                    {
                        vl = Math.abs(vl);
                        vl|=1<<TypeInstruction.SignedWideImmediate;
                    }
                }
                else if(immediateOperand.typeSymbolProgram == ImmediateType.Address)
                {vl = immediateOperand.integer;}

                else if(immediateOperand.typeSymbolProgram == ImmediateType.LabelAddress)
                {
                   vl = symbolTable.getLabel("line:"+numLine+". "+txtLine,immediateOperand.Symbol).Address;
                }

                else if(immediateOperand.typeSymbolProgram == ImmediateType.Data)
                {

                    DataValue result = null;
                    for (DataValue item : datainit)
                    {
                        if (item.complexid.getSymbol() != null && item.complexid.getSymbol().equals(immediateOperand.Symbol))
                        {
                            result = item;
                            break;
                        }
                    }

                    if(result!=null)
                    {
                        vl = result.ConstDataAddress;
                    }

                }
             }

            Binary = ((Type<<TypeInstruction.Opcode)|(RA<<TypeInstruction.RA4bit)|vl);

            return Binary;
    }

        @Override
      public void Decode(int bin)
      {
              RA = (bin>>TypeInstruction.RA4bit)&0xF;
              vl = (bin&0xFFFFF);
              Address=0;
      }

            @Override
    public  String  Log()
    {
                   String sign="";

                  if( (vl &  (1 << TypeInstruction.SignedWideImmediate))>0)
                  {
                        sign="-";
                        vl = vl & ~(1 <<TypeInstruction.SignedWideImmediate);
                  }

                  return " R"+RA+" Address: "+sign+vl;
    }
        @Override
    public  void  SetGroup(InstructionGroup InstructionGroup)
    {
              this.InstructionGroup=InstructionGroup;
    }

}
