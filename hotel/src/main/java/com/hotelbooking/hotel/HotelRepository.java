package com.hotelbooking.hotel;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface HotelRepository extends JpaRepository<Hotel, Long> {

    @Query("SELECT h FROM Hotel h WHERE " +
            "LOWER(h.name) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(h.location) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(h.description) LIKE LOWER(CONCAT('%', :query, '%'))")
    List<Hotel> search(@Param("query") String query);

    List<Hotel> findByManagerId(Long managerId);

    List<Hotel> findByApprovedTrue();
}
