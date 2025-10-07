package com.tecnicaltestvrsoftGUI.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionListener;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class OrderFrame extends JFrame {

    private final JTextField txtProduct;
    private final JTextField txtquantity;
    private final JButton btnSend;
    private final JTextArea txtStatusArea;

    private final Map<String, String> orderStatusMap = new ConcurrentHashMap<>();

    public OrderFrame() {

        setTitle("Cliente de Envio de Pedidos");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(700, 500);
        setLocationRelativeTo(null);

        JPanel contentPane = new JPanel(new BorderLayout(10, 10));
        contentPane.setBorder(new EmptyBorder(10, 10, 10, 10));
        setContentPane(contentPane);

        JPanel painelEntry = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));

        painelEntry.add(new JLabel("Produto:"));
        txtProduct = new JTextField(20);
        painelEntry.add(txtProduct);

        painelEntry.add(new JLabel("Quantidade:"));
        txtquantity = new JTextField(5);
        painelEntry.add(txtquantity);

        btnSend = new JButton("Enviar Pedido");
        painelEntry.add(btnSend);

        contentPane.add(painelEntry, BorderLayout.NORTH);

        txtStatusArea = new JTextArea();
        txtStatusArea.setEditable(false);
        txtStatusArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        txtStatusArea.setMargin(new Insets(5, 5, 5, 5));

        JScrollPane scrollPane = new JScrollPane(txtStatusArea);
        contentPane.add(scrollPane, BorderLayout.CENTER);

    }

    public String getProduct() {
        return txtProduct.getText();
    }

    public String getQuantity() {
        return txtquantity.getText();
    }

    public void cleanFields() {
        txtProduct.setText("");
        txtquantity.setText("");
        txtProduct.requestFocus();
    }

    public void addListenerSendOrder(ActionListener listener) {
        btnSend.addActionListener(listener);
    }

    public void showError(String title, String message) {
        SwingUtilities.invokeLater(() ->
                JOptionPane.showMessageDialog(this, message, title, JOptionPane.ERROR_MESSAGE)
        );
    }

    public void addOrUpdateStatus(String id, String status) {
        orderStatusMap.put(id, status);

        SwingUtilities.invokeLater(() -> {
            StringBuilder sb = new StringBuilder();
            sb.append("--- LOG STATUS OF ORDENS ---\n\n");
            orderStatusMap.forEach((pedidoId, ordemStatus) -> {
                sb.append(String.format("ID: %s | Status: %s\n", pedidoId, ordemStatus));
            });
            txtStatusArea.setText(sb.toString());
        });
    }
}
