package com.julio.jwt_auth_provider.auth;

import com.julio.jwt_auth_provider.user.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class AppUserDetailsService implements UserDetailsService {

	private final UserRepository userRepository;

	public AppUserDetailsService(UserRepository userRepository) {
		this.userRepository = userRepository;
	}

	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		String email = username.trim().toLowerCase();
		return userRepository.findByEmail(email)
				.map(AppUserDetails::new)
				.orElseThrow(() -> new UsernameNotFoundException("User not found"));
	}
}
