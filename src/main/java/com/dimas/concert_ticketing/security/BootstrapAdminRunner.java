package com.dimas.concert_ticketing.security;

import com.dimas.concert_ticketing.entity.AppUser;
import com.dimas.concert_ticketing.enums.UserRole;
import com.dimas.concert_ticketing.repository.AppUserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class BootstrapAdminRunner implements CommandLineRunner {

    private final AppSecurityProperties props;
    private final AppUserRepository userRepo;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public BootstrapAdminRunner(AppSecurityProperties props, AppUserRepository userRepo) {
        this.props = props;
        this.userRepo = userRepo;
    }

    @Override
    public void run(String... args) {
        var ba = props.getBootstrapAdmin();
        if (!ba.isEnabled()) return;

        String email = ba.getEmail().toLowerCase().trim();
        String password = ba.getPassword();

        userRepo.findByEmail(email).ifPresentOrElse(existing -> {
            // kalau user sudah ada, pastikan role ADMIN (optional)
            if (existing.getRole() != UserRole.ADMIN) {
                existing.setRole(UserRole.ADMIN);
                userRepo.save(existing);
            }
        }, () -> {
            var admin = new AppUser();
            admin.setEmail(email);
            admin.setPasswordHash(encoder.encode(password));
            admin.setRole(UserRole.ADMIN);
            userRepo.save(admin);
        });
    }
}
