package com.cjlu.hrms.ui;

import com.cjlu.hrms.model.Department;
import com.cjlu.hrms.model.Employee;
import com.cjlu.hrms.model.Manager;
import com.cjlu.hrms.service.EmployeeDraft;
import com.cjlu.hrms.service.EmployeeService;
import com.cjlu.hrms.util.Formats;
import com.cjlu.hrms.util.Validator;

import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.util.List;

/** Create / edit form for an employee, with the manager-only bonus field toggled by the type list. */
public class EmployeeDialog extends JDialog {

    private final EmployeeService service;
    private final Employee existing;

    private final JTextField nameField = new JTextField(16);
    private final JTextField emailField = new JTextField(16);
    private final JTextField phoneField = new JTextField(16);
    private final JTextField positionField = new JTextField(16);
    private final JTextField salaryField = new JTextField(16);
    private final JTextField hireDateField = new JTextField(16);
    private final JTextField bonusField = new JTextField(16);
    private final JComboBox<Department> departmentBox = new JComboBox<>();
    private final JComboBox<String> typeBox =
            new JComboBox<>(new DefaultComboBoxModel<>(new String[]{"Employee", "Manager"}));
    private final JLabel errorLabel = new JLabel(" ");

    private boolean saved;

    private EmployeeDialog(Window owner, EmployeeService service, List<Department> departments,
                           Employee existing) {
        super(owner, existing == null ? "New employee" : "Edit employee",
                ModalityType.APPLICATION_MODAL);
        this.service = service;
        this.existing = existing;

        setLayout(new BorderLayout());
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Theme.CARD);
        form.setBorder(BorderFactory.createEmptyBorder(18, 22, 6, 22));

        departmentBox.setModel(new DefaultComboBoxModel<>(departments.toArray(new Department[0])));

        int row = 0;
        addField(form, row, 0, "Full name", nameField);
        addField(form, row++, 2, "Position", positionField);
        addField(form, row, 0, "Email", emailField);
        addField(form, row++, 2, "Monthly salary", salaryField);
        addField(form, row, 0, "Phone", phoneField);
        addField(form, row++, 2, "Hire date (yyyy-MM-dd)", hireDateField);
        addField(form, row, 0, "Department", departmentBox);
        addField(form, row++, 2, "Type", typeBox);
        addField(form, row, 0, "Monthly bonus", bonusField);
        JLabel hint = new JLabel("Bonus applies to managers only.");
        hint.setFont(Theme.small());
        hint.setForeground(Theme.MUTED);
        GridBagConstraints hintConstraints = new GridBagConstraints();
        hintConstraints.gridx = 3;
        hintConstraints.gridy = row;
        hintConstraints.anchor = GridBagConstraints.WEST;
        hintConstraints.insets = new Insets(8, 6, 0, 0);
        form.add(hint, hintConstraints);
        row++;

        errorLabel.setForeground(Theme.DANGER);
        errorLabel.setFont(Theme.small());
        GridBagConstraints errorConstraints = new GridBagConstraints();
        errorConstraints.gridx = 0;
        errorConstraints.gridy = row;
        errorConstraints.gridwidth = 4;
        errorConstraints.anchor = GridBagConstraints.WEST;
        errorConstraints.insets = new Insets(10, 0, 0, 0);
        form.add(errorLabel, errorConstraints);

