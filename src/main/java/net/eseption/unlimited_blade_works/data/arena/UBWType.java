package net.eseption.unlimited_blade_works.data.arena;

//can remove string casting for other casting?
public enum UBWType {
    ARCHER("archer_hill"),
    SHIROU("shirou_hill"),
    OATH_UNDER_SNOW("snow_hill");

    public final String structure;

    UBWType(String structure) {
        this.structure = structure;
    }
}
