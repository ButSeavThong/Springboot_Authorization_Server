package micro.oauth_demo.service;

import lombok.RequiredArgsConstructor;
import micro.oauth_demo.entity.Client;
import micro.oauth_demo.entity.User;
import micro.oauth_demo.repository.ClientRepository;
import micro.oauth_demo.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final ClientRepository clientRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        // Initialize default admin user
        if (userRepository.findByUsername("admin").isEmpty()) {
            String rawPassword = "admin123";
            String encodedPassword = passwordEncoder.encode(rawPassword);

            System.out.println("==========================================");
            System.out.println("Creating admin user");
            System.out.println("Username: admin");
            System.out.println("Raw password: " + rawPassword);
            System.out.println("Encoded password: " + encodedPassword);
            System.out.println("==========================================");

            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword(encodedPassword);  // Store encoded password
            admin.setEmail("admin@example.com");
            admin.setEnabled(true);

            userRepository.save(admin);
            System.out.println("Created default admin user: admin/admin123");
        } else {
            // Check existing user's password
            User existingAdmin = userRepository.findByUsername("admin").orElse(null);
            if (existingAdmin != null) {
                System.out.println("==========================================");
                System.out.println("Existing admin user found");
                System.out.println("Username: " + existingAdmin.getUsername());
                System.out.println("Stored password hash: " + existingAdmin.getPassword());
                System.out.println("==========================================");
            }
        }

        // Initialize sample OAuth client
        if (clientRepository.count() == 0) {
            Client client = new Client();
            client.setId(UUID.randomUUID().toString());
            client.setClientId("oidc-client");
            client.setClientSecret("{noop}secret"); // No encoding for testing

            client.setClientAuthenticationMethods(
                    Set.of(
                            ClientAuthenticationMethod.NONE.getValue()

                    )
            );

            client.setAuthorizationGrantTypes(
                    Set.of(
                            AuthorizationGrantType.AUTHORIZATION_CODE.getValue(),
                            AuthorizationGrantType.REFRESH_TOKEN.getValue(),
                            AuthorizationGrantType.PASSWORD.getValue()  // Add password grant
                    )
            );

            client.setRedirectUris(
                    Set.of(
                            "http://localhost:8080/login/oauth2/code/oidc-client",
                            "https://oauth.pstmn.io/v1/callback"
                    )
            );

            client.setScopes(
                    Set.of("openid", "profile", "read", "write")
            );

            client.setRequireProofKey(true);

            clientRepository.save(client);
            System.out.println("Created sample OAuth client");
        }
    }
}