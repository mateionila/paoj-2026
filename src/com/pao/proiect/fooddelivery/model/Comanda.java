package com.pao.proiect.fooddelivery.model;

import com.pao.proiect.fooddelivery.model.enums.MetodaPlata;
import com.pao.proiect.fooddelivery.model.enums.StatusComanda;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Comanda {
    private int id;
    private Client client;
    private Restaurant restaurant;
    private List<ItemComanda> produse;
    private StatusComanda status;
    private MetodaPlata metodaPlata;
    private Livrator livrator;
    private LocalDateTime dataPlasare;

    public Comanda(int id, Client client, Restaurant restaurant, MetodaPlata metodaPlata) {
        if (id <= 0) {
            throw new IllegalArgumentException("Id-ul comenzii trebuie sa fie pozitiv");
        }
        this.id = id;
        this.client = Objects.requireNonNull(client, "Clientul este obligatoriu");
        this.restaurant = Objects.requireNonNull(restaurant, "Restaurantul este obligatoriu");
        this.metodaPlata = Objects.requireNonNull(metodaPlata, "Metoda de plata este obligatorie");
        this.produse = new ArrayList<ItemComanda>();
        this.status = StatusComanda.PLASATA;
        this.dataPlasare = LocalDateTime.now();
    }

    public int getId() {
        return id;
    }

    public Client getClient() {
        return client;
    }

    public Restaurant getRestaurant() {
        return restaurant;
    }

    public List<ItemComanda> getProduse() {
        return Collections.unmodifiableList(produse);
    }

    public StatusComanda getStatus() {
        return status;
    }

    public void setStatus(StatusComanda status) {
        this.status = Objects.requireNonNull(status, "Statusul este obligatoriu");
    }

    public MetodaPlata getMetodaPlata() {
        return metodaPlata;
    }

    public Livrator getLivrator() {
        return livrator;
    }

    public void setLivrator(Livrator livrator) {
        this.livrator = Objects.requireNonNull(livrator, "Livratorul este obligatoriu");
    }

    public LocalDateTime getDataPlasare() {
        return dataPlasare;
    }

    public void adaugaItem(ItemComanda item) {
        produse.add(Objects.requireNonNull(item, "Itemul este obligatoriu"));
    }

    public double calculeazaTotal() {
        double total = 0;
        for (ItemComanda item : produse) {
            total += item.getSubtotal();
        }
        return total;
    }

    @Override
    public String toString() {
        String numeLivrator = livrator == null ? "neatribuit" : livrator.getNume();
        return "Comanda #" + id + " - " + client.getNume() + ", " + restaurant.getNume()
                + ", total " + String.format("%.2f", calculeazaTotal()) + " lei, "
                + status + ", livrator " + numeLivrator;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Comanda)) {
            return false;
        }
        Comanda comanda = (Comanda) o;
        return id == comanda.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
