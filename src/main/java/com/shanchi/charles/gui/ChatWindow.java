package com.shanchi.charles.gui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import com.shanchi.charles.engine.ChatEngine;
import com.shanchi.charles.util.ChatLogger;

public class ChatWindow extends JFrame {

    private JPanel chatPanel;
    private JScrollPane scrollPane;
    private JTextField inputField;
    private JButton sendButton;

    private ChatEngine engine;

    private JPanel typingRow;
    private JLabel typingLabel;
    private Timer typingTimer;
    private int typingDots = 0;

    public ChatWindow() {

        engine = new ChatEngine();

        setTitle("Charles — Digital Butler");
        setSize(700, 720);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(new Color(20, 20, 20));

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(24, 24, 24));
        headerPanel.setBorder(new EmptyBorder(14, 18, 14, 18));

        JLabel titleLabel = new JLabel("Charles");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(new Color(245, 245, 245));

        JLabel subLabel = new JLabel("Digital Butler");
        subLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subLabel.setForeground(new Color(170, 170, 170));

        JPanel titleWrap = new JPanel();
        titleWrap.setOpaque(false);
        titleWrap.setLayout(new BoxLayout(titleWrap, BoxLayout.Y_AXIS));
        titleWrap.add(titleLabel);
        titleWrap.add(subLabel);

        headerPanel.add(titleWrap, BorderLayout.WEST);

        // Chat area
        chatPanel = new JPanel();
        chatPanel.setLayout(new BoxLayout(chatPanel, BoxLayout.Y_AXIS));
        chatPanel.setBackground(new Color(20, 20, 20));
        chatPanel.setBorder(new EmptyBorder(16, 16, 16, 16));

