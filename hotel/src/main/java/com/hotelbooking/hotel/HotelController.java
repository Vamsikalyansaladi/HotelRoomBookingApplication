package com.hotelbooking.hotel;

import com.hotelbooking.room.Room;
import com.hotelbooking.room.RoomService;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/hotels")
@CrossOrigin(origins = "*")
public class HotelController {

    @Autowired
    private HotelService hotelService;

    @Autowired
    private RoomService roomService;

    @GetMapping
    public List<Hotel> getAllHotels() {
        return hotelService.getAllHotels();
    }

    @GetMapping("/search")
    public List<Hotel> searchHotels(@RequestParam String query) {
        return hotelService.searchHotels(query);
    }

    @GetMapping("/{id}")
    public Hotel getHotelById(@PathVariable Long id) {
        return hotelService.getHotelById(id);
    }

    @GetMapping("/{id}/rooms")
    public List<Room> getHotelRooms(@PathVariable Long id) {
        return roomService.getRoomsByHotel(id);
    }

    // Manager Endpoints
    @PostMapping
    @PreAuthorize("hasRole('HOTEL_MANAGER') or hasRole('ADMIN')")
    public Hotel createHotel(@RequestBody Hotel hotel,
            @AuthenticationPrincipal UserDetails userDetails) {
        return hotelService.createHotel(hotel, userDetails.getUsername());
    }

    @PostMapping("/{id}/rooms")
    @PreAuthorize("hasRole('HOTEL_MANAGER') or hasRole('ADMIN')")
    public Room addRoom(@PathVariable Long id, @RequestBody Room room,
            @AuthenticationPrincipal UserDetails userDetails) {
        return roomService.addRoom(id, room, userDetails.getUsername());
    }
}
