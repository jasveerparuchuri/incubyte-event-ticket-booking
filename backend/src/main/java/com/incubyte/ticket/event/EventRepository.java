package com.incubyte.ticket.event;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.*;
public interface EventRepository extends JpaRepository<Event,Long> {
 boolean existsByEventCodeIgnoreCase(String code);
 Optional<Event> findByEventCodeIgnoreCase(String code);
 @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select e from Event e where e.id=:id") Optional<Event> findLockedById(@Param("id") Long id);
 @Query("select e from Event e where e.dateTime > :now order by e.dateTime") List<Event> findUpcoming(@Param("now") LocalDateTime now);
 @Query("select e from Event e where e.dateTime > :now and (:q is null or lower(e.name) like lower(concat('%',:q,'%')) or lower(e.venue) like lower(concat('%',:q,'%'))) and (:category is null or e.category=:category) and (:fromDate is null or e.dateTime>=:fromDate) and (:toDate is null or e.dateTime<=:toDate) and (:minPrice is null or e.ticketPrice>=:minPrice) and (:maxPrice is null or e.ticketPrice<=:maxPrice) order by e.dateTime") List<Event> search(@Param("now") LocalDateTime now,@Param("q") String q,@Param("category") EventCategory category,@Param("fromDate") LocalDateTime fromDate,@Param("toDate") LocalDateTime toDate,@Param("minPrice") java.math.BigDecimal minPrice,@Param("maxPrice") java.math.BigDecimal maxPrice);
}
