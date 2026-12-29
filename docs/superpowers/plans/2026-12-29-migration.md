# Migration testlerinin izolasyon planı

[Tasarımı](../specs/2026-12-29-migration-design.md) `executing-plans` ile sırayla uygula. Java 21, JDBC, JUnit 5 ve MySQL 8 Testcontainers kullanılacak. Test kaynakları `backend/src/test/java/com/jforce/backend/` altında.

## Başlangıç ve değişiklik

- [x] On `*MigrationIntegrationTest.java` sınıfını alfabetik sırada çalıştır. `isolation-full` ile aynı 24 test, tek MySQL ve sıfır Spring başlangıcı hedefini Surefire raporlarında sına.
- [x] Ortak test helper’ında tek container, sınıf başına ayrı schema ve sınırlı kullanıcı oluştur. Bağlantının doğru database kullandığını doğrula. Mevcut tablo hazırlığı, veri koruma, fail-fast, collation, constraint ve tekrar çalıştırma kontrollerini koru.

## Doğrulama

- [x] Alfabetik ve ters sırada 24 test adını, sonuçları ve başlangıç sayılarını karşılaştır. Schema’ların birbirlerinden ayrı olduğunu, tek başına çalışan sınıfın diğer sınıflara ihtiyaç duymadığını kontrol et.
- [x] Test profilinde `mvn.cmd -o test` ile tam koşumu doğrula. Test adlarını `isolation-full` ile karşılaştır. JaCoCo paket eşiklerini kontrol et. Kod ve SQL diff’ini incele, sonuçları `docs/CURRENT.md` içinde güncelle.
