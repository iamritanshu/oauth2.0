package com.amritanshu.auth.service;

import com.amritanshu.auth.domain.ClientStatus;
import com.amritanshu.auth.domain.GrantType;
import com.amritanshu.auth.domain.OAuthClient;
import com.amritanshu.auth.exception.BadClientCredentialsException;
import com.amritanshu.auth.exception.InvalidGrantException;
import com.amritanshu.auth.exception.ResourceConflictException;
import com.amritanshu.auth.repository.OAuthClientRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class ClientServiceImpl implements ClientService {

    private static final Logger log = LoggerFactory.getLogger(ClientServiceImpl.class);

    private final OAuthClientRepository clientRepository;
    private final ClientSecretHasher clientSecretHasher;

    public ClientServiceImpl(OAuthClientRepository clientRepository, ClientSecretHasher clientSecretHasher) {
        this.clientRepository = clientRepository;
        this.clientSecretHasher = clientSecretHasher;
    }

    @Override
    public OAuthClient authenticate(String clientId, String clientSecret, GrantType grantType) {

        long start = System.nanoTime();

        OAuthClient client = clientRepository.findByClientId(clientId).orElseThrow(BadClientCredentialsException::new);

        validateClientSecret(clientSecret, client);

        validateGrantType(client, grantType);

        validateStatus(client);

        long durationMs = (System.nanoTime() - start) / 1_000_000;

        if (durationMs > 50) {
            log.warn("Client authentication slow: {} ms for clientId={}", durationMs, clientId);
        }

        return client;
    }

    @Override
    public OAuthClient create(OAuthClient client, String rawSecret) {

        if (clientRepository.existsByClientId(client.getClientId())) {
            throw new ResourceConflictException("Client already exists");
        }

        long now = nowEpoch();

        client.setClientSecretHash(clientSecretHasher.hash(rawSecret));

        client.setStatus(ClientStatus.ACTIVE);

        client.setCreatedAt(now);

        client.setUpdatedAt(now);

        return clientRepository.save(client);
    }

    private void validateClientSecret(String rawSecret, OAuthClient client) {

        boolean valid = clientSecretHasher.matches(rawSecret, client.getClientSecretHash());

        if (!valid) {
            throw new BadClientCredentialsException();
        }
    }

    private void validateGrantType(OAuthClient client, GrantType grantType) {

        if (!client.getAllowedGrantTypes().contains(grantType)) {

            throw new InvalidGrantException("Client is not allowed to use grant type: " + grantType.value());
        }
    }

    private void validateStatus(OAuthClient client) {

        long now = nowEpoch();

        if (client.getExpiresAt() != null && client.getExpiresAt() < now) {

            throw new InvalidGrantException("Client is expired");
        }

        if (client.getStatus() == ClientStatus.BLOCKED) {

            throw new InvalidGrantException("Client is blocked");
        }

        if (client.getStatus() == ClientStatus.SUSPENDED && client.getSuspendedUntil() != null && client.getSuspendedUntil() > now) {

            throw new InvalidGrantException("Client is suspended");
        }
    }

    private long nowEpoch() {
        return java.time.Instant.now().getEpochSecond();
    }
}
