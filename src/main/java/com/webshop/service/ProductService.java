package com.webshop.service;

import com.webshop.domain.product.*;
import com.webshop.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;

@Service @RequiredArgsConstructor
public class ProductService {
    private final ProductRepository productRepo;
    private final ProductOptionRepository optionRepo;

    public List<Product> list(ProductCategory category, String keyword){
        if (keyword!=null && !keyword.isBlank()) return productRepo.findByNameContainingIgnoreCase(keyword);
        if (category!=null) return productRepo.findByCategory(category);
        return productRepo.findAll();
    }

    public Product find(Long id){ return productRepo.findById(id).orElse(null); }

    @Transactional
    public Long create(Product p, String[] sizes, String[] colors, Integer[] stocks, BigDecimal[] extras){
        Product saved = productRepo.save(p);
        attachOptions(saved, sizes, colors, stocks, extras);
        return saved.getId();
    }

    @Transactional
    public void update(Long id, Product src, String[] sizes, String[] colors, Integer[] stocks, BigDecimal[] extras){
        Product p = productRepo.findById(id).orElseThrow();
        p.setName(src.getName());
        p.setPrice(src.getPrice());
        p.setCategory(src.getCategory());
        p.setDescription(src.getDescription());
        if (src.getMainImageUrl()!=null) p.setMainImageUrl(src.getMainImageUrl());
        // 옵션 전체 교체(단순)
        p.getOptions().clear();
        optionRepo.flush();
        attachOptions(p, sizes, colors, stocks, extras);
    }

    private void attachOptions(Product p, String[] sizes, String[] colors, Integer[] stocks, BigDecimal[] extras){
        int n = 0;
        if (sizes!=null) n=Math.max(n, sizes.length);
        if (colors!=null) n=Math.max(n, colors.length);
        if (stocks!=null) n=Math.max(n, stocks.length);
        if (extras!=null) n=Math.max(n, extras.length);
        for (int i=0;i<n;i++){
            String s = (sizes!=null && i<sizes.length && !sizes[i].isBlank()) ? sizes[i] : null;
            String c = (colors!=null && i<colors.length && !colors[i].isBlank()) ? colors[i] : null;
            if (s==null && c==null) continue;
            ProductOption op = new ProductOption();
            op.setProduct(p);
            op.setSizeLabel(s);
            op.setColorLabel(c);
            op.setStock((stocks!=null && i<stocks.length && stocks[i]!=null) ? stocks[i] : 0);
            op.setExtraPrice((extras!=null && i<extras.length && extras[i]!=null) ? extras[i] : BigDecimal.ZERO);
            p.getOptions().add(op);
        }
    }

    public void delete(Long id){ productRepo.deleteById(id); }
}
