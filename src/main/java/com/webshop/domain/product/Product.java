package com.webshop.domain.product;

import com.webshop.domain.member.Member;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter @Setter
public class Product {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    private Member member; // ✅ 상품 등록자 (판매자)

    private String name;
    private BigDecimal price;

    @Enumerated(EnumType.STRING)
    private ProductCategory category;

    @Column(columnDefinition = "TEXT")
    private String description;
    private String mainImageUrl;

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ProductOption> options = new ArrayList<>();
}
