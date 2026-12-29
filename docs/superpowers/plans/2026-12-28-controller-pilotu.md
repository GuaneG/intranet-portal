# Controller test pilotunu 10 sınıfa genişletme

[Onaylanan kapsam](../specs/2026-12-28-controller-pilotu-design.md) için `executing-plans` ile sıralı ilerle. Java 21, JUnit 5, Spring Boot ve MySQL 8 Testcontainers kullanılacak. Kaynak değişiklikleri `backend/src/test/java/com/jforce/backend/` içinde kalacak.

## Uygulama ve doğrulama

- [x] Önce `ten-before` Surefire raporlarında test listesini kaydet. İki Spring ve iki MySQL başlangıcı kontrolünün başarısız olduğunu doğrula.
- [x] `SharedControllerIntegrationTest.java` ve tasarımdaki beş ek controller sınıfında ortak cleanup kullan. Auth ve Parola için test IP’lerini ayır. Filtrelerin, assertion’ların ve fixture’ların değişmediğini incele.
- [x] Dashboard ve EkipDizini için sabit saat ayarını tek test konfigürasyonuna taşı. Rezervasyonları oda ve personelden önce temizle. Durum kayıtlarını silmeden önce bağımlılıklarını temizle.
- [x] Aynı grubu `-Dsurefire.runOrder=alphabetical` ve `-Dsurefire.runOrder=reversealphabetical` ile çalıştır. Test adlarını, container ve context sayılarını karşılaştır. Yeni grupların tek başlarına çalışabildiğini doğrula.
- [x] Tam Maven suite’ini test profilinde ayrı Surefire ve JaCoCo raporlarıyla çalıştır. Sonuçları önceki `pilot-full` raporuyla karşılaştırıp `docs/CURRENT.md` içinde özetle.
