package online.vinald.api.config;

import lombok.RequiredArgsConstructor;
import online.vinald.api.user.UserRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

@Configuration
@RequiredArgsConstructor
public class ApplicationConfig {
	private final UserRepository userRepository;
	@Bean
	public UserDetailsService userDetailsService() {
		return username -> userRepository.findByEmail(username)
					.orElseThrow(() -> new UsernameNotFoundException("User not found"));
	}
}
