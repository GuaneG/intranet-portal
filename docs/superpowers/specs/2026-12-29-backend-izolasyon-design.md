# Backend testlerinde context ve MySQL paylaşımı

Altı sınıf özel bean gerektirmiyor. AuditService, BackendApplication, EkipmanRepository, JWTService, RefreshService ve RezervasyonEntityPersistence için bir Spring context ve bir MySQL 8 yeterli. MockMvc eklenmeyecek. Her testten önce kalıcı audit, refresh ve personel verileri FK sırasıyla temizlenecek. Repository ve persistence testleri kendi transaction sınırlarını koruyacak.

Ardından beş concurrency sınıfı aynı test JVM’inde bir MySQL 8 container’ı kullanacak. Her sınıfın ayrı schema’sı, Spring context’i, Clock ve spy ayarları olacak. Kilit gözlemi yapan dört sınıf kendi schema’sını sorgulayacak. Sadece geçici test container’ında schema kurulacak. Testlerin timeout, gerçek kilit, HTTP, audit ve rollback kontrolleri korunacak.

Özel audit hata enjeksiyonu, izin controller spy’ları, migration testleri, production kodu ve dependency’ler kapsam dışında. Başarı ölçütü iki sırada da aynı testlerin geçmesi ve hedef başlangıç sayılarının sağlanması. Süre aynı test grubunun önceki koşumuyla karşılaştırılacak.
