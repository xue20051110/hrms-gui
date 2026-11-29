package com.cjlu.hrms.ui;

import com.cjlu.hrms.event.DataChangedEvent;
import com.cjlu.hrms.event.EventBus;
import com.cjlu.hrms.model.Department;
import com.cjlu.hrms.service.DepartmentService;
import com.cjlu.hrms.service.EmployeeService;
import com.cjlu.hrms.ui.component.Tables;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.table.AbstractTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Department list screen: table plus add / edit / delete actions. */
public class DepartmentPanel extends JPanel {

    private final DepartmentService service;
    private final EmployeeService employeeService;
    private final DepartmentTableModel model = new DepartmentTableModel();
    private final JTable table = new JTable(model);
    private final JLabel summary = new JLabel();

    public DepartmentPanel(DepartmentService service, EmployeeService employeeService, EventBus bus) {
        this.service = service;
        this.employeeService = employeeService;

        setLayout(new BorderLayout(0, 14));
        setBackground(Theme.BACKGROUND);
        setBorder(javax.swing.BorderFactory.createEmptyBorder(22, 26, 20, 26));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JPanel titles = new JPanel(new GridBagLayout());
        titles.setOpaque(false);
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = 0;
        constraints.gridy = 0;
        constraints.anchor = GridBagConstraints.WEST;
        titles.add(Theme.title("Departments"), constraints);
        constraints.gridy = 1;
        constraints.insets = new Insets(2, 0, 0, 0);
        titles.add(Theme.subtitle("Create departments and see how many people sit in each one."),
                constraints);
        header.add(titles, BorderLayout.WEST);

        JButton add = Theme.primaryButton("+ New department");
        add.addActionListener(event -> createDepartment());
        JButton edit = Theme.secondaryButton("Edit");
        edit.addActionListener(event -> editDepartment());
        JButton delete = Theme.dangerButton("Delete");
        delete.addActionListener(event -> deleteDepartment());

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 12));
        actions.setOpaque(false);
        actions.add(delete);
        actions.add(edit);
        actions.add(add);
        header.add(actions, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        Tables.style(table);
        table.getColumnModel().getColumn(0).setPreferredWidth(70);
        table.getColumnModel().getColumn(1).setPreferredWidth(220);
        table.getColumnModel().getColumn(2).setPreferredWidth(150);
        table.getColumnModel().getColumn(3).setPreferredWidth(380);
        table.getColumnModel().getColumn(4).setPreferredWidth(70);
        table.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                updateSelectionActions(edit, delete);
            }
        });
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent event) {
                if (event.getClickCount() == 2 && table.getSelectedRow() >= 0) {
                    editDepartment();
                }
            }
        });

        JPanel center = new JPanel(new BorderLayout(0, 10));
        center.setOpaque(false);
        center.add(Tables.scroll(table), BorderLayout.CENTER);
        summary.setFont(Theme.small());
        summary.setForeground(Theme.MUTED);
        center.add(summary, BorderLayout.SOUTH);
        add(center, BorderLayout.CENTER);

        updateSelectionActions(edit, delete);
        bus.subscribe(DataChangedEvent.class, event -> SwingUtilities.invokeLater(this::refresh));
        refresh();
    }

    public void refresh() {
        List<Department> departments = service.findAll();
        Map<String, Integer> counts = service.headcountByDepartment();
        model.setRows(departments, counts);
        int staff = counts.values().stream().mapToInt(Integer::intValue).sum();
        summary.setText(departments.size() + " department(s) · " + staff + " employee(s) assigned");
    }

    private void updateSelectionActions(JButton edit, JButton delete) {
        boolean selected = table.getSelectedRow() >= 0;
        edit.setEnabled(selected);
        delete.setEnabled(selected);
    }

    private Department selected() {
        int row = table.getSelectedRow();
        return row < 0 ? null : model.row(table.convertRowIndexToModel(row));
    }

    private void createDepartment() {
        if (DepartmentDialog.open(SwingUtilities.getWindowAncestor(this), service, null)) {
            refresh();
        }
    }

    private void editDepartment() {
        Department department = selected();
        if (department == null) {
            return;
        }
        if (DepartmentDialog.open(SwingUtilities.getWindowAncestor(this), service, department)) {
            refresh();
        }
    }

    private void deleteDepartment() {
        Department department = selected();
        if (department == null) {
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this,
                "Delete \"" + department.getName() + "\"?", "Delete department",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.WARNING_MESSAGE);
        if (answer != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            service.delete(department.getId());
            refresh();
        } catch (RuntimeException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Cannot delete",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private static final class DepartmentTableModel extends AbstractTableModel {

        private static final String[] COLUMNS =
                {"ID", "Name", "Location", "Description", "Staff"};
        private final List<Department> rows = new ArrayList<>();
        private Map<String, Integer> counts = Map.of();

        void setRows(List<Department> departments, Map<String, Integer> headcounts) {
            rows.clear();
            rows.addAll(departments);
            counts = headcounts;
            fireTableDataChanged();
        }

        Department row(int index) {
            return rows.get(index);
        }

        @Override
        public int getRowCount() {
            return rows.size();
        }

        @Override
        public int getColumnCount() {
            return COLUMNS.length;
        }

        @Override
        public String getColumnName(int column) {
            return COLUMNS[column];
        }

        @Override
        public Object getValueAt(int rowIndex, int columnIndex) {
            Department department = rows.get(rowIndex);
            return switch (columnIndex) {
                case 0 -> department.getId();
                case 1 -> department.getName();
                case 2 -> department.getLocation();
                case 3 -> department.getDescription();
                case 4 -> String.valueOf(counts.getOrDefault(department.getId(), 0));
                default -> "";
            };
        }
    }
}