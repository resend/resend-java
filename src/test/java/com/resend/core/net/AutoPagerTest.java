package com.resend.core.net;

import com.resend.core.exception.ResendException;
import com.resend.core.exception.ResendUncheckedException;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

public class AutoPagerTest {

    private static final class Page {
        final List<String> data;
        final Boolean hasMore;

        Page(List<String> data, Boolean hasMore) {
            this.data = data;
            this.hasMore = hasMore;
        }
    }

    private static List<String> collect(Iterable<String> iterable) {
        List<String> out = new ArrayList<>();
        for (String s : iterable) {
            out.add(s);
        }
        return out;
    }

    @Test
    public void testWalksPagesFollowingAfterUntilHasMoreIsFalse() {
        List<ListParams> requests = new ArrayList<>();
        Iterable<String> pager = new AutoPager<Page, String>(null, params -> {
            requests.add(params);
            if (params.getAfter() == null) {
                return new Page(Arrays.asList("a", "b"), true);
            }
            if (params.getAfter().equals("b")) {
                return new Page(Arrays.asList("c", "d"), true);
            }
            return new Page(Collections.singletonList("e"), false);
        }, p -> p.data, p -> p.hasMore, s -> s);

        assertEquals(Arrays.asList("a", "b", "c", "d", "e"), collect(pager));
        assertEquals(3, requests.size());
        assertNull(requests.get(0).getAfter());
        assertEquals("b", requests.get(1).getAfter());
        assertEquals("d", requests.get(2).getAfter());
        for (ListParams request : requests) {
            assertEquals(AutoPager.DEFAULT_LIMIT, (int) request.getLimit());
            assertNull(request.getBefore());
        }
    }

    @Test
    public void testUsesCallerLimitAndIgnoresCallerCursors() {
        List<ListParams> requests = new ArrayList<>();
        ListParams params = ListParams.builder().limit(5).after("x").before("y").build();
        Iterable<String> pager = new AutoPager<Page, String>(params, p -> {
            requests.add(p);
            return new Page(Collections.singletonList("a"), false);
        }, p -> p.data, p -> p.hasMore, s -> s);

        assertEquals(Collections.singletonList("a"), collect(pager));
        assertEquals(1, requests.size());
        assertEquals(5, (int) requests.get(0).getLimit());
        assertNull(requests.get(0).getAfter());
        assertNull(requests.get(0).getBefore());
    }

    @Test
    public void testStopsOnHasMoreFalseWithoutFetchingAnotherPage() {
        int[] calls = {0};
        Iterable<String> pager = new AutoPager<Page, String>(null, p -> {
            calls[0]++;
            return new Page(Arrays.asList("a", "b"), false);
        }, p -> p.data, p -> p.hasMore, s -> s);

        Iterator<String> it = pager.iterator();
        assertEquals("a", it.next());
        assertEquals("b", it.next());
        assertFalse(it.hasNext());
        assertThrows(NoSuchElementException.class, it::next);
        assertEquals(1, calls[0]);
    }

    @Test
    public void testStopsOnEmptyPage() {
        Iterable<String> pager = new AutoPager<Page, String>(null,
                p -> new Page(Collections.<String>emptyList(), true), p -> p.data, p -> p.hasMore, s -> s);

        assertTrue(collect(pager).isEmpty());
    }

    @Test
    public void testIsLazyAndRestartsOnEachIterator() {
        int[] calls = {0};
        Iterable<String> pager = new AutoPager<Page, String>(null, p -> {
            calls[0]++;
            return new Page(Collections.singletonList("a"), false);
        }, p -> p.data, p -> p.hasMore, s -> s);

        assertEquals(0, calls[0]);
        collect(pager);
        collect(pager);
        assertEquals(2, calls[0]);
    }

    @Test
    public void testWrapsApiErrorsInUncheckedException() {
        ResendException error = new ResendException(422, "{\"name\":\"validation_error\",\"message\":\"bad\"}");
        Iterable<String> pager = new AutoPager<Page, String>(null, p -> {
            throw error;
        }, p -> p.data, p -> p.hasMore, s -> s);

        ResendUncheckedException ex = assertThrows(ResendUncheckedException.class, () -> pager.iterator().hasNext());
        assertSame(error, ex.getCause());
    }
}
