package com.pao.proiect.fooddelivery.model;

import java.util.Objects;

public class Livrator extends Angajat {
    private boolean disponibil;
    private double rating;

    public Livrator(int id, String nume, String telefon, Adresa adresa, double salariu, double rating) {
        super(id, nume, telefon, adresa, salariu);
        this.disponibil = true;
        setRating(rating);
    }

    @Override
    public String getRol() {
        return "Livrator";
    }

    public boolean isDisponibil() {
        return disponibil;
    }

    public void setDisponibil(boolean disponibil) {
        this.disponibil = disponibil;
    }

    public double getRating() {
        return rating;
    }

    public void setRating(double rating) {
        if (rating < 0 || rating > 5) {
            throw new IllegalArgumentException("Rating-ul trebuie sa fie intre 0 si 5");
        }
        this.rating = rating;
    }

    @Override
    public String toString() {
        String status = disponibil ? "disponibil" : "ocupat";
        return "Livrator #" + id + " - " + nume + ", rating " + String.format("%.1f", rating) + ", " + status;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Livrator)) {
            return false;
        }
        Livrator livrator = (Livrator) o;
        return id == livrator.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
