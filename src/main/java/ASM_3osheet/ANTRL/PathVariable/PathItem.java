// SPDX-License-Identifier: (GPL-3.0-only WITH LicenseRef-Compiler-Runtime-Exception) OR LicenseRef-Commercial
package ASM_3osheet.ANTRL.PathVariable;

public class PathItem {

    private String name;
    private Integer arrayCols;

    public PathItem(String name) {
        this.name = name;
    }

    public PathItem(Integer arrayCols) {
        this.arrayCols = arrayCols;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getArrayCols() {
        return arrayCols;
    }

    public void setArrayCols(Integer arrayCols) {
        this.arrayCols = arrayCols;
    }
}
