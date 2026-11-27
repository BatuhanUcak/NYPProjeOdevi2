package com.proje.service;

import com.proje.exception.InvalidDatasetException;
import com.proje.model.IrisData;
import org.apache.commons.math3.linear.*;
import org.apache.commons.math3.stat.correlation.Covariance;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartUtils;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

@Service
public class IrisPcaService {

    // 1. Veri Setinin Yüklenmesi ve Ön İşleme
    public List<IrisData> loadAndPreprocessData(String resourcePath) throws Exception {
        List<IrisData> dataset = new ArrayList<>();
        InputStream is = getClass().getClassLoader().getResourceAsStream(resourcePath);
        if (is == null) {
            throw new InvalidDatasetException("Veri seti dosyası bulunamadı: " + resourcePath);
        }

        try (BufferedReader br = new BufferedReader(new InputStreamReader(is))) {
            String line;
            boolean isHeader = true;
            while ((line = br.readLine()) != null) {
                if (isHeader) {
                    isHeader = false;
                    continue;
                }
                String[] parts = line.split(",");
                if (parts.length < 5) continue;

                double[] features = new double[4];
                for (int i = 0; i < 4; i++) {
                    features[i] = Double.parseDouble(parts[i].trim());
                }
                dataset.add(new IrisData(features, parts[4].trim()));
            }
        }
        return standardizeData(dataset);
    }

    // Z-Score Standardizasyonu (Ortalama = 0, Standart Sapma = 1)
    private List<IrisData> standardizeData(List<IrisData> rawData) {
        int n = rawData.size();
        int cols = 4;
        double[] means = new double[cols];
        double[] stds = new double[cols];

        for (IrisData d : rawData) {
            for (int j = 0; j < cols; j++) {
                means[j] += d.getFeatures()[j];
            }
        }
        for (int j = 0; j < cols; j++) {
            means[j] /= n;
        }

        for (IrisData d : rawData) {
            for (int j = 0; j < cols; j++) {
                stds[j] += Math.pow(d.getFeatures()[j] - means[j], 2);
            }
        }
        for (int j = 0; j < cols; j++) {
            stds[j] = Math.sqrt(stds[j] / (n - 1));
        }

        List<IrisData> standardized = new ArrayList<>();
        for (IrisData d : rawData) {
            double[] normFeatures = new double[cols];
            for (int j = 0; j < cols; j++) {
                normFeatures[j] = (d.getFeatures()[j] - means[j]) / stds[j];
            }
            standardized.add(new IrisData(normFeatures, d.getSpecies()));
        }
        return standardized;
    }

    // 2. Veri Setinin Kapsamı Özeti
    public void printDatasetSummary(List<IrisData> dataset) {
        System.out.println("\n--- VERİ SETİ KAPSAMI ---");
        System.out.println("Toplam Örnek Sayısı: " + dataset.size());
        System.out.println("Özellik Sayısı: 4 (Sepal Length, Sepal Width, Petal Length, Petal Width)");
        System.out.println("Sınıflar: Iris-setosa, Iris-versicolor, Iris-virginica\n");
    }

    // 3. PCA Analizi Uygulanması (4 Boyuttan 2 Boyuta İndirgeme)
    public double[][] applyPca(List<IrisData> dataset) {
        int rows = dataset.size();
        int cols = 4;
        double[][] matrixData = new double[rows][cols];

        for (int i = 0; i < rows; i++) {
            matrixData[i] = dataset.get(i).getFeatures();
        }

        RealMatrix dataMatrix = MatrixUtils.createRealMatrix(matrixData);
        Covariance covariance = new Covariance(dataMatrix);
        RealMatrix covMatrix = covariance.getCovarianceMatrix();

        EigenDecomposition eigen = new EigenDecomposition(covMatrix);
        double[] eigenValues = eigen.getRealEigenvalues();

        double totalVariance = 0;
        for (double val : eigenValues) {
            totalVariance += val;
        }

        System.out.printf("PC1 Açıklanan Varyans Oranı: %%%.2f%n", (eigenValues[0] / totalVariance) * 100);
        System.out.printf("PC2 Açıklanan Varyans Oranı: %%%.2f%n", (eigenValues[1] / totalVariance) * 100);
        System.out.printf("Toplam Korunan Bilgi (PC1 + PC2): %%%.2f%n%n", ((eigenValues[0] + eigenValues[1]) / totalVariance) * 100);

        RealMatrix projectionMatrix = MatrixUtils.createRealMatrix(cols, 2);
        projectionMatrix.setColumnVector(0, eigen.getEigenvector(0));
        projectionMatrix.setColumnVector(1, eigen.getEigenvector(1));

        RealMatrix reducedData = dataMatrix.multiply(projectionMatrix);
        return reducedData.getData();
    }

    // 4. Sonuçların Görselleştirilmesi (PNG Dosyası Olarak Kaydetme)
    public void visualizeResults(List<IrisData> dataset, double[][] pcaResults, String outputFile) throws Exception {
        XYSeries setosa = new XYSeries("Iris-setosa");
        XYSeries versicolor = new XYSeries("Iris-versicolor");
        XYSeries virginica = new XYSeries("Iris-virginica");

        for (int i = 0; i < dataset.size(); i++) {
            String species = dataset.get(i).getSpecies();
            double pc1 = pcaResults[i][0];
            double pc2 = pcaResults[i][1];

            if (species.contains("setosa")) {
                setosa.add(pc1, pc2);
            } else if (species.contains("versicolor")) {
                versicolor.add(pc1, pc2);
            } else {
                virginica.add(pc1, pc2);
            }
        }

        XYSeriesCollection collection = new XYSeriesCollection();
        collection.addSeries(setosa);
        collection.addSeries(versicolor);
        collection.addSeries(virginica);

        JFreeChart scatterPlot = ChartFactory.createScatterPlot(
                "Iris Veri Seti - PCA Sonuçları (PC1 vs PC2)",
                "Temel Bileşen 1 (PC1)",
                "Temel Bileşen 2 (PC2)",
                collection,
                PlotOrientation.VERTICAL,
                true, true, false
        );

        ChartUtils.saveChartAsPNG(new File(outputFile), scatterPlot, 800, 600);
        System.out.println("Görselleştirme kaydedildi: " + outputFile);
    }
}