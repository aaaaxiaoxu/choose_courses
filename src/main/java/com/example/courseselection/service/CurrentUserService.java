package com.example.courseselection.service;

import com.example.courseselection.domain.UserAccount;
import com.example.courseselection.repository.UserAccountRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
public class CurrentUserService {

    private final UserAccountRepository users;

    public CurrentUserService(UserAccountRepository users) {
        this.users = users;
    }

    public UserAccount requireUser(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new IllegalStateException("当前用户未登录");
        }
        return users.findByUsername(authentication.getName())
                .orElseThrow(() -> new IllegalStateException("当前用户不存在"));
    }
}
