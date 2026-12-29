# Faz 0 — Mevcut sürümü doğrulama

29 Aralık 2026 · `chore/phase-0` · Faz 0 doğrulaması tamamlandı

Bu çalışma, [ürün roadmap’inde](../ROADMAP.md) yer alan ilk authentication aşamasından ayrıdır. Hedef, yeni iş kurallarına geçmeden mevcut sürümü doğrulamak ve bilinen eksikleri görünür kılmak.

| Kapsam | Sonuç |
|---|---|
| Belgeler | Ekipman ve zimmet ekranları, rol sınırları, kurulum ve doğrulama komutları güncellendi. |
| Frontend | 66 Node testi geçti. TypeScript ve ESLint temiz. Production build başarılı. Üç CSS syntax uyarısı giderildi. Yalnız JS chunk boyutu uyarısı kaldı. |
| Backend | Son tam koşum 7 dakika 59 saniyede 1.049/1.049 geçti. MySQL 17, Spring 20 kez başladı. |
| Browser | Gerçek Spring Boot API ve MySQL 8 ile oturum, ekipman, izin ve rezervasyon smoke testleri geçti. Rezervasyon çakışması iki oturumda tekrar doğrulandı. Kalıcı E2E suite’i yok. |

## Backend doğrulaması

27 Aralık’taki ilk koşum 24 dakika 38 saniye sürdü. [Rezervasyon concurrency testinde](../backend/src/test/java/com/jforce/backend/RezervasyonConcurrencyIntegrationTest.java) `pasiflestirmeOnceCommitOlursaBekleyenCreate403Alir` beş saniye içinde MySQL’de beklenen `personel` satır kilidi beklemesini göremedi. Test bu noktada durduğu için ilk koşumda `403` sonucu kontrol edilmedi. Kök neden hâlâ açık.

28 Aralık’ta 100 tekil tekrar, önceki üç senaryoyla 50 tekrar ve gözlem sorgusunun özellikle erken başlatıldığı 50 tekrar geçti. Son grupta bekleme her defasında ikinci sorguda görüldü. Hata tekrar ederse assertion mesajı, kilit bırakılmadan önce iki task’ın durumunu ve MySQL kilit sayılarını gösterecek. Başarılı akışta ek sorgu yok. Kilit kanıtı, beş saniyelik sınır, `403` ve audit kontrolleri aynı kaldı.

`phase0-lock`, `pilot-full` ve `ten-full` koşumlarının her birinde JaCoCo line coverage %94,95 ve branch coverage %82,00. Maven check varsayılan `jacoco.exec` dosyasını okuduğu için paket başına %50 line coverage eşiği her koşumun tek session içeren XML raporunda ayrıca doğrulandı.

İlk koşumun 73 Surefire raporunda MySQL 52 kez başladı. [Ortak test tabanını](../backend/src/test/java/com/jforce/backend/AbstractIntegrationTest.java) kullanan 42 sınıfın her biri kendi MySQL ve Spring context’ini başlattı. 10 migration sınıfı bağımsız MySQL kullandı. Diğer 21 sınıfta MySQL başlangıcı yok. MySQL başlangıç süreleri toplamı 12 dakika 45 saniye. Ayrı koşum bu ölçüme dahil edilmedi.

## Üç sınıflık hız pilotu

`IzinHesaplamaControllerIntegrationTest`, `IzinTuruControllerIntegrationTest` ve `LookupControllerIntegrationTest` artık [ortak test tabanını](../backend/src/test/java/com/jforce/backend/SharedControllerIntegrationTest.java) kullanıyor. Spring context, MySQL 8 container’ını yönetiyor. Her testten önce bu sınıfların kullandığı tablolar FK sırasına göre temizleniyor. Migration ve concurrency sınıfları bu gruba dahil edilmedi.

