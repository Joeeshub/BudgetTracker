// File: FileManager.java
// Team: Oluwatosin Adeola, Tristian Felan-Lindsey, Tyree Littles, William Bennett
// Purpose: Saves transactions to a file and loads them back
package budget;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Base64;

public class FileManager {

    private static final Path FILE_PATH =
            Paths.get("transactions.csv");

    public void save(ArrayList<Transaction> list) throws IOException {

        try (BufferedWriter writer = Files.newBufferedWriter(
                FILE_PATH, StandardCharsets.UTF_8)) {

            for (Transaction transaction : list) {
                writer.write(transaction.toFileLine());
                writer.newLine();
            }
        }
    }

    public ArrayList<Transaction> load() throws IOException {

        ArrayList<Transaction> transactions = new ArrayList<>();

        if (!Files.exists(FILE_PATH)) {
            return transactions;
        }

        try (BufferedReader reader = Files.newBufferedReader(
                FILE_PATH, StandardCharsets.UTF_8)) {

            String line;

            while ((line = reader.readLine()) != null) {

                if (line.trim().isEmpty()) {
                    continue;
                }

                try {
                    String[] parts = line.split(",", -1);

                    if (parts.length != 5) {
                        throw new IllegalArgumentException(
                                "Invalid transaction format.");
                    }

                    String type = parts[0];
                    double amount = Double.parseDouble(parts[1]);

                    String description = new String(
                            Base64.getDecoder().decode(parts[2]),
                            StandardCharsets.UTF_8);

                    String category = new String(
                            Base64.getDecoder().decode(parts[3]),
                            StandardCharsets.UTF_8);

                    LocalDate date = LocalDate.parse(parts[4]);

                    if (type.equals("Income")) {
                        transactions.add(
                                new Income(amount, description, category, date));

                    } else if (type.equals("Expense")) {
                        transactions.add(
                                new Expense(amount, description, category, date));

                    } else {
                        throw new IllegalArgumentException(
                                "Unknown transaction type.");
                    }

                } catch (RuntimeException e) {
                    throw new IOException(
                            "Could not read transaction: " + line, e);
                }
            }
        }

        return transactions;
    }
}
