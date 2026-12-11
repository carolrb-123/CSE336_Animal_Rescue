package com.rescue.modules.communication.strategy;

import com.rescue.modules.shared.Recipient;

public interface NotificationStrategy {
    void send(Recipient r, String message);
}
