package com.pao.laboratory12.service;

import com.pao.laboratory12.util.DatabaseConnection;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class LibraryService {
    private static LibraryService instance;

    private LibraryService() {
    }

    public static LibraryService getInstance() {
        if (instance == null) {
            instance = new LibraryService();
        }
        return instance;
    }

    private Connection getConn() throws SQLException, IOException {
        return DatabaseConnection.getInstance().getConnection();
    }

    public long borrowBook(long readerId, long bookId) throws SQLException, IOException {
        Connection conn = getConn();
        conn.setAutoCommit(false);
        try {
            String checkSql = "SELECT available FROM book WHERE id = ?";
            try (PreparedStatement ps = conn.prepareStatement(checkSql)) {
                ps.setLong(1, bookId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new SQLException("Cartea nu exista.");
                    }
                    if (rs.getInt("available") == 0) {
                        throw new SQLException("Cartea nu este disponibila.");
                    }
                }
            }

            long loanId;
            String insertSql = "INSERT INTO loan (book_id, reader_id, loan_date) VALUES (?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setLong(1, bookId);
                ps.setLong(2, readerId);
                ps.setString(3, LocalDate.now().toString());
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    keys.next();
                    loanId = keys.getLong(1);
                }
            }

            try (PreparedStatement ps = conn.prepareStatement("UPDATE book SET available = 0 WHERE id = ?")) {
                ps.setLong(1, bookId);
                ps.executeUpdate();
            }

            conn.commit();
            return loanId;
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
        }
    }

    public void returnBook(long loanId) throws SQLException, IOException {
        Connection conn = getConn();
        conn.setAutoCommit(false);
        try {
            long bookId;
            try (PreparedStatement ps = conn.prepareStatement("SELECT book_id FROM loan WHERE id = ?")) {
                ps.setLong(1, loanId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new SQLException("Imprumutul nu exista.");
                    }
                    bookId = rs.getLong("book_id");
                }
            }

            try (PreparedStatement ps = conn.prepareStatement("UPDATE loan SET return_date = ? WHERE id = ?")) {
                ps.setString(1, LocalDate.now().toString());
                ps.setLong(2, loanId);
                ps.executeUpdate();
            }

            try (PreparedStatement ps = conn.prepareStatement("UPDATE book SET available = 1 WHERE id = ?")) {
                ps.setLong(1, bookId);
                ps.executeUpdate();
            }

            conn.commit();
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
        }
    }

    public List<String> getActiveLoansWithDetails() throws SQLException, IOException {
        String sql = "SELECT l.id AS loan_id, b.title AS book_title, r.name AS reader_name, l.loan_date "
                + "FROM loan l "
                + "JOIN book b ON l.book_id = b.id "
                + "JOIN reader r ON l.reader_id = r.id "
                + "WHERE l.return_date IS NULL "
                + "ORDER BY l.loan_date DESC";
        return queryLines(sql, "Loan#%d | '%s' -> %s | din %s");
    }

    public List<String> getTopBorrowedBooksWithAuthor() throws SQLException, IOException {
        String sql = "SELECT b.title AS book_title, a.name AS reader_name, COUNT(l.id) AS loan_id, '' AS loan_date "
                + "FROM book b "
                + "JOIN author a ON b.author_id = a.id "
                + "LEFT JOIN loan l ON l.book_id = b.id "
                + "GROUP BY b.id, b.title, a.name "
                + "ORDER BY loan_id DESC";
        List<String> lines = new ArrayList<>();
        try (PreparedStatement ps = getConn().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lines.add("'" + rs.getString("book_title") + "' de " + rs.getString("reader_name")
                        + " - " + rs.getLong("loan_id") + " imprumuturi");
            }
        }
        return lines;
    }

    public List<String> getLoansCountPerReader() throws SQLException, IOException {
        String sql = "SELECT r.name AS reader_name, COUNT(l.id) AS loan_id, '' AS book_title, '' AS loan_date "
                + "FROM reader r "
                + "LEFT JOIN loan l ON l.reader_id = r.id "
                + "GROUP BY r.id, r.name "
                + "ORDER BY loan_id DESC";
        List<String> lines = new ArrayList<>();
        try (PreparedStatement ps = getConn().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lines.add(rs.getString("reader_name") + ": " + rs.getLong("loan_id") + " imprumuturi");
            }
        }
        return lines;
    }

    private List<String> queryLines(String sql, String format) throws SQLException, IOException {
        List<String> lines = new ArrayList<>();
        try (PreparedStatement ps = getConn().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lines.add(String.format(format,
                        rs.getLong("loan_id"),
                        rs.getString("book_title"),
                        rs.getString("reader_name"),
                        rs.getString("loan_date")));
            }
        }
        return lines;
    }
}
