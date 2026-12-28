package com.awd.user.security;
import com.awd.user.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;
@Component("userSecurity")
public class UserSecurity {
    private final UserService users;
    public UserSecurity(UserService users) { this.users = users; }
    public boolean isOwner(Long id, Authentication authentication) { return authentication != null && users.isOwner(id, authentication.getName()); }
}
