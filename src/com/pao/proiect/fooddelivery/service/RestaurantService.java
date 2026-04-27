package com.pao.proiect.fooddelivery.service;

import com.pao.proiect.fooddelivery.exception.RestaurantNotFoundException;
import com.pao.proiect.fooddelivery.model.Produs;
import com.pao.proiect.fooddelivery.model.Restaurant;
import com.pao.proiect.fooddelivery.model.enums.TipBucatarie;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class RestaurantService {
    private static RestaurantService instance;
    private final Map<Integer, Restaurant> restaurante;

    private RestaurantService() {
        restaurante = new LinkedHashMap<Integer, Restaurant>();
    }

    public static RestaurantService getInstance() {
        if (instance == null) {
            instance = new RestaurantService();
        }
        return instance;
    }

    public void adauga(Restaurant restaurant) {
        Objects.requireNonNull(restaurant, "Restaurantul este obligatoriu");
        restaurante.put(restaurant.getId(), restaurant);
    }

    public void sterge(int id) throws RestaurantNotFoundException {
        if (restaurante.remove(id) == null) {
            throw new RestaurantNotFoundException("Nu exista restaurant cu id-ul " + id);
        }
    }

    public Restaurant cautaDupaId(int id) throws RestaurantNotFoundException {
        Restaurant restaurant = restaurante.get(id);
        if (restaurant == null) {
            throw new RestaurantNotFoundException("Nu exista restaurant cu id-ul " + id);
        }
        return restaurant;
    }

    public Restaurant cautaDupaNume(String nume) throws RestaurantNotFoundException {
        if (nume == null || nume.trim().isEmpty()) {
            throw new RestaurantNotFoundException("Numele restaurantului este invalid");
        }
        for (Restaurant restaurant : restaurante.values()) {
            if (restaurant.getNume().equalsIgnoreCase(nume.trim())) {
                return restaurant;
            }
        }
        throw new RestaurantNotFoundException("Nu exista restaurant cu numele " + nume);
    }

    public List<Restaurant> listeazaToate() {
        List<Restaurant> rezultat = new ArrayList<Restaurant>(restaurante.values());
        Collections.sort(rezultat);
        return rezultat;
    }

    public List<Restaurant> cautaDupaTip(TipBucatarie tipBucatarie) {
        List<Restaurant> rezultat = new ArrayList<Restaurant>();
        for (Restaurant restaurant : restaurante.values()) {
            if (restaurant.getTipBucatarie() == tipBucatarie) {
                rezultat.add(restaurant);
            }
        }
        Collections.sort(rezultat);
        return rezultat;
    }

    public void adaugaProdus(int restaurantId, Produs produs) throws RestaurantNotFoundException {
        cautaDupaId(restaurantId).getMeniu().adaugaProdus(produs);
    }
}