| Maven koşumu | Test | MySQL başlangıcı | Spring başlangıcı | Süre |
|---|---:|---:|---:|---:|
| Üç sınıf, önce | 43/43 | 3 | 3 | 103 sn |
| Üç sınıf, sonra | 43/43 | 1 | 1 | 54,8 sn |
| Üç sınıf, ters sıra | 43/43 | 1 | 1 | 61 sn |
| Tam suite, önce | 1.049/1.049 | 52 | 42 | 24 dk 12 sn |
| Tam suite, sonra | 1.049/1.049 | 50 | 40 | 15 dk 57 sn |

Üç sınıf aynı sırada yaklaşık %47 daha kısa sürede tamamlandı. Tekil koşumlarda da sırasıyla 20, 6 ve 17 test geçti. Ölçümler tek koşum karşılaştırmasıdır. Pilot dışındaki 70 sınıfın toplam Surefire süresi de 1.367,82 saniyeden 932,65 saniyeye indi. Tam suite’teki farkın tamamını pilota bağlayamayız.

## Pilotun 10 controller sınıfına genişletilmesi

İlk üç sınıfa AdminAuditLog, Auth, DogumGunuTakvimi, Parola ve PersonelYonetim eklendi. Auth ve Parola kendi sabit MockMvc istemci IP’lerini kullanıyor. Gerçek rate limit filter çalışmaya devam ediyor. Dashboard ve EkipDizini [sabit saatli test tabanını](../backend/src/test/java/com/jforce/backend/FixedClockControllerIntegrationTest.java) paylaşıyor. Bu grupta rezervasyonlar oda ve personelden önce siliniyor. İki grup ayrı JVM’lerde de sırasıyla 127/127 ve 54/54 geçti.

| Maven koşumu | Test | MySQL başlangıcı | Spring başlangıcı | Süre |
|---|---:|---:|---:|---:|
| 10 sınıf, önce | 181/181 | 8 | 8 | 2 dk 52 sn |
| 10 sınıf, sonra | 181/181 | 2 | 2 | 1 dk 3 sn |
| 10 sınıf, ters sıra | 181/181 | 2 | 2 | 1 dk 7 sn |
| Tam suite, önce | 1.049/1.049 | 50 | 40 | 15 dk 57 sn |
| Tam suite, sonra | 1.049/1.049 | 44 | 34 | 13 dk 54 sn |

Aynı alfabetik sırayla 181 testin süresi yaklaşık %63 kısaldı. İki tam koşumda test adları eşleşti. Pilot grubunun toplam Surefire süresi 170,09 saniyeden 59,30 saniyeye, kalan 63 sınıfınki de 781,72 saniyeden 769,86 saniyeye indi. Süreler tekil ölçümlerdir.

Farklı saatler, rollback bean’leri veya Mockito spy’ları gerektiren sınıflar bu gruplara eklenmedi. Beş concurrency ve 10 migration sınıfının izolasyonu korundu. [Plan ve kontroller](superpowers/plans/2026-12-28-controller-pilotu.md) genişletmenin kapsamını gösteriyor.

## Rollback ve Clock ile 20 controller sınıfı

Önceki yapıda `AbstractIntegrationTest` her sınıftan sonra `@DirtiesContext` ile context’i kapatıyordu. Sınıfa özel `@TestConfiguration` ve `@Import` tanımları da farklı context ayarları oluşturuyordu. [Ortak helper](../backend/src/test/java/com/jforce/backend/SharedControllerIntegrationTest.java) artık gerçek service çağrısını `TransactionTemplate` ile dış transaction içinde çalıştırıyor. Çağrı başarıyla dönünce yalnız teste özgü bir exception fırlatıyor. Böylece service’in beklenmeyen bir hatası rollback kanıtı olarak kabul edilmiyor.

