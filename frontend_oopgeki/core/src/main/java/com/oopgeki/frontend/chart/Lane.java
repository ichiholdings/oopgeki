package com.oopgeki.frontend.chart;

public enum Lane {
    LEFT(0),
    MID_LEFT(1),
    MID_RIGHT(2),
    RIGHT(3);

    public final int column;

    Lane(int column) {
        this.column = column;
    }
}
