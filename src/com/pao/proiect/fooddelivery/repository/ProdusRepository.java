package com.pao.proiect.fooddelivery.repository;

import com.pao.proiect.fooddelivery.model.Produs;
import com.pao.proiect.fooddelivery.model.ProdusBautura;
import com.pao.proiect.fooddelivery.model.ProdusMancare;
import com.pao.proiect.fooddelivery.util.DatabaseConnection;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ProdusRepository {
    private Connection getConnection() throws SQLException {
        try {
            return DatabaseConnection.getInstance().getConnection();
        } catch (IOException e) {
            throw new SQLException(e);
        }
    }

    public void save(int restaurantId, Produs produs) throws SQLException {
        String sql = "INSERT INTO produs (id, restaurant_id, nume, pret, tip_produs, disponibil, gramaj, vegetarian, volum_ml, alcoolica) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setInt(1, produs.getId());
            ps.setInt(2, restaurantId);
            ps.setString(3, produs.getNume());
            ps.setDouble(4, produs.getPret());
            ps.setString(5, produs instanceof ProdusMancare ? "MANCARE" : "BAUTURA");
            ps.setBoolean(6, produs.isDisponibil());
            if (produs instanceof ProdusMancare) {
                ProdusMancare mancare = (ProdusMancare) produs;
                ps.setInt(7, mancare.getGramaj());
                ps.setBoolean(8, mancare.isVegetarian());
                ps.setNull(9, java.sql.Types.INTEGER);
                ps.setNull(10, java.sql.Types.BOOLEAN);
            } else {
                ProdusBautura bautura = (ProdusBautura) produs;
                ps.setNull(7, java.sql.Types.INTEGER);
                ps.setNull(8, java.sql.Types.BOOLEAN);
                ps.setInt(9, bautura.getVolumMl());
                ps.setBoolean(10, bautura.isAlcoolica());
            }
            ps.executeUpdate();
        }
    }

    public Optional<Produs> findById(int id) throws SQLException {
        String sql = "SELECT * FROM produs WHERE id = ?";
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

    public List<Produs> findByRestaurant(int restaurantId) throws SQLException {
        String sql = "SELECT * FROM produs WHERE restaurant_id = ? ORDER BY nume";
        List<Produs> produse = new ArrayList<Produs>();
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setInt(1, restaurantId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    produse.add(mapRow(rs));
                }
            }
        }
        return produse;
    }

    public void updateDisponibil(int produsId, boolean disponibil) throws SQLException {
        String sql = "UPDATE produs SET disponibil = ? WHERE id = ?";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setBoolean(1, disponibil);
            ps.setInt(2, produsId);
            ps.executeUpdate();
        }
    }

    private Produs mapRow(ResultSet rs) throws SQLException {
        Produs produs;
        if ("MANCARE".equals(rs.getString("tip_produs"))) {
            produs = new ProdusMancare(
                    rs.getInt("id"),
                    rs.getString("nume"),
                    rs.getDouble("pret"),
                    rs.getInt("gramaj"),
                    rs.getBoolean("vegetarian")
            );
        } else {
            produs = new ProdusBautura(
                    rs.getInt("id"),
                    rs.getString("nume"),
                    rs.getDouble("pret"),
                    rs.getInt("volum_ml"),
                    rs.getBoolean("alcoolica")
            );
        }
        produs.setDisponibil(rs.getBoolean("disponibil"));
        return produs;
    }
}
