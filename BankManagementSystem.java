import java.util.*;

// ---------- Main class: runs the menu-driven Bank Management System ----------
public class BankManagementSystem {

    private static Bank bank = Bank.getInstance();  // Singleton instance

    public static void main(String[] args) {
        System.out.println("=====================================================");
        System.out.println("      WELCOME TO JAVA BANK MANAGEMENT SYSTEM");
        System.out.println("=====================================================");

        boolean running = true;
        while (running) {
            printMenu();
            int choice = SafeInput.readInt("Enter your choice: ");

            switch (choice) {
                case 1: openNewAccount(); break;
                case 2: depositMoney(); break;
                case 3: withdrawMoney(); break;
                case 4: checkBalance(); break;
                case 5: viewTransactionHistory(); break;
                case 6: applyForLoan(); break;
                case 7: repayLoan(); break;
                case 8: createFixedDeposit(); break;
                case 9: viewFDMaturity(); break;
                case 10: calculateSavingsInterest(); break;
                case 11: transferMoney(); break;
                case 12: searchAccount(); break;
                case 13: viewAllAccountsSorted(); break;
                case 14: generateToken(); break;
                case 15: serveToken(); break;
                case 16: viewTokenQueue(); break;
                case 17: updateProfile(); break;
                case 0:
                    System.out.println("Thank you for using Bank Management System. Goodbye!");
                    running = false;
                    break;
                default:
                    System.out.println(">> Invalid choice! Please select a valid menu option (0-17).");
            }
            System.out.println(); // spacing
        }
    }

    private static void printMenu() {
        System.out.println("-----------------------------------------------------");
        System.out.println("1.  Open New Account (Savings / Current / Joint)");
        System.out.println("2.  Deposit Money");
        System.out.println("3.  Withdraw Money");
        System.out.println("4.  Check Balance");
        System.out.println("5.  View Transaction History");
        System.out.println("6.  Apply for Loan (Eligibility Test)");
        System.out.println("7.  Repay Loan");
        System.out.println("8.  Create Fixed Deposit");
        System.out.println("9.  View Fixed Deposit Maturity Value");
        System.out.println("10. Calculate / Credit Savings Interest");
        System.out.println("11. Transfer Money to Another Account");
        System.out.println("12. Search Account (by AccNo / Name)");
        System.out.println("13. View All Accounts (Sorted)");
        System.out.println("14. Generate Token (Queue)");
        System.out.println("15. Serve Next Token");
        System.out.println("16. View Token Queue");
        System.out.println("17. Update Profile (Name / Age / PIN / Account Type)");
        System.out.println("0.  Exit");
        System.out.println("-----------------------------------------------------");
    }

    // ---------- Helper: validate account + pin login, retries until correct or user cancels ----------
    private static Account authenticateAccount() {
        Account acc = null;
        while (acc == null) {
            String accNo = SafeInput.readNonEmptyString("Enter Account Number (or 0 to cancel): ");
            if (accNo.equals("0")) {
                System.out.println(">> Cancelled. Returning to main menu.");
                return null;
            }
            acc = bank.findByAccNo(accNo);
            if (acc == null) {
                System.out.println(">> No account found with Account Number: " + accNo + ". Please try again.");
            }
        }

        int attempts = 0;
        while (attempts < 3) {
            int pin = SafeInput.readPin("Enter 4-digit PIN: ");
            if (pin == acc.getPin()) {
                return acc;
            } else {
                attempts++;
                System.out.println(">> Incorrect PIN! Attempts left: " + (3 - attempts));
            }
        }
        System.out.println(">> Too many incorrect attempts. Returning to main menu.");
        return null;
    }

