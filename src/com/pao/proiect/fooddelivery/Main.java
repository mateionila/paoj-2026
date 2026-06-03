package com.pao.proiect.fooddelivery;

import com.pao.proiect.fooddelivery.exception.ClientNotFoundException;
import com.pao.proiect.fooddelivery.exception.ComandaInvalidaException;
import com.pao.proiect.fooddelivery.exception.LivratorIndisponibilException;
import com.pao.proiect.fooddelivery.exception.RestaurantNotFoundException;
import com.pao.proiect.fooddelivery.model.Adresa;
import com.pao.proiect.fooddelivery.model.Client;
import com.pao.proiect.fooddelivery.model.Comanda;
import com.pao.proiect.fooddelivery.model.ItemComanda;
import com.pao.proiect.fooddelivery.model.Livrator;
import com.pao.proiect.fooddelivery.model.ProdusBautura;
import com.pao.proiect.fooddelivery.model.ProdusMancare;
import com.pao.proiect.fooddelivery.model.Restaurant;
import com.pao.proiect.fooddelivery.model.enums.MetodaPlata;
import com.pao.proiect.fooddelivery.model.enums.StatusComanda;
import com.pao.proiect.fooddelivery.model.enums.TipBucatarie;
import com.pao.proiect.fooddelivery.service.ClientService;
import com.pao.proiect.fooddelivery.service.ComandaService;
import com.pao.proiect.fooddelivery.service.FoodDeliveryJdbcService;
import com.pao.proiect.fooddelivery.service.LivratorService;
import com.pao.proiect.fooddelivery.service.RestaurantService;

