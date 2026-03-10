package com.fincobox.uiautomation.config;

import com.fincobox.uiautomation.AutomationConfig;
import com.fincobox.uiautomation.Platform;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import java.util.Properties;

/**
 * Central runtime configuration for the automation framework.
 * Resolution order: system properties → env → config file (YAML/properties).
 * Thread-safe; suitable for parallel execution and CI/CD.
 */
public final class ConfigManager {

    private static final String CONFIG_DIR_ENV = "INVENTORY_DIR";
    private static final String DEFAULT_BASE_URL = "https://www.uat-app.fincobox.com";

    private final AutomationConfig automationConfig;
    private final Path configDir;
    private final Properties overrides;

    private ConfigManager(AutomationConfig automationConfig, Path configDir, Properties overrides) {
        this.automationConfig = automationConfig != null ? automationConfig : AutomationConfig.fromEnv();
        this.configDir = configDir;
        this.overrides = overrides != null ? overrides : new Properties();
    }

    /** Build ConfigManager from env and optional config directory (e.g. docs/automation). */
    public static ConfigManager create(Path configDir) {
        AutomationConfig auto = configDir != null && Files.exists(configDir)
            ? AutomationConfig.fromEnvAndFile(configDir)
            : AutomationConfig.fromEnv();
        return new ConfigManager(auto, configDir, null);
    }

    public static ConfigManager create() {
        Path dir = resolveConfigDir();
        return create(dir);
    }

    private static Path resolveConfigDir() {
        String env = System.getenv(CONFIG_DIR_ENV);
        if (env != null && !env.isBlank()) return Path.of(env);
        Path cwd = Path.of(System.getProperty("user.dir", ""));
        if (cwd.getFileName().toString().equals("ui-automation")) cwd = cwd.getParent();
        return cwd.resolve("docs").resolve("automation");
    }

    // --- Delegates to AutomationConfig ---
    public Platform getPlatform() { return automationConfig.getPlatform(); }
    public boolean isHeadless() { return automationConfig.isHeadless(); }
    /** Browser for WEB platform: chrome, firefox, safari. Default chrome. */
    public String getBrowser() { return automationConfig.getBrowser(); }
    public String getAppiumUrl() { return automationConfig.getAppiumUrl(); }
    public String getAndroidAppPath() { return automationConfig.getAndroidAppPath(); }
    public String getAndroidDeviceName() { return automationConfig.getAndroidDeviceName(); }
    public String getAndroidUdid() { return automationConfig.getAndroidUdid(); }
    public String getIosAppPath() { return automationConfig.getIosAppPath(); }
    public String getIosDeviceName() { return automationConfig.getIosDeviceName(); }
    public String getIosUdid() { return automationConfig.getIosUdid(); }

    /** Base URL for the app under test (env BASE_URL or config file; default UAT). */
    public String getBaseUrl() {
        String url = automationConfig.getBaseUrl();
        if (url != null && !url.isBlank()) return url.replaceAll("/$", "");
        return getString("BASE_URL", DEFAULT_BASE_URL);
    }

    public Path getConfigDir() { return configDir; }

    /** Get string by key: overrides → system property → env (key uppercased, dots → underscores). */
    public String getString(String key, String defaultValue) {
        if (key == null || key.isBlank()) return defaultValue;
        if (overrides.containsKey(key)) return overrides.getProperty(key);
        String prop = System.getProperty(key);
        if (prop != null && !prop.isBlank()) return prop;
        String envKey = key.toUpperCase().replace(".", "_").replace("-", "_");
        String env = System.getenv(envKey);
        return env != null && !env.isBlank() ? env : defaultValue;
    }

    public Optional<String> getString(String key) {
        String v = getString(key, null);
        return v != null && !v.isBlank() ? Optional.of(v) : Optional.empty();
    }

    public int getInt(String key, int defaultValue) {
        String v = getString(key, null);
        if (v == null || v.isBlank()) return defaultValue;
        try { return Integer.parseInt(v.trim()); } catch (NumberFormatException e) { return defaultValue; }
    }

    public long getLong(String key, long defaultValue) {
        String v = getString(key, null);
        if (v == null || v.isBlank()) return defaultValue;
        try { return Long.parseLong(v.trim()); } catch (NumberFormatException e) { return defaultValue; }
    }

    public boolean getBoolean(String key, boolean defaultValue) {
        String v = getString(key, null);
        if (v == null || v.isBlank()) return defaultValue;
        return "true".equalsIgnoreCase(v.trim()) || "1".equals(v.trim());
    }

    /** Expose underlying automation config for driver creation. */
    public AutomationConfig getAutomationConfig() { return automationConfig; }
}
