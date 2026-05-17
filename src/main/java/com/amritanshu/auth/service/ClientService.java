package com.amritanshu.auth.service;

import com.amritanshu.auth.domain.GrantType;
import com.amritanshu.auth.domain.OAuthClient;

public interface ClientService {

    OAuthClient authenticate(String clientId, String clientSecret, GrantType grantType);

    OAuthClient create(OAuthClient client, String rawSecret);
}
