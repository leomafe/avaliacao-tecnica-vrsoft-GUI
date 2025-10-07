package com.tecnicaltestvrsoftGUI.controller;

import com.tecnicaltestvrsoftGUI.dto.OrderDto;
import com.tecnicaltestvrsoftGUI.dto.Status;
import com.tecnicaltestvrsoftGUI.dto.StatusOrderDto;
import com.tecnicaltestvrsoftGUI.service.OrderService;
import com.tecnicaltestvrsoftGUI.service.StatusListenerService;
import com.tecnicaltestvrsoftGUI.ui.OrderFrame;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.UUID;

public class OrderController {

    private final OrderFrame orderFrame;
    private final OrderService service;

    private final StatusListenerService statusListenerService;

    public OrderController(OrderFrame frame, OrderService service, StatusListenerService statusListenerService ) {
        this.orderFrame = frame;
        this.service = service;
        this.orderFrame.addListenerSendOrder(new SendOrderListener());
        this.statusListenerService = statusListenerService;
    }

    public void start() {
        statusListenerService.startListening(this::handleStatusUpdate);
    }

    private void handleStatusUpdate(StatusOrderDto status) {
        String statusText = String.format("%s - %s",
                status.getStatus(),
                status.getStatus().equals(Status.FAIL) ? status.getMensageError() : "Finished");

        orderFrame.addOrUpdateStatus(status.getIdOrder().toString(), statusText);
    }

    class SendOrderListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String product = orderFrame.getProduct();
            if (product.isBlank()) {
                orderFrame.showError("Erro de Validação", "O nome do produto não pode ser vazio.");
                return;
            }
            int quantidade;
            try {
                quantidade = Integer.parseInt(orderFrame.getQuantity());
                if (quantidade <= 0) {
                    throw new NumberFormatException();
                }
            } catch (NumberFormatException ex) {
                orderFrame.showError("Erro de Validação", "A quantidade deve ser um número inteiro maior que zero.");
                return;
            }

            String orderIdTemporary = UUID.randomUUID().toString();

            OrderDto newOrder = new OrderDto();
            newOrder.setProduct(product);
            newOrder.setQuantity(quantidade);

            orderFrame.addOrUpdateStatus(orderIdTemporary, "SENDING...");

            new SwingWorker<String, Void>() {
                @Override
                protected String doInBackground() throws Exception {
                    return service.sendOrder(newOrder);
                }

                @Override
                protected void done() {
                    try {
                        String idReturnedByServer = get();

                        orderFrame.addOrUpdateStatus(orderIdTemporary, null);
                        orderFrame.addOrUpdateStatus(idReturnedByServer, "SENT,  WAITING FOR PROCESS");
                        orderFrame.cleanFields();

                    } catch (Exception ex) {
                        orderFrame.addOrUpdateStatus(orderIdTemporary, "SEND FAILED");
                        orderFrame.showError("Erro de Comunicação", "Não foi possível enviar o pedido: " + ex.getMessage());
                    }
                }
            }.execute();
        }
    }
}
