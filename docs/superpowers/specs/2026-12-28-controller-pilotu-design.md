# Controller testlerini iki Spring context altında toplama

Amaç, 10 sınıftaki 181 testin MySQL ve Spring başlangıç maliyetini azaltırken veriyi ve test ayarlarını izole tutmak.

## Yaklaşımlar

Sekiz sınıfla sınırlı kalmak, login isteklerinin bellekte tutulan rate limit sayaçlarını paylaşma riskini ortadan kaldırır. Onaylanan 10 sınıflı seçenek bu riski Auth ve Parola için farklı MockMvc istemci IP’leriyle yönetir. Her sınıf kendi IP’sini tekrar kullanır. Gerçek filter ve mevcut assertion’lar korunur.

## Sınırlar

- Mevcut Lookup, IzinHesaplama ve IzinTuru grubuna AdminAuditLog, Auth, DogumGunuTakvimi, Parola ve PersonelYonetim katılır.
- Dashboard ve EkipDizini aynı saati kullanır. Ayrı bir Spring context içinde 24 Ağustos 2026 09.00 UTC ve Europe/Istanbul korunur. Her context kendi MySQL 8 container’ını yönetir.
- Her testten önce FK bağımlılıkları gözetilerek yalnızca grubun kullandığı test verileri temizlenir. İş kuralları, transaction sınırları, production config ve dependency’ler değişmez.
- Farklı Clock değerleri, özel rollback bean’leri ve Mockito spy’ları taşıyan sınıflar ile concurrency ve migration testleri mevcut tabanlarında kalır.

## Kabul

Alfabetik ve ters sırada aynı 181 test, iki MySQL ve iki Spring başlangıcıyla geçmeli. Tam suite’te 1.049 testin adı, sonucu ve coverage eşikleri korunmalı. Başlangıç sayısı ve Maven süresi ayrı karşılaştırılmalı.
