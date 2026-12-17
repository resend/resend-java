package com.resend.services.automations;

import com.resend.core.exception.ResendException;
import com.resend.core.net.AbstractHttpResponse;
import com.resend.core.net.HttpMethod;
import com.resend.core.net.IHttpClient;
import com.resend.services.automations.model.*;
import com.resend.services.util.AutomationsUtil;
import okhttp3.MediaType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

@SuppressWarnings("unchecked")
public class AutomationsTest {

    private static final String AUTOMATION_ID = "49a3999c-0ce1-4ea6-ab68-afcd6dc2e794";

    private static final String CREATE_AUTOMATION_JSON =
            "{\"object\":\"automation\",\"id\":\"" + AUTOMATION_ID + "\"}";

    private static final String GET_AUTOMATION_JSON =
            "{\"object\":\"automation\",\"id\":\"" + AUTOMATION_ID + "\"," +
            "\"name\":\"Welcome Automation\",\"status\":\"enabled\"," +
            "\"created_at\":\"2024-12-01 10:00:00+00\",\"updated_at\":\"2024-12-02 10:00:00+00\"," +
            "\"steps\":[],\"connections\":[]}";

    private static final String LIST_AUTOMATIONS_JSON =
            "{\"object\":\"list\",\"has_more\":false,\"data\":[" +
            "{\"id\":\"1\",\"name\":\"Automation 1\",\"status\":\"enabled\",\"created_at\":\"2024-12-01 10:00:00+00\",\"updated_at\":\"2024-12-01 10:00:00+00\"}," +
            "{\"id\":\"2\",\"name\":\"Automation 2\",\"status\":\"disabled\",\"created_at\":\"2024-12-02 10:00:00+00\",\"updated_at\":\"2024-12-02 10:00:00+00\"}," +
            "{\"id\":\"3\",\"name\":\"Automation 3\",\"status\":\"enabled\",\"created_at\":\"2024-12-03 10:00:00+00\",\"updated_at\":\"2024-12-03 10:00:00+00\"}" +
            "]}";

    private static final String UPDATE_AUTOMATION_JSON =
            "{\"object\":\"automation\",\"id\":\"" + AUTOMATION_ID + "\"}";

    private static final String DELETE_AUTOMATION_JSON =
            "{\"object\":\"automation\",\"id\":\"" + AUTOMATION_ID + "\",\"deleted\":true}";

    private static final String DUPLICATE_AUTOMATION_JSON =
            "{\"object\":\"automation\",\"id\":\"e169aa45-1ecf-4183-9955-b1499d5701d3\"}";

    private static final String STOP_AUTOMATION_JSON =
            "{\"object\":\"automation\",\"id\":\"" + AUTOMATION_ID + "\",\"status\":\"disabled\"}";

    private static final String LIST_RUNS_JSON =
            "{\"object\":\"list\",\"has_more\":false,\"data\":[" +
            "{\"id\":\"run_1\",\"status\":\"completed\",\"started_at\":\"2024-12-01 10:00:00+00\",\"finished_at\":\"2024-12-01 10:05:00+00\",\"created_at\":\"2024-12-01 10:00:00+00\"}," +
            "{\"id\":\"run_2\",\"status\":\"running\",\"started_at\":\"2024-12-02 10:00:00+00\",\"created_at\":\"2024-12-02 10:00:00+00\"}," +
            "{\"id\":\"run_3\",\"status\":\"failed\",\"started_at\":\"2024-12-03 10:00:00+00\",\"finished_at\":\"2024-12-03 10:02:00+00\",\"created_at\":\"2024-12-03 10:00:00+00\"}" +
            "]}";

    private static final String GET_RUN_JSON =
            "{\"object\":\"automation_run\",\"id\":\"run_1\",\"status\":\"completed\"," +
            "\"started_at\":\"2024-12-01 10:00:00+00\",\"finished_at\":\"2024-12-01 10:00:05+00\"," +
            "\"created_at\":\"2024-12-01 10:00:00+00\",\"steps\":[]}";

    @Mock
    private IHttpClient httpClient;

