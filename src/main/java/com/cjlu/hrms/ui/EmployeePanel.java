package com.cjlu.hrms.ui;

import com.cjlu.hrms.event.DataChangedEvent;
import com.cjlu.hrms.event.EventBus;
import com.cjlu.hrms.model.Department;
import com.cjlu.hrms.model.Employee;
import com.cjlu.hrms.service.DepartmentService;
import com.cjlu.hrms.service.EmployeeService;
import com.cjlu.hrms.service.StatisticsService;
import com.cjlu.hrms.ui.component.Tables;
import com.cjlu.hrms.util.Formats;

import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.AbstractTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Employee list screen: filter bar, sortable table and the CRUD / transfer actions. */
public class EmployeePanel extends JPanel {

    private static final Department ALL_DEPARTMENTS =
            new Department("", "All departments", "", "");

    private final EmployeeService service;
    private final StatisticsService statisticsService;
    private final DepartmentService departmentService;

    private final EmployeeTableModel model = new EmployeeTableModel();
    private final JTable table = new JTable(model);
    private final JTextField keywordField = new JTextField(18);
    private final JComboBox<Department> departmentFilter = new JComboBox<>();
    private final JLabel summary = new JLabel();

    private String keyword = "";
    private String departmentId = "";

    public EmployeePanel(EmployeeService service, DepartmentService departmentService,
                         StatisticsService statisticsService, EventBus bus) {
        this.service = service;
        this.departmentService = departmentService;
        this.statisticsService = statisticsService;

        setLayout(new BorderLayout(0, 12));
        setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(22, 26, 20, 26));

