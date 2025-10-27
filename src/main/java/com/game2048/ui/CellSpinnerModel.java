package com.game2048.ui;

import javax.swing.*;

/**
 * Cell spinner model
 * Cell is a power of two, because of that it should have its own spinner, that can increase power and decrease, also it validates input
 */
public class CellSpinnerModel extends SpinnerNumberModel {
    public int currentCellValue = 0;

    @Override
    public Object getNextValue() {
        currentCellValue++;
        return getValue();
    }

    @Override
    public Object getPreviousValue() {
        if (currentCellValue != 0) {
            currentCellValue--;
        }
        return getValue();
    }

    @Override
    public Object getValue() {
        if (currentCellValue < 0) {
            currentCellValue = 0;
        }
        return (int)Math.round(currentCellValue == 0 ? 0 : Math.pow(2, currentCellValue));
    }

    @Override
    public void setValue(Object value) {
        if (value instanceof Integer) {
            int num = (int)value;
            if (num == 0) {
                currentCellValue = 0;
            } else if (num == 1) {
                currentCellValue = -1;
            } else if ((num > 0) && ((num & (num - 1)) == 0)) { // if number is a power of two
                currentCellValue = (int) (Math.log(num) / Math.log(2));
            } else {
                currentCellValue = -1;
            }
        }
        super.setValue(currentCellValue);
    }
}
