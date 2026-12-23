package com.resend.services.securitychecks.model;

/**
 * The known security check IDs. The API can add more, so IDs stay plain strings.
 */
public final class SecurityCheckId {

    /** Every member needs two-factor authentication. */
    public static final String TEAM_MFA_REQUIRED = "team.mfa_required";

    /** The team keeps a low ratio of owners. */
    public static final String TEAM_OWNER_RATIO = "team.owner_ratio";

    /** Every member has two-factor authentication on. */
    public static final String MEMBERS_MFA_ENABLED = "members.mfa_enabled";

    /** Every member signed in recently. */
    public static final String MEMBERS_RECENTLY_SIGNED_IN = "members.recently_signed_in";

    /** Every API key was used recently. */
    public static final String API_KEYS_RECENTLY_USED = "api_keys.recently_used";

    /** Every API key has the least access it uses. */
    public static final String API_KEYS_LEAST_PRIVILEGE = "api_keys.least_privilege";

    /** Every OAuth grant was used recently. */
    public static final String OAUTH_GRANTS_RECENTLY_USED = "oauth_grants.recently_used";

    /** Every SDK and CLI version is current. */
    public static final String SDKS_UP_TO_DATE = "sdks.up_to_date";

    private SecurityCheckId() {
    }
}
