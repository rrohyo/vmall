package com.webshop.controller;

import com.webshop.domain.order.*;
import com.webshop.repository.OrderDeliveryRepository;
import com.webshop.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin")
public class AdminController {

    private final OrderRepository orderRepository;
    private final OrderDeliveryRepository deliveryRepository;

    // ✅ 관리자 주문 목록 조회 (배송상태별 필터 가능)
    @GetMapping("/orders")
    public String allOrders(@RequestParam(required = false) OrderStatus status, Model model) {
        List<Order> orders = (status == null)
                ? orderRepository.findAll()
                : orderRepository.findByDelivery_Status(status);

        model.addAttribute("orders", orders);
        model.addAttribute("statusList", OrderStatus.values());
        model.addAttribute("selectedStatus", status);
        return "admin/orders";
    }

    // ✅ 배송 상태 변경
    @PostMapping("/orders/update")
    public String updateOrderStatus(@RequestParam Long deliveryId,
                                    @RequestParam OrderStatus status) {
        OrderDelivery delivery = deliveryRepository.findById(deliveryId).orElse(null);
        if (delivery != null) {
            delivery.setStatus(status);
            deliveryRepository.save(delivery);

            // 🚀 배송 완료 시 자동 구매확정
            if (status == OrderStatus.COMPLETED) {
                Order order = delivery.getOrder();
                if (order != null) {
                    order.setConfirmed(true);
                    orderRepository.save(order);
                }
            }
        }
        return "redirect:/admin/orders";
    }
}
