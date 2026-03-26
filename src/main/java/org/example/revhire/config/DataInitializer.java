package org.example.revhire.config;
import org.example.revhire.enums.Role;
import org.example.revhire.model.User;
import org.example.revhire.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
@Component
public class DataInitializer implements CommandLineRunner {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    public DataInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }
    @Override
    public void run(String... args) throws Exception {
        seedSuperAdmin();
    }
    private void seedSuperAdmin() {
        String adminEmail = "revhireorganization@gmail.com";
        if (!userRepository.existsByEmail(adminEmail)) {
            User admin = new User();
            admin.setName("RevHire Super Admin");
            admin.setEmail(adminEmail);
            admin.setPassword(passwordEncoder.encode("Revhire@123"));
            admin.setRole(Role.ADMIN);
            admin.setPhone("0000000000");
            admin.setLocation("System");
            userRepository.save(admin);
            System.out.println("Super Admin seeded successfully: " + adminEmail);
        }
    }
}
