package org.example.camunda;


import lombok.extern.slf4j.Slf4j;
import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.example.BookingQueueProducer;
import org.example.config.BeanProvider;
import org.example.dto.NotificationMessage;
import org.example.entity.enums_status.NotificationStatus;
import org.example.service.BookingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Slf4j
@Component("cancelBookingDelegate")
public class CancelBookingDelegate implements JavaDelegate {

    private final BookingService bookingService;
    private final BookingQueueProducer bookingQueueProducer;

    public CancelBookingDelegate() {
        bookingService = BeanProvider.getBean(BookingService.class);
        bookingQueueProducer = BeanProvider.getBean(BookingQueueProducer.class);
    }


    @Override
    public void execute(DelegateExecution execution) throws Exception {
        Long bookingId = (Long) execution.getVariable("bookingId");

        // Если bookingId передается как строка (из формы)
        if (bookingId == null) {
            Object bookingIdObj = execution.getVariable("bookingId");
            if (bookingIdObj instanceof String) {
                bookingId = Long.parseLong((String) bookingIdObj);
            }
        }
        String title = (String) execution.getVariable("title");
        String description = (String) execution.getVariable("description");

        log.info("Camunda: отмена бронирования {}", bookingId);

        try {
            var booking = bookingService.cancelBooking(bookingId);
            execution.setVariable("bookingStatus", booking.getBookingStatus().name());

            log.info("Бронирование {} отменено через Camunda. Статус: {}",
                    bookingId, booking.getBookingStatus());
            NotificationMessage message = new NotificationMessage(bookingId, null, title, description, NotificationStatus.CANCEL);
            bookingQueueProducer.sendNotification(message);
            execution.setVariable("answer", false);

        } catch (Exception e) {
            log.error("Ошибка при отмене бронирования {}: {}", bookingId, e.getMessage());
            throw e; // Пробрасываем исключение для обработки в Camunda
        }
    }
}
