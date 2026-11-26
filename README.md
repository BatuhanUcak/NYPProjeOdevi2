# Iris Veri Seti Üzerinde PCA ve Aspect Oriented Programming (AOP) Uygulaması

Bu proje, makine öğrenmesi literatüründe sıkça kullanılan **Iris Veri Seti** üzerinde **Temel Bileşenler Analizi (PCA - Principal Component Analysis)** uygulayarak boyut indirgeme gerçekleştiren ve bu sürecin tamamını **Aspect Oriented Programming (AOP)** paradigması ile izleyen, loglayan ve performans analizini yapan bir yazılım mühendisliği uygulamasıdır.

## Proje Amacı

* Yüksek boyutlu verilerin minimum bilgi (varyans) kaybıyla daha düşük boyutlara indirgenmesi ve görselleştirilmesi.
* Temel iş mantığı (PCA hesaplamaları) ile kesişen ilgilerin (**Cross-Cutting Concerns** — loglama, süre ölçümü, veri doğrulama ve hata yönetimi) birbirinden ayrıştırılarak temiz, modüler ve sürdürülebilir bir kod mimarisi oluşturulması.

---

## Özellikler

### 1. Veri Bilimi ve PCA Modülü
* **Veri Yükleme ve Ön İşleme:** 150 örnek ve 4 öznitelikten (`sepal_length`, `sepal_width`, `petal_length`, `petal_width`) oluşan Iris veri setinin yüklenmesi ve Z-Score standardizasyonu ile ölçeklendirilmesi.
* **Boyut İndirgeme (PCA):** Kovaryans matrisi ve özdeğer/özvektör ayrışımı kullanılarak 4 boyutlu verinin **%95.81** toplam varyans korunumuyla 2 temel bileşene (`PC1` ve `PC2`) indirgenmesi.
* **Görselleştirme:** İndirgenmiş verinin çiçek türlerine (*Setosa*, *Versicolor*, *Virginica*) göre 2 boyutlu dağılım grafiği (Scatter Plot) üzerinde görselleştirilmesi.

### 2. Aspect Oriented Programming (AOP) Katmanı
Ana algoritma sınıflarına müdahale edilmeden kesişen ilgiler merkezi `Aspect` modülleri üzerinden yönetilmektedir:
* **Veri Doğrulama (`@Before`):** Veri yükleme ve PCA adımları öncesinde `null`, `NaN` ve matris boyut uyuşmazlığı kontrollerinin otomatik yapılması.
* **Zamanlama ve Performans Metrikleri (`@Around`):** Her bir metodun çalışma süresinin milisaniye hassasiyetinde ölçülmesi, bellek kullanımının izlenmesi ve performans özetinin raporlanması.
* **İşlem Adımlarının Loglanması (`@Before` / `@AfterReturning`):** Çağrılan metotların, parametrelerin ve dönüş durumlarının zaman damgasıyla birlikte hem konsola hem de `.log` dosyasına kaydedilmesi.
* **Merkezi Hata Yönetimi (`@AfterThrowing`):** Çalışma zamanında oluşabilecek istisnaların merkezi olarak yakalanıp `ERROR` seviyesinde kayıt altına alınması.

---

## Proje Yapısı

```text
├── src/
│   ├── data/          # Iris veri seti yükleme ve ön işleme sınıfları
│   ├── pca/           # PCA hesaplama ve görselleştirme modülleri
│   ├── aspect/        # Loglama, zamanlama, doğrulama ve hata yakalama Aspect'leri
│   └── Main           # Uygulama giriş noktası ve senaryo çalıştırıcı
├── logs/              # AOP tarafından üretilen çalışma zamanı ve hata logları
└── README.md          # Proje dokümantasyonu
