# Migration testlerinde MySQL paylaşımı

On migration sınıfı JDBC ile MySQL 8 kullanıyor. Bazı sınıflar aynı isimli tabloların farklı eski sürümlerini oluşturuyor. Örneğin izin ve ekipman testlerindeki `audit_log` tanımları farklı. SQL dosyalarında global ayar değişikliği veya başka bir schema seçimi yok. Metadata sorguları geçerli database ile sınırlı.

Onaylanan pilotta bu on sınıfa test JVM’i başına tek geçici container ayrılır. Her sınıf kendi boş schema’sını ve o schema ile sınırlı kullanıcıyı alır. Bir testte açılan bütün bağlantılar aynı schema’yı kullanır. Ekipman testlerinin her metodun başında eski tabloları yeniden kurması ve migration’ı aynı veri üzerinde tekrar çalıştıran kontroller korunur.

Spring, uygulama datasource’u ve concurrency container’ı bu gruba dahil edilmez. Manual migration SQL dosyaları ve test assertion’ları değişmez. İki farklı sınıf sırasındaki 24 testin sonuçları, başlangıç sayıları ve tam backend koşumu pilotun kabul ölçütleridir.
