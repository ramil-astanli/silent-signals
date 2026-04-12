package com.ramilastanli.silent_signals.contact.entity;

import com.ramilastanli.silent_signals.user.entity.BaseEntity;
import com.ramilastanli.silent_signals.user.entity.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "contacts")
@Getter
@Setter
@NoArgsConstructor
public class Contact extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE,generator = "contact_id_gen")
    @SequenceGenerator(
            name = "contact_id_gen",
            sequenceName = "contacts_seq",
            allocationSize = 1
    )
    private Long id;

    @Column(name = "name",nullable = false)
    private String name;

    @Column(name = "phone_number", nullable = false)
    private String phoneNumber;

    @Column(name = "email",nullable = false)
    private String email;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "contact_user_id")
    private User contactUser; // Bu daha yaxşıdır
}
