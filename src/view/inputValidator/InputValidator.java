package view.inputValidator;

import java.time.LocalDate;
import java.util.Scanner;

public class InputValidator {
    public static final Scanner sc = new Scanner(System.in);

    public static String readLine(String label) {
        System.out.print(label);
        return sc.nextLine();
    }

    public static int readOption() {
        while (true) {
            try {
                System.out.print("[+] Insert option: ");
                return Integer.parseInt(sc.nextLine());
            } catch (Exception e) {
                System.out.println("❌ Invalid number.");
            }
        }
    }

    public static String readRequiredText(String label) {
        while (true) {
            String s = readLine(label).trim();
            if (!s.isEmpty()) return s;
            System.out.println("❌ Required field.");
        }
    }

    public static String readEmail() {
        while (true) {
            String email = readRequiredText("[+] Insert email: ");
            if (email.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
                return email;
            }
            System.out.println("❌ Invalid email format.");
        }
    }

    public static LocalDate readDateRequired() {
        while (true) {
            try {
                return LocalDate.parse(readLine("[+] Insert birth date (yyyy-MM-dd): "));
            } catch (Exception e) {
                System.out.println("❌ Invalid date.");
            }
        }
    }

    public static LocalDate readDateOptional(LocalDate old) {
        String s = readLine("[+] New birth date (blank = keep old): ").trim();
        if (s.isEmpty()) return old;
        try {
            return LocalDate.parse(s);
        } catch (Exception e) {
            System.out.println("❌ Invalid date. Keeping old.");
            return old;
        }
    }

    public static void pressEnter() {
        System.out.print(">> Press Enter to continue...");
        sc.nextLine();
    }
}
