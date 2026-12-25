package com.edu.lab.service.notifycation;

import org.springframework.stereotype.Service;

@Service("emailNotify")
public class EmailNotifyImpl implements NotificationService {
  @Override
  public String sendNotify(String recipient, String message) {
    return "[Email ->  " + recipient + "] " + message ;
  }
  
}