    private Automations automations;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        automations = new Automations("test-api-key", httpClient);
    }

    @Test
    public void testCreateAutomation_Success() throws ResendException {
        CreateAutomationOptions createOptions = AutomationsUtil.createAutomationRequest();
        AbstractHttpResponse<String> httpResponse = new AbstractHttpResponse<>(200, CREATE_AUTOMATION_JSON, true);

        when(httpClient.perform(eq("/automations"), anyString(), eq(HttpMethod.POST), anyString(), any(MediaType.class)))
                .thenReturn(httpResponse);

        CreateAutomationResponseSuccess response = automations.create(createOptions);

        assertNotNull(response);
        assertEquals(AUTOMATION_ID, response.getId());
        assertEquals("automation", response.getObject());
    }

    @Test
    public void testCreateAutomation_WithTopicId_SendsTopicId() throws ResendException {
        AutomationStep emailStep = AutomationStep.sendEmail("email_1")
                .template("tmpl_123")
                .topicId("b6d24b8e-af0b-4c3c-be0c-359bbd97381e")
                .build();
        CreateAutomationOptions createOptions = CreateAutomationOptions.builder()
                .name("Welcome Automation")
                .steps(emailStep)
                .build();
        AbstractHttpResponse<String> httpResponse = new AbstractHttpResponse<>(200, CREATE_AUTOMATION_JSON, true);

        when(httpClient.perform(eq("/automations"), anyString(), eq(HttpMethod.POST),
                contains("\"topic_id\":\"b6d24b8e-af0b-4c3c-be0c-359bbd97381e\""), any(MediaType.class)))
                .thenReturn(httpResponse);

        CreateAutomationResponseSuccess response = automations.create(createOptions);

        assertEquals("b6d24b8e-af0b-4c3c-be0c-359bbd97381e", emailStep.getConfig().get("topic_id"));
        assertNotNull(response);
        assertEquals(AUTOMATION_ID, response.getId());
    }

    @Test
    public void testCreateAutomation_ApiError_ThrowsResendException() throws ResendException {
        CreateAutomationOptions createOptions = AutomationsUtil.createAutomationRequest();
        AbstractHttpResponse<String> httpResponse = new AbstractHttpResponse<>(422,
                "{\"name\":\"validation_error\",\"message\":\"Invalid options\"}", false);

        when(httpClient.perform(eq("/automations"), anyString(), eq(HttpMethod.POST), anyString(), any(MediaType.class)))
                .thenReturn(httpResponse);

        ResendException ex = assertThrows(ResendException.class, () -> automations.create(createOptions));
        assertEquals(422, (int) ex.getStatusCode());
        assertEquals("Invalid options", ex.getMessage());
    }

    @Test
    public void testGetAutomation_Success() throws ResendException {
        AbstractHttpResponse<String> httpResponse = new AbstractHttpResponse<>(200, GET_AUTOMATION_JSON, true);

        when(httpClient.perform(eq("/automations/" + AUTOMATION_ID), anyString(), eq(HttpMethod.GET), isNull(), any(MediaType.class)))
                .thenReturn(httpResponse);

        Automation response = automations.get(AUTOMATION_ID);

        assertNotNull(response);
        assertEquals(AUTOMATION_ID, response.getId());
        assertEquals("Welcome Automation", response.getName());
    }

    @Test
    public void testListAutomations_Success() throws ResendException {
        AbstractHttpResponse<String> httpResponse = new AbstractHttpResponse<>(200, LIST_AUTOMATIONS_JSON, true);

        when(httpClient.perform(eq("/automations"), anyString(), eq(HttpMethod.GET), isNull(), any(MediaType.class)))
                .thenReturn(httpResponse);

        ListAutomationsResponseSuccess response = automations.list();

        assertNotNull(response);
        assertEquals(3, response.getData().size());
        assertEquals("list", response.getObject());
    }

    @Test
    public void testListAutomationsWithParams_Success() throws ResendException {
        ListAutomationsParams params = ListAutomationsParams.builder()
                .status(AutomationStatus.ENABLED)
                .limit(10)
                .build();
        AbstractHttpResponse<String> httpResponse = new AbstractHttpResponse<>(200, LIST_AUTOMATIONS_JSON, true);

        when(httpClient.perform(startsWith("/automations?"), anyString(), eq(HttpMethod.GET), isNull(), any(MediaType.class)))
                .thenReturn(httpResponse);

        ListAutomationsResponseSuccess response = automations.list(params);

        assertNotNull(response);
        assertEquals("list", response.getObject());
    }

    @Test
    public void testUpdateAutomation_Success() throws ResendException {
        UpdateAutomationOptions updateOptions = AutomationsUtil.updateAutomationRequest();
        AbstractHttpResponse<String> httpResponse = new AbstractHttpResponse<>(200, UPDATE_AUTOMATION_JSON, true);

        when(httpClient.perform(eq("/automations/" + AUTOMATION_ID), anyString(), eq(HttpMethod.PATCH), anyString(), any(MediaType.class)))
                .thenReturn(httpResponse);

        UpdateAutomationResponseSuccess response = automations.update(updateOptions);

        assertNotNull(response);
        assertEquals(AUTOMATION_ID, response.getId());
        assertEquals("automation", response.getObject());
    }

    @Test
    public void testDeleteAutomation_Success() throws ResendException {
        AbstractHttpResponse<String> httpResponse = new AbstractHttpResponse<>(200, DELETE_AUTOMATION_JSON, true);

        when(httpClient.perform(eq("/automations/" + AUTOMATION_ID), anyString(), eq(HttpMethod.DELETE), eq(""), isNull()))
                .thenReturn(httpResponse);

        DeleteAutomationResponseSuccess response = automations.remove(AUTOMATION_ID);

        assertNotNull(response);
        assertTrue(response.getDeleted());
        assertEquals(AUTOMATION_ID, response.getId());
    }

    @Test
    public void testDuplicateAutomation_Success() throws ResendException {
        AbstractHttpResponse<String> httpResponse = new AbstractHttpResponse<>(200, DUPLICATE_AUTOMATION_JSON, true);

        when(httpClient.perform(eq("/automations/" + AUTOMATION_ID + "/duplicate"), anyString(), eq(HttpMethod.POST), eq(""), any(MediaType.class)))
                .thenReturn(httpResponse);

        DuplicateAutomationResponseSuccess response = automations.duplicate(AUTOMATION_ID);

        assertNotNull(response);
        assertEquals("automation", response.getObject());
        assertEquals("e169aa45-1ecf-4183-9955-b1499d5701d3", response.getId());
    }

    @Test
    public void testStopAutomation_Success() throws ResendException {
        AbstractHttpResponse<String> httpResponse = new AbstractHttpResponse<>(200, STOP_AUTOMATION_JSON, true);

        when(httpClient.perform(eq("/automations/" + AUTOMATION_ID + "/stop"), anyString(), eq(HttpMethod.POST), eq(""), any(MediaType.class)))
                .thenReturn(httpResponse);

        StopAutomationResponseSuccess response = automations.stop(AUTOMATION_ID);

        assertNotNull(response);
        assertEquals(AutomationStatus.DISABLED, response.getStatus());
    }

    @Test
    public void testListAutomationRuns_Success() throws ResendException {
        AbstractHttpResponse<String> httpResponse = new AbstractHttpResponse<>(200, LIST_RUNS_JSON, true);

        when(httpClient.perform(eq("/automations/" + AUTOMATION_ID + "/runs"), anyString(), eq(HttpMethod.GET), isNull(), any(MediaType.class)))
                .thenReturn(httpResponse);

        ListAutomationRunsResponseSuccess response = automations.listRuns(AUTOMATION_ID);

        assertNotNull(response);
        assertEquals(3, response.getData().size());
    }

    @Test
    public void testListAutomationRunsWithParams_Success() throws ResendException {
        ListAutomationRunsParams params = ListAutomationRunsParams.builder()
                .status(RunStatus.COMPLETED)
                .limit(10)
                .build();
        AbstractHttpResponse<String> httpResponse = new AbstractHttpResponse<>(200, LIST_RUNS_JSON, true);

        when(httpClient.perform(startsWith("/automations/" + AUTOMATION_ID + "/runs?"), anyString(), eq(HttpMethod.GET), isNull(), any(MediaType.class)))
                .thenReturn(httpResponse);

        ListAutomationRunsResponseSuccess response = automations.listRuns(AUTOMATION_ID, params);

        assertNotNull(response);
        assertEquals(3, response.getData().size());
    }

    @Test
    public void testListAutomationRunsWithMultipleStatuses_Success() throws ResendException {
        ListAutomationRunsParams params = ListAutomationRunsParams.builder()
                .status(RunStatus.RUNNING, RunStatus.COMPLETED)
                .limit(10)
                .build();

        assertEquals(2, params.getStatus().size());
        assertEquals("?status=running,completed&limit=10", params.toQueryString());

        AbstractHttpResponse<String> httpResponse = new AbstractHttpResponse<>(200, LIST_RUNS_JSON, true);

        when(httpClient.perform(startsWith("/automations/" + AUTOMATION_ID + "/runs?"), anyString(), eq(HttpMethod.GET), isNull(), any(MediaType.class)))
                .thenReturn(httpResponse);

        ListAutomationRunsResponseSuccess response = automations.listRuns(AUTOMATION_ID, params);

        assertNotNull(response);
    }

    @Test
    public void testGetAutomationRun_Success() throws ResendException {
        GetAutomationRunOptions options = GetAutomationRunOptions.builder()
                .automationId(AUTOMATION_ID)
                .runId("run_1")
                .build();
        AbstractHttpResponse<String> httpResponse = new AbstractHttpResponse<>(200, GET_RUN_JSON, true);

        when(httpClient.perform(eq("/automations/" + AUTOMATION_ID + "/runs/run_1"), anyString(), eq(HttpMethod.GET), isNull(), any(MediaType.class)))
                .thenReturn(httpResponse);

        AutomationRun response = automations.getRun(options);

        assertNotNull(response);
        assertEquals("run_1", response.getId());
        assertEquals(RunStatus.COMPLETED, response.getStatus());
    }

    @Test
    public void testGetAutomation_DrainingStatus() throws ResendException {
        String json = GET_AUTOMATION_JSON.replace("\"status\":\"enabled\"", "\"status\":\"draining\"");
        AbstractHttpResponse<String> httpResponse = new AbstractHttpResponse<>(200, json, true);

        when(httpClient.perform(eq("/automations/" + AUTOMATION_ID), anyString(), eq(HttpMethod.GET), isNull(), any(MediaType.class)))
                .thenReturn(httpResponse);

        Automation response = automations.get(AUTOMATION_ID);

        assertNotNull(response);
        assertEquals("draining", response.getStatus().getValue());
    }

    @Test
    public void testListAutomationRuns_QuotaExceededAndSkippedStatuses() throws ResendException {
        String json = "{\"object\":\"list\",\"has_more\":false,\"data\":[" +
                "{\"id\":\"run_1\",\"status\":\"quota_exceeded\",\"started_at\":\"2024-12-01 10:00:00+00\",\"created_at\":\"2024-12-01 10:00:00+00\"}," +
                "{\"id\":\"run_2\",\"status\":\"skipped\",\"started_at\":\"2024-12-02 10:00:00+00\",\"created_at\":\"2024-12-02 10:00:00+00\"}" +
                "]}";
        AbstractHttpResponse<String> httpResponse = new AbstractHttpResponse<>(200, json, true);

        when(httpClient.perform(eq("/automations/" + AUTOMATION_ID + "/runs"), anyString(), eq(HttpMethod.GET), isNull(), any(MediaType.class)))
                .thenReturn(httpResponse);

        ListAutomationRunsResponseSuccess response = automations.listRuns(AUTOMATION_ID);

        assertNotNull(response);
        assertEquals("quota_exceeded", response.getData().get(0).getStatus().getValue());
        assertEquals("skipped", response.getData().get(1).getStatus().getValue());
    }

    @Test
    public void testSkipRepeatsStep_Always() {
        AutomationStep step = AutomationStep.skipRepeats("once").always().build();

        assertEquals("once", step.getKey());
        assertEquals(StepType.SKIP_REPEATS, step.getType());
        assertEquals(1, step.getConfig().size());
        assertEquals("always", step.getConfig().get("skip"));
    }

    @Test
    public void testSkipRepeatsStep_ForDuration() {
        AutomationStep step = AutomationStep.skipRepeats("once").forDuration("7 days").build();

        assertEquals(StepType.SKIP_REPEATS, step.getType());
        assertEquals(2, step.getConfig().size());
        assertEquals("for", step.getConfig().get("skip"));
        assertEquals("7 days", step.getConfig().get("duration"));
    }

    @Test
    public void testSkipRepeatsStep_AlwaysAfterForDurationDropsDuration() {
        AutomationStep step = AutomationStep.skipRepeats("once").forDuration("7 days").always().build();

        assertEquals(1, step.getConfig().size());
        assertEquals("always", step.getConfig().get("skip"));
    }

    @Test
    public void testSkipRepeatsStep_WithoutMode_Throws() {
        SkipRepeatsStepBuilder builder = AutomationStep.skipRepeats("once");

        assertThrows(IllegalArgumentException.class, builder::build);
    }

    @Test
    public void testSkipRepeatsStep_ForDurationNull_Throws() {
        SkipRepeatsStepBuilder builder = AutomationStep.skipRepeats("once");

        assertThrows(IllegalArgumentException.class, () -> builder.forDuration(null));
    }

    @Test
    public void testSkipRepeatsStep_ForDurationBlank_Throws() {
        SkipRepeatsStepBuilder builder = AutomationStep.skipRepeats("once");

        assertThrows(IllegalArgumentException.class, () -> builder.forDuration(" \t "));
    }

    @Test
    public void testSkipRepeatsStep_RejectedForDurationKeepsPreviousMode() {
        SkipRepeatsStepBuilder builder = AutomationStep.skipRepeats("once").always();

        assertThrows(IllegalArgumentException.class, () -> builder.forDuration(""));

        AutomationStep step = builder.build();
        assertEquals(1, step.getConfig().size());
        assertEquals("always", step.getConfig().get("skip"));
    }

    @Test
    public void testCreateAutomation_WithSkipRepeatsStep_SendsConfig() throws ResendException {
        CreateAutomationOptions createOptions = CreateAutomationOptions.builder()
                .name("Welcome")
                .steps(
                        AutomationStep.trigger("trigger").eventName("user.created").build(),
                        AutomationStep.skipRepeats("once").forDuration("30 days").build(),
                        AutomationStep.sendEmail("welcome").template("tmpl_123").build())
                .connections(
                        AutomationConnection.builder().from("trigger").to("once").build(),
                        AutomationConnection.builder().from("once").to("welcome").build())
                .build();
        AbstractHttpResponse<String> httpResponse = new AbstractHttpResponse<>(200, CREATE_AUTOMATION_JSON, true);

        when(httpClient.perform(eq("/automations"), anyString(), eq(HttpMethod.POST),
                argThat((String body) -> body.contains("\"type\":\"skip_repeats\"")
                        && body.contains("\"skip\":\"for\"")
                        && body.contains("\"duration\":\"30 days\"")),
                any(MediaType.class)))
                .thenReturn(httpResponse);

        CreateAutomationResponseSuccess response = automations.create(createOptions);

        assertNotNull(response);
        assertEquals(AUTOMATION_ID, response.getId());
    }

    @Test
    public void testGetAutomation_WithSkipRepeatsSteps() throws ResendException {
        String json = GET_AUTOMATION_JSON.replace("\"steps\":[]",
                "\"steps\":[" +
                "{\"key\":\"once\",\"type\":\"skip_repeats\",\"config\":{\"skip\":\"always\"}}," +
                "{\"key\":\"weekly\",\"type\":\"skip_repeats\",\"config\":{\"skip\":\"for\",\"duration\":\"7 days\"}}" +
                "]");
        AbstractHttpResponse<String> httpResponse = new AbstractHttpResponse<>(200, json, true);

        when(httpClient.perform(eq("/automations/" + AUTOMATION_ID), anyString(), eq(HttpMethod.GET), isNull(), any(MediaType.class)))
                .thenReturn(httpResponse);

        Automation response = automations.get(AUTOMATION_ID);

        AutomationStepResponse always = response.getSteps().get(0);
        assertEquals(StepType.SKIP_REPEATS, always.getType());
        assertEquals("always", always.getConfig().get("skip"));

        AutomationStepResponse forDuration = response.getSteps().get(1);
        assertEquals(StepType.SKIP_REPEATS, forDuration.getType());
        assertEquals("for", forDuration.getConfig().get("skip"));
        assertEquals("7 days", forDuration.getConfig().get("duration"));
    }

    @Test
    public void testGetAutomationRun_SkippedBySkipRepeats() throws ResendException {
        GetAutomationRunOptions options = GetAutomationRunOptions.builder()
                .automationId(AUTOMATION_ID)
                .runId("run_2")
                .build();
        String json = "{\"object\":\"automation_run\",\"id\":\"run_2\",\"status\":\"skipped\"," +
                "\"started_at\":\"2024-12-01 10:00:00+00\",\"completed_at\":\"2024-12-01 10:00:01+00\"," +
                "\"created_at\":\"2024-12-01 10:00:00+00\",\"steps\":[" +
                "{\"key\":\"once\",\"type\":\"skip_repeats\",\"status\":\"skipped\"," +
                "\"started_at\":\"2024-12-01 10:00:00+00\",\"completed_at\":\"2024-12-01 10:00:01+00\"," +
                "\"output\":{\"skipped\":true,\"reason\":\"skip_repeats\",\"blocking_run_id\":\"run_1\",\"contact_id\":\"contact_1\"}," +
                "\"error\":null,\"created_at\":\"2024-12-01 10:00:00+00\"}]}";
        AbstractHttpResponse<String> httpResponse = new AbstractHttpResponse<>(200, json, true);

        when(httpClient.perform(eq("/automations/" + AUTOMATION_ID + "/runs/run_2"), anyString(), eq(HttpMethod.GET), isNull(), any(MediaType.class)))
                .thenReturn(httpResponse);

        AutomationRun response = automations.getRun(options);

        assertEquals(RunStatus.SKIPPED, response.getStatus());
        AutomationRunStep step = response.getSteps().get(0);
        assertEquals(StepType.SKIP_REPEATS, step.getType());
        assertEquals("skipped", step.getStatus());
        java.util.Map<String, Object> output = (java.util.Map<String, Object>) step.getOutput();
        assertEquals(Boolean.TRUE, output.get("skipped"));
        assertEquals("skip_repeats", output.get("reason"));
        assertEquals("run_1", output.get("blocking_run_id"));
        assertEquals("contact_1", output.get("contact_id"));
    }

    @Test
    public void testTopicUpdateStep_OptIn() {
        AutomationStep step = AutomationStep.topicUpdate("topics")
                .topicId("b6d24b8e-af0b-4c3c-be0c-359bbd97381e")
                .subscription("opt_in")
                .build();

        assertEquals("topics", step.getKey());
        assertEquals(StepType.TOPIC_UPDATE, step.getType());
        assertEquals(2, step.getConfig().size());
        assertEquals("b6d24b8e-af0b-4c3c-be0c-359bbd97381e", step.getConfig().get("topic_id"));
        assertEquals("opt_in", step.getConfig().get("subscription"));
    }

    @Test
    public void testTopicUpdateStep_OptOut() {
        AutomationStep step = AutomationStep.topicUpdate("topics")
                .topicId("b6d24b8e-af0b-4c3c-be0c-359bbd97381e")
                .subscription("opt_out")
                .build();

        assertEquals(StepType.TOPIC_UPDATE, step.getType());
        assertEquals(2, step.getConfig().size());
        assertEquals("b6d24b8e-af0b-4c3c-be0c-359bbd97381e", step.getConfig().get("topic_id"));
        assertEquals("opt_out", step.getConfig().get("subscription"));
    }

    @Test
    public void testCreateAutomation_WithTopicUpdateStep_SendsConfig() throws ResendException {
        CreateAutomationOptions createOptions = CreateAutomationOptions.builder()
                .name("Welcome")
                .steps(
                        AutomationStep.trigger("trigger").eventName("user.created").build(),
                        AutomationStep.topicUpdate("topics")
                                .topicId("b6d24b8e-af0b-4c3c-be0c-359bbd97381e")
                                .subscription("opt_in")
                                .build(),
                        AutomationStep.sendEmail("welcome").template("tmpl_123").build())
                .connections(
                        AutomationConnection.builder().from("trigger").to("topics").build(),
                        AutomationConnection.builder().from("topics").to("welcome").build())
                .build();
        AbstractHttpResponse<String> httpResponse = new AbstractHttpResponse<>(200, CREATE_AUTOMATION_JSON, true);

        when(httpClient.perform(eq("/automations"), anyString(), eq(HttpMethod.POST),
                argThat((String body) -> body.contains("\"type\":\"topic_update\"")
                        && body.contains("\"topic_id\":\"b6d24b8e-af0b-4c3c-be0c-359bbd97381e\"")
                        && body.contains("\"subscription\":\"opt_in\"")),
                any(MediaType.class)))
                .thenReturn(httpResponse);

        CreateAutomationResponseSuccess response = automations.create(createOptions);

        assertNotNull(response);
        assertEquals(AUTOMATION_ID, response.getId());
    }

    @Test
    public void testGetAutomation_WithTopicUpdateSteps() throws ResendException {
        String json = GET_AUTOMATION_JSON.replace("\"steps\":[]",
                "\"steps\":[" +
                "{\"key\":\"opt-in\",\"type\":\"topic_update\",\"config\":{\"topic_id\":\"topic_1\",\"subscription\":\"opt_in\"}}," +
                "{\"key\":\"opt-out\",\"type\":\"topic_update\",\"config\":{\"topic_id\":\"topic_2\",\"subscription\":\"opt_out\"}}" +
                "]");
        AbstractHttpResponse<String> httpResponse = new AbstractHttpResponse<>(200, json, true);

        when(httpClient.perform(eq("/automations/" + AUTOMATION_ID), anyString(), eq(HttpMethod.GET), isNull(), any(MediaType.class)))
                .thenReturn(httpResponse);

        Automation response = automations.get(AUTOMATION_ID);

        AutomationStepResponse optIn = response.getSteps().get(0);
        assertEquals("opt-in", optIn.getKey());
        assertEquals(StepType.TOPIC_UPDATE, optIn.getType());
        assertEquals("topic_1", optIn.getConfig().get("topic_id"));
        assertEquals("opt_in", optIn.getConfig().get("subscription"));

        AutomationStepResponse optOut = response.getSteps().get(1);
        assertEquals(StepType.TOPIC_UPDATE, optOut.getType());
        assertEquals("topic_2", optOut.getConfig().get("topic_id"));
        assertEquals("opt_out", optOut.getConfig().get("subscription"));
    }

    @Test
    public void testTopicUpdateStep_WithoutFields_Throws() {
        TopicUpdateStepBuilder builder = AutomationStep.topicUpdate("topics");

        assertThrows(IllegalArgumentException.class, builder::build);
    }

    @Test
    public void testTopicUpdateStep_WithoutSubscription_Throws() {
        TopicUpdateStepBuilder builder = AutomationStep.topicUpdate("topics")
                .topicId("b6d24b8e-af0b-4c3c-be0c-359bbd97381e");

        assertThrows(IllegalArgumentException.class, builder::build);
    }

    @Test
    public void testTopicUpdateStep_WithoutTopicId_Throws() {
        TopicUpdateStepBuilder builder = AutomationStep.topicUpdate("topics").subscription("opt_in");

        assertThrows(IllegalArgumentException.class, builder::build);
    }

    @Test
    public void testTopicUpdateStep_TopicIdNull_Throws() {
        TopicUpdateStepBuilder builder = AutomationStep.topicUpdate("topics");

        assertThrows(IllegalArgumentException.class, () -> builder.topicId(null));
    }

    @Test
    public void testTopicUpdateStep_TopicIdBlank_Throws() {
        TopicUpdateStepBuilder builder = AutomationStep.topicUpdate("topics");

        assertThrows(IllegalArgumentException.class, () -> builder.topicId(" \t "));
    }

    @Test
    public void testTopicUpdateStep_SubscriptionNull_Throws() {
        TopicUpdateStepBuilder builder = AutomationStep.topicUpdate("topics");

        assertThrows(IllegalArgumentException.class, () -> builder.subscription(null));
    }

    @Test
    public void testTopicUpdateStep_SubscriptionInvalid_Throws() {
        TopicUpdateStepBuilder builder = AutomationStep.topicUpdate("topics");

        assertThrows(IllegalArgumentException.class, () -> builder.subscription("opt_inout"));
    }

    @Test
    public void testTopicUpdateStep_RejectedTopicIdKeepsPrevious() {
        TopicUpdateStepBuilder builder = AutomationStep.topicUpdate("topics")
                .topicId("topic_1")
                .subscription("opt_in");

        assertThrows(IllegalArgumentException.class, () -> builder.topicId(""));

        AutomationStep step = builder.build();
        assertEquals(2, step.getConfig().size());
        assertEquals("topic_1", step.getConfig().get("topic_id"));
        assertEquals("opt_in", step.getConfig().get("subscription"));
    }

    @Test
    public void testTopicUpdateStep_RejectedSubscriptionKeepsPrevious() {
        TopicUpdateStepBuilder builder = AutomationStep.topicUpdate("topics")
                .topicId("topic_1")
                .subscription("opt_out");

        assertThrows(IllegalArgumentException.class, () -> builder.subscription("always"));

        AutomationStep step = builder.build();
        assertEquals(2, step.getConfig().size());
        assertEquals("topic_1", step.getConfig().get("topic_id"));
        assertEquals("opt_out", step.getConfig().get("subscription"));
    }
}