| Grup | Sınıf | Test | Saat |
|---|---:|---:|---|
| Standart | 15 | 305 | Uygulamanın varsayılan saati |
| [Dashboard, EkipDizini, Profil](../backend/src/test/java/com/jforce/backend/FixedClockControllerIntegrationTest.java) | 3 | 79 | 24 Ağustos 2026 09.00 UTC |
| [HrPersonel, Rezervasyon](../backend/src/test/java/com/jforce/backend/ReservationClockControllerIntegrationTest.java) | 2 | 74 | 10 Eylül 2026 07.20 UTC |

Sabit saatlerin zone değeri `Europe/Istanbul`. Rezervasyon testleri işlem sırasında kayıt, durum ve audit sonuçlarını kontrol ediyor. Dış transaction kapandıktan sonra veritabanından rollback doğrulanıyor. AdminParolaSifirlama kendi test IP’sini kullanıyor.

| Maven koşumu | Test | MySQL başlangıcı | Spring başlangıcı | Süre |
|---|---:|---:|---:|---:|
| 20 sınıf, önce | 458/458 | 12 | 12 | 4 dk 30 sn |
| 20 sınıf, sonra | 458/458 | 3 | 3 | 1 dk 57 sn |
| 20 sınıf, ters sıra | 458/458 | 3 | 3 | 1 dk 57 sn |
| Tam suite, önce | 1.049/1.049 | 44 | 34 | 13 dk 54 sn |
| Tam suite, tekrar | 1.049/1.049 | 35 | 25 | 11 dk 16 sn |

İki sırada da 15 rollback senaryosu dahil aynı 458 test geçti. İlk tam doğrulama `twenty-full` başarılıydı ancak `TatilGrupMigrationIntegrationTest` başlamadan önce loglarda yaklaşık bir saatlik boşluk vardı. Nedeni bilinmiyor. Süre karşılaştırması için bağımsız `twenty-repeat` koşumu kullanıldı. 1.049 test adı önceki koşumla eşleşti. JaCoCo check varsayılan dosyayı okuduğu için ayrıca son koşumun tek session içeren XML raporundaki paket eşikleri doğrulandı. Line coverage %94,95 ve branch coverage %82,00.

Özel Mockito, upload, concurrency ve migration testleri bu genişletmenin dışında kaldı. [Plan ve kontroller](superpowers/plans/2026-12-28-rollback-clock.md) uygulama kapsamını gösteriyor.

## Altı backend sınıfı ve concurrency pilotu

[Altı sınıf](../backend/src/test/java/com/jforce/backend/SharedBackendIntegrationTest.java) tek Spring context ve tek MySQL kullanıyor. Her testten önce `@Sql` ayrı bir transaction içinde audit, refresh ve personel verilerini FK sırasıyla temizliyor. Böylece test rollback yaptığında önceki kayıtlar geri gelmiyor.

[Beş concurrency sınıfı](../backend/src/test/java/com/jforce/backend/ConcurrencyIntegrationTest.java) aynı test JVM’inde tek MySQL kullanıyor. Her sınıfın kendi schema’sı, DB kullanıcısı ve Spring context’i var. Her testten önce `SELECT DATABASE()` ile bağlantı doğrulanıyor. Dört sınıf kilit beklemelerini kendi schema’sında gözlemliyor. Clock, spy, timeout ve assertion’lar korundu.

| Maven koşumu | Test | MySQL başlangıcı | Spring başlangıcı | Süre |
|---|---:|---:|---:|---:|
| Altı sınıf, önce | 13/13 | 6 | 6 | 2 dk 41 sn |
| Altı sınıf, sonra | 13/13 | 1 | 1 | 49,56 sn |
| Altı sınıf, ters sıra | 13/13 | 1 | 1 | 43,69 sn |
| Concurrency, önce | 17/17 | 5 | 5 | 2 dk 16 sn |
| Concurrency, sonra | 17/17 | 1 | 5 | 1 dk 6 sn |
| Concurrency, ters sıra | 17/17 | 1 | 5 | 1 dk 1 sn |
| Tam suite, önce | 1.049/1.049 | 35 | 25 | 11 dk 16 sn |
| Tam suite, sonra | 1.049/1.049 | 26 | 20 | 9 dk 41 sn |