    private static void openNewAccount() {
        System.out.println("---- Open New Account ----");
        String name = SafeInput.readAlphaString("Enter Customer Name: ");
        int age = SafeInput.readAge("Enter Age (18-120): ");
        int pin = SafeInput.readPin("Set 4-digit PIN: ");
        String type = SafeInput.readAccountType("Enter Account Type (SAVINGS/CURRENT/JOINT): ");

        String jointHolderAccNo = null;
        if (type.equals("JOINT")) {
            jointHolderAccNo = SafeInput.readNonEmptyString(
                    "Enter the existing Account Number to link this Joint account with: ");
            if (!bank.accountExists(jointHolderAccNo)) {
                System.out.println(">> No existing account found with Account Number: " + jointHolderAccNo);
                System.out.println(">> A Joint account can only be linked to an account that already exists in the bank.");
                return;
            }
        }

        Account acc = bank.openAccount(name, pin, age, type, jointHolderAccNo);
        if (acc == null) {
            System.out.println(">> Account creation failed. Please verify age (18-120) and joint account details.");
            return;
        }
        System.out.println(">> Account Created Successfully!");
        System.out.println(acc);
    }

    private static void depositMoney() {
        System.out.println("---- Deposit Money ----");
        Account acc = authenticateAccount();
        if (acc == null) return;

        double amount = SafeInput.readPositiveDouble("Enter amount to deposit: ");
        acc.deposit(amount);
        System.out.println(">> Deposit successful! New Balance: " + acc.getBalance());
    }

    private static void withdrawMoney() {
        System.out.println("---- Withdraw Money ----");
        Account acc = authenticateAccount();
        if (acc == null) return;

        double amount = SafeInput.readPositiveDouble("Enter amount to withdraw: ");
        boolean success = acc.withdraw(amount);
        if (success) {
            System.out.println(">> Withdrawal successful! New Balance: " + acc.getBalance());
        } else {
            System.out.println(">> Insufficient balance! Current Balance: " + acc.getBalance());
        }
    }

    private static void checkBalance() {
        System.out.println("---- Check Balance ----");
        Account acc = authenticateAccount();
        if (acc == null) return;
        System.out.println(">> Current Balance: " + acc.getBalance());
    }

    private static void viewTransactionHistory() {
        System.out.println("---- Transaction History ----");
        Account acc = authenticateAccount();
        if (acc == null) return;

        Stack<String> history = acc.getTransactionHistory();
        if (history.isEmpty()) {
            System.out.println(">> No transactions yet.");
            return;
        }

        // Show latest transaction first (Stack behavior) without destroying data
        Stack<String> temp = new Stack<>();
        temp.addAll(history);
        System.out.println("---- Transactions (Most Recent First) ----");
        while (!temp.isEmpty()) {
            System.out.println(temp.pop());
        }
    }

    private static void applyForLoan() {
        System.out.println("---- Loan Application ----");
        Account acc = authenticateAccount();
        if (acc == null) return;

        if (acc.isHasLoan()) {
            System.out.println(">> This account already has an active loan of: " + acc.getLoanAmount());
            return;
        }

        double income = SafeInput.readPositiveDouble("Enter your Monthly Income: ");
        int age = SafeInput.readInt("Enter your Age: ");
        while (age <= 0 || age > 100) {
            System.out.println(">> Invalid age! Please enter a realistic age.");
            age = SafeInput.readInt("Enter your Age: ");
        }
        double requestedLoan = SafeInput.readPositiveDouble("Enter Loan Amount Requested: ");

        boolean eligible = LoanEligibility.isEligible(income, age, requestedLoan);
        String reason = LoanEligibility.getEligibilityReason(income, age, requestedLoan);

        System.out.println(">> Eligibility Result: " + (eligible ? "ELIGIBLE" : "NOT ELIGIBLE"));
        System.out.println(">> Reason: " + reason);

        if (eligible) {
            acc.approveLoan(requestedLoan);
            System.out.println(">> Loan of " + requestedLoan + " approved and credited! New Balance: " + acc.getBalance());
        }
    }

