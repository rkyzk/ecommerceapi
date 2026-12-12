package com.restapi.ecommerce.auth.service;

import com.restapi.ecommerce.auth.entity.RefreshToken;
import com.restapi.ecommerce.auth.entity.User;

public interface RefreshTokenService {
	RefreshToken getRefreshToken(User user);
}
