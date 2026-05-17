package com.amritanshu.auth.service;

import com.amritanshu.auth.domain.AppUser;

public interface UserService {

    AppUser authenticate(String username, String password);

    AppUser create(AppUser user, String rawPassword);
}
