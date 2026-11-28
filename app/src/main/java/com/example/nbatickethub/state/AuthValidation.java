package com.example.nbatickethub.state;

/** UI-independent checks. Password contents are never trimmed, logged or persisted. */
public final class AuthValidation {
    private AuthValidation() { }
    public static boolean validName(String value) { return value != null && !value.trim().isEmpty() && value.trim().length() <= 50; }
    public static boolean validEmail(String value) {
        if (value == null) return false;
        String email = value.trim();
        return email.length() <= 254 && email.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+");
    }
    public static boolean validPassword(String value, boolean signingUp) { return value != null && value.length() >= (signingUp ? 6 : 1); }
}
