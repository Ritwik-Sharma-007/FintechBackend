package com.banking.service;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;

import com.banking.db.DatabaseConnection;


public class LedgerService {

    public static void record(Connection conn,
                              String walletId,
                              String entryType,
                              BigDecimal amount,
                              String description) throws SQLException {

        String sql = "INSERT INTO ledger_entries "
                + "(transaction_id, wallet_id, entry_type, amount, description) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, UUID.randomUUID().toString());
            ps.setString(2, walletId);
            ps.setString(3, entryType);
            ps.setBigDecimal(4, amount);
            ps.setString(5, description == null || description.isBlank() ? entryType : description);
            ps.executeUpdate();
        }
    }

    public void viewStatement(String walletId) {
        String sql = "SELECT transaction_id, entry_type, amount, description, created_at "
                + "FROM ledger_entries "
                + "WHERE wallet_id = ? "
                + "ORDER BY created_at ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, walletId);

            try (ResultSet rs = ps.executeQuery()) {
                System.out.println("\n══════════════════════════════════════════════════════════════════════════════");
                System.out.printf("  Mini Statement – Wallet: %s%n", walletId);
                System.out.println("══════════════════════════════════════════════════════════════════════════════");
                System.out.printf("%-38s %-8s %12s  %-30s  %-20s%n",
                        "Transaction ID", "Type", "Amount (₹)", "Description", "Date & Time");
                System.out.println("──────────────────────────────────────────────────────────────────────────────");

                boolean any = false;
                BigDecimal runningBalance = BigDecimal.ZERO;

                while (rs.next()) {
                    any = true;
                    String type   = rs.getString("entry_type");
                    BigDecimal amt = rs.getBigDecimal("amount");

                    if ("CREDIT".equalsIgnoreCase(type)) {
                        runningBalance = runningBalance.add(amt);
                    } else {
                        runningBalance = runningBalance.subtract(amt);
                    }

                    System.out.printf("%-38s %-8s %12.2f  %-30s  %-20s%n",
                            rs.getString("transaction_id"),
                            type,
                            amt,
                            rs.getString("description"),
                            rs.getTimestamp("created_at"));
                }

                if (!any) {
                    System.out.println("  No transactions found for this wallet.");
                } else {
                    System.out.println("──────────────────────────────────────────────────────────────────────────────");
                    System.out.printf("  Closing Balance (from ledger): ₹%.2f%n", runningBalance);
                }

                System.out.println("══════════════════════════════════════════════════════════════════════════════");
            }

        } catch (SQLException e) {
            System.err.println("❌ Could not retrieve statement: " + e.getMessage());
        }
    }
}
