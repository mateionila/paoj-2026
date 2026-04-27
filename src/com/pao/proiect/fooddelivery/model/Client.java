package com.pao.proiect.fooddelivery.model;

import java.util.Objects;

public class Client extends Persoana {
    private String email;

    public Client(int id, String nume, String telefon, Adresa adresa, String email) {
        super(id, nume, telefon, adresa);
        this.email = valideazaText(email, "email");
    }

    @Override
    public String getRol() {
        return "Client";
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = valideazaText(email, "email");
    }

    @Override
    public String toString() {
        return "Client #" + id + " - " + nume + " (" + email + "), " + adresa;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Client)) {
            return false;
        }
        Client client = (Client) o;
        return id == client.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
