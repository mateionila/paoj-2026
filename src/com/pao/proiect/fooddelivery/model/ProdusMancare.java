package com.pao.proiect.fooddelivery.model;

public class ProdusMancare extends Produs {
    private int gramaj;
    private boolean vegetarian;

    public ProdusMancare(int id, String nume, double pret, int gramaj, boolean vegetarian) {
        super(id, nume, pret);
        setGramaj(gramaj);
        this.vegetarian = vegetarian;
    }

    @Override
    public String getCategorie() {
        return vegetarian ? "mancare vegetariana" : "mancare";
    }

    public int getGramaj() {
        return gramaj;
    }

    public void setGramaj(int gramaj) {
        if (gramaj <= 0) {
            throw new IllegalArgumentException("Gramajul trebuie sa fie pozitiv");
        }
        this.gramaj = gramaj;
    }

    public boolean isVegetarian() {
        return vegetarian;
    }

    public void setVegetarian(boolean vegetarian) {
        this.vegetarian = vegetarian;
    }

    @Override
    public String toString() {
        return super.toString() + ", " + gramaj + "g";
    }
}
