package com.example.rbac.security;

import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.convert.converter.Converter;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.saml2.provider.service.authentication.OpenSaml5AuthenticationProvider;
import org.springframework.security.saml2.provider.service.authentication.Saml2AuthenticatedPrincipal;
import org.springframework.security.saml2.provider.service.authentication.Saml2Authentication;
import org.springframework.security.saml2.provider.service.registration.InMemoryRelyingPartyRegistrationRepository;
import org.springframework.security.saml2.provider.service.registration.RelyingPartyRegistration;
import org.springframework.security.saml2.provider.service.registration.RelyingPartyRegistrationRepository;
import org.springframework.security.saml2.provider.service.registration.RelyingPartyRegistrations;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Real SAML profile. Activate with --spring.profiles.active=saml and
 * point rbac.saml.metadata-uri at your IdP (see docs/saml-integration.md
 * for the Keycloak walkthrough)
 *
 * The one piece that matters for authorization: the response
 * authentication converter takes the validated assertion's attributes,
 * runs the groups through the same SamlAttributeRoleMapper the demo
 * profile uses, and produces the same AppPrincipal. Everything
 * downstream — @PreAuthorize, contextual rules, audit — is identical
 * in both profiles
 *
 * @author AtomWang
 * @date 2026/12/15
 */
@Configuration
@Profile("saml")
@EnableMethodSecurity
@EnableConfigurationProperties(RbacProperties.class)
public class SamlSecurityConfig {

    @Bean
    RelyingPartyRegistrationRepository relyingPartyRegistrations(
            @Value("${rbac.saml.metadata-uri}") String metadataUri,
            @Value("${rbac.saml.entity-id:rbac-authorization-reference}") String entityId) {
        RelyingPartyRegistration registration = RelyingPartyRegistrations
                .fromMetadataLocation(metadataUri)
                .registrationId("idp")
                .entityId(entityId)
                .assertionConsumerServiceLocation("{baseUrl}/login/saml2/sso/{registrationId}")
                .build();
        return new InMemoryRelyingPartyRegistrationRepository(registration);
    }


    @Bean
    SecurityFilterChain samlFilterChain(HttpSecurity http,
                                        SamlAttributeRoleMapper mapper) throws Exception {
        OpenSaml5AuthenticationProvider provider = new OpenSaml5AuthenticationProvider();
        provider.setResponseAuthenticationConverter(this.assertionToPrincipal(mapper));

        http
                // Demo-grade: a production deployment keeps CSRF protection
                // and has the frontend send the token
                .csrf(csrf -> csrf.disable())
                .exceptionHandling(ex -> ex.defaultAuthenticationEntryPointFor(
                        new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED),
                        request -> request.getRequestURI().startsWith("/api/")))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/", "/index.html", "/assets/**",
                                "/favicon.ico").permitAll()
                        .anyRequest().authenticated())
                .saml2Login(saml -> saml
                        .authenticationManager(new ProviderManager(provider)));
        return http.build();
    }


    private Converter<OpenSaml5AuthenticationProvider.ResponseToken,
            AbstractAuthenticationToken> assertionToPrincipal(SamlAttributeRoleMapper mapper) {
        var delegate = OpenSaml5AuthenticationProvider
                .createDefaultResponseAuthenticationConverter();
        return token -> {
            Saml2Authentication authentication = delegate.convert(token);
            Saml2AuthenticatedPrincipal assertion =
                    (Saml2AuthenticatedPrincipal) authentication.getPrincipal();
            Map<String, List<String>> attributes = assertion.getAttributes().entrySet()
                    .stream().collect(Collectors.toMap(Map.Entry::getKey,
                            e -> e.getValue().stream().map(String::valueOf).toList()));
            List<String> branchValues = attributes.get("branch");
            String branch = CollectionUtils.isEmpty(branchValues) ? null : branchValues.getFirst();
            AppPrincipal principal = mapper.toPrincipal(assertion.getName(), branch, attributes);
            List<SimpleGrantedAuthority> authorities = new ArrayList<>();
            principal.roles().forEach(r ->
                    authorities.add(new SimpleGrantedAuthority("ROLE_" + r.name())));
            principal.permissions().forEach(p ->
                    authorities.add(new SimpleGrantedAuthority("PERM_" + p.name())));
            return new Saml2Authentication(principal,
                    authentication.getSaml2Response(), authorities);
        };
    }

}
