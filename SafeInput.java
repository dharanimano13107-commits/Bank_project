import java.util.Scanner;

// ---------- SafeInput: centralizes ALL input validation so program never crashes (SRP + reuse) ----------
class SafeInput {
    private static Scanner sc = new Scanner(System.in);

    // Reads an integer safely; keeps asking until valid integer is entered
    public static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = sc.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println(">> Invalid input! Please enter a valid integer number.");
            }
        }
    }

    // Reads a double safely; keeps asking until valid decimal number is entered
    public static double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = sc.nextLine().trim();
            try {
                return Double.parseDouble(line);
            } catch (NumberFormatException e) {
                System.out.println(">> Invalid input! Please enter a valid number (amount).");
            }
        }
    }

    // Reads a positive double (for amounts) - rejects negative/zero automatically
    public static double readPositiveDouble(String prompt) {
        while (true) {
            double val = readDouble(prompt);
            if (val <= 0) {
                System.out.println(">> Invalid input! Amount must be greater than 0.");
            } else {
                return val;
            }
        }
    }

    // Reads a non-empty string that must contain only letters/spaces (for names) - rejects numbers
    public static String readAlphaString(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = sc.nextLine().trim();
            if (line.isEmpty()) {
                System.out.println(">> Invalid input! This field cannot be empty.");
            } else if (!line.matches("[a-zA-Z ]+")) {
                System.out.println(">> Invalid input! Please enter letters only (no numbers/symbols).");
            } else {
                return line;
            }
        }
    }

    // Reads any non-empty string (used for account numbers, IFSC, etc.)
    public static String readNonEmptyString(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = sc.nextLine().trim();
            if (line.isEmpty()) {
                System.out.println(">> Invalid input! This field cannot be empty.");
            } else {
                return line;
            }
        }
    }

    // Reads an optional alpha string (letters/spaces only). Pressing Enter (empty input) means
    // "skip this field" and returns "" immediately. Any non-empty input is still validated,
    // so it keeps re-asking only if the user actually typed something invalid.
    public static String readOptionalAlphaString(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = sc.nextLine().trim();
            if (line.isEmpty()) {
                return "";
            } else if (!line.matches("[a-zA-Z ]+")) {
                System.out.println(">> Invalid input! Please enter letters only (no numbers/symbols), or press Enter to skip.");
            } else {
                return line;
            }
        }
    }

    // Reads an optional 4-digit PIN. Pressing Enter (empty input) means "skip this field" and
    // returns -1 immediately. Any non-empty input is still validated as a proper 4-digit PIN.
    public static int readOptionalPin(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = sc.nextLine().trim();
            if (line.isEmpty()) {
                return -1;
            }
            try {
                int pin = Integer.parseInt(line);
                if (line.length() != 4) {
                    System.out.println(">> Invalid input! PIN must be exactly 4 digits, or press Enter to skip.");
                } else {
                    return pin;
                }
            } catch (NumberFormatException e) {
                System.out.println(">> Invalid input! PIN must contain digits only, or press Enter to skip.");
            }
        }
    }

    // Reads an optional age. Pressing Enter (empty input) means "skip this field" and returns
    // -1 immediately. Any non-empty input is still validated against the 18-120 range.
    public static int readOptionalAge(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = sc.nextLine().trim();
            if (line.isEmpty()) {
                return -1;
            }
            try {
                int age = Integer.parseInt(line);
                if (age < 18 || age > 120) {
                    System.out.println(">> Invalid age! Must be between 18 and 120 years, or press Enter to skip.");
                } else {
                    return age;
                }
            } catch (NumberFormatException e) {
                System.out.println(">> Invalid input! Please enter a valid integer age, or press Enter to skip.");
            }
        }
    }

    // Reads an optional account type. Pressing Enter (empty input) means "skip this field" and
    // returns "" immediately. Any non-empty input is still validated as SAVINGS/CURRENT/JOINT.
    public static String readOptionalAccountType(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = sc.nextLine().trim().toUpperCase();
            if (line.isEmpty()) {
                return "";
            } else if (line.equals("SAVINGS") || line.equals("CURRENT") || line.equals("JOINT")) {
                return line;
            } else {
                System.out.println(">> Invalid input! Enter 'SAVINGS', 'CURRENT', 'JOINT', or press Enter to skip.");
            }
        }
    }

    // Reads any string with no validation at all (used where the caller does its own
    // validation, e.g. an optional joint-holder account number that may be left blank).
    public static String readOptionalString(String prompt) {
        System.out.print(prompt);
        return sc.nextLine().trim();
    }

    // Reads a 4-digit PIN safely
    public static int readPin(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = sc.nextLine().trim();
            try {
                int pin = Integer.parseInt(line);
                if (line.length() != 4) {
                    System.out.println(">> Invalid input! PIN must be exactly 4 digits.");
                } else {
                    return pin;
                }
            } catch (NumberFormatException e) {
                System.out.println(">> Invalid input! PIN must contain digits only.");
            }
        }
    }

    // Reads account type restricted to SAVINGS, CURRENT, or JOINT
    public static String readAccountType(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = sc.nextLine().trim().toUpperCase();
            if (line.equals("SAVINGS") || line.equals("CURRENT") || line.equals("JOINT")) {
                return line;
            } else {
                System.out.println(">> Invalid input! Enter 'SAVINGS', 'CURRENT', or 'JOINT'.");
            }
        }
    }

    // Reads age for account creation; must be between 18 and 120 (bank's age eligibility rule)
    public static int readAge(String prompt) {
        while (true) {
            int age = readInt(prompt);
            if (age < 18 || age > 120) {
                System.out.println(">> Invalid age! Account holder's age must be between 18 and 120 years.");
            } else {
                return age;
            }
        }
    }

    public static Scanner getScanner() {
        return sc;
    }
}
