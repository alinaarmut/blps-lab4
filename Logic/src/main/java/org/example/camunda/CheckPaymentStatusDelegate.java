package org.example.camunda;

import lombok.extern.slf4j.Slf4j;
import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.example.config.BeanProvider;
import org.example.service.TransactionService.PaymentTransactionService;
import org.springframework.stereotype.Component;

@Slf4j
@Component("checkPaymentStatusDelegate")
public class CheckPaymentStatusDelegate implements JavaDelegate {

    private final PaymentTransactionService paymentTransactionService;


    public CheckPaymentStatusDelegate() {
        paymentTransactionService = BeanProvider.getBean(PaymentTransactionService.class);

    }

    @Override
    public void execute(DelegateExecution delegateExecution) throws Exception {
        try {
            log.info("🔔 Начало создания и проверки платежа");

            Long bookingId = (Long) delegateExecution.getVariable("bookingId");
            if (bookingId == null) {
                log.warn("Переменная 'bookingId' не найдена в процессе");
                return;
            }


            var newPayment = paymentTransactionService.createPaymentForBooking(bookingId);


            delegateExecution.setVariable("paymentId", newPayment.getPaymentId());
            delegateExecution.setVariable("paymentAmount", newPayment.getAmount());

        } catch (Exception e) {
            log.error("Ошибка при создании платежа: {}", e.getMessage(), e);
            delegateExecution.setVariable("paymentError", e.getMessage());
        }
    }
}


