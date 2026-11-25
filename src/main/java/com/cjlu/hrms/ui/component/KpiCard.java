package com.cjlu.hrms.ui.component;

import com.cjlu.hrms.ui.Theme;

import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Dimension;

/** Small white card that shows one number and its caption on the dashboard. */
public class KpiCard extends JPanel {

    private final JLabel valueLabel = new JLabel("0");

    public KpiCard(String caption, String hint) {
        setLayout(new BorderLayout(0, 6));
        setBackground(Theme.CARD);
        setBorder(Theme.cardBorder());
        setPreferredSize(new Dimension(210, 108));

        JLabel captionLabel = new JLabel(caption.toUpperCase());
        captionLabel.setFont(Theme.font(java.awt.Font.BOLD, 11));
        captionLabel.setForeground(Theme.MUTED);

        valueLabel.setFont(Theme.font(java.awt.Font.BOLD, 26));
        valueLabel.setForeground(Theme.TEXT);

        JLabel hintLabel = new JLabel(hint);
        hintLabel.setFont(Theme.small());
        hintLabel.setForeground(Theme.MUTED);

        add(captionLabel, BorderLayout.NORTH);
        add(valueLabel, BorderLayout.CENTER);
        add(hintLabel, BorderLayout.SOUTH);
    }

    public void setValue(String value) {
        valueLabel.setText(value);
    }
}