package com.mycompany.sv87;

import javax.crypto.SecretKey;
import java.io.File;
import java.io.FileWriter;
import java.time.LocalDateTime;
import java.util.Scanner;

public class EvidenceLockerApp {

    private static final String STORAGE_DIR = "EvidenceVault";

    public static void main(String[] args) {
        try {
            // Vault folder banana
            File vault = new File(STORAGE_DIR);
            if (!vault.exists()) vault.mkdir();

            Scanner input = new Scanner(System.in);
            System.out.println("=== Digital Forensics & Evidence Locker ===");
            System.out.println("1. Secure (Encrypt) a File");
            System.out.println("2. Unlock (Decrypt) a File");
            System.out.print("Choose Option (1 or 2): ");
            
            String choice = input.nextLine();

            if (choice.equals("1")) {
                // --- OPTION 1: ENCRYPTION MODE ---
                System.out.print("Enter path of file to secure: ");
                String filePath = input.nextLine().replace("\"", ""); // Quotes hatana
                File evidence = new File(filePath);

                if (!evidence.exists()) {
                    System.out.println("File not found! Check path.");
                    return;
                }

                System.out.println("[*] Encrypting Evidence...");
                SecretKey key = CryptoModule.generateKey();
                File secureFile = new File(vault, evidence.getName() + ".enc");
                
                // Encryption Call
                CryptoModule.encryptFile(evidence, secureFile, key);
                
                // Hashing & Metadata
                String originalHash = IntegrityModule.generateHash(evidence, "SHA-256");
                String detectedType = FileHeaderScanner.analyzeFile(evidence);
                
                // Log details save karna
                saveMetadata(evidence.getName(), originalHash, detectedType, CryptoModule.keyToString(key));
                
                // Original File Delete karna (Secure Wipe)
                if (evidence.delete()) {
                    System.out.println("[*] SECURITY ACTION: Original file deleted to prevent tampering.");
                } else {
                    System.out.println("[!] NOTE: Original file kept (could not delete automatically).");
                }

                System.out.println("=== SUCCESS: File Encrypted & Saved in Vault ===");

            } else if (choice.equals("2")) {
                // --- OPTION 2: DECRYPTION MODE ---
                System.out.print("Enter path of ENCRYPTED file (.enc): ");
                String encPath = input.nextLine().replace("\"", "");
                File encFile = new File(encPath);

                if (!encFile.exists()) {
                    System.out.println("Encrypted file not found!");
                    return;
                }

                System.out.print("Enter the SECRET KEY (copy from evidence_log.txt): ");
                String keyStr = input.nextLine().trim();

                System.out.println("[*] Decrypting...");
                SecretKey key = CryptoModule.stringToKey(keyStr);
                
                // .enc hata kar original naam lana
                String outName = encFile.getName().replace(".enc", "");
                File outFile = new File(encFile.getParent(), "RESTORED_" + outName);
                
                CryptoModule.decryptFile(encFile, outFile, key);
                System.out.println("=== SUCCESS: File Restored as " + outFile.getName() + " ===");
            
            } else {
                System.out.println("Invalid Choice!");
            }

        } catch (Exception e) {
            System.out.println("Error Occurred: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // --- HELPER METHOD (Ye delete ho gaya tha, ab wapas aa gaya) ---
    private static void saveMetadata(String filename, String hash, String type, String key) {
        try (FileWriter fw = new FileWriter(STORAGE_DIR + "/evidence_log.txt", true)) {
            fw.write("TIMESTAMP: " + LocalDateTime.now() + "\n");
            fw.write("FILE: " + filename + "\n");
            fw.write("TYPE: " + type + "\n");
            fw.write("SHA-256: " + hash + "\n");
            fw.write("ENC_KEY: " + key + "\n"); 
            fw.write("------------------------------------------------\n");
        } catch (Exception e) {
            System.out.println("Failed to write metadata log.");
        }
    }
}