        add(header(), BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(0, 10));
        center.setOpaque(false);
        center.add(filterBar(), BorderLayout.NORTH);
        Tables.style(table);
        table.setAutoCreateRowSorter(true);
        int[] widths = {60, 80, 150, 130, 150, 80, 100, 110, 110};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
        table.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                updateActions();
            }
        });
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent event) {
                if (event.getClickCount() == 2 && table.getSelectedRow() >= 0) {
                    editEmployee();
                }
            }
        });
        center.add(Tables.scroll(table), BorderLayout.CENTER);
        summary.setFont(Theme.small());
        summary.setForeground(Theme.MUTED);
        center.add(summary, BorderLayout.SOUTH);
        add(center, BorderLayout.CENTER);

        bus.subscribe(DataChangedEvent.class, event -> SwingUtilities.invokeLater(this::refresh));
        reloadDepartments();
        refresh();
    }

    private JPanel header() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JPanel titles = new JPanel(new GridBagLayout());
        titles.setOpaque(false);
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = 0;
        constraints.gridy = 0;
        constraints.anchor = GridBagConstraints.WEST;
        titles.add(Theme.title("Employees"), constraints);
        constraints.gridy = 1;
        constraints.insets = new Insets(2, 0, 0, 0);
        titles.add(Theme.subtitle("Search the staff list, then add, edit, remove or transfer a person."),
                constraints);
        header.add(titles, BorderLayout.WEST);

        JButton add = Theme.primaryButton("+ New employee");
        add.addActionListener(event -> createEmployee());
        JButton edit = Theme.secondaryButton("Edit");
        edit.addActionListener(event -> editEmployee());
        JButton move = Theme.secondaryButton("Transfer");
        move.addActionListener(event -> transferEmployee());
        JButton delete = Theme.dangerButton("Delete");
        delete.addActionListener(event -> deleteEmployee());

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 12));
        actions.setOpaque(false);
        actions.add(delete);
        actions.add(move);
        actions.add(edit);
        actions.add(add);
        header.add(actions, BorderLayout.EAST);

        this.actionButtons = new JButton[]{edit, move, delete};
        return header;
    }

    private JButton[] actionButtons;

    private JPanel filterBar() {
        JPanel card = new JPanel(new BorderLayout(12, 0));
        card.setBackground(Theme.CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        left.setOpaque(false);
        JLabel searchLabel = new JLabel("Search");
        searchLabel.setFont(Theme.fieldLabel("").getFont());
        left.add(searchLabel);
        Theme.styleField(keywordField);
        keywordField.setToolTipText("Name, employee number or position");
        keywordField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent event) {
                if (event.getKeyCode() == KeyEvent.VK_ENTER) {
                    applyFilter();
                }
            }
        });
        left.add(keywordField);

        JLabel departmentLabel = new JLabel("Department");
        departmentLabel.setFont(Theme.font(java.awt.Font.BOLD, 12));
        departmentLabel.setForeground(Theme.MUTED);
        left.add(departmentLabel);
        departmentFilter.setFont(Theme.body());
        departmentFilter.setPreferredSize(new java.awt.Dimension(180, 30));
        left.add(departmentFilter);

        JButton search = Theme.secondaryButton("Search");
        search.addActionListener(event -> applyFilter());
        JButton reset = Theme.secondaryButton("Reset");
        reset.addActionListener(event -> {
            keywordField.setText("");
            departmentFilter.setSelectedIndex(0);
            keyword = "";
            departmentId = "";
            refresh();
        });
        left.add(search);
        left.add(reset);
        card.add(left, BorderLayout.WEST);
        return card;
    }

    private void reloadDepartments() {
        Object selected = departmentFilter.getSelectedItem();
        DefaultComboBoxModel<Department> comboModel = new DefaultComboBoxModel<>();
        comboModel.addElement(ALL_DEPARTMENTS);
        for (Department department : departmentService.findAll()) {
            comboModel.addElement(department);
        }
        departmentFilter.setModel(comboModel);
        if (selected instanceof Department previous) {
            for (int i = 0; i < comboModel.getSize(); i++) {
                if (comboModel.getElementAt(i).getId().equals(previous.getId())) {
                    departmentFilter.setSelectedIndex(i);
                    return;
                }
            }
        }
        departmentFilter.setSelectedIndex(0);
    }

    private void applyFilter() {
        keyword = keywordField.getText();
        Department department = (Department) departmentFilter.getSelectedItem();
        departmentId = department == null ? "" : department.getId();
        refresh();
    }

    public void refresh() {
        List<Employee> employees = service.search(keyword, departmentId);
        Map<String, String> departmentNames = new LinkedHashMap<>();
        departmentService.findAll().forEach(d -> departmentNames.put(d.getId(), d.getName()));
        model.setRows(employees, departmentNames);
        int total = statisticsService.employeeCount();
        summary.setText("Showing " + employees.size() + " of " + total + " employee(s)");
        updateActions();
    }

    private void updateActions() {
        boolean selected = table.getSelectedRow() >= 0;
        if (actionButtons != null) {
            for (JButton button : actionButtons) {
                button.setEnabled(selected);
            }
        }
    }

    private Employee selected() {
        int row = table.getSelectedRow();
        return row < 0 ? null : model.row(table.convertRowIndexToModel(row));
    }

    private void createEmployee() {
        if (EmployeeDialog.open(SwingUtilities.getWindowAncestor(this), service,
                departmentService.findAll(), null)) {
            reloadDepartments();
            refresh();
        }
    }

    private void editEmployee() {
        Employee employee = selected();
        if (employee == null) {
            return;
        }
        if (EmployeeDialog.open(SwingUtilities.getWindowAncestor(this), service,
                departmentService.findAll(), employee)) {
            reloadDepartments();
            refresh();
        }
    }

    private void deleteEmployee() {
        Employee employee = selected();
        if (employee == null) {
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this,
                "Remove " + employee.getName() + " (" + employee.getEmployeeNo() + ")?",
                "Delete employee", JOptionPane.OK_CANCEL_OPTION, JOptionPane.WARNING_MESSAGE);
        if (answer != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            service.delete(employee.getId());
            refresh();
        } catch (RuntimeException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Cannot delete",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void transferEmployee() {
        Employee employee = selected();
        if (employee == null) {
            return;
        }
        List<Department> departments = departmentService.findAll();
        JComboBox<Department> box = new JComboBox<>(departments.toArray(new Department[0]));
        for (int i = 0; i < box.getItemCount(); i++) {
            if (box.getItemAt(i).getId().equals(employee.getDepartmentId())) {
                box.setSelectedIndex(i);
                break;
            }
        }
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.add(new JLabel("Move " + employee.getName() + " to:"), BorderLayout.NORTH);
        panel.add(box, BorderLayout.CENTER);
        int answer = JOptionPane.showConfirmDialog(this, panel, "Transfer employee",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (answer != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            service.assignDepartment(employee.getId(),
                    ((Department) box.getSelectedItem()).getId());
            refresh();
        } catch (RuntimeException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Cannot transfer",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private static final class EmployeeTableModel extends AbstractTableModel {

        private static final String[] COLUMNS = {"ID", "No.", "Name", "Department", "Position",
                "Type", "Salary", "Hire date", "Monthly pay"};
        private final List<Employee> rows = new ArrayList<>();
        private Map<String, String> departmentNames = Map.of();

        void setRows(List<Employee> employees, Map<String, String> names) {
            rows.clear();
            rows.addAll(employees);
            departmentNames = names;
            fireTableDataChanged();
        }

        Employee row(int index) {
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
            Employee employee = rows.get(rowIndex);
            return switch (columnIndex) {
                case 0 -> employee.getId();
                case 1 -> employee.getEmployeeNo();
                case 2 -> employee.getName();
                case 3 -> departmentNames.getOrDefault(employee.getDepartmentId(), "—");
                case 4 -> employee.getPosition();
                case 5 -> employee.getRole();
                case 6 -> Formats.money(employee.getSalary());
                case 7 -> Formats.date(employee.getHireDate());
                case 8 -> Formats.money(employee.calculateMonthlyPay());
                default -> "";
            };
        }
    }
}