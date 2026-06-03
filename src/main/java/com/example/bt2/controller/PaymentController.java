package com.example.bt2.controller;

import com.example.bt2.dto.PaymentRequest;
import com.example.bt2.entity.Order;
import com.example.bt2.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/payment")
@Slf4j
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    /**
     * POST /api/payment/pay - Xử lý thanh toán
     */
    @PostMapping("/pay")
    public ResponseEntity<?> pay(@Valid @RequestBody PaymentRequest request) {
        log.info("Request POST /api/payment/pay: orderId={}, userId={}, amount={}",
                request.getOrderId(), request.getUserId(), request.getAmount());
        try {
            Order order = paymentService.processPayment(request);
            return ResponseEntity.ok(order);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (RuntimeException e) {
            return ResponseEntity.internalServerError().body(Map.of("error", "Lỗi hệ thống nội bộ"));
        }
    }
}