import java.io.IOException;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Main {
    private static final RestaurantService restaurantService = RestaurantService.getInstance();
    private static final ClientService clientService = ClientService.getInstance();
    private static final LivratorService livratorService = LivratorService.getInstance();
    private static final ComandaService comandaService = ComandaService.getInstance();
    private static final FoodDeliveryJdbcService jdbcService = FoodDeliveryJdbcService.getInstance();

    public static void main(String[] args) {
        try {
            ruleazaDemo();
        } catch (RestaurantNotFoundException | ClientNotFoundException | ComandaInvalidaException | LivratorIndisponibilException e) {
            afiseazaEroare(e.getMessage());
        }

        try {
            ruleazaDemoJdbc();
        } catch (SQLException | IOException | ComandaInvalidaException e) {
            afiseazaEroare("Demo JDBC nu a rulat: " + e.getMessage());
        }
    }

    private static void ruleazaDemo()
            throws RestaurantNotFoundException, ClientNotFoundException, ComandaInvalidaException, LivratorIndisponibilException {
        sectiune("1. Adaugare restaurante");
        Restaurant pastaHouse = new Restaurant(1, "Pasta House", TipBucatarie.ITALIANA,
                new Adresa("Bucuresti", "Strada Academiei", "12"), 4.7);
        Restaurant burgerLab = new Restaurant(2, "Burger Lab", TipBucatarie.FAST_FOOD,
                new Adresa("Bucuresti", "Calea Victoriei", "45"), 4.5);
        restaurantService.adauga(pastaHouse);
        restaurantService.adauga(burgerLab);
        afiseazaLista(restaurantService.listeazaToate());

        sectiune("2. Adaugare produse in meniu");
        restaurantService.adaugaProdus(1, new ProdusMancare(101, "Paste carbonara", 42.50, 420, false));
        restaurantService.adaugaProdus(1, new ProdusMancare(102, "Lasagna", 39.00, 380, false));
        restaurantService.adaugaProdus(1, new ProdusBautura(103, "Limonada", 16.00, 400, false));
        restaurantService.adaugaProdus(2, new ProdusMancare(201, "Burger clasic", 35.00, 350, false));
        restaurantService.adaugaProdus(2, new ProdusMancare(202, "Cartofi wedges", 18.00, 250, true));
        afiseazaMeniu(pastaHouse);

        sectiune("3. Listare restaurante");
        afiseazaLista(restaurantService.listeazaToate());

        sectiune("4. Cautare dupa tip de bucatarie");
        afiseazaLista(restaurantService.cautaDupaTip(TipBucatarie.ITALIANA));

        sectiune("5. Afisare meniu restaurant cautat dupa nume");
        Restaurant restaurantGasit = restaurantService.cautaDupaNume("Pasta House");
        afiseazaMeniu(restaurantGasit);

        sectiune("6. Inregistrare clienti");
        Client ana = new Client(1, "Ana Popescu", "0712345678",
                new Adresa("Bucuresti", "Strada Matei Basarab", "8"), "ana.popescu@mail.com");
        Client mihai = new Client(2, "Mihai Ionescu", "0722333444",
                new Adresa("Bucuresti", "Bulevardul Unirii", "21"), "mihai.ionescu@mail.com");
        clientService.adauga(ana);
        clientService.adauga(mihai);
        afiseazaLista(clientService.listeazaToate());

        sectiune("7. Inregistrare livratori");
        Livrator alex = new Livrator(1, "Alex Marin", "0733000111",
                new Adresa("Bucuresti", "Strada Polona", "5"), 4100, 4.8);
        Livrator ioana = new Livrator(2, "Ioana Radu", "0744000222",
                new Adresa("Bucuresti", "Strada Icoanei", "10"), 4300, 4.9);
        livratorService.adauga(alex);
        livratorService.adauga(ioana);
        afiseazaLista(livratorService.listeazaToate());

        sectiune("8. Plasare comanda");
        Client clientGasit = clientService.cautaDupaNume("Ana Popescu");
        Map<Integer, Integer> produseComandate = new LinkedHashMap<Integer, Integer>();
        produseComandate.put(101, 1);
        produseComandate.put(103, 2);
        Comanda comanda = comandaService.plaseazaComanda(clientGasit, restaurantGasit, produseComandate, MetodaPlata.CARD);
        afiseazaComanda(comanda);

        sectiune("9. Calcul total comanda");
        System.out.printf("Total comanda #%d: %.2f lei%n", comanda.getId(), comanda.calculeazaTotal());

        sectiune("10. Atribuire livrator");
        Livrator livratorDisponibil = livratorService.cautaPrimulDisponibil()
                .orElseThrow(() -> new LivratorIndisponibilException("Nu exista livratori disponibili"));
        comandaService.atribuieLivrator(comanda.getId(), livratorDisponibil);
        afiseazaComanda(comanda);

        sectiune("11. Schimbare status comanda");
        comandaService.schimbaStatus(comanda.getId(), StatusComanda.LIVRATA);
        afiseazaComanda(comanda);

        sectiune("12. Istoric comenzi client");
        afiseazaLista(comandaService.listeazaComenziClient(ana.getId()));

        sectiune("Exemple de exceptii tratate");
        try {
            restaurantService.cautaDupaNume("Restaurant inexistent");
        } catch (RestaurantNotFoundException e) {
            afiseazaEroare(e.getMessage());
        }
        try {
            comandaService.plaseazaComanda(clientGasit, restaurantGasit, new LinkedHashMap<Integer, Integer>(), MetodaPlata.CASH);
        } catch (ComandaInvalidaException e) {
            afiseazaEroare(e.getMessage());
        }
    }

    private static void ruleazaDemoJdbc() throws SQLException, IOException, ComandaInvalidaException {
        sectiune("Etapa II - JDBC");

        jdbcService.initializeazaSchema();

        Restaurant restaurant = new Restaurant(10, "Sushi Point", TipBucatarie.ASIATICA,
                new Adresa("Bucuresti", "Strada Japoniei", "3"), 4.6);
        Client client = new Client(10, "Radu Dumitru", "0755000111",
                new Adresa("Bucuresti", "Strada Berzei", "14"), "radu.dumitru@mail.com");
        Livrator livrator = new Livrator(10, "Dan Pavel", "0766000111",
                new Adresa("Bucuresti", "Strada Lalelelor", "6"), 4200, 4.7);
        ProdusMancare sushi = new ProdusMancare(1001, "Sushi mix", 55.00, 500, false);
        ProdusBautura ceai = new ProdusBautura(1002, "Ceai verde", 12.00, 350, false);

        jdbcService.salveazaRestaurant(restaurant);
        jdbcService.salveazaClient(client);
        jdbcService.salveazaLivrator(livrator);
        jdbcService.salveazaProdus(restaurant.getId(), sushi);
        jdbcService.salveazaProdus(restaurant.getId(), ceai);

        Map<Integer, Integer> produse = new LinkedHashMap<Integer, Integer>();
        produse.put(sushi.getId(), 1);
        produse.put(ceai.getId(), 2);
        Comanda comanda = jdbcService.plaseazaComanda(client, restaurant, produse, MetodaPlata.CARD, livrator);

        System.out.println("Comanda JDBC: " + comanda);
        afiseazaLista(jdbcService.listeazaRestaurante());
        afiseazaLista(jdbcService.listeazaClienti());
        afiseazaLista(jdbcService.listeazaLivratori());

        sectiune("Rapoarte JOIN");
        afiseazaLista(jdbcService.raporteazaComenziCuClientSiRestaurant());
        afiseazaLista(jdbcService.raporteazaProdusePeRestaurante());
        afiseazaLista(jdbcService.raporteazaTotalComenziClienti());

        jdbcService.inchideConexiunea();
    }

    private static void sectiune(String titlu) {
        System.out.println();
        System.out.println("=== " + titlu + " ===");
    }

    private static void afiseazaMeniu(Restaurant restaurant) {
        System.out.println(restaurant.getNume());
        afiseazaLista(restaurant.getMeniu().listeazaProduse());
    }

    private static void afiseazaComanda(Comanda comanda) {
        System.out.println(comanda);
        for (ItemComanda item : comanda.getProduse()) {
            System.out.println("  " + item);
        }
    }

    private static void afiseazaLista(List<?> elemente) {
        if (elemente.isEmpty()) {
            System.out.println("Nu exista rezultate.");
            return;
        }
        for (Object element : elemente) {
            System.out.println(element);
        }
    }

    private static void afiseazaEroare(String mesaj) {
        System.out.println("Eroare: " + mesaj);
    }
}
