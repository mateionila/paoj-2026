package com.pao.proiect.fooddelivery.model;

import java.util.Objects;

public abstract class Persoana {
    protected int id;
    protected String nume;
    protected String telefon;
    protected Adresa adresa;

    protected Persoana(int id, String nume, String telefon, Adresa adresa) {
        if (id <= 0) {
            throw new IllegalArgumentException("Id-ul trebuie sa fie pozitiv");
        }
        this.id = id;
        this.nume = valideazaText(nume, "nume");
        this.telefon = valideazaText(telefon, "telefon");
        this.adresa = Objects.requireNonNull(adresa, "Adresa este obligatorie");
    }

    protected String valideazaText(String valoare, String camp) {
        if (valoare == null || valoare.trim().isEmpty()) {
            throw new IllegalArgumentException("Camp invalid: " + camp);
        }
        return valoare.trim();
    }

    public abstract String getRol();

    public int getId() {
        return id;
    }

    public String getNume() {
        return nume;
    }

    public void setNume(String nume) {
        this.nume = valideazaText(nume, "nume");
    }

    public String getTelefon() {
        return telefon;
    }

    public void setTelefon(String telefon) {
        this.telefon = valideazaText(telefon, "telefon");
    }

    public Adresa getAdresa() {
        return adresa;
    }

    public void setAdresa(Adresa adresa) {
        this.adresa = Objects.requireNonNull(adresa, "Adresa este obligatorie");
    }

    @Override
    public String toString() {
        return getRol() + " #" + id + " - " + nume + ", tel. " + telefon + ", " + adresa;
    }
}
