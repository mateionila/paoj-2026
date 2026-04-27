package com.pao.proiect.fooddelivery.service;

import com.pao.proiect.fooddelivery.exception.LivratorIndisponibilException;
import com.pao.proiect.fooddelivery.model.Livrator;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public class LivratorService {
    private static LivratorService instance;
    private final Map<Integer, Livrator> livratori;

    private LivratorService() {
        livratori = new LinkedHashMap<Integer, Livrator>();
    }

    public static LivratorService getInstance() {
        if (instance == null) {
            instance = new LivratorService();
        }
        return instance;
    }

    public void adauga(Livrator livrator) {
        Objects.requireNonNull(livrator, "Livratorul este obligatoriu");
        livratori.put(livrator.getId(), livrator);
    }

    public void sterge(int id) throws LivratorIndisponibilException {
        Livrator livrator = livratori.get(id);
        if (livrator == null) {
            throw new LivratorIndisponibilException("Nu exista livrator cu id-ul " + id);
        }
        if (!livrator.isDisponibil()) {
            throw new LivratorIndisponibilException("Livratorul este ocupat si nu poate fi sters");
        }
        livratori.remove(id);
    }

    public Livrator cautaDupaId(int id) throws LivratorIndisponibilException {
        Livrator livrator = livratori.get(id);
        if (livrator == null) {
            throw new LivratorIndisponibilException("Nu exista livrator cu id-ul " + id);
        }
        return livrator;
    }

    public Livrator cautaDupaNume(String nume) throws LivratorIndisponibilException {
        if (nume == null || nume.trim().isEmpty()) {
            throw new LivratorIndisponibilException("Numele livratorului este invalid");
        }
        for (Livrator livrator : livratori.values()) {
            if (livrator.getNume().equalsIgnoreCase(nume.trim())) {
                return livrator;
            }
        }
        throw new LivratorIndisponibilException("Nu exista livrator cu numele " + nume);
    }

    public Optional<Livrator> cautaPrimulDisponibil() {
        for (Livrator livrator : livratori.values()) {
            if (livrator.isDisponibil()) {
                return Optional.of(livrator);
            }
        }
        return Optional.empty();
    }

    public List<Livrator> listeazaToate() {
        List<Livrator> rezultat = new ArrayList<Livrator>(livratori.values());
        rezultat.sort(Comparator.comparing(Livrator::getNume));
        return rezultat;
    }
}
