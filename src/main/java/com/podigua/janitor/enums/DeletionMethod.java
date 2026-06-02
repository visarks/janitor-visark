package com.podigua.janitor.enums;

public enum DeletionMethod {
    direct("直接删除"),
    trash("回收站");
    private final String label;

    DeletionMethod(String label) {
        this.label = label;
    }
}
