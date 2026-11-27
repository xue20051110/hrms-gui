package com.cjlu.hrms.ui;

import com.cjlu.hrms.event.DataChangedEvent;
import com.cjlu.hrms.event.EventBus;
import com.cjlu.hrms.model.AuditEntry;
import com.cjlu.hrms.service.AuditService;
import com.cjlu.hrms.ui.component.Tables;
import com.cjlu.hrms.util.Formats;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.table.AbstractTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;

/** Read-only view over AUDIT_LOG, written by the AuditService observer. */
public class ActivityPanel extends JPanel {

    private final AuditService auditService;
    private final AuditTableModel model = new AuditTableModel();
    private final JTable table = new JTable(model);
    private final JLabel summary = new JLabel();

    public ActivityPanel(AuditService auditService, EventBus bus) {
        this.auditService = auditService;

        setLayout(new BorderLayout(0, 12));
        setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(22, 26, 20, 26));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JPanel titles = new JPanel(new java.awt.GridBagLayout());
        titles.setOpaque(false);
        java.awt.GridBagConstraints constraints = new java.awt.GridBagConstraints();
        constraints.gridx = 0;
        constraints.gridy = 0;
        constraints.anchor = java.awt.GridBagConstraints.WEST;
        titles.add(Theme.title("Activity log"), constraints);
        constraints.gridy = 1;
        constraints.insets = new java.awt.Insets(2, 0, 0, 0);
        titles.add(Theme.subtitle("Every change made through the application, newest first."), constraints);
        header.add(titles, BorderLayout.WEST);

        JButton refresh = Theme.secondaryButton("Refresh");
        refresh.addActionListener(event -> refresh());
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 12));
        actions.setOpaque(false);
        actions.add(refresh);
        header.add(actions, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        Tables.style(table);
        int[] widths = {130, 90, 90, 100, 80, 380};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }

        JPanel center = new JPanel(new BorderLayout(0, 10));
        center.setOpaque(false);
        center.add(Tables.scroll(table), BorderLayout.CENTER);
        summary.setFont(Theme.small());
        summary.setForeground(Theme.MUTED);
        center.add(summary, BorderLayout.SOUTH);
        add(center, BorderLayout.CENTER);

        bus.subscribe(DataChangedEvent.class, event -> SwingUtilities.invokeLater(this::refresh));
        refresh();
    }

    public void refresh() {
        List<AuditEntry> entries = auditService.recent(200);
        model.setRows(entries);
        summary.setText(entries.size() + " entr" + (entries.size() == 1 ? "y" : "ies")
                + " shown (maximum 200)");
    }

    private static final class AuditTableModel extends AbstractTableModel {

        private static final String[] COLUMNS = {"When", "User", "Action", "Entity", "Record", "Detail"};
        private final List<AuditEntry> rows = new ArrayList<>();

        void setRows(List<AuditEntry> entries) {
            rows.clear();
            rows.addAll(entries);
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
            AuditEntry entry = rows.get(rowIndex);
            return switch (columnIndex) {
                case 0 -> Formats.dateTime(entry.getHappenedAt());
                case 1 -> entry.getActor();
                case 2 -> entry.getAction();
                case 3 -> entry.getEntity();
                case 4 -> entry.getEntityId();
                case 5 -> entry.getDetail();
                default -> "";
            };
        }
    }
}