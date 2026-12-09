package com.resend.services.segments;

import com.resend.core.exception.ResendException;
import com.resend.core.net.AbstractHttpResponse;
import com.resend.core.net.HttpMethod;
import com.resend.core.net.IHttpClient;
import com.resend.core.net.ListParams;
import com.resend.services.segments.model.*;
import com.resend.services.util.SegmentsUtil;
import okhttp3.MediaType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@SuppressWarnings("unchecked")
public class SegmentsTest {

    private static final String CREATE_RESPONSE_JSON = "{\"id\":\"123\",\"name\":\"seg\",\"object\":\"audience\"}";
    private static final String UPDATE_RESPONSE_JSON = "{\"id\":\"123\",\"object\":\"segment\"}";
    private static final String REMOVE_RESPONSE_JSON = "{\"id\":\"123\",\"object\":\"audience\",\"deleted\":true}";
    private static final String GET_RESPONSE_JSON =
            "{\"id\":\"123\",\"name\":\"seg\",\"created_at\":\"2023-04-08 00:11:13.110779+00\",\"object\":\"audience\"}";
    private static final String LIST_RESPONSE_JSON =
            "{\"data\":[" +
            "{\"id\":\"1\",\"name\":\"test1\",\"created_at\":\"2023-04-08 00:11:13.110779+00\"}," +
            "{\"id\":\"2\",\"name\":\"test2\",\"created_at\":\"2023-04-08 00:11:13.110779+00\"}," +
            "{\"id\":\"3\",\"name\":\"test3\",\"created_at\":\"2023-04-08 00:11:13.110779+00\"}" +
            "],\"object\":\"list\",\"has_more\":true}";

    @Mock
    private IHttpClient httpClient;

