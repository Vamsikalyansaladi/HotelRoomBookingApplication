package com.hotelbooking.hotel;

import com.hotelbooking.user.User;
import com.hotelbooking.user.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional
public class HotelService {

    @Autowired
    private HotelRepository hotelRepository;

    @Autowired
    private UserRepository userRepository;

    public Hotel createHotel(Hotel hotel, String managerUsername) {
        User manager = userRepository.findByUsername(managerUsername)
                .orElseThrow(() -> new RuntimeException("Manager not found"));
        hotel.setManager(manager);
        hotel.setApproved(false); // Default logic
        return hotelRepository.save(hotel);
    }

    public List<Hotel> getAllHotels() {
        return hotelRepository.findByApprovedTrue();
    }

    public Hotel getHotelById(Long id) {
        return hotelRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Hotel not found"));
    }

    public List<Hotel> getHotelsByManager(String username) {
        User manager = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return hotelRepository.findByManagerId(manager.getId());
    }

    public List<Hotel> searchHotels(String query) {
        return hotelRepository.search(query);
    }

    // Admin Only
    public void approveHotel(Long hotelId) {
        Hotel hotel = getHotelById(hotelId);
        hotel.setApproved(true);
        hotelRepository.save(hotel);
    }
}
