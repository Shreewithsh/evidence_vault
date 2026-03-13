package com.mycompany.sv87;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class FileHeaderScanner {
    private static final Map<String, String> MAGIC_NUMBERS = new HashMap<>();

    static {
        MAGIC_NUMBERS.put("FFD8FF", "jpg");
        MAGIC_NUMBERS.put("89504E47", "png");
        MAGIC_NUMBERS.put("25504446", "pdf");
        MAGIC_NUMBERS.put("4D5A", "exe"); // Windows Executable
        MAGIC_NUMBERS.put("504B0304", "zip");
    }

    public static String analyzeFile(File file) throws IOException {
        try (FileInputStream fis = new FileInputStream(file)) {
            byte[] header = new byte[4]; // Read first 4 bytes
            if (fis.read(header) != -1) {
                StringBuilder sb = new StringBuilder();
                for (byte b : header) {
                    sb.append(String.format("%02X", b));
                }
                String fileHex = sb.toString();

                for (Map.Entry<String, String> entry : MAGIC_NUMBERS.entrySet()) {
                    if (fileHex.startsWith(entry.getKey())) {
                        return entry.getValue();
                    }
                }
            }
        }
        return "unknown";
    }
}