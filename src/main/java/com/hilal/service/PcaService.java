package com.hilal.service;

import com.hilal.model.IrisRecord;
import org.apache.commons.math3.linear.*;
import org.apache.commons.math3.stat.correlation.Covariance;
import org.knowm.xchart.*;
import org.knowm.xchart.style.Styler;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class PcaService {

    public double[][] performPca(double[][] standardizedData) {
        RealMatrix matrix = MatrixUtils.createRealMatrix(standardizedData);
        Covariance covariance = new Covariance(matrix);
        RealMatrix covMatrix = covariance.getCovarianceMatrix();

        EigenDecomposition eigen = new EigenDecomposition(covMatrix);
        double[] eigenValues = eigen.getRealEigenvalues();

        Integer[] indices = {0, 1, 2, 3};
        Arrays.sort(indices, (a, b) -> Double.compare(eigenValues[b], eigenValues[a]));

        double totalVariance = Arrays.stream(eigenValues).sum();
        System.out.println("\n--- PCA SONUÇLARI ---");
        for (int i = 0; i < 4; i++) {
            int idx = indices[i];
            double ratio = (eigenValues[idx] / totalVariance) * 100.0;
            System.out.printf("PC%d -> Özdeğer: %.4f | Açıklanan Varyans: %%.2f%%%n", (i + 1), eigenValues[idx], ratio);
        }

        RealMatrix projectionMatrix = MatrixUtils.createRealMatrix(4, 2);
        projectionMatrix.setColumnVector(0, eigen.getEigenvector(indices[0]));
        projectionMatrix.setColumnVector(1, eigen.getEigenvector(indices[1]));

        RealMatrix pcaResult = matrix.multiply(projectionMatrix);
        return pcaResult.getData();
    }

    public void visualizePca(double[][] pcaData, List<IrisRecord> records) throws Exception {
        XYChart chart = new XYChartBuilder()
                .width(800).height(600)
                .title("Iris Veri Seti - PCA (2B İndirgeme)")
                .xAxisTitle("Temel Bileşen 1 (PC1)")
                .yAxisTitle("Temel Bileşen 2 (PC2)")
                .build();

        chart.getStyler().setDefaultSeriesRenderStyle(XYSeries.XYSeriesRenderStyle.Scatter);
        chart.getStyler().setLegendPosition(Styler.LegendPosition.InsideNE);
        chart.getStyler().setMarkerSize(8);

        Map<String, List<Double>> xMap = new LinkedHashMap<>();
        Map<String, List<Double>> yMap = new LinkedHashMap<>();

        for (int i = 0; i < records.size(); i++) {
            String species = records.get(i).getSpecies();
            xMap.computeIfAbsent(species, k -> new ArrayList<>()).add(pcaData[i][0]);
            yMap.computeIfAbsent(species, k -> new ArrayList<>()).add(pcaData[i][1]);
        }

        for (String species : xMap.keySet()) {
            chart.addSeries(species, xMap.get(species), yMap.get(species));
        }

        BitmapEncoder.saveBitmap(chart, "./iris_pca_grafik", BitmapEncoder.BitmapFormat.PNG);
        System.out.println("\n[GÖRSELLEŞTİRME] Grafik 'iris_pca_grafik.png' olarak kaydedildi.");
    }
}
