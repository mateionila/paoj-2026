package com.pao.proiect.fooddelivery.model.enums;

public enum StatusComanda {
    PLASATA("plasata"),
    IN_PREPARARE("in preparare"),
    IN_LIVRARE("in livrare"),
    LIVRATA("livrata"),
    ANULATA("anulata");

    private final String eticheta;

    StatusComanda(String eticheta) {
        this.eticheta = eticheta;
    }

    @Override
    public String toString() {
        return eticheta;
    }
}
