package com.incubyte.ticket;

import com.incubyte.ticket.booking.*;
import com.incubyte.ticket.common.ApiException;
import com.incubyte.ticket.event.*;
import com.incubyte.ticket.user.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BookingServiceTest {
 @Mock BookingRepository bookings; @Mock EventRepository events; @Mock UserRepository users;
 @InjectMocks BookingService service; Event event; AppUser user;
 @BeforeEach void setup(){MockitoAnnotations.openMocks(this);event=new Event("NIGHT-1","Night Session","The Hall",EventCategory.CONCERT,LocalDateTime.now().plusDays(2),new BigDecimal("25.00"),5,"Live music");user=new AppUser("Ari","ari@example.com","hash","USER");when(events.findLockedById(1L)).thenReturn(Optional.of(event));when(users.findByEmailIgnoreCase("ari@example.com")).thenReturn(Optional.of(user));when(bookings.save(any())).thenAnswer(i->i.getArgument(0));}
 @Test void bookingReservesSeatsAndCapturesPriceAtBooking(){var result=service.book(1,2,"ari@example.com");assertEquals(3,event.getSeatsAvailable());assertEquals(new BigDecimal("50.00"),result.totalPrice());assertEquals(BookingStatus.CONFIRMED,result.status());verify(bookings).save(any(Booking.class));}
 @Test void rejectsZeroTicketCountWithoutChangingSeats(){ApiException ex=assertThrows(ApiException.class,()->service.book(1,0,"ari@example.com"));assertEquals("Ticket count must be at least 1.",ex.getMessage());assertEquals(5,event.getSeatsAvailable());verifyNoInteractions(events,users,bookings);}
 @Test void rejectsRequestsAboveCapacityWithoutChangingSeats(){ApiException ex=assertThrows(ApiException.class,()->service.book(1,6,"ari@example.com"));assertEquals(409,ex.getStatus().value());assertEquals(5,event.getSeatsAvailable());verify(bookings,never()).save(any());}
 @Test void rejectsPastEvents(){event=new Event("OLD","Old event","Hall",EventCategory.OTHER,LocalDateTime.now().minusMinutes(1),BigDecimal.TEN,5,null);when(events.findLockedById(1L)).thenReturn(Optional.of(event));assertThrows(ApiException.class,()->service.book(1,1,"ari@example.com"));assertEquals(5,event.getSeatsAvailable());verify(bookings,never()).save(any());}
}
