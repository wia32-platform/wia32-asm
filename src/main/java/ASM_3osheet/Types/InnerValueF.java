// SPDX-License-Identifier: (GPL-3.0-only WITH LicenseRef-Compiler-Runtime-Exception) OR LicenseRef-Commercial
package ASM_3osheet.Types;

public class InnerValueF {
    public float value;

    private static final int[] SCALES = {1, 16, 256, 4096};

    public InnerValueF(float value) {
        this.value = value;
    }

    public int getScale() {
        for (int i = SCALES.length - 1; i >= 0; i--) {
            long scaledValue = Math.round(value * SCALES[i]);
            if (scaledValue >= -65536 && scaledValue <= 65535) {
                return i;
            }
        }
        throw new IllegalArgumentException("Number " + value + " bigest!");
    }

    public int getImm17() {
        int scaleIndex = getScale();
        long scaledValue = Math.round(value * SCALES[scaleIndex]);
        return (int) scaledValue & 0x1FFFF;
    }
}
