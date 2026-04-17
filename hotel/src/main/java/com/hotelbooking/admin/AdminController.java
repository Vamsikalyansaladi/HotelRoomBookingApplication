package com.hotelbooking.admin;

import com.hotelbooking.booking.BookingRepository;
import com.hotelbooking.common.dto.DashboardStats;
import com.hotelbooking.hotel.HotelRepository;
import com.hotelbooking.hotel.HotelService;
import com.hotelbooking.payment.Payment;
import com.hotelbooking.payment.PaymentRepository;
import com.hotelbooking.payment.PaymentStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "*")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    @Autowired
    private HotelService hotelService;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private HotelRepository hotelRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private com.hotelbooking.user.UserRepository userRepository;

    @PutMapping("/approve-hotel/{id}")
    public void approveHotel(@PathVariable Long id) {
        hotelService.approveHotel(id);
    }

    @GetMapping("/users")
    public List<com.hotelbooking.user.User> getAllUsers() {
        return userRepository.findAll();
    }

    @GetMapping("/dashboard")
    public DashboardStats getDashboardStats() {
        long totalBookings = bookingRepository.count();
        long activeHotels = hotelRepository.count(); // Simplified

        List<Payment> successfulPayments = paymentRepository.findAll().stream()
                .filter(p -> p.getStatus() == PaymentStatus.SUCCESS)
                .toList();

        BigDecimal revenue = successfulPayments.stream()
                .map(Payment::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new DashboardStats(totalBookings, activeHotels, revenue);
    }
}
