package com.pao.proiect.fooddelivery.service;

import com.pao.proiect.fooddelivery.exception.ComandaInvalidaException;
import com.pao.proiect.fooddelivery.exception.LivratorIndisponibilException;
import com.pao.proiect.fooddelivery.model.Client;
import com.pao.proiect.fooddelivery.model.Comanda;
import com.pao.proiect.fooddelivery.model.ItemComanda;
import com.pao.proiect.fooddelivery.model.Livrator;
import com.pao.proiect.fooddelivery.model.Produs;
import com.pao.proiect.fooddelivery.model.Restaurant;
import com.pao.proiect.fooddelivery.model.enums.MetodaPlata;
import com.pao.proiect.fooddelivery.model.enums.StatusComanda;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Queue;

public class ComandaService {
    private static ComandaService instance;
    private final Map<Integer, Comanda> comenzi;
    private final Queue<Comanda> comenziNeatribuite;
    private int urmatorulId;

    private ComandaService() {
        comenzi = new LinkedHashMap<Integer, Comanda>();
        comenziNeatribuite = new ArrayDeque<Comanda>();
        urmatorulId = 1;
    }

    public static ComandaService getInstance() {
        if (instance == null) {
            instance = new ComandaService();
        }
        return instance;
    }

    public Comanda plaseazaComanda(Client client, Restaurant restaurant, Map<Integer, Integer> produseCantitati, MetodaPlata metodaPlata)
            throws ComandaInvalidaException {
        Objects.requireNonNull(client, "Clientul este obligatoriu");
        Objects.requireNonNull(restaurant, "Restaurantul este obligatoriu");
        Objects.requireNonNull(metodaPlata, "Metoda de plata este obligatorie");
        if (produseCantitati == null || produseCantitati.isEmpty()) {
            throw new ComandaInvalidaException("Comanda trebuie sa contina cel putin un produs");
        }

        Comanda comanda = new Comanda(urmatorulId++, client, restaurant, metodaPlata);
        for (Map.Entry<Integer, Integer> entry : produseCantitati.entrySet()) {
            if (entry.getKey() == null || entry.getValue() == null || entry.getValue() <= 0) {
                throw new ComandaInvalidaException("Produsele si cantitatile trebuie sa fie valide");
            }
            Produs produs = restaurant.getMeniu().cautaProdus(entry.getKey())
                    .orElseThrow(() -> new ComandaInvalidaException("Produsul cu id-ul " + entry.getKey() + " nu exista in meniu"));
            if (!produs.isDisponibil()) {
                throw new ComandaInvalidaException("Produs indisponibil: " + produs.getNume());
            }
            comanda.adaugaItem(new ItemComanda(produs, entry.getValue()));
        }

        comenzi.put(comanda.getId(), comanda);
        comenziNeatribuite.add(comanda);
        return comanda;
    }

    public void adauga(Comanda comanda) {
        Objects.requireNonNull(comanda, "Comanda este obligatorie");
        comenzi.put(comanda.getId(), comanda);
        if (comanda.getLivrator() == null) {
            comenziNeatribuite.add(comanda);
        }
    }

    public void sterge(int id) throws ComandaInvalidaException {
        Comanda comanda = comenzi.remove(id);
        if (comanda == null) {
            throw new ComandaInvalidaException("Nu exista comanda cu id-ul " + id);
        }
        comenziNeatribuite.remove(comanda);
    }

    public Comanda cautaDupaId(int id) throws ComandaInvalidaException {
        Comanda comanda = comenzi.get(id);
        if (comanda == null) {
            throw new ComandaInvalidaException("Nu exista comanda cu id-ul " + id);
        }
        return comanda;
    }

    public List<Comanda> cautaDupaNume(String numeClient) throws ComandaInvalidaException {
        if (numeClient == null || numeClient.trim().isEmpty()) {
            throw new ComandaInvalidaException("Numele clientului este invalid");
        }
        List<Comanda> rezultat = new ArrayList<Comanda>();
        for (Comanda comanda : comenzi.values()) {
            if (comanda.getClient().getNume().equalsIgnoreCase(numeClient.trim())) {
                rezultat.add(comanda);
            }
        }
        return rezultat;
    }

    public List<Comanda> listeazaToate() {
        return new ArrayList<Comanda>(comenzi.values());
    }

    public List<Comanda> listeazaComenziClient(int clientId) {
        List<Comanda> rezultat = new ArrayList<Comanda>();
        for (Comanda comanda : comenzi.values()) {
            if (comanda.getClient().getId() == clientId) {
                rezultat.add(comanda);
            }
        }
        return rezultat;
    }

    public void atribuieLivrator(int comandaId, Livrator livrator) throws ComandaInvalidaException, LivratorIndisponibilException {
        Objects.requireNonNull(livrator, "Livratorul este obligatoriu");
        Comanda comanda = cautaDupaId(comandaId);
        if (!livrator.isDisponibil()) {
            throw new LivratorIndisponibilException("Livratorul " + livrator.getNume() + " nu este disponibil");
        }
        if (comanda.getStatus() == StatusComanda.LIVRATA || comanda.getStatus() == StatusComanda.ANULATA) {
            throw new ComandaInvalidaException("Comanda finalizata nu mai poate primi livrator");
        }
        comanda.setLivrator(livrator);
        comanda.setStatus(StatusComanda.IN_LIVRARE);
        livrator.setDisponibil(false);
        comenziNeatribuite.remove(comanda);
    }

    public void schimbaStatus(int comandaId, StatusComanda status) throws ComandaInvalidaException {
        Comanda comanda = cautaDupaId(comandaId);
        comanda.setStatus(status);
        if ((status == StatusComanda.LIVRATA || status == StatusComanda.ANULATA) && comanda.getLivrator() != null) {
            comanda.getLivrator().setDisponibil(true);
        }
    }

    public Queue<Comanda> getComenziNeatribuite() {
        return new ArrayDeque<Comanda>(comenziNeatribuite);
    }
}
