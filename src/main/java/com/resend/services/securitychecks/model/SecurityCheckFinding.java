package com.resend.services.securitychecks.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/**
 * Represents one thing that makes a security check fail.
 */
public class SecurityCheckFinding {

    @JsonProperty("object")
    private String object;

    @JsonProperty("id")
    private String id;

    @JsonProperty("name")
    private String name;

    @JsonProperty("latest_version")
    private String latestVersion;

    @JsonProperty("api_key_names")
    private List<String> apiKeyNames;

    @JsonProperty("caller_count")
    private Integer callerCount;

    /**
     * Default constructor.
     */
    public SecurityCheckFinding() {
    }

    /**
     * Gets the finding type: "api_key", "oauth_grant" or "sdk_version".
     *
     * @return the finding type
     */
    public String getObject() {
        return object;
    }

    /**
     * Gets the ID of the API key, OAuth grant, or SDK version, like "resend-node@3.2.0".
     *
     * @return the ID
     */
    public String getId() {
        return id;
    }

    /**
     * Gets the display name.
     *
     * @return the name
     */
    public String getName() {
        return name;
    }

    /**
     * Gets the latest release of the SDK. Only set on "sdk_version" findings.
     *
     * @return the latest version, or null
     */
    public String getLatestVersion() {
        return latestVersion;
    }

    /**
     * Gets up to 10 API keys that sent requests with the SDK version. Only set on "sdk_version" findings.
     *
     * @return the API key names, or null
     */
    public List<String> getApiKeyNames() {
        return apiKeyNames;
    }

    /**
     * Gets how many API keys, apps and Vercel OIDC identities sent requests with the SDK version.
     * Only set on "sdk_version" findings.
     *
     * @return the caller count, or null
     */
    public Integer getCallerCount() {
        return callerCount;
    }
}
