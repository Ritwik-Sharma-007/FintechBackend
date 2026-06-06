package com.banking.service;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import com.banking.db.DatabaseConnection;


public class WalletService {

    public void createWallet(Connection conn, String accountId) throws SQLException {
        String walletId = generateWalletId(conn);
        String sql = "INSERT INTO wallets (wallet_id, account_id, balance) VALUES (?, ?, 0.00)";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, walletId);
            ps.setString(2, accountId);
            ps.executeUpdate();
        }
    }

    
    public void deposit(String walletId, BigDecimal amount, String description) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            System.out.println("❌ Deposit amount must be greater than ₹0.");
            return;
        }

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);

            if (!walletExists(conn, walletId)) {
                System.out.println("❌ Wallet not found: " + walletId);
                return;
            }

            updateBalance(conn, walletId, amount);
            LedgerService.record(conn, walletId, "CREDIT", amount, description);

            conn.commit();
            System.out.printf("%n✅ Deposited ₹%.2f into wallet %s.%n", amount, walletId);

        } catch (SQLException e) {
            System.err.println("❌ Deposit failed: " + e.getMessage());
        }
    }

    public void withdraw(String walletId, BigDecimal amount, String description) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            System.out.println("❌ Withdrawal amount must be greater than ₹0.");
            return;
        }

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);

            if (!walletExists(conn, walletId)) {
                System.out.println("❌ Wallet not found: " + walletId);
                return;
            }

            BigDecimal currentBalance = getBalance(conn, walletId);
            if (currentBalance.compareTo(amount) < 0) {
                System.out.printf("❌ Insufficient funds. Current balance: ₹%.2f%n", currentBalance);
                return;
            }

            updateBalance(conn, walletId, amount.negate());
            LedgerService.record(conn, walletId, "DEBIT", amount, description);

            conn.commit();
            System.out.printf("%n✅ Withdrawn ₹%.2f from wallet %s.%n", amount, walletId);

        } catch (SQLException e) {
            System.err.println("❌ Withdrawal failed: " + e.getMessage());
        }
    }

    
    public void transfer(String fromWalletId, String toWalletId, BigDecimal amount, String description) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            System.out.println("❌ Transfer amount must be greater than ₹0.");
            return;
        }
        if (fromWalletId.equalsIgnoreCase(toWalletId)) {
            System.out.println("❌ Source and destination wallets cannot be the same.");
            return;
        }

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);

            if (!walletExists(conn, fromWalletId)) {
                System.out.println("❌ Source wallet not found: " + fromWalletId);
                return;
            }
            if (!walletExists(conn, toWalletId)) {
                System.out.println("❌ Destination wallet not found: " + toWalletId);
                return;
            }

            BigDecimal senderBalance = getBalance(conn, fromWalletId);
            if (senderBalance.compareTo(amount) < 0) {
                System.out.printf("❌ Insufficient funds. Current balance: ₹%.2f%n", senderBalance);
                return;
            }

            // Debit sender
            updateBalance(conn, fromWalletId, amount.negate());
            LedgerService.record(conn, fromWalletId, "DEBIT", amount,
                    "Transfer to " + toWalletId + (description.isBlank() ? "" : " – " + description));

            // Credit receiver
            updateBalance(conn, toWalletId, amount);
            LedgerService.record(conn, toWalletId, "CREDIT", amount,
                    "Transfer from " + fromWalletId + (description.isBlank() ? "" : " – " + description));

            conn.commit();
            System.out.printf("%n✅ Transferred ₹%.2f from %s → %s.%n", amount, fromWalletId, toWalletId);

        } catch (SQLException e) {
            System.err.println("❌ Transfer failed: " + e.getMessage());
        }
    }

    public void checkBalance(String walletId) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            if (!walletExists(conn, walletId)) {
                System.out.println("❌ Wallet not found: " + walletId);
                return;
            }
            BigDecimal balance = getBalance(conn, walletId);
            System.out.printf("%n💰 Wallet %s – Current Balance: ₹%.2f%n", walletId, balance);
        } catch (SQLException e) {
            System.err.println("❌ Balance check failed: " + e.getMessage());
        }
    }

   
    public String getWalletIdForAccount(String accountId) {
        String sql = "SELECT wallet_id FROM wallets WHERE account_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, accountId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getString("wallet_id");
            }
        } catch (SQLException e) {
            System.err.println("⚠ Could not fetch wallet ID: " + e.getMessage());
        }
        return null;
    }

    
    boolean walletExists(Connection conn, String walletId) throws SQLException {
        String sql = "SELECT 1 FROM wallets WHERE wallet_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, walletId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    BigDecimal getBalance(Connection conn, String walletId) throws SQLException {
        String sql = "SELECT balance FROM wallets WHERE wallet_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, walletId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getBigDecimal("balance");
            }
        }
        return BigDecimal.ZERO;
    }

    
    private void updateBalance(Connection conn, String walletId, BigDecimal delta) throws SQLException {
        String sql = "UPDATE wallets SET balance = balance + ? WHERE wallet_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBigDecimal(1, delta);
            ps.setString(2, walletId);
            ps.executeUpdate();
        }
    }

    private String generateWalletId(Connection conn) throws SQLException {
        String sql = "SELECT MAX(wallet_id) AS max_id FROM wallets";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next() && rs.getString("max_id") != null) {
                String last = rs.getString("max_id");          // e.g. "WAL005"
                int num = Integer.parseInt(last.substring(3)); // 5
                return String.format("WAL%03d", num + 1);      // "WAL006"
            }
        }
        return "WAL001";
    }
}
