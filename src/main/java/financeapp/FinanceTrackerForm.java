package financeapp;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Glavni prozor aplikacije. */
public class FinanceTrackerForm {
    private final JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
    private final JComboBox<String> typeCombo = new JComboBox<>(new String[]{Transaction.INCOME, Transaction.EXPENSE});
    private final JComboBox<String> categoryCombo = new JComboBox<>(Transaction.CATEGORIES);
    private final JTextField amountField = new JTextField();
    private final JTextField descriptionField = new JTextField();
    private final JButton addButton = new JButton("Dodaj");
    private final JButton updateButton = new JButton("Ažuriraj");
    private final JButton deleteButton = new JButton("Briši");
    private final JButton exportButton = new JButton("Export");
    private final DefaultTableModel model = new DefaultTableModel(new String[]{"Vrsta", "Kategorija", "Iznos", "Opis"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable transactionTable = new JTable(model);
    private final JLabel incomeLabel = new JLabel();
    private final JLabel expenseLabel = new JLabel();
    private final JLabel balanceLabel = new JLabel();
    private final JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));

    private final TransactionManager manager = new TransactionManager();
    private List<Transaction> transactions = new ArrayList<>();

    public FinanceTrackerForm() {
        JPanel form = new JPanel(new GridLayout(4, 2, 8, 8));
        form.add(new JLabel("Vrsta:"));
        form.add(typeCombo);
        form.add(new JLabel("Kategorija:"));
        form.add(categoryCombo);
        form.add(new JLabel("Iznos (KM):"));
        form.add(amountField);
        form.add(new JLabel("Opis:"));
        form.add(descriptionField);

        buttons.add(addButton);
        buttons.add(updateButton);
        buttons.add(deleteButton);
        buttons.add(exportButton);
        JPanel top = new JPanel(new BorderLayout(0, 8));
        top.add(form, BorderLayout.CENTER);
        top.add(buttons, BorderLayout.SOUTH);

        JPanel summary = new JPanel(new GridLayout(1, 3));
        summary.add(incomeLabel);
        summary.add(expenseLabel);
        summary.add(balanceLabel);

        transactionTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        transactionTable.setRowHeight(24);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        mainPanel.add(top, BorderLayout.NORTH);
        mainPanel.add(new JScrollPane(transactionTable), BorderLayout.CENTER);
        mainPanel.add(summary, BorderLayout.SOUTH);

        addButton.addActionListener(e -> add());
        updateButton.addActionListener(e -> update());
        deleteButton.addActionListener(e -> delete());
        exportButton.addActionListener(e -> export());
        transactionTable.getSelectionModel().addListSelectionListener(e -> loadSelected());
        refresh();
    }

    /** Učitava odabrani red u polja za unos. */
    private void loadSelected() {
        Transaction t = selected();
        if (t == null) return;
        typeCombo.setSelectedItem(t.getType());
        categoryCombo.setSelectedItem(t.getCategory());
        amountField.setText(money(t.getAmount()));
        descriptionField.setText(t.getDescription());
    }

    private Transaction selected() {
        int row = transactionTable.getSelectedRow();
        return row < 0 ? null : transactions.get(row);
    }

    private void export() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new java.io.File("izvjestaj.txt"));
        if (chooser.showSaveDialog(mainPanel) != JFileChooser.APPROVE_OPTION) return;
        try {
            ReportExporter.export(transactions, chooser.getSelectedFile().toPath());
            message("Izvještaj je snimljen.");
        } catch (java.io.IOException ex) {
            message("Greška pri snimanju: " + ex.getMessage());
        }
    }

    private void delete() {
        Transaction t = selected();
        if (t == null) {
            message("Prvo odaberite transakciju u tabeli.");
            return;
        }
        int answer = JOptionPane.showConfirmDialog(mainPanel,
                "Jeste li sigurni da želite izbrisati ovu transakciju?",
                "Potvrda brisanja", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) return;
        manager.deleteTransaction(t);
        clearForm();
        refresh();
    }

    private void update() {
        Transaction old = selected();
        if (old == null) {
            message("Prvo odaberite transakciju u tabeli.");
            return;
        }
        Transaction t = readForm(old.getId());
        if (t == null) return;
        manager.updateTransaction(t);
        clearForm();
        refresh();
    }

    private void add() {
        Transaction t = readForm(null);
        if (t == null) return;
        manager.addTransaction(t);
        clearForm();
        refresh();
    }

    /** Čita i provjerava unos; vraća null ako unos nije ispravan. */
    private Transaction readForm(org.bson.types.ObjectId id) {
        double amount;
        try {
            amount = Double.parseDouble(amountField.getText().trim().replace(',', '.'));
        } catch (NumberFormatException ex) {
            message("Iznos mora biti broj!");
            return null;
        }
        if (!(amount > 0) || Double.isInfinite(amount)) {
            message("Iznos mora biti veći od nule!");
            return null;
        }
        String description = descriptionField.getText().trim();
        if (description.isEmpty()) {
            message("Opis ne može biti prazan!");
            return null;
        }
        return new Transaction(id, (String) typeCombo.getSelectedItem(),
                (String) categoryCombo.getSelectedItem(), amount, description);
    }

    private void clearForm() {
        amountField.setText("");
        descriptionField.setText("");
        transactionTable.clearSelection();
    }

    private void refresh() {
        transactions = manager.getAllTransactions();
        model.setRowCount(0);
        for (Transaction t : transactions) {
            model.addRow(new Object[]{t.getType(), t.getCategory(), money(t.getAmount()), t.getDescription()});
        }
        double income = TransactionManager.total(transactions, Transaction.INCOME);
        double expense = TransactionManager.total(transactions, Transaction.EXPENSE);
        incomeLabel.setText("Prihod: " + money(income) + " KM");
        expenseLabel.setText("Rashod: " + money(expense) + " KM");
        balanceLabel.setText("Saldo: " + money(income - expense) + " KM");
    }

    private static String money(double value) {
        return String.format(Locale.US, "%.2f", value);
    }

    private void message(String text) {
        JOptionPane.showMessageDialog(mainPanel, text);
    }

    public JPanel getMainPanel() { return mainPanel; }
}
