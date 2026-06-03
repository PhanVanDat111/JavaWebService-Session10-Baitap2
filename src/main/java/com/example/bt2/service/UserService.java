package com.example.bt2.service;

import com.example.bt2.entity.User;
import com.example.bt2.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    /**
     * Tạo người dùng mới
     */
    public User createUser(User user) {
        log.info("Tạo người dùng mới: username={}, email={}", user.getUsername(), user.getEmail());
        User saved = userRepository.save(user);
        log.info("Tạo người dùng thành công: id={}, username={}", saved.getId(), saved.getUsername());
        return saved;
    }
}
