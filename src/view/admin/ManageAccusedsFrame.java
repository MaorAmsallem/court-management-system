package view.admin;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Map;
import view.*;

import control.Court;
import model.Accused;
import view.common.UIConstants;
import view.common.UIUtils;

/**
 * Internal frame for managing accused persons.
 * Displays all accuseds in a table with delete and refresh functionality.
 */
public class ManageAccusedsFrame extends JInternalFrame {
    private static final long serialVersionUID = 1L;

    private final Court court = Court.getInstance();
    private JTable accusedsTable;
    private DefaultTableModel tableModel;
    private JLabel statusLabel;
    private JButton addButton, editButton, deleteButton, refreshButton;

    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");

    public ManageAccusedsFrame() {
        super("Accused Management", true, true, true, true);
        setFrameIcon(null);
        setBorder(BorderFactory.createLineBorder(UIConstants.NAVY_BLUE, 2));
        getContentPane().setBackground(UIConstants.LIGHT_BACKGROUND);
        setLayout(new BorderLayout(12, 12));
        ((JComponent) getContentPane()).setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        add(buildHeader(), BorderLayout.NORTH);
        add(buildCenter(), BorderLayout.CENTER);
        add(buildStatusBar(), BorderLayout.SOUTH);

        loadAccuseds();
        updateStatusBar();
    }

    private JComponent buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        // Title
        JLabel title = new JLabel("Accused Management");
        title.setFont(UIConstants.TITLE_FONT);
        title.setForeground(UIConstants.NAVY_BLUE);
        header.add(title, BorderLayout.WEST);

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttonPanel.setOpaque(false);

        addButton = UIUtils.createPrimaryButton("Add New Accused");
        addButton.addActionListener(e -> openAddAccusedFrame());

        editButton = new JButton("Edit Selected");
        editButton.setFont(UIConstants.DEFAULT_FONT);
        editButton.setBackground(UIConstants.GOLD);
        editButton.setForeground(UIConstants.DARK_TEXT);
        editButton.setOpaque(true);
        editButton.setBorderPainted(false);
        editButton.setFocusPainted(false);
        editButton.addActionListener(e -> editSelected());

        deleteButton = createWarningButton("Delete Selected");
        deleteButton.addActionListener(e -> deleteSelected());

        refreshButton = new JButton("Refresh");
        refreshButton.setFont(UIConstants.DEFAULT_FONT);
        refreshButton.addActionListener(e -> refreshTable());

        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(refreshButton);
        header.add(buttonPanel, BorderLayout.EAST);

