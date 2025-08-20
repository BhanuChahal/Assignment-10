package com.hdfc.minibank;

import com.hdfc.minibank.accounts.Account;
import com.hdfc.minibank.accounts.CurrentAccount;
import com.hdfc.minibank.accounts.SavingsAccount;
import com.hdfc.minibank.enums.TransactionType;
import com.hdfc.minibank.exceptions.InsufficientBalanceException;
import com.hdfc.minibank.exceptions.InvalidAccountException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.*;

import static java.util.stream.Collectors.toList;

public class Main {
    
    private static final Map<String, Customer> CUSTOMERS = new HashMap<>();
    private static final Map<String, Account> ACCOUNTS = new HashMap<>();

    // MENU
    public static void main(String[] args) {
        System.out.println("=== HDFC Mini Bank – Java Training Project ===");
        System.out.println("Welcome to the Banking Application!");

        Scanner sc = new Scanner(System.in);
        while (true) {
            printMenu();
            String choice = sc.nextLine().trim();
            switch (choice) {
                case "1": registerCustomerInteractive(sc); break;
                case "2": createAccountInteractive(sc); break;
                case "3": performTransactionsInteractive(sc); break;
                case "4": viewAccountDetailsInteractive(sc); break;
                case "5": viewTransactionHistoryInteractive(sc); break;
                case "6": simulateConcurrentTransfers(); break;
                case "7": runDemoMode(); break;
                case "8": System.out.println("Goodbye!"); return;
                default: System.out.println("Invalid option.");
            }
        }
    }

    private static void printMenu() {
        System.out.println("\n=== Main Menu ===");
        System.out.println("1. Register New Customer");
        System.out.println("2. Create Account");
        System.out.println("3. Perform Transactions");
        System.out.println("4. View Account Details");
        System.out.println("5. View Transaction History");
        System.out.println("6. Simulate Concurrent Transfers");
        System.out.println("7. Demo Mode (Complete Flow)");
        System.out.println("8. Exit");
        System.out.print("Choose: ");
    }

    //  INTERACTIVE
    private static void registerCustomerInteractive(Scanner sc) {
        try {
            System.out.print("Customer ID: "); String id = sc.nextLine();
            System.out.print("Name: "); String name = sc.nextLine();
            System.out.print("Email: "); String email = sc.nextLine();
            System.out.print("Phone: "); String phone = sc.nextLine();
            System.out.print("DOB (yyyy-mm-dd): "); LocalDate dob = LocalDate.parse(sc.nextLine());
            Customer c = new Customer(id, name, email, phone, dob);
            CUSTOMERS.put(id, c);
            System.out.println("Customer registered: " + c);
        } catch (Exception e) {
            System.out.println("Failed: " + e.getMessage());
        }
    }

    private static void createAccountInteractive(Scanner sc) {
        try {
            System.out.print("Customer ID: "); String cid = sc.nextLine();
            ensureCustomer(cid);
            System.out.print("Type (SAVINGS/CURRENT): "); String t = sc.nextLine().toUpperCase();
            System.out.print("Initial Balance: "); BigDecimal bal = new BigDecimal(sc.nextLine());
            String accNo = genAccNo();
            Account acc = "SAVINGS".equals(t)
                    ? new SavingsAccount(accNo, cid, bal)
                    : new CurrentAccount(accNo, cid, bal);
            ACCOUNTS.put(accNo, acc);
            System.out.println("Account created: " + acc);
        } catch (Exception e) {
            System.out.println("Failed: " + e.getMessage());
        }
    }

    private static void performTransactionsInteractive(Scanner sc) {
        try {
            System.out.print("Account No: "); Account acc = getAccount(sc.nextLine());
            System.out.print("Action (D/W): "); String a = sc.nextLine().toUpperCase();
            System.out.print("Amount: "); BigDecimal amt = new BigDecimal(sc.nextLine());
            if ("D".equals(a)) acc.deposit(amt); else acc.withdraw(amt);
            System.out.println("Done. New balance: " + acc.getBalance());
        } catch (Exception e) {
            System.out.println("Failed: " + e.getMessage());
        }
    }

    private static void viewAccountDetailsInteractive(Scanner sc) {
        try {
            System.out.print("Account No: "); Account acc = getAccount(sc.nextLine());
            System.out.println(acc);
            System.out.println("Interest: " + acc.calculateInterest());
        } catch (Exception e) { System.out.println(e.getMessage()); }
    }

    private static void viewTransactionHistoryInteractive(Scanner sc) {
        try {
            System.out.print("Account No: "); Account acc = getAccount(sc.nextLine());
            List<Transaction> list = acc.getTransactions().stream()
                    .sorted(Comparator.comparing(Transaction::getTimestamp))
                    .collect(toList());
            list.forEach(System.out::println);
        } catch (Exception e) { System.out.println(e.getMessage()); }
    }

