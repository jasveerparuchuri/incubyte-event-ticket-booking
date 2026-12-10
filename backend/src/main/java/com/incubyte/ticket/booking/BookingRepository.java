package com.incubyte.ticket.booking;
import org.springframework.data.jpa.repository.*;import org.springframework.data.repository.query.Param;import java.util.*;
public interface BookingRepository extends JpaRepository<Booking,Long> {
 List<Booking> findByUserIdOrderByBookedAtDesc(Long userId);
 Optional<Booking> findByIdAndUserId(Long id,Long userId);
 boolean existsByEventId(Long eventId);
 @Query("select coalesce(sum(b.tickets),0) from Booking b where b.event.id=:eventId and b.status=:status") long countTicketsByEventAndStatus(@Param("eventId")Long eventId,@Param("status")BookingStatus status);
}
