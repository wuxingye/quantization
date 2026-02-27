package com.quant.backtest.chart;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartUtils;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.renderer.xy.XYLineAndShapeRenderer;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;
import org.springframework.stereotype.Component;

import java.awt.*;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

@Component
public class EquityCurveChart {

    public byte[] generateChart(List<LocalDate> dates, List<BigDecimal> equityCurve, String title) throws IOException {
        XYSeries series = new XYSeries("资金曲线");
        
        for (int i = 0; i < dates.size(); i++) {
            Date date = Date.from(dates.get(i).atStartOfDay(ZoneId.systemDefault()).toInstant());
            series.add(date.getTime(), equityCurve.get(i).doubleValue());
        }

        XYSeriesCollection dataset = new XYSeriesCollection(series);
        
        JFreeChart chart = ChartFactory.createXYLineChart(
                title,
                "日期",
                "资金",
                dataset,
                PlotOrientation.VERTICAL,
                true,
                true,
                false
        );

        XYPlot plot = chart.getXYPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setDomainGridlinePaint(Color.LIGHT_GRAY);
        plot.setRangeGridlinePaint(Color.LIGHT_GRAY);
        
        XYLineAndShapeRenderer renderer = new XYLineAndShapeRenderer();
        renderer.setSeriesPaint(0, new Color(79, 129, 189));
        renderer.setSeriesStroke(0, new BasicStroke(2.0f));
        plot.setRenderer(renderer);

        chart.getTitle().setFont(new Font("微软雅黑", Font.BOLD, 16));

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ChartUtils.writeChartAsPNG(out, chart, 1200, 600);
        
        return out.toByteArray();
    }

    public byte[] generateDrawdownChart(List<LocalDate> dates, List<BigDecimal> drawdowns) throws IOException {
        XYSeries series = new XYSeries("回撤曲线");
        
        for (int i = 0; i < dates.size(); i++) {
            Date date = Date.from(dates.get(i).atStartOfDay(ZoneId.systemDefault()).toInstant());
            series.add(date.getTime(), drawdowns.get(i).doubleValue());
        }

        XYSeriesCollection dataset = new XYSeriesCollection(series);
        
        JFreeChart chart = ChartFactory.createXYLineChart(
                "回撤分析",
                "日期",
                "回撤(%)",
                dataset,
                PlotOrientation.VERTICAL,
                true,
                true,
                false
        );

        XYPlot plot = chart.getXYPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setDomainGridlinePaint(Color.LIGHT_GRAY);
        plot.setRangeGridlinePaint(Color.LIGHT_GRAY);
        
        XYLineAndShapeRenderer renderer = new XYLineAndShapeRenderer();
        renderer.setSeriesPaint(0, new Color(192, 80, 77));
        renderer.setSeriesStroke(0, new BasicStroke(2.0f));
        plot.setRenderer(renderer);

        chart.getTitle().setFont(new Font("微软雅黑", Font.BOLD, 16));

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ChartUtils.writeChartAsPNG(out, chart, 1200, 400);
        
        return out.toByteArray();
    }
}
