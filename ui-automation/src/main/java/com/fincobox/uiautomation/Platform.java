package com.fincobox.uiautomation;

/**
 * Supported automation platforms. Use PLATFORM env (web, android, ios) to select.
 */
public enum Platform {
    WEB,
    ANDROID,
    IOS;

    public static Platform fromString(String value) {
        if (value == null || value.isBlank()) return WEB;
        switch (value.trim().toLowerCase()) {
            case "android": return ANDROID;
            case "ios": return IOS;
            default: return WEB;
        }
    }

    public boolean isWeb() { return this == WEB; }
    public boolean isAndroid() { return this == ANDROID; }
    public boolean isIos() { return this == IOS; }
    public boolean isMobile() { return isAndroid() || isIos(); }
}
