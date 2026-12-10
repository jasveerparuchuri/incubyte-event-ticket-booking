package com.incubyte.ticket.auth;
import com.incubyte.ticket.common.ApiException; import com.incubyte.ticket.common.Loggable; import com.incubyte.ticket.config.JwtService; import com.incubyte.ticket.user.*; import org.springframework.http.HttpStatus; import org.springframework.security.crypto.password.PasswordEncoder; import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional;
@Service public class AuthService {
 private final UserRepository users;private final PasswordEncoder encoder;private final JwtService jwt;
 public AuthService(UserRepository users,PasswordEncoder encoder,JwtService jwt){this.users=users;this.encoder=encoder;this.jwt=jwt;}
 @Transactional @Loggable public AuthDtos.AuthResponse register(AuthDtos.RegisterRequest r){if(users.existsByEmailIgnoreCase(r.email()))throw ApiException.conflict("An account with this email already exists.");AppUser u=users.save(new AppUser(r.name().trim(),r.email().trim().toLowerCase(),encoder.encode(r.password()),"USER"));return response(u);}
 @Transactional(readOnly=true) @Loggable public AuthDtos.AuthResponse login(AuthDtos.LoginRequest r){AppUser u=users.findByEmailIgnoreCase(r.email()).orElseThrow(()->new ApiException(HttpStatus.UNAUTHORIZED,"Email or password is incorrect."));if(!encoder.matches(r.password(),u.getPassword()))throw new ApiException(HttpStatus.UNAUTHORIZED,"Email or password is incorrect.");return response(u);}
 private AuthDtos.AuthResponse response(AppUser u){return new AuthDtos.AuthResponse(jwt.issue(u.getEmail(),u.getRole()),"Bearer",86400,u.getName(),u.getEmail(),u.getRole());}
}
