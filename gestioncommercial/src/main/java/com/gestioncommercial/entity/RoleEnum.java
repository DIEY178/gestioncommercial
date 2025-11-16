package com.gestioncommercial.entity;

public enum RoleEnum {
    RESPONSABLE_STOCK("Responsable Stock"),
    BOUTIQUIER("Boutiquier");

    private final String displayName;

    RoleEnum(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static RoleEnum fromString(String role) {
        for (RoleEnum r : RoleEnum.values()) {
            if (r.name().equalsIgnoreCase(role)) {
                return r;
            }
        }
        throw new IllegalArgumentException("Rôle invalide : " + role);
    }
}
