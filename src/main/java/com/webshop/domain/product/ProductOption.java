package com.webshop.domain.product;

import jakarta.persistence.*;
import lombok.Getter; import lombok.Setter;
import java.math.BigDecimal;

@Entity @Getter @Setter
public class ProductOption {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String sizeLabel;      // 사이즈형
    private String colorLabel;     // 색상형
    private Integer stock = 0;
    private BigDecimal extraPrice = BigDecimal.ZERO;

    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="product_id")
    private Product product;

    @PrePersist
    public void prePersist() {
        if (stock == null) stock = 0;
        if (extraPrice == null) extraPrice = BigDecimal.ZERO;
    }
}