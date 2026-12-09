package com.resend.core.net;

import com.resend.core.exception.ResendException;
import com.resend.core.exception.ResendUncheckedException;

import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.function.Function;

/**
 * Lazily iterates every item of a cursor-paginated list endpoint.
 *
 * <p>Pages are requested with {@code limit} (the caller's limit, or {@value #DEFAULT_LIMIT} by default) and
 * {@code after} set to the id of the last item of the previous page, until the API reports {@code has_more=false}.
 * Each call to {@link #iterator()} starts again from the first page.</p>
 *
 * <p>API errors are thrown from {@link Iterator#hasNext()} / {@link Iterator#next()} as a
 * {@link ResendUncheckedException} wrapping the {@link ResendException}.</p>
 *
 * @param <P> The page response type.
 * @param <T> The item type.
 */
public final class AutoPager<P, T> implements Iterable<T> {

    /**
     * The page size used when the caller does not pass a limit.
     */
    public static final int DEFAULT_LIMIT = 100;

    /**
     * Fetches one page for the given params.
     *
     * @param <P> The page response type.
     */
    @FunctionalInterface
    public interface PageFetcher<P> {
        /**
         * Fetches one page.
         *
         * @param params The pagination params for this page.
         * @return The page response.
         * @throws ResendException If the request fails.
         */
        P fetch(ListParams params) throws ResendException;
    }

    private final Integer limit;
    private final PageFetcher<P> fetcher;
    private final Function<P, List<T>> data;
    private final Function<P, Boolean> hasMore;
    private final Function<T, String> id;

    /**
     * Creates an auto-pager.
     *
     * @param params  The caller's params; only {@code limit} is used, {@code after}/{@code before} are ignored. May be null.
     * @param fetcher Fetches one page.
     * @param data    Extracts the items of a page.
     * @param hasMore Extracts whether more pages exist.
     * @param id      Extracts the id of an item, used as the {@code after} cursor.
     */
    public AutoPager(ListParams params, PageFetcher<P> fetcher, Function<P, List<T>> data,
                     Function<P, Boolean> hasMore, Function<T, String> id) {
        this.limit = params != null && params.getLimit() != null ? params.getLimit() : DEFAULT_LIMIT;
        this.fetcher = fetcher;
        this.data = data;
        this.hasMore = hasMore;
        this.id = id;
    }

    @Override
    public Iterator<T> iterator() {
        return new Iterator<T>() {
            private Iterator<T> page = Collections.emptyIterator();
            private String after;
            private boolean done;

            @Override
            public boolean hasNext() {
                while (!page.hasNext() && !done) {
                    P response;
                    try {
                        response = fetcher.fetch(ListParams.builder().limit(limit).after(after).build());
                    } catch (ResendException e) {
                        throw new ResendUncheckedException(e);
                    }
                    List<T> items = response == null ? null : data.apply(response);
                    if (items == null || items.isEmpty()) {
                        done = true;
                        break;
                    }
                    page = items.iterator();
                    if (Boolean.TRUE.equals(hasMore.apply(response))) {
                        after = id.apply(items.get(items.size() - 1));
                    } else {
                        done = true;
                    }
                }
                return page.hasNext();
            }

            @Override
            public T next() {
                if (!hasNext()) {
                    throw new NoSuchElementException();
                }
                return page.next();
            }
        };
    }
}
