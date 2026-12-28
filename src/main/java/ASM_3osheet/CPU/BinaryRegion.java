// SPDX-License-Identifier: (GPL-3.0-only WITH LicenseRef-Compiler-Runtime-Exception) OR LicenseRef-Commercial
package ASM_3osheet.CPU;

public class BinaryRegion {

    public TypeRegions Type;

    private int StartAddress;

    private int EndAddress;

    private byte[] Binaries;

    public BinaryRegion(TypeRegions Type)
    {
             this.Type = Type;
    }

    public void SetSatrtAddress(int StartAddress)
    {
             this.StartAddress = StartAddress;
    }
    public void SetEndAddress(int EndAddress)
    {
             this.EndAddress = EndAddress;
    }
    public void SetBynary(byte[] Binaries)
    {
             this.Binaries = Binaries;
    }
    public void UpdateBynary(int Address, byte[] Binaries)
    {
      for (int i=0; i<Binaries.length;i++) {

              this.Binaries[Address+i] = Binaries[i];

      }

    }
    public  byte[]  GetBynary()
    {
             return Binaries;
    }
    public int StartAddress()
    {
          return StartAddress;
    }

    public int EndAddress()
    {
          return EndAddress;
    }
}
