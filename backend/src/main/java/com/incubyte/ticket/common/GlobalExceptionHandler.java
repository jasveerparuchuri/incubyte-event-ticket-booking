package com.incubyte.ticket.common;
import org.springframework.dao.DataIntegrityViolationException; import org.springframework.http.*; import org.springframework.security.access.AccessDeniedException; import org.springframework.web.bind.MethodArgumentNotValidException; import org.springframework.web.bind.annotation.*; import org.springframework.http.converter.HttpMessageNotReadableException; import java.time.Instant; import java.util.*;
@RestControllerAdvice
public class GlobalExceptionHandler {
 record ErrorBody(Instant timestamp,int status,String error,String message,Map<String,String> fields){}
 @ExceptionHandler(ApiException.class) ResponseEntity<ErrorBody> api(ApiException ex){return ResponseEntity.status(ex.getStatus()).body(new ErrorBody(Instant.now(),ex.getStatus().value(),ex.getStatus().getReasonPhrase(),ex.getMessage(),Map.of()));}
 @ExceptionHandler(MethodArgumentNotValidException.class) ResponseEntity<ErrorBody> validation(MethodArgumentNotValidException ex){Map<String,String> f=new LinkedHashMap<>();ex.getBindingResult().getFieldErrors().forEach(e->f.put(e.getField(),e.getDefaultMessage()));return ResponseEntity.badRequest().body(new ErrorBody(Instant.now(),400,"Bad Request","Please correct the highlighted fields.",f));}
 @ExceptionHandler({HttpMessageNotReadableException.class,IllegalArgumentException.class}) ResponseEntity<ErrorBody> invalid(Exception ex){return ResponseEntity.badRequest().body(new ErrorBody(Instant.now(),400,"Bad Request","Request contains an invalid value.",Map.of()));}
 @ExceptionHandler(DataIntegrityViolationException.class) ResponseEntity<ErrorBody> conflict(DataIntegrityViolationException ex){return ResponseEntity.status(409).body(new ErrorBody(Instant.now(),409,"Conflict","An event code or email already exists.",Map.of()));}
 @ExceptionHandler(AccessDeniedException.class) ResponseEntity<ErrorBody> denied(Exception ex){return ResponseEntity.status(403).body(new ErrorBody(Instant.now(),403,"Forbidden","You do not have permission to perform this action.",Map.of()));}
 @ExceptionHandler(Exception.class) ResponseEntity<ErrorBody> unexpected(Exception ex){return ResponseEntity.internalServerError().body(new ErrorBody(Instant.now(),500,"Internal Server Error","Something went wrong. Please try again.",Map.of()));}
}
