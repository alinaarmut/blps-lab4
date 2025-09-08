package org.example.service.TransactionService;

import jakarta.persistence.EntityManager;

import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;

import lombok.extern.slf4j.Slf4j;


import org.example.BookingQueueProducer;
import org.example.dto.NotificationMessage;
import org.example.entity.enums_status.BookingStatus;
import org.example.entity.enums_status.NotificationStatus;
import org.example.entity.enums_status.OfferStatus;
import org.example.entity.primary.Ad;
import org.example.entity.primary.Booking;



import org.example.entity.secondary.Offer;
import org.example.repository.primary.AdRepository;
import org.example.repository.primary.BookingRepository;
import org.example.repository.secondary.OfferRepository;

import org.springframework.stereotype.Service;

import org.springframework.transaction.annotation.Transactional;


import java.time.LocalDateTime;


@Slf4j
@Service
@RequiredArgsConstructor
public class BookingTransactionService {
    @PersistenceContext(unitName = "primaryPU")
    private EntityManager primaryEm;

    @PersistenceContext(unitName = "secondaryPU")
    private EntityManager secondaryEm;

    private final AdRepository adRepository;
    private final BookingRepository bookingRepository;
    private final OfferRepository offerRepository;

    private final BookingQueueProducer bookingQueueProducer;


@Transactional
    public Long createBookingFromAd(Long adId) {
        Ad ad = adRepository.findById(adId)
                .orElseThrow(() -> new RuntimeException("Объявление не найдено"));

        Booking booking = new Booking();
        booking.setAd(ad);
        booking.setTitle(ad.getTitle());
        booking.setDescription(ad.getDescription());
        booking.setPricePerNight(ad.getPricePerNight());
        booking.setBookingStatus(BookingStatus.PENDING);
        booking.setTimestamp(LocalDateTime.now());
        booking.setHostId(2L);

        return createBooking(booking);
    }


    @Transactional
    public Long createBooking(Booking booking) {
        primaryEm.persist(booking);
        System.out.println("createBooking смотрим статус" + booking.getBookingStatus());
        return booking.getId();
    }
    @Transactional("secondaryTransactionManager")
    public Offer saveOffer(Offer offer) {
        return offerRepository.save(offer);
    }


    @Transactional("primaryTransactionManager")
    public Booking updateBooking(Booking booking) {
        return bookingRepository.save(booking);
    }


    public Long createOfferFromBookingRequest(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Бронирование не найдено"));
        System.out.println("статус букинга createOfferFromrRequest" + booking.getBookingStatus());
        if (booking.getBookingStatus() != BookingStatus.PENDING) {
            throw new IllegalStateException("Invalid booking status");
        }


        Offer offer = new Offer();
        offer.setBookingId(bookingId);
        offer.setStatus(OfferStatus.SENT);
        offer.setSentAt(LocalDateTime.now());
        Offer savedOffer = saveOffer(offer);


        booking.setBookingStatus(BookingStatus.SENT);
        updateBooking(booking);

        return savedOffer.getId();
    }



    @Transactional
    public Booking rebook(Long oldBookingId) {
        Booking oldBooking = bookingRepository.findById(oldBookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found"));

        if (oldBooking.getBookingStatus() != BookingStatus.EXPIRED) {
            throw new IllegalStateException("Only expired bookings can be rebooked");
        }

        Booking newBooking = new Booking();
        newBooking.setTitle(oldBooking.getTitle());
        newBooking.setDescription(oldBooking.getDescription());
        newBooking.setPricePerNight(oldBooking.getPricePerNight());
        newBooking.setBookingStatus(BookingStatus.PENDING);
        newBooking.setTimestamp(LocalDateTime.now());

        createBooking(newBooking);
        NotificationMessage message = new NotificationMessage(newBooking.getId(), null, newBooking.getTitle(), newBooking.getDescription(), NotificationStatus.NEW);
        bookingQueueProducer.sendNotification(message);
        return newBooking;
    }
}
