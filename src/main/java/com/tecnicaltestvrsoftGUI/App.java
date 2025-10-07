package com.tecnicaltestvrsoftGUI;

import com.tecnicaltestvrsoftGUI.controller.OrderController;
import com.tecnicaltestvrsoftGUI.service.OrderService;
import com.tecnicaltestvrsoftGUI.service.StatusListenerService;
import com.tecnicaltestvrsoftGUI.ui.OrderFrame;

import javax.swing.*;

public class App
{
    public static void main( String[] args ) {

        SwingUtilities.invokeLater(() -> {
            OrderFrame view = new OrderFrame();
            OrderService service = new OrderService();
            StatusListenerService listenerService = new StatusListenerService();
            OrderController controller = new OrderController(view, service, listenerService);

            controller.start();
            view.setVisible(true);
        });
    }
}
