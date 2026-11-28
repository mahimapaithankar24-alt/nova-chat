package com.novachat.security;

import com.novachat.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AppUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public AppUserDetails loadUserByUsername(String email) {
        return userRepository.findByEmail(email.toLowerCase().trim())
                .map(AppUserDetails::from)
                .orElseThrow(() -> new UsernameNotFoundException("No user " + email));
    }

    public AppUserDetails loadUserById(Long id) {
        return userRepository.findById(id)
                .map(AppUserDetails::from)
                .orElseThrow(() -> new UsernameNotFoundException("No user " + id));
    }
}
