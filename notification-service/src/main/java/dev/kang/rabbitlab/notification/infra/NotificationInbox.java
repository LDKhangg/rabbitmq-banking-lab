package dev.kang.rabbitlab.notification.infra;

import java.util.List;

public interface NotificationInbox {

    void add(String message);

    List<String> messages();
}
