package com.ramilastanli.silent_signals.contact.repository;

import com.ramilastanli.silent_signals.contact.entity.Contact;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ContactRepository extends JpaRepository<Contact,Long> {

    List<Contact> findAllByUserId(Long userId);

    List<Contact> findAllByEmailAndContactUserIsNull(String email);
}
