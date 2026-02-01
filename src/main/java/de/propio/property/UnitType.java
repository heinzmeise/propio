package de.propio.property;

public enum UnitType {
    WOHNUNG("Wohnung"),
    GEBAUDE("Gebäude"),
    STELLPLATZ("Stellplatz");

    private final String displayName;

    UnitType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
