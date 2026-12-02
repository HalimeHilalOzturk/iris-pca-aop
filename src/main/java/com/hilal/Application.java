package com.hilal;

import com.hilal.aspect.MonitoringAspect;
import com.hilal.model.IrisRecord;
import com.hilal.service.DataService;
import com.hilal.service.PcaService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.util.List;

@SpringBootApplication
public class Application {

    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }

    @Bean
    public CommandLineRunner run(DataService dataService, PcaService pcaService, MonitoringAspect aspect) {
        return args -> {
            System.out.println("=== IRIS PCA & AOP ANALİZ SİSTEMİ BAŞLATILIYOR ===");

            List<IrisRecord> records = dataService.loadIrisData("iris.csv");
            dataService.printDatasetSummary(records);

            double[][] standardized = dataService.standardizeFeatures(records);

            double[][] pcaResult = pcaService.performPca(standardized);

            pcaService.visualizePca(pcaResult, records);

            aspect.printPerformanceReport();
        };
    }
}
