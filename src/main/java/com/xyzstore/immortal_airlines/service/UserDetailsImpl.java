package com.xyzstore.immortal_airlines.service;

import com.xyzstore.immortal_airlines.model.AppUser;
import com.xyzstore.immortal_airlines.model.Role; // NEW IMPORT
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.stream.Collectors; // NEW IMPORT: Required for Stream mapping

/**
 * Implements Spring Security's UserDetails interface for our custom AppUser model.
 * Now supports Role-Based Access Control (RBAC) via Set<Role>.
 */
public class UserDetailsImpl implements UserDetails {

    private final AppUser user;

    public UserDetailsImpl(AppUser user) {
        this.user = user;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        // --- CRITICAL FIX START: Map Set<Role> to Collection<GrantedAuthority> ---

        // 1. Get the Set<Role> from the AppUser object (using the new method: getRoles())
        // 2. Stream the roles and map each Role object to a SimpleGrantedAuthority
        //    (The Role name, like "ROLE_USER", already includes the "ROLE_" prefix)
        return user.getRoles().stream()
                .map(role -> new SimpleGrantedAuthority(role.getName()))
                .collect(Collectors.toList());

        // --- CRITICAL FIX END ---
    }

    @Override
    public String getPassword() {
        return user.getPassword();
    }

    @Override
    public String getUsername() {
        return user.getEmail();
    }

    // Standard UserDetails methods (set to true for simple implementation)

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}