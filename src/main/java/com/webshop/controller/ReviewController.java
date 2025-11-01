package com.webshop.controller;

import com.webshop.domain.board.Review;
import com.webshop.domain.member.Member;
import com.webshop.domain.order.Order;
import com.webshop.domain.product.Product;
import com.webshop.repository.MemberRepository;
import com.webshop.repository.OrderRepository;
import com.webshop.repository.ProductRepository;
import com.webshop.repository.ReviewRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.User;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpServletResponse;
import java.io.PrintWriter;
import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping("/review")
public class ReviewController {

    private final ReviewRepository reviewRepository;
    private final ProductRepository productRepository;
    private final MemberRepository memberRepository;
    private final OrderRepository orderRepository;

    /** ✅ 리뷰 등록 (로그인 + 구매자만 가능) */
    @PostMapping("/new")
    public void addReview(@RequestParam Long productId,
                          @RequestParam int rating,
                          @RequestParam String content,
                          @AuthenticationPrincipal User user,
                          HttpServletResponse response) throws Exception {

        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();

        // ✅ 1. 로그인 여부 검사
        if (user == null) {
            out.println("<script>alert('로그인 후 이용해주세요.'); location.href='/member/login';</script>");
            out.close();
            return;
        }

        // ✅ 2. 상품 및 회원 정보 확인
        Product product = productRepository.findById(productId).orElse(null);
        Member member = memberRepository.findByMemberId(user.getUsername()).orElse(null);

        if (product == null || member == null) {
            out.println("<script>alert('잘못된 요청입니다.'); history.back();</script>");
            out.close();
            return;
        }

        // ✅ 3. 구매 여부 확인
        boolean hasPurchased = orderRepository.existsByMemberAndProduct(member, product);
        if (!hasPurchased) {
            out.println("<script>alert('구매한 회원만 리뷰를 작성할 수 있습니다.'); history.back();</script>");
            out.close();
            return;
        }

        // ✅ 구매확정 상태만 리뷰 가능
        List<Order> orders = orderRepository.findByMemberAndProduct(member, product);
        boolean confirmedOrder = orders.stream().anyMatch(Order::isConfirmed);
        if (!confirmedOrder) {
            out.println("<script>alert('구매확정 후 리뷰를 작성할 수 있습니다.'); history.back();</script>");
            out.close();
            return;
        }

        // ✅ 4. 리뷰 생성
        Review review = new Review();
        review.setProduct(product);
        review.setMember(member);
        review.setRating(rating);
        review.setContent(content);

        reviewRepository.save(review);

        out.println("<script>alert('리뷰가 등록되었습니다.'); location.href='/product/detail/" + productId + "#reviews';</script>");
        out.close();
    }

    /** ✅ 리뷰 삭제 (본인만 가능) */
    @PostMapping("/delete/{id}")
    public void deleteReview(@PathVariable Long id,
                             @AuthenticationPrincipal User user,
                             HttpServletResponse response) throws Exception {

        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();

        Review review = reviewRepository.findById(id).orElse(null);

        if (review == null) {
            out.println("<script>alert('리뷰가 존재하지 않습니다.'); history.back();</script>");
            out.close();
            return;
        }

        // ✅ 본인 검증
        if (user == null || !review.getMember().getMemberId().equals(user.getUsername())) {
            out.println("<script>alert('본인만 리뷰를 삭제할 수 있습니다.'); history.back();</script>");
            out.close();
            return;
        }

        reviewRepository.delete(review);
        out.println("<script>alert('리뷰가 삭제되었습니다.'); history.back();</script>");
        out.close();
    }
}
