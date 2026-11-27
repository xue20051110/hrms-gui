package com.cjlu.hrms.ui;

import com.cjlu.hrms.event.DataChangedEvent;
import com.cjlu.hrms.event.EventBus;
import com.cjlu.hrms.service.StatisticsService;
import com.cjlu.hrms.ui.component.BarChartPanel;
import com.cjlu.hrms.ui.component.Tables;
import com.cjlu.hrms.util.Formats;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.table.AbstractTableModel;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Payroll and headcount statistics per department. */
public class StatisticsPanel extends JPanel {

    private final StatisticsService statisticsService;
    private final StatisticsTableModel model = new StatisticsTableModel();
    private final JTable table = new JTable(model);
    private final BarChartPanel chart = new BarChartPanel();
    private final JLabel payrollLabel = new JLabel();

    public StatisticsPanel(StatisticsService statisticsService, EventBus bus) {
        this.statisticsService = statisticsService;

        setLayout(new BorderLayout(0, 14));
        setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(22, 26, 20, 26));

        JPanel heading = new JPanel(new GridBagLayout());
        heading.setOpaque(false);
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = 0;
        constraints.gridy = 0;
        constraints.anchor = GridBagConstraints.WEST;
        heading.add(Theme.title("Statistics"), constraints);
        constraints.gridy = 1;
        constraints.insets = new Insets(2, 0, 0, 0);
        heading.add(Theme.subtitle("Average base salary per department, calculated with SQL and streams."),
                constraints);
        add(heading, BorderLayout.NORTH);

        JPanel chartCard = new JPanel(new BorderLayout(0, 8));
        chartCard.setBackground(Theme.CARD);
        chartCard.setBorder(Theme.cardBorder());
        JLabel chartTitle = new JLabel("Average salary by department");
        chartTitle.setFont(Theme.font(Font.BOLD, 14));
        chartTitle.setForeground(Theme.TEXT);
        chartCard.add(chartTitle, BorderLayout.NORTH);
        chart.setValueFormat("", 0);
        chartCard.add(chart, BorderLayout.CENTER);
        chartCard.setPreferredSize(new java.awt.Dimension(0, 240));
        add(chartCard, BorderLayout.CENTER);

        JPanel lower = new JPanel(new BorderLayout(0, 10));
        lower.setOpaque(false);
        Tables.style(table);
        table.getColumnModel().getColumn(0).setPreferredWidth(240);
        table.getColumnModel().getColumn(1).setPreferredWidth(80);
        table.getColumnModel().getColumn(2).setPreferredWidth(120);
        lower.add(Tables.scroll(table), BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        payrollLabel.setFont(Theme.font(Font.BOLD, 14));
        payrollLabel.setForeground(Theme.TEXT);
        footer.add(payrollLabel, BorderLayout.WEST);
        lower.add(footer, BorderLayout.SOUTH);
        lower.setPreferredSize(new java.awt.Dimension(0, 220));
        add(lower, BorderLayout.SOUTH);

        bus.subscribe(DataChangedEvent.class, event -> SwingUtilities.invokeLater(this::refresh));
        refresh();
    }

    public void refresh() {
        Map<String, Integer> headcount = statisticsService.headcountByDepartmentName();
        Map<String, Double> averages = statisticsService.averageSalaryByDepartmentName();
        List<Object[]> rows = new ArrayList<>();
        headcount.forEach((department, staff) -> rows.add(new Object[]{
                department, staff, Formats.money(averages.getOrDefault(department, 0.0))}));
        model.setRows(rows);
        chart.setData(averages);
        payrollLabel.setText("Total monthly payroll: "
                + Formats.money(statisticsService.totalMonthlyPayroll())
                + "      Average salary: " + Formats.money(statisticsService.averageSalary()));
    }

    private static final class StatisticsTableModel extends AbstractTableModel {

        private static final String[] COLUMNS = {"Department", "Headcount", "Average salary"};
        private final List<Object[]> rows = new ArrayList<>();

        void setRows(List<Object[]> data) {
            rows.clear();
            rows.addAll(data);
            fireTableDataChanged();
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
            return rows.get(rowIndex)[columnIndex];
        }
    }
}