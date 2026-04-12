package com.ramilastanli.silent_signals.security.service;

import com.ramilastanli.silent_signals.contact.entity.Contact;
import com.ramilastanli.silent_signals.contact.repository.ContactRepository;
import com.ramilastanli.silent_signals.security.dto.request.LoginRequestDto;
import com.ramilastanli.silent_signals.security.dto.response.LoginResponseDto;
import com.ramilastanli.silent_signals.security.dto.request.RegisterRequestDto;
import com.ramilastanli.silent_signals.security.dto.response.UserDto;
import com.ramilastanli.silent_signals.user.entity.Role;
import com.ramilastanli.silent_signals.user.entity.User;
import com.ramilastanli.silent_signals.user.repository.RoleRepository;
import com.ramilastanli.silent_signals.user.repository.UserRepository;
import com.ramilastanli.silent_signals.security.model.CustomUserDetails;
import com.ramilastanli.silent_signals.security.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final ContactRepository contactRepository;

    public LoginResponseDto login(LoginRequestDto loginRequestDto) {
        Authentication resultAuthentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequestDto.username(),
                        loginRequestDto.password())
        );

        CustomUserDetails userDetails = (CustomUserDetails) resultAuthentication.getPrincipal();
        String jwtToken = jwtUtil.generateJwtToken(resultAuthentication);

        User user = userRepository.findById(userDetails.getId())
                .orElseThrow(() ->new RuntimeException("User tapilmadi"));

        UserDto userDto = new UserDto();
        BeanUtils.copyProperties(user,userDto);
        userDto.setUserId(user.getId());

        String roleName = user.getRole().getName();
        if(roleName.startsWith("ROLE_ROLE_")) {
            roleName = roleName.substring(5);
        }
        userDto.setRole(roleName);

        return new LoginResponseDto("Login successful", userDto, jwtToken);
    }

    @Transactional
    public void register(RegisterRequestDto dto) {
        if (userRepository.findByEmail(dto.email()).isPresent()) {
            throw new RuntimeException("Bu email artıq qeydiyyatdan keçib!");
        }

        User user = new User();
        BeanUtils.copyProperties(dto, user);
        user.setPassword(passwordEncoder.encode(dto.password()));

        Role role = roleRepository.findByName("ROLE_USER")
                .orElseThrow(() -> new IllegalArgumentException("Default rol tapılmadı!"));
        user.setRole(role);

        User savedUser = userRepository.save(user);

        linkPendingContacts(savedUser.getEmail(), savedUser);
    }

    private void linkPendingContacts(String email, User savedUser) {
        List<Contact> pendingContacts = contactRepository.findAllByEmailAndContactUserIsNull(email);
        if (!pendingContacts.isEmpty()) {
            pendingContacts.forEach(contact -> contact.setContactUser(savedUser));
            contactRepository.saveAll(pendingContacts);
        }
    }
}