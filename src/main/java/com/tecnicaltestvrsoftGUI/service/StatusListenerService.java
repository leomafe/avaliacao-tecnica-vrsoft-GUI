package com.tecnicaltestvrsoftGUI.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.rabbitmq.client.*;

import java.util.function.Consumer;
import com.tecnicaltestvrsoftGUI.dto.StatusOrderDto;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeoutException;

public class StatusListenerService {

    private final ConnectionFactory factory;
    private final ObjectMapper objectMapper;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    public StatusListenerService() {

        factory = new ConnectionFactory();
        factory.setHost("localhost");
        factory.setUsername("admin");
        factory.setPassword("admin");

        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

    }

    public void startListening(Consumer<StatusOrderDto> onStatusUpdate) {
        executor.submit(() -> {
            try {
                Connection connection = factory.newConnection();
                Channel channel = connection.createChannel();
                System.out.println("[*] RabbitMQ Connected Status Listener.");

                String sucessQueue = "ordens.status.sucess";
                String failQueue = "ordens.status.fail";

                DeliverCallback deliverCallback = (consumerTag, delivery) -> {
                    String message = new String(delivery.getBody(), StandardCharsets.UTF_8);
                    try {
                        StatusOrderDto statusOrder = objectMapper.readValue(message, StatusOrderDto.class);
                        onStatusUpdate.accept(statusOrder);
                    } catch (IOException e) {
                        System.err.println("Error deserializing status: " + e.getMessage());
                    }
                };

                CancelCallback cancelCallback = consumerTag -> {
                    System.out.println("Canceled consumer: " + consumerTag);
                };

                channel.basicConsume(sucessQueue, true, deliverCallback, cancelCallback);
                channel.basicConsume(failQueue, true, deliverCallback, cancelCallback);

            } catch (IOException | TimeoutException e) {
                System.err.println("Error ao connecting/listening to RabbitMQ: " + e.getMessage());
            }
        });
    }

    public void stopListening() {
        executor.shutdownNow();
    }
}
