package org.example.camunda;

import lombok.extern.slf4j.Slf4j;
import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.example.config.BeanProvider;
import org.example.entity.primary.Booking;
import org.example.service.TransactionService.BookingTransactionService;
import org.springframework.stereotype.Component;

@Slf4j
@Component("rebookBookingDelegate")
public class RebookDelegate implements JavaDelegate {

    private final BookingTransactionService bookingTransactionService;


    public RebookDelegate() {
        bookingTransactionService = BeanProvider.getBean(BookingTransactionService.class);

    }
    @Override
    public void execute(DelegateExecution execution) throws Exception {

        Long oldBookingId = (Long) execution.getVariable("bookingId");
        log.info("Выполняется повторное бронирование для старого бронирования id={}", oldBookingId);

        try {

            Booking newBooking = bookingTransactionService.rebook(oldBookingId);
            execution.setVariable("bookingId", newBooking.getId());
            log.info("Создано новое бронирование id={}", newBooking.getId());

        } catch (Exception e) {
            log.error("Ошибка при повторном бронировании", e);
            throw e;
        }
    }
}
