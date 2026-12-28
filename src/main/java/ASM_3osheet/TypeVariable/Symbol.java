// SPDX-License-Identifier: (GPL-3.0-only WITH LicenseRef-Compiler-Runtime-Exception) OR LicenseRef-Commercial
package ASM_3osheet.TypeVariable;

import java.util.ArrayList;
import java.util.List;
import ASM_3osheet.CPU.ImmediateType;
import ASM_3osheet.CPU.TypeInstruction;
import ASM_3osheet.Types.ImmediateOperand;
import ASM_3osheet.Types.InnerValue;

public class Symbol {

    private ImmediateOperand immediateOperand;
    private String name;
    private String type;
    private List<Symbol> fields;
    private List<InnerValue> array;
    private int typeSize = 0;
    private byte[] dataObject;
    private int shadowAddress;
    private String textCode;

    public Symbol(String name, String type) {
        this.name = name;
        this.type = type;
        this.immediateOperand = new ImmediateOperand(0, ImmediateType.Address);
    }

    public void addField(Symbol sm) {
        if (this.fields == null) {
            this.fields = new ArrayList<>();
        }
        this.fields.add(sm);
    }

    public int setArrSize(List<InnerValue> sourceFields) {
        int sz = 1;
        if (this.array == null) {
            this.array = new ArrayList<>();
        }
        for (InnerValue innerValue : sourceFields) {
            this.array.add(new InnerValue(innerValue.value));
            sz *= innerValue.value;
        }
        return sz;
    }

    public Symbol getField(String fieldName) {
        if (fields == null || fieldName == null) {
            return null;
        }
        for (Symbol symbol : fields) {
            if (fieldName.equals(symbol.getName())) {
                return symbol;
            }
        }
        return null;
    }

    public int[] getArrayAsIntArray() {
        if (array == null) {
            return null;
        }
        return array.stream()
                .mapToInt(inv -> inv.value)
                .toArray();
    }

    public ImmediateOperand getImmediateOperand() {
        return immediateOperand;
    }

    public void setImmediateOperand(ImmediateOperand immediateOperand) {
        this.immediateOperand = immediateOperand;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public List<Symbol> getFields() {
        return fields;
    }

    public void setFields(List<Symbol> fields) {
        this.fields = fields;
    }

    public List<InnerValue> getArray() {
        return array;
    }

    public void setArray(List<InnerValue> array) {
        this.array = array;
    }

    public int getTypeSize() {
        return typeSize;
    }

    public void setTypeSize(int typeSize) {
        this.typeSize = typeSize;
    }

    public byte[] getDataObject() {
        return dataObject;
    }

    public void setDataObject(byte[] dataObject) {
        this.dataObject = dataObject;
    }

    public int getShadowAddress() {
        return shadowAddress;
    }

    public void setShadowAddress(int shadowAddress) {
        this.shadowAddress = shadowAddress;
    }

    public String getTextCode() {
        return textCode;
    }

    public void setTextCode(String textCode) {
        this.textCode = textCode;
    }

}
