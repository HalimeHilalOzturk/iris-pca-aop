package com.hilal.aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.stereotype.Component;

import java.io.FileWriter;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.util.*;

@Aspect
@Component
public class MonitoringAspect {

    private final List<String> performanceMetrics = new ArrayList<>();

    private void writeLog(String message) {
        String logEntry = "[" + LocalDateTime.now() + "] " + message;
        System.out.println(logEntry);
        try (PrintWriter out = new PrintWriter(new FileWriter("aop_execution.log", true))) {
            out.println(logEntry);
        } catch (Exception ignored) {}
    }

    @Before("execution(* com.hilal.service.DataService.standardizeFeatures(..)) && args(records)")
    public void validateDataset(List<?> records) {
        writeLog("[AOP - DOĞRULAMA] Veri seti kontrol ediliyor...");
        if (records == null || records.isEmpty()) {
            throw new IllegalArgumentException("Veri seti boş olamaz!");
        }
        writeLog("[AOP - DOĞRULAMA] Başarılı. Doğrulanan kayıt sayısı: " + records.size());
    }

    @Before("execution(* com.hilal.service.*.*(..))")
    public void logMethodStart(JoinPoint joinPoint) {
        writeLog("[AOP - LOG BAŞLANGIÇ] Metot: " + joinPoint.getSignature().getName());
    }

    @After("execution(* com.hilal.service.*.*(..))")
    public void logMethodEnd(JoinPoint joinPoint) {
        writeLog("[AOP - LOG BİTİŞ] Metot tamamlandı: " + joinPoint.getSignature().getName());
    }

    @Around("execution(* com.hilal.service.*.*(..))")
    public Object measurePerformance(ProceedingJoinPoint joinPoint) throws Throwable {
        Runtime runtime = Runtime.getRuntime();
        long memBefore = runtime.totalMemory() - runtime.freeMemory();
        long startTime = System.nanoTime();

        Object result = joinPoint.proceed();

        long endTime = System.nanoTime();
        long memAfter = runtime.totalMemory() - runtime.freeMemory();
        double durationMs = (endTime - startTime) / 1_000_000.0;
        double memDiffKb = Math.max(0, (memAfter - memBefore) / 1024.0);

        String metric = String.format("Metot: %-22s | Süre: %8.3f ms | Bellek Farkı: %6.2f KB",
                joinPoint.getSignature().getName(), durationMs, memDiffKb);
        performanceMetrics.add(metric);
        writeLog("[AOP - ZAMANLAMA] " + metric);

        return result;
    }

    @AfterThrowing(pointcut = "execution(* com.hilal.service.*.*(..))", throwing = "ex")
    public void handleServiceException(JoinPoint joinPoint, Throwable ex) {
        writeLog("[AOP - HATA YAKALANDI] Metot: " + joinPoint.getSignature().getName()
                + " | Hata Türü: " + ex.getClass().getSimpleName()
                + " | Mesaj: " + ex.getMessage());
    }

    public void printPerformanceReport() {
        System.out.println("\n================ AOP PERFORMANS RAPORU ================");
        for (String m : performanceMetrics) {
            System.out.println(m);
        }
        System.out.println("=======================================================");
    }
}
