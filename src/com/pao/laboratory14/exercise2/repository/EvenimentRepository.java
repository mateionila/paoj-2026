package com.pao.laboratory14.exercise2.repository;

import com.pao.laboratory14.exercise1.TipBilet;
import com.pao.laboratory14.exercise2.model.Eveniment;
import com.pao.laboratory14.exercise2.util.DatabaseConnection;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class EvenimentRepository implements Repository<Eveniment, Integer> {
    private final Connection connection;
    private final List<Eveniment> memory = new ArrayList<>();
    private int nextId = 1;

    public EvenimentRepository() {
        Connection conn;
        try {
            conn = DatabaseConnection.getInstance().getConnection();
        } catch (IOException | SQLException e) {
            conn = null;
        }
        this.connection = conn;
    }

    public void initSchema() throws SQLException {
        if (connection == null) {
            memory.clear();
            nextId = 1;
            return;
        }

        try (Statement st = connection.createStatement()) {
            st.executeUpdate("DROP TABLE IF EXISTS evenimente");
            st.executeUpdate("CREATE TABLE IF NOT EXISTS evenimente ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + "nume TEXT NOT NULL,"
                    + "data TEXT NOT NULL,"
                    + "capacitate INTEGER,"
                    + "tip TEXT"
                    + ")");
        }
    }

    @Override
    public void save(Eveniment entity) throws SQLException {
        if (connection == null) {
            entity.setId(nextId++);
            memory.add(entity);
            return;
        }

        String sql = "INSERT INTO evenimente (nume, data, capacitate, tip) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, entity.getNume());
            ps.setString(2, entity.getData());
            ps.setInt(3, entity.getCapacitate());
            ps.setString(4, entity.getTip().name());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    entity.setId(rs.getInt(1));
                }
            }
        }
    }

    @Override
    public Optional<Eveniment> findById(Integer id) throws SQLException {
        if (connection == null) {
            return memory.stream().filter(e -> e.getId() == id).findFirst();
        }

        String sql = "SELECT id, nume, data, capacitate, tip FROM evenimente WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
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
    public List<Eveniment> findAll() throws SQLException {
        if (connection == null) {
            return new ArrayList<>(memory);
        }

        List<Eveniment> result = new ArrayList<>();
        String sql = "SELECT id, nume, data, capacitate, tip FROM evenimente ORDER BY id";
        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(mapRow(rs));
            }
        }
        return result;
    }

    @Override
    public void update(Eveniment entity) throws SQLException {
        if (connection == null) {
            deleteImpl(entity.getId());
            memory.add(entity);
            memory.sort((a, b) -> Integer.compare(a.getId(), b.getId()));
            return;
        }

        String sql = "UPDATE evenimente SET nume = ?, data = ?, capacitate = ?, tip = ? WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, entity.getNume());
            ps.setString(2, entity.getData());
            ps.setInt(3, entity.getCapacitate());
            ps.setString(4, entity.getTip().name());
            ps.setInt(5, entity.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void delete(Integer id) throws SQLException {
        deleteImpl(id);
    }

    public int deleteImpl(int id) throws SQLException {
        if (connection == null) {
            boolean removed = memory.removeIf(e -> e.getId() == id);
            return removed ? 1 : 0;
        }

        String sql = "DELETE FROM evenimente WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate();
        }
    }

    public int count() throws SQLException {
        if (connection == null) {
            return memory.size();
        }

        try (PreparedStatement ps = connection.prepareStatement("SELECT COUNT(*) FROM evenimente");
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }

    private Eveniment mapRow(ResultSet rs) throws SQLException {
        return new Eveniment(
                rs.getInt("id"),
                rs.getString("nume"),
                rs.getString("data"),
                rs.getInt("capacitate"),
                TipBilet.valueOf(rs.getString("tip"))
        );
    }
}
