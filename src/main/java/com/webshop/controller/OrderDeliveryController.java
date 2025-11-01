package com.webshop.controller;

import com.webshop.domain.member.Member;
import com.webshop.domain.order.*;
import com.webshop.repository.MemberRepository;
import com.webshop.repository.OrderDeliveryRepository;
import com.webshop.repository.OrderRepository;
import com.webshop.repository.OrderStatusLogRepository;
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
@RequestMapping("/delivery")
public class OrderDeliveryController {

    private final OrderRepository orderRepository;
    private final OrderDeliveryRepository deliveryRepository;
    private final MemberRepository memberRepository;
    private final OrderStatusLogRepository logRepository;

    // ✅ 판매자용 - 자신이 등록한 상품의 주문/배송 목록
    @GetMapping("/manage")
    public String manageDeliveries(@AuthenticationPrincipal User user, Model model) {
        if (user == null) return "redirect:/member/login";

        Member seller = memberRepository.findByMemberId(user.getUsername()).orElse(null);
        if (seller == null) return "redirect:/member/login";

        List<Order> orders = orderRepository.findByProduct_Member(seller);
        model.addAttribute("orders", orders);
        return "delivery/manage";
    }

    // ✅ 배송 상태 변경 (상품 등록자만 가능)
    @PostMapping("/update")
    public void updateStatus(@RequestParam Long deliveryId,
                             @RequestParam OrderStatus status,
                             @AuthenticationPrincipal User user,
                             HttpServletResponse response) throws Exception {

        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();

        if (user == null) {
            out.println("<script>alert('로그인 후 이용해주세요.'); location.href='/member/login';</script>");
            out.close();
            return;
        }

        OrderDelivery delivery = deliveryRepository.findById(deliveryId).orElse(null);
        if (delivery == null) {
            out.println("<script>alert('배송 정보를 찾을 수 없습니다.'); history.back();</script>");
            out.close();
            return;
        }

        Member seller = delivery.getOrder().getProduct().getMember();
        Member current = memberRepository.findByMemberId(user.getUsername()).orElse(null);

        if (current == null || !seller.getId().equals(current.getId())) {
            out.println("<script>alert('상품 등록자만 변경 가능합니다.'); history.back();</script>");
            out.close();
            return;
        }

        // ✅ 변경 로그 저장
        OrderStatusLog log = new OrderStatusLog();
        log.setDelivery(delivery);
        log.setPreviousStatus(delivery.getStatus());
        log.setNewStatus(status);
        logRepository.save(log);

        // ✅ 상태 변경
        delivery.setStatus(status);
        deliveryRepository.save(delivery);

        // ✅ 배송 완료 시 구매 확정
        if (status == OrderStatus.COMPLETED) {
            Order order = delivery.getOrder();
            order.setConfirmed(true);
            orderRepository.save(order);
        }

        out.println("<script>alert('배송 상태가 변경되었습니다.'); location.href='/delivery/manage';</script>");
        out.close();
    }
}

