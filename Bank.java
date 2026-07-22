import java.util.*;

// ---------- Bank class: SINGLETON PATTERN (only one bank instance exists) ----------
class Bank {
    private static Bank instance;  // the single instance

    // HashMap -> fast lookup of accounts by account number
    private HashMap<String, Account> accounts = new HashMap<>();

    // ArrayList -> maintains order of account creation / used for searching & sorting
    private ArrayList<Account> accountList = new ArrayList<>();

    private TokenSystem tokenSystem = new TokenSystem();

    private int accNoCounter = 1001;      // ensures every account number is unique
    private final String BANK_IFSC = "SBIN0001234"; // fixed IFSC code for this bank branch

    public static final int MIN_ACCOUNT_AGE = 18;
    public static final int MAX_ACCOUNT_AGE = 120;

    // Private constructor -> prevents creating objects from outside (Singleton)
    private Bank() {
    }

    // Global access point to get the single Bank instance
    public static Bank getInstance() {
        if (instance == null) {
            instance = new Bank();
        }
        return instance;
    }

    public TokenSystem getTokenSystem() {
        return tokenSystem;
    }

    // ---------- Generates a guaranteed unique account number ----------
    private String generateUniqueAccNo() {
        String accNo;
        do {
            accNo = "ACC" + accNoCounter;
            accNoCounter++;
        } while (accounts.containsKey(accNo));
        return accNo;
    }

    // ---------- Age eligibility check for opening an account ----------
    public boolean isAgeEligible(int age) {
        return age >= MIN_ACCOUNT_AGE && age <= MAX_ACCOUNT_AGE;
    }

    // ---------- Create a new account ----------
    // accountType: SAVINGS / CURRENT / JOINT
    // jointHolderAccNo: required only for JOINT accounts, must reference an account already existing in the bank
    // Returns null if age is not eligible, or if JOINT is requested but the linked account does not exist.
    public Account openAccount(String customerName, int pin, int age, String accountType, String jointHolderAccNo) {
        if (!isAgeEligible(age)) {
            return null;
        }
        if ("JOINT".equals(accountType)) {
            if (jointHolderAccNo == null || !accounts.containsKey(jointHolderAccNo)) {
                return null; // the account to be jointed with must already exist in the bank
            }
        }
        String accNo = generateUniqueAccNo();
        Account acc = new Account(accNo, BANK_IFSC, customerName, age, pin, accountType, jointHolderAccNo);
        accounts.put(accNo, acc);
        accountList.add(acc);
        return acc;
    }

    // ---------- Search account by account number (HashMap lookup - O(1)) ----------
    public Account findByAccNo(String accNo) {
        return accounts.get(accNo);
    }

    // ---------- Linear search by customer name (Arrays/ArrayList searching) ----------
    public List<Account> searchByName(String name) {
        List<Account> result = new ArrayList<>();
        for (Account acc : accountList) {
            if (acc.getCustomerName().equalsIgnoreCase(name)) {
                result.add(acc);
            }
        }
        return result;
    }

    // ---------- Sort accounts by balance (ascending) using Collections.sort + Comparator ----------
    public void sortAccountsByBalance() {
        Collections.sort(accountList, new Comparator<Account>() {
            @Override
            public int compare(Account a1, Account a2) {
                return Double.compare(a1.getBalance(), a2.getBalance());
            }
        });
    }

    // ---------- Sort accounts by account number ----------
    public void sortAccountsByAccNo() {
        Collections.sort(accountList, new Comparator<Account>() {
            @Override
            public int compare(Account a1, Account a2) {
                return a1.getAccNo().compareTo(a2.getAccNo());
            }
        });
    }

    public List<Account> getAllAccounts() {
        return accountList;
    }

    public boolean accountExists(String accNo) {
        return accounts.containsKey(accNo);
    }

    public int getTotalAccounts() {
        return accountList.size();
    }

    // ---------- Transfer money between two accounts held at this bank ----------
    // Returns false if destination doesn't exist, transfer to self is attempted, or funds are insufficient.
    public boolean transfer(Account from, String toAccNo, double amount) {
        if (from == null || toAccNo == null) return false;
        if (from.getAccNo().equals(toAccNo)) return false; // cannot transfer to the same account
        Account to = accounts.get(toAccNo);
        if (to == null) return false;

        if (!from.deductForTransfer(amount)) return false;
        to.creditFromTransfer(amount);

        from.addTransaction("Transferred: " + amount + " to " + toAccNo + " | Balance: " + from.getBalance());
        to.addTransaction("Received: " + amount + " from " + from.getAccNo() + " | Balance: " + to.getBalance());
        return true;
    }
}
