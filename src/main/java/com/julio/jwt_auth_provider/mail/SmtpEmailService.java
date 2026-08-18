package com.julio.jwt_auth_provider.mail;

import com.julio.jwt_auth_provider.auth.password.PasswordResetProperties;
import com.julio.jwt_auth_provider.user.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriComponentsBuilder;

@Service
public class SmtpEmailService implements EmailService {

	private final JavaMailSender mailSender;
	private final PasswordResetProperties passwordResetProperties;
	private final String from;

	public SmtpEmailService(
			JavaMailSender mailSender,
			PasswordResetProperties passwordResetProperties,
			@Value("${app.mail.from}") String from
	) {
		this.mailSender = mailSender;
		this.passwordResetProperties = passwordResetProperties;
		this.from = from;
	}

	@Override
	public void sendPasswordReset(User user, String token) {
		String resetUrl = UriComponentsBuilder.fromUriString(passwordResetProperties.getUrl())
				.queryParam("token", token)
				.build()
				.toUriString();

		SimpleMailMessage message = new SimpleMailMessage();
		message.setFrom(from);
		message.setTo(user.getEmail());
		message.setSubject("Password reset request");
		message.setText("""
				Hello %s,

				Use the link below to reset your password:
				%s

				This link expires soon. If you did not request it, ignore this email.
				""".formatted(user.getName(), resetUrl));

		mailSender.send(message);
	}
}
