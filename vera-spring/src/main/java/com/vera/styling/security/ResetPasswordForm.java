package com.vera.styling.security;

/** Fields of the "choose a new password" form; the token comes from the emailed link. */
public class ResetPasswordForm {

    private String token = "";
    private String password = "";
    private String passwordConfirm = "";

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token == null ? "" : token; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password == null ? "" : password; }
    public String getPasswordConfirm() { return passwordConfirm; }
    public void setPasswordConfirm(String passwordConfirm) { this.passwordConfirm = passwordConfirm == null ? "" : passwordConfirm; }
}
