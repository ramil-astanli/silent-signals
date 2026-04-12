package com.ramilastanli.silent_signals.security.provider;

import com.ramilastanli.silent_signals.user.entity.User;
import com.ramilastanli.silent_signals.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class SilentSignalsAuthenticationProvider implements AuthenticationProvider {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {
        String email = authentication.getName();
        String password = authentication.getCredentials().toString();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("İstifadəçi tapılmadı: " + email));

        if (passwordEncoder.matches(password, user.getPassword())) {

            List<SimpleGrantedAuthority> authorities = List.of(
                    new SimpleGrantedAuthority("ROLE_" + user.getRole().getName()));

            com.ramilastanli.silent_signals.security.model.CustomUserDetails userDetails =
                    new com.ramilastanli.silent_signals.security.model.CustomUserDetails(
                            user.getId(),
                            user.getEmail(),
                            user.getPassword(),
                            authorities
                    );

            return new UsernamePasswordAuthenticationToken(userDetails, null, authorities);
        } else {
            throw new BadCredentialsException("Yanlış şifrə!");
        }
    }

    @Override
    public boolean supports(Class<?> authentication) {
        return (UsernamePasswordAuthenticationToken.class.isAssignableFrom(authentication));
    }
}