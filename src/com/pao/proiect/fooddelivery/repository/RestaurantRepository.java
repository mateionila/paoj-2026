package com.pao.proiect.fooddelivery.repository;

import com.pao.proiect.fooddelivery.model.Adresa;
import com.pao.proiect.fooddelivery.model.Restaurant;
import com.pao.proiect.fooddelivery.model.enums.TipBucatarie;
import com.pao.proiect.fooddelivery.util.DatabaseConnection;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class RestaurantRepository implements Repository<Restaurant, Integer> {
    private Connection getConnection() throws SQLException {
        try {
            return DatabaseConnection.getInstance().getConnection();
        } catch (IOException e) {
            throw new SQLException(e);
        }
    }

    @Override
    public void save(Restaurant restaurant) throws SQLException {
        String sql = "INSERT INTO restaurant (id, nume, tip_bucatarie, oras, strada, numar, rating) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setInt(1, restaurant.getId());
            ps.setString(2, restaurant.getNume());
            ps.setString(3, restaurant.getTipBucatarie().name());
            ps.setString(4, restaurant.getAdresa().getOras());
            ps.setString(5, restaurant.getAdresa().getStrada());
            ps.setString(6, restaurant.getAdresa().getNumar());
            ps.setDouble(7, restaurant.getRating());
            ps.executeUpdate();
        }
    }

    @Override
    public Optional<Restaurant> findById(Integer id) throws SQLException {
        String sql = "SELECT * FROM restaurant WHERE id = ?";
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
    public List<Restaurant> findAll() throws SQLException {
        String sql = "SELECT * FROM restaurant ORDER BY nume";
        List<Restaurant> restaurante = new ArrayList<Restaurant>();
        try (PreparedStatement ps = getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                restaurante.add(mapRow(rs));
            }
        }
        return restaurante;
    }

    @Override
    public void update(Restaurant restaurant) throws SQLException {
        String sql = "UPDATE restaurant SET nume = ?, tip_bucatarie = ?, oras = ?, strada = ?, numar = ?, rating = ? WHERE id = ?";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setString(1, restaurant.getNume());
            ps.setString(2, restaurant.getTipBucatarie().name());
            ps.setString(3, restaurant.getAdresa().getOras());
            ps.setString(4, restaurant.getAdresa().getStrada());
            ps.setString(5, restaurant.getAdresa().getNumar());
            ps.setDouble(6, restaurant.getRating());
            ps.setInt(7, restaurant.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void delete(Integer id) throws SQLException {
        String sql = "DELETE FROM restaurant WHERE id = ?";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private Restaurant mapRow(ResultSet rs) throws SQLException {
        return new Restaurant(
                rs.getInt("id"),
                rs.getString("nume"),
                TipBucatarie.valueOf(rs.getString("tip_bucatarie")),
                new Adresa(rs.getString("oras"), rs.getString("strada"), rs.getString("numar")),
                rs.getDouble("rating")
        );
    }
}
