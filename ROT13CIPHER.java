package rot13;



import java.util.Scanner;
 
/**
 * ROT13 Cipher - Information Security Project
 * Student: YOUR NAME    Roll No: YOUR ROLL NO
 *
 * Features: encrypt/decrypt, brute-force attack, frequency analysis,
 * known-plaintext attack, and study notes (limitations, countermeasures, uses).
 */
public class ROT13CIPHER {
 
    // Approximate English letter frequencies (%), A to Z
    private static final double[] ENGLISH = {
        8.2, 1.5, 2.8, 4.3, 12.7, 2.2, 2.0, 6.1, 7.0, 0.15, 0.77, 4.0, 2.4,
        6.7, 7.5, 1.9, 0.095, 6.0, 6.3, 9.1, 2.8, 0.98, 2.4, 0.15, 2.0, 0.074
    };
 
    // ---------- Core cipher ----------
 
    /** Shifts every English letter by k places; other characters are unchanged. */
    public static String shift(String text, int k) {
        StringBuilder sb = new StringBuilder();
        for (char c : text.toCharArray()) {
            if (c >= 'A' && c <= 'Z') {
                sb.append((char) ((c - 'A' + k % 26 + 26) % 26 + 'A'));
            } else if (c >= 'a' && c <= 'z') {
                sb.append((char) ((c - 'a' + k % 26 + 26) % 26 + 'a'));
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }
 
    /** ROT13: encryption and decryption are the same operation. */
    public static String rot13(String text) {
        return shift(text, 13);
    }
 
    // ---------- Attacks ----------
 
    /** Brute force: try all 26 shifts. */
    static void bruteForce(String cipher) {
        System.out.println("\n--- Brute Force Attack (all 26 shifts) ---");
        for (int k = 0; k < 26; k++) {
            String mark = (k == 13) ? "  <== ROT13" : "";
            System.out.printf("Shift %2d: %s%s%n", k, shift(cipher, -k), mark);
        }
        System.out.println("A Caesar cipher has at most 25 keys. ROT13 has only one, so it is found at once.");
    }
 
    /** Frequency analysis: count letters and guess the shift assuming the top letter is E. */
    static void frequencyAnalysis(String cipher) {
        System.out.println("\n--- Frequency Analysis ---");
        int[] count = new int[26];
        int total = 0;
        for (char c : cipher.toUpperCase().toCharArray()) {
            if (c >= 'A' && c <= 'Z') {
                count[c - 'A']++;
                total++;
            }
        }
        if (total == 0) {
            System.out.println("No letters found in the text.");
            return;
        }
        int top = 0;
        for (int i = 0; i < 26; i++) {
            if (count[i] > count[top]) top = i;
            if (count[i] > 0) {
                System.out.printf("%c | %-20s %2d  (%.1f%%, English %.1f%%)%n",
                        (char) ('A' + i), "#".repeat(Math.min(count[i], 20)), count[i],
                        100.0 * count[i] / total, ENGLISH[i]);
            }
        }
        int guess = (top - 4 + 26) % 26; // E is index 4
        System.out.println("Most frequent letter: " + (char) ('A' + top));
        System.out.println("If it stands for E, the guessed shift is " + guess
                + (guess == 13 ? " (this is ROT13)." : ". Verify with brute force."));
        System.out.println("Note: short texts give unreliable counts; longer text works better.");
    }
 
    /** Known-plaintext attack: recover the shift from a plaintext/ciphertext pair. */
    static void knownPlaintext(String plain, String cipher) {
        System.out.println("\n--- Known-Plaintext Attack ---");
        if (plain.length() != cipher.length()) {
            System.out.println("Plaintext and ciphertext must be the same length.");
            return;
        }
        int key = -1;
        for (int i = 0; i < plain.length(); i++) {
            char p = Character.toUpperCase(plain.charAt(i));
            char c = Character.toUpperCase(cipher.charAt(i));
            if (p >= 'A' && p <= 'Z' && c >= 'A' && c <= 'Z') {
                int k = (c - p + 26) % 26;
                if (key == -1) {
                    key = k;
                } else if (k != key) {
                    System.out.println("Inconsistent shift: this is not a simple shift cipher.");
                    return;
                }
            }
        }
        if (key == -1) {
            System.out.println("No letter pairs found.");
            return;
        }
        System.out.println("Recovered shift (key) = " + key + (key == 13 ? " -> ROT13" : ""));
        System.out.println("One known letter pair is enough to reveal the whole key.");
    }
 
    // ---------- Study notes ----------
 
    static void about() {
        System.out.println("\n=== HOW IT WORKS ===");
        System.out.println("ROT13 is a monoalphabetic substitution cipher, a Caesar cipher with shift 13.");
        System.out.println("Encrypt: C = (P + 13) mod 26     Decrypt: P = (C - 13 + 26) mod 26");
        System.out.println("Since 13 + 13 = 26, applying ROT13 twice returns the original text.");
        System.out.println("Example: HELLO -> URYYB -> HELLO");
        System.out.println("\n=== LIMITATIONS ===");
        System.out.println("- No secret key; the shift is always 13.");
        System.out.println("- Only one possible key (Caesar has 25).");
        System.out.println("- Same letter always maps to the same letter, so frequencies survive.");
        System.out.println("- Spaces, punctuation and word lengths stay visible.");
        System.out.println("- Encrypting twice adds no strength.");
        System.out.println("\n=== ATTACKS ===");
        System.out.println("Brute force, frequency analysis, known-plaintext attack, pattern guessing.");
        System.out.println("\n=== COUNTERMEASURES ===");
        System.out.println("- Use a secret key and a modern cipher such as AES-256 (GCM mode).");
        System.out.println("- Polyalphabetic ciphers hide letter frequency.");
        System.out.println("- Hash passwords with bcrypt/scrypt/Argon2 plus salt; never store them reversibly.");
        System.out.println("- Protect and exchange keys safely (for example, TLS).");
        System.out.println("\n=== REAL-LIFE APPLICATIONS ===");
        System.out.println("- Hiding spoilers and puzzle answers on Usenet and forums.");
        System.out.println("- Geocaching hints.");
        System.out.println("- Light obfuscation of text such as email addresses.");
        System.out.println("- Windows registry UserAssist keys store names in ROT13.");
        System.out.println("- Teaching substitution ciphers and modular arithmetic.");
        System.out.println("ROT13 is obfuscation, not encryption.");
    }
 
    // ---------- Menu ----------
 
    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);
        System.out.println("=====================================");
        System.out.println("   ROT13 CIPHER - INFORMATION SECURITY");
        System.out.println("=====================================");
        boolean running = true;
        while (running) {
            System.out.println("\n1. Encrypt / Decrypt (ROT13)");
            System.out.println("2. Brute force attack");
            System.out.println("3. Frequency analysis");
            System.out.println("4. Known-plaintext attack");
            System.out.println("5. Show that ROT13 twice = original");
            System.out.println("6. Study notes (how it works, limits, defences, uses)");
            System.out.println("0. Exit");
            System.out.print("Choose an option: ");
            String choice = in.nextLine().trim();
            switch (choice) {
                case "1":
                    System.out.print("Enter text: ");
                    System.out.println("Result: " + rot13(in.nextLine()));
                    break;
                case "2":
                    System.out.print("Enter ciphertext: ");
                    bruteForce(in.nextLine());
                    break;
                case "3":
                    System.out.print("Enter ciphertext: ");
                    frequencyAnalysis(in.nextLine());
                    break;
                case "4":
                    System.out.print("Enter known plaintext : ");
                    String p = in.nextLine();
                    System.out.print("Enter its ciphertext  : ");
                    knownPlaintext(p, in.nextLine());
                    break;
                case "5":
                    System.out.print("Enter text: ");
                    String t = in.nextLine();
                    String once = rot13(t);
                    System.out.println("Original : " + t);
                    System.out.println("ROT13 x1 : " + once);
                    System.out.println("ROT13 x2 : " + rot13(once));
                    break;
                case "6":
                    about();
                    break;
                case "0":
                    running = false;
                    System.out.println("Goodbye.");
                    break;
                default:
                    System.out.println("Invalid option. Enter a number from 0 to 6.");
            }
        }
        in.close();
    }
}


