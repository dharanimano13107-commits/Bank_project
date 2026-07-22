// ---------- LoanEligibility: only responsible for checking loan eligibility (SRP) ----------
class LoanEligibility {

    // simple real-world style eligibility rule:
    // - monthly income must be >= 15000
    // - age must be between 21 and 60
    // - requested loan must not exceed 10 times monthly income
    public static boolean isEligible(double monthlyIncome, int age, double requestedLoan) {
        if (monthlyIncome < 15000) return false;
        if (age < 21 || age > 60) return false;
        if (requestedLoan > monthlyIncome * 10) return false;
        return true;
    }

    public static String getEligibilityReason(double monthlyIncome, int age, double requestedLoan) {
        StringBuilder reason = new StringBuilder();
        if (monthlyIncome < 15000) reason.append("Monthly income below minimum requirement (15000). ");
        if (age < 21 || age > 60) reason.append("Age must be between 21 and 60. ");
        if (requestedLoan > monthlyIncome * 10) reason.append("Requested loan exceeds 10x monthly income limit. ");
        if (reason.length() == 0) reason.append("Eligible for loan.");
        return reason.toString();
    }
}
