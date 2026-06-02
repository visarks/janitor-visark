package com.podigua.janitor.lang;


public enum DataSizeUnit {


    B("b", DataSize.bytes(1)),

    KB("k", DataSize.ofKilobytes(1)),

    MB("m", DataSize.ofMegabytes(1)),

    GB("g", DataSize.ofGigabytes(1)),

    TB("t", DataSize.ofTerabytes(1));


    private final String suffix;

    private final DataSize size;


    DataSizeUnit(String suffix, DataSize size) {
        this.suffix = suffix;
        this.size = size;
    }

    public DataSize size() {
        return this.size;
    }

    public static DataSizeUnit fromSuffix(String suffix) {
        for (DataSizeUnit candidate : values()) {
            if (candidate.suffix.equalsIgnoreCase(suffix) || candidate.name().equalsIgnoreCase(suffix)) {
                return candidate;
            }
        }
        throw new IllegalArgumentException("Unknown data unit suffix '" + suffix + "'");
    }

}
