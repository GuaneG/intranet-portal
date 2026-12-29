# Backend testleri uygulama planı

Bu [tasarım](../specs/2026-12-28-backend-testleri-design.md) için `executing-plans` ile sırayla ilerle. Java 21, Spring Boot, JUnit 5 ve MySQL 8 Testcontainers kullanılacak. Kapsam `backend/src/test/java/com/jforce/backend/` ile sınırlı. Git yazma işlemi yok.

## 1. Rezervasyon teşhisi

- [x] `RezervasyonConcurrencyIntegrationTest.java` içinde kontrollü olarak gözlem sonucunu başarısız kıl. Eski failure mesajında task ve lock verisinin bulunmadığını doğrula.
- [x] Yalnızca `pasiflestirmeOnceCommitOlursaBekleyenCreate403Alir` içindeki kilit assertion’ına lazy mesaj ekle. Latch hâlâ kapalıyken thread ve kilit durumlarını al. Teşhis bağlantısı kurulamazsa güvenli bir özet döndür.
- [x] Kontrollü failure'da mesajı, sorgu hatasında fallback’i ve normal koşumda altı testi doğrula. Geçici hata enjeksiyonu kalmasın.
- [x] `backend/` altında `mvn.cmd -o test "-Dspring.profiles.active=test" "-Dsurefire.reportNameSuffix=phase0-lock"` çalıştır. Hata tekrarlanırsa pilotu durdur ve kanıtı incele.

## 2. Koşullu pilot

- [x] Pilot öncesi ve sonrası aynı Maven seçenekleriyle `-Dtest=IzinHesaplamaControllerIntegrationTest,IzinTuruControllerIntegrationTest,LookupControllerIntegrationTest` kullan. Ayrı raporlarda süre, test sayısı, MySQL ve Spring başlangıçlarını ölç.
- [x] Yalnız bu üç sınıf için ortak context ve MySQL yaşam döngüsü tanımla. Aynı sınıfları `-Dsurefire.runOrder=alphabetical` ve `-Dsurefire.runOrder=reversealphabetical` ile doğrula. Sınıf tek başına da çalışmalı.
- [x] Tablo temizliği, kalan fixture’lar, izolasyon, farklı context ayarları ve container kapanış sırasını incele. Sonuçları `docs/CURRENT.md` içinde karşılaştır.
- [x] Pilot sonrasında tam suite’i `pilot-full` rapor ekiyle tekrarla. Test adlarını ve JaCoCo paket eşiklerini karşılaştır.
