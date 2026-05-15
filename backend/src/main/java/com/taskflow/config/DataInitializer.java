package com.taskflow.config;

import com.taskflow.entity.User;
import com.taskflow.entity.Organization;
import com.taskflow.model.Role;
import com.taskflow.repository.UserRepository;
import com.taskflow.repository.OrganizationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;

@Configuration
public class DataInitializer {

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Bean
    public CommandLineRunner initData(UserRepository userRepository, OrganizationRepository organizationRepository) {
        return args -> {
            // Check if users already exist
            if (userRepository.count() == 0) {
                // Create demo organization
                Organization demoOrg = new Organization();
                demoOrg.setName("Demo Organization");
                demoOrg.setDescription("A demo organization for testing");
                demoOrg.setIndustry("Technology");
                demoOrg.setSize("51-200");
                demoOrg.setActive(true);
                demoOrg.setSubscriptionPlan("FREE");
                demoOrg.setCreatedAt(LocalDateTime.now());
                demoOrg.setUpdatedAt(LocalDateTime.now());
                
                demoOrg = organizationRepository.save(demoOrg);

                // Create demo users
                createDemoUser(userRepository, "admin", "admin123", "Super", "Admin", Role.SUPER_ADMIN, demoOrg.getId());
                createDemoUser(userRepository, "orgadmin", "orgadmin123", "Organization", "Admin", Role.ORGANIZATION_ADMIN, demoOrg.getId());
                createDemoUser(userRepository, "manager", "manager123", "Manager", "User", Role.MANAGER, demoOrg.getId());
                createDemoUser(userRepository, "employee", "employee123", "Employee", "User", Role.EMPLOYEE, demoOrg.getId());

                System.out.println("Demo users created successfully!");
                System.out.println("Login credentials:");
                System.out.println("Super Admin: admin / admin123");
                System.out.println("Organization Admin: orgadmin / orgadmin123");
                System.out.println("Manager: manager / manager123");
                System.out.println("Employee: employee / employee123");
            }
        };
    }

    private void createDemoUser(UserRepository userRepository, String username, String password, 
                               String firstName, String lastName, Role role, String organizationId) {
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setEmail(username + "@taskflow.com");
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setRole(role);
        user.setOrganizationId(organizationId);
        user.setActive(true);
        user.setEmailVerified(true);
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        
        userRepository.save(user);
    }
}
