// SPDX-License-Identifier: (GPL-3.0-only WITH LicenseRef-Compiler-Runtime-Exception) OR LicenseRef-Commercial
package ASM_3osheet.Memory;

import java.util.List;

import ASM_3osheet.Types.DataValue;

public class BinaryMemoryWriter {

        public static int ToTable(List<Byte> memory,DataValue dv)
        {

            for (Byte byte1 : dv.Datapool) {
                 memory.add(byte1);
            }
            return 0;
        }

}