Tekil Maven koşumlarında JVM başlangıcı da süreye dahil. Altı sınıfın ilk ölçümü Docker Desktop başladıktan hemen sonra alındı. Tam koşumlarda iki grubun Surefire sınıf süreleri toplamı 189,39 saniyeden 62,79 saniyeye indi. Kalan sınıflar daha uzun sürdüğü için tam suite’te net kazanç 95 saniye oldu.

`isolation-full` ve `twenty-repeat` raporlarında aynı 73 sınıf ve 1.049 test var. Maven check varsayılan `jacoco.exec` dosyasını okudu. Bu koşuma ait tek session içeren XML’de üç paketin her biri %50 line coverage eşiğini geçti. En düşük paket %94,72. Genel line coverage %94,95 ve branch coverage %82,00.

[Plan ve kontroller](superpowers/plans/2026-12-29-backend-izolasyon.md) iki pilotu kapsıyor. Bu aşamada 10 migration sınıfı hâlâ ayrı MySQL kullanıyordu.

## Migration testlerinde tek MySQL ve ayrı schema’lar

On sınıf aynı tablo adları için farklı eski şemalar kurabiliyor. [MigrationTestDatabase](../backend/src/test/java/com/jforce/backend/MigrationTestDatabase.java) migration grubuna test JVM’i başına tek geçici MySQL 8 sağlıyor. Her sınıf boş bir schema ve yalnız o schema’da yetkili bir kullanıcıyla başlıyor. Her bağlantıda `SELECT DATABASE()` kontrol ediliyor. Ekipman sınıfı 15 senaryo için tablolarını her testten önce yeniden kuruyor. Manual migration SQL dosyaları değişmedi.

| Koşum | Test | MySQL başlangıcı | Spring başlangıcı | Süre |
|---|---:|---:|---:|---:|
| Migration, önce | 24/24 | 10 | 0 | 140,62 sn |
| Migration, sonra | 24/24 | 1 | 0 | 34,39 sn |
| Migration, ters sıra | 24/24 | 1 | 0 | 34,84 sn |
| Ekipman, tek başına | 15/15 | 1 | 0 | 30,35 sn |
| Tam suite, önce | 1.049/1.049 | 26 | 20 | 9 dk 41 sn |
| Tam suite, sonra | 1.049/1.049 | 17 | 20 | 7 dk 59 sn |

İlk dört satır Surefire sınıf süreleri toplamını, son iki satır Maven süresini gösteriyor. Tam koşumlarda migration grubu 137,69 saniyeden 32,73 saniyeye indi. Grubun MySQL başlangıçları toplamda 113,95 saniyeden 11,75 saniyeye düştü.

`isolation-full` ve `mig-full` için 73 sınıfta aynı 1.049 test geçti. Maven check varsayılan `jacoco.exec` dosyasını okuduğundan `jacoco-mig-full.exec` ile üretilen tek session’lı XML ayrıca kontrol edildi. Üç paketin en düşük line coverage değeri %94,72. Genel line coverage %94,95 ve branch coverage %82,00. [Plan ve kontroller](superpowers/plans/2026-12-29-migration.md) bu pilotun kapsamını gösteriyor.

## Gerçek backend ile browser smoke testi

29 Aralık 2026’da Playwright ile Vite production build’i (`localhost:5173`) ve Spring Boot (`localhost:8080`) kullanıldı. Her rol ayrı browser context’inde çalıştı. Geçici MySQL 8 container’ında Hibernate’in oluşturduğu boş tablolara dört sentetik kullanıcı, Personel–Yönetici ilişkisi ve gerekli lookup kayıtları eklendi. Ekipman ve işlem kayıtları UI üzerinden oluşturuldu. API yanıtları mock edilmedi.

