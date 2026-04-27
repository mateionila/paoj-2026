package com.pao.proiect.fooddelivery.model;

import java.util.Objects;

public class ItemComanda {
    private Produs produs;
    private int cantitate;

    public ItemComanda(Produs produs, int cantitate) {
        this.produs = Objects.requireNonNull(produs, "Produsul este obligatoriu");
        setCantitate(cantitate);
    }

    public Produs getProdus() {
        return produs;
    }

    public int getCantitate() {
        return cantitate;
    }

    public void setCantitate(int cantitate) {
        if (cantitate <= 0) {
            throw new IllegalArgumentException("Cantitatea trebuie sa fie pozitiva");
        }
        this.cantitate = cantitate;
    }

    public double getSubtotal() {
        return produs.getPret() * cantitate;
    }

    @Override
    public String toString() {
        return cantitate + " x " + produs.getNume() + " = " + String.format("%.2f", getSubtotal()) + " lei";
    }
}
