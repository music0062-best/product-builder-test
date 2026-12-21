package com.vera.styling.security;

/** Fields of the signup form; checked by {@link AccountService#validate}. */
public class SignupForm {

    private String email = "";
    private String displayName = "";
    private String password = "";
    private String passwordConfirm = "";

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email == null ? "" : email; }
    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName == null ? "" : displayName; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password == null ? "" : password; }
    public String getPasswordConfirm() { return passwordConfirm; }
    public void setPasswordConfirm(String passwordConfirm) { this.passwordConfirm = passwordConfirm == null ? "" : passwordConfirm; }
}
