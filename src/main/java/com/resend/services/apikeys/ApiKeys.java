package com.resend.services.apikeys;

import com.resend.core.exception.ResendException;
import com.resend.core.helper.URLHelper;
import com.resend.core.net.AbstractHttpResponse;
import com.resend.core.net.AutoPager;
import com.resend.services.apikeys.model.ApiKey;
import com.resend.core.net.HttpMethod;
import com.resend.core.net.IHttpClient;
import com.resend.core.net.ListParams;
import com.resend.core.net.RequestOptions;
import com.resend.core.service.BaseService;
import com.resend.services.apikeys.model.CreateApiKeyResponse;
import com.resend.services.apikeys.model.CreateApiKeyOptions;
import com.resend.services.apikeys.model.ListApiKeysResponse;
import com.resend.services.apikeys.model.UpdateApiKeyOptions;
import com.resend.services.apikeys.model.UpdateApiKeyResponseSuccess;
import okhttp3.MediaType;

/**
 *  Represents the Resend ApiKeys module.
 */
public final class ApiKeys extends BaseService {

    /**
     * Constructs an instance of the {@code ApiKeys} class.
     *
     * @param apiKey The apiKey used for authentication.
     */
    public ApiKeys(final String apiKey) {
        super(apiKey);
    }

    /**
     * Constructs an instance of the {@code ApiKeys} class that sends requests through the given HTTP client.
     *
     * @param apiKey     The apiKey used for authentication.
     * @param httpClient The HTTP client to use.
     */
    public ApiKeys(final String apiKey, final IHttpClient<String> httpClient) {
        super(apiKey, httpClient);
    }

    /**
     * Creates an API key.
     *
     * @param createApiKeyOptions The request the API key details.
     * @return The response indicating the state of the api key.
     * @throws ResendException If an error occurs during the API key creation process.
     */
    public CreateApiKeyResponse create(CreateApiKeyOptions createApiKeyOptions) throws ResendException {
        return create(createApiKeyOptions, (RequestOptions) null);
    }

    /**
     * Creates an API key.
     *
     * @param createApiKeyOptions The request the API key details.
     * @param requestOptions The per-request options (timeout, retries, idempotency key, headers), or {@code null} for none.
     * @return The response indicating the state of the api key.
     * @throws ResendException If an error occurs during the API key creation process.
     */
    public CreateApiKeyResponse create(CreateApiKeyOptions createApiKeyOptions, RequestOptions requestOptions) throws ResendException {
        String payload = super.resendMapper.writeValue(createApiKeyOptions);
        return execute("/api-keys", HttpMethod.POST, payload, MediaType.get("application/json"), requestOptions, CreateApiKeyResponse.class);
    }

    /**
     * Retrieves a list of api keys and returns a ListApiKeysResponse.
     *
     * @return A ListApiKeysResponse containing the list of api keys.
     * @throws ResendException If an error occurs during the api keys list retrieval process.
     * @deprecated Calling api keys list without {@code limit} is deprecated. From March 9, 2027 the API requires
     *             {@code limit} and returns an error without it. Pass {@code limit} (1-100) with {@link #list(ListParams)},
     *             or use {@link #listAll()} to fetch every item.
     *             See <a href="https://resend.com/docs/api-reference/pagination">https://resend.com/docs/api-reference/pagination</a>
     */
    @Deprecated
    public ListApiKeysResponse list() throws ResendException {
        return list((RequestOptions) null);
    }

    /**
     * Retrieves a list of api keys and returns a ListApiKeysResponse.
     *
     * @param requestOptions The per-request options (timeout, retries, idempotency key, headers), or {@code null} for none.
     * @return A ListApiKeysResponse containing the list of api keys.
     * @throws ResendException If an error occurs during the api keys list retrieval process.
     * @deprecated Calling api keys list without {@code limit} is deprecated. From March 9, 2027 the API requires
     *             {@code limit} and returns an error without it. Pass {@code limit} (1-100) with {@link #list(ListParams)},
     *             or use {@link #listAll()} to fetch every item.
     *             See <a href="https://resend.com/docs/api-reference/pagination">https://resend.com/docs/api-reference/pagination</a>
     */
    @Deprecated
    public ListApiKeysResponse list(RequestOptions requestOptions) throws ResendException {
        return execute("/api-keys", HttpMethod.GET, null, MediaType.get("application/json"), requestOptions, ListApiKeysResponse.class);
    }

    /**
     * Retrieves a paginated list of api keys and returns a ListApiKeysResponse.
     * @param params The params used to customize the list.
     *
     * @return A ListApiKeysResponse containing the paginated list of api keys.
     * @throws ResendException If an error occurs during the api keys list retrieval process.
     */
    public ListApiKeysResponse list(ListParams params) throws ResendException {
        return list(params, (RequestOptions) null);
    }

