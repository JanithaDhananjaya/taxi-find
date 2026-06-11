package com.uberapp.tripservice.security;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

/**
 * Lightweight principal built from JWT claims — no database lookup required.
 *
 * The trip-service trusts the token because it was signed by user-service with
 * a shared secret. By embedding userId and role as claims, downstream services
 * get identity info without an extra RPC call on every request.
 *
 * Stored in the SecurityContext and accessible via @AuthenticationPrincipal.
 */
@Getter
@AllArgsConstructor
public class JwtUserDetails implements UserDetails {

    private final UUID userId;
    private final String email;
    private final String role;

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role));
    }

    @Override
    public String getUsername() {
        return email;
    }

    // No password needed — authentication is done via JWT signature validation
    @Override
    public String getPassword() {
        return null;
    }

    @Override public boolean isAccountNonExpired() { return true; }
    @Override public boolean isAccountNonLocked() { return true; }
    @Override public boolean isCredentialsNonExpired() { return true; }
    @Override public boolean isEnabled() { return true; }
}
