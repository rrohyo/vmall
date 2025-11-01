package com.webshop.controller;

import com.webshop.domain.member.Member;
import com.webshop.domain.order.Order;
import com.webshop.repository.MemberRepository;
import com.webshop.repository.OrderRepository;
import com.webshop.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletResponse;
import java.io.PrintWriter;
import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping("/order")
public class OrderController {

    private final OrderService orderService;
    private final MemberRepository memberRepository;
    private final OrderRepository orderRepository;

    /**
     * ✅ 주문 생성
     */
    @PostMapping("/new")
    public void createOrder(@RequestParam Long productId,
                            @RequestParam Long optionId,
                            @RequestParam int quantity,
                            @AuthenticationPrincipal User user,
                            HttpServletResponse response) throws Exception {

        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();

        // 로그인 확인
        if (user == null) {
            out.println("<script>alert('로그인 후 구매 가능합니다.'); location.href='/member/login';</script>");
            out.close();
            return;
        }

        // 회원 확인
        Member member = memberRepository.findByMemberId(user.getUsername()).orElse(null);
        if (member == null) {
            out.println("<script>alert('회원 정보를 찾을 수 없습니다.'); history.back();</script>");
            out.close();
            return;
        }

        // 주문 처리
        try {
            orderService.createOrder(member, productId, optionId, quantity);
            out.println("<script>alert('주문이 완료되었습니다.'); location.href='/order/list';</script>");
        } catch (IllegalStateException e) {
            out.println("<script>alert('재고가 부족합니다.'); history.back();</script>");
        } catch (Exception e) {
            out.println("<script>alert('주문 중 오류가 발생했습니다.\\n" + e.getMessage() + "'); history.back();</script>");
        }

        out.close();
    }

    /**
     * ✅ 내 주문 내역 조회
     */
    @GetMapping("/list")
    public String list(@AuthenticationPrincipal User user, Model model) {
        if (user == null) return "redirect:/member/login";

        Member member = memberRepository.findByMemberId(user.getUsername()).orElse(null);
        if (member == null) return "redirect:/member/login";

        // ✅ 회원별 주문 목록 조회
        List<Order> orders = orderRepository.findByMember(member);
        model.addAttribute("orders", orders);
        return "order/list"; // → templates/order/list.html
    }
}

