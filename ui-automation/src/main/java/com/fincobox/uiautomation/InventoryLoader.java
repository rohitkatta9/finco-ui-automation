package com.fincobox.uiautomation;

import org.yaml.snakeyaml.Yaml;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Loads ui-inventory and mandatory-fields YAML from a directory (e.g. docs/automation).
 * Platform-agnostic: use loadInventory(dir, platform) to prefer ui-inventory-android.yaml or ui-inventory-ios.yaml when present.
 */
public final class InventoryLoader {

    private InventoryLoader() {}

    public static List<PageInventory> loadInventory(Path dir) throws IOException {
        return loadInventory(dir, null);
    }

    /** Load inventory; if platform is ANDROID/IOS, tries ui-inventory-android.yaml or ui-inventory-ios.yaml first, then ui-inventory.yaml. */
    @SuppressWarnings("unchecked")
    public static List<PageInventory> loadInventory(Path dir, Platform platform) throws IOException {
        Path file = null;
        if (platform == Platform.ANDROID && Files.exists(dir.resolve("ui-inventory-android.yaml"))) {
            file = dir.resolve("ui-inventory-android.yaml");
        } else if (platform == Platform.IOS && Files.exists(dir.resolve("ui-inventory-ios.yaml"))) {
            file = dir.resolve("ui-inventory-ios.yaml");
        }
        if (file == null) file = dir.resolve("ui-inventory.yaml");
        if (!Files.exists(file)) {
            throw new IOException("Missing: " + file);
        }
        Yaml yaml = new Yaml();
        Map<String, Object> root = yaml.load(Files.newInputStream(file));
        if (root == null) return List.of();
        List<Map<String, Object>> pages = (List<Map<String, Object>>) root.get("pages");
        if (pages == null) return List.of();

        List<PageInventory> result = new ArrayList<>();
        for (Map<String, Object> p : pages) {
            String route = (String) p.get("route");
            String pageId = (String) p.get("pageId");
            String description = (String) p.get("description");
            boolean skipDirectNavigation = Boolean.TRUE.equals(p.get("skipDirectNavigation"));
            boolean enabled = p.get("enabled") == null || Boolean.TRUE.equals(p.get("enabled"));
            List<Map<String, Object>> elements = (List<Map<String, Object>>) p.get("elements");
            if (elements == null) elements = List.of();

            List<ElementSpec> specs = new ArrayList<>();
            for (Map<String, Object> e : elements) {
                String key = (String) e.get("key");
                String selector = (String) e.get("selector");
                String type = (String) e.get("type");
                String label = (String) e.get("label");
                String expectedState = (String) e.get("expectedState");
                String condition = (String) e.get("condition");
                String testType = (String) e.get("testType");
                if (testType == null || testType.isBlank()) testType = "UI";
                specs.add(new ElementSpec(key, selector, type, label, expectedState, condition, testType));
            }
            result.add(new PageInventory(route, pageId, description, skipDirectNavigation, enabled, specs));
        }
        return result;
    }

    public static List<MandatoryFieldPage> loadMandatoryFields(Path dir) throws IOException {
        return loadMandatoryFields(dir, null);
    }

    /** Load mandatory fields; if platform is ANDROID/IOS, tries mandatory-fields-android.yaml / mandatory-fields-ios.yaml first. */
    @SuppressWarnings("unchecked")
    public static List<MandatoryFieldPage> loadMandatoryFields(Path dir, Platform platform) throws IOException {
        Path file = null;
        if (platform == Platform.ANDROID && Files.exists(dir.resolve("mandatory-fields-android.yaml"))) {
            file = dir.resolve("mandatory-fields-android.yaml");
        } else if (platform == Platform.IOS && Files.exists(dir.resolve("mandatory-fields-ios.yaml"))) {
            file = dir.resolve("mandatory-fields-ios.yaml");
        }
        if (file == null) file = dir.resolve("mandatory-fields.yaml");
        if (!Files.exists(file)) {
            return List.of();
        }
        Yaml yaml = new Yaml();
        Map<String, Object> root = yaml.load(Files.newInputStream(file));
        if (root == null) return List.of();
        List<Map<String, Object>> pages = (List<Map<String, Object>>) root.get("pages");
        if (pages == null) return List.of();

        List<MandatoryFieldPage> result = new ArrayList<>();
        for (Map<String, Object> p : pages) {
            String route = (String) p.get("route");
            String pageId = (String) p.get("pageId");
            List<Map<String, Object>> fields = (List<Map<String, Object>>) p.get("mandatoryFields");
            if (fields == null) fields = List.of();

            List<MandatoryField> list = new ArrayList<>();
            for (Map<String, Object> f : fields) {
                String key = (String) f.get("key");
                String selector = (String) f.get("selector");
                String validationMessage = (String) f.get("validationMessage");
                list.add(new MandatoryField(key, selector, validationMessage));
            }
            result.add(new MandatoryFieldPage(route, pageId, list));
        }
        return result;
    }

