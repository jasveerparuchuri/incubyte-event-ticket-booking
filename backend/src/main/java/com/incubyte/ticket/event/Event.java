package com.incubyte.ticket.event;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;

@Entity @Table(name="events", uniqueConstraints=@UniqueConstraint(columnNames="event_code"))
public class Event {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="event_code",nullable=false,unique=true,length=32) private String eventCode;
 @Column(nullable=false) private String name;
 @Column(nullable=false) private String venue;
 @Enumerated(EnumType.STRING) @Column(nullable=false) private EventCategory category;
 @Column(nullable=false) private LocalDateTime dateTime;
 @Column(nullable=false,precision=12,scale=2) private BigDecimal ticketPrice;
 @Column(nullable=false) private int seatsAvailable;
 @Column(length=1200) private String description;
 protected Event() {}
 public Event(String eventCode,String name,String venue,EventCategory category,LocalDateTime dateTime,BigDecimal ticketPrice,int seatsAvailable,String description){this.eventCode=eventCode;this.name=name;this.venue=venue;this.category=category;this.dateTime=dateTime;this.ticketPrice=ticketPrice;this.seatsAvailable=seatsAvailable;this.description=description;}
 public Long getId(){return id;} public String getEventCode(){return eventCode;} public String getName(){return name;} public String getVenue(){return venue;} public EventCategory getCategory(){return category;} public LocalDateTime getDateTime(){return dateTime;} public BigDecimal getTicketPrice(){return ticketPrice;} public int getSeatsAvailable(){return seatsAvailable;} public String getDescription(){return description;}
 public void update(String code,String name,String venue,EventCategory category,LocalDateTime date,BigDecimal price,int seats,String description){this.eventCode=code;this.name=name;this.venue=venue;this.category=category;this.dateTime=date;this.ticketPrice=price;this.seatsAvailable=seats;this.description=description;}
 public void addSeats(int seats){this.seatsAvailable+=seats;} public void reserve(int count){this.seatsAvailable-=count;} public void release(int count){this.seatsAvailable+=count;}
}
