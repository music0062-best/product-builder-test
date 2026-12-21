package com.vera.styling.security;

import com.vera.styling.persistence.AppUserEntity;
import com.vera.styling.persistence.AppUserRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.Errors;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/** Registers accounts and loads them for login. Emails are compared lowercase and trimmed. */
@Service
public class AccountService implements UserDetailsService {

    static final int MIN_PASSWORD_LENGTH = 8;
    /** BCrypt ignores input past 72 bytes; reject longer passwords instead of silently truncating them. */
    static final int MAX_PASSWORD_BYTES = 72;
    static final int MAX_NAME_LENGTH = 30;
    private static final int MAX_EMAIL_LENGTH = 255;
    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private final AppUserRepository users;
    private final PasswordEncoder passwordEncoder;

    public AccountService(AppUserRepository users, PasswordEncoder passwordEncoder) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
    }

    public static String normalizeEmail(String email) {
        return email == null ? "" : email.strip().toLowerCase(Locale.ROOT);
    }

    /** Records field errors (message codes {@code signup.error.*}) on {@code errors}. */
    @Transactional(readOnly = true)
    public void validate(SignupForm form, Errors errors) {
        String email = normalizeEmail(form.getEmail());
        if (email.isEmpty() || email.length() > MAX_EMAIL_LENGTH || !EMAIL.matcher(email).matches()) {
            errors.rejectValue("email", "signup.error.email");
        } else if (users.existsByEmail(email)) {
            errors.rejectValue("email", "signup.error.emailTaken");
        }
        String name = form.getDisplayName().strip();
        if (name.isEmpty() || name.length() > MAX_NAME_LENGTH) {
            errors.rejectValue("displayName", "signup.error.displayName");
        }
        validateNewPassword(form.getPassword(), form.getPasswordConfirm(), errors);
    }

    /** Password rules shared by signup and password reset (fields {@code password}, {@code passwordConfirm}). */
    public static void validateNewPassword(String password, String confirm, Errors errors) {
        if (password.length() < MIN_PASSWORD_LENGTH
                || password.getBytes(StandardCharsets.UTF_8).length > MAX_PASSWORD_BYTES) {
            errors.rejectValue("password", "signup.error.password");
        }
        if (!password.equals(confirm)) {
            errors.rejectValue("passwordConfirm", "signup.error.passwordConfirm");
        }
    }

    /**
     * "Find my ID": the emails of accounts registered under this exact name, masked (e.g. {@code de**@example.com})
     * so the page only jogs the owner's memory without handing out other people's addresses. At most 5.
     */
    @Transactional(readOnly = true)
    public List<String> maskedEmailsFor(String displayName) {
        String name = displayName == null ? "" : displayName.strip();
        if (name.isEmpty() || name.length() > MAX_NAME_LENGTH) {
            return List.of();
        }
        return users.findTop5ByDisplayNameOrderByCreatedAtAsc(name).stream()
                .map(u -> maskEmail(u.getEmail()))
                .toList();
    }

    /** Keeps the first two characters of the local part (one if it is that short) and the domain. */
    static String maskEmail(String email) {
        int at = email.indexOf('@');
        if (at <= 0) {
            return "***";
        }
        String local = email.substring(0, at);
        int keep = local.length() <= 2 ? 1 : 2;
        return local.substring(0, keep) + "*".repeat(Math.max(2, local.length() - keep)) + email.substring(at);
    }

    /**
     * Creates the account for a form that passed {@link #validate}.
     *
     * @throws EmailTakenException if the email was registered in the meantime
     */
    @Transactional
    public VeraUserDetails register(SignupForm form) {
        var user = new AppUserEntity(
                normalizeEmail(form.getEmail()),
                passwordEncoder.encode(form.getPassword()),
                form.getDisplayName().strip(),
                Instant.now());
        try {
            return new VeraUserDetails(users.saveAndFlush(user));
        } catch (DataIntegrityViolationException e) {
            throw new EmailTakenException();
        }
    }

    @Override
    @Transactional(readOnly = true)
    public VeraUserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        return users.findByEmail(normalizeEmail(email))
                .map(VeraUserDetails::new)
                .orElseThrow(() -> new UsernameNotFoundException("No account for that email"));
    }

    /** Another signup took the email between validation and insert. */
    public static class EmailTakenException extends RuntimeException {
        public EmailTakenException() {
            super("Email already registered");
        }
    }
}
