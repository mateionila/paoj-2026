package com.pao.proiect.fooddelivery.model;

import java.util.Objects;

public final class Adresa {
    private final String oras;
    private final String strada;
    private final String numar;

    public Adresa(String oras, String strada, String numar) {
        this.oras = valideazaText(oras, "oras");
        this.strada = valideazaText(strada, "strada");
        this.numar = valideazaText(numar, "numar");
    }

    private String valideazaText(String valoare, String camp) {
        if (valoare == null || valoare.trim().isEmpty()) {
            throw new IllegalArgumentException("Camp invalid: " + camp);
        }
        return valoare.trim();
    }

    public String getOras() {
        return oras;
    }

    public String getStrada() {
        return strada;
    }

    public String getNumar() {
        return numar;
    }

    @Override
    public String toString() {
        return strada + " " + numar + ", " + oras;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Adresa)) {
            return false;
        }
        Adresa adresa = (Adresa) o;
        return Objects.equals(oras, adresa.oras)
                && Objects.equals(strada, adresa.strada)
                && Objects.equals(numar, adresa.numar);
    }

    @Override
    public int hashCode() {
        return Objects.hash(oras, strada, numar);
    }
}
