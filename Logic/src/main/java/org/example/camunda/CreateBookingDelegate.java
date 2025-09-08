package org.example.camunda;

import jakarta.persistence.EntityNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.example.BookingQueueProducer;
import org.example.config.BeanProvider;
import org.example.dto.NotificationMessage;
import org.example.entity.enums_status.NotificationStatus;
import org.example.entity.primary.Ad;
import org.example.repository.primary.AdRepository;
import org.example.service.TransactionService.BookingTransactionService;
import org.springframework.stereotype.Component;

 @Slf4j
 @Component("createBookingDelegate")
 public class CreateBookingDelegate implements JavaDelegate {

     private final BookingTransactionService bookingTransactionService;
     private final AdRepository adRepository;

     private final BookingQueueProducer bookingQueueProducer;
     public CreateBookingDelegate() {
         bookingTransactionService = BeanProvider.getBean(BookingTransactionService.class);
         bookingQueueProducer = BeanProvider.getBean(BookingQueueProducer.class);
         adRepository = BeanProvider.getBean(AdRepository.class);
     }

     @Override
     public void execute(DelegateExecution execution) throws Exception {

         Integer adIdInt = (Integer) execution.getVariable("number_336ws9");
         log.info("Создание бронирования для ad: {}", adIdInt);

         Long adId = adIdInt.longValue();

         Long bookingId = bookingTransactionService.createBookingFromAd(adId);
         execution.setVariable("bookingId", bookingId);
         log.info("Бронирование создано с id: {}", bookingId);
         Ad ad = adRepository.findById(adId).orElseThrow(
                 () -> new EntityNotFoundException("Не найдено Ad с id: " + adId)
         );

         Long hostId = (Long) execution.getVariable("hostId");
         String title = ad.getTitle();
         String description = ad.getDescription();
         execution.setVariable("title", title);
         execution.setVariable("description", description);


         NotificationMessage message = new NotificationMessage(bookingId, hostId, title, description, NotificationStatus.NEW);
         bookingQueueProducer.sendNotification(message);


     }
 }

