package financeapp;

import com.intellij.uiDesigner.core.GridConstraints;
import com.intellij.uiDesigner.core.GridLayoutManager;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.Dimension;
import java.awt.Insets;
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

    {
        $$$setupUI$$$();
    }

    /** Raspored iz FinanceTrackerForm.form, zapisan kao Java kod. */
    private void $$$setupUI$$$() {
        mainPanel = new JPanel(new GridLayoutManager(7, 2, new Insets(12, 12, 12, 12), 8, 8));
        String[] labels = {"Vrsta:", "Kategorija:", "Iznos (KM):", "Opis:"};
        typeCombo = new JComboBox<>();
        categoryCombo = new JComboBox<>();
        amountField = new JTextField();
        descriptionField = new JTextField();
        JComponent[] inputs = {typeCombo, categoryCombo, amountField, descriptionField};
        for (int i = 0; i < inputs.length; i++) {
            mainPanel.add(new JLabel(labels[i]), cell(i, 0, 1, 0, 0, 0));
            mainPanel.add(inputs[i], cell(i, 1, 1, 1, 6, 0));
        }

        JPanel buttons = new JPanel(new GridLayoutManager(1, 4, new Insets(0, 0, 0, 0), 8, 8));
        addButton = new JButton("Dodaj");
        updateButton = new JButton("Ažuriraj");
        deleteButton = new JButton("Briši");
        exportButton = new JButton("Export");
        JButton[] all = {addButton, updateButton, deleteButton, exportButton};
        for (int i = 0; i < all.length; i++) {
            buttons.add(all[i], cell(0, i, 1, 1, 3, 0));
        }
        mainPanel.add(buttons, new GridConstraints(4, 0, 1, 2, GridConstraints.ANCHOR_EAST,
                GridConstraints.FILL_NONE, 3, 3, null, null, null));

        transactionTable = new JTable();
        mainPanel.add(new JScrollPane(transactionTable), cell(5, 0, 2, 3, 7, 7));

        JPanel summary = new JPanel(new GridLayoutManager(1, 3, new Insets(0, 0, 0, 0), 8, 8));
        incomeLabel = new JLabel();
        expenseLabel = new JLabel();
        balanceLabel = new JLabel();
        JLabel[] totals = {incomeLabel, expenseLabel, balanceLabel};
        for (int i = 0; i < totals.length; i++) {
            summary.add(totals[i], cell(0, i, 1, 0, 6, 0));
        }
        mainPanel.add(summary, cell(6, 0, 2, 3, 3, 3));
    }

    private static GridConstraints cell(int row, int column, int span, int fill, int hPolicy, int vPolicy) {
        return new GridConstraints(row, column, 1, span, GridConstraints.ANCHOR_WEST,
                fill, hPolicy, vPolicy, (Dimension) null, null, null);
    }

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