| Adım | Gözlenen sonuç |
|---|---|
| Giriş | ADMIN, PERSONEL, YONETICI ve HR için login ve profil istekleri `200`. Refresh cookie `HttpOnly`, `SameSite=Lax` ve `/api/auth` path’i ile geldi. |
| Envanter | Admin bir ekipman tipi ve cihaz ekledi. İki POST da `201` döndü. Cihaz depoda göründü. |
| Talep ve onay | Personel talep açtı (`201`). Doğrudan yöneticisi uygun cihazı seçip onayladı (`204`). Yenileme sonrası Personel açık zimmeti, Admin cihazı personelde gördü. DB’de talep `ONAYLANDI`, cihaz `PERSONELDE` ve iade tarihi boştu. |
| İade ve audit | Admin iadeyi onayladı (`204`). Cihaz `DEPODA`, açık zimmet sayısı 0, iade edilmiş zimmet sayısı 1 oldu. Personel yenileme sonrası iade tarihini gördü. Audit ekranında oluşturma, onay ve iade doğru aktör ve hedefle birer kez yer aldı. |
| Rol sınırları | HR kendi boş talep ve zimmet listesini ve HR personel listesini gördü. Admin şirket listesindeki talebi gördü. Personel, Admin envanter URL’sinden ana sayfaya yönlendirildi. Aynı oturumdan doğrudan Admin envanter API’sine GET isteği `403` aldı. |
| Silent refresh | Personel oturumunda access token geçersiz bir test değeriyle değiştirildi. Profil ve dashboard isteklerinin iki `401` yanıtı için tek refresh POST’u `200` döndü. Refresh cookie değişti, iki istek de `200` ile tekrarlandı. Doğal token süresinin dolması beklenmedi. |
| Logout | Dört rolde `204` döndü. Cookie ve tarayıcıdaki oturum verileri temizlendi. Korunan URL yeniden açıldığında giriş ekranı geldi. DB’de dört logout audit kaydı, iki rotation’dan kalan iki revoked refresh kaydı ve sıfır aktif refresh kaydı vardı. |

Geçici servisler ve MySQL container’ı kapatıldı. Bu koşum [ilk Admin kurulumu](../README.md) ve mevcut bir DB’nin migration’ını kapsamıyor.

## İzin ve rezervasyon E2E kontrolü

29 Aralık 2026’da yeni bir geçici MySQL 8 container’ı ve üç ayrı Playwright oturumu kullanıldı. Personel, doğrudan yöneticisi ve Admin gerçek API üzerinden giriş yaptı.

### Yıllık izin

Personel 30 Aralık için bir günlük izin istedi. İş günü önizlemesi bir gün gösterdi. Oluşturma `201`, Yönetici onayı `204` döndü.

| Aşama | Dashboard bekleyen | Kullanılan | Dashboard kalan | Profil kalan |
|---|---:|---:|---:|---:|
| Başlangıç | 0 | 0 | 14 | Ölçülmedi |
| Onay bekliyor | 1 | 0 | 13 | 14 |
| Onaylandı | 0 | 1 | 13 | 13 |

Dashboard bekleyen günü ayırdı. Profil yalnız onaylı izni düştü. Personel ve Admin listelerinde onaylı talep göründü. DB’de onayı veren kişi doğrudan yöneticiydi. Oluşturma ve onay için birer audit kaydı vardı.

### Oda rezervasyonu

