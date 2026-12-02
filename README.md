# Iris Veri Seti Üzerinde PCA ve AOP Uygulaması (YAZ16203)

Bu proje, **Nesne Yönelimli Programlama (YAZ16203)** dersi kapsamında Iris veri seti üzerinde Temel Bileşenler Analizi (PCA) uygulanması ve tüm sürecin Aspect Oriented Programming (AOP) yaklaşımı ile izlenmesi amacıyla geliştirilmiştir.

## Kullanılan Teknolojiler ve Kütüphaneler
- **Java 17 & Spring Boot 3.3.5**
- **Spring AOP (AspectJ):** Kesit (Cross-Cutting Concern) yönetimi
- **Apache Commons Math 3.6.1:** Z-Score standartlaştırma, kovaryans matrisi ve özdeğer/özvektör (PCA) hesaplamaları
- **XChart 3.8.8:** 2 boyutlu PCA dağılım grafiği (Scatter Plot) görselleştirme

## Proje Mimarisi
- `model/IrisRecord.java`: Iris veri seti satırlarını temsil eden veri modeli.
- `service/DataService.java`: CSV okuma, veri özeti çıkarma ve Z-Score standartlaştırma işlemleri.
- `service/PcaService.java`: 4 boyutlu veriyi 2 temel bileşene (PC1, PC2) indirgeme ve `iris_pca_grafik.png` oluşturma.
- `aspect/MonitoringAspect.java`: `@Before`, `@After`, `@Around` ve `@AfterThrowing` anotasyonları ile doğrulama, loglama, süre/bellek ölçümü ve hata yönetimi.

## Çıktılar
- `iris_pca_grafik.png`: Türlere göre renklendirilmiş 2B PCA dağılım grafiği.
- `aop_execution.log`: Tüm metot çağrılarının zaman damgalı log ve performans kayıtları.
