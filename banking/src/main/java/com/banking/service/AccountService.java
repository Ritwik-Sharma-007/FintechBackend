package com.banking.service;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import com.banking.db.DatabaseConnection;


public class AccountService {

    private final WalletService walletService = new WalletService();

    
    
    public void createAccount(String name, String phone) {
        String accountId = generateAccountId();
        String sql = "INSERT INTO accounts (account_id, account_holder, phone) VALUES (?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);                          // start transaction

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, accountId);
                ps.setString(2, name.trim());
                ps.setString(3, (phone == null || phone.isBlank()) ? null : phone.trim());
                ps.executeUpdate();
            }

            
            walletService.createWallet(conn, accountId);

            conn.commit();

            System.out.println("\n✅ Account created successfully!");
            System.out.println("   Account ID : " + accountId);
            System.out.println("   Wallet ID  : " + walletService.getWalletIdForAccount(accountId));

        } catch (SQLException e) {
            System.err.println("❌ Failed to create account: " + e.getMessage());
        }
    }

    public void listAccounts() {
        String sql = "SELECT account_id, account_holder, phone, created_at FROM accounts ORDER BY created_at";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement  st   = conn.createStatement();
             ResultSet  rs   = st.executeQuery(sql)) {

            System.out.println("\n──────────────────────────────────────────────────────");
            System.out.printf("%-12s %-25s %-15s %-20s%n",
                    "Account ID", "Name", "Phone", "Created At");
            System.out.println("──────────────────────────────────────────────────────");

            boolean any = false;
            while (rs.next()) {
                any = true;
                System.out.printf("%-12s %-25s %-15s %-20s%n",
                        rs.getString("account_id"),
                        rs.getString("account_holder"),
                        rs.getString("phone") == null ? "N/A" : rs.getString("phone"),
                        rs.getTimestamp("created_at"));
            }
            if (!any) System.out.println("  No accounts found.");
            System.out.println("──────────────────────────────────────────────────────");

        } catch (SQLException e) {
            System.err.println("❌ Could not list accounts: " + e.getMessage());
        }
    }

    public void deleteAccount(String accountId) {
        String getWalletSql= "SELECT wallet_id FROM wallets WHERE account_id=?";
        String deleteLedgerSql= "DELETE FROM ledger_entries WHERE wallet_id=?";
        String deleteWalletSql= "DELETE FROM wallets WHERE account_id=?";
        String deleteAccountSql= "DELETE FROM accounts WHERE account_id=?";

        try(Connection conn = DatabaseConnection.getConnection()){
            conn.setAutoCommit(false);

            String walletId;
            try(PreparedStatement ps= conn.prepareStatement(getWalletSql)){
                ps.setString(1, accountId);
                try(ResultSet rs= ps.executeQuery()){
                    if(rs.next()){
                        walletId=rs.getString("wallet_id");
                    }else{
                        System.out.println("❌ Account not found: "+ accountId);
                        return;
                    }
                    }
                }
                String balanceSql= "SELECT balance FROM wallets WHERE wallet_id=?";
                try(PreparedStatement ps= conn.prepareStatement(balanceSql)){
                    ps.setString(1, walletId);
                    try(ResultSet rs= ps.executeQuery()){
                        if(rs.next()){
                            BigDecimal balance = rs.getBigDecimal("balance");
                            if(balance.compareTo(BigDecimal.ZERO)!=0){
                                System.out.println("❌ Cannot delete account with non-zero balance: ₹"+ balance);
                                return;
                            }
                        }
                    }
                }
                try (PreparedStatement ps = conn.prepareStatement(deleteLedgerSql)) {
            ps.setString(1, walletId);
            ps.executeUpdate();
        }

        try (PreparedStatement ps = conn.prepareStatement(deleteWalletSql)) {
            ps.setString(1, accountId);
            ps.executeUpdate();
        }
        try (PreparedStatement ps = conn.prepareStatement(deleteAccountSql)) {
            ps.setString(1, accountId);
            ps.executeUpdate();
        }

        conn.commit();
        System.out.println("✅ Account " + accountId + " deleted successfully.");

    } 
    catch (SQLException e) 
    {
        System.err.println("❌ Failed to delete account: " + e.getMessage());
    }

    }
        
    
    
    private String generateAccountId() {
        String sql = "SELECT MAX(account_id) AS max_id FROM accounts";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement  st   = conn.createStatement();
             ResultSet  rs   = st.executeQuery(sql)) {

            if (rs.next() && rs.getString("max_id") != null) {
                String last = rs.getString("max_id");          
                int num = Integer.parseInt(last.substring(3)); 
                return String.format("ACC%03d", num + 1);      
            }
        } catch (SQLException e) {
            System.err.println("⚠ Could not determine next account ID: " + e.getMessage());
        }
        return "ACC001";
    }
}