1. Personel ve Yönetici, aynı boş oda için 31 Aralık 10:00–11:00 aralığını ayrı oturumlarda seçti. İki form da ilk gönderimden önce açıktı.
2. Personel’in isteği `201`, Yönetici’nin sonraki isteği `409` döndü. DB’de tek aktif rezervasyon ve tek oluşturma audit kaydı vardı.
3. İlk koşumda [rezervasyon formu](../frontend/src/pages/RezervasyonTaleplerim.tsx) çakışma mesajını gösterdi ancak `409` sonrasında doluluk GET isteği göndermedi. Yönetici, oda dolu uyarısıyla birlikte “Bu gün için aktif rezervasyon yok.” mesajını gördü.
4. Personel iptal etti (`204`). Geçmişte iptal eden kişi göründü, DB’de iptal zamanı doldu ve oda boşaldı. Yönetici aynı saati yeniden ayırdı (`201`). Son durumda bir iptal edilmiş ve bir aktif kayıt vardı.

Admin audit ekranı ile DB kayıtları eşleşti. Üç logout isteği de `204` döndü. Aktif refresh kaydı kalmadı. Geçici servisler ve DB kapatıldı. Bu senaryo iki açık formun sırayla gönderilmesini kapsıyor. Eşzamanlı transaction testi ayrı backend suite’inde.

### Çakışma düzeltmesinin doğrulanması

Yeni bir geçici MySQL ile aynı iki oturumlu senaryo tekrarlandı. Personel rezervasyonu oluşturdu (`201`). Yönetici aynı saati istediğinde `409` sonrasında ekrandaki gün için tam bir GET yapıldı (`200`). Tarihi elle değiştirmeden hücre “Dolu” oldu. Boş gün mesajı ve eski saat seçimi kalktı. Formdaki oda, gün, saatler, katılımcı sayısı, başlık ve çakışma mesajı korundu. DB’de bir aktif rezervasyon ve bir oluşturma audit kaydı vardı.

Ek kontrolde Playwright ikinci POST’u geçici olarak bekletti. Kullanıcı 31 Aralık’tan 30 Aralık’a geçti. İstek gerçek API’ye iletilip `409` döndüğünde 30 Aralık yenilendi. Personel rezervasyonu iptal etti (`204`), Yönetici aynı saati yeniden ayırdı (`201`). Son durumda tek aktif kayıt vardı. İki logout sonrasında aktif refresh kaydı kalmadı. Geçici servisler kapatıldı.

[Node regression testi](../frontend/test/rezervasyonTakvimi.test.js) HTTP yanıtlarını taklit ederek `409` için tek yenileme bildirimi, `400` ve `500` için sıfır bildirim bekliyor. Ekrandaki gün ve form alanları gerçek tarayıcıda ayrıca kontrol edildi.

## Önceki mock API ile browser kontrolleri

| Rol | Kontrol edilen ekipman akışı | Role özgü ek kontroller |
|---|---|---|
| PERSONEL | Kendi talepleri | Kişisel izinler, Admin ekranından ana sayfaya yönlendirme |
| HR | Kendi talepleri | Personel listesi, tatil formunu açma ve kapatma, ağ hatasında logout |
| YONETICI | Doğrudan ekip | Kişisel ve ekip izin ekranları |
| ADMIN | Şirket genelindeki talepler | Envanter ve zimmet, audit log, şirket izinleri, personel listesi |

Dört rolde giriş, dashboard, menü görünürlüğü, rezervasyon listesi, takvim, mobil sidebar ve çıkış sonrası yenileme denendi. Profil ve dashboard istekleri `401` aldığında tek bir refresh isteği ve dashboard’un yeniden yüklenmesi gözlendi.

## Açık işler

1. Ekipman onayında ilk 100 uygun cihazın ötesine geçiş sağla. [Frontend README](../frontend/README.md) mevcut ekranları ve sınırları listeler.
2. Vite’ın bildirdiği JS chunk’ını incele. Son ölçümde boyutu 1.456,76 kB, gzip ile 391,61 kB.
3. Dashboard’da bekleyen talepleri ve bugün izinli kişi sayısını gerçek veriye bağla. Takvimde kişisel ve ekip izinlerini, sidebar’daki “Yakında” ekranlarını ve diğer ürün işlerini [roadmap](../ROADMAP.md) üzerinden takip et.
