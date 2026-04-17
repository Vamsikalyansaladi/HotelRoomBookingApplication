package com.hotelbooking.room;

import com.hotelbooking.hotel.Hotel;
import com.hotelbooking.hotel.HotelRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional
public class RoomService {

    @Autowired
    private RoomRepository roomRepository;

    @Autowired
    private HotelRepository hotelRepository;

    public Room addRoom(Long hotelId, Room room, String username) {
        Hotel hotel = hotelRepository.findById(hotelId)
                .orElseThrow(() -> new RuntimeException("Hotel not found"));

        // Security check: Only manager of this hotel or Admin can add rooms
        if (!hotel.getManager().getUsername().equals(username) &&
                !username.equals("admin")) {
            // Simplified check, real implementations use Authorities
            throw new RuntimeException("Not authorized to add rooms to this hotel");
        }

        room.setHotel(hotel);
        return roomRepository.save(room);
    }

    public List<Room> getRoomsByHotel(Long hotelId) {
        return roomRepository.findByHotelId(hotelId);
    }
}
