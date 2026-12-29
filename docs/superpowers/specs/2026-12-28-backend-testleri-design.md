# Rezervasyon kilit teşhisi ve koşullu hız pilotu

Amaç, aynı hata tekrarlandığında kilit bırakılmadan önce hangi işlemin nerede kaldığını anlamak. Önceki koşumda bir kez başarısız olan test, 200 kontrollü tekrarda geçti. Kök neden bilinmiyor.

## Seçilen yaklaşım

Sadece başarısız assertion mesajında, iki task’ın durumu ve MySQL kilitlerinin sınırlı özeti yer alacak. Başarı yolunda ek sorgu olmayacak. Süre beş saniye kalacak. Kilit, 403, DB ve audit kontrolleri korunacak. Ham SQL, kişisel veri veya exception mesajı yazılmayacak. Teşhis alınamasa bile asıl failure görülecek.

Timeout artırmak hatayı gizleyebilir. Her denemede ayrıntılı log almak zamanlamayı etkileyebilir. Bu yüzden kullanıcı hata anında ölçümü seçti.

## İkinci adım

Tam suite geçtiğinde yalnızca IzinHesaplama, IzinTuru ve Lookup controller integration testlerinde tek MySQL ve ortak Spring context denenecek. Pilot kendi verisini temizleyecek. Migration ve concurrency testleri ayrı kalacak. Her sınıfa ayrı container açmak güçlü izolasyon sağlıyor ancak ölçülen başlangıç maliyeti yüksek. Bütün suite’i tek seferde taşımak veri sızıntısı riskini artırıyor.

43 testin aynı kapsamda farklı sınıf sıralarında geçmesi ve başlangıç sayıları ile sürenin karşılaştırılması gerekiyor. Ürün kodu ve yetki kuralları değişmeyecek.
