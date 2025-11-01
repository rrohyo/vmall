package com.webshop.domain.member;

import com.webshop.domain.order.Order;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
public class Member {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;                // 내부 PK
    @Column(nullable = false, unique = true)
    private String memberId;        // 로그인 ID (요구사항의 memberId)
    @Column(nullable = false)
    private String password;        // BCrypt
    @Column(nullable = false)
    private String name;
    @Column(nullable = false, unique = true)
    private String email;
    private String phoneNumber;
    private String address;
    @Column(nullable = false)
    private String role = "USER";   // USER / ADMIN

    @OneToMany(mappedBy = "member", cascade = CascadeType.ALL)
    private List<Order> orders = new ArrayList<>();
}