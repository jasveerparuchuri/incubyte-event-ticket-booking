package com.incubyte.ticket.config;
import com.incubyte.ticket.user.*; import org.springframework.beans.factory.annotation.Value; import org.springframework.boot.ApplicationRunner; import org.springframework.context.annotation.Bean; import org.springframework.context.annotation.Configuration; import org.springframework.security.crypto.password.PasswordEncoder;
@Configuration public class AdminInitializer {
 @Bean ApplicationRunner provisionAdmin(UserRepository users,PasswordEncoder encoder,@Value("${ADMIN_EMAIL:}") String email,@Value("${ADMIN_PASSWORD:}") String password,@Value("${ADMIN_NAME:Event Admin}") String name){return args->{if(!email.isBlank()&&!password.isBlank()&&!users.existsByEmailIgnoreCase(email))users.save(new AppUser(name,email.trim().toLowerCase(),encoder.encode(password),"ADMIN"));};}
}
