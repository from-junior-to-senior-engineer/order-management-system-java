package com.legacy.ordermanagement.security;

import com.legacy.ordermanagement.entity.Customer;
import com.legacy.ordermanagement.repository.CustomerRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.util.List;

/**
 * UserDetailsService that loads users from the customers table.
 * Admin role is assigned to a hardcoded email; all others get USER role.
 */
@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    private static final String DEFAULT_PASSWORD = "password123";

    private final CustomerRepository customerRepository;
    private final PasswordEncoder passwordEncoder;
    private String encodedPassword;

    public UserDetailsServiceImpl(CustomerRepository customerRepository,
                                  PasswordEncoder passwordEncoder) {
        this.customerRepository = customerRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @PostConstruct
    public void init() {
        this.encodedPassword = passwordEncoder.encode(DEFAULT_PASSWORD);
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Customer customer = customerRepository.findByEmail(username);
        if (customer == null) {
            throw new UsernameNotFoundException("User not found with email: " + username);
        }

        String role = "admin@example.com".equals(username)
                ? "ROLE_ADMIN"
                : "ROLE_USER";

        return new User(
                customer.getEmail(),
                encodedPassword,
                List.of(new SimpleGrantedAuthority(role))
        );
    }
}
