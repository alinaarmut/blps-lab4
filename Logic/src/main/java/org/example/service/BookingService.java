package org.example.service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.entity.enums_status.BookingStatus;
import org.example.entity.primary.Booking;
import org.example.entity.secondary.Offer;
import org.example.repository.primary.BookingRepository;
import org.example.repository.secondary.OfferRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(transactionManager = "primaryTransactionManager")
public class BookingService {
private final OfferRepository offerRepository;
private final BookingRepository bookingRepository;
    @PersistenceContext
    private EntityManager primaryEm;

    @Transactional(transactionManager = "primaryTransactionManager")
    public Booking cancelBooking(Long id) {
        log.info("Отмена бронирования: id={}", id);

        Booking booking = primaryEm.find(Booking.class, id);
        if (booking == null) {
            throw new IllegalStateException("Бронирование не найдено");
        }

        if (booking.getBookingStatus() == BookingStatus.PENDING) {
            booking.setBookingStatus(BookingStatus.REJECTED);
            primaryEm.merge(booking);
            log.info("Бронирование отменено: {}", id);
        } else {
            log.info("Бронирование {} уже имеет статус: {}", id, booking.getBookingStatus());
        }

        return booking;
    }

    public void cancelExpiredOffers() {
        List<Offer> expiredOffers = offerRepository.findAllBySentAtBefore(
                LocalDateTime.ofInstant(Instant.now().minusSeconds(86400), ZoneId.systemDefault())
        );

        for (Offer offer : expiredOffers) {
            Optional<Booking> optionalBooking = bookingRepository.findById(offer.getBookingId());
            if (optionalBooking.isPresent()) {
                Booking booking = optionalBooking.get();
                if (booking.getBookingStatus() == BookingStatus.PENDING) {
                    booking.setBookingStatus(BookingStatus.REJECTED);
                    bookingRepository.save(booking);
                    log.info("Оффер истек, и запрос на бронирование отклонен: {}", booking.getId());
                }
            } else {
                log.warn("Бронирование с id={} не найдено для оффера id={}", offer.getBookingId(), offer.getId());
            }
        }
    }
}