        return header;
    }

    private JComponent buildCenter() {
        // Create table model with columns
        String[] columnNames = {"ID", "First Name", "Last Name", "Birthdate", "Job", "Address", "Phone", "Email", "Gender"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Make table read-only
            }
        };

        accusedsTable = new JTable(tableModel);
        accusedsTable.setFont(UIConstants.DEFAULT_FONT);
        accusedsTable.getTableHeader().setFont(UIConstants.DEFAULT_FONT);
        accusedsTable.getTableHeader().setBackground(UIConstants.NAVY_BLUE);
        accusedsTable.getTableHeader().setForeground(Color.WHITE);
        accusedsTable.setRowHeight(25);
        accusedsTable.setGridColor(Color.LIGHT_GRAY);
        accusedsTable.setSelectionBackground(UIConstants.GOLD);
        accusedsTable.setSelectionForeground(UIConstants.DARK_TEXT);
        accusedsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Enable selection listener to control edit and delete buttons
        accusedsTable.getSelectionModel().addListSelectionListener(e -> {
            boolean hasSelection = accusedsTable.getSelectedRow() != -1;
            editButton.setEnabled(hasSelection);
            deleteButton.setEnabled(hasSelection);
        });

        JScrollPane scrollPane = new JScrollPane(accusedsTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(UIConstants.NAVY_BLUE, 1));
        return scrollPane;
    }

    private JComponent buildStatusBar() {
        JPanel statusBar = new JPanel(new BorderLayout());
        statusBar.setBackground(UIConstants.NAVY_BLUE);
        statusBar.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));

        statusLabel = new JLabel();
        statusLabel.setForeground(Color.WHITE);
        statusLabel.setFont(UIConstants.DEFAULT_FONT);
        statusBar.add(statusLabel, BorderLayout.WEST);

        return statusBar;
    }

    private void loadAccuseds() {
        tableModel.setRowCount(0); // Clear existing data

        Map<Integer, Accused> accuseds = court.getAllAccused();
        for (Accused accused : accuseds.values()) {
            Object[] rowData = {
                accused.getId(),
                accused.getFirstName(),
                accused.getLastName(),
                accused.getBirthdate() != null ? dateFormat.format(accused.getBirthdate()) : "N/A",
                accused.getJob() != null ? accused.getJob() : "N/A",
                accused.getAddress() != null ? accused.getAddress() : "N/A",
                accused.getPhoneNumber() != null ? accused.getPhoneNumber() : "N/A",
                accused.getEmail() != null ? accused.getEmail() : "N/A",
                accused.getGender() != null ? accused.getGender().toString() : "N/A"
            };
            tableModel.addRow(rowData);
        }

        // Initially disable edit and delete buttons
        editButton.setEnabled(false);
        deleteButton.setEnabled(false);
    }

    private void updateStatusBar() {
        int totalCount = tableModel.getRowCount();
        statusLabel.setText("Total Accuseds: " + totalCount);
    }

    private void openAddAccusedFrame() {
        AddAccusedFrame addAccusedFrame = new AddAccusedFrame();
        MainFrame parentFrame = (MainFrame) SwingUtilities.getAncestorOfClass(MainFrame.class, this);
        if (parentFrame != null) {
            parentFrame.openInternalFrame(addAccusedFrame);
        } else {
            // Fallback: show directly
            addAccusedFrame.setVisible(true);
        }
        
        // Refresh table after the frame is opened
        // Note: The actual refresh will happen when the AddAccusedFrame calls refreshManageAccusedsFrame()
    }

    /**
     * Public method to refresh data - can be called from AddAccusedFrame
     */
    public void refreshData() {
        refreshTable();
    }

    private void editSelected() {
        int selectedRow = accusedsTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                "Please select an accused person to edit.",
                "No Selection",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Get accused ID from selected row
        int accusedId = (Integer) tableModel.getValueAt(selectedRow, 0);
        
        try {
            // Find the accused in court data
            Accused accusedToEdit = Court.getInstance().getAllAccused().get(accusedId);
            
            if (accusedToEdit != null) {
                // Open edit dialog
                EditAccusedFrame editAccusedFrame = new EditAccusedFrame(accusedToEdit, this);
                MainFrame parentFrame = (MainFrame) SwingUtilities.getAncestorOfClass(MainFrame.class, this);
                if (parentFrame != null) {
                    parentFrame.openInternalFrame(editAccusedFrame);
                } else {
                    // Fallback: show directly
                    editAccusedFrame.setVisible(true);
                }
            } else {
                JOptionPane.showMessageDialog(this,
                    "Selected accused person not found.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            }
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "An error occurred while opening edit dialog:\n" + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void deleteSelected() {
        int selectedRow = accusedsTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, 
                "Please select an accused to delete.", 
                "No Selection", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Get accused ID from selected row
        int accusedId = (Integer) tableModel.getValueAt(selectedRow, 0);
        String accusedName = tableModel.getValueAt(selectedRow, 1) + " " + tableModel.getValueAt(selectedRow, 2);

        // Confirm deletion
        int result = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to delete accused '" + accusedName + "'?\n" +
            "This action cannot be undone.",
            "Confirm Deletion",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE);

        if (result == JOptionPane.YES_OPTION) {
            try {
                // Find accused by ID
                Accused accusedToDelete = null;
                for (Accused accused : court.getAllAccused().values()) {
                    if (accused.getId() == accusedId) {
                        accusedToDelete = accused;
                        break;
                    }
                }

                if (accusedToDelete != null) {
                    boolean success = court.removeAccused(accusedToDelete);
                    if (success) {
                        JOptionPane.showMessageDialog(this,
                            "Accused '" + accusedName + "' has been successfully deleted.",
                            "Success",
                            JOptionPane.INFORMATION_MESSAGE);
                        refreshTable();
                    } else {
                        JOptionPane.showMessageDialog(this,
                            "Failed to delete accused. The accused may not exist or may be referenced by active cases.",
                            "Deletion Failed",
                            JOptionPane.ERROR_MESSAGE);
                    }
                } else {
                    JOptionPane.showMessageDialog(this,
                        "Accused not found.",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this,
                    "An error occurred while deleting the accused: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void refreshTable() {
        loadAccuseds();
        updateStatusBar();
    }

    private JButton createWarningButton(String text) {
        JButton button = new JButton(text);
        button.setFont(UIConstants.DEFAULT_BOLD_FONT);
        button.setBackground(new Color(220, 53, 69)); // Bootstrap danger red
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 35, 51), 1),
            BorderFactory.createEmptyBorder(8, 16, 8, 16)
        ));
        
        // Hover effect
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                if (button.isEnabled()) {
                    button.setBackground(new Color(200, 35, 51));
                }
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                if (button.isEnabled()) {
                    button.setBackground(new Color(220, 53, 69));
                }
            }
        });
        
        return button;
    }

    @Override
    public void addNotify() {
        super.addNotify();
        // Adjust size to 85% of parent desktop when added
        SwingUtilities.invokeLater(() -> {
            Container parent = getParent();
            if (parent != null) {
                Dimension p = parent.getSize();
                int w = (int) (p.width * 0.85);
                int h = (int) (p.height * 0.85);
                setSize(w, h);
                setLocation((p.width - w) / 2, (p.height - h) / 2);
                // Ensure frame is visible and selected
                setVisible(true);
                toFront();
                try {
                    setSelected(true);
                    setIcon(false);
                } catch (Exception ignored) {}
            }
        });
    }
}
