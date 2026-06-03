package com.pao.proiect.fooddelivery.repository;

import com.pao.proiect.fooddelivery.model.Adresa;
import com.pao.proiect.fooddelivery.model.Livrator;
import com.pao.proiect.fooddelivery.util.DatabaseConnection;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class LivratorRepository implements Repository<Livrator, Integer> {
    private Connection getConnection() throws SQLException {
        try {
            return DatabaseConnection.getInstance().getConnection();
        } catch (IOException e) {
            throw new SQLException(e);
        }
    }

    @Override
    public void save(Livrator livrator) throws SQLException {
        String sql = "INSERT INTO livrator (id, nume, telefon, oras, strada, numar, salariu, rating, disponibil) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setInt(1, livrator.getId());
            ps.setString(2, livrator.getNume());
            ps.setString(3, livrator.getTelefon());
            ps.setString(4, livrator.getAdresa().getOras());
            ps.setString(5, livrator.getAdresa().getStrada());
            ps.setString(6, livrator.getAdresa().getNumar());
            ps.setDouble(7, livrator.getSalariu());
            ps.setDouble(8, livrator.getRating());
            ps.setBoolean(9, livrator.isDisponibil());
            ps.executeUpdate();
        }
    }

    @Override
    public Optional<Livrator> findById(Integer id) throws SQLException {
        String sql = "SELECT * FROM livrator WHERE id = ?";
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
    public List<Livrator> findAll() throws SQLException {
        String sql = "SELECT * FROM livrator ORDER BY nume";
        List<Livrator> livratori = new ArrayList<Livrator>();
        try (PreparedStatement ps = getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                livratori.add(mapRow(rs));
            }
        }
        return livratori;
    }

    @Override
    public void update(Livrator livrator) throws SQLException {
        String sql = "UPDATE livrator SET nume = ?, telefon = ?, oras = ?, strada = ?, numar = ?, salariu = ?, rating = ?, disponibil = ? WHERE id = ?";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setString(1, livrator.getNume());
            ps.setString(2, livrator.getTelefon());
            ps.setString(3, livrator.getAdresa().getOras());
            ps.setString(4, livrator.getAdresa().getStrada());
            ps.setString(5, livrator.getAdresa().getNumar());
            ps.setDouble(6, livrator.getSalariu());
            ps.setDouble(7, livrator.getRating());
            ps.setBoolean(8, livrator.isDisponibil());
            ps.setInt(9, livrator.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void delete(Integer id) throws SQLException {
        String sql = "DELETE FROM livrator WHERE id = ?";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private Livrator mapRow(ResultSet rs) throws SQLException {
        Livrator livrator = new Livrator(
                rs.getInt("id"),
                rs.getString("nume"),
                rs.getString("telefon"),
                new Adresa(rs.getString("oras"), rs.getString("strada"), rs.getString("numar")),
                rs.getDouble("salariu"),
                rs.getDouble("rating")
        );
        livrator.setDisponibil(rs.getBoolean("disponibil"));
        return livrator;
    }
}
