package com.pao.proiect.fooddelivery.model;

import com.pao.proiect.fooddelivery.model.enums.TipBucatarie;

import java.util.Objects;

public class Restaurant implements Comparable<Restaurant> {
    private int id;
    private String nume;
    private TipBucatarie tipBucatarie;
    private Adresa adresa;
    private Meniu meniu;
    private double rating;

    public Restaurant(int id, String nume, TipBucatarie tipBucatarie, Adresa adresa, double rating) {
        if (id <= 0) {
            throw new IllegalArgumentException("Id-ul restaurantului trebuie sa fie pozitiv");
        }
        this.id = id;
        setNume(nume);
        this.tipBucatarie = Objects.requireNonNull(tipBucatarie, "Tipul de bucatarie este obligatoriu");
        this.adresa = Objects.requireNonNull(adresa, "Adresa este obligatorie");
        setRating(rating);
        this.meniu = new Meniu(id, id);
    }

    public int getId() {
        return id;
    }

    public String getNume() {
        return nume;
    }

    public void setNume(String nume) {
        if (nume == null || nume.trim().isEmpty()) {
            throw new IllegalArgumentException("Numele restaurantului este obligatoriu");
        }
        this.nume = nume.trim();
    }

    public TipBucatarie getTipBucatarie() {
        return tipBucatarie;
    }

    public void setTipBucatarie(TipBucatarie tipBucatarie) {
        this.tipBucatarie = Objects.requireNonNull(tipBucatarie, "Tipul de bucatarie este obligatoriu");
    }

    public Adresa getAdresa() {
        return adresa;
    }

    public void setAdresa(Adresa adresa) {
        this.adresa = Objects.requireNonNull(adresa, "Adresa este obligatorie");
    }

    public Meniu getMeniu() {
        return meniu;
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
    public int compareTo(Restaurant restaurant) {
        int rezultat = this.nume.compareToIgnoreCase(restaurant.nume);
        if (rezultat != 0) {
            return rezultat;
        }
        return Integer.compare(this.id, restaurant.id);
    }

    @Override
    public String toString() {
        return "#" + id + " " + nume + " - " + tipBucatarie + ", rating " + String.format("%.1f", rating) + ", " + adresa;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Restaurant)) {
            return false;
        }
        Restaurant that = (Restaurant) o;
        return id == that.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
