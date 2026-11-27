package com.cjlu.hrms.ui;

import com.cjlu.hrms.event.DataChangedEvent;
import com.cjlu.hrms.event.EventBus;
import com.cjlu.hrms.model.AuditEntry;
import com.cjlu.hrms.service.AuditService;
import com.cjlu.hrms.service.StatisticsService;
import com.cjlu.hrms.ui.component.BarChartPanel;
import com.cjlu.hrms.ui.component.KpiCard;
import com.cjlu.hrms.util.Formats;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.List;
import java.util.Map;

/** Landing screen: four key figures, a headcount chart and the latest audit entries. */
public class DashboardPanel extends JPanel {

    private final StatisticsService statisticsService;
    private final AuditService auditService;

    private final KpiCard employeeCard = new KpiCard("Employees", "in the organisation");
    private final KpiCard departmentCard = new KpiCard("Departments", "active units");
    private final KpiCard payrollCard = new KpiCard("Monthly payroll", "base salary + bonus");
    private final KpiCard averageCard = new KpiCard("Average salary", "per employee");
    private final BarChartPanel chart = new BarChartPanel();
    private final JPanel activityList = new JPanel();

    public DashboardPanel(StatisticsService statisticsService, AuditService auditService,
                          EventBus bus) {
        this.statisticsService = statisticsService;
        this.auditService = auditService;

        setLayout(new BorderLayout(0, 16));
        setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(22, 26, 20, 26));

        JPanel heading = new JPanel(new GridBagLayout());
        heading.setOpaque(false);
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = 0;
        constraints.gridy = 0;
        constraints.anchor = GridBagConstraints.WEST;
        heading.add(Theme.title("Dashboard"), constraints);
        constraints.gridy = 1;
        constraints.insets = new Insets(2, 0, 0, 0);
        heading.add(Theme.subtitle("A live summary of the workforce stored in the Derby database."),
                constraints);
        add(heading, BorderLayout.NORTH);

        JPanel cards = new JPanel(new GridLayout(1, 4, 14, 0));
        cards.setOpaque(false);
        cards.add(employeeCard);
        cards.add(departmentCard);
        cards.add(payrollCard);
        cards.add(averageCard);

        JPanel middle = new JPanel(new BorderLayout());
        middle.setOpaque(false);
        middle.add(cards, BorderLayout.NORTH);
        add(middle, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new GridLayout(1, 2, 14, 0));
        bottom.setOpaque(false);
        bottom.add(chartCard());
        bottom.add(activityCard());
        add(bottom, BorderLayout.SOUTH);

        bus.subscribe(DataChangedEvent.class, event -> SwingUtilities.invokeLater(this::refresh));
        refresh();
    }

    private JPanel chartCard() {
        JPanel card = new JPanel(new BorderLayout(0, 8));
        card.setBackground(Theme.CARD);
        card.setBorder(Theme.cardBorder());
        JLabel title = new JLabel("Headcount by department");
        title.setFont(Theme.font(Font.BOLD, 14));
        title.setForeground(Theme.TEXT);
        card.add(title, BorderLayout.NORTH);
        chart.setValueFormat("", 0);
        card.add(chart, BorderLayout.CENTER);
        card.setPreferredSize(new java.awt.Dimension(0, 250));
        return card;
    }

    private JPanel activityCard() {
        JPanel card = new JPanel(new BorderLayout(0, 8));
        card.setBackground(Theme.CARD);
        card.setBorder(Theme.cardBorder());
        JLabel title = new JLabel("Recent activity");
        title.setFont(Theme.font(Font.BOLD, 14));
        title.setForeground(Theme.TEXT);
        card.add(title, BorderLayout.NORTH);

        activityList.setLayout(new GridLayout(0, 1, 0, 6));
        activityList.setBackground(Theme.CARD);
        card.add(activityList, BorderLayout.CENTER);
        card.setPreferredSize(new java.awt.Dimension(0, 250));
        return card;
    }

    public void refresh() {
        employeeCard.setValue(String.valueOf(statisticsService.employeeCount()));
        departmentCard.setValue(String.valueOf(statisticsService.departmentCount()));
        payrollCard.setValue(Formats.money(statisticsService.totalMonthlyPayroll()));
        averageCard.setValue(Formats.money(statisticsService.averageSalary()));

        Map<String, Integer> headcount = statisticsService.headcountByDepartmentName();
        chart.setData(headcount);

        activityList.removeAll();
        List<AuditEntry> entries = auditService.recent(6);
        if (entries.isEmpty()) {
            JLabel empty = new JLabel("No activity recorded yet.");
            empty.setFont(Theme.small());
            empty.setForeground(Theme.MUTED);
            activityList.add(empty);
        } else {
            for (AuditEntry entry : entries) {
                JLabel line = new JLabel(Formats.dateTime(entry.getHappenedAt())
                        + "   " + entry.getActor() + "   " + entry.getDetail());
                line.setFont(Theme.small());
                line.setForeground(entry.getAction().equals("DELETE") ? Theme.DANGER : Theme.TEXT);
                line.setBorder(BorderFactory.createEmptyBorder(0, 0, 4, 0));
                activityList.add(line);
            }
        }
        activityList.revalidate();
        activityList.repaint();
        chart.repaint();
        setBackground(new Color(0xF4F6F9));
    }
}