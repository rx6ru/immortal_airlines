package com.xyzstore.immortal_airlines.dto;

public enum SearchType {
    BEST("best"),        // Balanced mix of price, duration, and convenience
    CHEAP("cheap"),      // Lowest cost options
    FAST("fast");        // Shortest duration
    
    private final String value;
    
    SearchType(String value) {
        this.value = value;
    }
    
    public String getValue() {
        return value;
    }
    
    public static SearchType fromString(String value) {
        for (SearchType type : SearchType.values()) {
            if (type.value.equalsIgnoreCase(value)) {
                return type;
            }
        }
        return BEST; // Default
    }
}