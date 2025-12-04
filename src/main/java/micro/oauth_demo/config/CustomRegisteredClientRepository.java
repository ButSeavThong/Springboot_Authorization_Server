package micro.oauth_demo.config;

import lombok.RequiredArgsConstructor;
import micro.oauth_demo.entity.Client;
import micro.oauth_demo.repository.ClientRepository;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Primary;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.settings.ClientSettings;
import org.springframework.security.oauth2.server.authorization.settings.TokenSettings;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.time.Duration;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Component
@Qualifier("customRegisteredClientRepository")
@Primary  // Add this annotation
@RequiredArgsConstructor
public class CustomRegisteredClientRepository implements RegisteredClientRepository {

    private final ClientRepository clientRepository;

    @Override
    public void save(RegisteredClient registeredClient) {
        // Convert RegisteredClient to Client entity and save
        Client client = convertToClient(registeredClient);
        clientRepository.save(client);
    }

    @Override
    public RegisteredClient findById(String id) {
        return clientRepository.findById(id)
                .map(this::convertToRegisteredClient)
                .orElse(null);
    }

    @Override
    public RegisteredClient findByClientId(String clientId) {
        return clientRepository.findByClientId(clientId)
                .map(this::convertToRegisteredClient)
                .orElse(null);
    }

    private RegisteredClient convertToRegisteredClient(Client client) {
        if (client == null) {
            return null;
        }

        // Create RegisteredClient builder
        RegisteredClient.Builder builder = RegisteredClient.withId(client.getId())
                .clientId(client.getClientId())
                .clientSecret(client.getClientSecret())
                .clientSettings(ClientSettings.builder()
                        .requireProofKey(client.isRequireProofKey())
                        .requireAuthorizationConsent(true)
                        .build())
                .tokenSettings(TokenSettings.builder()
                        .accessTokenTimeToLive(Duration.ofHours(1))
                        .refreshTokenTimeToLive(Duration.ofDays(1))
                        .reuseRefreshTokens(false)
                        .build());

        // Add client authentication methods
        if (client.getClientAuthenticationMethods() != null) {
            Set<ClientAuthenticationMethod> authMethods = new HashSet<>();
            for (String method : client.getClientAuthenticationMethods()) {
                if (StringUtils.hasText(method)) {
                    authMethods.add(new ClientAuthenticationMethod(method));
                }
            }
            builder.clientAuthenticationMethods(methods -> methods.addAll(authMethods));
        }

        // Add authorization grant types
        if (client.getAuthorizationGrantTypes() != null) {
            Set<AuthorizationGrantType> grantTypes = new HashSet<>();
            for (String grantType : client.getAuthorizationGrantTypes()) {
                if (StringUtils.hasText(grantType)) {
                    grantTypes.add(new AuthorizationGrantType(grantType));
                }
            }
            builder.authorizationGrantTypes(types -> types.addAll(grantTypes));
        }

        // Add redirect URIs
        if (client.getRedirectUris() != null) {
            builder.redirectUris(uris -> {
                for (String uri : client.getRedirectUris()) {
                    if (StringUtils.hasText(uri)) {
                        uris.add(uri);
                    }
                }
            });
        }

        // Add scopes
        if (client.getScopes() != null) {
            builder.scopes(scopes -> {
                for (String scope : client.getScopes()) {
                    if (StringUtils.hasText(scope)) {
                        scopes.add(scope);
                    }
                }
            });
        }

        return builder.build();
    }

    private Client convertToClient(RegisteredClient registeredClient) {
        if (registeredClient == null) {
            return null;
        }

        Client client = new Client();
        client.setId(registeredClient.getId() != null ? registeredClient.getId() : UUID.randomUUID().toString());
        client.setClientId(registeredClient.getClientId());
        client.setClientSecret(registeredClient.getClientSecret());

        // Convert client authentication methods
        Set<String> authMethods = new HashSet<>();
        for (ClientAuthenticationMethod method : registeredClient.getClientAuthenticationMethods()) {
            authMethods.add(method.getValue());
        }
        client.setClientAuthenticationMethods(authMethods);

        // Convert authorization grant types
        Set<String> grantTypes = new HashSet<>();
        for (AuthorizationGrantType grantType : registeredClient.getAuthorizationGrantTypes()) {
            grantTypes.add(grantType.getValue());
        }
        client.setAuthorizationGrantTypes(grantTypes);

        // Set redirect URIs
        client.setRedirectUris(registeredClient.getRedirectUris());

        // Set scopes
        client.setScopes(registeredClient.getScopes());

        // Set require proof key
        client.setRequireProofKey(registeredClient.getClientSettings().isRequireProofKey());

        return client;
    }
}