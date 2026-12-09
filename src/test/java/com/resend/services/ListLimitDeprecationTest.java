package com.resend.services;

import com.resend.core.net.ListParams;
import com.resend.core.net.RequestOptions;
import com.resend.services.apikeys.ApiKeys;
import com.resend.services.audiences.Audiences;
import com.resend.services.broadcasts.Broadcasts;
import com.resend.services.contacts.Contacts;
import com.resend.services.contacts.model.ListContactsOptions;
import com.resend.services.domains.Domains;
import com.resend.services.segments.Segments;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The list overloads that send no {@code limit} for the endpoints that will require it are deprecated,
 * and the overloads that take a {@code limit} and the {@code listAll} auto-pagers are not.
 */
public class ListLimitDeprecationTest {

    private static final List<Class<?>> SERVICES = Arrays.asList(
            ApiKeys.class, Broadcasts.class, Domains.class, Segments.class);

    private static boolean deprecated(Class<?> type, String name, Class<?>... params) throws NoSuchMethodException {
        return type.getMethod(name, params).isAnnotationPresent(Deprecated.class);
    }

    @Test
    public void testListWithoutLimitIsDeprecated() throws Exception {
        for (Class<?> service : SERVICES) {
            assertTrue(deprecated(service, "list"), service.getSimpleName() + ".list()");
            assertTrue(deprecated(service, "list", RequestOptions.class), service.getSimpleName() + ".list(RequestOptions)");
        }
        assertTrue(deprecated(Audiences.class, "list"));
        assertTrue(deprecated(Contacts.class, "list", ListContactsOptions.class));
        assertTrue(deprecated(Contacts.class, "list", ListContactsOptions.class, RequestOptions.class));
    }

    @Test
    public void testListWithLimitAndListAllAreNotDeprecated() throws Exception {
        for (Class<?> service : SERVICES) {
            String name = service.getSimpleName();
            assertFalse(deprecated(service, "list", ListParams.class), name + ".list(ListParams)");
            assertFalse(deprecated(service, "list", ListParams.class, RequestOptions.class), name + ".list(ListParams, RequestOptions)");
            assertFalse(deprecated(service, "listAll"), name + ".listAll()");
            assertFalse(deprecated(service, "listAll", ListParams.class), name + ".listAll(ListParams)");
            assertFalse(deprecated(service, "listAll", ListParams.class, RequestOptions.class), name + ".listAll(ListParams, RequestOptions)");
        }
        assertFalse(deprecated(Contacts.class, "list", ListContactsOptions.class, ListParams.class));
        assertFalse(deprecated(Contacts.class, "listAll", ListContactsOptions.class));
        assertFalse(deprecated(Contacts.class, "listAll", ListContactsOptions.class, ListParams.class, RequestOptions.class));
    }

    @Test
    public void testOtherListMethodsAreLeftAlone() throws Exception {
        assertFalse(deprecated(Contacts.class, "list"));
        assertFalse(deprecated(Contacts.class, "list", RequestOptions.class));
    }
}
