package com.passos.auth.infrastructure.database;

import com.passos.auth.domain.AuthRepository;
import com.passos.auth.domain.PlayerCredentials;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Optional;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;

public class SQLiteAuthRepository implements AuthRepository {

    private final String jdbcUrl;
    private final Logger logger;

    public SQLiteAuthRepository(File dataFolder, Logger logger) {
        this.logger = logger;
        if (!dataFolder.exists()) {
            dataFolder.mkdirs();
        }
        File databaseFile = new File(dataFolder, "auth.db");
        this.jdbcUrl = "jdbc:sqlite:" + databaseFile.getAbsolutePath();
        initDatabase();
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(jdbcUrl);
    }

    private void initDatabase() {
        String createTableSql = "CREATE TABLE IF NOT EXISTS players (" +
                "uuid VARCHAR(36) PRIMARY KEY, " +
                "password_hash VARCHAR(255) NOT NULL" +
                ");";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(createTableSql);
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Falha ao inicializar banco de dados SQLite", e);
            throw new RuntimeException("Falha ao inicializar banco de dados", e);
        }
    }

    @Override
    public void save(PlayerCredentials credentials) {
        String sql = "INSERT OR REPLACE INTO players(uuid, password_hash) VALUES(?, ?)";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, credentials.getPlayerUuid().toString());
            pstmt.setString(2, credentials.getPasswordHash());
            pstmt.executeUpdate();
            
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erro ao salvar credenciais do jogador " + credentials.getPlayerUuid(), e);
            throw new RuntimeException("Falha ao salvar credenciais", e);
        }
    }

    @Override
    public Optional<PlayerCredentials> findByUuid(UUID playerUuid) {
        String sql = "SELECT password_hash FROM players WHERE uuid = ?";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, playerUuid.toString());
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    String hash = rs.getString("password_hash");
                    return Optional.of(new PlayerCredentials(playerUuid, hash));
                }
            }
            
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erro ao buscar credenciais do jogador " + playerUuid, e);
        }
        
        return Optional.empty();
    }
}
