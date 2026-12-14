package com.cybertrace.core.port;

import com.cybertrace.core.domain.SecurityEvent;

public interface EventPublisher {
    void publish(SecurityEvent event);
}