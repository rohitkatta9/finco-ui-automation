package com.fincobox.uiautomation;

import org.yaml.snakeyaml.Yaml;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

/**
 * Platform and capabilities for automation. Reads from env (PLATFORM, ANDROID_*, IOS_*, BASE_URL, etc.)
 * and optionally from docs/automation/automation-config.yaml.
 */
public final class AutomationConfig {

    private static final String ENV_PLATFORM = "PLATFORM";
    private static final String ENV_BASE_URL = "BASE_URL";
    private static final String ENV_HEADLESS = "HEADLESS";
    private static final String ENV_BROWSER = "BROWSER";
    private static final String ENV_ANDROID_APP = "ANDROID_APP";
    private static final String ENV_ANDROID_DEVICE = "ANDROID_DEVICE";
    private static final String ENV_ANDROID_UDID = "ANDROID_UDID";
    private static final String ENV_IOS_APP = "IOS_APP";
    private static final String ENV_IOS_DEVICE = "IOS_DEVICE";
    private static final String ENV_IOS_UDID = "IOS_UDID";
    private static final String ENV_APPIUM_URL = "APPIUM_URL";

    private final Platform platform;
    private final String baseUrl;
    private final boolean headless;
    private final String browser;
    private final String androidAppPath;
    private final String androidDeviceName;
    private final String androidUdid;
    private final String iosAppPath;
    private final String iosDeviceName;
    private final String iosUdid;
    private final String appiumUrl;

    public AutomationConfig(Platform platform, String baseUrl, boolean headless, String browser,
                            String androidAppPath, String androidDeviceName, String androidUdid,
                            String iosAppPath, String iosDeviceName, String iosUdid,
                            String appiumUrl) {
        this.platform = platform != null ? platform : Platform.WEB;
        this.baseUrl = baseUrl != null ? baseUrl : "";
        this.headless = headless;
        this.browser = (browser != null && !browser.isBlank()) ? browser.trim().toLowerCase() : "chrome";
        this.androidAppPath = androidAppPath;
        this.androidDeviceName = androidDeviceName;
        this.androidUdid = androidUdid;
        this.iosAppPath = iosAppPath;
        this.iosDeviceName = iosDeviceName;
        this.iosUdid = iosUdid;
        this.appiumUrl = appiumUrl != null && !appiumUrl.isBlank() ? appiumUrl : "http://127.0.0.1:4723";
    }

    public static AutomationConfig fromEnv() {
        return fromEnvAndFile(null);
    }

    public static AutomationConfig fromEnvAndFile(Path configDir) {
        Platform platform = Platform.fromString(System.getenv(ENV_PLATFORM));
        String baseUrl = System.getenv(ENV_BASE_URL);
        boolean headless = "true".equalsIgnoreCase(System.getenv(ENV_HEADLESS));
        String browser = System.getenv(ENV_BROWSER);
        String androidApp = System.getenv(ENV_ANDROID_APP);
        String androidDevice = System.getenv(ENV_ANDROID_DEVICE);
        String androidUdid = System.getenv(ENV_ANDROID_UDID);
        String iosApp = System.getenv(ENV_IOS_APP);
        String iosDevice = System.getenv(ENV_IOS_DEVICE);
        String iosUdid = System.getenv(ENV_IOS_UDID);
        String appiumUrl = System.getenv(ENV_APPIUM_URL);

        if (configDir != null && Files.exists(configDir.resolve("automation-config.yaml"))) {
            try {
                Yaml yaml = new Yaml();
                @SuppressWarnings("unchecked")
                Map<String, Object> root = yaml.load(Files.newInputStream(configDir.resolve("automation-config.yaml")));
                if (root != null) {
                    if (platform == Platform.WEB && root.containsKey("platform"))
                        platform = Platform.fromString(String.valueOf(root.get("platform")));
                    if ((baseUrl == null || baseUrl.isBlank()) && root.containsKey("baseUrl"))
                        baseUrl = String.valueOf(root.get("baseUrl"));
                    if (browser == null && root.containsKey("browser"))
                        browser = String.valueOf(root.get("browser"));
                    @SuppressWarnings("unchecked")
                    Map<String, Object> web = (Map<String, Object>) root.get("web");
                    if (web != null && browser == null && web.containsKey("browser"))
                        browser = String.valueOf(web.get("browser"));
                    @SuppressWarnings("unchecked")
                    Map<String, Object> android = (Map<String, Object>) root.get("android");
                    if (android != null) {
                        if (androidApp == null && android.containsKey("appPath")) androidApp = String.valueOf(android.get("appPath"));
                        if (androidDevice == null && android.containsKey("deviceName")) androidDevice = String.valueOf(android.get("deviceName"));
                        if (androidUdid == null && android.containsKey("udid")) androidUdid = String.valueOf(android.get("udid"));
                    }
                    @SuppressWarnings("unchecked")
                    Map<String, Object> ios = (Map<String, Object>) root.get("ios");
                    if (ios != null) {
                        if (iosApp == null && ios.containsKey("appPath")) iosApp = String.valueOf(ios.get("appPath"));
                        if (iosDevice == null && ios.containsKey("deviceName")) iosDevice = String.valueOf(ios.get("deviceName"));
                        if (iosUdid == null && ios.containsKey("udid")) iosUdid = String.valueOf(ios.get("udid"));
                    }
                    if (appiumUrl == null && root.containsKey("appiumUrl")) appiumUrl = String.valueOf(root.get("appiumUrl"));
                }
            } catch (IOException ignored) {}
        }

        return new AutomationConfig(platform, baseUrl, headless, browser,
            androidApp, androidDevice, androidUdid,
            iosApp, iosDevice, iosUdid,
            appiumUrl);
    }

    public Platform getPlatform() { return platform; }
    public String getBaseUrl() { return baseUrl; }
    public boolean isHeadless() { return headless; }
    /** Browser for WEB platform: chrome, firefox, safari. Default chrome. */
    public String getBrowser() { return browser; }
    public String getAndroidAppPath() { return androidAppPath; }
    public String getAndroidDeviceName() { return androidDeviceName; }
    public String getAndroidUdid() { return androidUdid; }
    public String getIosAppPath() { return iosAppPath; }
    public String getIosDeviceName() { return iosDeviceName; }
    public String getIosUdid() { return iosUdid; }
    public String getAppiumUrl() { return appiumUrl; }
}
