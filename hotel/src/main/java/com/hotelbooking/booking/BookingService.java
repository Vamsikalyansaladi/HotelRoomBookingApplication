package com.hotelbooking.booking;

import com.hotelbooking.common.exception.CustomException;
import com.hotelbooking.room.Room;
import com.hotelbooking.room.RoomRepository;
import com.hotelbooking.user.User;
import com.hotelbooking.user.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class BookingService {

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private RoomRepository roomRepository;

    @Autowired
    private UserRepository userRepository;

    public Booking createBooking(Long userId, Long roomId, LocalDate checkIn, LocalDate checkOut) {
        if (checkIn.isAfter(checkOut) || checkIn.isEqual(checkOut)) {
            throw new CustomException("Check-out date must be after check-in date");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new CustomException("User not found"));
        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new CustomException("Room not found"));

        // Check Availability
        List<Booking> overlapping = bookingRepository.findOverlappingBookings(roomId, checkIn, checkOut);
        if (!overlapping.isEmpty()) {
            throw new CustomException("Room is not available for selected dates");
        }

        long days = ChronoUnit.DAYS.between(checkIn, checkOut);
        BigDecimal totalPrice = room.getPrice().multiply(BigDecimal.valueOf(days));

        Booking booking = new Booking();
        booking.setUser(user);
        booking.setRoom(room);
        booking.setCheckInDate(checkIn);
        booking.setCheckOutDate(checkOut);
        booking.setTotalPrice(totalPrice);
        booking.setStatus(BookingStatus.CREATED);
        booking.setBookingReference(UUID.randomUUID().toString());

        return bookingRepository.save(booking);
    }

    public List<Booking> getUserBookings(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new CustomException("User not found"));
        return bookingRepository.findByUserId(user.getId());
    }

    public Booking cancelBooking(Long bookingId, String username) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new CustomException("Booking not found"));

        if (!booking.getUser().getUsername().equals(username)) {
            throw new CustomException("Not authorized to cancel this booking");
        }

        booking.setStatus(BookingStatus.CANCELLED);
        return bookingRepository.save(booking);
    }
}
