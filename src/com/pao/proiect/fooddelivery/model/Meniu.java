package com.pao.proiect.fooddelivery.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;

public class Meniu {
    private int id;
    private int restaurantId;
    private Set<Produs> produse;

    public Meniu(int id, int restaurantId) {
        if (id <= 0 || restaurantId <= 0) {
            throw new IllegalArgumentException("Id invalid pentru meniu");
        }
        this.id = id;
        this.restaurantId = restaurantId;
        this.produse = new TreeSet<Produs>();
    }

    public int getId() {
        return id;
    }

    public int getRestaurantId() {
        return restaurantId;
    }

    public void adaugaProdus(Produs produs) {
        if (produs == null) {
            throw new IllegalArgumentException("Produsul este obligatoriu");
        }
        produse.add(produs);
    }

    public boolean stergeProdus(int produsId) {
        return produse.removeIf(produs -> produs.getId() == produsId);
    }

    public Optional<Produs> cautaProdus(int produsId) {
        for (Produs produs : produse) {
            if (produs.getId() == produsId) {
                return Optional.of(produs);
            }
        }
        return Optional.empty();
    }

    public java.util.List<Produs> listeazaProduse() {
        return Collections.unmodifiableList(new ArrayList<Produs>(produse));
    }

    @Override
    public String toString() {
        return "Meniu #" + id + " (" + produse.size() + " produse)";
    }
}
