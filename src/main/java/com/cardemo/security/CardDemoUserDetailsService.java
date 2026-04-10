package com.cardemo.security;

import com.cardemo.model.SecUserData;
import com.cardemo.repository.SecUserRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * UserDetailsService backed by SEC_USER table (USRSEC VSAM file).
 * Translates COBOL security file lookup to Spring Security.
 */
@Service
public class CardDemoUserDetailsService implements UserDetailsService {

    private final SecUserRepository secUserRepository;

    public CardDemoUserDetailsService(SecUserRepository secUserRepository) {
        this.secUserRepository = secUserRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username)
            throws UsernameNotFoundException {
        SecUserData user = secUserRepository.findBySecUsrId(username.toUpperCase())
                .orElseThrow(() -> new UsernameNotFoundException(
                        "User not found: " + username));

        String role = "A".equals(user.getSecUsrType().trim())
                ? "ROLE_ADMIN" : "ROLE_USER";

        return new User(
                user.getSecUsrId().trim(),
                "{noop}" + user.getSecUsrPwd().trim(),
                List.of(new SimpleGrantedAuthority(role))
        );
    }
}
