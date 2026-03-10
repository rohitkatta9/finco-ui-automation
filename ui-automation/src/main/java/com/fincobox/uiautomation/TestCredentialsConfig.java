package com.fincobox.uiautomation;

import org.yaml.snakeyaml.DumperOptions;
import org.yaml.snakeyaml.Yaml;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Holds signup-generated credentials for use in login tests.
 * Saves to test-credentials.yaml under signupGenerated key.
 */
public final class TestCredentialsConfig {

    public final String email;
    public final String password;
    public final String phoneNumber;
    public final String companyName;
    public final String firstName;
    public final String lastName;

    public TestCredentialsConfig(String email, String password, String phoneNumber,
                                  String companyName, String firstName, String lastName) {
        this.email = email != null ? email : "";
        this.password = password != null ? password : "";
        this.phoneNumber = phoneNumber != null ? phoneNumber : "";
        this.companyName = companyName != null ? companyName : "";
        this.firstName = firstName != null ? firstName : "";
        this.lastName = lastName != null ? lastName : "";
    }

    /** Write signupGenerated credentials to credentialsDir/test-credentials.yaml */
    public static void saveSignupGenerated(Path credentialsDir, TestCredentialsConfig creds) throws IOException {
        Files.createDirectories(credentialsDir);
        Path file = credentialsDir.resolve("test-credentials.yaml");
        Map<String, Object> root = new LinkedHashMap<>();
        Map<String, Object> signup = new LinkedHashMap<>();
        signup.put("email", creds.email);
        signup.put("password", creds.password);
        signup.put("phoneNumber", creds.phoneNumber);
        signup.put("companyName", creds.companyName);
        signup.put("firstName", creds.firstName);
        signup.put("lastName", creds.lastName);
        root.put("signupGenerated", signup);
        DumperOptions opts = new DumperOptions();
        opts.setDefaultFlowStyle(DumperOptions.FlowStyle.BLOCK);
        opts.setPrettyFlow(true);
        Yaml yaml = new Yaml(opts);
        Files.writeString(file, yaml.dump(root));
    }
}
