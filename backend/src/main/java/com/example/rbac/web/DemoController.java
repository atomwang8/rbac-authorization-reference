package com.example.rbac.web;

import com.example.rbac.security.DemoUserDirectory;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Demo login accounts. Exists only in the demo profile. */
@RestController
@Profile("demo")
@RequestMapping("/api/demo")
public class DemoController {

    private final DemoUserDirectory directory;

    public DemoController(DemoUserDirectory directory) {
        this.directory = directory;
    }

    @GetMapping("/users")
    public List<DemoUserDirectory.DemoUser> users() {
        return directory.users();
    }
}
