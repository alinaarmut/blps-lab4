package org.example.camunda;

import lombok.extern.slf4j.Slf4j;
import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.example.config.BeanProvider;
import org.example.service.TransactionService.OfferTransactionService;

@Slf4j

public class RejectOfferDelegate implements JavaDelegate {

    private final OfferTransactionService offerTransactionService;

    public RejectOfferDelegate() {
        offerTransactionService = BeanProvider.getBean(OfferTransactionService.class);
    }


    @Override
    public void execute(DelegateExecution execution) throws Exception {
        Long offerId = getOfferIdFromExecution(execution);

        log.info("Camunda: отклонение оффера {}", offerId);

        try {
            offerTransactionService.rejectOffer(offerId);
            execution.setVariable("offerId", offerId);
            execution.setVariable("actionStatus", "SUCCESS");

            log.info("Оффер {} успешно отклонен через Camunda", offerId);

        } catch (Exception e) {
            log.error("Ошибка при отклонении оффера {}: {}", offerId, e.getMessage());

            execution.setVariable("offerActionResult", "ERROR");
            execution.setVariable("errorMessage", e.getMessage());
            execution.setVariable("actionStatus", "FAILED");

            throw e;
        }
    }

    private Long getOfferIdFromExecution(DelegateExecution execution) {
        Object offerIdObj = execution.getVariable("offerId");
        if (offerIdObj instanceof Long) {
            return (Long) offerIdObj;
        } else if (offerIdObj instanceof String) {
            return Long.parseLong((String) offerIdObj);
        } else {
            throw new IllegalArgumentException("Некорректный формат offerId: " + offerIdObj);
        }
    }
}