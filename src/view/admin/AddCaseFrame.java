package view.admin;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;

import control.Court;
import enums.Specialization;
import enums.Status;
import model.Accused;
import model.Case;
import model.Judge;
import model.Lawyer;
import view.common.UIConstants;
import view.common.UIUtils;

/**
 * Internal frame for adding new cases to the system.
 */
public class AddCaseFrame extends JInternalFrame {
    private static final long serialVersionUID = 1L;
    
    private final Court court = Court.getInstance();
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
    
    // Form components
    private JComboBox<Accused> accusedCombo;
    private JComboBox<Specialization> caseTypeCombo;
    private JTextField openDateField;
    private JComboBox<Status> statusCombo;
    private JComboBox<Lawyer> lawyerCombo;
    private JComboBox<Judge> judgeCombo;
    
    // Buttons
    private JButton addButton, cancelButton;
    
    // Parent reference for callback
    private ManageCasesFrame parentFrame;

    public AddCaseFrame(ManageCasesFrame parentFrame) {
        super("Add New Case", true, true, true, true); // resizable, closable, maximizable, iconifiable
        this.parentFrame = parentFrame;
        
        setFrameIcon(null);
        setBorder(BorderFactory.createLineBorder(UIConstants.NAVY_BLUE, 2));
        getContentPane().setBackground(UIConstants.LIGHT_BACKGROUND);
        initializeComponents();
        layoutComponents();
        setupEventHandlers();
        populateComboBoxes();
        setDefaultValues();
        
        // Set responsive size based on parent desktop dimensions
        setResponsiveSize();
    }

    private void initializeComponents() {
        // Create combo boxes
        accusedCombo = new JComboBox<>();
        accusedCombo.setFont(UIConstants.DEFAULT_FONT);
        accusedCombo.setRenderer(new AccusedComboRenderer());
        accusedCombo.setPreferredSize(new Dimension(250, accusedCombo.getPreferredSize().height));
        
        caseTypeCombo = new JComboBox<>(Specialization.values());
        caseTypeCombo.setFont(UIConstants.DEFAULT_FONT);
        caseTypeCombo.setPreferredSize(new Dimension(200, caseTypeCombo.getPreferredSize().height));
        
        openDateField = new JTextField();
        openDateField.setFont(UIConstants.DEFAULT_FONT);
        openDateField.setColumns(15);
        
        statusCombo = new JComboBox<>(Status.values());
        statusCombo.setFont(UIConstants.DEFAULT_FONT);
        statusCombo.setPreferredSize(new Dimension(150, statusCombo.getPreferredSize().height));
        
        lawyerCombo = new JComboBox<>();
        lawyerCombo.setFont(UIConstants.DEFAULT_FONT);
        lawyerCombo.setRenderer(new LawyerComboRenderer());
        lawyerCombo.setPreferredSize(new Dimension(250, lawyerCombo.getPreferredSize().height));
        
        judgeCombo = new JComboBox<>();
        judgeCombo.setFont(UIConstants.DEFAULT_FONT);
        judgeCombo.setRenderer(new JudgeComboRenderer());
        judgeCombo.setPreferredSize(new Dimension(250, judgeCombo.getPreferredSize().height));
        
        // Create buttons
        addButton = UIUtils.createPrimaryButton("Add Case");
        cancelButton = new JButton("Cancel");
        cancelButton.setFont(UIConstants.DEFAULT_FONT);
    }

    private void layoutComponents() {
        setLayout(new BorderLayout(12, 12));
        getRootPane().setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        getContentPane().setBackground(UIConstants.LIGHT_BACKGROUND);
        
        // Header
        add(createHeader(), BorderLayout.NORTH);
        
        // Form
        add(createScrollableForm(), BorderLayout.CENTER);
        
        // Buttons
        add(createButtonPanel(), BorderLayout.SOUTH);
    }

