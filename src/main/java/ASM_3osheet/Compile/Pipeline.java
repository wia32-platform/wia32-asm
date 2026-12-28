// SPDX-License-Identifier: (GPL-3.0-only WITH LicenseRef-Compiler-Runtime-Exception) OR LicenseRef-Commercial
package ASM_3osheet.Compile;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;

import org.antlr.v4.runtime.BaseErrorListener;
import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.RecognitionException;
import org.antlr.v4.runtime.Recognizer;
import org.antlr.v4.runtime.tree.ParseTree;
import ASM_3osheet.ANTRL.Instruction.ASM;
import ASM_3osheet.ANTRL.Instruction.Literals;
import ASM_3osheet.ANTRL.Visitor.ASMCommandVisitor;
import ASM_3osheet.ANTRL.Visitor.ArraysDataInitVisitor;
import ASM_3osheet.ANTRL.Visitor.CreateDataVisit;
import ASM_3osheet.ANTRL.Visitor.DataTypesVisitor;
import ASM_3osheet.ANTRL.Visitor.InitDataVisitor;
import ASM_3osheet.CPU.BinaryRegion;
import ASM_3osheet.CPU.DataType;
import ASM_3osheet.CPU.TypeRegions;
import ASM_3osheet.ISA.ISA;
import ASM_3osheet.Memory.AddressManager;
import ASM_3osheet.Memory.DataInfo;
import ASM_3osheet.Preprocessor.Preprocessor;
import ASM_3osheet.Preprocessor.Preprocessor.Result;
import ASM_3osheet.TypeVariable.Symbol;
import ASM_3osheet.TypeVariable.SymbolTable;
import ASM_3osheet.Types.DataValue;
import ASM_3osheet.Types.InnerConstantString;

public class Pipeline
{
    ASM_3osheet.TypeVariable.SymbolTable symbolTable;
    String define;
    String program;
    AddressManager addressManager;
    DataInfo di ;
    List<InnerConstantString> stringconstant = new ArrayList<>();
    List<DataValue> datainit = new  ArrayList<>();
    List<ISA> instrlist;
    public byte[] instructionmemory;
    public byte[] datamemory;
    public List<BinaryRegion> listbinaryregions;

    public Pipeline(String define, String program)
    {
        this.symbolTable = new ASM_3osheet.TypeVariable.SymbolTable();
        this.define=define;
        this.program=program;
        this.di = new DataInfo(symbolTable);
        this.listbinaryregions = new ArrayList<>();
        this.instrlist         = new ArrayList<>();
    }

public DataInfo getDataInfo(){return di;}
public SymbolTable getSymbolTable(){return symbolTable;}

public void Preproc()
{
                    Result result =  Preprocessor.preprocess(this.program);
                    this.program = result.text;

}

public void  AST_Walking()
{
    String fullMonolithSource = program + "\n";
    CharStream input = CharStreams.fromString(fullMonolithSource);

    BaseErrorListener thrower = new BaseErrorListener() {
        @Override
        public void syntaxError(Recognizer<?, ?> recognizer, Object offendingSymbol,
                                int line, int charPositionInLine,
                                String msg, RecognitionException e) {
            throw new CompileException("line " + line + ":" + charPositionInLine
                                       + " syntax error: " + msg);
        }
    };

    Literals lexer = new Literals(input);
    lexer.removeErrorListeners();
    lexer.addErrorListener(thrower);
    CommonTokenStream tokens = new CommonTokenStream(lexer);
    ASM parser = new ASM(tokens);
    parser.removeErrorListeners();
    parser.addErrorListener(thrower);
    ParseTree tree = parser.program();

    DataTypesVisitor typesvisitor = new DataTypesVisitor(symbolTable);
    typesvisitor.visit(tree);
    CreateDataVisit createdatavisitor = new CreateDataVisit(symbolTable);
    createdatavisitor.visit(tree);
    InitDataVisitor initdatavisitor = new InitDataVisitor(symbolTable,datainit);
    initdatavisitor.visit(tree);
    ArraysDataInitVisitor arraysinitvisitor = new ArraysDataInitVisitor(symbolTable,datainit);
    arraysinitvisitor.visit(tree);

    addressManager = new AddressManager(symbolTable);
    ASMCommandVisitor commandVisitor = new ASMCommandVisitor(instrlist,symbolTable,datainit);
    commandVisitor.visit(tree);
}

    public void Optimisation()
    {
        /*
        Here are the methods for removing unused code sections from the list.
        */
    }

    public BinaryRegion ProgramAllocate(int StartAddress)
    {
        BinaryRegion programsregion = new BinaryRegion(TypeRegions.Program);
        programsregion.SetSatrtAddress(StartAddress);
         for (ISA in : instrlist)
        {
            in.Address=StartAddress;
            StartAddress+=4;
        }
        programsregion.SetEndAddress(StartAddress);
        listbinaryregions.add(programsregion);

        return programsregion;
    }

