package org.example;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.util.Objects;

/**
 * Data model representing editable student profile attributes (Requirement 6).
 */
class StudentProfile {
    private String name;
    private String major;
    private double gpa;

    public StudentProfile(String name, String major, double gpa) {
        this.name = name;
        this.major = major;
        this.gpa = gpa;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getMajor() {
        return major;
    }

    public void setMajor(String major) {
        this.major = major;
    }

    public double getGpa() {
        return gpa;
    }

    public void setGpa(double gpa) {
        this.gpa = gpa;
    }
}

/**
 * Response object returned by the back-end/system after a document upload attempt (Requirement 7).
 */
class UploadResult {
    private final boolean success;
    private final String message;

    public UploadResult(boolean success, String message) {
        this.success = success;
        this.message = message;
    }

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public String formatStatus() {
        return (success ? "Success" : "Failure") + ": " + message;
    }
}

/**
 * Front-end boundary interface to connect with your back-end API/services.
 * Replace MockStudentFrontEndService with your real HTTP/REST or service client.
 */
interface StudentFrontEndService {
    boolean saveStudentProfile(StudentProfile updatedProfile) throws Exception;
    UploadResult uploadDocument(File file) throws Exception;
}

/**
 * Placeholder implementation for local testing; swap out for your back-end client.
 */
class MockStudentFrontEndService implements StudentFrontEndService {
    @Override
    public boolean saveStudentProfile(StudentProfile updatedProfile) {
        // Simulate back-end persistence confirmation
        return updatedProfile != null
                && !updatedProfile.getName().isBlank()
                && !updatedProfile.getMajor().isBlank();
    }

    @Override
    public UploadResult uploadDocument(File file) {
        if (file == null || !file.exists()) {
            return new UploadResult(false, "File not found.");
        }
        // Example validation: reject files larger than 10 MB or unsupported extensions
        long maxBytes = 10L * 1024 * 1024;
        String lowerName = file.getName().toLowerCase();
        boolean validExt = lowerName.endsWith(".pdf") || lowerName.endsWith(".docx") || lowerName.endsWith(".doc");

        if (!validExt) {
            return new UploadResult(false, "Unsupported file type (allowed: PDF, DOC, DOCX).");
        }
        if (file.length() > maxBytes) {
            return new UploadResult(false, "File exceeds 10 MB size limit.");
        }
        return new UploadResult(true, "Uploaded to server.");
    }
}

/**
 * Front-end Student Interface for Profile Editing (Req 6) and Document Upload (Req 7).
 */
public class StudentPortalFrame extends JFrame {
    private final StudentFrontEndService service;
    private final StudentProfile currentProfile;

    // Requirement 6 controls
    private final JTextField nameField = new JTextField(25);
    private final JTextField majorField = new JTextField(25);
    private final JTextField gpaField = new JTextField(10);
    private final JButton saveProfileButton = new JButton("Save Profile");
    private final JLabel profileConfirmationLabel = new JLabel(" ");

    // Requirement 7 controls
    private final JButton uploadDocumentButton = new JButton("Upload Document...");
    private final DefaultTableModel uploadsTableModel = new DefaultTableModel(
            new Object[]{"Document Filename", "System Result"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false; // Read-only history table
        }
    };
    private final JTable uploadsTable = new JTable(uploadsTableModel);

    public StudentPortalFrame(StudentFrontEndService service, StudentProfile initialProfile) {
        super("Student Portal — UASAMS");
        this.service = Objects.requireNonNull(service, "service must not be null");
        this.currentProfile = Objects.requireNonNull(initialProfile, "initialProfile must not be null");

        initFieldsFromProfile();
        buildLayout();
        wireEvents();

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 720);
        setLocationRelativeTo(null);
    }

    private void initFieldsFromProfile() {
        nameField.setText(currentProfile.getName());
        majorField.setText(currentProfile.getMajor());
        gpaField.setText(String.format("%.2f", currentProfile.getGpa()));
    }

