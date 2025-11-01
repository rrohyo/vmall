package com.webshop.domain.board;

import com.webshop.domain.member.Member;
import com.webshop.domain.product.Product;
import jakarta.persistence.*;
import lombok.Getter; import lombok.Setter;
import java.time.LocalDateTime;

@Entity @Getter @Setter
public class Qna {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="product_id")
    private Product product;

    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="member_id")
    private Member member;

    @Column(nullable=false, columnDefinition="TEXT") private String question;
    private String answer;
    private boolean answered = false;
    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime answeredAt;
}