# Rollback ve Clock testlerini genişletme planı

[Onaylanan tasarım](../specs/2026-12-28-rollback-clock-design.md) için `executing-plans` ile sıralı ilerle. Kaynaklar `backend/src/test/java/com/jforce/backend/` altında kalacak. Java 21, Spring Boot, JUnit 5 ve MySQL 8 Testcontainers kullanılacak.

## 1. Rollback

- [x] 20 sınıfı alfabetik sırayla ölç. Standart 15 sınıfta 305 test için tek MySQL ve tek Spring başlangıcı hedefinin karşılanmadığını doğrula.
- [x] `SharedControllerIntegrationTest` için dış transaction helper’ı ekle. Yedi sınıftaki tekrarlanan bean’leri kaldır. Gerçek service çağrıları, yalnız beklenen dış hata ve rollback sonrası assertion’lar korunmalı.
- [x] Yeni test verilerinin FK sırasına göre temizlendiğini kontrol et. AdminParolaSifirlama için ayrı bir test istemci IP’si kullan. 15 sınıfın test adlarını ve başlangıç sayılarını doğrula.

## 2. Clock

- [x] Beş sabit saatli sınıfta 153 test için iki context beklentisini ilk raporlarla sınayıp iki grubun saatlerini ve bağımlılıklarını incele.
- [x] Profil’i mevcut sabit saat grubuna al. HrPersonel ile Rezervasyon’u ayrı bir sabit saat altında birleştir. Transaction içi gözlemleri, rollback sonrası DB ve audit kontrollerini koru.
- [x] Sabit saat gruplarını doğrula. 20 sınıfı alfabetik ve ters sırada çalıştır. 458 test ve üç context hedefini karşılaştır.
- [x] Tam suite’te test adlarını `ten-full` ile karşılaştır. JaCoCo XML paket eşiklerini, test kapsamını ve kaynak diff’ini incele. Ölçümleri `docs/CURRENT.md` içinde güncelle.
