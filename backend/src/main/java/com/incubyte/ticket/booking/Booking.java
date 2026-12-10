package com.incubyte.ticket.booking;
import com.incubyte.ticket.user.AppUser; import com.incubyte.ticket.event.Event; import jakarta.persistence.*; import java.math.BigDecimal; import java.time.Instant;
@Entity @Table(name="bookings")
public class Booking {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) private AppUser user;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) private Event event;
 @Column(nullable=false) private int tickets;
 @Column(nullable=false,precision=12,scale=2) private BigDecimal totalPrice;
 @Column(nullable=false,updatable=false) private Instant bookedAt=Instant.now();
 @Enumerated(EnumType.STRING) @Column(nullable=false) private BookingStatus status=BookingStatus.CONFIRMED;
 protected Booking(){} public Booking(AppUser u,Event e,int t,BigDecimal p){user=u;event=e;tickets=t;totalPrice=p;}
 public Long getId(){return id;} public AppUser getUser(){return user;} public Event getEvent(){return event;} public int getTickets(){return tickets;} public BigDecimal getTotalPrice(){return totalPrice;} public Instant getBookedAt(){return bookedAt;} public BookingStatus getStatus(){return status;} public void cancel(){status=BookingStatus.CANCELLED;}
}
