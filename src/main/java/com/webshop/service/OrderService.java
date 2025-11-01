package com.webshop.service;

import com.webshop.domain.member.Member;
import com.webshop.domain.order.Order;
import com.webshop.domain.order.OrderDelivery;
import com.webshop.domain.order.OrderStatus;
import com.webshop.domain.product.Product;
import com.webshop.domain.product.ProductOption;
import com.webshop.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final ProductOptionRepository optionRepository;
    private final OrderDeliveryRepository deliveryRepository;

    @Transactional
    public void createOrder(Member member, Long productId, Long optionId, int quantity) {

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("상품을 찾을 수 없습니다."));

        ProductOption option = optionRepository.findById(optionId)
                .orElseThrow(() -> new IllegalArgumentException("옵션을 찾을 수 없습니다."));

        if (option.getStock() < quantity) {
            throw new IllegalStateException("재고가 부족합니다.");
        }

        // 재고 차감
        option.setStock(option.getStock() - quantity);
        optionRepository.save(option);

        // 주문 생성
        Order order = new Order();
        order.setMember(member);
        order.setProduct(product);
        order.setQuantity(quantity);
        orderRepository.save(order);

        // 배송정보 생성
        OrderDelivery delivery = new OrderDelivery();
        delivery.setOrder(order);
        delivery.setReceiverName(member.getName());
        delivery.setPhone(member.getPhoneNumber());
        delivery.setAddress(member.getAddress());
        delivery.setStatus(OrderStatus.PENDING);
        deliveryRepository.save(delivery);
    }
}

