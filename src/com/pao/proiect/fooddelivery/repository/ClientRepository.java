package com.pao.proiect.fooddelivery.repository;

import com.pao.proiect.fooddelivery.model.Adresa;
import com.pao.proiect.fooddelivery.model.Client;
import com.pao.proiect.fooddelivery.util.DatabaseConnection;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ClientRepository implements Repository<Client, Integer> {
    private Connection getConnection() throws SQLException {
        try {
            return DatabaseConnection.getInstance().getConnection();
        } catch (IOException e) {
            throw new SQLException(e);
        }
    }

    @Override
    public void save(Client client) throws SQLException {
        String sql = "INSERT INTO client (id, nume, telefon, oras, strada, numar, email) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setInt(1, client.getId());
            ps.setString(2, client.getNume());
            ps.setString(3, client.getTelefon());
            ps.setString(4, client.getAdresa().getOras());
            ps.setString(5, client.getAdresa().getStrada());
            ps.setString(6, client.getAdresa().getNumar());
            ps.setString(7, client.getEmail());
            ps.executeUpdate();
        }
    }

    @Override
    public Optional<Client> findById(Integer id) throws SQLException {
        String sql = "SELECT * FROM client WHERE id = ?";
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
    public List<Client> findAll() throws SQLException {
        String sql = "SELECT * FROM client ORDER BY nume";
        List<Client> clienti = new ArrayList<Client>();
        try (PreparedStatement ps = getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                clienti.add(mapRow(rs));
            }
        }
        return clienti;
    }

    @Override
    public void update(Client client) throws SQLException {
        String sql = "UPDATE client SET nume = ?, telefon = ?, oras = ?, strada = ?, numar = ?, email = ? WHERE id = ?";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setString(1, client.getNume());
            ps.setString(2, client.getTelefon());
            ps.setString(3, client.getAdresa().getOras());
            ps.setString(4, client.getAdresa().getStrada());
            ps.setString(5, client.getAdresa().getNumar());
            ps.setString(6, client.getEmail());
            ps.setInt(7, client.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void delete(Integer id) throws SQLException {
        String sql = "DELETE FROM client WHERE id = ?";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private Client mapRow(ResultSet rs) throws SQLException {
        return new Client(
                rs.getInt("id"),
                rs.getString("nume"),
                rs.getString("telefon"),
                new Adresa(rs.getString("oras"), rs.getString("strada"), rs.getString("numar")),
                rs.getString("email")
        );
    }
}
