package com.example.bt2.service;

import com.example.bt2.dto.AccountRequest;
import com.example.bt2.entity.User;
import com.example.bt2.entity.UserAccount;
import com.example.bt2.repository.UserAccountRepository;
import com.example.bt2.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class AccountService {

    private final UserRepository userRepository;
    private final UserAccountRepository userAccountRepository;

    /**
     * Khởi tạo tài khoản thanh toán cho người dùng
     */
    public UserAccount createAccount(AccountRequest request) {
        log.info("Tạo tài khoản thanh toán cho userId={}, balance={}", request.getUserId(), request.getBalance());

        User user = userRepository.findById(request.getUserId()).orElse(null);
        if (user == null) {
            log.warn("Không tìm thấy người dùng với userId={}", request.getUserId());
            throw new IllegalArgumentException("Không tìm thấy người dùng với userId=" + request.getUserId());
        }

        UserAccount account = UserAccount.builder()
                .user(user)
                .balance(request.getBalance())
                .build();
        UserAccount saved = userAccountRepository.save(account);
        log.info("Tạo tài khoản thanh toán thành công: accountId={}, userId={}, balance={}",
                saved.getId(), request.getUserId(), saved.getBalance());
        return saved;
    }
}
