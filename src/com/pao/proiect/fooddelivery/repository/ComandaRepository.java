package com.pao.proiect.fooddelivery.repository;

import com.pao.proiect.fooddelivery.model.Client;
import com.pao.proiect.fooddelivery.model.Comanda;
import com.pao.proiect.fooddelivery.model.ItemComanda;
import com.pao.proiect.fooddelivery.model.Livrator;
import com.pao.proiect.fooddelivery.model.Produs;
import com.pao.proiect.fooddelivery.model.Restaurant;
import com.pao.proiect.fooddelivery.model.enums.MetodaPlata;
import com.pao.proiect.fooddelivery.model.enums.StatusComanda;
import com.pao.proiect.fooddelivery.util.DatabaseConnection;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ComandaRepository implements Repository<Comanda, Integer> {
    private final ClientRepository clientRepository = new ClientRepository();
    private final RestaurantRepository restaurantRepository = new RestaurantRepository();
    private final LivratorRepository livratorRepository = new LivratorRepository();
    private final ProdusRepository produsRepository = new ProdusRepository();

    private Connection getConnection() throws SQLException {
        try {
            return DatabaseConnection.getInstance().getConnection();
        } catch (IOException e) {
            throw new SQLException(e);
        }
    }

    @Override
    public void save(Comanda comanda) throws SQLException {
        String sql = "INSERT INTO comanda (id, client_id, restaurant_id, livrator_id, status, metoda_plata, data_plasare) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setInt(1, comanda.getId());
            ps.setInt(2, comanda.getClient().getId());
            ps.setInt(3, comanda.getRestaurant().getId());
            if (comanda.getLivrator() == null) {
                ps.setNull(4, java.sql.Types.INTEGER);
            } else {
                ps.setInt(4, comanda.getLivrator().getId());
            }
            ps.setString(5, comanda.getStatus().name());
            ps.setString(6, comanda.getMetodaPlata().name());
            ps.setString(7, comanda.getDataPlasare().toString());
            ps.executeUpdate();
        }
        salveazaItemuri(comanda);
    }

    @Override
    public Optional<Comanda> findById(Integer id) throws SQLException {
        String sql = "SELECT * FROM comanda WHERE id = ?";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        }
    }

    @Override
    public List<Comanda> findAll() throws SQLException {
        String sql = "SELECT * FROM comanda ORDER BY id";
        List<Comanda> comenzi = new ArrayList<Comanda>();
        try (PreparedStatement ps = getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                comenzi.add(mapRow(rs));
            }
        }
        return comenzi;
    }

    @Override
    public void update(Comanda comanda) throws SQLException {
        String sql = "UPDATE comanda SET livrator_id = ?, status = ?, metoda_plata = ? WHERE id = ?";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            if (comanda.getLivrator() == null) {
                ps.setNull(1, java.sql.Types.INTEGER);
            } else {
                ps.setInt(1, comanda.getLivrator().getId());
            }
            ps.setString(2, comanda.getStatus().name());
            ps.setString(3, comanda.getMetodaPlata().name());
            ps.setInt(4, comanda.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void delete(Integer id) throws SQLException {
        try (PreparedStatement ps = getConnection().prepareStatement("DELETE FROM item_comanda WHERE comanda_id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
        try (PreparedStatement ps = getConnection().prepareStatement("DELETE FROM comanda WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private void salveazaItemuri(Comanda comanda) throws SQLException {
        String sql = "INSERT INTO item_comanda (comanda_id, produs_id, cantitate, pret_unitar) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            for (ItemComanda item : comanda.getProduse()) {
                ps.setInt(1, comanda.getId());
                ps.setInt(2, item.getProdus().getId());
                ps.setInt(3, item.getCantitate());
                ps.setDouble(4, item.getProdus().getPret());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private Comanda mapRow(ResultSet rs) throws SQLException {
        Client client = clientRepository.findById(rs.getInt("client_id"))
                .orElseThrow(() -> new SQLException("Client lipsa pentru comanda"));
        Restaurant restaurant = restaurantRepository.findById(rs.getInt("restaurant_id"))
                .orElseThrow(() -> new SQLException("Restaurant lipsa pentru comanda"));
        Comanda comanda = new Comanda(
                rs.getInt("id"),
                client,
                restaurant,
                MetodaPlata.valueOf(rs.getString("metoda_plata"))
        );
        comanda.setStatus(StatusComanda.valueOf(rs.getString("status")));
        int livratorId = rs.getInt("livrator_id");
        if (!rs.wasNull()) {
            Livrator livrator = livratorRepository.findById(livratorId)
                    .orElseThrow(() -> new SQLException("Livrator lipsa pentru comanda"));
            comanda.setLivrator(livrator);
        }
        incarcaItemuri(comanda);
        return comanda;
    }

    private void incarcaItemuri(Comanda comanda) throws SQLException {
        String sql = "SELECT produs_id, cantitate FROM item_comanda WHERE comanda_id = ?";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setInt(1, comanda.getId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Produs produs = produsRepository.findById(rs.getInt("produs_id"))
                            .orElseThrow(() -> new SQLException("Produs lipsa pentru comanda"));
                    comanda.adaugaItem(new ItemComanda(produs, rs.getInt("cantitate")));
                }
            }
        }
    }
}