        scrollPane = new JScrollPane(chatPanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.getViewport().setBackground(new Color(20, 20, 20));

        // Bottom input area
        JPanel bottomPanel = new JPanel(new BorderLayout(10, 0));
        bottomPanel.setBackground(new Color(24, 24, 24));
        bottomPanel.setBorder(new EmptyBorder(12, 12, 12, 12));

        inputField = new JTextField();
        inputField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        inputField.setBackground(new Color(38, 38, 38));
        inputField.setForeground(Color.WHITE);
        inputField.setCaretColor(Color.WHITE);
        inputField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(55, 55, 55), 1, true),
                new EmptyBorder(10, 12, 10, 12)
        ));

        sendButton = new JButton("Send");
        sendButton.setFont(new Font("Segoe UI", Font.BOLD, 13));
        sendButton.setForeground(Color.WHITE);
        sendButton.setBackground(new Color(65, 105, 225));
        sendButton.setFocusPainted(false);
        sendButton.setBorder(new EmptyBorder(10, 18, 10, 18));

        bottomPanel.add(inputField, BorderLayout.CENTER);
        bottomPanel.add(sendButton, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        sendButton.addActionListener(e -> sendMessage());
        inputField.addActionListener(e -> sendMessage());
        getRootPane().setDefaultButton(sendButton);

        addMessage("Charles", "Good day. I am Charles, your digital butler. How may I assist you today?", false);

        setVisible(true);
    }

    private void sendMessage() {
        String userInput = inputField.getText().trim();

        if (userInput.isEmpty()) {
            return;
        }

        addMessage("You", userInput, true);
        ChatLogger.log("User: " + userInput);

        inputField.setText("");
        inputField.setEnabled(false);
        sendButton.setEnabled(false);

        showTypingIndicator();

        new Thread(() -> {
            try {
                Thread.sleep(900);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }

            String response = engine.getResponse(userInput);

            SwingUtilities.invokeLater(() -> {
                hideTypingIndicator();
                addMessage("Charles", response, false);
                ChatLogger.log("Charles: " + response);

                inputField.setEnabled(true);
                sendButton.setEnabled(true);
                inputField.requestFocus();

                scrollToBottom();
            });
        }).start();
    }

    private void addMessage(String sender, String message, boolean isUser) {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.setBorder(new EmptyBorder(6, 0, 6, 0));

        JPanel messageWrap = new JPanel();
        messageWrap.setOpaque(false);
        messageWrap.setLayout(new BoxLayout(messageWrap, BoxLayout.X_AXIS));

        JLabel avatar = createAvatar(sender, isUser);
        JPanel bubble = createBubble(message, isUser);

        if (isUser) {
            messageWrap.add(Box.createHorizontalGlue());
            messageWrap.add(bubble);
            messageWrap.add(Box.createRigidArea(new Dimension(8, 0)));
            messageWrap.add(avatar);
        } else {
            messageWrap.add(avatar);
            messageWrap.add(Box.createRigidArea(new Dimension(8, 0)));
            messageWrap.add(bubble);
            messageWrap.add(Box.createHorizontalGlue());
        }

        row.add(messageWrap, BorderLayout.CENTER);

        chatPanel.add(row);
        chatPanel.revalidate();
        chatPanel.repaint();

        scrollToBottom();
    }

    private JPanel createBubble(String text, boolean isUser) {
        JPanel bubble = new JPanel(new BorderLayout());
        bubble.setOpaque(true);
        bubble.setBorder(new EmptyBorder(10, 14, 10, 14));

        Color userBubble = new Color(65, 105, 225);
        Color botBubble = new Color(44, 44, 44);

        bubble.setBackground(isUser ? userBubble : botBubble);

        JTextArea label = new JTextArea(text);
        label.setEditable(false);
        label.setLineWrap(true);
        label.setWrapStyleWord(true);
        label.setOpaque(false);
        label.setForeground(Color.WHITE);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        label.setBorder(null);

        bubble.add(label, BorderLayout.CENTER);

        int maxWidth = 420;
        label.setSize(new Dimension(maxWidth, Short.MAX_VALUE));
        Dimension preferred = label.getPreferredSize();
        bubble.setMaximumSize(new Dimension(maxWidth + 28, preferred.height + 20));

        return bubble;
    }

    private JLabel createAvatar(String sender, boolean isUser) {
        String initials;

        if (isUser) {
            initials = "Y";
        } else {
            initials = "C";
        }

        JLabel avatar = new JLabel(initials, SwingConstants.CENTER);
        avatar.setPreferredSize(new Dimension(34, 34));
        avatar.setMinimumSize(new Dimension(34, 34));
        avatar.setMaximumSize(new Dimension(34, 34));
        avatar.setFont(new Font("Segoe UI", Font.BOLD, 13));
        avatar.setOpaque(true);
        avatar.setForeground(Color.WHITE);

        if (isUser) {
            avatar.setBackground(new Color(88, 101, 242));
        } else {
            avatar.setBackground(new Color(90, 90, 90));
        }

        avatar.setBorder(BorderFactory.createLineBorder(avatar.getBackground(), 1, true));
        return avatar;
    }

    private void showTypingIndicator() {
        typingRow = new JPanel(new BorderLayout());
        typingRow.setOpaque(false);
        typingRow.setBorder(new EmptyBorder(6, 0, 6, 0));

        JPanel wrap = new JPanel();
        wrap.setOpaque(false);
        wrap.setLayout(new BoxLayout(wrap, BoxLayout.X_AXIS));

        JLabel avatar = createAvatar("Charles", false);

        JPanel bubble = new JPanel(new BorderLayout());
        bubble.setBackground(new Color(44, 44, 44));
        bubble.setBorder(new EmptyBorder(10, 14, 10, 14));

        typingLabel = new JLabel("Charles is typing");
        typingLabel.setForeground(Color.WHITE);
        typingLabel.setFont(new Font("Segoe UI", Font.ITALIC, 14));

        bubble.add(typingLabel, BorderLayout.CENTER);

        wrap.add(avatar);
        wrap.add(Box.createRigidArea(new Dimension(8, 0)));
        wrap.add(bubble);
        wrap.add(Box.createHorizontalGlue());

        typingRow.add(wrap, BorderLayout.CENTER);
        chatPanel.add(typingRow);
        chatPanel.revalidate();
        chatPanel.repaint();
        scrollToBottom();

        typingDots = 0;
        typingTimer = new Timer(350, e -> {
            typingDots = (typingDots + 1) % 4;
            String dots = ".".repeat(typingDots);
            typingLabel.setText("Charles is typing" + dots);
        });
        typingTimer.start();
    }

    private void hideTypingIndicator() {
        if (typingTimer != null) {
            typingTimer.stop();
        }

        if (typingRow != null) {
            chatPanel.remove(typingRow);
            chatPanel.revalidate();
            chatPanel.repaint();
        }
    }

    private void scrollToBottom() {
        SwingUtilities.invokeLater(() -> {
            JScrollBar vertical = scrollPane.getVerticalScrollBar();
            vertical.setValue(vertical.getMaximum());
        });
    }
}