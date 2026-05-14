package com.pao.laboratory07.exercise2;

public class ComandaGratuita extends Comanda {
    public ComandaGratuita(String nume) {
        super(nume);
    }

    @Override
    public double pretFinal() {
        return 0;
    }

    @Override
    public String descriere() {
        return String.format("GIFT: %s, gratuit [%s]", nume, stare);
    }
}
