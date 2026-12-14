package com.resend.services.domains.model;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Represents a Domain Connect link that applies a domain's DNS records at its DNS provider.
 */
public class DomainConnectLink {

    @JsonProperty("purpose")
    private String purpose;

    @JsonProperty("url")
    private String url;

    /**
     * Default constructor.
     */
    public DomainConnectLink() {
    }

    /**
     * Constructs a DomainConnectLink with all fields.
     *
     * @param purpose The records the link applies: {@code mail} or {@code tracking}.
     * @param url     The URL that opens the DNS provider's Domain Connect flow.
     */
    public DomainConnectLink(final String purpose, final String url) {
        this.purpose = purpose;
        this.url = url;
    }

    /**
     * Get the records the link applies: {@code mail} or {@code tracking}.
     *
     * @return The purpose of the link.
     */
    public String getPurpose() {
        return purpose;
    }

    /**
     * Get the URL that opens the DNS provider's Domain Connect flow.
     *
     * @return The link URL.
     */
    public String getUrl() {
        return url;
    }
}
