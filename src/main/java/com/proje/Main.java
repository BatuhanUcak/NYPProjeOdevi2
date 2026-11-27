package com.proje;

import com.proje.aspect.MonitoringAspect;
import com.proje.model.IrisData;
import com.proje.service.IrisPcaService;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

import java.util.List;

@Configuration
@ComponentScan(basePackages = "com.proje")
@EnableAspectJAutoProxy
public class Main {
    public static void main(String[] args) {
        try (AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext(Main.class)) {
            IrisPcaService pcaService = context.getBean(IrisPcaService.class);
            MonitoringAspect monitoringAspect = context.getBean(MonitoringAspect.class);

            // 1. Veri Yükleme ve Ön İşleme
            List<IrisData> dataset = pcaService.loadAndPreprocessData("iris.csv");

            // 2. Veri Seti Kapsamı
            pcaService.printDatasetSummary(dataset);

            // 3. PCA Analizi
            double[][] pcaResult = pcaService.applyPca(dataset);

            // 4. Görselleştirme
            pcaService.visualizeResults(dataset, pcaResult, "iris_pca_sonuc.png");

            // 5. AOP Performans Raporu
            monitoringAspect.printPerformanceReport();

        } catch (Exception e) {
            System.err.println("Uygulama sonlandırıldı: " + e.getMessage());
        }
    }
}