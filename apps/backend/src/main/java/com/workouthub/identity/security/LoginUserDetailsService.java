package com.workouthub.identity.security;

import com.workouthub.identity.domain.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Used only at login time, by Spring Security's {@code DaoAuthenticationProvider}, to fetch
 * the stored password hash for a username <em>or</em> email.
 */
@Service
class LoginUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    LoginUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String loginIdentifier) {
        return userRepository.findByLoginIdentifier(loginIdentifier)
                .map(user -> new LoginUser(user.getId(), user.getUsername(), user.getPasswordHash()))
                .orElseThrow(() -> new UsernameNotFoundException("No account for " + loginIdentifier));
    }
}
