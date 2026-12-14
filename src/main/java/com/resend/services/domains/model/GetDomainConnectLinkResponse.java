package com.resend.services.domains.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/**
 * Represents the response of the get domain connect link operation.
 * {@code dnsProvider} and {@code links} are only present when {@code supported} is true.
 */
public class GetDomainConnectLinkResponse {

    @JsonProperty("object")
    private String object;

    @JsonProperty("supported")
    private boolean supported;

    @JsonProperty("dns_provider")
    private String dnsProvider;

    @JsonProperty("links")
    private List<DomainConnectLink> links;

    /**
     * Default constructor.
     */
    public GetDomainConnectLinkResponse() {
    }

    /**
     * Constructs a GetDomainConnectLinkResponse with all fields.
     *
     * @param object      The object type of the response.
     * @param supported   Whether the domain's DNS provider supports Domain Connect.
     * @param dnsProvider The name of the DNS provider, or {@code null} when not supported.
     * @param links       The Domain Connect links, or {@code null} when not supported.
     */
    public GetDomainConnectLinkResponse(final String object,
                                        final boolean supported,
                                        final String dnsProvider,
                                        final List<DomainConnectLink> links) {
        this.object = object;
        this.supported = supported;
        this.dnsProvider = dnsProvider;
        this.links = links;
    }

    /**
     * Get the object type of the response.
     *
     * @return The object type.
     */
    public String getObject() {
        return object;
    }

    /**
     * Get whether the domain's DNS provider supports Domain Connect.
     *
     * @return True if Domain Connect is supported; otherwise, false.
     */
    public boolean isSupported() {
        return supported;
    }

    /**
     * Get the name of the domain's DNS provider.
     *
     * @return The DNS provider, or {@code null} when not supported.
     */
    public String getDnsProvider() {
        return dnsProvider;
    }

    /**
     * Get the Domain Connect links.
     *
     * @return The links, or {@code null} when not supported.
     */
    public List<DomainConnectLink> getLinks() {
        return links;
    }
}