    private static void repayLoan() {
        System.out.println("---- Repay Loan ----");
        Account acc = authenticateAccount();
        if (acc == null) return;

        if (!acc.isHasLoan()) {
            System.out.println(">> This account has no active loan to repay.");
            return;
        }

        System.out.println(">> Outstanding Loan Amount: " + acc.getLoanAmount());
        double amount = SafeInput.readPositiveDouble("Enter repayment amount: ");

        boolean success = acc.repayLoan(amount);
        if (success) {
            if (acc.isHasLoan()) {
                System.out.println(">> Partial repayment successful! Remaining Loan: " + acc.getLoanAmount()
                        + " | Balance: " + acc.getBalance());
            } else {
                System.out.println(">> Loan fully repaid! Balance: " + acc.getBalance());
            }
        } else {
            System.out.println(">> Repayment failed! Insufficient balance to repay this amount.");
        }
    }

    private static void createFixedDeposit() {
        System.out.println("---- Create Fixed Deposit ----");
        Account acc = authenticateAccount();
        if (acc == null) return;

        if (acc.isHasFD()) {
            System.out.println(">> This account already has an active FD of: " + acc.getFdAmount());
            return;
        }

        double amount = SafeInput.readPositiveDouble("Enter FD Amount: ");
        int months = SafeInput.readInt("Enter FD Tenure (in months): ");
        while (months <= 0) {
            System.out.println(">> Invalid tenure! Must be greater than 0 months.");
            months = SafeInput.readInt("Enter FD Tenure (in months): ");
        }

        boolean success = acc.createFD(amount, months);
        if (success) {
            System.out.println(">> Fixed Deposit created successfully!");
            System.out.println(">> FD Amount: " + amount + " | Tenure: " + months
                    + " months | Interest Rate: " + acc.getFdInterestRate() + "% p.a.");
            System.out.println(">> Remaining Balance: " + acc.getBalance());
            System.out.println(">> Projected Maturity Value: " + acc.calculateFDMaturityValue());
        } else {
            System.out.println(">> Insufficient balance to create this FD! Current Balance: " + acc.getBalance());
        }
    }

    private static void viewFDMaturity() {
        System.out.println("---- Fixed Deposit Maturity Value ----");
        Account acc = authenticateAccount();
        if (acc == null) return;

        if (!acc.isHasFD()) {
            System.out.println(">> This account has no active Fixed Deposit.");
            return;
        }

        System.out.println(">> FD Principal: " + acc.getFdAmount());
        System.out.println(">> Tenure: " + acc.getFdTenureMonths() + " months");
        System.out.println(">> Interest Rate: " + acc.getFdInterestRate() + "% per annum (simple interest)");
        System.out.println(">> Maturity Value: " + acc.calculateFDMaturityValue());
    }

    private static void calculateSavingsInterest() {
        System.out.println("---- Savings Interest Calculation ----");
        Account acc = authenticateAccount();
        if (acc == null) return;

        if (!acc.getAccountType().equals("SAVINGS")) {
            System.out.println(">> Interest calculation is only applicable for SAVINGS accounts.");
            return;
        }

        int months = SafeInput.readInt("Enter number of months to calculate interest for: ");
        while (months <= 0) {
            System.out.println(">> Invalid input! Must be greater than 0 months.");
            months = SafeInput.readInt("Enter number of months to calculate interest for: ");
        }

        double interest = acc.calculateSavingsInterest(months);
        System.out.println(">> Interest Rate: " + Account.SAVINGS_INTEREST_RATE + "% per annum (simple interest)");
        System.out.println(">> Calculated Interest for " + months + " month(s): " + interest);

        String choice = SafeInput.readNonEmptyString("Credit this interest to the account now? (yes/no): ");
        if (choice.equalsIgnoreCase("yes")) {
            acc.applySavingsInterest(months);
            System.out.println(">> Interest credited! New Balance: " + acc.getBalance());
        } else {
            System.out.println(">> Interest not credited. No change to balance.");
        }
    }

