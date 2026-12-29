# Intranet Portal

JForce için geliştirilen şirket içi portal, çalışanların izin, oda rezervasyonu ve ekipman taleplerini tek yerde toplar. Yöneticiler kendi ekiplerinin taleplerini, HR ve Admin ise yetkileri kapsamındaki personel ve şirket kayıtlarını yönetir.

## Teknoloji yığını

**Backend**

- Java 21, Spring Boot 3.5
- Spring Security ve JWT
- Spring Data JPA / Hibernate
- MySQL 8
- SpringDoc OpenAPI
- Maven, JUnit 5, Mockito, Testcontainers ve JaCoCo

**Frontend**

- React 19 ve TypeScript
- Vite
- Tailwind CSS 4
- React Router
- FullCalendar

## Güncel kapsam

| Alan | Durum |
|---|---|
| Authentication, refresh/logout ve ilk parola akışı | Tamamlandı |
| Profil, profil fotoğrafı ve kişisel yetenekler | Tamamlandı |
| Personel ve kataloglar | HR ve Admin personel, departman ve yetenekleri yönetir. Yalnız Admin personelin rolünü değiştirebilir. |
| Ekip dizini ve hiyerarşi | Rol bazlı arama, filtreleme ve yönetici zinciri mevcut. |
| Dashboard | Ekip özeti, doğum günleri, oda doluluğu ve uygun rollerde izin bakiyesi gerçek veriye bağlı. Bekleyen talepler ve bugün izinli kişi sayısı henüz hesaplanmıyor. |
| Tatil takvimi ve iş günü hesabı | Backend tek/çok günlük tatil gruplarını destekliyor; aktif oda rezervasyonuyla çakışan tatil oluşturma/güncelleme güvenli `409` ile engelleniyor |
| Tatil takvimi frontend’i | Tek ve çok günlük tatil grubu görüntüleme/yönetme akışları hazır |
| Doğum günleri | Dashboard kartı ile şirket-geneli güvenli takvim backend ve frontend entegrasyonu hazır |
| İzin talebi ve karar akışı | Lookup, iş günü önizleme, talep oluşturma, kendi talepleri, owner iptali, Yönetici/Admin kuyrukları ve onay/red backend ile frontend’de hazır |
| Admin audit log görüntüleme | Güvenli, filtreli ve sayfalı backend sorgusu ile yalnız Admin frontend ekranı hazır |
| Oda rezervasyonu | Backend ve frontend oda/takvim/create/geçmiş/iptal, Admin şirket geçmişi, şirket takvimi, pasifleştirme ve dashboard doluluk akışları tamamlandı |
| Ekipman talebi, envanter ve zimmet | Personel ve HR talep açabilir. Yönetici doğrudan ekibinin, Admin şirketin taleplerini işler. Admin envanteri ve iadeleri yönetir. |
| Duyuru ve takdir | Veri modeli veya planlama aşamasında |

İzin hesabı bugünkü sabit hak üzerinden çalışır. Kıdeme göre hak kazanımı, yıllar arası devir ve takvimde kişisel veya takım izinleri henüz uygulanmadı.

[API sözleşmeleri](API_SPEC.md) · [Ürün kapsamı](ROADMAP.md) · [Geliştirme geçmişi](PROGRESS.md) · [Aktif çalışmalar](docs/CURRENT.md)

Yerel güvenlik kararları `SECURITY.md` dosyasında tutulur. Bu dosya Git dışında tutulduğu için yeni bir clone ile gelmez.

## Proje yapısı

```text
.
├── backend/
│   ├── db/manual-migrations/   # Sırası gözetilerek elle uygulanacak, sürümlü MySQL migration dosyaları
│   └── src/                    # Spring Boot kaynakları ve testler
├── frontend/
│   ├── src/                    # React uygulaması
│   └── test/                   # Hafif node:test kontrolleri
└── docs/
    ├── CURRENT.md              # Güncel doğrulama sonuçları ve açık işler
    └── superpowers/            # Tarihli tasarım ve uygulama planı kayıtları
```

`docs/superpowers` altındaki tarihlendirilmiş dosyalar kendi teslimlerinin tarihsel kayıtlarıdır. Güncel ürün sözleşmesi için kökteki canlı belgeler esas alınır.

## Backend’i çalıştırma

Java 21 kullanın. Backend testleri Docker üzerinden ayrı MySQL 8 container’ları açar. Uygulamayı çalıştırmak için ayrıca yapılandırılmış bir MySQL 8 veritabanı gerekir.

### Testler

Repo kökünden Docker çalışırken aşağıdaki komutları çalıştırın.

```powershell
Set-Location -LiteralPath ".\backend"
.\mvnw.cmd test "-Dspring.profiles.active=test"
```

Surefire sonuçları `backend/target/surefire-reports/`, JaCoCo raporu `backend/target/site/jacoco/index.html` altındadır.

### Yerel uygulama

Varsayılan bağlantı `localhost:3306/intranet_portal`. Başlatmadan önce `DB_PASSWORD` ve `JWT_SECRET` değerlerini yerel ortamda sağlayın. Profil fotoğrafları için `PROFILE_PHOTO_STORAGE_PATH` isteğe bağlıdır.

```powershell
# backend/ dizininde
.\mvnw.cmd spring-boot:run
```

**İlk kurulum sınırlaması** — Repo henüz boş veritabanını ilk Admin hesabıyla hazırlayan bir bootstrap içermiyor. Mevcut ortamlar için [manuel migration dosyalarını](backend/db/manual-migrations/) bağımlılık sırasıyla uygulayın. 25 Ağustos dosyalarında önce `decisions`, sonra `cancellation` uygulanır. Hibernate `ddl-auto=update` ayarı tek başına mevcut MySQL ENUM ve constraint değişikliklerini garanti etmez.

## Frontend’i çalıştırma

Güncel Node.js LTS ile repo kökünden ayrı bir PowerShell açın.

```powershell
Set-Location -LiteralPath ".\frontend"
npm ci
npm run dev
```

Frontend `http://localhost:5173` adresinden `http://localhost:8080` üzerindeki API’ye bağlanır. [Frontend README](frontend/README.md) rol bazlı ekranları ve bilinen sınırları açıklar.

```powershell
# frontend/ dizininde
npm test
npm run typecheck
npm run lint
npm run build
```

`npm test` yerel Node testlerini çalıştırır. Vite build ve TypeScript kontrolü ayrı adımlardır.

## Katkı ve çalışma kuralları

Geliştirme ve modül tamamlanma kontrol listeleri için [CONTRIBUTING.md](CONTRIBUTING.md) belgesine bakın.
