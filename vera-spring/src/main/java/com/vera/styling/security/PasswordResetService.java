package com.vera.styling.security;

import com.vera.styling.persistence.AppUserEntity;
import com.vera.styling.persistence.AppUserRepository;
import com.vera.styling.persistence.PasswordResetTokenEntity;
import com.vera.styling.persistence.PasswordResetTokenRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Locale;
import java.util.Optional;

/**
 * Password reset by emailed one-time link. The link carries a random 256-bit token; the database keeps only its
 * SHA-256 hash. A link works once, for {@link #TOKEN_TTL}, and asking again replaces the previous link.
 *
 * <p>Mail goes out through Spring Boot's {@link JavaMailSender}, which exists once {@code spring.mail.host} is set.
 * Without it (local development) the link is written to the log instead.
 */
@Service
public class PasswordResetService {

    static final Duration TOKEN_TTL = Duration.ofMinutes(30);
    /** One link per account per minute, so the form cannot be used to flood someone's inbox. */
    private static final Duration RESEND_INTERVAL = Duration.ofMinutes(1);
    private static final Logger log = LoggerFactory.getLogger(PasswordResetService.class);

    private final AppUserRepository users;
    private final PasswordResetTokenRepository tokens;
    private final PasswordEncoder passwordEncoder;
    private final ObjectProvider<JavaMailSender> mailSender;
    private final MessageSource messages;
    private final String mailFrom;
    private final SecureRandom random = new SecureRandom();

    public PasswordResetService(AppUserRepository users,
                                PasswordResetTokenRepository tokens,
                                PasswordEncoder passwordEncoder,
                                ObjectProvider<JavaMailSender> mailSender,
                                MessageSource messages,
                                @Value("${vera.mail.from:no-reply@vera.local}") String mailFrom) {
        this.users = users;
        this.tokens = tokens;
        this.passwordEncoder = passwordEncoder;
        this.mailSender = mailSender;
        this.messages = messages;
        this.mailFrom = mailFrom;
    }

    /**
     * Sends a reset link if the email belongs to an account. Callers show the same answer either way, so the form
     * does not reveal which emails are registered.
     *
     * @param resetUrlBase the reset page's absolute URL, to which {@code ?token=...} is appended
     * @return the token that was issued, for tests; empty if none was (unknown email, or asked too recently)
     */
    @Transactional
    public Optional<String> requestReset(String email, String resetUrlBase, Locale locale) {
        Optional<AppUserEntity> found = users.findByEmail(AccountService.normalizeEmail(email));
        if (found.isEmpty()) {
            return Optional.empty();
        }
        AppUserEntity user = found.get();
        Instant now = Instant.now();
        if (tokens.existsByUserIdAndCreatedAtAfter(user.getId(), now.minus(RESEND_INTERVAL))) {
            return Optional.empty();
        }
        tokens.retireOpenTokens(user.getId(), now);
        String token = newToken();
        tokens.save(new PasswordResetTokenEntity(user.getId(), hash(token), now, now.plus(TOKEN_TTL)));
        send(user, resetUrlBase + "?token=" + token, locale);
        return Optional.of(token);
    }

    /** Whether the link is still good (exists, unused, not expired); the reset page checks this before showing the form. */
    @Transactional(readOnly = true)
    public boolean isValid(String token) {
        return usable(token).isPresent();
    }

    /**
     * Sets the new password (already validated) and closes this and every other open link of the account.
     *
     * @return false if the link is unknown, used or expired
     */
    @Transactional
    public boolean resetPassword(String token, String newPassword) {
        Optional<PasswordResetTokenEntity> found = usable(token);
        if (found.isEmpty()) {
            return false;
        }
        Instant now = Instant.now();
        PasswordResetTokenEntity link = found.get();
        AppUserEntity user = users.findById(link.getUserId()).orElse(null);
        if (user == null) {
            return false;
        }
        user.changePassword(passwordEncoder.encode(newPassword));
        tokens.retireOpenTokens(user.getId(), now);
        return true;
    }

    private Optional<PasswordResetTokenEntity> usable(String token) {
        if (token == null || token.isBlank() || token.length() > 100) {
            return Optional.empty();
        }
        Instant now = Instant.now();
        return tokens.findByTokenHash(hash(token.strip())).filter(t -> t.isUsable(now));
    }

    private void send(AppUserEntity user, String link, Locale locale) {
        String minutes = String.valueOf(TOKEN_TTL.toMinutes());
        String subject = messages.getMessage("reset.mail.subject", null, locale);
        String body = messages.getMessage("reset.mail.body", new Object[]{user.getDisplayName(), link, minutes}, locale);
        JavaMailSender sender = mailSender.getIfAvailable();
        if (sender == null) {
            log.warn("No mail server configured (spring.mail.host); password reset link for {}: {}", user.getEmail(), link);
            return;
        }
        var message = new SimpleMailMessage();
        message.setFrom(mailFrom);
        message.setTo(user.getEmail());
        message.setSubject(subject);
        message.setText(body);
        try {
            sender.send(message);
        } catch (MailException e) {
            // Same answer to the visitor either way; the operator sees why the mail did not go out
            log.error("Could not send password reset mail to {}", user.getEmail(), e);
        }
    }

    private String newToken() {
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    static String hash(String token) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }
}
