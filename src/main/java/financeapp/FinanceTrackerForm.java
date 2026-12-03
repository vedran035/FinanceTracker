package financeapp;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Glavni prozor aplikacije. */
public class FinanceTrackerForm {
    // Komponente kreira IntelliJ GUI Designer (FinanceTrackerForm.form)
    private JPanel mainPanel;
    private JComboBox<String> typeCombo;
    private JComboBox<String> categoryCombo;
    private JTextField amountField;
    private JTextField descriptionField;
    private JButton addButton;
    private JButton updateButton;
    private JButton deleteButton;
    private JButton exportButton;
    private JTable transactionTable;
    private JLabel incomeLabel;
    private JLabel expenseLabel;
    private JLabel balanceLabel;

    private final DefaultTableModel model = new DefaultTableModel(new String[]{"Vrsta", "Kategorija", "Iznos", "Opis"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) { return false; }
    };

    private final TransactionManager manager = new TransactionManager();
    private List<Transaction> transactions = new ArrayList<>();

    public FinanceTrackerForm() {
        typeCombo.setModel(new DefaultComboBoxModel<>(new String[]{Transaction.INCOME, Transaction.EXPENSE}));
        categoryCombo.setModel(new DefaultComboBoxModel<>(Transaction.CATEGORIES));
        transactionTable.setModel(model);
        transactionTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        transactionTable.setRowHeight(24);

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
