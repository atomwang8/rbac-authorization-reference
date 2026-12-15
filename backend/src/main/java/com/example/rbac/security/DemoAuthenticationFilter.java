package com.example.rbac.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.annotation.Profile;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * DEMO ONLY. Stands in for the SAML login: the frontend sends
 * X-Demo-User, and this filter builds the principal exactly the way the
 * SAML path does — groups attribute through SamlAttributeRoleMapper
 * Never enable the demo profile outside a learning environment:
 * anyone can claim to be anyone by setting a header
 *
 * @author AtomWang
 * @date 2026/12/15
 */
@Component
@Profile("demo")
public class DemoAuthenticationFilter extends OncePerRequestFilter {

    private final DemoUserDirectory directory;
    private final SamlAttributeRoleMapper mapper;

    public DemoAuthenticationFilter(DemoUserDirectory directory,
                                    SamlAttributeRoleMapper mapper) {
        this.directory = directory;
        this.mapper = mapper;
    }


    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        String userId = request.getHeader("X-Demo-User");
        if (StringUtils.isNotBlank(userId)) {
            directory.find(userId).ifPresent(user -> {
                AppPrincipal principal = mapper.toPrincipal(user.userId(), user.branch(),
                        Map.of("groups", user.groups()));
                List<SimpleGrantedAuthority> authorities = new ArrayList<>();
                principal.roles().forEach(r ->
                        authorities.add(new SimpleGrantedAuthority("ROLE_" + r.name())));
                principal.permissions().forEach(p ->
                        authorities.add(new SimpleGrantedAuthority("PERM_" + p.name())));
                var authentication = new UsernamePasswordAuthenticationToken(
                        principal, null, authorities);
                SecurityContextHolder.getContext().setAuthentication(authentication);
            });
        }
        chain.doFilter(request, response);
    }

}
