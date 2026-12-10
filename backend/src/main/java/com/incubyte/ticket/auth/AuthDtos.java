package com.incubyte.ticket.auth;
import jakarta.validation.constraints.*;
public final class AuthDtos {private AuthDtos(){} public record RegisterRequest(@NotBlank @Size(max=100) String name,@NotBlank @Email @Size(max=254) String email,@NotBlank @Size(min=8,max=72) String password){} public record LoginRequest(@NotBlank @Email String email,@NotBlank String password){} public record AuthResponse(String token,String tokenType,long expiresIn,String name,String email,String role){} }
