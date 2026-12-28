// SPDX-License-Identifier: (GPL-3.0-only WITH LicenseRef-Compiler-Runtime-Exception) OR LicenseRef-Commercial
package ASM_3osheet.Types;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

import ASM_3osheet.CPU.DataType;

public class DataValue {

    public int ConstDataAddress;
    public int SymbolAddress ;
    public DataType Type;
    public byte[] Datapool;
    public ComplexId complexid;
    public int RegionAddress;
    public String TextCode;

    public DataValue(ComplexId complexid,float fl)
    {
         this.Datapool = new byte[4];
         ByteBuffer.wrap(Datapool).putFloat(0, fl);
         this.Type = DataType._dword;
         this.complexid = complexid;

    }

    public DataValue(ComplexId complexid,int INTval)
    {
        this.Datapool = new byte[4];
        this.Datapool[0]=(byte)((INTval>>24)&0xFF);
        this.Datapool[1]=(byte)((INTval>>16)&0xFF);
        this.Datapool[2]=(byte)((INTval>>8)&0xFF);
        this.Datapool[3]=(byte)(INTval&0xFF);
        this.Type = DataType._dword;
        this.complexid = complexid;
    }

    public DataValue(ComplexId complexid,short INTval)
    {
        this.Datapool = new byte[2];
        this.Datapool[0]=(byte)((INTval>>8)&0xFF);
        this.Datapool[1]=(byte)(INTval&0xFF);
        this.Type = DataType._word;
        this.complexid = complexid;
    }
    public DataValue(ComplexId complexid,byte _byte)
    {
            this.Datapool = new byte[1];
            this.Datapool[0]=(byte)(_byte&0xFF);
            this.Type = DataType._byte;
            this.complexid = complexid;
    }

    public DataValue(ComplexId complexid,long Longval)
    {
        this.Datapool = new byte[8];

        this.Datapool[0] = (byte)((Longval >> 56) & 0xFF);
        this.Datapool[1] = (byte)((Longval >> 48) & 0xFF);
        this.Datapool[2] = (byte)((Longval >> 40) & 0xFF);
        this.Datapool[3] = (byte)((Longval >> 32) & 0xFF);

        this.Datapool[4] = (byte)((Longval >> 24) & 0xFF);
        this.Datapool[5] = (byte)((Longval >> 16) & 0xFF);
        this.Datapool[6] = (byte)((Longval >> 8) & 0xFF);
        this.Datapool[7] = (byte)(Longval & 0xFF);

        this.Type = DataType._qword;
        this.complexid = complexid;
    }

    public DataValue(ComplexId complexid,String str)
    {
            this.Datapool=str.getBytes(StandardCharsets.UTF_8);
            this.Type = DataType._string;
            this.complexid = complexid;
    }
    public DataValue(ComplexId complexid, byte[] datapool) {
    this.complexid = complexid;
    this.Datapool = datapool;

    switch (complexid.getDataType()) {
        case _byte:      this.Type = DataType._bytearray; break;
        case _word:      this.Type = DataType._wordarray; break;
        case _dword:     this.Type = DataType._dwordarray; break;
        case _qword:     this.Type = DataType._qwordarray; break;
        case _pointer:   this.Type = DataType._pointerarray; break;
        case _real:      this.Type = DataType._realarray; break;
        case _structure: this.Type = DataType._structurearray; break;
        default:         this.Type = DataType.None; break;
    }
}
    public DataValue(ComplexId complexid,int[] pool)
    {
            this.Datapool=new byte[pool.length*4];
            this.Type = DataType._dwordarray;
            this.complexid = complexid;
    }
        public DataValue(ComplexId complexid,short[] pool)
    {
            this.Datapool=new byte[pool.length*2];
            this.Type = DataType._wordarray;
            this.complexid = complexid;
    }
    public DataValue(ComplexId complexid,float[] pool)
    {
            this.Datapool=new byte[pool.length*4];
            this.Type = DataType._realarray;
            this.complexid = complexid;
    }

}
