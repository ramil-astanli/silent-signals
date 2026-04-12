package com.ramilastanli.silent_signals.contact.controller;

import com.ramilastanli.silent_signals.contact.dto.request.ContactRequestDto;
import com.ramilastanli.silent_signals.contact.dto.response.ContactResponseDto;
import com.ramilastanli.silent_signals.contact.service.ContactService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/contacts")
@RequiredArgsConstructor
public class ContactController {

    private final ContactService contactService;

    @PostMapping("/add")
    public ResponseEntity<String> addContact(@RequestBody ContactRequestDto request, Principal principal) {
        contactService.createContact(request,principal.getName());
        return ResponseEntity.ok("Contact ugurla elave edildi");
    }

    @GetMapping("/my-list")
    public ResponseEntity<List<ContactResponseDto>> getAllMyContact(Principal principal) {
        return ResponseEntity.ok(contactService.getAllMyContacts(principal.getName()));
    }
}
