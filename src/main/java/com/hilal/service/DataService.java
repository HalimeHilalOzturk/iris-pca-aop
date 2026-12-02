package com.hilal.service;

import com.hilal.model.IrisRecord;
import org.apache.commons.math3.stat.descriptive.DescriptiveStatistics;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class DataService {

    public List<IrisRecord> loadIrisData(String fileName) throws Exception {
        List<IrisRecord> records = new ArrayList<>();
        ClassPathResource resource = new ClassPathResource(fileName);
        try (BufferedReader br = new BufferedReader(new InputStreamReader(resource.getInputStream()))) {
            String line = br.readLine();
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split(",");
                records.add(new IrisRecord(
                        Double.parseDouble(parts[0].trim()),
                        Double.parseDouble(parts[1].trim()),
                        Double.parseDouble(parts[2].trim()),
                        Double.parseDouble(parts[3].trim()),
                        parts[4].trim()
                ));
            }
        }
        return records;
    }

    public void printDatasetSummary(List<IrisRecord> records) {
        System.out.println("\n--- VERİ SETİ ÖZETİ ---");
        System.out.println("Toplam Kayıt Sayısı: " + records.size());
        System.out.println("Özellik (Sütun) Sayısı: 4 (sepal_length, sepal_width, petal_length, petal_width) + 1 Hedef (species)");
        Map<String, Long> counts = records.stream()
                .collect(Collectors.groupingBy(IrisRecord::getSpecies, Collectors.counting()));
        System.out.println("Tür Dağılımı: " + counts);
    }

    public double[][] standardizeFeatures(List<IrisRecord> records) {
        int n = records.size();
        int cols = 4;
        double[][] raw = new double[n][cols];
        for (int i = 0; i < n; i++) {
            raw[i] = records.get(i).toFeatureArray();
        }

        double[][] standardized = new double[n][cols];
        for (int j = 0; j < cols; j++) {
            DescriptiveStatistics stats = new DescriptiveStatistics();
            for (int i = 0; i < n; i++) stats.addValue(raw[i][j]);
            double mean = stats.getMean();
            double std = stats.getStandardDeviation();
            for (int i = 0; i < n; i++) {
                standardized[i][j] = (raw[i][j] - mean) / std;
            }
        }
        return standardized;
    }
}
