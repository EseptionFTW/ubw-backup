package net.eseption.unlimited_blade_works.data.arena;

public enum UBWType {
    ARCHER("archer_hill"),
    SHIROU("shirou_hill"),
    OATH_UNDER_SNOW("snow_hill");

    public final String structure;

    UBWType(String structure) {
        this.structure = structure;
    }
}
