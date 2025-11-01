package com.webshop.repository;

import com.webshop.domain.member.Member;
import com.webshop.domain.order.Order;
import com.webshop.domain.order.OrderStatus;
import com.webshop.domain.product.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {
    boolean existsByMemberAndProduct(Member member, Product product);
    List<Order> findByMember(Member member);
    List<Order> findByMemberAndProduct(Member member, Product product);

    // ✅ 판매자 상품 기준으로 주문 목록 조회
    List<Order> findByProduct_Member(Member seller);

    // ✅ 배송 상태 기준으로 조회 (Admin)
    List<Order> findByDelivery_Status(OrderStatus status);
}