    // DEMO MODE
    private static void runDemoMode() {
        System.out.println("\n=== Demo Mode – Complete Banking Flow ===");

        System.out.println("1. Registering customers...");
        registerDemoCustomers();
        System.out.println("✓ Customers registered successfully");

        System.out.println("2. Creating accounts...");
        createDemoAccounts();
        System.out.println("✓ Accounts created successfully");

        System.out.println("3. Performing transactions...");
        try {
            // deposit
            Account s = anySavings();
            s.deposit(new BigDecimal("1000"));
            // withdrawal
            s.withdraw(new BigDecimal("200"));
            // transfer s -> c
            Account c = anyCurrent();
            transferThreadSafe(s, c, new BigDecimal("800"));
            System.out.println("✓ Deposit successful\n✓ Withdrawal successful\n✓ Transfer successful");
        } catch (Exception e) {
            System.out.println("Transaction failed: " + e.getMessage());
        }

        System.out.println("4. Account details:");
        Account s = anySavings(); Account c = anyCurrent();
        System.out.println("Savings Account: " + s.getBalance() + " (Interest: " + s.calculateInterest() + ")");
        System.out.println("Current Account: " + c.getBalance() + " (Interest: " + c.calculateInterest() + ")");

        System.out.println("5. Transaction history (using Java 8 Streams):");
        s.getTransactions().stream()
                .filter(t -> t.getAccountNo().equals(s.getAccountNo()))
                .sorted(Comparator.comparing(Transaction::getTimestamp))
                .forEach(t -> System.out.println(t.getType().getDisplay() + " - " + t.getAmount() + " at " + t.getTimestamp()));

        System.out.println("6. Demonstrating polymorphism:");
        System.out.println("SavingsAccount – Min Balance: 1000.00, Interest Rate: 4.5%");
        System.out.println("CurrentAccount – Min Balance: 0.00, Interest Rate: 0.0%");

        System.out.println("\n=== Demo completed successfully! ===");
        System.out.println("All Java concepts demonstrated: OOPs, Inheritance, Polymorphism, Collections, Streams, Lambdas, Exception Handling, Concurrency!");
    }

    // CONCURRENCY EXAMPLE
    private static void simulateConcurrentTransfers() {
        System.out.println("Simulating concurrent transfers...");
        Account s = anySavings();
        Account c = anyCurrent();

        ExecutorService pool = Executors.newFixedThreadPool(5);
        List<Callable<Boolean>> tasks = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            tasks.add(() -> transferThreadSafe(s, c, new BigDecimal("10")));
        }
        try {
            for (Future<Boolean> f : pool.invokeAll(tasks)) { f.get(5, TimeUnit.SECONDS); }
            System.out.println("Concurrent transfers done. Balances:");
            System.out.println(s.getAccountNo() + ": " + s.getBalance());
            System.out.println(c.getAccountNo() + ": " + c.getBalance());
        } catch (Exception e) {
            System.out.println("Concurrency demo failed: " + e.getMessage());
        } finally {
            pool.shutdown();
        }
    }

    //  To avoid deadlock
    private static boolean transferThreadSafe(Account from, Account to, BigDecimal amount)
            throws InvalidAccountException, InsufficientBalanceException {
        if (from == null || to == null) throw new InvalidAccountException("Invalid accounts");
        Object first = from.getAccountNo().compareTo(to.getAccountNo()) < 0 ? from : to;
        Object second = first == from ? to : from;

        synchronized (first) {
            synchronized (second) {
                from.withdraw(amount);
                to.deposit(amount);
                // record cross entries
                from.getTransactions().add(new Transaction("TX-" + UUID.randomUUID(),
                        from.getAccountNo(), TransactionType.TRANSFER_OUT, amount, LocalDateTime.now(), "to " + to.getAccountNo()));
                to.getTransactions().add(new Transaction("TX-" + UUID.randomUUID(),
                        to.getAccountNo(), TransactionType.TRANSFER_IN, amount, LocalDateTime.now(), "from " + from.getAccountNo()));
                return true;
            }
        }
    }

    //  HELPERS
    private static void registerDemoCustomers() {
        CUSTOMERS.put("CUST001", new Customer("CUST001", "Asha", "asha@example.com", "9876543210", LocalDate.of(1999,1,15)));
        CUSTOMERS.put("CUST002", new Customer("CUST002", "Ravi", "ravi@example.com", "9876501234", LocalDate.of(1998,5,20)));
    }

    private static void createDemoAccounts() {
        ACCOUNTS.putIfAbsent("ACC1001", new SavingsAccount("ACC1001", "CUST001", new BigDecimal("5000")));
        ACCOUNTS.putIfAbsent("ACC1002", new CurrentAccount("ACC1002", "CUST002", new BigDecimal("1500")));
    }

    private static Account getAccount(String accNo) throws InvalidAccountException {
        Account a = ACCOUNTS.get(accNo);
        if (a == null) throw new InvalidAccountException("Account not found: " + accNo);
        return a;
    }

    private static void ensureCustomer(String id) throws InvalidAccountException {
        if (!CUSTOMERS.containsKey(id)) throw new InvalidAccountException("Customer not found: " + id);
    }

    private static String genAccNo() {
        return "ACC" + (1000 + ACCOUNTS.size() + 1);
    }

    private static Account anySavings() {
        return ACCOUNTS.values().stream().filter(a -> a instanceof SavingsAccount).findFirst()
                .orElseGet(() -> { Account a = new SavingsAccount("ACC1999","CUST001", new BigDecimal("5000")); ACCOUNTS.put(a.getAccountNo(), a); return a; });
    }
    private static Account anyCurrent() {
        return ACCOUNTS.values().stream().filter(a -> a instanceof CurrentAccount).findFirst()
                .orElseGet(() -> { Account a = new CurrentAccount("ACC2000","CUST002", new BigDecimal("2000")); ACCOUNTS.put(a.getAccountNo(), a); return a; });
    }
}