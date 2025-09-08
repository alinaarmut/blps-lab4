package org.example.camunda;

import lombok.extern.slf4j.Slf4j;
import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.example.service.TransactionService.BookingTransactionService;
import org.springframework.stereotype.Component;

@Slf4j
@Component("acceptBookingToOfferDelegate")
public class AcceptBookingToOfferDelegate implements JavaDelegate {
    private final BookingTransactionService  bookingTransactionService;


    public AcceptBookingToOfferDelegate(BookingTransactionService  bookingTransactionService) {
        this.bookingTransactionService = bookingTransactionService;
    }

    @Override
    public void execute(DelegateExecution execution) throws Exception {
        Long bookingId = (Long) execution.getVariable("bookingId");
        if (bookingId == null) {
            throw new IllegalArgumentException("Booking ID не найдена в переменных процесса");
        }
        Long offerId = bookingTransactionService.createOfferFromBookingRequest(bookingId);
        execution.setVariable("offerId", offerId);
        execution.setVariable("bookingId", bookingId);
        execution.setVariable("answer", true);
        System.out.println("✅ Оффер создан для бронирования: " + bookingId);
        System.out.println("🔹 Переменные после делегата: " + execution.getVariables());

    }
}