    private void buildLayout() {
        setLayout(new BorderLayout(12, 12));
        ((JPanel) getContentPane()).setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        // --- Requirement 6: Student Profile Editing Panel ---
        JPanel profilePanel = new JPanel(new GridBagLayout());
        profilePanel.setBorder(BorderFactory.createTitledBorder("Student Profile (Requirement 6)"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0;
        profilePanel.add(new JLabel("Full Name:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        profilePanel.add(nameField, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0;
        profilePanel.add(new JLabel("Major:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        profilePanel.add(majorField, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0;
        profilePanel.add(new JLabel("GPA (0.00 - 4.00):"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        profilePanel.add(gpaField, gbc);

        JPanel saveRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        saveRow.add(saveProfileButton);
        saveRow.add(Box.createHorizontalStrut(12));
        profileConfirmationLabel.setFont(profileConfirmationLabel.getFont().deriveFont(Font.BOLD));
        saveRow.add(profileConfirmationLabel);

        gbc.gridx = 1; gbc.gridy = 3; gbc.fill = GridBagConstraints.HORIZONTAL;
        profilePanel.add(saveRow, gbc);

        // --- Requirement 7: Document Upload Panel ---
        JPanel uploadPanel = new JPanel(new BorderLayout(8, 8));
        uploadPanel.setBorder(BorderFactory.createTitledBorder("Document Upload (Requirement 7)"));

        JPanel uploadTopBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 4));
        uploadTopBar.add(uploadDocumentButton);

        uploadsTable.setFillsViewportHeight(true);
        uploadsTable.setRowHeight(24);
        JScrollPane tableScrollPane = new JScrollPane(uploadsTable);

        uploadPanel.add(uploadTopBar, BorderLayout.NORTH);
        uploadPanel.add(tableScrollPane, BorderLayout.CENTER);

        // Requirements 3-5: Scholarship search, filtering and details.
        // Keep the existing Requirements 6-7 controls together in their own tab.
        JPanel profileAndDocuments = new JPanel(new BorderLayout(12, 12));
        profileAndDocuments.add(profilePanel, BorderLayout.NORTH);
        profileAndDocuments.add(uploadPanel, BorderLayout.CENTER);

        JTabbedPane portalTabs = new JTabbedPane();
        portalTabs.addTab("Scholarships", new SearchController());
        portalTabs.addTab("Profile & Documents", profileAndDocuments);
        add(portalTabs, BorderLayout.CENTER);
    }

    private void wireEvents() {
        saveProfileButton.addActionListener(e -> handleSaveProfile());
        uploadDocumentButton.addActionListener(e -> handleDocumentUpload());
    }

    private void handleSaveProfile() {
        String name = nameField.getText().trim();
        String major = majorField.getText().trim();
        String gpaText = gpaField.getText().trim();

        if (name.isEmpty()) {
            showProfileMessage("Please enter a valid name.", new Color(176, 0, 32));
            return;
        }
        if (major.isEmpty()) {
            showProfileMessage("Please enter a valid major.", new Color(176, 0, 32));
            return;
        }

        double gpa;
        try {
            gpa = Double.parseDouble(gpaText);
            if (gpa < 0.0 || gpa > 4.0 || Double.isNaN(gpa) || Double.isInfinite(gpa)) {
                showProfileMessage("GPA must be between 0.00 and 4.00.", new Color(176, 0, 32));
                return;
            }
        } catch (NumberFormatException ex) {
            showProfileMessage("GPA must be a valid number (e.g., 3.75).", new Color(176, 0, 32));
            return;
        }

        StudentProfile candidate = new StudentProfile(name, major, gpa);
        saveProfileButton.setEnabled(false);

        // Run service call off the Event Dispatch Thread to keep the UI responsive
        SwingWorker<Boolean, Void> worker = new SwingWorker<>() {
            @Override
            protected Boolean doInBackground() throws Exception {
                return service.saveStudentProfile(candidate);
            }

            @Override
            protected void done() {
                saveProfileButton.setEnabled(true);
                try {
                    boolean confirmed = get();
                    if (confirmed) {
                        currentProfile.setName(candidate.getName());
                        currentProfile.setMajor(candidate.getMajor());
                        currentProfile.setGpa(candidate.getGpa());
                        showProfileMessage(
                                "Saved: Profile updated (" + candidate.getName() + ", "
                                        + candidate.getMajor() + ", GPA "
                                        + String.format("%.2f", candidate.getGpa()) + ").",
                                new Color(20, 110, 45)
                        );
                    } else {
                        showProfileMessage("Save failed: System did not confirm changes.", new Color(176, 0, 32));
                    }
                } catch (Exception ex) {
                    showProfileMessage("Error saving profile: " + ex.getMessage(), new Color(176, 0, 32));
                }
            }
        };
        worker.execute();
    }

    private void showProfileMessage(String text, Color color) {
        profileConfirmationLabel.setForeground(color);
        profileConfirmationLabel.setText(text);
    }

    private void handleDocumentUpload() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Select Document to Upload");
        int selection = fileChooser.showOpenDialog(this);

        if (selection != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File selectedFile = fileChooser.getSelectedFile();
        String fileName = selectedFile.getName();
        uploadDocumentButton.setEnabled(false);

        SwingWorker<UploadResult, Void> worker = new SwingWorker<>() {
            @Override
            protected UploadResult doInBackground() {
                try {
                    return service.uploadDocument(selectedFile);
                } catch (Exception ex) {
                    return new UploadResult(false, "System error: " + ex.getMessage());
                }
            }

            @Override
            protected void done() {
                uploadDocumentButton.setEnabled(true);
                try {
                    UploadResult result = get();
                    uploadsTableModel.addRow(new Object[]{fileName, result.formatStatus()});
                } catch (Exception ex) {
                    uploadsTableModel.addRow(new Object[]{fileName, "Failure: " + ex.getMessage()});
                }
            }
        };
        worker.execute();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            StudentFrontEndService service = new MockStudentFrontEndService();
            StudentProfile sampleStudent = args.length > 0
                    ? new StudentProfile(args[0], "Undeclared", 0.0)
                    : new StudentProfile("Alex Rivera", "Software Engineering", 3.65);
            new StudentPortalFrame(service, sampleStudent).setVisible(true);
        });
    }
}
