package financeapp;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Pravi tekstualni izvještaj i snima ga u TXT datoteku. */
public class ReportExporter {
    public static String buildReport(List<Transaction> list) {
        double income = TransactionManager.total(list, Transaction.INCOME);
        double expense = TransactionManager.total(list, Transaction.EXPENSE);
        StringBuilder sb = new StringBuilder();
        sb.append(line("Ukupni prihod", income));
        sb.append(line("Ukupni rashod", expense));
        sb.append(line("Stanje", income - expense));
        sb.append("\nRashodi po kategorijama:\n");
        for (Map.Entry<String, Double> e : TransactionManager.expensesByCategory(list).entrySet()) {
            sb.append("  ").append(line(e.getKey(), e.getValue()));
        }
        return sb.toString();
    }

    private static String line(String name, double value) {
        return String.format(Locale.US, "%s: %.2f%n", name, value);
    }

    public static void export(List<Transaction> list, Path file) throws IOException {
        Files.writeString(file, buildReport(list), StandardCharsets.UTF_8);
    }
}
