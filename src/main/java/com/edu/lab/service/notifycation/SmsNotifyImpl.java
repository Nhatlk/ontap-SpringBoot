package com.edu.lab.service.notifycation;

import org.springframework.stereotype.Service;

@Service("smsNotify")
public class SmsNotifyImpl implements NotificationService {
    @Override
    public String sendNotify(String recipient, String message) {
        return "[SMS -> " + recipient + "] " + message;
    }
}