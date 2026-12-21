package com.github.not.n0w.islab3.service;

import com.github.not.n0w.islab3.model.user.UserEntity;

public interface UserService {
    UserEntity addUser(String username, String password);
    UserEntity getUserByUsername(String username);
    UserEntity findOrCreateYandexUser(String yandexId, String login);
}
