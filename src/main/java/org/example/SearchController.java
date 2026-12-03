package org.example;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/** Student scholarship search, filtering, and details panel (Requirements 3-5). */
public class SearchController extends JPanel {
    private final ScholarshipFrontEndService service;
    private List<Scholarship> results = List.of();

    // Requirement 3: Search controls
    private final JTextField searchField = new JTextField(22);
    private final JButton searchButton = new JButton("Search / Apply Filters");
    private final JButton clearButton = new JButton("Clear All");
    private final JLabel statusLabel = new JLabel(" ");

    // Requirement 4: Optional filters
    private final JTextField earliestDeadlineField = new JTextField(10);
    private final JTextField latestDeadlineField = new JTextField(10);
    private final JTextField minimumAwardField = new JTextField(8);
    private final JTextField maximumAwardField = new JTextField(8);

    // Requirement 5: Read-only listing and selected scholarship details
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"Scholarship Name", "Award Amount", "Application Deadline"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable resultsTable = new JTable(tableModel);
    private final JTextArea detailsArea = new JTextArea(9, 40);

    public SearchController() {
        this(new MockScholarshipFrontEndService());
    }

    public SearchController(ScholarshipFrontEndService service) {
        this.service = Objects.requireNonNull(service);
        buildLayout();
        wireEvents();
        handleSearch();
    }

    private void buildLayout() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel searchPanel = new JPanel(new GridBagLayout());
        searchPanel.setBorder(BorderFactory.createTitledBorder("Search and Filter (Requirements 3 & 4)"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 5, 4, 5);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        addField(searchPanel, gbc, 0, 0, "Scholarship name:", searchField);
        addField(searchPanel, gbc, 1, 0, "Deadline from:", earliestDeadlineField);
        addField(searchPanel, gbc, 1, 2, "Deadline through:", latestDeadlineField);
        addField(searchPanel, gbc, 2, 0, "Minimum award ($):", minimumAwardField);
        addField(searchPanel, gbc, 2, 2, "Maximum award ($):", maximumAwardField);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 4;
        searchPanel.add(new JLabel("Dates: YYYY-MM-DD. Awards: whole dollars. Blank filters = any."), gbc);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        buttons.add(searchButton);
        buttons.add(clearButton);
        gbc.gridy = 4;
        searchPanel.add(buttons, gbc);
        gbc.gridy = 5;
        searchPanel.add(statusLabel, gbc);
        add(searchPanel, BorderLayout.NORTH);

        resultsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        resultsTable.setFillsViewportHeight(true);
        resultsTable.setRowHeight(24);
        resultsTable.getColumnModel().getColumn(0).setPreferredWidth(280);
        detailsArea.setEditable(false);
        detailsArea.setLineWrap(true);
        detailsArea.setWrapStyleWord(true);
        detailsArea.setMargin(new Insets(8, 8, 8, 8));
        JScrollPane detailsScroll = new JScrollPane(detailsArea);
        detailsScroll.setBorder(BorderFactory.createTitledBorder("Scholarship Details (Requirement 5) — select a row"));
        JScrollPane tableScroll = new JScrollPane(resultsTable);
        tableScroll.setBorder(BorderFactory.createTitledBorder("Scholarship Listings"));
        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, tableScroll, detailsScroll);
        split.setResizeWeight(0.5);
        add(split, BorderLayout.CENTER);
    }

    private void addField(JPanel panel, GridBagConstraints gbc, int row, int column,
                          String label, JTextField field) {
        gbc.gridwidth = 1; gbc.gridy = row; gbc.gridx = column; gbc.weightx = 0;
        panel.add(new JLabel(label), gbc);
        gbc.gridx = column + 1; gbc.weightx = 1;
        panel.add(field, gbc);
    }

    private void wireEvents() {
        searchButton.addActionListener(e -> handleSearch());
        searchField.addActionListener(e -> handleSearch());
        earliestDeadlineField.addActionListener(e -> handleSearch());
        latestDeadlineField.addActionListener(e -> handleSearch());
        minimumAwardField.addActionListener(e -> handleSearch());
        maximumAwardField.addActionListener(e -> handleSearch());
        clearButton.addActionListener(e -> {
            searchField.setText("");
            earliestDeadlineField.setText("");
            latestDeadlineField.setText("");
            minimumAwardField.setText("");
            maximumAwardField.setText("");
            handleSearch();
        });
        resultsTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) showSelectedScholarship();
        });
    }

    private void handleSearch() {
        try {
            LocalDate earliest = parseDate(earliestDeadlineField.getText());
            LocalDate latest = parseDate(latestDeadlineField.getText());
            Integer minimum = parseAward(minimumAwardField.getText());
            Integer maximum = parseAward(maximumAwardField.getText());
            if (earliest != null && latest != null && earliest.isAfter(latest)) {
                throw new IllegalArgumentException("Start deadline must not be after end deadline.");
            }
            if (minimum != null && maximum != null && minimum > maximum) {
                throw new IllegalArgumentException("Minimum award must not exceed maximum award.");
            }

            // Display exactly the listings returned by the service.
            List<Scholarship> returned = service.searchScholarships(searchField.getText(), earliest, latest, minimum, maximum);
            displayResults(returned);
            statusLabel.setForeground(new Color(20, 110, 45));
            statusLabel.setText(results.isEmpty() ? "No scholarships found." : results.size() + " scholarship(s) found.");
        } catch (IllegalArgumentException ex) {
            displayResults(List.of());
            statusLabel.setForeground(new Color(176, 0, 32));
            statusLabel.setText(ex.getMessage());
        } catch (RuntimeException ex) {
            displayResults(List.of());
            statusLabel.setForeground(new Color(176, 0, 32));
            statusLabel.setText("Search failed. Please try again.");
        }
    }

    private void displayResults(List<Scholarship> returned) {
        resultsTable.clearSelection();
        tableModel.setRowCount(0);
        results = List.copyOf(returned);
        for (Scholarship scholarship : results) {
            tableModel.addRow(new Object[]{scholarship.name(), formatAward(scholarship.awardAmount()),
                    scholarship.applicationDeadline()});
        }
        detailsArea.setText("Select a scholarship to view its details.");
    }

    private void showSelectedScholarship() {
        int row = resultsTable.getSelectedRow();
        if (row < 0 || row >= results.size()) {
            detailsArea.setText("Select a scholarship to view its details.");
            return;
        }
        Scholarship scholarship = results.get(resultsTable.convertRowIndexToModel(row));
        detailsArea.setText("Name: " + scholarship.name()
                + "\n\nDescription: " + scholarship.description()
                + "\n\nEligibility Criteria: " + scholarship.eligibilityCriteria()
                + "\n\nAward Amount: " + formatAward(scholarship.awardAmount())
                + "\nApplication Deadline: " + scholarship.applicationDeadline());
        detailsArea.setCaretPosition(0);
    }

    private static LocalDate parseDate(String value) {
        if (value.isBlank()) return null;
        try {
            return LocalDate.parse(value.trim());
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Enter a valid deadline using YYYY-MM-DD.");
        }
    }

    private static Integer parseAward(String value) {
        if (value.isBlank()) return null;
        try {
            int amount = Integer.parseInt(value.trim());
            if (amount < 0) throw new NumberFormatException();
            return amount;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Enter a nonnegative whole-dollar award amount.");
        }
    }

    private static String formatAward(int amount) {
        return String.format(Locale.US, "$%,d", amount);
    }
}
