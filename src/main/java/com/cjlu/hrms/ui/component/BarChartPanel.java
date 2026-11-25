package com.cjlu.hrms.ui.component;

import com.cjlu.hrms.ui.Theme;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Lightweight horizontal bar chart painted with Java2D. It replaces a charting library for a need
 * this small and keeps the build dependency-free.
 */
public class BarChartPanel extends JPanel {

    private final Map<String, Double> values = new LinkedHashMap<>();
    private String valueSuffix = "";
    private int decimals = 0;

    public BarChartPanel() {
        setBackground(Theme.CARD);
        setPreferredSize(new Dimension(420, 220));
    }

    public void setData(Map<String, ? extends Number> data) {
        values.clear();
        data.forEach((key, value) -> values.put(key, value == null ? 0.0 : value.doubleValue()));
        repaint();
    }

    public void setValueFormat(String suffix, int decimals) {
        this.valueSuffix = suffix;
        this.decimals = decimals;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int left = 130;
        int right = 70;
        int top = 12;
        int bottom = 12;
        int width = getWidth() - left - right;
        int height = getHeight() - top - bottom;

        g.setFont(Theme.small());
        FontMetrics metrics = g.getFontMetrics();

        if (values.isEmpty()) {
            g.setColor(Theme.MUTED);
            g.drawString("No data yet.", left, top + 20);
            g.dispose();
            return;
        }

        double max = values.values().stream().mapToDouble(Double::doubleValue).max().orElse(1.0);
        if (max <= 0) {
            max = 1.0;
        }

        int rows = values.size();
        int rowHeight = Math.max(24, height / rows);
        int barHeight = Math.min(18, rowHeight - 8);
        int index = 0;
        for (Map.Entry<String, Double> entry : values.entrySet()) {
            int y = top + index * rowHeight;
            int barWidth = (int) Math.round((entry.getValue() / max) * width);

            g.setColor(Theme.TEXT);
            String label = entry.getKey();
            while (metrics.stringWidth(label) > left - 12 && label.length() > 3) {
                label = label.substring(0, label.length() - 2);
            }
            g.drawString(label, 0, y + barHeight - 2);

            g.setColor(new Color(0xE8EDF5));
            g.fillRoundRect(left, y + 2, width, barHeight, 8, 8);
            g.setColor(index == 0 ? Theme.NAVY : Theme.ACCENT);
            g.fillRoundRect(left, y + 2, Math.max(barWidth, 3), barHeight, 8, 8);

            g.setColor(Theme.MUTED);
            String text = String.format("%." + decimals + "f", entry.getValue()) + valueSuffix;
            g.drawString(text, left + width + 10, y + barHeight - 2);
            index++;
        }
        g.dispose();
    }
}