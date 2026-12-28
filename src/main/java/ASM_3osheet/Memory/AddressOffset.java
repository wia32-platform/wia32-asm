// SPDX-License-Identifier: (GPL-3.0-only WITH LicenseRef-Compiler-Runtime-Exception) OR LicenseRef-Commercial
package ASM_3osheet.Memory;

public class AddressOffset {

    public String complexid;
    private int Address;
    private int Offset;

    public AddressOffset(String complexid, int Address, int Offset)
    {

     this.complexid = complexid;
     this.Address   = Address;
     this.Offset    = Offset;

    }

    public int GetAddress()
    {
        return this.Address;
    }
    public int GetOffset()
    {
        return this.Offset;
    }

}
