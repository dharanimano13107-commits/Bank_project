import java.util.*;

// ---------- Account class: holds all details of one bank account (Single Responsibility) ----------
class Account {
    private String accNo;
    private String ifscCode;
    private String customerName;
    private int age;
    private int pin;
    private String accountType;   // SAVINGS / CURRENT / JOINT
    private String jointHolderAccNo; // set only when accountType = JOINT; refers to an EXISTING account in the bank
    private double balance;
    private boolean hasLoan;
    private double loanAmount;
    private boolean hasFD;
    private double fdAmount;
    private int fdTenureMonths;
    private double fdInterestRate;

    // ---------- Interest rate constants ----------
    public static final double SAVINGS_INTEREST_RATE = 4.0; // % per annum (simple interest)

    // Stack -> transaction history (LIFO - last transaction shown first)
    private Stack<String> transactionHistory = new Stack<>();

    public Account(String accNo, String ifscCode, String customerName, int age, int pin,
                   String accountType, String jointHolderAccNo) {
        this.accNo = accNo;
        this.ifscCode = ifscCode;
        this.customerName = customerName;
        this.age = age;
        this.pin = pin;
        this.accountType = accountType;
        this.jointHolderAccNo = jointHolderAccNo;
        this.balance = 1000.0; // initial open balance
        this.hasLoan = false;
        this.hasFD = false;
        addTransaction("Account Opened with Initial Balance: 1000.0");
    }

    // ---------- Getters ----------
    public String getAccNo() { return accNo; }
    public String getIfscCode() { return ifscCode; }
    public String getCustomerName() { return customerName; }
    public int getAge() { return age; }
    public int getPin() { return pin; }
    public String getAccountType() { return accountType; }
    public String getJointHolderAccNo() { return jointHolderAccNo; }
    public boolean isJoint() { return "JOINT".equals(accountType); }
    public double getBalance() { return balance; }
    public boolean isHasLoan() { return hasLoan; }
    public double getLoanAmount() { return loanAmount; }
    public boolean isHasFD() { return hasFD; }
    public double getFdAmount() { return fdAmount; }
    public int getFdTenureMonths() { return fdTenureMonths; }
    public double getFdInterestRate() { return fdInterestRate; }
    public Stack<String> getTransactionHistory() { return transactionHistory; }

    public void setPin(int pin) { this.pin = pin; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public void setAge(int age) { this.age = age; }
    public void setAccountType(String accountType) { this.accountType = accountType; }
    public void setJointHolderAccNo(String jointHolderAccNo) { this.jointHolderAccNo = jointHolderAccNo; }

    // ---------- Balance operations ----------
    public void deposit(double amount) {
        balance += amount;
        addTransaction("Deposited: " + amount + " | Balance: " + balance);
    }

    public boolean withdraw(double amount) {
        if (amount > balance) {
            return false;
        }
        balance -= amount;
        addTransaction("Withdrawn: " + amount + " | Balance: " + balance);
        return true;
    }

    public void addTransaction(String txn) {
        transactionHistory.push(txn);
    }

    // ---------- Transfer support (no generic tx message; Bank logs a descriptive message) ----------
    public boolean deductForTransfer(double amount) {
        if (amount > balance) return false;
        balance -= amount;
        return true;
    }

    public void creditFromTransfer(double amount) {
        balance += amount;
    }

    // ---------- Loan ----------
    public void approveLoan(double amount) {
        this.hasLoan = true;
        this.loanAmount = amount;
        this.balance += amount;
        addTransaction("Loan Approved: " + amount + " | Balance: " + balance);
    }

    // Repay loan (partial or full). Returns false if no active loan or amount exceeds balance.
    public boolean repayLoan(double amount) {
        if (!hasLoan) return false;
        if (amount > balance) return false;

        if (amount >= loanAmount) {
            // Only the outstanding loan amount is deducted; any amount entered beyond that is ignored.
            double actualPaid = loanAmount;
            balance -= actualPaid;
            addTransaction("Loan Fully Repaid: " + actualPaid + " | Balance: " + balance);
            hasLoan = false;
            loanAmount = 0;
        } else {
            balance -= amount;
            loanAmount -= amount;
            addTransaction("Loan Partially Repaid: " + amount + " | Remaining Loan: " + loanAmount + " | Balance: " + balance);
        }
        return true;
    }

    // ---------- Fixed Deposit ----------
    // Tiered FD interest rate based on tenure (simple interest, % per annum)
    public static double getFDInterestRate(int months) {
        if (months < 6) return 5.0;
        else if (months < 12) return 6.0;
        else if (months < 24) return 6.5;
        else return 7.0;
    }

    public boolean createFD(double amount, int months) {
        if (amount > balance) return false;
        this.hasFD = true;
        this.fdAmount = amount;
        this.fdTenureMonths = months;
        this.fdInterestRate = getFDInterestRate(months);
        this.balance -= amount;
        addTransaction("FD Created: " + amount + " for " + months + " months @ " + fdInterestRate + "% p.a. | Balance: " + balance);
        return true;
    }

    // Maturity value of the FD = Principal + Simple Interest
    public double calculateFDMaturityValue() {
        if (!hasFD) return 0.0;
        double interest = (fdAmount * fdInterestRate * fdTenureMonths) / (12 * 100);
        return fdAmount + interest;
    }

    // ---------- Savings Interest ----------
    // Simple interest for the given number of months at SAVINGS_INTEREST_RATE
    public double calculateSavingsInterest(int months) {
        return (balance * SAVINGS_INTEREST_RATE * months) / (12 * 100);
    }

    // Credits the calculated savings interest into the account balance
    public double applySavingsInterest(int months) {
        double interest = calculateSavingsInterest(months);
        balance += interest;
        addTransaction("Savings Interest Credited: " + interest + " for " + months + " month(s) | Balance: " + balance);
        return interest;
    }

    @Override
    public String toString() {
        return "AccNo: " + accNo +
                " | IFSC: " + ifscCode +
                " | Name: " + customerName +
                " | Age: " + age +
                " | Type: " + accountType +
                (isJoint() ? " | Joint With: " + jointHolderAccNo : "") +
                " | Balance: " + balance +
                " | Loan: " + (hasLoan ? loanAmount : "None") +
                " | FD: " + (hasFD ? fdAmount + " (" + fdTenureMonths + " months @ " + fdInterestRate + "%)" : "None");
    }
}