    private Segments segments;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        segments = new Segments("test-api-key", httpClient);
    }

    @Test
    public void testCreateSegment_Success() throws ResendException {
        CreateSegmentOptions param = SegmentsUtil.createSegmentRequest();
        AbstractHttpResponse<String> httpResponse = new AbstractHttpResponse<>(200, CREATE_RESPONSE_JSON, true);

        when(httpClient.perform(eq("/segments"), anyString(), eq(HttpMethod.POST), anyString(), any(MediaType.class)))
                .thenReturn(httpResponse);

        CreateSegmentResponseSuccess created = segments.create(param);

        assertNotNull(created);
        assertEquals("123", created.getId());
        assertEquals("seg", created.getName());
        assertEquals("audience", created.getObject());
    }

    @Test
    public void testCreateSegment_ApiError_ThrowsResendException() throws ResendException {
        CreateSegmentOptions param = SegmentsUtil.createSegmentRequest();
        AbstractHttpResponse<String> httpResponse = new AbstractHttpResponse<>(422, "{\"name\":\"validation_error\",\"message\":\"Invalid\"}", false);

        when(httpClient.perform(eq("/segments"), anyString(), eq(HttpMethod.POST), anyString(), any(MediaType.class)))
                .thenReturn(httpResponse);

        ResendException ex = assertThrows(ResendException.class, () -> segments.create(param));
        assertEquals(422, (int) ex.getStatusCode());
    }

    @Test
    public void testUpdateSegment_Success() throws ResendException {
        String segmentId = "123";
        UpdateSegmentOptions param = SegmentsUtil.updateSegmentRequest();
        AbstractHttpResponse<String> httpResponse = new AbstractHttpResponse<>(200, UPDATE_RESPONSE_JSON, true);

        when(httpClient.perform(eq("/segments/" + segmentId), anyString(), eq(HttpMethod.PATCH), anyString(), any(MediaType.class)))
                .thenReturn(httpResponse);

        UpdateSegmentResponseSuccess updated = segments.update(segmentId, param);

        assertNotNull(updated);
        assertEquals("123", updated.getId());
        assertEquals("segment", updated.getObject());
    }

    @Test
    public void testUpdateSegment_ApiError_ThrowsResendException() throws ResendException {
        String segmentId = "123";
        UpdateSegmentOptions param = SegmentsUtil.updateSegmentRequest();
        AbstractHttpResponse<String> httpResponse = new AbstractHttpResponse<>(404, "{\"name\":\"not_found\",\"message\":\"Segment not found\"}", false);

        when(httpClient.perform(eq("/segments/" + segmentId), anyString(), eq(HttpMethod.PATCH), anyString(), any(MediaType.class)))
                .thenReturn(httpResponse);

        ResendException ex = assertThrows(ResendException.class, () -> segments.update(segmentId, param));
        assertEquals(404, (int) ex.getStatusCode());
    }

    @Test
    public void testUpdateSegmentOptions_Builder_ThrowsWhenNameMissing() {
        assertThrows(IllegalArgumentException.class, () -> UpdateSegmentOptions.builder().build());
    }

    @Test
    public void testUpdateSegmentOptions_Builder_ThrowsWhenNameBlank() {
        assertThrows(IllegalArgumentException.class, () -> UpdateSegmentOptions.builder().name("  ").build());
    }

    @Test
    public void testUpdateSegmentOptions_Builder_ThrowsWhenNameUnicodeWhitespace() {
        assertThrows(IllegalArgumentException.class, () -> UpdateSegmentOptions.builder().name("\u2003").build());
    }

    @Test
    public void testDeleteSegment_Success() throws ResendException {
        String segmentId = "123";
        AbstractHttpResponse<String> httpResponse = new AbstractHttpResponse<>(200, REMOVE_RESPONSE_JSON, true);

        when(httpClient.perform(eq("/segments/" + segmentId), anyString(), eq(HttpMethod.DELETE), eq(""), isNull()))
                .thenReturn(httpResponse);

        RemoveSegmentResponseSuccess res = segments.remove(segmentId);

        assertNotNull(res);
        assertEquals("123", res.getId());
        assertTrue(res.getDeleted());
    }

    @Test
    public void testListSegments_Success() throws ResendException {
        AbstractHttpResponse<String> httpResponse = new AbstractHttpResponse<>(200, LIST_RESPONSE_JSON, true);

        when(httpClient.perform(eq("/segments"), anyString(), eq(HttpMethod.GET), isNull(), any(MediaType.class)))
                .thenReturn(httpResponse);

        ListSegmentsResponseSuccess res = segments.list();

        assertNotNull(res);
        assertEquals(3, res.getData().size());
        assertEquals("list", res.getObject());
    }

    @Test
    public void testListSegmentsWithPagination_Success() throws ResendException {
        ListParams params = ListParams.builder().limit(3).build();
        AbstractHttpResponse<String> httpResponse = new AbstractHttpResponse<>(200, LIST_RESPONSE_JSON, true);

        when(httpClient.perform(eq("/segments?limit=3"), anyString(), eq(HttpMethod.GET), isNull(), any(MediaType.class)))
                .thenReturn(httpResponse);

        ListSegmentsResponseSuccess res = segments.list(params);

        assertNotNull(res);
        assertEquals(3, res.getData().size());
        assertEquals("list", res.getObject());
    }

    @Test
    public void testListAllSegments_WalksPagesWithAfterCursor() throws ResendException {
        when(httpClient.perform(eq("/segments?limit=2"), anyString(), eq(HttpMethod.GET), isNull(), any(MediaType.class)))
                .thenReturn(new AbstractHttpResponse<>(200,
                        "{\"object\":\"list\",\"has_more\":true,\"data\":[{\"id\":\"1\",\"name\":\"a\"},{\"id\":\"2\",\"name\":\"b\"}]}", true));
        when(httpClient.perform(eq("/segments?limit=2&after=2"), anyString(), eq(HttpMethod.GET), isNull(), any(MediaType.class)))
                .thenReturn(new AbstractHttpResponse<>(200,
                        "{\"object\":\"list\",\"has_more\":false,\"data\":[{\"id\":\"3\",\"name\":\"c\"}]}", true));

        List<String> ids = new ArrayList<>();
        for (Segment segment : segments.listAll(ListParams.builder().limit(2).build())) {
            ids.add(segment.getId());
        }

        assertEquals(Arrays.asList("1", "2", "3"), ids);
        verify(httpClient, times(2)).perform(anyString(), anyString(), eq(HttpMethod.GET), isNull(), any(MediaType.class));
    }

    @Test
    public void testListAllSegments_DefaultsToLimit100() throws ResendException {
        when(httpClient.perform(eq("/segments?limit=100"), anyString(), eq(HttpMethod.GET), isNull(), any(MediaType.class)))
                .thenReturn(new AbstractHttpResponse<>(200,
                        "{\"object\":\"list\",\"has_more\":false,\"data\":[{\"id\":\"1\",\"name\":\"a\"}]}", true));

        Iterator<Segment> it = segments.listAll().iterator();

        assertEquals("1", it.next().getId());
        assertFalse(it.hasNext());
    }

    @Test
    public void testGetSegment_Success() throws ResendException {
        String segmentId = "123";
        AbstractHttpResponse<String> httpResponse = new AbstractHttpResponse<>(200, GET_RESPONSE_JSON, true);

        when(httpClient.perform(eq("/segments/" + segmentId), anyString(), eq(HttpMethod.GET), isNull(), any(MediaType.class)))
                .thenReturn(httpResponse);

        GetSegmentResponseSuccess res = segments.get(segmentId);

        assertNotNull(res);
        assertEquals("123", res.getId());
        assertEquals("seg", res.getName());
    }
}