    private static void transferMoney() {
        System.out.println("---- Transfer Money to Another Account ----");
        Account acc = authenticateAccount();
        if (acc == null) return;

        String toAccNo = SafeInput.readNonEmptyString("Enter destination Account Number: ");
        if (!bank.accountExists(toAccNo)) {
            System.out.println(">> Destination account not found: " + toAccNo);
            return;
        }
        if (toAccNo.equals(acc.getAccNo())) {
            System.out.println(">> Cannot transfer money to the same account.");
            return;
        }

        double amount = SafeInput.readPositiveDouble("Enter amount to transfer: ");
        boolean success = bank.transfer(acc, toAccNo, amount);
        if (success) {
            System.out.println(">> Transfer successful! New Balance: " + acc.getBalance());
        } else {
            System.out.println(">> Transfer failed! Insufficient balance in source account.");
        }
    }

    private static void searchAccount() {
        System.out.println("---- Search Account ----");
        System.out.println("1. Search by Account Number");
        System.out.println("2. Search by Customer Name");
        int option = SafeInput.readInt("Enter option: ");

        if (option == 1) {
            String accNo = SafeInput.readNonEmptyString("Enter Account Number: ");
            Account acc = bank.findByAccNo(accNo);
            if (acc == null) {
                System.out.println(">> No account found with this Account Number.");
            } else {
                System.out.println(acc);
            }
        } else if (option == 2) {
            String name = SafeInput.readAlphaString("Enter Customer Name: ");
            List<Account> results = bank.searchByName(name);
            if (results.isEmpty()) {
                System.out.println(">> No accounts found for name: " + name);
            } else {
                System.out.println(">> Found " + results.size() + " account(s):");
                for (Account a : results) System.out.println(a);
            }
        } else {
            System.out.println(">> Invalid option selected.");
        }
    }

    private static void viewAllAccountsSorted() {
        System.out.println("---- View All Accounts ----");
        if (bank.getTotalAccounts() == 0) {
            System.out.println(">> No accounts in the system yet.");
            return;
        }
        System.out.println("1. Sort by Account Number");
        System.out.println("2. Sort by Balance");
        int option = SafeInput.readInt("Enter option: ");

        if (option == 1) {
            bank.sortAccountsByAccNo();
        } else if (option == 2) {
            bank.sortAccountsByBalance();
        } else {
            System.out.println(">> Invalid option! Showing unsorted list.");
        }

        System.out.println("---- Total Accounts: " + bank.getTotalAccounts() + " ----");
        for (Account acc : bank.getAllAccounts()) {
            System.out.println(acc);
        }
    }

