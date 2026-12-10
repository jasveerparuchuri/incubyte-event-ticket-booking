package com.incubyte.ticket.event;
import jakarta.validation.constraints.*; import java.math.BigDecimal; import java.time.LocalDateTime;
public final class EventDtos { private EventDtos(){}
 public record EventRequest(@NotBlank @Size(max=32) String eventCode,@NotBlank @Size(max=160) String name,@NotBlank @Size(max=160) String venue,@NotNull EventCategory category,@NotNull @Future LocalDateTime dateTime,@NotNull @DecimalMin("0.01") BigDecimal ticketPrice,@Min(0) int seatsAvailable,@Size(max=1200) String description){}
 public record EventResponse(Long id,String eventCode,String name,String venue,EventCategory category,LocalDateTime dateTime,BigDecimal ticketPrice,int seatsAvailable,String description){public static EventResponse from(Event e){return new EventResponse(e.getId(),e.getEventCode(),e.getName(),e.getVenue(),e.getCategory(),e.getDateTime(),e.getTicketPrice(),e.getSeatsAvailable(),e.getDescription());}}
}
