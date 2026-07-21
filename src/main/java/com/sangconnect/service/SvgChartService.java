package com.sangconnect.service;

import org.springframework.stereotype.Service;

import java.util.List;

/** Petits graphiques SVG "faits main" - pas de dépendance JS/licence tierce, juste du texte généré côté serveur. */
@Service
public class SvgChartService {

    public String barChart(List<String> labels, List<Integer> values, String colorHex, int width, int height) {
        int n = labels.size();
        if (n == 0) return "<svg></svg>";
        int max = values.stream().mapToInt(Integer::intValue).max().orElse(1);
        if (max == 0) max = 1;
        int marginBottom = 24, marginTop = 10;
        int chartHeight = height - marginBottom - marginTop;
        double barWidth = (double) width / n * 0.6;
        double gap = (double) width / n;

        StringBuilder svg = new StringBuilder();
        svg.append("<svg xmlns='http://www.w3.org/2000/svg' width='").append(width)
           .append("' height='").append(height).append("' font-family='sans-serif'>");

        for (int i = 0; i < n; i++) {
            int v = values.get(i);
            double barHeight = (double) v / max * chartHeight;
            double x = i * gap + (gap - barWidth) / 2;
            double y = marginTop + (chartHeight - barHeight);
            svg.append("<rect x='").append(x).append("' y='").append(y)
               .append("' width='").append(barWidth).append("' height='").append(barHeight)
               .append("' fill='").append(colorHex).append("' rx='3'/>");
            svg.append("<text x='").append(x + barWidth / 2).append("' y='").append(height - 6)
               .append("' font-size='10' text-anchor='middle' fill='#666'>").append(labels.get(i)).append("</text>");
        }
        svg.append("</svg>");
        return svg.toString();
    }
}
