package com.queryvectordb.session;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.regex.Pattern;

@Component
public class ClientSessionFilter extends OncePerRequestFilter {

    public static final String CLIENT_ID_HEADER = "X-Client-Id";

    private static final Pattern VALID_CLIENT_ID =
            Pattern.compile("[A-Za-z0-9_-]{8,80}");

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {

        String clientId = request.getHeader(CLIENT_ID_HEADER);

        if (clientId == null || clientId.isBlank()) {
            clientId = ClientSessionContext.DEFAULT_CLIENT_ID;
        }

        if (!VALID_CLIENT_ID.matcher(clientId).matches()) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid client identifier"
            );
            return;
        }

        ClientSessionContext.setClientId(clientId);

        try {
            filterChain.doFilter(request, response);
        } finally {
            ClientSessionContext.clear();
        }
    }
}
