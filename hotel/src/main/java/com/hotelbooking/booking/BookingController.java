package com.hotelbooking.booking;

import com.hotelbooking.common.dto.BookingRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/bookings")
@CrossOrigin(origins = "*")
public class BookingController {

    @Autowired
    private BookingService bookingService;

    @PostMapping
    public Booking createBooking(@RequestBody BookingRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        // We might want to look up userId from userDetails for security,
        // but for now keeping it flexible if admin books for user.
        // Ideally: User user = userService.getByUsername(userDetails.getUsername());
        return bookingService.createBooking(request.getUserId(), request.getRoomId(),
                request.getCheckInDate(), request.getCheckOutDate());
    }

    @GetMapping("/my-bookings")
    public List<Booking> getUserBookings(@AuthenticationPrincipal UserDetails userDetails) {
        return bookingService.getUserBookings(userDetails.getUsername());
    }

    @PostMapping("/{id}/cancel")
    public Booking cancelBooking(@PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        return bookingService.cancelBooking(id, userDetails.getUsername());
    }
}
