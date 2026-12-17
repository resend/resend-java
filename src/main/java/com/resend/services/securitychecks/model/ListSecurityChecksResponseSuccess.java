package com.resend.services.securitychecks.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/**
 * Represents a successful response for listing security checks.
 */
public class ListSecurityChecksResponseSuccess {

    @JsonProperty("object")
    private String object;

    @JsonProperty("has_more")
    private Boolean hasMore;

    @JsonProperty("data")
    private List<SecurityCheck> data;

    /**
     * Default constructor.
     */
    public ListSecurityChecksResponseSuccess() {
    }

    /**
     * Gets the object type.
     *
     * @return the object type ("list")
     */
    public String getObject() {
        return object;
    }

    /**
     * Checks if there are more items. Always false: the list is never paginated.
     *
     * @return true if more items are available, false otherwise
     */
    public Boolean hasMore() {
        return hasMore;
    }

    /**
     * Gets the security checks.
     *
     * @return the security checks
     */
    public List<SecurityCheck> getData() {
        return data;
    }
}
