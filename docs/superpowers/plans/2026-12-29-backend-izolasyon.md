# Backend test izolasyonu uygulama planı

[Onaylanan tasarım](../specs/2026-12-29-backend-izolasyon-design.md) için `executing-plans` ile sırayla ilerle. Java 21, Spring Boot, JUnit 5 ve MySQL 8 Testcontainers kullan. Kaynak dizini `backend/src/test/java/com/jforce/backend/`. Sınıf sırasına bağımlılık, kalıcı audit kayıtları, eski schema’ya bağlanan kilit sorguları, kapanan container ve değişen spy davranışını kontrol et.

## 1. Ortak Spring context

- [x] AuditServiceIntegrationTest, BackendApplicationTests, EkipmanRepositoryIntegrationTest, JWTServiceIntegrationTest, RefreshServiceIntegrationTest ve RezervasyonEntityPersistenceIntegrationTest için alfabetik sırada 13 test, tek context ve tek MySQL beklentisini Surefire XML ile sına.
- [x] Altı sınıfta ortak test tabanı ve FK sırasına uygun cleanup kullan. Mevcut MySQL bean tanımını paylaş. Transaction sınırlarını koru.
- [x] Aynı 13 testin alfabetik ve ters sırada tek context ve tek MySQL ile geçtiğini doğrula.

## 2. Concurrency

- [x] Ekipman, IzinTalep, IzinTalepKarar, Rezervasyon ve TatilTakvimi concurrency sınıflarının 17 testi için beş context ve tek MySQL hedefini başlangıç ölçümüyle karşılaştır.
- [x] Concurrency test tabanında JVM boyunca çalışan tek MySQL kullan. Her sınıfa ayrı schema bağla. Dört kilit gözlemini ve rezervasyon teşhisini aynı schema’ya yönlendir.
- [x] İki sırada da test adları, schema izolasyonu, başlangıç sayıları ve sonuçları doğrula. Assertion ve süre sınırlarını karşılaştır.
- [x] Tam `mvn.cmd -o test` koşumunu test profilinde ayrı Surefire ve JaCoCo çıktılarıyla çalıştır. Test adlarını `twenty-repeat` ile karşılaştır, paket eşiklerini ve diff’i incele. Sonuçları `docs/CURRENT.md` içinde güncelle.
