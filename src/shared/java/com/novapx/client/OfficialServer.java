package com.novapx.client;

import java.util.Locale;

/** Cosmetic local hint from the launcher. Never an authentication or permission check. */
public final class OfficialServer {
    private OfficialServer() {}

    static String normalize(String value) {
        if (value == null || value.length() > 260) return "";
        String address = value.trim().toLowerCase(Locale.ROOT);
        if (!address.matches("[a-z0-9.-]+(:[0-9]{1,5})?")) return "";
        if (address.endsWith(":25565")) address = address.substring(0, address.length() - 6);
        return address;
    }

    public static boolean matches(String address) {
        String expected = normalize(System.getProperty("novapx.officialServer", ""));
        return !expected.isEmpty() && expected.equals(normalize(address));
    }
}
