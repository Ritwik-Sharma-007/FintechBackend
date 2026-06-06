package com.banking.menu;

import java.math.BigDecimal;
import java.util.Scanner;

import com.banking.service.AccountService;
import com.banking.service.LedgerService;
import com.banking.service.WalletService;

public class MainMenu {

    private static final AccountService accountService = new AccountService();
    private static final WalletService walletService  = new WalletService();
    private static final LedgerService ledgerService  = new LedgerService();
    private static final Scanner scanner= new Scanner(System.in);

    public static void main(String[] args) {
        try (scanner) {
            printBanner();
            
            boolean running = true;
            while (running) {
                printMenu();
                int choice = readInt("Enter your choice: ");
                
                switch (choice) {
                    case 1  -> handleCreateAccount();
                    case 2  -> handleDeposit();
                    case 3  -> handleWithdraw();
                    case 4  -> handleCheckBalance();
                    case 5  -> handleViewStatement();
                    case 6  -> handleTransfer();
                    case 7  -> accountService.listAccounts();
                    case 8  -> handleDeleteAccount();
                    case 0  -> { running = false; System.out.println("\n👋 Thank you for using Mini Bank. Goodbye!\n"); }
                    default -> System.out.println("⚠  Invalid option. Please try again.");
                }
            }
        }
    }


    private static void handleCreateAccount() {
        System.out.println("\n─── Create New Account ───────────────────────");
        String name  = readString("Full Name       : ");
        String phone = readString("Phone (optional): ");
        accountService.createAccount(name, phone);
    }

    private static void handleDeposit() {
        System.out.println("\n─── Deposit Funds ────────────────────────────");
        String     walletId = readString("Wallet ID   : ");
        BigDecimal amount   = readBigDecimal("Amount (₹)  : ");
        String     desc     = readString("Description : ");
        walletService.deposit(walletId, amount, desc);
    }

    private static void handleWithdraw() {
        System.out.println("\n─── Withdraw Funds ───────────────────────────");
        String     walletId = readString("Wallet ID   : ");
        BigDecimal amount   = readBigDecimal("Amount (₹)  : ");
        String     desc     = readString("Description : ");
        walletService.withdraw(walletId, amount, desc);
    }

    private static void handleCheckBalance() {
        System.out.println("\n─── Check Balance ────────────────────────────");
        String walletId = readString("Wallet ID: ");
        walletService.checkBalance(walletId);
    }

    private static void handleViewStatement() {
        System.out.println("\n─── View Statement ───────────────────────────");
        String walletId = readString("Wallet ID: ");
        ledgerService.viewStatement(walletId);
    }

    private static void handleTransfer() {
        System.out.println("\n─── Transfer Funds ───────────────────────────");
        String     fromWallet = readString("From Wallet ID  : ");
        String     toWallet   = readString("To Wallet ID    : ");
        BigDecimal amount     = readBigDecimal("Amount (₹)      : ");
        String     desc       = readString("Description     : ");
        walletService.transfer(fromWallet, toWallet, amount, desc);
    }


    private static void printBanner() {
        System.out.println("\n╔══════════════════════════════════════╗");
        System.out.println("║       🏦  MINI BANKING SYSTEM  🏦     ║");
        System.out.println("╚══════════════════════════════════════╝");
    }

    private static void printMenu() {
        System.out.println("\n┌──────────────────────────────────────┐");
        System.out.println("│              MAIN MENU               │");
        System.out.println("├──────────────────────────────────────┤");
        System.out.println("│  1. Create Account                   │");
        System.out.println("│  2. Deposit Funds                    │");
        System.out.println("│  3. Withdraw Funds                   │");
        System.out.println("│  4. Check Balance                    │");
        System.out.println("│  5. View Statement                   │");
        System.out.println("│  6. Transfer Funds                   │");
        System.out.println("│  7. List All Accounts                │");
        System.out.println("│  8. Delete Account                   │");
        System.out.println("│  0. Exit                             │");
        System.out.println("└──────────────────────────────────────┘");
    }

    private static String readString(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            if (!line.isEmpty()) return line;
            System.out.println("   ⚠ Input cannot be empty. Try again.");
        }
    }

    private static void handleDeleteAccount() {
    System.out.println("\n─── Delete Account ───────────────────────────");
    String accountId = readString("Account ID: ");
    accountService.deleteAccount(accountId);
}

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("   ⚠ Please enter a valid number.");
            }
        }
    }

    private static BigDecimal readBigDecimal(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                BigDecimal val = new BigDecimal(scanner.nextLine().trim());
                if (val.compareTo(BigDecimal.ZERO) > 0) return val;
                System.out.println("   ⚠ Amount must be greater than 0.");
            } catch (NumberFormatException e) {
                System.out.println("   ⚠ Please enter a valid amount (e.g. 500 or 1250.75).");
            }
        }
    }
}
