package com.example.courseselection.web;

import com.example.courseselection.domain.UserAccount;
import com.example.courseselection.repository.UserAccountRepository;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class GlobalModelAdvice {

    private final UserAccountRepository users;

    public GlobalModelAdvice(UserAccountRepository users) {
        this.users = users;
    }

    @ModelAttribute("currentUser")
    UserAccount currentUser(Authentication authentication) {
        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            return null;
        }
        return users.findByUsername(authentication.getName()).orElse(null);
    }
}