    private JComponent createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UIConstants.NAVY_BLUE);
        header.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        
        JLabel title = new JLabel("Add New Case");
        title.setFont(UIConstants.TITLE_FONT);
        title.setForeground(Color.WHITE);
        header.add(title, BorderLayout.WEST);
        
        return header;
    }

    private JComponent createScrollableForm() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;
        
        int row = 0;
        
        // Accused field
        addFormField(form, gbc, row++, "Accused Person:", accusedCombo, true);
        
        // Case Type field
        addFormField(form, gbc, row++, "Case Type:", caseTypeCombo, true);
        
        // Open Date field
        addFormField(form, gbc, row++, "Open Date (dd/MM/yyyy):", openDateField, true);
        
        // Status field
        addFormField(form, gbc, row++, "Status:", statusCombo, true);
        
        // Lawyer field (optional)
        addFormField(form, gbc, row++, "Assigned Lawyer:", lawyerCombo, false);
        
        // Judge field (mandatory)
        addFormField(form, gbc, row++, "Assigned Judge:", judgeCombo, true);
        
        // Wrap form in scroll pane for small resolutions
        JScrollPane scrollPane = new JScrollPane(form);
        scrollPane.setBorder(null);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        
        return scrollPane;
    }

    private void addFormField(JPanel parent, GridBagConstraints gbc, int row, 
                            String labelText, JComponent component, boolean required) {
        // Label
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.LINE_END;
        
        JLabel label = new JLabel(labelText);
        label.setFont(UIConstants.DEFAULT_FONT);
        if (required) {
            label.setText(labelText + " *");
            label.setForeground(UIConstants.DARK_TEXT);
        }
        parent.add(label, gbc);
        
        // Component
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.LINE_START;
        
        parent.add(component, gbc);
    }

    private JComponent createButtonPanel() {
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        buttonPanel.setOpaque(false);
        
        buttonPanel.add(cancelButton);
        buttonPanel.add(addButton);
        
        return buttonPanel;
    }

    private void setupEventHandlers() {
        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                addCase();
            }
        });
        
        cancelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
        
        // Enter key on date field triggers add
        openDateField.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                addCase();
            }
        });
    }

    private void populateComboBoxes() {
        // Populate accused combo
        accusedCombo.removeAllItems();
        accusedCombo.addItem(null); // Allow no selection initially
        for (Map.Entry<Integer, Accused> entry : court.getAllAccused().entrySet()) {
            accusedCombo.addItem(entry.getValue());
        }
        
        // Populate lawyer combo
        lawyerCombo.removeAllItems();
        lawyerCombo.addItem(null); // Optional field
        for (Map.Entry<Integer, Lawyer> entry : court.getAllLawyers().entrySet()) {
            lawyerCombo.addItem(entry.getValue());
        }
        
        // Populate judge combo
        judgeCombo.removeAllItems();
        judgeCombo.addItem(null); // Allow no selection initially
        for (Map.Entry<Integer, Judge> entry : court.getSelectableJudges().entrySet()) {
            judgeCombo.addItem(entry.getValue());
        }
    }

    private void setDefaultValues() {
        // Set current date as default
        openDateField.setText(dateFormat.format(new Date()));
        
        // Set default status to inProcess
        statusCombo.setSelectedItem(Status.inProcess);
        
        // Set first specialization as default
        if (caseTypeCombo.getItemCount() > 0) {
            caseTypeCombo.setSelectedIndex(0);
        }
    }

    private void addCase() {
        try {
            // Validate required fields
            if (!validateForm()) {
                return;
            }
            
            // Get form values
            Accused accused = (Accused) accusedCombo.getSelectedItem();
            Specialization caseType = (Specialization) caseTypeCombo.getSelectedItem();
            Date openDate = dateFormat.parse(openDateField.getText().trim());
            Status status = (Status) statusCombo.getSelectedItem();
            Lawyer lawyer = (Lawyer) lawyerCombo.getSelectedItem(); // Can be null
            Judge judge = (Judge) judgeCombo.getSelectedItem(); // Required field
            
            // Create new case
            Case newCase = new Case(accused, openDate, status, caseType, lawyer);
            
            // Generate and assign automatic case code
            String caseCode = generateNextCaseCode();
            newCase.setCode(caseCode);
            
            // Add to court
            court.addCase(newCase);
            
            // Make sure we're working with the master case reference
            Case masterCase = court.getAllCases().get(newCase.getCode());
            if (masterCase != null) {
                // Use the master reference for judge assignment
                newCase = masterCase;
            }
            
            // Assign judge to case
            judge.addCase(newCase);
            
            JOptionPane.showMessageDialog(this,
                "Case " + caseCode + " added successfully and assigned to Judge " + judge.getFirstName() + " " + judge.getLastName() + "!",
                "Success",
                JOptionPane.INFORMATION_MESSAGE);
            
            // Refresh parent frame if available
            if (parentFrame != null) {
                // We'll need to add a refresh method to ManageCasesFrame
                parentFrame.refreshData();
            }
            
            // Close dialog
            dispose();
            
        } catch (ParseException ex) {
            JOptionPane.showMessageDialog(this,
                "Invalid date format. Please use dd/MM/yyyy format.",
                "Date Format Error",
                JOptionPane.WARNING_MESSAGE);
            openDateField.requestFocus();
            
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                "Error adding case: " + ex.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private boolean validateForm() {
        // Check accused selection
        if (accusedCombo.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this,
                "Please select an accused person.",
                "Validation Error",
                JOptionPane.WARNING_MESSAGE);
            accusedCombo.requestFocus();
            return false;
        }
        
        // Check case type selection
        if (caseTypeCombo.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this,
                "Please select a case type.",
                "Validation Error",
                JOptionPane.WARNING_MESSAGE);
            caseTypeCombo.requestFocus();
            return false;
        }
        
        // Check date field
        String dateText = openDateField.getText().trim();
        if (dateText.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Please enter an open date.",
                "Validation Error",
                JOptionPane.WARNING_MESSAGE);
            openDateField.requestFocus();
            return false;
        }
        
        // Validate date format
        try {
            dateFormat.setLenient(false);
            dateFormat.parse(dateText);
        } catch (ParseException ex) {
            JOptionPane.showMessageDialog(this,
                "Invalid date format. Please use dd/MM/yyyy format.",
                "Date Format Error",
                JOptionPane.WARNING_MESSAGE);
            openDateField.requestFocus();
            return false;
        }
        
        // Check status selection
        if (statusCombo.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this,
                "Please select a status.",
                "Validation Error",
                JOptionPane.WARNING_MESSAGE);
            statusCombo.requestFocus();
            return false;
        }
        
        // Check judge selection (mandatory)
        if (judgeCombo.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this,
                "Please select a judge.",
                "Validation Error",
                JOptionPane.WARNING_MESSAGE);
            judgeCombo.requestFocus();
            return false;
        }
        
        return true;
    }

    /**
     * Custom renderer for Accused combo box to show name instead of toString
     */
    private static class AccusedComboRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value,
                int index, boolean isSelected, boolean cellHasFocus) {
            super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            
            if (value == null) {
                setText("-- Select Accused --");
                setForeground(isSelected ? Color.WHITE : Color.GRAY);
            } else if (value instanceof Accused) {
                Accused accused = (Accused) value;
                setText(accused.getFirstName() + " " + accused.getLastName() + 
                       " (ID: " + accused.getId() + ")");
                setForeground(isSelected ? Color.WHITE : Color.BLACK);
            }
            
            return this;
        }
    }

    /**
     * Custom renderer for Lawyer combo box to show name instead of toString
     */
    private static class LawyerComboRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value,
                int index, boolean isSelected, boolean cellHasFocus) {
            super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            
            if (value == null) {
                setText("-- No Lawyer Assigned --");
                setForeground(isSelected ? Color.WHITE : Color.GRAY);
            } else if (value instanceof Lawyer) {
                Lawyer lawyer = (Lawyer) value;
                setText(lawyer.getFirstName() + " " + lawyer.getLastName() + 
                       " (" + lawyer.getSpecialization() + ")");
                setForeground(isSelected ? Color.WHITE : Color.BLACK);
            }
            
            return this;
        }
    }

    /**
     * Custom renderer for Judge combo box to show name instead of toString
     */
    private static class JudgeComboRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value,
                int index, boolean isSelected, boolean cellHasFocus) {
            super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            
            if (value == null) {
                setText("-- Select Judge --");
                setForeground(isSelected ? Color.WHITE : Color.GRAY);
            } else if (value instanceof Judge) {
                Judge judge = (Judge) value;
                setText(judge.getFirstName() + " " + judge.getLastName() + 
                       " (" + judge.getSpecialization() + ")");
                setForeground(isSelected ? Color.WHITE : Color.BLACK);
            }
            
            return this;
        }
    }

    /**
     * Generates the next available case code in the format C-###
     * Starting from C-101 and increasing sequentially.
     * If a case is deleted, it will reuse the available code.
     */
    private String generateNextCaseCode() {
        Map<String, Case> existingCases = court.getAllCases();
        
        // Start from C-101 and find the first available code
        int codeNumber = 101;
        String caseCode;
        
        do {
            caseCode = String.format("C-%03d", codeNumber);
            codeNumber++;
        } while (existingCases.containsKey(caseCode));
        
        return caseCode;
    }

    /**
     * Set responsive size based on parent desktop dimensions
     */
    private void setResponsiveSize() {
        // Set minimum size to ensure usability
        setMinimumSize(new Dimension(600, 400));
        
        // Initial size will be set when added to desktop pane
        setSize(600, 500);
    }

    @Override
    public void addNotify() {
        super.addNotify();
        // Adjust size to 80% of parent desktop when added
        SwingUtilities.invokeLater(() -> {
            Container parent = getParent();
            if (parent != null) {
                Dimension p = parent.getSize();
                int w = (int)(p.width * 0.8);
                int h = (int)(p.height * 0.8);
                setSize(Math.max(600, w), Math.max(400, h));
                setLocation((p.width - getWidth())/2, (p.height - getHeight())/2);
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
