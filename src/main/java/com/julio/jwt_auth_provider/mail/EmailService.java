package com.julio.jwt_auth_provider.mail;

import com.julio.jwt_auth_provider.user.User;

public interface EmailService {

	void sendPasswordReset(User user, String token);
}
