package micro.oauth_demo.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import micro.oauth_demo.converter.StringSetConverter;

import java.util.Set;

@Entity
@Table(name = "clients")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Client {

    @Id
    private String id;

    @Column(nullable = false, unique = true)
    private String clientId;

    private String clientSecret;

    @Convert(converter = StringSetConverter.class)
    @Column(length = 1000)
    private Set<String> clientAuthenticationMethods;

    @Convert(converter = StringSetConverter.class)
    @Column(length = 1000)
    private Set<String> authorizationGrantTypes;

    @Convert(converter = StringSetConverter.class)
    @Column(length = 2000)
    private Set<String> redirectUris;

    @Convert(converter = StringSetConverter.class)
    @Column(length = 1000)
    private Set<String> scopes;

    private boolean requireProofKey = false;
}