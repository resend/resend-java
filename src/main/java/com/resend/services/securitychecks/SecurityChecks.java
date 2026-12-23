package com.resend.services.securitychecks;

import com.resend.core.exception.ResendException;
import com.resend.core.helper.URLHelper;
import com.resend.core.net.HttpMethod;
import com.resend.core.net.IHttpClient;
import com.resend.core.net.RequestOptions;
import com.resend.core.service.BaseService;
import com.resend.services.securitychecks.model.ListSecurityCheckFindingsResponseSuccess;
import com.resend.services.securitychecks.model.ListSecurityChecksResponseSuccess;
import com.resend.services.securitychecks.model.RecheckSecurityChecksResponseSuccess;
import com.resend.services.securitychecks.model.SecurityCheck;
import okhttp3.MediaType;

/**
 * Represents the Resend Security Checks module.
 */
public class SecurityChecks extends BaseService {

    /**
     * Constructs an instance of the {@code SecurityChecks} class.
     *
     * @param apiKey The apiKey used for authentication.
     */
    public SecurityChecks(final String apiKey) {
        super(apiKey);
    }

    /**
     * Constructs an instance of the {@code SecurityChecks} class that sends requests through the given HTTP client.
     *
     * @param apiKey     The apiKey used for authentication.
     * @param httpClient The HTTP client to use.
     */
    public SecurityChecks(final String apiKey, final IHttpClient<String> httpClient) {
        super(apiKey, httpClient);
    }

    /**
     * Lists every security check, with the result of its latest run.
     *
     * @return A ListSecurityChecksResponseSuccess containing the security checks.
     * @throws ResendException If an error occurs while listing the security checks.
     */
    public ListSecurityChecksResponseSuccess list() throws ResendException {
        return list((RequestOptions) null);
    }

    /**
     * Lists every security check, with the result of its latest run.
     *
     * @param requestOptions The per-request options (timeout, retries, idempotency key, headers), or {@code null} for none.
     * @return A ListSecurityChecksResponseSuccess containing the security checks.
     * @throws ResendException If an error occurs while listing the security checks.
     */
    public ListSecurityChecksResponseSuccess list(RequestOptions requestOptions) throws ResendException {
        return execute("/security-checks", HttpMethod.GET, null, MediaType.get("application/json"), requestOptions, ListSecurityChecksResponseSuccess.class);
    }

    /**
     * Retrieves a security check by its ID, like {@code SecurityCheckId.API_KEYS_RECENTLY_USED}.
     *
     * @param securityCheckId The security check ID.
     * @return The SecurityCheck with the result of its latest run.
     * @throws ResendException If an error occurs while retrieving the security check.
     */
    public SecurityCheck get(String securityCheckId) throws ResendException {
        return get(securityCheckId, (RequestOptions) null);
    }

    /**
     * Retrieves a security check by its ID, like {@code SecurityCheckId.API_KEYS_RECENTLY_USED}.
     *
     * @param securityCheckId The security check ID.
     * @param requestOptions The per-request options (timeout, retries, idempotency key, headers), or {@code null} for none.
     * @return The SecurityCheck with the result of its latest run.
     * @throws ResendException If an error occurs while retrieving the security check.
     */
    public SecurityCheck get(String securityCheckId, RequestOptions requestOptions) throws ResendException {
        return execute("/security-checks/" + URLHelper.encodePathSegment(securityCheckId), HttpMethod.GET, null, MediaType.get("application/json"), requestOptions, SecurityCheck.class);
    }

    /**
     * Retrieves the API keys, apps, or client versions that a security check flags.
     * The API answers 403 for {@code members.*} checks.
     *
     * @param securityCheckId The security check ID.
     * @return A ListSecurityCheckFindingsResponseSuccess containing the findings.
     * @throws ResendException If an error occurs while listing the findings.
     */
    public ListSecurityCheckFindingsResponseSuccess listFindings(String securityCheckId) throws ResendException {
        return listFindings(securityCheckId, (RequestOptions) null);
    }

    /**
     * Retrieves the API keys, apps, or client versions that a security check flags.
     * The API answers 403 for {@code members.*} checks.
     *
     * @param securityCheckId The security check ID.
     * @param requestOptions The per-request options (timeout, retries, idempotency key, headers), or {@code null} for none.
     * @return A ListSecurityCheckFindingsResponseSuccess containing the findings.
     * @throws ResendException If an error occurs while listing the findings.
     */
    public ListSecurityCheckFindingsResponseSuccess listFindings(String securityCheckId, RequestOptions requestOptions) throws ResendException {
        return execute("/security-checks/" + URLHelper.encodePathSegment(securityCheckId) + "/findings", HttpMethod.GET, null, MediaType.get("application/json"), requestOptions, ListSecurityCheckFindingsResponseSuccess.class);
    }

    /**
     * Requests a new run of every security check. No new run starts when a recheck was
     * requested or finished in the last 15 seconds. The API answers 429 after 10 rechecks
     * in an hour or 50 in a day.
     *
     * @return A RecheckSecurityChecksResponseSuccess acknowledging the request.
     * @throws ResendException If an error occurs while requesting the recheck.
     */
    public RecheckSecurityChecksResponseSuccess recheck() throws ResendException {
        return recheck((RequestOptions) null);
    }

    /**
     * Requests a new run of every security check. No new run starts when a recheck was
     * requested or finished in the last 15 seconds. The API answers 429 after 10 rechecks
     * in an hour or 50 in a day.
     *
     * @param requestOptions The per-request options (timeout, retries, idempotency key, headers), or {@code null} for none.
     * @return A RecheckSecurityChecksResponseSuccess acknowledging the request.
     * @throws ResendException If an error occurs while requesting the recheck.
     */
    public RecheckSecurityChecksResponseSuccess recheck(RequestOptions requestOptions) throws ResendException {
        return execute("/security-checks/recheck", HttpMethod.POST, "", MediaType.get("application/json"), requestOptions, RecheckSecurityChecksResponseSuccess.class);
    }
}
