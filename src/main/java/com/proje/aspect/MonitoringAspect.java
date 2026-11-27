package com.proje.aspect;

import com.proje.exception.InvalidDatasetException;
import com.proje.model.IrisData;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Aspect
@Component
public class MonitoringAspect {

    private static final Logger logger = LoggerFactory.getLogger(MonitoringAspect.class);
    private final Map<String, Long> executionTimes = new HashMap<>();
    private final Map<String, Long> memoryUsages = new HashMap<>();

    // 1. Veri Doğrulama Kontrolleri (@Before)
    @Before("execution(* com.proje.service.IrisPcaService.applyPca(..)) && args(dataset)")
    public void validateDataset(JoinPoint joinPoint, List<IrisData> dataset) {
        logger.info("[AOP - DOĞRULAMA] {} metodu için veri seti kontrol ediliyor...", joinPoint.getSignature().getName());

        if (dataset == null || dataset.isEmpty()) {
            throw new InvalidDatasetException("Veri seti boş veya null olamaz!");
        }
        for (int i = 0; i < dataset.size(); i++) {
            double[] f = dataset.get(i).getFeatures();
            if (f == null || f.length != 4) {
                throw new InvalidDatasetException("Satır " + i + " eksik özellik içeriyor!");
            }
            for (double val : f) {
                if (Double.isNaN(val) || Double.isInfinite(val)) {
                    throw new InvalidDatasetException("Satır " + i + " geçersiz sayısal değer (NaN/Infinite) içeriyor!");
                }
            }
        }
        logger.info("[AOP - DOĞRULAMA] Başarılı! {} kayıt doğrulandı.", dataset.size());
    }

    // 2. Metod Çağrılarının Zamanlaması, Loglanması ve Performans Metrikleri (@Around)
    @Around("execution(* com.proje.service.IrisPcaService.*(..))")
    public Object monitorPerformanceAndLog(ProceedingJoinPoint joinPoint) throws Throwable {
        String methodName = joinPoint.getSignature().getName();
        logger.info("[AOP - LOG] Başlatılıyor -> Metod: {}", methodName);

        Runtime runtime = Runtime.getRuntime();
        long memoryBefore = runtime.totalMemory() - runtime.freeMemory();
        long startTime = System.nanoTime();

        Object result = joinPoint.proceed();

        long endTime = System.nanoTime();
        long memoryAfter = runtime.totalMemory() - runtime.freeMemory();

        long durationMs = (endTime - startTime) / 1_000_000;
        long memoryUsedKb = Math.max(0, (memoryAfter - memoryBefore) / 1024);

        executionTimes.put(methodName, durationMs);
        memoryUsages.put(methodName, memoryUsedKb);

        logger.info("[AOP - PERFORMANS] Tamamlandı -> Metod: {} | Süre: {} ms | Bellek Değişimi: {} KB",
                methodName, durationMs, memoryUsedKb);

        return result;
    }

    // 3. Hata Yönetimi (@AfterThrowing)
    @AfterThrowing(pointcut = "execution(* com.proje.service.IrisPcaService.*(..))", throwing = "ex")
    public void handleException(JoinPoint joinPoint, Throwable ex) {
        logger.error("[AOP - HATA YAKALAMA] Metod: {} | Hata Tipi: {} | Mesaj: {}",
                joinPoint.getSignature().getName(), ex.getClass().getSimpleName(), ex.getMessage());
    }

    // 4. Toplanan Tüm Performans Metriklerini Raporlama
    public void printPerformanceReport() {
        System.out.println("\n================ AOP PERFORMANS METRİKLERİ RAPORU ================");
        executionTimes.forEach((method, time) -> {
            long mem = memoryUsages.getOrDefault(method, 0L);
            System.out.printf("Metod: %-25s | Süre: %4d ms | Bellek: %5d KB%n", method, time, mem);
        });
        System.out.println("==================================================================\n");
    }
}