package com.incubyte.ticket.event;
import com.incubyte.ticket.booking.BookingDtos; import com.incubyte.ticket.booking.BookingService; import jakarta.validation.Valid; import org.springframework.http.HttpStatus; import org.springframework.web.bind.annotation.*; import java.math.BigDecimal; import java.time.LocalDateTime; import java.util.List;
@RestController @RequestMapping("/api/events") public class EventController {
 private final EventService events;private final BookingService bookings;public EventController(EventService e,BookingService b){events=e;bookings=b;}
 @GetMapping public List<EventDtos.EventResponse> list(){return events.upcoming();}
 @GetMapping("/search") public List<EventDtos.EventResponse> search(@RequestParam(required=false)String q,@RequestParam(required=false)EventCategory category,@RequestParam(required=false)LocalDateTime from,@RequestParam(required=false)LocalDateTime to,@RequestParam(required=false)BigDecimal minPrice,@RequestParam(required=false)BigDecimal maxPrice){return events.search(q,category,from,to,minPrice,maxPrice);}
 @PostMapping @ResponseStatus(HttpStatus.CREATED) public EventDtos.EventResponse create(@Valid @RequestBody EventDtos.EventRequest r){return events.create(r);}
 @PutMapping("/{id}") public EventDtos.EventResponse update(@PathVariable long id,@Valid @RequestBody EventDtos.EventRequest r){return events.update(id,r);}
 @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable long id){events.delete(id);}
 @PostMapping("/{id}/add-seats") public EventDtos.EventResponse addSeats(@PathVariable long id,@Valid @RequestBody BookingDtos.SeatsRequest r){return events.addSeats(id,r.seats());}
 @PostMapping("/{id}/book") @ResponseStatus(HttpStatus.CREATED) public BookingDtos.BookingResponse book(@PathVariable long id,@Valid @RequestBody BookingDtos.CountRequest r,org.springframework.security.core.Authentication a){return bookings.book(id,r.tickets(),a.getName());}
}
