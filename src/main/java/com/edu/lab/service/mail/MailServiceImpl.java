package com.edu.lab.service.mail;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.edu.lab.dto.MailInfo;

import jakarta.mail.internet.MimeMessage;

@Service
public class MailServiceImpl implements MailService {
  @Autowired
  private JavaMailSender mailSender;
  private final Queue<MailInfo> queue = new ConcurrentLinkedQueue<>();

  @Value("${spring.mail.username:noreply@careerpath.edu.com}")
  private String formEmail;


  @Override
  public void send(MailInfo mail) {
    try {
      MimeMessage message = mailSender.createMimeMessage();
      MimeMessageHelper helper = new MimeMessageHelper(message, true,"UTF-8");
      helper.setFrom(formEmail);
      helper.setTo(mail.to());
      helper.setSubject(mail.subject());
      helper.setText(mail.body(), true); // NOTE-MAIl: (mail.body(), true) -> cho phep html
      
      mailSender.send(message);
      System.out.println("📧 [MAIL SENT] Tới: " + mail.to() + " | Tiêu đề: " + mail.subject());
    } catch (Exception e) {
      System.err.println("⚠️ [MAIL ERROR] Không thể gửi tới " + mail.to()
                    + " (Kiểm tra lại App Password SMTP): " + e.getMessage());
    }
  }

  @Override
  public void push(MailInfo mail) {
    queue.add(mail);
        System.out.println("📥 [MAIL QUEUE] Đã xếp hàng tới: " + mail.to()
                + " | Đang chờ: " + queue.size());
    
  }

  @Override
  public int getQueueSize() {
        return queue.size();
    }

  @Scheduled(fixedDelay = 5000)
  public void runMailQueue(){
    if(queue.isEmpty()){
      return;
    }
    String now = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
    System.out.println("⏰ [SCHEDULER " + now + "] Đang xử lý " + queue.size() + " email trong hàng đợi...");
    while (!queue.isEmpty()) {
      MailInfo mail = queue.poll();
      if(mail != null){
        this.send(mail);
      }
    }
  }
  
}
