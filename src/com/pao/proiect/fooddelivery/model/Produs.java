package com.pao.proiect.fooddelivery.model;

import java.util.Objects;

public abstract class Produs implements Comparable<Produs> {
    protected int id;
    protected String nume;
    protected double pret;
    protected boolean disponibil;

    protected Produs(int id, String nume, double pret) {
        if (id <= 0) {
            throw new IllegalArgumentException("Id-ul produsului trebuie sa fie pozitiv");
        }
        this.id = id;
        setNume(nume);
        setPret(pret);
        this.disponibil = true;
    }

    public abstract String getCategorie();

    public int getId() {
        return id;
    }

    public String getNume() {
        return nume;
    }

    public void setNume(String nume) {
        if (nume == null || nume.trim().isEmpty()) {
            throw new IllegalArgumentException("Numele produsului este obligatoriu");
        }
        this.nume = nume.trim();
    }

    public double getPret() {
        return pret;
    }

    public void setPret(double pret) {
        if (pret <= 0) {
            throw new IllegalArgumentException("Pretul trebuie sa fie pozitiv");
        }
        this.pret = pret;
    }

    public boolean isDisponibil() {
        return disponibil;
    }

    public void setDisponibil(boolean disponibil) {
        this.disponibil = disponibil;
    }

    @Override
    public int compareTo(Produs produs) {
        int rezultat = this.nume.compareToIgnoreCase(produs.nume);
        if (rezultat != 0) {
            return rezultat;
        }
        return Integer.compare(this.id, produs.id);
    }

    @Override
    public String toString() {
        String status = disponibil ? "disponibil" : "indisponibil";
        return "#" + id + " " + nume + " - " + String.format("%.2f", pret) + " lei, " + getCategorie() + ", " + status;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Produs)) {
            return false;
        }
        Produs produs = (Produs) o;
        return id == produs.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
