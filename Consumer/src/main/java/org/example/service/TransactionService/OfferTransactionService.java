package org.example.service.TransactionService;


import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.example.dto.NewPaymentDto;
import org.example.entity.enums_status.BookingStatus;
import org.example.entity.enums_status.OfferStatus;
import org.example.entity.primary.Booking;
import org.example.entity.secondary.Offer;
import org.example.repository.primary.BookingRepository;
import org.example.repository.secondary.OfferRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.DefaultTransactionDefinition;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class OfferTransactionService {

    private final EntityManagerFactory primaryEntityManagerFactory;
    @Setter(onMethod_ = {@Autowired, @Qualifier("secondaryEntityManagerFactory")})
    private EntityManagerFactory secondaryEntityManagerFactory;
    private final PlatformTransactionManager transactionManager;
    private final OfferRepository offerRepository;
    private final BookingRepository bookingRepository;


    public void acceptOffer(Long offerId) {
        Offer offer = offerRepository.findById(offerId)
                .orElseThrow(() -> new IllegalStateException("Оффер не найден"));

        if (offer.getStatus() != OfferStatus.SENT) {
            throw new IllegalStateException("Оффер должен быть в статусе SENT, чтобы его принять");
        }

        offer.setStatus(OfferStatus.CONFIRMED);
        offer.setConfirmedAt(LocalDateTime.now());
        offerRepository.save(offer);

        Booking bookingRequest = bookingRepository.findById(offer.getBookingId())
                .orElseThrow(() -> new RuntimeException("Booking not found"));
        bookingRequest.setBookingStatus(BookingStatus.CONFIRMED);
        bookingRepository.save(bookingRequest);

        log.info("✅ Offer {} подтверждён, Booking {} обновлён", offerId, offer.getBookingId());
    }


    public void rejectOffer(Long offerId) throws Exception {

        // secondary DB
        Offer offer = offerRepository.findById(offerId)
                .orElseThrow(() -> new IllegalStateException("Оффер не найден"));

        offer.setStatus(OfferStatus.REJECTED);
        offerRepository.save(offer);

        // primary DB
        Booking bookingRequest = bookingRepository.findById(offer.getBookingId())
                .orElseThrow(() -> new RuntimeException("Booking not found"));
        bookingRequest.setBookingStatus(BookingStatus.REJECTED);
        bookingRepository.save(bookingRequest);

        log.info("❌ Offer {} отклонён в secondary DB, Booking {} обновлён в primary DB",
                offerId, offer.getBookingId());
    }


}