        JButton cancel = Theme.secondaryButton("Cancel");
        cancel.addActionListener(event -> dispose());
        JButton save = Theme.primaryButton(existing == null ? "Create employee" : "Save changes");
        save.addActionListener(event -> save());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        buttons.setBackground(Theme.CARD);
        buttons.add(cancel);
        buttons.add(save);

        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);

        for (JTextField field : List.of(nameField, emailField, phoneField, positionField,
                salaryField, hireDateField, bonusField)) {
            Theme.styleField(field);
        }
        departmentBox.setFont(Theme.body());
        typeBox.setFont(Theme.body());
        typeBox.addActionListener(event -> updateBonusState());

        if (existing == null) {
            hireDateField.setText(Formats.isoDate(java.time.LocalDate.now()));
            if (departmentBox.getItemCount() > 0) {
                departmentBox.setSelectedIndex(0);
            }
        } else {
            nameField.setText(existing.getName());
            emailField.setText(existing.getEmail());
            phoneField.setText(existing.getPhone());
            positionField.setText(existing.getPosition());
            salaryField.setText(String.valueOf(existing.getSalary()));
            hireDateField.setText(Formats.isoDate(existing.getHireDate()));
            typeBox.setSelectedIndex(existing.isManager() ? 1 : 0);
            bonusField.setText(String.valueOf(existing.getBonus()));
            for (int i = 0; i < departmentBox.getItemCount(); i++) {
                if (departmentBox.getItemAt(i).getId().equals(existing.getDepartmentId())) {
                    departmentBox.setSelectedIndex(i);
                    break;
                }
            }
        }
        updateBonusState();

        getRootPane().setDefaultButton(save);
        setSize(new Dimension(720, 400));
        setLocationRelativeTo(owner);
    }

    /** Shows the dialog and returns true when the record was saved. */
    public static boolean open(Window owner, EmployeeService service, List<Department> departments,
                               Employee existing) {
        EmployeeDialog dialog = new EmployeeDialog(owner, service, departments, existing);
        dialog.setVisible(true);
        return dialog.saved;
    }

    private void updateBonusState() {
        boolean manager = typeBox.getSelectedIndex() == 1;
        bonusField.setEnabled(manager);
        bonusField.setBackground(manager ? Theme.CARD : Theme.BACKGROUND);
        if (!manager) {
            bonusField.setText("0");
        }
    }

    private void addField(JPanel panel, int row, int column, String label, java.awt.Component field) {
        GridBagConstraints labelConstraints = new GridBagConstraints();
        labelConstraints.gridx = column;
        labelConstraints.gridy = row;
        labelConstraints.anchor = GridBagConstraints.WEST;
        labelConstraints.insets = new Insets(9, column == 0 ? 0 : 24, 0, 8);
        panel.add(Theme.fieldLabel(label), labelConstraints);

        GridBagConstraints fieldConstraints = new GridBagConstraints();
        fieldConstraints.gridx = column + 1;
        fieldConstraints.gridy = row;
        fieldConstraints.weightx = 1;
        fieldConstraints.fill = GridBagConstraints.HORIZONTAL;
        fieldConstraints.insets = new Insets(7, 0, 0, 0);
        panel.add(field, fieldConstraints);
    }

    private void save() {
        try {
            Department department = (Department) departmentBox.getSelectedItem();
            double salary = Validator.requireMoney(salaryField.getText(), "Monthly salary");
            java.time.LocalDate hireDate = Validator.parseDate(hireDateField.getText(), "Hire date");
            boolean manager = typeBox.getSelectedIndex() == 1;
            double bonus = 0.0;
            if (manager) {
                String rawBonus = bonusField.getText() == null || bonusField.getText().isBlank()
                        ? "0" : bonusField.getText();
                bonus = Validator.requireMoney(rawBonus, "Monthly bonus");
            }
            EmployeeDraft draft = EmployeeDraft.builder()
                    .name(nameField.getText())
                    .email(emailField.getText())
                    .phone(phoneField.getText())
                    .departmentId(department == null ? null : department.getId())
                    .position(positionField.getText())
                    .salary(salary)
                    .hireDate(hireDate)
                    .manager(manager)
                    .bonus(bonus)
                    .build();
            if (existing == null) {
                service.create(draft);
            } else {
                service.update(existing.getId(), draft);
            }
            saved = true;
            dispose();
        } catch (RuntimeException e) {
            errorLabel.setText(e.getMessage());
        }
    }
}