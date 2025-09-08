package org.example.service;


import jakarta.annotation.Resource;


import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.transaction.UserTransaction;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.entity.primary.Ad;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Transactional;
import jakarta.persistence.PersistenceContext;
@Service
@Slf4j
@RequiredArgsConstructor
@Transactional(transactionManager = "primaryTransactionManager")
public class AdService {

    @PersistenceContext
    private EntityManager primaryEm;

    public Ad createAd(String title, String description, Double pricePerNight) {
        log.info("Создание объявления: title={}", title);

        Ad ad = new Ad();
        ad.setTitle(title);
        ad.setDescription(description);
        ad.setPricePerNight(pricePerNight);


        primaryEm.persist(ad);

        log.info("Объявление создано, id: {}", ad.getId());
        return ad;
    }
}