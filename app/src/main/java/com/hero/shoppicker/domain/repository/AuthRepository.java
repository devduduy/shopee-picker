package com.hero.shoppicker.domain.repository;

import com.hero.shoppicker.domain.model.Result;
import com.hero.shoppicker.domain.model.UserSession;

/**
 * Authentication and active store personnel session contract.
 */
public interface AuthRepository {
    Result<UserSession> login(String storeCode, String username, String password);

    UserSession getCurrentSession();

    void logout();
}
