package com.tecnicaltestvrsoftGUI.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tecnicaltestvrsoftGUI.dto.OrderDto;
import okhttp3.*;

import java.io.IOException;
import java.net.ConnectException;
import java.util.Objects;

public class OrderService {

    private static final String API_BASE_URL = "http://localhost:8080/api/pedidos";
    private final OkHttpClient httpClient = new OkHttpClient();
    private final ObjectMapper objectMapper = new ObjectMapper();

    public String sendOrder(OrderDto order) throws IOException {

        String jsonBody = objectMapper.writeValueAsString(order);

        RequestBody body = RequestBody.create(jsonBody, MediaType.get("application/json; charset=utf-8"));

        Request request = new Request.Builder()
                .url(API_BASE_URL)
                .post(body)
                .build();

        try (Response response = httpClient.newCall(request).execute()) {

            if (!response.isSuccessful()) {
                String responseBody = response.body() != null ? response.body().string() : "";
                if (response.code() == 400 && !responseBody.isEmpty()) {
                    JsonNode rootNode = objectMapper.readTree(responseBody);
                    JsonNode errorsNode = rootNode.path("errors");
                    if (!errorsNode.isMissingNode()) {
                        StringBuilder errorMessages = new StringBuilder();
                        errorsNode.fields().forEachRemaining(entry -> {
                            errorMessages.append(entry.getValue().asText()).append("\n");
                        });
                        throw new IOException("Validation error:\n" + errorMessages);
                    }
                }
                throw new IOException("Falha no servidor: " + response.code() + " " + response.message());
            }

            String responseBody = Objects.requireNonNull(response.body()).string();
            JsonNode rootNode = objectMapper.readTree(responseBody);
            return rootNode.path("orderId").asText();
        } catch (ConnectException e) {
            throw new IOException("Não foi possível conectar ao servidor. Ele está offline?", e);
        }


    }
}
