package org.example.camunda;

import lombok.extern.slf4j.Slf4j;
import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.example.config.BeanProvider;
import org.example.service.TransactionService.OfferTransactionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;


@Slf4j
@Component("acceptOfferDelegate")
public class AcceptOfferDelegate implements JavaDelegate {

    private final OfferTransactionService offerTransactionService;

    public AcceptOfferDelegate() {
        offerTransactionService = BeanProvider.getBean(OfferTransactionService.class);
    }
    @Override
    public void execute(DelegateExecution execution) throws Exception {
        Long offerId = getOfferIdFromExecution(execution);

        log.info("Camunda: принятие оффера {}", offerId);

        try {
            offerTransactionService.acceptOffer(offerId);

            execution.setVariable("offerActionResult", " CONFIRMED");
            execution.setVariable("offerId", offerId);

            log.info("Оффер {} успешно принят через Camunda", offerId);

        } catch (Exception e) {
            log.error("Ошибка при принятии оффера {}: {}", offerId, e.getMessage());

            execution.setVariable("offerActionResult", "ERROR");
            execution.setVariable("errorMessage", e.getMessage());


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