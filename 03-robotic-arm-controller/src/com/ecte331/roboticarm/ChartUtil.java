package com.ecte331.roboticarm;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.Map;

import javax.imageio.ImageIO;

/**
 * Small utility to generate a simple bar chart as a PNG image.
 *
 * Uses only java.awt and javax.imageio, both part of the standard JDK, so
 * this does not violate the "no third-party libraries" requirement in the
 * spec - no charting library (e.g. JFreeChart) was added to the project.
 */
public class ChartUtil {

    private static final Color[] PALETTE = {
            new Color(66, 133, 244),   // blue
            new Color(52, 168, 83),    // green
            new Color(251, 140, 0)     // orange
    };

    public static void generateBarChart(String title, String yAxisLabel,
                                         Map<String, Double> data, String outputPath) throws IOException {

        int width = 600;
        int height = 420;
        int chartAreaLeft = 70;
        int chartAreaRight = width - 40;
        int chartAreaTop = 60;
        int chartAreaBottom = height - 70;
        int chartAreaWidth = chartAreaRight - chartAreaLeft;
        int chartAreaHeight = chartAreaBottom - chartAreaTop;

        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // background
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, width, height);

        // title
        g.setColor(Color.BLACK);
        g.setFont(new Font("SansSerif", Font.BOLD, 18));
        g.drawString(title, chartAreaLeft, 30);

        double maxValue = 0;
        for (double v : data.values()) {
            if (v > maxValue) maxValue = v;
        }
        maxValue = maxValue * 1.2; // headroom above tallest bar
        if (maxValue == 0) maxValue = 1;

        // axes
        g.setColor(Color.BLACK);
        g.drawLine(chartAreaLeft, chartAreaTop, chartAreaLeft, chartAreaBottom);
        g.drawLine(chartAreaLeft, chartAreaBottom, chartAreaRight, chartAreaBottom);

        g.setFont(new Font("SansSerif", Font.PLAIN, 12));
        g.drawString(yAxisLabel, 15, chartAreaTop - 15);

        // gridlines with value labels (5 horizontal lines)
        g.setColor(new Color(220, 220, 220));
        for (int i = 1; i <= 4; i++) {
            int y = chartAreaBottom - (chartAreaHeight * i / 4);
            g.drawLine(chartAreaLeft, y, chartAreaRight, y);
            g.setColor(Color.GRAY);
            String label = String.format("%.0f", (maxValue * i / 4));
            g.drawString(label, chartAreaLeft - 45, y + 4);
            g.setColor(new Color(220, 220, 220));
        }

        int barCount = data.size();
        int barGap = 40;
        int barWidth = (chartAreaWidth - (barGap * (barCount + 1))) / Math.max(barCount, 1);

        int i = 0;
        int x = chartAreaLeft + barGap;
        g.setFont(new Font("SansSerif", Font.PLAIN, 13));

        for (Map.Entry<String, Double> entry : data.entrySet()) {
            double value = entry.getValue();
            int barHeight = (int) ((value / maxValue) * chartAreaHeight);
            int barY = chartAreaBottom - barHeight;

            g.setColor(PALETTE[i % PALETTE.length]);
            g.fillRect(x, barY, barWidth, barHeight);
            g.setColor(Color.BLACK);
            g.drawRect(x, barY, barWidth, barHeight);

            String valueLabel = String.format("%.1f", value);
            g.drawString(valueLabel, x + (barWidth / 2) - (valueLabel.length() * 3), barY - 8);

            String categoryLabel = entry.getKey();
            g.drawString(categoryLabel, x + (barWidth / 2) - (categoryLabel.length() * 3), chartAreaBottom + 20);

            x += barWidth + barGap;
            i++;
        }

        g.dispose();

        File outFile = new File(outputPath);
        if (outFile.getParentFile() != null) {
            outFile.getParentFile().mkdirs();
        }
        ImageIO.write(image, "png", outFile);
        System.out.println("Chart saved to: " + outFile.getAbsolutePath());
    }
}