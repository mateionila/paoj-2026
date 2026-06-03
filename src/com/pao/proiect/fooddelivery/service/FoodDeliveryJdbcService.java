package com.pao.proiect.fooddelivery.service;

import com.pao.proiect.fooddelivery.audit.AuditService;
import com.pao.proiect.fooddelivery.exception.ComandaInvalidaException;
import com.pao.proiect.fooddelivery.model.Client;
import com.pao.proiect.fooddelivery.model.Comanda;
import com.pao.proiect.fooddelivery.model.ItemComanda;
import com.pao.proiect.fooddelivery.model.Livrator;
import com.pao.proiect.fooddelivery.model.Produs;
import com.pao.proiect.fooddelivery.model.Restaurant;
import com.pao.proiect.fooddelivery.model.enums.MetodaPlata;
import com.pao.proiect.fooddelivery.model.enums.StatusComanda;
import com.pao.proiect.fooddelivery.repository.ClientRepository;
import com.pao.proiect.fooddelivery.repository.ComandaRepository;
import com.pao.proiect.fooddelivery.repository.LivratorRepository;
import com.pao.proiect.fooddelivery.repository.ProdusRepository;
import com.pao.proiect.fooddelivery.repository.RestaurantRepository;
import com.pao.proiect.fooddelivery.util.DatabaseConnection;
import com.pao.proiect.fooddelivery.util.SchemaInitializer;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class FoodDeliveryJdbcService {
    private static FoodDeliveryJdbcService instance;

    private final RestaurantRepository restaurantRepository = new RestaurantRepository();
    private final ClientRepository clientRepository = new ClientRepository();
    private final LivratorRepository livratorRepository = new LivratorRepository();
    private final ProdusRepository produsRepository = new ProdusRepository();
    private final ComandaRepository comandaRepository = new ComandaRepository();
    private final AuditService auditService = AuditService.getInstance();

    private FoodDeliveryJdbcService() {
    }

    public static FoodDeliveryJdbcService getInstance() {
        if (instance == null) {
            instance = new FoodDeliveryJdbcService();
        }
        return instance;
    }

    public void initializeazaSchema() throws SQLException, IOException {
        SchemaInitializer.init(DatabaseConnection.getInstance().getConnection());
        auditService.log("initializeaza_schema");
    }

    public void salveazaRestaurant(Restaurant restaurant) throws SQLException {
        restaurantRepository.save(restaurant);
        auditService.log("salveaza_restaurant");
    }

    public void salveazaClient(Client client) throws SQLException {
        clientRepository.save(client);
        auditService.log("salveaza_client");
    }

    public void salveazaLivrator(Livrator livrator) throws SQLException {
        livratorRepository.save(livrator);
        auditService.log("salveaza_livrator");
    }

    public void salveazaProdus(int restaurantId, Produs produs) throws SQLException {
        produsRepository.save(restaurantId, produs);
        auditService.log("salveaza_produs");
    }

    public List<Restaurant> listeazaRestaurante() throws SQLException {
        auditService.log("listeaza_restaurante");
        return restaurantRepository.findAll();
    }

    public List<Client> listeazaClienti() throws SQLException {
        auditService.log("listeaza_clienti");
        return clientRepository.findAll();
    }

    public List<Livrator> listeazaLivratori() throws SQLException {
        auditService.log("listeaza_livratori");
        return livratorRepository.findAll();
    }

    public Comanda plaseazaComanda(Client client, Restaurant restaurant, Map<Integer, Integer> produseCantitati,
                                   MetodaPlata metodaPlata, Livrator livrator)
            throws SQLException, IOException, ComandaInvalidaException {
        if (produseCantitati == null || produseCantitati.isEmpty()) {
            throw new ComandaInvalidaException("Comanda JDBC trebuie sa contina produse");
        }
        if (!livrator.isDisponibil()) {
            throw new ComandaInvalidaException("Livratorul JDBC nu este disponibil");
        }

        Connection connection = DatabaseConnection.getInstance().getConnection();
        connection.setAutoCommit(false);
        try {
            Comanda comanda = new Comanda(urmatorulIdComanda(connection), client, restaurant, metodaPlata);
            for (Map.Entry<Integer, Integer> entry : produseCantitati.entrySet()) {
                Produs produs = produsRepository.findById(entry.getKey())
                        .orElseThrow(() -> new ComandaInvalidaException("Produsul " + entry.getKey() + " nu exista in baza de date"));
                if (!produs.isDisponibil()) {
                    throw new ComandaInvalidaException("Produs indisponibil in baza de date: " + produs.getNume());
                }
                comanda.adaugaItem(new ItemComanda(produs, entry.getValue()));
            }

            livrator.setDisponibil(false);
            comanda.setLivrator(livrator);
            comanda.setStatus(StatusComanda.IN_LIVRARE);
            comandaRepository.save(comanda);
            livratorRepository.update(livrator);

            connection.commit();
            auditService.log("plaseaza_comanda_tranzactie");
            return comanda;
        } catch (SQLException | ComandaInvalidaException e) {
            connection.rollback();
            auditService.log("rollback_comanda");
            throw e;
        } finally {
            connection.setAutoCommit(true);
        }
    }

    public List<String> raporteazaComenziCuClientSiRestaurant() throws SQLException, IOException {
        String sql = "SELECT c.id, cl.nume AS client, r.nume AS restaurant, c.status "
                + "FROM comanda c "
                + "JOIN client cl ON c.client_id = cl.id "
                + "JOIN restaurant r ON c.restaurant_id = r.id "
                + "ORDER BY c.id";
        List<String> raport = new ArrayList<String>();
        try (PreparedStatement ps = DatabaseConnection.getInstance().getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                raport.add("Comanda #" + rs.getInt("id") + ": " + rs.getString("client")
                        + " - " + rs.getString("restaurant") + " - " + rs.getString("status"));
            }
        }
        auditService.log("raport_comenzi_client_restaurant");
        return raport;
    }

    public List<String> raporteazaProdusePeRestaurante() throws SQLException, IOException {
        String sql = "SELECT r.nume AS restaurant, COUNT(p.id) AS produse "
                + "FROM restaurant r "
                + "LEFT JOIN produs p ON p.restaurant_id = r.id "
                + "GROUP BY r.id, r.nume "
                + "ORDER BY r.nume";
        List<String> raport = new ArrayList<String>();
        try (PreparedStatement ps = DatabaseConnection.getInstance().getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                raport.add(rs.getString("restaurant") + ": " + rs.getInt("produse") + " produse");
            }
        }
        auditService.log("raport_produse_restaurant");
        return raport;
    }

    public List<String> raporteazaTotalComenziClienti() throws SQLException, IOException {
        String sql = "SELECT cl.nume AS client, COALESCE(SUM(ic.cantitate * ic.pret_unitar), 0) AS total "
                + "FROM client cl "
                + "LEFT JOIN comanda c ON c.client_id = cl.id "
                + "LEFT JOIN item_comanda ic ON ic.comanda_id = c.id "
                + "GROUP BY cl.id, cl.nume "
                + "ORDER BY cl.nume";
        List<String> raport = new ArrayList<String>();
        try (PreparedStatement ps = DatabaseConnection.getInstance().getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                raport.add(rs.getString("client") + ": " + String.format("%.2f", rs.getDouble("total")) + " lei");
            }
        }
        auditService.log("raport_total_clienti");
        return raport;
    }

    public void inchideConexiunea() throws SQLException, IOException {
        DatabaseConnection.getInstance().close();
    }

    private int urmatorulIdComanda(Connection connection) throws SQLException {
        String sql = "SELECT COALESCE(MAX(id), 0) + 1 FROM comanda";
        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }
}
