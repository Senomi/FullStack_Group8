package com.university.sfis.common.service;

/**
 * Shared email abstraction used for password reset and notifications.
 */
public interface EmailService {

    void send(String to, String subject, String body);
}
