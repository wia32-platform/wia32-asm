// SPDX-License-Identifier: (GPL-3.0-only WITH LicenseRef-Compiler-Runtime-Exception) OR LicenseRef-Commercial
package ASM_3osheet.ISA;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class REGISTER {

    private static final Map<String, Integer> REGISTERS;

    static {
        String[] names = {
            "R0",   "R1",   "R2",   "R3",   "R4",   "R5",   "R6",   "R7",
            "CNXT", "PC",   "FP",   "SP",   "LP",   "R13",  "R14",  "R15",
            "R16",  "R17",  "R18",  "R19",  "R20",  "R21",  "R22",  "R23",
            "R24",  "R25",  "R26",  "R27",  "R28",  "R29",  "R30",  "R31"
        };

        Map<String, Integer> tempMap = new HashMap<>();

        for (int i = 0; i < names.length; i++) {
            tempMap.put(names[i], i);
        }

        REGISTERS = Collections.unmodifiableMap(tempMap);
    }

    public static Integer get(String name) {

        Integer t = REGISTERS.get(name);
        if(t==null){return -1;}
        return t;
    }

    public static boolean exists(String name) {
        return REGISTERS.containsKey(name);
    }
}
