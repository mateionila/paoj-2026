package com.pao.proiect.fooddelivery.model.enums;

public enum TipBucatarie {
    ITALIANA("italiana"),
    FAST_FOOD("fast food"),
    ROMANEASCA("romaneasca"),
    ASIATICA("asiatica"),
    VEGANA("vegana"),
    COFETARIE("cofetarie");

    private final String eticheta;

    TipBucatarie(String eticheta) {
        this.eticheta = eticheta;
    }

    @Override
    public String toString() {
        return eticheta;
    }
}
