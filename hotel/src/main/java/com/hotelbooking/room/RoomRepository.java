package com.hotelbooking.room;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RoomRepository extends JpaRepository<Room, Long> {
    @org.springframework.data.jpa.repository.Query("SELECT r FROM Room r JOIN FETCH r.hotel WHERE r.hotel.id = :hotelId")
    List<Room> findByHotelId(Long hotelId);
}
