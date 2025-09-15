package com.example.chatbot;

public class Message {
    private String text;
    private boolean isUser;  // true = user message, false = bot message

    // Constructor
    public Message(String text, boolean isUser) {
        this.text = text;
        this.isUser = isUser;
    }

    // Getter for text
    public String getText() {
        return text;
    }

    // Getter for sender type
    public boolean isUser() {
        return isUser;
    }
}
