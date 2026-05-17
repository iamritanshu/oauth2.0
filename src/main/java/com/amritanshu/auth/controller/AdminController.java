package com.amritanshu.auth.controller;

import com.amritanshu.auth.domain.AppUser;
import com.amritanshu.auth.domain.OAuthClient;
import com.amritanshu.auth.dto.ClientResponse;
import com.amritanshu.auth.dto.CreateClientRequest;
import com.amritanshu.auth.dto.CreateUserRequest;
import com.amritanshu.auth.dto.UserResponse;
import com.amritanshu.auth.service.ClientService;
import com.amritanshu.auth.service.ClientCredentialGenerator;
import com.amritanshu.auth.service.UserService;
import jakarta.validation.Valid;

import java.util.HashSet;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final UserService userService;
    private final ClientService clientService;
    private final ClientCredentialGenerator clientCredentialGenerator;

    public AdminController(UserService userService,
                           ClientService clientService,
                           ClientCredentialGenerator clientCredentialGenerator) {
        this.userService = userService;
        this.clientService = clientService;
        this.clientCredentialGenerator = clientCredentialGenerator;
    }

    @PostMapping("/users")
    public ResponseEntity<UserResponse> createUser(@Valid @RequestBody CreateUserRequest request) {
        AppUser user = new AppUser();
        user.setUsername(request.username().toLowerCase());
        user.setEmail(request.email().toLowerCase());
        user.setDisplayName(request.displayName());
        user.setRoles(request.roles() == null ? new HashSet<>() : new HashSet<>(request.roles()));

        AppUser saved = userService.create(user, request.password());
        return ResponseEntity.status(HttpStatus.CREATED).body(new UserResponse(saved.getId(), saved.getUsername(), saved.getEmail(), saved.getDisplayName(), saved.getStatus(), saved.getRoles()));
    }

    @PostMapping("/clients")
    public ResponseEntity<ClientResponse> createClient(@Valid @RequestBody CreateClientRequest request) {
        String clientId = clientCredentialGenerator.generateClientId();
        String clientSecret = clientCredentialGenerator.generateClientSecret();

        OAuthClient client = new OAuthClient();
        client.setClientId(clientId);
        client.setApplicationName(request.applicationName());
        client.setAllowedGrantTypes(new HashSet<>(request.allowedGrantTypes()));
        client.setScopes(new HashSet<>(request.scopes()));
        client.setAccessTokenTtlSeconds(request.accessTokenTtlSeconds());
        client.setRefreshTokenTtlSeconds(request.refreshTokenTtlSeconds());

        OAuthClient saved = clientService.create(client, clientSecret);
        return ResponseEntity.status(HttpStatus.CREATED).body(new ClientResponse(saved.getId(), saved.getClientId(), clientSecret, saved.getApplicationName(), saved.getStatus(), saved.getAllowedGrantTypes(), saved.getScopes()));
    }
}
