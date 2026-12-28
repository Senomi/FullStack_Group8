package com.university.sfis.common.service.impl;

import com.university.sfis.common.service.EmailService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Development-safe email implementation. Replace the body with JavaMailSender when SMTP is
 * configured (TODO Member 01).
 */
@Slf4j
@Service
public class EmailServiceImpl implements EmailService {

    @Override
    public void send(String to, String subject, String body) {
        log.info("Email stub -> to={}, subject={}", to, subject);
    }
}
