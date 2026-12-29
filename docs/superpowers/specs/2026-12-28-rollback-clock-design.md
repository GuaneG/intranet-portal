# Rollback ve sabit saat kullanan controller testleri

## Amaç

Önceki 10 sınıflık pilotu 20 sınıfa genişlet. 458 testin 12 MySQL ve Spring başlangıcını üçe indir. Dış transaction geri alındığında iş verisi, token ve audit sonuçlarını doğrulayan mevcut testler aynı güvenceyi vermeli.

## Yaklaşım

Her sınıfın kendi rollback bean’i aynı işlemi tekrarlıyor. Bütün bu bean’leri tek konfigürasyona taşımak mümkün, ancak her test context’ine gereksiz servisler ekler. Onaylanan ortak helper gerçek bir dış transaction içinde testin verdiği işlemi çağırır. İşlem normal tamamlanınca yalnız testin tanıdığı bir exception fırlatır. Beklenmeyen service hataları testi geçirmemeli. Veritabanı kontrolleri transaction kapandıktan sonra kalır.

Saatleri değiştiren ortak bir mutable Clock testler arasında durum taşıyabilir. Bunun yerine her farklı zaman için bir immutable Clock kullanılacak. 24 Ağustos 2026 09.00 UTC grubuna Profil katılacak. HrPersonel ve Rezervasyon 10 Eylül 2026 07.20 UTC grubunda yer alacak. Her iki grupta Europe/Istanbul korunacak.

## Sınırlar

- Standart gruba AdminParolaSifirlama, AdminPersonel, AdminPersonelYetenek, DepartmanYonetim, PersonelAktiflestirme, ProfilYetenek ve YetenekYonetim eklenecek. Gerçek rate limit aktif kalacak.
- Ekipman bağımlılıkları dahil FK sırasına uygun cleanup uygulanacak. Rezervasyonun transaction içindeki gözlemleri ve sonrasındaki rollback kontrolleri korunacak.
- Diğer özel bean ve Mockito konfigürasyonları, upload, concurrency ve migration sınıfları, production kodu ve bağımlılıklar kapsam dışında.
