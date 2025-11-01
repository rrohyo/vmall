package com.webshop.domain.order;

import com.webshop.domain.member.Member;
import com.webshop.domain.product.Product;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Getter @Setter
@Table(name = "orders")
public class Order {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    private Member member;   // 구매자

    @ManyToOne(fetch = FetchType.LAZY)
    private Product product; // 상품

    private int quantity;
    private boolean confirmed = false;
    private LocalDateTime orderedAt = LocalDateTime.now();

    @OneToOne(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private OrderDelivery delivery;
}
