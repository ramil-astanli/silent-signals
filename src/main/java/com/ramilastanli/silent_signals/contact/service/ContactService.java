package com.ramilastanli.silent_signals.contact.service;

import com.ramilastanli.silent_signals.contact.dto.request.ContactRequestDto;
import com.ramilastanli.silent_signals.contact.dto.response.ContactResponseDto;
import com.ramilastanli.silent_signals.contact.entity.Contact;
import com.ramilastanli.silent_signals.contact.repository.ContactRepository;
import com.ramilastanli.silent_signals.user.entity.User;
import com.ramilastanli.silent_signals.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ContactService {

    private final ContactRepository contactRepository;
    private final UserRepository userRepository;

    public void createContact(ContactRequestDto requestDto, String currentUserEmail) {
        User owner = userRepository.findByEmail(currentUserEmail)
                .orElseThrow(() -> new RuntimeException("Istifadeci tapilmadi"));

        Contact contact = new Contact();
        contact.setName(requestDto.name());
        contact.setPhoneNumber(requestDto.phoneNumber());
        contact.setEmail(requestDto.email());
        contact.setUser(owner);

        userRepository.findByEmail(requestDto.email()).ifPresent(contact::setContactUser);

        contactRepository.save(contact);
    }

    public List<ContactResponseDto> getAllMyContacts(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Istifadeci tapilmadi"));

        return contactRepository.findAllByUserId(user.getId()).stream()
                .map(contact -> new ContactResponseDto(contact.getId(),contact.getName(),contact.getPhoneNumber(),contact.getEmail()))
                .toList();
    }
}
