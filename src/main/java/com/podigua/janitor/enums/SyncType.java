package com.podigua.janitor.enums;


public enum SyncType {
    content("文件内容"),
    size_time("大小与时间");
    private final String label;

    SyncType(String label) {
        this.label = label;
    }

    @Override
    public String toString(){
        return this.label;
    }
}
