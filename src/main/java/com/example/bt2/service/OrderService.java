package com.example.bt2.service;

import com.example.bt2.dto.OrderRequest;
import com.example.bt2.entity.Order;
import com.example.bt2.entity.User;
import com.example.bt2.repository.OrderRepository;
import com.example.bt2.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class OrderService {

    private final UserRepository userRepository;
    private final OrderRepository orderRepository;

    /**
     * Tạo mới đơn hàng ở trạng thái PENDING
     */
    public Order createOrder(OrderRequest request) {
        log.info("Tạo đơn hàng cho userId={}, totalAmount={}", request.getUserId(), request.getTotalAmount());

        User user = userRepository.findById(request.getUserId()).orElse(null);
        if (user == null) {
            log.warn("Không tìm thấy người dùng với userId={}", request.getUserId());
            throw new IllegalArgumentException("Không tìm thấy người dùng với userId=" + request.getUserId());
        }

        Order order = Order.builder()
                .user(user)
                .totalAmount(request.getTotalAmount())
                .status("PENDING")
                .build();
        Order saved = orderRepository.save(order);
        log.info("Tạo đơn hàng thành công: orderId={}, userId={}, totalAmount={}, status={}",
                saved.getId(), request.getUserId(), saved.getTotalAmount(), saved.getStatus());
        return saved;
    }
}
