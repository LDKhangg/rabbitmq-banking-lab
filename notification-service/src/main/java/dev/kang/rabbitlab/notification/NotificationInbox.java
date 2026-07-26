package dev.kang.rabbitlab.notification;

import java.util.List;

public interface NotificationInbox {

    void add(String message);

    List<String> messages();
}
