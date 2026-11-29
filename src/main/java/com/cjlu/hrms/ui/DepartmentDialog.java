package com.cjlu.hrms.ui;

import com.cjlu.hrms.model.Department;
import com.cjlu.hrms.service.DepartmentService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;

/** Create / edit form for a department. Validation failures are shown inside the dialog. */
public class DepartmentDialog extends JDialog {

    private final DepartmentService service;
    private final Department existing;

    private final JTextField nameField = new JTextField(24);
    private final JTextField locationField = new JTextField(24);
    private final JTextArea descriptionArea = new JTextArea(3, 24);
    private final JLabel errorLabel = new JLabel(" ");

    private boolean saved;

    private DepartmentDialog(Window owner, DepartmentService service, Department existing) {
        super(owner, existing == null ? "New department" : "Edit department",
                ModalityType.APPLICATION_MODAL);
        this.service = service;
        this.existing = existing;

        setLayout(new BorderLayout());
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Theme.CARD);
        form.setBorder(BorderFactory.createEmptyBorder(20, 22, 8, 22));
        int row = 0;
        row = addRow(form, row, "Department name", nameField);
        row = addRow(form, row, "Location", locationField);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        Theme.styleField(descriptionArea);
        JScrollPane descriptionScroll = new JScrollPane(descriptionArea);
        descriptionScroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        row = addRow(form, row, "Description", descriptionScroll);

        errorLabel.setForeground(Theme.DANGER);
        errorLabel.setFont(Theme.small());
        GridBagConstraints errorConstraints = new GridBagConstraints();
        errorConstraints.gridx = 0;
        errorConstraints.gridy = row;
        errorConstraints.gridwidth = 2;
        errorConstraints.anchor = GridBagConstraints.WEST;
        errorConstraints.insets = new Insets(6, 0, 0, 0);
        form.add(errorLabel, errorConstraints);

        JButton cancel = Theme.secondaryButton("Cancel");
        cancel.addActionListener(event -> dispose());
        JButton save = Theme.primaryButton(existing == null ? "Create department" : "Save changes");
        save.addActionListener(event -> save());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        buttons.setBackground(Theme.CARD);
        buttons.add(cancel);
        buttons.add(save);

        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);

        if (existing != null) {
            nameField.setText(existing.getName());
            locationField.setText(existing.getLocation());
            descriptionArea.setText(existing.getDescription());
        }
        Theme.styleField(nameField);
        Theme.styleField(locationField);

        getRootPane().setDefaultButton(save);
        setSize(new Dimension(460, existing == null ? 340 : 340));
        setLocationRelativeTo(owner);
    }

    /** Shows the dialog and returns true when the record was saved. */
    public static boolean open(Window owner, DepartmentService service, Department existing) {
        DepartmentDialog dialog = new DepartmentDialog(owner, service, existing);
        dialog.setVisible(true);
        return dialog.saved;
    }

    private int addRow(JPanel panel, int row, String label, java.awt.Component field) {
        GridBagConstraints labelConstraints = new GridBagConstraints();
        labelConstraints.gridx = 0;
        labelConstraints.gridy = row;
        labelConstraints.anchor = GridBagConstraints.NORTHWEST;
        labelConstraints.insets = new Insets(8, 0, 0, 12);
        panel.add(Theme.fieldLabel(label), labelConstraints);

        GridBagConstraints fieldConstraints = new GridBagConstraints();
        fieldConstraints.gridx = 1;
        fieldConstraints.gridy = row;
        fieldConstraints.weightx = 1;
        fieldConstraints.fill = GridBagConstraints.HORIZONTAL;
        fieldConstraints.insets = new Insets(6, 0, 0, 0);
        panel.add(field, fieldConstraints);
        return row + 1;
    }

    private void save() {
        try {
            if (existing == null) {
                service.create(nameField.getText(), locationField.getText(),
                        descriptionArea.getText());
            } else {
                service.update(existing.getId(), nameField.getText(), locationField.getText(),
                        descriptionArea.getText());
            }
            saved = true;
            dispose();
        } catch (RuntimeException e) {
            errorLabel.setText(e.getMessage());
        }
    }
}