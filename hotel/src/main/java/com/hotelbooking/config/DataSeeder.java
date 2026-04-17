package com.hotelbooking.config;

import com.hotelbooking.booking.Booking;
import com.hotelbooking.booking.BookingRepository;
import com.hotelbooking.booking.BookingStatus;
import com.hotelbooking.hotel.Hotel;
import com.hotelbooking.hotel.HotelRepository;
import com.hotelbooking.payment.Payment;
import com.hotelbooking.payment.PaymentRepository;
import com.hotelbooking.payment.PaymentStatus;
import com.hotelbooking.room.Room;
import com.hotelbooking.room.RoomRepository;
import com.hotelbooking.security.JwtUtils;
import com.hotelbooking.user.Role;
import com.hotelbooking.user.User;
import com.hotelbooking.user.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Component
public class DataSeeder {

    @Autowired
    private PasswordEncoder encoder;

    @Bean
    CommandLineRunner runner(UserRepository userRepository,
            HotelRepository hotelRepository,
            RoomRepository roomRepository,
            BookingRepository bookingRepository,
            PaymentRepository paymentRepository,
            JwtUtils jwtUtils) {
        return args -> {
            seedUsers(userRepository);

            User manager = userRepository.findByUsername("manager").orElseThrow();

            // Seed Hotels
            Hotel h1 = seedHotel(hotelRepository, "Grand Plaza", "New York", "Luxury Hotel with city views",
                    "Pool, Gym, Spa, WiFi", "images/hotel-city.png", manager);
            seedRoom(roomRepository, h1, "Deluxe Room", new BigDecimal("200.00"), 101, "images/room-deluxe.png");
            seedRoom(roomRepository, h1, "Executive Suite", new BigDecimal("450.00"), 102, "images/room-suite.png");

            Hotel h2 = seedHotel(hotelRepository, "Oceanview Resort", "Miami", "Relaxing beachfront resort",
                    "Beach Access, Infinity Pool, Bar", "images/hotel-beach.png", manager);
            seedRoom(roomRepository, h2, "Ocean View King", new BigDecimal("350.00"), 201, "images/room-deluxe.png");
            seedRoom(roomRepository, h2, "Private Villa", new BigDecimal("800.00"), 202, "images/room-suite.png");

            Hotel h3 = seedHotel(hotelRepository, "Mountain Retreat", "Aspen", "Cozy cabin vibes",
                    "Ski-in/Ski-out, Fireplace, Hot Tub", "images/hotel-mountain.png", manager);
            seedRoom(roomRepository, h3, "Standard Cabin", new BigDecimal("250.00"), 301, "images/room-deluxe.png");

            // New Hotels
            Hotel h4 = seedHotel(hotelRepository, "Desert Oasis", "Dubai", "Luxury desert resort under the stars",
                    "Dune Bashing, Camel Ride, Private Pool", "images/hotel-desert.png", manager);
            seedRoom(roomRepository, h4, "Royal Tent", new BigDecimal("600.00"), 401, "images/room-suite.png");

            Hotel h5 = seedHotel(hotelRepository, "Royal Castle", "Edinburgh", "Historic royal experience",
                    "History Tour, Fine Dining, Gardens", "images/hotel-castle.png", manager);
            seedRoom(roomRepository, h5, "King's Chamber", new BigDecimal("550.00"), 501, "images/room-deluxe.png");

            Hotel h6 = seedHotel(hotelRepository, "Jungle Eco Lodge", "Costa Rica",
                    "Sustainable luxury in the rainforest", "Waterfall Hike, Treehouse, Organic Food",
                    "images/hotel-jungle.png", manager);
            seedRoom(roomRepository, h6, "Treehouse Villa", new BigDecimal("400.00"), 601, "images/room-suite.png");

            // Seed Payments for existing Bookings if any
            seedPayments(bookingRepository, paymentRepository);

            System.out.println("Enterprise Data Seeded Successfully");
        };
    }

    private void seedUsers(UserRepository userRepository) {
        seedUser(userRepository, "admin", "admin@test.com", "password", Role.ADMIN);
        seedUser(userRepository, "manager", "manager@test.com", "password", Role.HOTEL_MANAGER);
        seedUser(userRepository, "user", "user@test.com", "password", Role.USER);
    }

    private void seedUser(UserRepository userRepository, String username, String email, String password, Role role) {
        if (!userRepository.existsByUsername(username)) {
            User user = new User();
            user.setUsername(username);
            user.setEmail(email);
            user.setPassword(encoder.encode(password));
            user.setRole(role);
            user.setActive(true);
            userRepository.save(user);
        }
    }

    private Hotel seedHotel(HotelRepository hotelRepository, String name, String loc, String desc, String am,
            String imageUrl, User manager) {
        Hotel hotel = hotelRepository.search(name).stream().findFirst().orElse(new Hotel());
        if (hotel.getId() == null) {
            hotel.setName(name);
            hotel.setLocation(loc);
            hotel.setDescription(desc);
            hotel.setAmenities(am);
            hotel.setManager(manager);
        }
        hotel.setImageUrl(imageUrl);
        hotel.setApproved(true);
        return hotelRepository.save(hotel);
    }

    private void seedRoom(RoomRepository roomRepository, Hotel hotel, String type, BigDecimal price, int number,
            String imageUrl) {
        Room r = roomRepository.findByHotelId(hotel.getId()).stream()
                .filter(room -> room.getRoomNumber() == number)
                .findFirst()
                .orElse(new Room());

        r.setHotel(hotel);
        r.setRoomType(type);
        r.setPrice(price);
        r.setRoomNumber(number);
        r.setImageUrl(imageUrl);
        r.setPanoramaUrl("images/room-360.png");
        r.setAvailable(true);
        roomRepository.save(r);
    }

    private void seedPayments(BookingRepository bookingRepository, PaymentRepository paymentRepository) {
        if (paymentRepository.count() == 0) {
            List<Booking> bookings = bookingRepository.findAll();
            for (Booking booking : bookings) {
                // Determine if booking should be paid based on status
                // For demo purposes, let's mark CONFIRMED bookings as PAID
                if (booking.getStatus() == BookingStatus.CONFIRMED || booking.getStatus() == BookingStatus.CHECKED_IN) {
                    Payment payment = new Payment();
                    payment.setBooking(booking);
                    payment.setAmount(booking.getTotalPrice());
                    payment.setStatus(PaymentStatus.SUCCESS);
                    payment.setTransactionId(UUID.randomUUID().toString());
                    paymentRepository.save(payment);
                }
            }
        }
    }
}
