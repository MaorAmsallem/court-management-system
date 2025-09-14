package view.admin;

import javax.swing.*;
import java.awt.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;

import control.Court;
import enums.Gender;
import enums.Specialization;
import exceptions.InvalidBirthDateException;
import exceptions.PersonAlreadyExistException;
import model.Department;
import model.Judge;
import model.Lawyer;
import view.common.UIConstants;
import view.common.UIUtils;

public class AddEmployeeFrame extends JInternalFrame {
    private static final long serialVersionUID = 1L;

    private final Court court = Court.getInstance();

    private JComboBox<String> typeCombo;
    private JTextField idField, firstNameField, lastNameField, birthDateField, addressField, phoneField, emailField;
    private JComboBox<Gender> genderCombo;
    private JComboBox<Specialization> specializationCombo;
    private JTextField licenseField, salaryField, experienceField;
    private JComboBox<Department> departmentCombo;

    private JButton addButton, clearButton, cancelButton;

    private final SimpleDateFormat dateFmt = new SimpleDateFormat("dd/MM/yyyy");

    public AddEmployeeFrame() {
        super("Add New Employee", true, true, true, true);
        setBorder(BorderFactory.createLineBorder(UIConstants.NAVY_BLUE,2));
        getContentPane().setBackground(UIConstants.LIGHT_BACKGROUND);
        setLayout(new BorderLayout(12,12));
        ((JComponent)getContentPane()).setBorder(BorderFactory.createEmptyBorder(16,16,16,16));

        add(buildHeader(), BorderLayout.NORTH);
        add(buildForm(), BorderLayout.CENTER);
        add(buildButtons(), BorderLayout.SOUTH);

        // Don't pack() or setVisible() here - let the parent handle it
    }

