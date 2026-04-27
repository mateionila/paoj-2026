package com.pao.proiect.fooddelivery.model;

public class ProdusBautura extends Produs {
    private int volumMl;
    private boolean alcoolica;

    public ProdusBautura(int id, String nume, double pret, int volumMl, boolean alcoolica) {
        super(id, nume, pret);
        setVolumMl(volumMl);
        this.alcoolica = alcoolica;
    }

    @Override
    public String getCategorie() {
        return alcoolica ? "bautura alcoolica" : "bautura";
    }

    public int getVolumMl() {
        return volumMl;
    }

    public void setVolumMl(int volumMl) {
        if (volumMl <= 0) {
            throw new IllegalArgumentException("Volumul trebuie sa fie pozitiv");
        }
        this.volumMl = volumMl;
    }

    public boolean isAlcoolica() {
        return alcoolica;
    }

    public void setAlcoolica(boolean alcoolica) {
        this.alcoolica = alcoolica;
    }

    @Override
    public String toString() {
        return super.toString() + ", " + volumMl + "ml";
    }
}
