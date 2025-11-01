package com.webshop.domain.board;

import com.webshop.domain.member.Member;
import com.webshop.domain.product.Product;
import jakarta.persistence.*;
import lombok.Getter; import lombok.Setter;
import java.time.LocalDateTime;

@Entity @Getter @Setter
public class Review {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="product_id")
    private Product product;

    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="member_id")
    private Member member;

    @Column(nullable=false) private int rating;   // 1~5
    @Column(nullable=false, columnDefinition="TEXT") private String content;
    private LocalDateTime createdAt = LocalDateTime.now();

    @PrePersist
    public void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

}