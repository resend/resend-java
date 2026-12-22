package com.resend.services.securitychecks.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/**
 * Represents a successful response for listing a security check's findings.
 */
public class ListSecurityCheckFindingsResponseSuccess {

    @JsonProperty("object")
    private String object;

    @JsonProperty("has_more")
    private Boolean hasMore;

    @JsonProperty("data")
    private List<SecurityCheckFinding> data;

    /**
     * Default constructor.
     */
    public ListSecurityCheckFindingsResponseSuccess() {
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
     * Checks if there are more items. Always false, even when the check has more than 250 findings.
     *
     * @return true if more items are available, false otherwise
     */
    public Boolean hasMore() {
        return hasMore;
    }

    /**
     * Gets up to 250 findings. {@link SecurityCheck#getFindingCount()} is the full number.
     *
     * @return the findings
     */
    public List<SecurityCheckFinding> getData() {
        return data;
    }
}
