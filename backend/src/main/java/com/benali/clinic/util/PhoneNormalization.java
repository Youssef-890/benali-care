package com.benali.clinic.util;

/** Normalisation des numéros pour comparaison et stockage cohérent. */
public final class PhoneNormalization {

    private PhoneNormalization() {}

    public static String normalize(String raw) {
        if (raw == null) {
            return "";
        }
        return raw.trim().replaceAll("[\\s.\\-]", "");
    }
}
