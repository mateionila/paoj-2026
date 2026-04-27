package com.pao.proiect.fooddelivery.model;

public abstract class Angajat extends Persoana {
    protected double salariu;

    protected Angajat(int id, String nume, String telefon, Adresa adresa, double salariu) {
        super(id, nume, telefon, adresa);
        setSalariu(salariu);
    }

    public double getSalariu() {
        return salariu;
    }

    public void setSalariu(double salariu) {
        if (salariu < 0) {
            throw new IllegalArgumentException("Salariul nu poate fi negativ");
        }
        this.salariu = salariu;
    }
}
