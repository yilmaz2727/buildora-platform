# Buildora: mevcut durum ve yol haritası

Son güncelleme: 9 Kasım 2026

## Uygulananlar

- JWT ile kullanıcı kaydı ve giriş, profil bölümleri ve yetenekler, yalnızca sahibinin erişebildiği proje taslakları mevcut.
- İlanlara isteğe bağlı proje bağlantısı, aranan rol, teknolojiler, çalışma şekli, şehir, haftalık süre, görevler, beklentiler ve son başvuru tarihi eklendi. Proje bağlantısı sahibin taslağıyla sınırlandırıldı.
- Son başvuru tarihi geçen ilanlar keşif ve aktif arama sorgularından çıkarılıyor; ilan sahibi bunları “İlanlarım”da görebiliyor. Süresi dolan ilana yeni başvuru engelleniyor; eski başvurular ve kabul/ret işlemleri korunuyor. Eski ilanların tarihi `NULL` kaldığından bu ilanlar aktif görünmeye devam ediyor.
- İlan ekranında üç sütunlu akış, backend destekli arama ve çalışma şekli filtresi; ilan oluşturma/düzenlemede dört adımlı form ve önizleme mevcut.
- Profil fotoğrafı JPEG, PNG veya WebP dosyasından seçilebiliyor. Sunucu içeriği ve 5 MB dosya sınırını doğruluyor, görseli küçültüp PostgreSQL'de saklıyor; profil, kullanıcı kartı ve menüde ortak avatar gösteriliyor.
- İlan başvuruları ayrı ayrı kabul veya ret edilebiliyor. Kabul, henüz bir proje ekip üyeliği oluşturmuyor.

Şema geçmişi: V5–V7 profil ve proje modüllerine, V8 genişletilmiş ilanlara, V9 profil fotoğraflarına ait. Önceki migration dosyalarının içeriği bu teslimde değiştirilmedi.

## Doğrulama durumu

**Önceki çalışma raporu:** Önceki tam izole H2 çalışmasında 46 test; sonraki ilgili test çalışmasında 20 test, frontend build ve `git diff --check` başarılı bildirildi. O zamanki genel test komutu ayrıca canlı PostgreSQL kullanan `DatabaseConnectivityTests` testinde parola kimlik doğrulaması nedeniyle başarısız olmuştu. Paylaşılan tarayıcı sekmesine araç erişimi sağlanamamıştı.

**Bu teslimde gerçekten çalıştırılanlar:** `DatabaseConnectivityTests` hariç yedi backend test sınıfında izole H2 ile 47 test geçti (0 başarısız, 0 hata). `npm.cmd run build` geçti. Commit öncesi `git diff --check` ayrıca çalıştırılacak.

**Açık doğrulamalar:** Bu çalışma oturumunda `DB_PASSWORD` tanımlı olmadığından V8–V9'un yerel PostgreSQL'de uygulanması ve `DatabaseConnectivityTests` doğrulanmadı. Masaüstü/mobil tarayıcı akışları da henüz doğrulanmadı. Bunlar pilot öncesi tamamlanmalı; başarılı kontrol olarak değerlendirilmemeli.

## Ürün hedefi ve sıralı yol haritası

İlk sürümün hedefi, şirketlerin ve bireysel proje sahiplerinin gönüllü ekip kurabildiği, ücretsiz başlayan bir platformdur. Aynı ilandan birden fazla kişinin kabul edilebilmesi hedefleniyor. İlk sürümde iletişim için ilan altındaki soru–cevap yorumları planlanıyor; bu özellik henüz uygulanmadı.

1. **Gereksinimleri kesinleştir:** Şirket doğrulaması, proje/ilan sahipliği, rol ve kontenjan, gönüllülük koşulları, görünürlük ve moderasyon kurallarını ürün kararı olarak netleştir. Henüz onaylanmamış kuralları kesin kabul etme.
2. **Mevcut sürümü doğrula:** Yerel PostgreSQL bağlantısı ve V8–V9 migration'ları; ilan tarihi/saat dilimi, başvuru, fotoğraf ve masaüstü/mobil akışlarını gerçek tarayıcıda kontrol et.
3. **Şirket ve proje sahipliği:** Şirket hesabı veya temsili ile proje sahibinin yetkilerini ve veri modelini netleştirip uygula.
4. **Başvuru ve ekip üyeliği:** Birden fazla kabulü destekleyen rol/kontenjan kararlarını uygula; kabulden doğan ekip üyeliği ve katılım geçmişini güvenli biçimde tut.
5. **İlan soru–cevapları:** İlk sürüm iletişimi için ilan altı soru ve yanıtları, yetki ve moderasyon kurallarıyla ekle.
6. **Pilot:** Sınırlı gerçek kullanıcılarla akışları ve operasyonel ihtiyaçları doğrula.

Premium, özel mesajlaşma, görüntülü mülakat, ATS CV kontrolü, RAG eşleştirmesi ve yarışma ekipleri gelecek sürüm fikirleridir; uygulanmış özellikler değildir.
