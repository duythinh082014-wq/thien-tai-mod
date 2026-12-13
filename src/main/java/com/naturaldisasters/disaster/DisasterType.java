package com.naturaldisasters.disaster;

public enum DisasterType {
    TORNADO("Lốc Xoáy"),
    METEOR("Mưa Thiên Thạch"),
    EARTHQUAKE("Động Đất"),
    STORM("Bão Sét Cuồng Nộ");

    private final String displayName;

    DisasterType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static DisasterType fromString(String s) {
        if (s == null) return null;
        return switch (s.toLowerCase()) {
            case "tornado", "locxoay" -> TORNADO;
            case "meteor", "thienthach" -> METEOR;
            case "earthquake", "dongdat" -> EARTHQUAKE;
            case "storm", "baoset" -> STORM;
            default -> null;
        };
    }
}
