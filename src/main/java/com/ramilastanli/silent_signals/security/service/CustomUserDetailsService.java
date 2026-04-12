package com.ramilastanli.silent_signals.security.service;

import com.ramilastanli.silent_signals.user.entity.User;
import com.ramilastanli.silent_signals.user.repository.UserRepository;
import com.ramilastanli.silent_signals.security.model.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public final UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("İstifadəçi tapılmadı: " + email));

        SimpleGrantedAuthority authority = new SimpleGrantedAuthority("ROLE_" + user.getRole().getName());

        return new CustomUserDetails(
                user.getId(),
                user.getEmail(),
                user.getPassword(),
                java.util.List.of(authority)
        );
    }
}