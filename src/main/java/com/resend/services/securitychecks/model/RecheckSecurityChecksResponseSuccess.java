package com.resend.services.securitychecks.model;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Represents a successful response for requesting a recheck of every security check.
 */
public class RecheckSecurityChecksResponseSuccess {

    @JsonProperty("object")
    private String object;

    /**
     * Default constructor.
     */
    public RecheckSecurityChecksResponseSuccess() {
    }

    /**
     * Gets the object type.
     *
     * @return the object type ("security_check_recheck")
     */
    public String getObject() {
        return object;
    }
}
