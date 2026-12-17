package com.resend.services.securitychecks.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/**
 * Represents a security check, with the result of its latest run.
 */
public class SecurityCheck {

    @JsonProperty("object")
    private String object;

    @JsonProperty("id")
    private String id;

    @JsonProperty("severity")
    private String severity;

    @JsonProperty("status")
    private String status;

    @JsonProperty("title")
    private String title;

    @JsonProperty("description")
    private String description;

    @JsonProperty("criteria")
    private String criteria;

    @JsonProperty("dashboard_url")
    private String dashboardUrl;

    @JsonProperty("evaluated_at")
    private String evaluatedAt;

    @JsonProperty("status_changed_at")
    private String statusChangedAt;

    @JsonProperty("finding_count")
    private Integer findingCount;

    @JsonProperty("findings")
    private List<SecurityCheckFinding> findings;

    /**
     * Default constructor.
     */
    public SecurityCheck() {
    }

    /**
     * Gets the object type.
     *
     * @return the object type ("security_check")
     */
    public String getObject() {
        return object;
    }

    /**
     * Gets the security check ID, like "api_keys.recently_used". See {@link SecurityCheckId}.
     *
     * @return the security check ID
     */
    public String getId() {
        return id;
    }

    /**
     * Gets how much the check counts toward the security score: "high", "medium" or "low".
     *
     * @return the severity
     */
    public String getSeverity() {
        return severity;
    }

    /**
     * Gets the outcome of the latest run: "passed", "failed" or "unknown".
     *
     * @return the status
     */
    public String getStatus() {
        return status;
    }

    /**
     * Gets the check's name.
     *
     * @return the title
     */
    public String getTitle() {
        return title;
    }

    /**
     * Gets what the latest run found.
     *
     * @return the description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Gets what the team needs for the check to pass.
     *
     * @return the criteria
     */
    public String getCriteria() {
        return criteria;
    }

    /**
     * Gets the dashboard page where the findings can be fixed.
     *
     * @return the dashboard URL, or null
     */
    public String getDashboardUrl() {
        return dashboardUrl;
    }

    /**
     * Gets the time of the latest run.
     *
     * @return the evaluation time, or null when the check hasn't run yet
     */
    public String getEvaluatedAt() {
        return evaluatedAt;
    }

    /**
     * Gets the time the status last changed.
     *
     * @return the status change time, or null when the check hasn't run yet
     */
    public String getStatusChangedAt() {
        return statusChangedAt;
    }

    /**
     * Gets the total number of findings, which can be larger than the findings list.
     *
     * @return the finding count
     */
    public Integer getFindingCount() {
        return findingCount;
    }

    /**
     * Gets the things that make the check fail.
     *
     * @return the findings
     */
    public List<SecurityCheckFinding> getFindings() {
        return findings;
    }
}
