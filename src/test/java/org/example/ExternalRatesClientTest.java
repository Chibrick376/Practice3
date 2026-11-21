package org.example;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.sun.net.httpserver.HttpServer;
import org.example.bank.adapters.dto.RateDto;
import org.example.bank.adapters.http.ExternalRatesClient;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ExternalRatesClientTest
{
    private final ExternalRatesClient client = new ExternalRatesClient();
    private HttpServer server;

    @BeforeEach
    void startServer() throws IOException
    {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.start();
    }

    @AfterEach
    void stopServer()
    {
        if (server != null)
            server.stop(0);
    }

    @Test
    void sendsGetAndReturnsBodyForNonDefaultSuccessStatus() throws Exception
    {
        String body = "{\"currency\":\"USD\",\"value\":91.5}";
        respondWithBody(202, body);

        assertEquals(body, client.get(url()));
    }

    @Test
    void mapsJsonResponseToRateDto() throws Exception
    {
        respondWithBody(200, "{\"currency\":\"USD\",\"value\":91.5}");

        assertEquals(new RateDto("USD", 91.5), client.getRate(url()));
    }

    @Test
    void rejectsMalformedJsonResponse()
    {
        respondWithBody(200, "{\"currency\":");

        assertThrows(JsonProcessingException.class, () -> client.getRate(url()));
    }

    @ParameterizedTest
    @ValueSource(ints = {302, 404, 503})
    void rejectsNonSuccessfulStatus(int status)
    {
        server.createContext("/rates", exchange ->
        {
            try (exchange)
            {
                exchange.sendResponseHeaders(status, -1);
            }
        });

        IllegalStateException failure = assertThrows(IllegalStateException.class, () -> client.get(url()));

        assertEquals("HTTP error: " + status, failure.getMessage());
    }

    private void respondWithBody(int status, String body)
    {
        server.createContext("/rates", exchange ->
        {
            try (exchange)
            {
                if (!"GET".equals(exchange.getRequestMethod()))
                {
                    exchange.sendResponseHeaders(405, -1);
                    return;
                }
                byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
                exchange.sendResponseHeaders(status, bytes.length);
                exchange.getResponseBody().write(bytes);
            }
        });
    }

    private String url()
    {
        return "http://127.0.0.1:" + server.getAddress().getPort() + "/rates";
    }
}
