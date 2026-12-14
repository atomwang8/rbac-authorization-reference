package com.example.rbac.web;

import com.example.rbac.security.AppPrincipal;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Who am I and what may I do. The frontend builds its menus from this;
 * the backend re-checks every action regardless of what the UI showed.
 */
@RestController
@RequestMapping("/api/me")
public class MeController {

    public record MeView(String userId, String branch,
                         List<String> roles, List<String> permissions) {
    }

    @GetMapping
    public MeView me(@AuthenticationPrincipal AppPrincipal principal) {
        return new MeView(principal.userId(), principal.branch(),
                principal.roles().stream().map(Enum::name).sorted().toList(),
                principal.permissions().stream().map(Enum::name).sorted().toList());
    }
}
