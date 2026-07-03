

package vu.qn2.exceptions;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;


 
public class QN2Exceptions {

    // ==================== PART A: mystery() method ====================
   
    public static int mystery() {
        int x = 1;
        try {
            x = 2;
            return x;           // Saves 2 as return value
        } finally {
            x = 3;
            System.out.println("finally: x = " + x);
            return x;           // OVERRIDES the saved return value!
        }
    }
    
    // ==================== PART B: risky() method ====================
    
   
    public static int risky(int n) {
        try {
            int result = 10 / n;
            return result;
        } catch (ArithmeticException e) {
            System.out.println("Caught: " + e.getMessage());
            return -1;
        } finally {
            System.out.println("finally runs");
        }
    }
    
    // ==================== PART C: Custom Checked Exception ====================
    
    
    public static class InsufficientFundsException extends Exception {
        private double requestedAmount;
        private double availableBalance;
        
        public InsufficientFundsException(double requestedAmount, double availableBalance) {
            super("Insufficient funds: requested UGX " + requestedAmount 
                  + " but available balance is UGX " + availableBalance);
            this.requestedAmount = requestedAmount;
            this.availableBalance = availableBalance;
        }
        
        public double getRequestedAmount() { 
            return requestedAmount; 
        }
        
        public double getAvailableBalance() { 
            return availableBalance; 
        }
    }
    
    /**
     * Payment account demonstrating checked exception in withdraw method.
     */
    public static class PaymentAccount {
        private String accountNumber;
        private double balance;
        
        public PaymentAccount(String accountNumber, double initialBalance) {
            this.accountNumber = accountNumber;
            this.balance = initialBalance;
        }
      
        public void withdraw(double amount) throws InsufficientFundsException {
            if (amount <= 0) {
                throw new IllegalArgumentException("Amount must be positive");
            }
            if (amount > balance) {
                throw new InsufficientFundsException(amount, balance);
            }
            balance -= amount;
            System.out.println("Withdrawn UGX " + amount + ". New balance: UGX " + balance);
        }
        
        public double getBalance() { 
            return balance; 
        }
        
        public String getAccountNumber() { 
            return accountNumber; 
        }
    }
    
    // ==================== PART D: Try-with-Resources ====================
    
   
    public static void readFileLeaky(String filename) throws IOException {
        BufferedReader reader = new BufferedReader(new FileReader(filename));
        String line = reader.readLine();
        System.out.println(line);
        reader.close();  // If exception above, this never runs!
    }
    
    
    public static void readFileSafely(String filename) {
        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            String line = reader.readLine();
            System.out.println("First line: " + line);
        } catch (IOException e) {
            System.err.println("Error reading file: " + e.getMessage());
        }
    }
    
    // ==================== MAIN: Demonstration of All Parts ====================
    
    public static void main(String[] args) {
        
        // ---------- PART A ----------
        System.out.println("========================================");
        System.out.println("       PART A: mystery()");
        System.out.println("========================================");
        int resultA = mystery();
        System.out.println("Returned value: " + resultA);
        System.out.println("Explanation: finally block's return overrides try's return.\n");
        
        // ---------- PART B ----------
        System.out.println("========================================");
        System.out.println("       PART B: risky(0)");
        System.out.println("========================================");
        int resultB1 = risky(0);
        System.out.println("Returned value: " + resultB1 + "\n");
        
        System.out.println("========================================");
        System.out.println("       PART B: risky(2)");
        System.out.println("========================================");
        int resultB2 = risky(2);
        System.out.println("Returned value: " + resultB2 + "\n");
        
        // ---------- PART C ----------
        System.out.println("========================================");
        System.out.println("       PART C: Checked Exception Demo");
        System.out.println("========================================");
        PaymentAccount account = new PaymentAccount("PA-001", 100000.0);
        
        // Successful withdrawal
        try {
            account.withdraw(30000.0);
        } catch (InsufficientFundsException e) {
            System.out.println(e.getMessage());
        }
        
        // Failed withdrawal - insufficient funds (checked exception caught)
        try {
            account.withdraw(100000.0);
        } catch (InsufficientFundsException e) {
            System.out.println("ERROR: " + e.getMessage());
            System.out.println("Requested: UGX " + e.getRequestedAmount());
            System.out.println("Available: UGX " + e.getAvailableBalance());
        }
        
        System.out.println("\n--- Checked vs Unchecked Summary ---");
        System.out.println("CHECKED (InsufficientFundsException):");
        System.out.println("  - Extends Exception (not RuntimeException)");
        System.out.println("  - Compiler FORCES handling via try-catch or throws");
        System.out.println("  - Used for recoverable business logic errors");
        System.out.println("UNCHECKED (IllegalArgumentException):");
        System.out.println("  - Extends RuntimeException");
        System.out.println("  - Compiler does NOT force handling");
        System.out.println("  - Used for programming errors\n");
        
        // ---------- PART D ----------
        System.out.println("========================================");
        System.out.println("       PART D: Try-with-Resources");
        System.out.println("========================================");
        
        // Create a test file for demonstration
        try {
            FileWriter writer = new FileWriter("test_data.txt");
            writer.write("Hello from Victoria University OOP Exam!");
            writer.close();
            
            readFileSafely("test_data.txt");
            System.out.println("(BufferedReader automatically closed by try-with-resources)");
            
            // Clean up test file
            new java.io.File("test_data.txt").delete();
            
        } catch (IOException e) {
            System.err.println("Setup error: " + e.getMessage());
        }
        
        System.out.println("\n========================================");
        System.out.println("           ALL TESTS COMPLETE");
        System.out.println("========================================");
    }
}