    private JComponent buildHeader() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(UIConstants.NAVY_BLUE);
        p.setBorder(BorderFactory.createEmptyBorder(10,14,10,14));
        JLabel title = new JLabel("Add New Employee");
        title.setFont(UIConstants.TITLE_FONT);
        title.setForeground(Color.WHITE);
        p.add(title, BorderLayout.WEST);
        return p;
    }

    private JComponent buildForm() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6,6,6,6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;

        int row = 0;

        // Employee Type
        typeCombo = new JComboBox<>(new String[]{"Judge","Lawyer"});
        typeCombo.setMaximumSize(new Dimension(150, typeCombo.getPreferredSize().height));
        addField(form, gbc, row++, "Employee Type", typeCombo);

        // Personal Information Separator
        addSectionLabel(form, gbc, row++, "Personal Information");

        idField = new JTextField(15);
        firstNameField = new JTextField(15);
        lastNameField = new JTextField(15);
        birthDateField = new JTextField(15);
        addressField = new JTextField(15);
        phoneField = new JTextField(15);
        emailField = new JTextField(15);
        genderCombo = new JComboBox<>(Gender.values());
        genderCombo.setMaximumSize(new Dimension(120, genderCombo.getPreferredSize().height));

        addField(form, gbc, row++, "ID", idField);
        addField(form, gbc, row++, "First Name", firstNameField);
        addField(form, gbc, row++, "Last Name", lastNameField);
        addField(form, gbc, row++, "Birth Date (dd/MM/yyyy)", birthDateField);
        addField(form, gbc, row++, "Address", addressField);
        addField(form, gbc, row++, "Phone", phoneField);
        addField(form, gbc, row++, "Email", emailField);
        addField(form, gbc, row++, "Gender", genderCombo);

        // Professional Information
        addSectionLabel(form, gbc, row++, "Professional Information");
        specializationCombo = new JComboBox<>(Specialization.values());
        specializationCombo.setMaximumSize(new Dimension(180, specializationCombo.getPreferredSize().height));
        licenseField = new JTextField(15);
        salaryField = new JTextField(15);
        experienceField = new JTextField(15);
        addField(form, gbc, row++, "Specialization", specializationCombo);
        addField(form, gbc, row++, "License Number", licenseField);
        addField(form, gbc, row++, "Salary", salaryField);
        addField(form, gbc, row++, "Experience Years", experienceField);

        // Department
        addSectionLabel(form, gbc, row++, "Department Assignment");
        departmentCombo = new JComboBox<>();
        departmentCombo.setMaximumSize(new Dimension(200, departmentCombo.getPreferredSize().height));
        populateDepartments();
        addField(form, gbc, row++, "Department", departmentCombo);

        typeCombo.addActionListener(e -> toggleExperienceField());
        toggleExperienceField();

        return new JScrollPane(form);
    }

    private void addSectionLabel(JPanel panel, GridBagConstraints gbc, int row, String text) {
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 2; gbc.weightx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.anchor = GridBagConstraints.WEST;
        JLabel lbl = new JLabel(text);
        lbl.setFont(UIConstants.DEFAULT_BOLD_FONT);
        lbl.setForeground(UIConstants.DARK_TEXT);
        panel.add(lbl, gbc);
        gbc.gridwidth = 1;
    }

    private void addField(JPanel panel, GridBagConstraints gbc, int row, String label, JComponent comp) {
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0; gbc.fill = GridBagConstraints.NONE; gbc.anchor = GridBagConstraints.LINE_END;
        JLabel l = new JLabel(label + ": ");
        l.setFont(UIConstants.DEFAULT_FONT);
        panel.add(l, gbc);
        gbc.gridx = 1; gbc.weightx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.anchor = GridBagConstraints.LINE_START;
        comp.setFont(UIConstants.DEFAULT_FONT);
        
        // Set maximum size to prevent fields from becoming too wide
        if (comp instanceof JTextField) {
            comp.setMaximumSize(new Dimension(250, comp.getPreferredSize().height));
        } else if (comp instanceof JComboBox) {
            // For ComboBox, use a more restrictive fill to prevent stretching
            gbc.fill = GridBagConstraints.NONE;
            gbc.anchor = GridBagConstraints.LINE_START;
        }
        
        panel.add(comp, gbc);
    }

    private JComponent buildButtons() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        p.setOpaque(false);
        addButton = UIUtils.createPrimaryButton("Add Employee");
        clearButton = new JButton("Clear Form");
        cancelButton = new JButton("Cancel");
        clearButton.setFont(UIConstants.DEFAULT_FONT);
        cancelButton.setFont(UIConstants.DEFAULT_FONT);
        p.add(cancelButton);
        p.add(clearButton);
        p.add(addButton);
        attachActions();
        return p;
    }

    private void attachActions() {
        cancelButton.addActionListener(e -> dispose());
        clearButton.addActionListener(e -> clearForm());
        addButton.addActionListener(e -> addEmployee());
    }

    private void clearForm() {
        for (JTextField tf : new JTextField[]{idField, firstNameField, lastNameField, birthDateField, addressField, phoneField, emailField, licenseField, salaryField, experienceField}) {
            if (tf != null) tf.setText("");
        }
        genderCombo.setSelectedIndex(0);
        specializationCombo.setSelectedIndex(0);
        departmentCombo.setSelectedIndex(departmentCombo.getItemCount() > 0 ? 0 : -1);
        typeCombo.setSelectedIndex(0);
        toggleExperienceField();
    }

    private void toggleExperienceField() {
        boolean judge = "Judge".equals(typeCombo.getSelectedItem());
        experienceField.setEnabled(judge);
        experienceField.setVisible(judge);
        experienceField.getParent().revalidate();
        experienceField.getParent().repaint();
    }

    private void populateDepartments() {
        departmentCombo.removeAllItems();
        for (Map.Entry<Integer, Department> e : court.getAllDepartments().entrySet()) {
            departmentCombo.addItem(e.getValue());
        }
    }

    private Date parseDate(String text) throws ParseException {
        dateFmt.setLenient(false);
        return dateFmt.parse(text);
    }

    private void addEmployee() {
        try {
            // Basic validation
            if (isEmpty(idField) || isEmpty(firstNameField) || isEmpty(lastNameField) || isEmpty(birthDateField) || isEmpty(licenseField) || isEmpty(salaryField)) {
                JOptionPane.showMessageDialog(this, "Please fill required fields", "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int id = parseInt(idField, "ID");
            int license = parseInt(licenseField, "License Number");
            double salary = parseDouble(salaryField, "Salary");
            int experience = 0;
            boolean isJudge = "Judge".equals(typeCombo.getSelectedItem());
            if (isJudge) {
                if (isEmpty(experienceField)) { JOptionPane.showMessageDialog(this, "Experience Years required for Judge", "Validation", JOptionPane.WARNING_MESSAGE); return; }
                experience = parseInt(experienceField, "Experience Years");
            }
            Date birthDate = parseDate(birthDateField.getText().trim());
            Gender gender = (Gender) genderCombo.getSelectedItem();
            Specialization spec = (Specialization) specializationCombo.getSelectedItem();
            Department dept = (Department) departmentCombo.getSelectedItem();

            if (dept == null) {
                JOptionPane.showMessageDialog(this, "Please select a department", "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (isJudge) {
                Judge judge = new Judge(id, firstNameField.getText().trim(), lastNameField.getText().trim(), birthDate,
                        addressField.getText().trim(), phoneField.getText().trim(), emailField.getText().trim(), gender,
                        spec, license, salary, experience);
                court.addJudge(judge);
                court.addJudgeToDepartment(dept, judge);
                JOptionPane.showMessageDialog(this, "Judge added successfully", "Success", JOptionPane.INFORMATION_MESSAGE);
                clearForm();
            } else {
                Lawyer lawyer = new Lawyer(id, firstNameField.getText().trim(), lastNameField.getText().trim(), birthDate,
                        addressField.getText().trim(), phoneField.getText().trim(), emailField.getText().trim(), gender,
                        spec, license, salary);
                court.addLawyer(lawyer);
                court.addLawyerToDepartment(dept, lawyer);
                JOptionPane.showMessageDialog(this, "Lawyer added successfully", "Success", JOptionPane.INFORMATION_MESSAGE);
                clearForm();
            }
        } catch (PersonAlreadyExistException ex) {
            JOptionPane.showMessageDialog(this, "Employee already exists: " + ex.getMessage(), "Duplicate", JOptionPane.WARNING_MESSAGE);
        } catch (InvalidBirthDateException ex) {
            JOptionPane.showMessageDialog(this, "Invalid birth date: " + ex.getMessage(), "Validation", JOptionPane.WARNING_MESSAGE);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Number Format", JOptionPane.WARNING_MESSAGE);
        } catch (ParseException ex) {
            JOptionPane.showMessageDialog(this, "Date must be in format dd/MM/yyyy", "Date Parse", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Unexpected error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private int parseInt(JTextField tf, String name) { return Integer.parseInt(tf.getText().trim()); }
    private double parseDouble(JTextField tf, String name) { return Double.parseDouble(tf.getText().trim()); }
    private boolean isEmpty(JTextField tf) { return tf.getText().trim().isEmpty(); }

    @Override
    public void addNotify() {
        super.addNotify();
        // Apply responsive sizing using UIUtils - using form size for narrower width
        UIUtils.makeInternalFrameResponsive(this, 0.45, 0.75, 520, 650);
    }
}
