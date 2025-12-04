package com.swacorp.pdos.etl.library.enumerable;

import lombok.Getter;

@Getter
public enum TimeType {
    DAYS("DAYS"),
    MONTHS("MONTHS"),
    YEARS("YEARS");

    private TimeType(String timeType) {
        this.timeType = timeType;
    }

    private final String timeType;

}
