package com.cegepmv.game.player.domain;

import java.util.Locale;
import java.util.regex.Pattern;

public record EmailAddress(String value) {
    private static final Pattern LOCAL_PART = Pattern.compile("[A-Za-z0-9.!#$%&'*+/=?^_`{|}~-]+");
    private static final String DOMAIN_LABEL = "[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?";
    private static final Pattern DOMAIN = Pattern.compile("(?:" + DOMAIN_LABEL + "\\.)+" + DOMAIN_LABEL);

    public EmailAddress {
        if (!isValid(value)) {
            throw new IllegalArgumentException("Le courriel est invalide.");
        }
    }

    public String normalized() {
        return value.toLowerCase(Locale.ROOT);
    }

    private static boolean isValid(String email) {
        if (email == null || email.length() > 254) {
            return false;
        }
        int separator = email.indexOf('@');
        if (separator < 1 || separator > 64 || separator != email.lastIndexOf('@')) {
            return false;
        }
        String local = email.substring(0, separator);
        String domain = email.substring(separator + 1);
        return LOCAL_PART.matcher(local).matches() && !local.startsWith(".") && !local.endsWith(".")
                && !local.contains("..") && DOMAIN.matcher(domain).matches();
    }
}
