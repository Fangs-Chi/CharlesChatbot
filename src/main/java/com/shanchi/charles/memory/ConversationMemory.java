package com.shanchi.charles.memory;

import java.util.ArrayList;
import java.util.List;
import com.shanchi.charles.model.Message;

public class ConversationMemory {

    private List<Message> messages;

    public ConversationMemory() {
        messages = new ArrayList<>();
    }

    public void addMessage(String sender, String content) {
        messages.add(new Message(sender, content));
    }

    public List<Message> getMessages() {
        return messages;
    }

    public void clearMemory() {
        messages.clear();
    }

}