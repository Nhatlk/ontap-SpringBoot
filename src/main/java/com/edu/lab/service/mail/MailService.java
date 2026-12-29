package com.edu.lab.service.mail;

import com.edu.lab.dto.MailInfo;

public interface MailService {
  void send(MailInfo mail);
  void push(MailInfo mail);
  int getQueueSize();
}
