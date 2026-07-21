package com.queryvectordb.session;

public final class ClientSessionContext {

    public static final String DEFAULT_CLIENT_ID = "default-client";

    private static final ThreadLocal<String> CLIENT_ID =
            ThreadLocal.withInitial(() -> DEFAULT_CLIENT_ID);

    private ClientSessionContext() {
    }

    public static void setClientId(String clientId) {
        CLIENT_ID.set(clientId);
    }

    public static String getClientId() {
        return CLIENT_ID.get();
    }

    public static void clear() {
        CLIENT_ID.remove();
    }
}
