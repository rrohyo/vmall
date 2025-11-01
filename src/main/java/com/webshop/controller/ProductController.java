package com.webshop.controller;

import com.webshop.domain.member.Member;
import com.webshop.domain.order.Order;
import com.webshop.domain.product.*;
import com.webshop.repository.*;
import com.webshop.service.ProductService;
import com.webshop.service.StorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping("/product")
public class ProductController {

    private final ProductService productService;
    private final StorageService storage;
    private final ReviewRepository reviewRepository;
    private final QnaRepository qnaRepository;
    private final ProductRepository productRepository;
    private final MemberRepository memberRepository;
    private final OrderRepository orderRepository; // ✅ 추가

    /** ✅ 상품 목록 (공개) */
    @GetMapping("/list")
    public String list(Model model) {
        List<Product> products = productRepository.findAll();
        model.addAttribute("products", products);
        return "product/list";
    }

    /** ✅ 상품 상세 (공개, 로그인 여부에 따라 hasPurchased 포함) */
    @GetMapping("/detail/{id}")
    public String detail(@PathVariable Long id,
                         @AuthenticationPrincipal User user,
                         Model model) {

        Product p = productService.find(id);
        if (p == null) return "redirect:/product/list";

        model.addAttribute("p", p);
        model.addAttribute("reviewList", reviewRepository.findByProductOrderByIdDesc(p));
        model.addAttribute("qnaList", qnaRepository.findByProductOrderByIdDesc(p));

        // ✅ 구매 여부 확인 로직 추가
        boolean hasPurchased = false;
        if (user != null) {
            Member member = memberRepository.findByMemberId(user.getUsername()).orElse(null);
            if (member != null) {
                hasPurchased = orderRepository.existsByMemberAndProduct(member, p);
            }
        }
        model.addAttribute("hasPurchased", hasPurchased);

        return "product/detail";
    }

    /** ✅ 등록 폼 (로그인 필요) */
    @GetMapping("/new")
    public String form(Model model) {
        model.addAttribute("categories", ProductCategory.values());
        return "product/new";
    }

    /** ✅ 등록 처리 (로그인 필요) */
    @PostMapping("/new")
    public String create(@RequestParam String name,
                         @RequestParam BigDecimal price,
                         @RequestParam ProductCategory category,
                         @RequestParam(required = false) String description,
                         @RequestParam(required = false) MultipartFile image,
                         @RequestParam(required = false, name = "size") String[] sizes,
                         @RequestParam(required = false, name = "color") String[] colors,
                         @RequestParam(required = false, name = "stock") Integer[] stocks,
                         @RequestParam(required = false, name = "extraPrice") BigDecimal[] extras) {

        try {
            Product p = new Product();
            p.setName(name);
            p.setPrice(price);
            p.setCategory(category);
            p.setDescription(description);
            if (image != null && !image.isEmpty()) {
                p.setMainImageUrl(storage.save(image));
            }
            Long id = productService.create(p, sizes, colors, stocks, extras);
            return "redirect:/product/detail/" + id;
        } catch (Exception e) {
            return "redirect:/product/new?error=" + e.getMessage();
        }
    }

    /** ✅ 삭제 (로그인 필요) */
    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {
        productService.delete(id);
        return "redirect:/product/list";
    }
}
