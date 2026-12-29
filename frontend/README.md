# Intranet Portal Frontend

Intranet Portal’ın React arayüzü personel, izin, oda rezervasyonu ve ekipman yönetimini aynı uygulamada sunar.

## Teknolojiler

- React 19 ve TypeScript
- Vite 6
- Tailwind CSS 4
- React Router 7
- FullCalendar 6
- ESLint

## Uygulanan akışlar

- Login, zorunlu ilk parola değişimi, sessiz refresh ve logout
- Role göre sidebar ve route koruması
- Profil bilgileri, yetenekler ve profil fotoğrafı
- Personel yönetimi, aktifleştirme/pasifleştirme, rol ve yetenek yönetimi
- Departman ve yetenek katalog yönetimi
- Filtrelenebilir ekip dizini ve role uygun organizasyon hiyerarşisi
- Dashboard’da ekip özeti, doğum günleri, oda doluluğu ve role göre izin bakiyesi
- Tatil takvimi listeleme ve HR/Admin tek/çok günlük tatil grubu oluşturma, güncelleme ve silme
- Takvimde şirket genelindeki aktif çalışanların güvenli doğum günü olayları
- İzin türü lookup, iş günü önizleme, izin talebi oluşturma ve kişinin kendi taleplerini listeleme
- Owner bekleyen talep iptali; Yönetici doğrudan ekip ve Admin şirket geneli izin kuyruğu ile onay/red işlemleri
- Yalnız Admin’e açık, tarih/eylem/aktör UUID/hedef UUID filtreli ve sayfalı audit log ekranı
- Bütün aktif roller için günlük oda uygunluk grid’i, rezervasyon oluşturma, kendi geçmişini görüntüleme ve başlamamış rezervasyonu iptal etme
- Admin için şirket geneli rezervasyon geçmişi ve yetkili iptal; şirket takviminde güvenli rezervasyon olayları ve dashboard oda doluluk kartı
- Aktif rezervasyonla çakışan tatil oluşturma/güncelleme isteğinde backend’in güvenli `409` mesajını form değerlerini koruyarak gösterme

## Ekipman ekranları

| Route | Rol | İşlem |
|---|---|---|
| `/talepler/ekipman` | PERSONEL, HR | Kendi talebini oluşturma, listeleme, bekleyen talebi güncelleme veya iptal |
| `/talepler/ekipman` | YONETICI | Doğrudan ekibin taleplerini değerlendirme |
| `/talepler/ekipman` | ADMIN | Şirket genelindeki talepleri değerlendirme |
| `/yonetim/envanter-zimmet` | ADMIN | Tip, cihaz, envanter durumu, zimmet geçmişi ve iade yönetimi |

Dört rol de kendi zimmet geçmişini görebilir. Onay ekranı seçilen talebe uygun ilk 100 cihazı getirir. Sonraki sayfalara geçiş henüz yok.

## Bilinen kapsam

- Onaylı kişisel izinleri ve Yönetici takım izinlerini ürün takviminde ayrı olay türleri olarak gösterme henüz tamamlanmamıştır.
- HR/Admin izin türü yönetimi ile hizmet yılına göre hak tahakkuku ve devreden bakiye modeli gelecekte değerlendirilecek ayrı ürün işleridir; mevcut frontend bunları uygulanmış kabul etmez.
- Audit ekranındaki aktör ve hedef filtreleri şimdilik UUID ile çalışır; ad veya kullanıcı adıyla aranabilir seçim gelecekte eklenecektir.
- Sidebar’da Duyurular, Ekipmanlar ve İzin ve Tatil Yönetimi başlıkları “Yakında” durumunda. Tatiller takvimden, ekipman talepleri Talepler menüsünden yönetiliyor.
- Dashboard’da bekleyen talepler, izinli kişi sayısı, duyuru ve takdir verileri henüz sunulmuyor.
- TailAdmin demo sayfaları ve asset’lerinin bir bölümü kaynak ağacında duruyor. `/form-elements` ve `/basic-tables` uygulama route’ları arasında yok.

## Kurulum ve çalıştırma

Güncel bir Node.js LTS sürümü kullanın.

```powershell
npm ci
npm run dev
```

Frontend geliştirme sunucusu varsayılan olarak `http://localhost:5173` adresindedir ve API için `http://localhost:8080` backend’ini kullanır.

## Komutlar

| Komut | Kapsam |
|---|---|
| `npm run dev` | Vite geliştirme sunucusu |
| `npm test` | `test/` altındaki Node testleri |
| `npm run typecheck` | TypeScript kontrolü |
| `npm run lint` | ESLint |
| `npm run build` | Vite production build |
| `npm run preview` | Son build’in yerel önizlemesi |

Node testleri helper fonksiyonlarını, API client davranışını ve bazı route bağlantılarını kontrol eder. Browser akışları ayrıca doğrulanmalıdır.

## Kaynak yapısı

```text
src/
├── components/    # Ortak ve özellik bazlı UI parçaları
├── context/       # Authentication ve uygulama bağlamları
├── layout/        # Sidebar, header ve ana yerleşim
├── lib/           # API istemcisi ve yardımcılar
├── pages/         # Route seviyesindeki ürün ekranları
└── types/         # API/UI TypeScript sözleşmeleri
```

Backend endpoint ve rol sözleşmeleri için [API_SPEC.md](../API_SPEC.md) dosyasına bakın.

## Lisans ve şablon kaynağı

Arayüz TailAdmin React Free başlangıç şablonundan türetilmiştir. Şablonun lisans metni [LICENSE.md](LICENSE.md) dosyasındadır.
