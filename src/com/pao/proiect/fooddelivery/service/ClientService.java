package com.pao.proiect.fooddelivery.service;

import com.pao.proiect.fooddelivery.exception.ClientNotFoundException;
import com.pao.proiect.fooddelivery.model.Client;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class ClientService {
    private static ClientService instance;
    private final Map<Integer, Client> clienti;

    private ClientService() {
        clienti = new LinkedHashMap<Integer, Client>();
    }

    public static ClientService getInstance() {
        if (instance == null) {
            instance = new ClientService();
        }
        return instance;
    }

    public void adauga(Client client) {
        Objects.requireNonNull(client, "Clientul este obligatoriu");
        clienti.put(client.getId(), client);
    }

    public void sterge(int id) throws ClientNotFoundException {
        if (clienti.remove(id) == null) {
            throw new ClientNotFoundException("Nu exista client cu id-ul " + id);
        }
    }

    public Client cautaDupaId(int id) throws ClientNotFoundException {
        Client client = clienti.get(id);
        if (client == null) {
            throw new ClientNotFoundException("Nu exista client cu id-ul " + id);
        }
        return client;
    }

    public Client cautaDupaNume(String nume) throws ClientNotFoundException {
        if (nume == null || nume.trim().isEmpty()) {
            throw new ClientNotFoundException("Numele clientului este invalid");
        }
        for (Client client : clienti.values()) {
            if (client.getNume().equalsIgnoreCase(nume.trim())) {
                return client;
            }
        }
        throw new ClientNotFoundException("Nu exista client cu numele " + nume);
    }

    public List<Client> listeazaToate() {
        List<Client> rezultat = new ArrayList<Client>(clienti.values());
        rezultat.sort(Comparator.comparing(Client::getNume));
        return rezultat;
    }
}
