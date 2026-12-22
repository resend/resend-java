package com.resend.services.securitychecks;

import com.resend.core.exception.ResendException;
import com.resend.core.net.AbstractHttpResponse;
import com.resend.core.net.HttpMethod;
import com.resend.core.net.IHttpClient;
import com.resend.services.securitychecks.model.ListSecurityCheckFindingsResponseSuccess;
import com.resend.services.securitychecks.model.ListSecurityChecksResponseSuccess;
import com.resend.services.securitychecks.model.RecheckSecurityChecksResponseSuccess;
import com.resend.services.securitychecks.model.SecurityCheck;
import com.resend.services.securitychecks.model.SecurityCheckFinding;
import com.resend.services.securitychecks.model.SecurityCheckId;
import okhttp3.MediaType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

@SuppressWarnings("unchecked")
public class SecurityChecksTest {

    private static final String FAILED_CHECK_JSON =
            "{\"object\":\"security_check\",\"id\":\"sdks.up_to_date\",\"severity\":\"medium\",\"status\":\"failed\"," +
            "\"name\":\"Resend client versions\",\"description\":\"Some requests use an old Resend SDK or CLI.\"," +
            "\"criteria\":\"Every SDK and CLI version needs to be current.\"," +
            "\"dashboard_url\":\"https://resend.com/settings/security\"," +
            "\"updated_at\":\"2026-12-10 03:00:00+00\",\"status_changed_at\":\"2026-12-03 03:00:00+00\"," +
            "\"finding_count\":2}";

    private static final String UNKNOWN_CHECK_JSON =
            "{\"object\":\"security_check\",\"id\":\"api_keys.least_privilege\",\"severity\":\"medium\",\"status\":\"unknown\"," +
            "\"name\":\"API key permissions\",\"description\":\"This check hasn't run yet.\"," +
            "\"criteria\":\"Every API key needs the least access it uses.\"," +
            "\"dashboard_url\":null,\"updated_at\":null,\"status_changed_at\":null,\"finding_count\":0}";

    @Mock
    private IHttpClient httpClient;

