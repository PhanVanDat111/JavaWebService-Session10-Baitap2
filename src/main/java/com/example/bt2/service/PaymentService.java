package com.example.bt2.service;

import com.example.bt2.dto.PaymentRequest;
import com.example.bt2.entity.Order;
import com.example.bt2.entity.UserAccount;
import com.example.bt2.repository.OrderRepository;
import com.example.bt2.repository.UserAccountRepository;
import com.example.bt2.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
@RequiredArgsConstructor
public class PaymentService {

    private final UserRepository userRepository;
    private final UserAccountRepository userAccountRepository;
    private final OrderRepository orderRepository;

    /**
     * Xử lý thanh toán đơn hàng.
     * - Kiểm tra user, order tồn tại
     * - Kiểm tra quyền sở hữu order
     * - Kiểm tra trạng thái PAID
     * - Trừ tiền + cập nhật trạng thái trong 1 transaction
     * - Giả lập lỗi DB khi amount = 9999
     */
    @Transactional
    public Order processPayment(PaymentRequest request) {
        try {
            log.info("Bắt đầu xử lý thanh toán: orderId={}, userId={}, amount={}",
                    request.getOrderId(), request.getUserId(), request.getAmount());

            // Giả lập lỗi DB khi amount = 9999
            if (request.getAmount() == 9999) {
                throw new RuntimeException("Đứt kết nối DB");
            }

            // Kiểm tra user tồn tại
            var user = userRepository.findById(request.getUserId()).orElse(null);
            if (user == null) {
                log.warn("Không tìm thấy người dùng với userId={}", request.getUserId());
                throw new IllegalArgumentException("Không tìm thấy người dùng với userId=" + request.getUserId());
            }

            // Kiểm tra order tồn tại
            Order order = orderRepository.findById(request.getOrderId()).orElse(null);
            if (order == null) {
                log.warn("Không tìm thấy đơn hàng với orderId={}", request.getOrderId());
                throw new IllegalArgumentException("Không tìm thấy đơn hàng với orderId=" + request.getOrderId());
            }

            // Kiểm tra quyền sở hữu order
            if (!order.getUser().getId().equals(request.getUserId())) {
                log.warn("Đơn hàng orderId={} không thuộc về userId={}", request.getOrderId(), request.getUserId());
                throw new IllegalArgumentException("Đơn hàng không thuộc về người dùng này");
            }

            // Kiểm tra trạng thái PAID
            if ("PAID".equals(order.getStatus())) {
                log.warn("Đơn hàng orderId={} đã được thanh toán rồi", request.getOrderId());
                throw new IllegalArgumentException("Đơn hàng đã được thanh toán");
            }

            // Kiểm tra tài khoản
            UserAccount account = userAccountRepository.findByUserId(request.getUserId()).orElse(null);
            if (account == null) {
                log.warn("Không tìm thấy tài khoản thanh toán cho userId={}", request.getUserId());
                throw new IllegalArgumentException("Không tìm thấy tài khoản thanh toán");
            }

            // Kiểm tra số dư
            if (account.getBalance() < request.getAmount()) {
                log.warn("Tài khoản userId={} không đủ tiền. Số dư={}, Yêu cầu={}",
                        request.getUserId(), account.getBalance(), request.getAmount());
                throw new IllegalArgumentException("Số dư tài khoản không đủ");
            }

            // Trừ tiền
            account.setBalance(account.getBalance() - request.getAmount());
            userAccountRepository.save(account);

            // Cập nhật trạng thái order
            order.setStatus("PAID");
            orderRepository.save(order);

            log.info("Thanh toán thành công: orderId={}, userId={}, amount={}, số dư còn lại={}",
                    request.getOrderId(), request.getUserId(), request.getAmount(), account.getBalance());

            return order;

        } catch (RuntimeException e) {
            if (e instanceof IllegalArgumentException) {
                // Lỗi nghiệp vụ - đã log WARN ở trên
                throw e;
            }
            // Lỗi hệ thống
            log.error("Lỗi hệ thống khi xử lý thanh toán orderId={}, userId={}: {}",
                    request.getOrderId(), request.getUserId(), e.getMessage(), e);
            throw e;
        }
    }
}
