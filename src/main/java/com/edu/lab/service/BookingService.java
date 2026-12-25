package com.edu.lab.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import com.edu.lab.dto.WorkshopDto;
import com.edu.lab.repo.WorkshopRepo;
import com.edu.lab.service.notifycation.NotificationService;

@Service
public class BookingService {
  @Autowired
  private  WorkshopRepo workshopRepo;
  @Autowired
  @Qualifier("emailNotify") 
  private  NotificationService notificationService;

  public void releaseSlot(Integer id) {
    workshopRepo.findById(id).ifPresent(ws ->
        workshopRepo.save(ws.incrementSlot())
    );
}
  public List<WorkshopDto> getAllWorkshops(){
    return workshopRepo.findAll();
  }

  public Optional<WorkshopDto> getWOrkshopById(Integer id){
    return workshopRepo.findById(id);
  }

 // clean code more
  public String registerWorkshop(Integer id, String studentEmail){
    return workshopRepo.findById(id)
                        .map(ws -> prosessRegistration(ws, studentEmail)) // lấy ws ko thấy thì return ("Consultation Package not found with Id: " + id);
                                                                          // thấy thì vào method prosessRegistration check tiếp còn remainingSlots ko 
                        .orElse("Consultation Package not found with Id: " + id);
  }

  private String prosessRegistration(WorkshopDto ws, String studentEmail) {
    if(ws.remainingSlots() <=0){
      return "Fail register " + ws.name() + ": No slots avaliable";
    }
    workshopRepo.save(ws.decrementSlot());
    return notificationService.sendNotify(studentEmail, "Registerd " + ws.name());
  }
}