    /**
     * Retrieves a paginated list of api keys and returns a ListApiKeysResponse.
     * @param params The params used to customize the list.
     *
     * @param requestOptions The per-request options (timeout, retries, idempotency key, headers), or {@code null} for none.
     * @return A ListApiKeysResponse containing the paginated list of api keys.
     * @throws ResendException If an error occurs during the api keys list retrieval process.
     */
    public ListApiKeysResponse list(ListParams params, RequestOptions requestOptions) throws ResendException {
        String pathWithQuery = "/api-keys" + URLHelper.parse(params);
        return execute(pathWithQuery, HttpMethod.GET, null, MediaType.get("application/json"), requestOptions, ListApiKeysResponse.class);
    }

    /**
     * Lazily iterates all api keys, fetching pages of 100 and following the {@code after} cursor
     * until there are no more.
     *
     * @return An Iterable over all api keys. API errors are thrown while iterating as a
     *         {@link com.resend.core.exception.ResendUncheckedException}.
     */
    public Iterable<ApiKey> listAll() {
        return listAll(null, null);
    }

    /**
     * Lazily iterates all api keys, fetching pages of {@code params.limit} (100 by default) and following the
     * {@code after} cursor until there are no more. {@code after}/{@code before} in {@code params} are ignored.
     *
     * @param params The params used to customize the page size, or {@code null}.
     * @return An Iterable over all api keys. API errors are thrown while iterating as a
     *         {@link com.resend.core.exception.ResendUncheckedException}.
     */
    public Iterable<ApiKey> listAll(ListParams params) {
        return listAll(params, null);
    }

    /**
     * Lazily iterates all api keys, fetching pages of {@code params.limit} (100 by default) and following the
     * {@code after} cursor until there are no more. {@code after}/{@code before} in {@code params} are ignored.
     *
     * @param params The params used to customize the page size, or {@code null}.
     * @param requestOptions The per-request options applied to every page request, or {@code null} for none.
     * @return An Iterable over all api keys. API errors are thrown while iterating as a
     *         {@link com.resend.core.exception.ResendUncheckedException}.
     */
    public Iterable<ApiKey> listAll(ListParams params, RequestOptions requestOptions) {
        return new AutoPager<>(params, page -> list(page, requestOptions), ListApiKeysResponse::getData, ListApiKeysResponse::hasMore, ApiKey::getId);
    }

    /**
     * Updates an api key by its unique identifier.
     *
     * @param apiKeyId The unique identifier of the api key to update.
     * @param updateApiKeyOptions The new data for the api key.
     * @return The response indicating the status of the api key update.
     * @throws ResendException If an error occurs during the api key update process.
     */
    public UpdateApiKeyResponseSuccess update(String apiKeyId, UpdateApiKeyOptions updateApiKeyOptions) throws ResendException {
        return update(apiKeyId, updateApiKeyOptions, (RequestOptions) null);
    }

    /**
     * Updates an api key by its unique identifier.
     *
     * @param apiKeyId The unique identifier of the api key to update.
     * @param updateApiKeyOptions The new data for the api key.
     * @param requestOptions The per-request options (timeout, retries, idempotency key, headers), or {@code null} for none.
     * @return The response indicating the status of the api key update.
     * @throws ResendException If an error occurs during the api key update process.
     */
    public UpdateApiKeyResponseSuccess update(String apiKeyId, UpdateApiKeyOptions updateApiKeyOptions, RequestOptions requestOptions) throws ResendException {
        String payload = super.resendMapper.writeValue(updateApiKeyOptions);
        return execute("/api-keys/" + apiKeyId, HttpMethod.PATCH, payload, MediaType.get("application/json"), requestOptions, UpdateApiKeyResponseSuccess.class);
    }

    /**
     * Deletes an api key based on the provided api key ID and returns a boolean response.
     *
     * @param apiKeyId The unique identifier of the api key to delete.
     * @return A boolean representing the result of the api key deletion operation.
     * @throws ResendException If an error occurs during the api key deletion process.
     */
    public boolean remove(String apiKeyId) throws ResendException {
        return remove(apiKeyId, (RequestOptions) null);
    }

    /**
     * Deletes an api key based on the provided api key ID and returns a boolean response.
     *
     * @param apiKeyId The unique identifier of the api key to delete.
     * @param requestOptions The per-request options (timeout, retries, idempotency key, headers), or {@code null} for none.
     * @return A boolean representing the result of the api key deletion operation.
     * @throws ResendException If an error occurs during the api key deletion process.
     */
    public boolean remove(String apiKeyId, RequestOptions requestOptions) throws ResendException {
        AbstractHttpResponse<String> response = request("/api-keys/" + apiKeyId, HttpMethod.DELETE, "", null, requestOptions);

        if (!response.isSuccessful()) {
            throw new ResendException(response.getCode(), response.getBody());
        }

        return true;
    }
}
