package com.base.mums.ticketing.infrastructure.gateway;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ReservationConfirmGatewayImplTest {

    private static final String TOKEN = "Bearer regression-token";

    private HttpServer server;
    private ReservationConfirmGatewayImpl gateway;
    private final List<String> receivedTokens = new ArrayList<>();

    @BeforeEach
    void setUp() throws IOException {
        server = HttpServer.create(new InetSocketAddress(0), 0);
        server.createContext("/api/reservation", this::handle);
        server.start();
        gateway = new ReservationConfirmGatewayImpl("http://localhost:" + server.getAddress().getPort());

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader(HttpHeaders.AUTHORIZATION, TOKEN);
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));
    }

    @AfterEach
    void tearDown() {
        RequestContextHolder.resetRequestAttributes();
        server.stop(0);
    }

    @Test
    void forwardsCurrentAuthorizationHeaderForEveryReservationMutation() {
        gateway.reserveReservation(11L, 22L, 2);
        gateway.confirmReservation(11L, 2);
        gateway.cancelReservation(11L, 2);

        assertThat(receivedTokens).containsExactly(TOKEN, TOKEN, TOKEN);
    }

    private void handle(HttpExchange exchange) throws IOException {
        receivedTokens.add(exchange.getRequestHeaders().getFirst(HttpHeaders.AUTHORIZATION));
        byte[] body = "{\"code\":200,\"success\":true,\"data\":{\"success\":true}}"
                .getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(200, body.length);
        exchange.getResponseBody().write(body);
        exchange.close();
    }
}