    /** Find selector for an element key from the inventory (any page). */
    public static String getSelectorByKey(List<PageInventory> inventory, String elementKey) {
        if (inventory == null || elementKey == null) return null;
        for (PageInventory page : inventory) {
            for (ElementSpec el : page.elements) {
                if (elementKey.equals(el.key)) return el.selector;
            }
        }
        return null;
    }

    /** Find label for an element key from the inventory (any page). Used e.g. for expected tooltip text. */
    public static String getLabelByKey(List<PageInventory> inventory, String elementKey) {
        if (inventory == null || elementKey == null) return null;
        for (PageInventory page : inventory) {
            for (ElementSpec el : page.elements) {
                if (elementKey.equals(el.key)) return el.label;
            }
        }
        return null;
    }

    /** Load flow tests from flows.yaml (optional). Returns empty list if file does not exist. */
    @SuppressWarnings("unchecked")
    public static List<FlowSpec> loadFlows(Path dir) throws IOException {
        Path file = dir.resolve("flows.yaml");
        if (!Files.exists(file)) {
            return List.of();
        }
        Yaml yaml = new Yaml();
        Map<String, Object> root = yaml.load(Files.newInputStream(file));
        if (root == null) return List.of();
        List<Map<String, Object>> flows = (List<Map<String, Object>>) root.get("flows");
        if (flows == null) return List.of();

        List<FlowSpec> result = new ArrayList<>();
        for (Map<String, Object> f : flows) {
            String id = (String) f.get("id");
            String description = (String) f.get("description");
            String fromRoute = (String) f.get("fromRoute");
            String clickKey = (String) f.get("clickKey");
            String toRoute = (String) f.get("toRoute");
            String testType = (String) f.get("testType");
            if (testType == null || testType.isBlank()) testType = "Functional";
            List<String> verifyKeys = (List<String>) f.get("verifyKeys");
            if (verifyKeys == null) verifyKeys = List.of();
            result.add(new FlowSpec(id != null ? id : "", description != null ? description : "",
                fromRoute != null ? fromRoute : "", clickKey != null ? clickKey : "",
                toRoute != null ? toRoute : "", testType, verifyKeys));
        }
        return result;
    }

    public static final class FlowSpec {
        public final String id;
        public final String description;
        public final String fromRoute;
        public final String clickKey;
        public final String toRoute;
        /** Test type for suite filtering: UI, Functional, Non-Functional. Default Functional. */
        public final String testType;
        public final List<String> verifyKeys;

        public FlowSpec(String id, String description, String fromRoute, String clickKey, String toRoute, String testType, List<String> verifyKeys) {
            this.id = id;
            this.description = description;
            this.fromRoute = fromRoute;
            this.clickKey = clickKey;
            this.toRoute = toRoute;
            this.testType = testType != null && !testType.isBlank() ? testType : "Functional";
            this.verifyKeys = verifyKeys != null ? verifyKeys : List.of();
        }
    }

    public static final class PageInventory {
        public final String route;
        public final String pageId;
        public final String description;
        /** When true, do not navigate to this page in the main inventory run (e.g. reset-password is only reachable after forgot-password flow). */
        public final boolean skipDirectNavigation;
        /** When false, skip this page in inventory runs (e.g. reset_password disabled until hardcoded OTP). Default true. */
        public final boolean enabled;
        public final List<ElementSpec> elements;

        public PageInventory(String route, String pageId, String description, List<ElementSpec> elements) {
            this(route, pageId, description, false, true, elements);
        }

        public PageInventory(String route, String pageId, String description, boolean skipDirectNavigation, List<ElementSpec> elements) {
            this(route, pageId, description, skipDirectNavigation, true, elements);
        }

        public PageInventory(String route, String pageId, String description, boolean skipDirectNavigation, boolean enabled, List<ElementSpec> elements) {
            this.route = route;
            this.pageId = pageId;
            this.description = description;
            this.skipDirectNavigation = skipDirectNavigation;
            this.enabled = enabled;
            this.elements = elements;
        }
    }

    public static final class ElementSpec {
        public final String key;
        public final String selector;
        public final String type;
        public final String label;
        public final String expectedState;
        public final String condition;
        /** Test type for suite filtering: UI, Functional, Non-Functional. Default UI. */
        public final String testType;

        public ElementSpec(String key, String selector, String type, String label, String expectedState, String condition, String testType) {
            this.key = key;
            this.selector = selector != null ? selector : "";
            this.type = type;
            this.label = label;
            this.expectedState = expectedState;
            this.condition = condition;
            this.testType = testType != null && !testType.isBlank() ? testType : "UI";
        }
    }

    public static final class MandatoryFieldPage {
        public final String route;
        public final String pageId;
        public final List<MandatoryField> mandatoryFields;

        public MandatoryFieldPage(String route, String pageId, List<MandatoryField> mandatoryFields) {
            this.route = route;
            this.pageId = pageId;
            this.mandatoryFields = mandatoryFields;
        }
    }

    public static final class MandatoryField {
        public final String key;
        public final String selector;
        public final String validationMessage;

        public MandatoryField(String key, String selector, String validationMessage) {
            this.key = key;
            this.selector = selector != null ? selector : "";
            this.validationMessage = validationMessage;
        }
    }
}
