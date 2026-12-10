package com.incubyte.ticket.config;
import com.incubyte.ticket.user.UserRepository;import org.springframework.context.annotation.*;import org.springframework.security.core.userdetails.*;import org.springframework.security.core.authority.SimpleGrantedAuthority;import java.util.List;
@Configuration public class UserDetailsConfig {
 @Bean UserDetailsService userDetailsService(UserRepository users){return email->{var user=users.findByEmailIgnoreCase(email).orElseThrow(()->new UsernameNotFoundException("Account not found."));return new User(user.getEmail(),user.getPassword(),List.of(new SimpleGrantedAuthority("ROLE_"+user.getRole())));};}
}
