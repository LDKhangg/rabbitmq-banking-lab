package dev.kang.rabbitlab.notification.infra;

import java.util.ArrayList;
import java.util.List;

public class InMemoryNotificationInbox implements NotificationInbox {

    private final List<String> messages = new ArrayList<>();

    @Override
    public void add(String message) {
        messages.add(message);
    }

    @Override
    public List<String> messages() {
        return List.copyOf(messages);
    }
}