     public BinaryRegion DataAllocate(int StartAddress)
    {
        BinaryRegion dataregion = new BinaryRegion(TypeRegions.DataArea);
        dataregion.SetSatrtAddress(StartAddress);
        for (Symbol symbol : symbolTable.getVars())
        {
            /* "Not placed yet" = the variable has no block of initialized data.
               Address 0 is now legal (data starts at zero), so placement cannot be detected by the address. */
            if(symbol.getDataObject()==null)
            {

                boolean result = symbol.getName().startsWith("__ALIGN__");
                if(result){
                    StartAddress = (StartAddress + 3) & ~3;
                }
                symbol.getImmediateOperand().integer = StartAddress;
                StartAddress+=di.getSize(symbol.getTextCode(),symbol);

            }
        }
        dataregion.SetEndAddress(StartAddress);
        listbinaryregions.add(dataregion);
        di = new DataInfo(symbolTable);

        return dataregion;
    }

     public BinaryRegion DataConstantInit(int StartAddress)
    {
        BinaryRegion dataregion = new BinaryRegion(TypeRegions.DataConstants);
        dataregion.SetSatrtAddress(StartAddress);
        int regionsize = 0;

        for (DataValue dv : datainit)
        {
                 if(dv.complexid!=null)
                {
                    Symbol sym = symbolTable.getVar(dv.complexid.getRootSymbol());

                    if(sym.getDataObject()==null)
                    {
                        // __ALIGN__ names are placed on a 4-byte boundary here too (the padding stays zero in the image)
                        if(sym.getName().startsWith("__ALIGN__"))
                        {
                            int aligned = (StartAddress + 3) & ~3;
                            regionsize += aligned - StartAddress;
                            StartAddress = aligned;
                        }
                        sym.setShadowAddress(StartAddress);
                        int symsize = di.getSize(dv.complexid.getTextCode(),sym);
                        sym.setDataObject(new byte[symsize]);
                        regionsize+=symsize;
                        StartAddress+=symsize;

                   }
            }
            else
                {
                    throw new CompileException("error compile");
                }

        }

        datamemory = new byte[dataregion.StartAddress()+regionsize];

        for(DataValue dv : datainit)
        {
                if(dv.complexid!=null)
                {
                    Symbol sym = symbolTable.getVar(dv.complexid.getRootSymbol());
                    int addrdata = addressManager.getAddress(dv.complexid.getTextCode(),dv.complexid.getSymbol());

                    for (int i=0; i<dv.Datapool.length;i++)
                    {
                        int shft = addrdata+i;
                        if(shft>=sym.getDataObject().length)
                        {
                            throw new CompileException("ArrayIndexOutOfBoundsException:"+dv.complexid.getTextCode()+" Index "+shft+" out of bounds for length:"+sym.getDataObject().length);
                        }
                        else{
                        sym.getDataObject()[shft]= dv.Datapool[i];
                        }
                    }
                }
                else
                {
                    throw new CompileException("error compile");
                }
        }
        dataregion.SetEndAddress( dataregion.StartAddress()+regionsize);

        for (Symbol sym :symbolTable.getVars())
        {

            /* Address 0 is a valid shadow address of the first initialized variable, so a '> 0' check must not be used */
            if(sym.getDataObject()!=null)
            {

                int shft = 0;
                for (Byte byte1 : sym.getDataObject()) {

                    datamemory[sym.getShadowAddress()+shft]=byte1;
                    shft++;

                }

                sym.getImmediateOperand().integer = sym.getShadowAddress();
            }

        }

        listbinaryregions.add(dataregion);

        return dataregion;
    }

    public void RebuildData()
    {
        for(DataValue dv : datainit)
        {
                 if(dv.complexid!=null)
                {
                    int addrdata = addressManager.getAddress(dv.complexid.getTextCode(),dv.complexid.getSymbol());

                    if(dv.Type==DataType._string)
                    {
                        InnerConstantString ics = new InnerConstantString(dv.complexid.getTextCode(),dv.Datapool);
                        byte[] h = ics.getbyte(addressManager);
                        h[h.length-1]=0;

                        int f=0;
                        int sz = dv.complexid.getFullSize();
                        for(int i=addrdata; i<(addrdata+sz);i++)
                        {
                            if(f<h.length)
                            {datamemory[i]=h[f];}
                            else{
                                datamemory[i]=0;
                            }
                            f++;
                        }

                    }
                }
                else
                {
                    throw new CompileException("error compile");
                }
        }
    }

    public void BinaryOBJ(String path)
    {  instructionmemory = new byte[instrlist.size()*4];
       BinaryRegion common = listbinaryregions.get(CompileStates.Program);
       byte[] program =   InstructionToMemory(instrlist);
       System.arraycopy(program,0, instructionmemory,common.StartAddress(),program.length);
       common = listbinaryregions.get(CompileStates.DataConstants);
       common = listbinaryregions.get(CompileStates.DataArea);
    }

private byte[] InstructionToMemory(List<ISA> list)
{

    byte[] bytelayout = new byte[list.size() * 4];

    ByteBuffer buffer = ByteBuffer.wrap(bytelayout);

    for (ISA isa : list)
    {
        int bin = isa.Bin();
        buffer.putInt(bin);
    }

    return bytelayout;
}

}