    private SecurityChecks securityChecks;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        securityChecks = new SecurityChecks("test-api-key", httpClient);
    }

    @Test
    public void testListSecurityChecks_Success() throws ResendException {
        String json = "{\"object\":\"list\",\"has_more\":false,\"data\":[" + FAILED_CHECK_JSON + "," + UNKNOWN_CHECK_JSON + "]}";
        AbstractHttpResponse<String> httpResponse = new AbstractHttpResponse<>(200, json, true);

        when(httpClient.perform(eq("/security-checks"), anyString(), eq(HttpMethod.GET), isNull(), any(MediaType.class)))
                .thenReturn(httpResponse);

        ListSecurityChecksResponseSuccess res = securityChecks.list();

        assertFalse(res.hasMore());
        assertEquals(2, res.getData().size());

        SecurityCheck failed = res.getData().get(0);
        assertEquals("failed", failed.getStatus());
        assertEquals("Resend client versions", failed.getName());
        assertEquals("2026-12-10 03:00:00+00", failed.getUpdatedAt());
        assertEquals(2, failed.getFindingCount());

        SecurityCheck unknown = res.getData().get(1);
        assertEquals("unknown", unknown.getStatus());
        assertNull(unknown.getUpdatedAt());
    }

    @Test
    public void testGetSecurityCheck_Success() throws ResendException {
        AbstractHttpResponse<String> httpResponse = new AbstractHttpResponse<>(200, FAILED_CHECK_JSON, true);

        when(httpClient.perform(eq("/security-checks/sdks.up_to_date"), anyString(), eq(HttpMethod.GET), isNull(), any(MediaType.class)))
                .thenReturn(httpResponse);

        SecurityCheck res = securityChecks.get(SecurityCheckId.SDKS_UP_TO_DATE);

        assertEquals("sdks.up_to_date", res.getId());
        assertEquals("medium", res.getSeverity());
    }

    @Test
    public void testGetSecurityCheck_EncodesTheId() throws ResendException {
        AbstractHttpResponse<String> httpResponse = new AbstractHttpResponse<>(200, FAILED_CHECK_JSON, true);

        when(httpClient.perform(eq("/security-checks/a%2Fb%3Fc"), anyString(), eq(HttpMethod.GET), isNull(), any(MediaType.class)))
                .thenReturn(httpResponse);

        assertNotNull(securityChecks.get("a/b?c"));
    }

    @Test
    public void testListSecurityCheckFindings_ApiKey() throws ResendException {
        String json = "{\"object\":\"list\",\"has_more\":false,\"data\":[" +
                "{\"object\":\"api_key\",\"id\":\"4f1c2b9e-0ce1-4ea6-ab68-afcd6dc2e794\",\"name\":\"ci-deploy\"}]}";
        AbstractHttpResponse<String> httpResponse = new AbstractHttpResponse<>(200, json, true);

        when(httpClient.perform(eq("/security-checks/api_keys.recently_used/findings"), anyString(), eq(HttpMethod.GET), isNull(), any(MediaType.class)))
                .thenReturn(httpResponse);

        ListSecurityCheckFindingsResponseSuccess res = securityChecks.listFindings(SecurityCheckId.API_KEYS_RECENTLY_USED);

        assertEquals("list", res.getObject());
        assertFalse(res.hasMore());
        assertEquals(1, res.getData().size());

        SecurityCheckFinding apiKey = res.getData().get(0);
        assertEquals("api_key", apiKey.getObject());
        assertEquals("4f1c2b9e-0ce1-4ea6-ab68-afcd6dc2e794", apiKey.getId());
        assertEquals("ci-deploy", apiKey.getName());
    }

    @Test
    public void testListSecurityCheckFindings_SdkVersion() throws ResendException {
        String json = "{\"object\":\"list\",\"has_more\":false,\"data\":[" +
                "{\"object\":\"sdk_version\",\"id\":\"resend-node@5.1.0\",\"name\":\"Node.js SDK 5.1.0\"," +
                "\"latest_version\":\"6.48.0\",\"api_key_names\":[\"billing-worker\"],\"caller_count\":1}," +
                "{\"object\":\"sdk_version\",\"id\":\"resend-node@3.2.0\",\"name\":\"Node.js SDK 3.2.0\"," +
                "\"latest_version\":null,\"api_key_names\":null,\"caller_count\":null}]}";
        AbstractHttpResponse<String> httpResponse = new AbstractHttpResponse<>(200, json, true);

        when(httpClient.perform(eq("/security-checks/sdks.up_to_date/findings"), anyString(), eq(HttpMethod.GET), isNull(), any(MediaType.class)))
                .thenReturn(httpResponse);

        ListSecurityCheckFindingsResponseSuccess res = securityChecks.listFindings(SecurityCheckId.SDKS_UP_TO_DATE);

        SecurityCheckFinding sdk = res.getData().get(0);
        assertEquals("sdk_version", sdk.getObject());
        assertEquals("6.48.0", sdk.getLatestVersion());
        assertEquals(Collections.singletonList("billing-worker"), sdk.getApiKeyNames());
        assertEquals(1, sdk.getCallerCount());

        SecurityCheckFinding withoutDetails = res.getData().get(1);
        assertNull(withoutDetails.getLatestVersion());
        assertNull(withoutDetails.getApiKeyNames());
        assertNull(withoutDetails.getCallerCount());
    }

    @Test
    public void testListSecurityCheckFindings_EncodesTheId() throws ResendException {
        AbstractHttpResponse<String> httpResponse = new AbstractHttpResponse<>(200, "{\"object\":\"list\",\"has_more\":false,\"data\":[]}", true);

        when(httpClient.perform(eq("/security-checks/a%2Fb%3Fc/findings"), anyString(), eq(HttpMethod.GET), isNull(), any(MediaType.class)))
                .thenReturn(httpResponse);

        assertTrue(securityChecks.listFindings("a/b?c").getData().isEmpty());
    }

    @Test
    public void testListSecurityCheckFindings_MemberCheck_ThrowsResendException() {
        String json = "{\"statusCode\":403,\"name\":\"validation_error\"," +
                "\"message\":\"Member findings aren't available through the API. View them in the dashboard, at the check's dashboard_url.\"}";
        AbstractHttpResponse<String> httpResponse = new AbstractHttpResponse<>(403, json, false);

        when(httpClient.perform(eq("/security-checks/members.mfa_enabled/findings"), anyString(), eq(HttpMethod.GET), isNull(), any(MediaType.class)))
                .thenReturn(httpResponse);

        ResendException ex = assertThrows(ResendException.class, () -> securityChecks.listFindings(SecurityCheckId.MEMBERS_MFA_ENABLED));
        assertEquals(403, (int) ex.getStatusCode());
        assertEquals("validation_error", ex.getErrorName());
    }

    @Test
    public void testRecheckSecurityChecks_Success() throws ResendException {
        AbstractHttpResponse<String> httpResponse = new AbstractHttpResponse<>(202, "{\"object\":\"security_check_recheck\"}", true);

        when(httpClient.perform(eq("/security-checks/recheck"), anyString(), eq(HttpMethod.POST), eq(""), any(MediaType.class)))
                .thenReturn(httpResponse);

        RecheckSecurityChecksResponseSuccess res = securityChecks.recheck();

        assertEquals("security_check_recheck", res.getObject());
    }
}