    private static void updateProfile() {
        System.out.println("---- Update Profile (Name / Age / PIN / Account Type) ----");
        Account acc = authenticateAccount();
        if (acc == null) return;

        System.out.println(">> Press Enter without typing anything to leave a field unchanged.");

        List<String> changes = new ArrayList<>();

        // ---- Name ----
        String newName = SafeInput.readOptionalAlphaString("Enter new Name (or press Enter to skip): ");
        boolean nameUpdated = !newName.isEmpty();

        // ---- Age ----
        int newAge = SafeInput.readOptionalAge("Enter new Age (18-120) (or press Enter to skip): ");
        boolean ageUpdated = (newAge != -1);

        // ---- PIN ----
        int newPin = SafeInput.readOptionalPin("Enter new 4-digit PIN (or press Enter to skip): ");
        boolean pinUpdated = (newPin != -1);

        // ---- Account Type ----
        String newType = SafeInput.readOptionalAccountType(
                "Enter new Account Type (SAVINGS/CURRENT/JOINT) (or press Enter to skip): ");
        boolean typeUpdated = !newType.isEmpty();
        String effectiveType = typeUpdated ? newType : acc.getAccountType();

        // ---- Joint Holder Account (only relevant if the account is/becomes JOINT) ----
        String newJointHolder = acc.getJointHolderAccNo();
        boolean jointHolderUpdated = false;

        if (effectiveType.equals("JOINT")) {
            if (acc.isJoint() && !typeUpdated) {
                // Already a joint account and type isn't changing: allow optionally
                // updating just the linked account number.
                String input = SafeInput.readOptionalString("Enter new Joint Holder Account Number "
                        + "(currently " + acc.getJointHolderAccNo() + ", or press Enter to skip): ");
                if (!input.isEmpty()) {
                    if (input.equals(acc.getAccNo())) {
                        System.out.println(">> Cannot link a joint account to itself. Joint holder left unchanged.");
                    } else if (!bank.accountExists(input)) {
                        System.out.println(">> No existing account found with Account Number: " + input
                                + ". Joint holder left unchanged.");
                    } else {
                        newJointHolder = input;
                        jointHolderUpdated = true;
                    }
                }
            } else {
                // Becoming JOINT for the first time (or switching from another type to JOINT):
                // a valid linked account number is mandatory here, same as opening a new account.
                String input;
                while (true) {
                    input = SafeInput.readNonEmptyString(
                            "Enter existing Account Number to link this Joint account with: ");
                    if (input.equals(acc.getAccNo())) {
                        System.out.println(">> Cannot link a joint account to itself.");
                    } else if (!bank.accountExists(input)) {
                        System.out.println(">> No existing account found with Account Number: " + input);
                    } else {
                        break;
                    }
                }
                newJointHolder = input;
                jointHolderUpdated = true;
            }
        } else if (acc.isJoint() && typeUpdated) {
            // Moving away from JOINT to another type: clear the linked account.
            newJointHolder = null;
            jointHolderUpdated = true;
        }

        if (!nameUpdated && !ageUpdated && !pinUpdated && !typeUpdated && !jointHolderUpdated) {
            System.out.println(">> No changes entered. Profile left unchanged.");
            return;
        }

        if (nameUpdated) {
            acc.setCustomerName(newName);
            changes.add("Name changed");
        }
        if (ageUpdated) {
            acc.setAge(newAge);
            changes.add("Age changed");
        }
        if (pinUpdated) {
            acc.setPin(newPin);
            changes.add("PIN changed");
        }
        if (typeUpdated) {
            acc.setAccountType(newType);
            changes.add("Account Type changed");
        }
        if (jointHolderUpdated) {
            acc.setJointHolderAccNo(newJointHolder);
            changes.add(newJointHolder == null ? "Joint Holder removed" : "Joint Holder changed");
        }

        System.out.println(">> Profile updated successfully!");
        if (nameUpdated) {
            System.out.println(">> Name updated to: " + acc.getCustomerName());
        }
        if (ageUpdated) {
            System.out.println(">> Age updated to: " + acc.getAge());
        }
        if (pinUpdated) {
            System.out.println(">> PIN updated successfully.");
        }
        if (typeUpdated) {
            System.out.println(">> Account Type updated to: " + acc.getAccountType());
        }
        if (jointHolderUpdated) {
            System.out.println(acc.getJointHolderAccNo() == null
                    ? ">> Joint Holder link removed."
                    : ">> Joint Holder Account updated to: " + acc.getJointHolderAccNo());
        }

        acc.addTransaction("Profile Updated -> " + String.join(" & ", changes));
    }

    private static void generateToken() {
        System.out.println("---- Generate Token ----");
        String name = SafeInput.readAlphaString("Enter Customer Name: ");
        bank.getTokenSystem().generateToken(name);
    }

    private static void serveToken() {
        System.out.println("---- Serve Next Token ----");
        bank.getTokenSystem().serveNextToken();
    }

    private static void viewTokenQueue() {
        System.out.println("---- Token Queue ----");
        bank.getTokenSystem().showQueue();
    }
}
