# BIL 002 Dönem Projesi Test Raporu

## Kısım 1 • BankAccount API · Kısım 2 • Web arayüzü otomasyonu

Sakarya Uygulamalı Bilimler Üniversitesi  
Yazılım Doğrulama ve Sınama

Bahar Günal · 24010903040 · Aralık 2026

[Kısım 1 GitHub projesi](https://github.com/BaharGunal/bil002-bankaccount--24010903040-)  
[Kısım 2 GitHub projesi](https://github.com/BaharGunal/bil002-the-internet--24010903040-)

## Özet

Bu çalışmada BankAccount API’nin hesap açma, para yatırma ve çekme, transfer, faiz hesaplama, hesap durumunu değiştirme ve işlem geçmişini sorgulama işlevleri sistem gereksinimlerine göre sınanmıştır. Servis katmanında iş kuralları, HTTP üzerinden sunulan arayüzde yanıt kodları ve dönen veriler incelenmiştir. Eş zamanlı işlemlerde ise işlem geçmişi ile hesap bakiyelerinin tutarlılığı araştırılmıştır.

Çalışmada 15 bulgu kaydedilmiştir. Bunların üçü kritik, altısı yüksek, beşi orta ve biri düşük etki düzeyindedir. Kritik bulgularda aylık faizin kuruş kısmının kaybolduğu, bakiyesi bulunan bir hesabın kapatılabildiği ve aynı hesaba eş zamanlı yatırılan paranın bir bölümünün bakiyeye yansımadığı görülmüştür.

*Tablo Ö.1. Kısım 1’de test gruplarına göre çalıştırılan vaka sayıları*

| Test grubu | Geçen | Hata etiketli | Toplam |
|---|---:|---:|---:|
| Kara kutu | 32 | 13 | 45 |
| Beyaz kutu | 12 | 2 | 14 |
| Test güdümlü geliştirme (TDD) | 7 | 0 | 7 |
| Entegrasyon (MockMvc) | 35 | 5 | 40 |
| Davranış güdümlü geliştirme (Cucumber) | 48 | 16 | 64 |
| **Toplam** | **134** | **36** | **170** |

JUnit ve Cucumber ile yürütülen 170 vakanın 134’ü geçmiştir. Bilinen hataları gösteren 36 vaka ayrı çalıştırılmıştır. Bu vakalar H-01 ile H-13 arasındaki bulguları göstermektedir. H-14 ve H-15 JMeter ile saptanmıştır. Postman istekleri ve JMeter ölçümleri tablodaki vaka sayısına eklenmemiştir.

Servis paketindeki 54 dalın tamamı çalıştırılmıştır. Buna rağmen geçersiz bir açılış bakiyesinin kabul edilmesi gibi hatalar başka tekniklerle ortaya çıkarılmıştır. Uygulamadaki mevcut hatalar korunmuş, test güdümlü geliştirme kapsamında hesap türünü yükseltme özelliği eklenmiştir.

Kısım 2’de The Internet deneme sitesinin dört sayfası Selenium WebDriver ve Cucumber ile Chrome üzerinde sınanmıştır. Page Object Model ile yazılan 12 senaryo tanımından üretilen 14 vakanın tamamı geçmiştir.

### Gösterimler ve kısaltmalar

*Tablo Ö.2. Raporda kullanılan gösterimler*

| Gösterim | Anlamı |
|---|---|
| R, G ve § | Gereksinim numarası, genel kural ve [gereksinim belgesindeki](GEREKSINIMLER.md) bölüm |
| ✓ ve ✗ | Beklenen sonuçla uyum ve gözlenen sapma |
| EP, BVA, DT, ST | Denklik sınıfı, sınır değer, karar tablosu ve durum geçişi testleri |
| WB ve IT | Beyaz kutu ve entegrasyon testleri |
| TDD ve BDD | Test güdümlü geliştirme ve davranış güdümlü geliştirme |
| API ve CI | Uygulama programlama arayüzü ve sürekli entegrasyon |
| ACTIVE, FROZEN, CLOSED | Aktif, dondurulmuş ve kapalı hesap durumları |
| H-01–H-15 | Bölüm 9’da ayrıntıları verilen bulgular |
| F, K, T, Y | Kısım 2’deki form, kontrol, tablo ve yükleme senaryoları |
| POM | Page Object Model, sayfa nesnesi tasarım deseni |

Tutarlar Türk lirası cinsindendir.

# KISIM 1 — BankAccount API Testleri

## 1. Statik Test Sonuçları

Checkstyle 10.17.0 proje yapılandırmasındaki 35 kuralı denetledi ve ihlal bildirmedi. Maven PMD eklentisinin 3.26.0 sürümü, varsayılan kurallarla kullanılmayan bir parametre buldu. Manuel inceleme, ilk kara kutu tasarımından sonra servis, denetleyici, model ve veri erişim kodunu gereksinimlerle karşılaştırdı.

PMD bulgusu iki farklı test sonucunu açıklamaktadır. Transfer doğrulamasında hedef hesabın kullanılmaması, hem dondurulmuş hesaba hem de aynı hesaba transferin kabul edilmesiyle ilişkiliydi.

*Tablo 1.1. Otomatik analiz ve kod incelemesi sonuçları*

| # | Araç | Dosya:Satır | Kural / Bulgu | Önem | Yorum |
|---|------|-------------|---------------|------|-------|
| 1 | Checkstyle | `src/main` (tüm dosyalar) | 35 kuralın hiçbiri ihlal edilmiyor | — | Kod stil açısından temiz. Checkstyle, raporlanan iş kuralı ihlallerini saptamadı |
| 2 | PMD | `AccountService.java:193` | `UnusedFormalParameter`: `validateTransferParties(source, target)` metodunda `target` parametresi hiç kullanılmıyor | Yüksek | Hedefin ACTIVE olma ve kaynaktan farklı olma koşulları denetlenmiyor. **H-03** (FROZEN hedefe transfer) ve **H-04** (aynı hesaba transfer) kök nedeni |
| 3 | Kod incelemesi | `AccountService.java:79` | Yatırma tutarı kontrolü `amount < 0`. 0 geçerli sayılıyor (R-2.2'ye göre `amount <= 0` reddedilmeli) | Orta | **H-01** |
| 4 | Kod incelemesi | `AccountService.java:200` | `ensureSufficientBalance`'ta `amount >= balance`. Bakiyenin tamamı reddediliyor | Orta | **H-02** |
| 5 | Kod incelemesi | `AccountService.java:216` | PREMIUM günlük limitte `total >= 20.000`. Aynı kontrol STANDARD için satır 220'de doğru (`>`). İki dal tutarsız | Orta | **H-05** |
| 6 | Kod incelemesi | `AccountService.java:171` | Faiz `getBalance().longValue() * annualRate / 100 / 12`: bakiyenin kuruşu atılıyor ve `long` ile tamsayı bölmesi yapılıyor | Kritik | **H-06** |
| 7 | Kod incelemesi | `AccountService.java:155–163` | `closeAccount` bakiyeyi kontrol etmiyor | Kritik | **H-07** |
| 8 | Kod incelemesi | `AccountService.java:135` | `freezeAccount` yalnızca CLOSED'u reddediyor. FROZEN'ı reddetmiyor | Orta | **H-08** |
| 9 | Kod incelemesi | `TransactionService.java:28–30`, `AccountService.java:87, 103` | İşlem kaydı yalnızca başarılı işlemden sonra yazılıyor ve durum her zaman `SUCCESS`. Reddedilen denemeler için kayıt yolu yok | Düşük | **H-09** |

### 1.1 Kod incelemesi ve değerlendirme

*Tablo 1.1. Kod incelemesi sonuçları (devam)*

| # | Araç | Dosya:Satır | Kural / Bulgu | Önem | Yorum |
|---|------|-------------|---------------|------|-------|
| 10 | Kod incelemesi | `AccountService.java:93–99` | `withdraw` metodunda `requireActive(account)` çağrısı yok (`deposit` 82. ve `calculateInterest` 168. satırda var) | Yüksek | **H-10**. Testler bu durumu denemediği için kod okunarak bulundu, sonra WB-01 ile doğrulandı |
| 11 | Kod incelemesi | `TransactionService.java:42–49`, `TransactionRepository.java:17` | Günlük çekim toplamı hesaplanırken tarih koşulu yok. Hesabın tüm geçmişi toplanıyor | Yüksek | **H-11**. Kod okunarak bulundu, WB-02 ile doğrulandı |
| 12 | Kod incelemesi | `AccountService.java:45–52`, `AccountController.java:35`, `AccountCreateRequest.java` | `initialBalance` için negatiflik kontrolü yok. DTO'da doğrulama anotasyonu, controller'da `@Valid` yok | Yüksek | **H-12** |
| 13 | Kod incelemesi | `AccountController.java:48–50` | Bulunamayan hesapta `.orElse(ResponseEntity.ok(null))`: 404 yerine boş 200 | Orta | **H-13** |
| 14 | Kod incelemesi | `Account.java` (sınıf), `AccountService.java:121–127` | Varlıkta `@Version` (iyimser kilit) yok. Bakiye "oku → hesapla → yaz" biçiminde kilitsiz güncelleniyor | Kritik | Eş zamanlı erişimde kayıp güncelleme riski. Performans testinde gerçekleşti: **H-14** |
| 15 | Kod incelemesi | `AccountService.java:121–126`, `GlobalExceptionHandler.java:59–66` | Transfer hesapları istek yönüne göre (önce kaynak, sonra hedef) güncelliyor. Kilit sırası tutarsız. Kilit hatası yakalanmıyor, genel işleyici 500'e çeviriyor | Yüksek | Ters yönlü transferlerde yerel kayıtlarda kilitlenme görüldü (**H-15**) |
| 16 | Kod incelemesi | `Account.java:24`, `AccountService.java:226–229` | Hesap numarası rastgele üretiliyor, benzersizlik kontrol edilmiyor. `accountNumber` sütununda `unique` kısıtı yok | Düşük (risk) | R-1.5 "hiçbir koşulda iki hesap aynı numarayı almamalı" diyor. Çakışma olasılığı çok düşük olduğu için testle gösterilemedi. Hata olarak sayılmadı, risk olarak not edildi |
| 17 | Kod incelemesi | `Account.java:31`, tüm tutar alanları | Para `Double` (kayan nokta) ile tutuluyor | Düşük (öneri) | Ör. 0,1 + 0,2 ≠ 0,3. G-2 testlerde tolerans kullanılmasına izin verdiği için hata sayılmadı. Para için `BigDecimal` önerilir |

Hesap numarası çakışması testlerde gözlenmedi. Bu nedenle 16. satır bir risk olarak kaydedildi. 17. satırdaki tür seçimi de iyileştirme önerisidir. Her ikisi de 15 bulgunun dışında tutuldu.

Statik incelemede aynı davranışa ilişkin birden fazla gözlem bulunabilir. Bölüm 9 aynı hatayı yeniden saymadan, tekrar üretilebilen sonucu ve iş kuralını birlikte verir.

## 2. Kara Kutu Test Vakaları

`AccountServiceBlackBoxTest` sınıfındaki 42 metot, parametreli örneklerle 45 vaka oluşturur. Her vaka kendi hesaplarını hazırlar. Metotların kimlikleri Ek A’da eşleştirilmiştir. Bu bölümdeki 400, 409 ve 422 kodları servis istisnalarının HTTP karşılığını gösterir. Gerçek HTTP sonuçları bölüm 6’da yer alır.

### 2.1 Denklik Sınıfı Tablosu

Bir işlevin aynı biçimde işlemesi beklenen girdileri gruplandırılmış, her grup için temsilî bir değer seçilmiştir.

*Tablo 2.1. Denklik sınıfı test vakaları*

| Test ID | Giriş | Beklenen | Gerçekleşen | Sonuç |
| --------- | ------- | ---------- | ------------- | ------- |
| EP-01 | ACTIVE hesaba 500 TL (geçerli sınıf: amount > 0) | Bakiye 1.000 → 1.500 (R-2.2, R-2.5) | Bakiye 1.500 | ✓ |
| EP-02 | 0 TL (geçersiz sınıf: amount ≤ 0) | 400 / `IllegalArgumentException`, bakiye değişmez (R-2.2, G-4) | İşlem kabul edildi, hata yok | ✗ H-01 |
| EP-03 | −100 TL (geçersiz sınıf: negatif) | 400, bakiye değişmez (R-2.2, G-4) | 400, bakiye değişmedi | ✓ |
| EP-04 | FROZEN hesaba 100 TL | 409 / `InvalidAccountStateException` (R-2.3) | 409, bakiye değişmedi | ✓ |
| EP-05 | CLOSED hesaba 100 TL | 409 (R-2.3) | 409 | ✓ |
| EP-06 | Reddedilen çekim denemesinden sonra limite kadar çekim | FAILED denemeler limite sayılmaz (Bölüm 3, §6) | Çekim kabul edildi | ✓ ¹ |
| EP-07 | Transferden sonra limite kadar çekim | Transfer günlük çekim limitine sayılmaz (R-4.8) | Çekim kabul edildi | ✓ |
| EP-08 (1) | STANDARD, 12.000 TL | 12.030,00 TL (R-8.2, R-8.4) | 12.030,00 | ✓ |
| EP-08 (2) | STANDARD, 0 TL | 0,00 TL | 0,00 | ✓ |
| EP-09 (1) | STANDARD, 1.000 TL | 1.002,50 TL (R-8.3, kuruşa yuvarlama) | 1.002,00 | ✗ H-06 |
| EP-09 (2) | PREMIUM, 1.000 TL | 1.004,17 TL | 1.004,00 | ✗ H-06 |
| EP-09 (3) | PREMIUM, 2.500,50 TL | 2.510,92 TL | 2.510,50 | ✗ H-06 |
| EP-10 | FROZEN hesaba faiz | 409, bakiye değişmez (R-8.1) | 409 | ✓ |
| EP-11 | CLOSED hesaba faiz | 409 (R-8.1) | 409 | ✓ |
| EP-12 | Faiz uygulaması | INTEREST / SUCCESS kaydı, amount = faiz (R-8.5) | Kayıt doğru | ✓ |
| EP-13 | Hesap türü `"standard"` | 400 (R-1.2, büyük harf birebir) | 400 | ✓ |
| EP-14 | Hesap sahibinin adı yalnızca boşluklardan oluşuyor | 400 (R-1.1) | 400 | ✓ |
| EP-15 | Limit aşımı nedeniyle reddedilen yatırma | DEPOSIT / FAILED kaydı, balanceAfter = eski bakiye (R-2.7, §6) | Hiç kayıt oluşmadı | ✗ H-09 |

¹ EP-06, H-09 nedeniyle hiç FAILED kaydı oluşmadığı için geçmiştir. Bu koşullarda başarısız çekimlerin günlük limite etkisi doğrulanamamıştır.

### 2.2 Sınır Değer Analizi Tablosu

Para yatırma ve çekme işlemlerinde sıfır tutarı, hesap bakiyesi, işlem başına yatırma sınırı ve günlük çekim sınırı incelenmiştir. Bir kuruşluk fark, eşitliğin kabul edilip edilmediğini ayırt etmek için kullanılmıştır.

*Tablo 2.2. Sınır değer test vakaları*

| Test ID | Değişken | Sınır | Test Değeri | Beklenen | Gerçekleşen | Sonuç |
| --------- | ---------- | ------- | ------------- | ---------- | ------------- | ------- |
| BVA-01 | Yatırma tutarı | 0 (geçersiz) | 0,00 | 400 (R-2.2) | Kabul edildi | ✗ H-01 |
| BVA-02 | Yatırma tutarı | 0 | 0,01 (sınırın hemen üstü) | Kabul (R-2.2, G-1) | Kabul | ✓ |
| BVA-03 | STANDARD tek seferlik yatırma | 10.000 (dahil) | 10.000,00 | Kabul (R-2.4) | Kabul | ✓ |
| BVA-04 | STANDARD tek seferlik yatırma | 10.000 | 10.000,01 | 422 (R-2.4) | 422 | ✓ |
| BVA-11 | PREMIUM tek seferlik yatırma | 50.000 (dahil) | 50.000,00 | Kabul (R-2.4) | Kabul | ✓ |
| BVA-12 | PREMIUM tek seferlik yatırma | 50.000 | 50.000,01 | 422 (R-2.4) | 422 | ✓ |
| BVA-05 | Çekim tutarı | Bakiye (dahil) | 1.000,00 | Kabul, yeni bakiye 0 (R-3.4) | 422 `InsufficientBalanceException` | ✗ H-02 |
| BVA-06 | Çekim tutarı | Bakiye | 1.000,01 | 422 (R-3.4) | 422 | ✓ |
| BVA-07 | STANDARD günlük çekim toplamı | 5.000 (dahil) | 3.000 + 2.000 = 5.000,00 | Kabul (R-3.5) | Kabul | ✓ |
| BVA-08 | STANDARD günlük çekim toplamı | 5.000 | 3.000 + 2.000,01 = 5.000,01 | 422 (R-3.5) | 422 | ✓ |
| BVA-09 | PREMIUM günlük çekim toplamı | 20.000 (dahil) | 15.000 + 5.000 = 20.000,00 | Kabul (R-3.5) | 422 `LimitExceededException` | ✗ H-05 |
| BVA-10 | PREMIUM günlük çekim toplamı | 20.000 | 15.000 + 5.000,01 = 20.000,01 | 422 (R-3.5) | 422 | ✓ |

BVA-05 ve BVA-06 için başlangıç bakiyesi 1.000 TL’dir. Tam bakiye çekimi reddedildiği hâlde bir kuruş fazla çekimin reddi kurala uygundur. PREMIUM günlük çekimlerinde de 20.000 TL reddedilmiş, 20.000,01 TL beklendiği gibi reddedilmiştir.

Tablo üst limitlerin kendisini ve bir kuruş üstünü gösterir. Her üst sınırın bir kuruş altı için bağımsız bir vaka bulunmadığından o değerler hakkında sonuç çıkarılmadı.

### İstisnaların HTTP karşılıkları

*Tablo 2.3. Servis istisnalarının HTTP karşılıkları*

| Servis istisnası | HTTP | Anlam |
|---|---|---|
| `IllegalArgumentException` | 400 | Geçersiz girdi |
| `InvalidAccountStateException` | 409 | Hesap durumu uygun değil |
| `InsufficientBalanceException` | 422 | Bakiye yetersiz |
| `LimitExceededException` | 422 | Limit aşıldı |

### 2.3 Karar Tablosu

**Transfer kuralları (R-4.1–R-4.6).** K1’de bütün koşullar geçerlidir. K2–K5 sütunlarında tek bir koşul değiştirilmiştir. E evet, H hayır anlamındadır.

*Tablo 2.4. Transfer için karar tablosu*

| Koşul / Eylem | K1 | K2 | K3 | K4 | K5 |
|---------------|:--:|:--:|:--:|:--:|:--:|
| Kaynak hesap ACTIVE | E | **H** (FROZEN) | E | E | E |
| Hedef hesap ACTIVE | E | E | **H** (FROZEN) | E | E |
| Kaynak ≠ hedef | E | E | E | **H** | E |
| Bakiye yeterli (amount ≤ bakiye) | E | E | E | E | **H** |
| Transfer yapılır, iki bakiye güncellenir | ✓ | | | | |
| 409 reddedilir, bakiyeler değişmez | | ✓ | ✓ | | |
| 400 reddedilir | | | | ✓ | |
| 422 reddedilir | | | | | ✓ |
| Test ID | DT-01 | DT-02 | DT-03 | DT-04 | WB-10, IT-36 ² |
| Sonuç | ✓ | ✓ | ✗ H-03 | ✗ H-04 | ✓ |

² K5, beyaz kutuda WB-10 ve entegrasyonda IT-36 ile sınandı. Dört kara kutu transfer vakasının dışında tutuldu.

**Limit kuralları** (hesap türü × tutar, Bölüm 3)

*Tablo 2.5. Hesap türü ve işlem sınırına göre karar tablosu*

| Koşul / Eylem | K1 | K2 | K3 | K4 | K5 | K6 | K7 | K8 |
|---------------|:--:|:--:|:--:|:--:|:--:|:--:|:--:|:--:|
| İşlem | Yatırma | Yatırma | Yatırma | Yatırma | Çekim | Çekim | Çekim | Çekim |
| Hesap türü | STD | STD | PRM | PRM | STD | STD | PRM | PRM |
| Tutar / günlük toplam ≤ limit | E (10.000) | H (10.000,01) | E (50.000) | H (50.000,01) | E (5.000) | H (5.000,01) | E (20.000) | H (20.000,01) |
| Kabul | ✓ | | ✓ | | ✓ | | ✓ | |
| 422 limit aşımı | | ✓ | | ✓ | | ✓ | | ✓ |
| Test ID | BVA-03 | BVA-04 | BVA-11 | BVA-12 | BVA-07 | BVA-08 | BVA-09 | BVA-10 |
| Sonuç | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✗ H-05 | ✓ |

STD, STANDARD hesabı ve PRM, PREMIUM hesabı ifade eder. Yatırmada tek bir işlem, çekimde gün içindeki başarılı çekimlerin toplamı dikkate alınır.

### 2.4 Durum Geçiş Tablosu

Gereksinimlerin §4.2 tablosundaki 11 satır başlangıç durumuna göre sıralandı. Geçersiz geçişlerde hem işlemin reddedilmesi hem de önceki durumun korunması beklenir.

*Tablo 2.6. Hesap durumlarına göre geçişler*

| Test ID | Başlangıç Durumu | Olay | Beklenen Durum | Gerçekleşen Durum | Sonuç |
| --------- | ------------------ | ------ | ---------------- | ------------------- | ------- |
| ST-01 | ACTIVE | freeze | FROZEN (başarılı) | FROZEN | ✓ |
| ST-06 | ACTIVE | unfreeze | ACTIVE (reddedilir, 409) | ACTIVE, 409 | ✓ |
| ST-03 | ACTIVE, bakiye = 0 | close | CLOSED (başarılı) | CLOSED | ✓ |
| ST-07 | ACTIVE, bakiye ≠ 0 | close | ACTIVE (reddedilir, 409) | **CLOSED**, bakiye hesapta kaldı | ✗ H-07 |
| ST-08 | FROZEN | freeze | FROZEN (reddedilir, 409) | FROZEN, **hata dönmedi** | ✗ H-08 |
| ST-02 | FROZEN | unfreeze | ACTIVE (başarılı) | ACTIVE | ✓ |
| ST-05 | FROZEN, bakiye = 0 | close | CLOSED (başarılı) | CLOSED | ✓ |
| ST-09 | FROZEN, bakiye ≠ 0 | close | FROZEN (reddedilir, 409) | **CLOSED** | ✗ H-07 |
| ST-10 | CLOSED | freeze | CLOSED (reddedilir, 409) | CLOSED, 409 | ✓ |
| ST-04 | CLOSED | unfreeze | CLOSED (reddedilir, 409) | CLOSED, 409 | ✓ |
| ST-11 | CLOSED | close | CLOSED (reddedilir, 409) | CLOSED, 409 | ✓ |

ST-07 ve ST-09’da bakiyeli hesap kapatıldı. ST-08’de hesabın durumu aynı kaldı, ancak yinelenen dondurma isteği reddedilmedi.

ST-04, ST-10 ve ST-11 için hesap sıfır bakiyeyle kapatıldı. Böylece başlangıç durumunun kurulması H-07’ye bağlı kalmadı.

**Durum ve işlem sonucunun birlikte denetlenmesi.** Örneğin FROZEN durumundaki bir hesap için yeniden dondurma isteği gönderildiğinde hesap yine FROZEN görünür. Doğru davranışı ayırt eden kontrol, bu isteğin reddedilip reddedilmediğidir. Benzer biçimde, kapatma denemelerinde son durumun yanında işlem öncesindeki bakiye de kaydedilmiştir.

## 3. Beyaz Kutu Test Sonuçları

`AccountServiceWhiteBoxTest` sınıfı WB-01–WB-14 vakalarını içerir. JaCoCo 0.8.12 ile ölçülen `service` paketi, `AccountService` ve `TransactionService` sınıflarını kapsar. [Son CSV ölçümü](kapsama/jacoco.csv) iki sınıfın sayaçlarını ayrı verir.

*Tablo 3.1. Servis paketinin JaCoCo kapsam ölçümleri*

| Ölçüm aşaması | Branch (dal) | Instruction (komut) | Satır |
|-----------|-------------:|------------------:|------:|
| Beyaz kutu testlerinden önce | %83 (40/48) | — | — |
| Beyaz kutu testlerinden sonra (commit `3d03402`, ekran görüntüsü) | **%100 (48/48)** | %97,7 (608/622) | %98,3 (119/121) |
| Son durum (TDD + entegrasyon testleri dahil) | **%100 (54/54)** | **%100 (673/673)** | **%100 (133/133)** |

Servis paketinde dal kapsamı %100’dür. JaCoCo, ifade kapsamı için ayrı bir sayaç sunmadığından JVM komut kapsamı (Instruction Coverage) ayrıca raporlanmıştır. Çalıştırılan 673 komut ve 133 kaynak satırı ayrı ölçülerdir.

![JaCoCo kapsama raporu — service paketi](img/jacoco-kapsama.png)

*Şekil 3.1. Beyaz kutu testlerinden sonra servis paketinin JaCoCo raporu*

Görsel, beyaz kutu aşamasındaki ölçümü gösterir. Bu aşamada sorgu metotlarının 62. ve 73. satırları çalışmamıştı. Entegrasyon testleri bu satırları kapsadı. TDD ile eklenen üç karar, toplam dal sayısını 48’den 54’e yükseltti.

*Tablo 3.2. Kod incelemesiyle saptanan eksik kontroller*

| Test | Eksik olan kontrol | Hata |
|------|--------------------|------|
| WB-01 `withdraw_dondurulmusHesap_reddedilmeli` | `withdraw` metodunda `requireActive(account)` çağrısı yok (R-3.3). `deposit` ve `calculateInterest`'te var. | H-10 |
| WB-02 `withdraw_oncekiGununCekimleri_limiteSayilmamali` | Günlük çekim toplamı hesaplanırken tarih filtresi yok, önceki günlerin çekimleri de sayılıyor (Bölüm 3, G-6). Test, dünkü tarihli bir çekim kaydını doğrudan repository'ye ekleyerek kuruldu. | H-11 |

**Ölçümün kapsamı.** Dal kapsamı, kod içinde yer alan kararların kaç yönünün yürütüldüğünü gösterir. Örneğin para çekme metodunda hesabın aktif olduğunu denetleyen bir koşul bulunmadığı için dondurulmuş hesaptan çekim hatası bu sayaca yansımamıştır. Bu eksiklik, yatırma ve çekme metotlarının karşılaştırılmasıyla belirlenmiştir.

### 3.1 Karar noktaları ve testler

`AccountService` içinde 19 koşullu deyim ve 3 üçlü ifade vardır. Beş bileşik ifadeyle birlikte 27 koşulun iki yönü de çalıştırıldı. `TransactionService` sınıfında dal bulunmaz, kapsanan satır sayısı 14/14’tür.

*Tablo 3.3. Karar noktalarının doğru ve yanlış dallarını çalıştıran testler*

| Metot (satır) | Dal (koşul) | Doğru yönünü kapsayan test | Yanlış yönünü kapsayan test | Kapsam |
|---------------|-------------|----------------------------|-----------------------------|:------------:|
| `createAccount` (46) | `ownerName == null` / `isBlank()` | WB-03 / EP-14 | Geçerli her hesap açılışı (ör. EP-01) | ✓ |
| `createAccount` (49) | `!STANDARD && !PREMIUM` | EP-13 | STANDARD (EP-01), PREMIUM (BVA-11) | ✓ |
| `createAccount` (52) | `initialBalance != null` | EP-01 | WB-04 | ✓ |
| `deposit` (79) | `amount == null` / `amount < 0` | WB-05 / EP-03 | EP-01 | ✓ |
| `withdraw` (95) | `amount == null` / `amount <= 0` | WB-06 / WB-07 | BVA-06 | ✓ |
| `transfer` (110) | `amount == null` / `amount <= 0` | WB-08 / WB-09 | DT-01 | ✓ |
| `transfer` (117) | `source.getBalance() < amount` | WB-10 | DT-01 | ✓ |
| `freezeAccount` (135) | `status == CLOSED` | ST-10 | ST-01 | ✓ |
| `unfreezeAccount` (146) | `status != FROZEN` | ST-06, ST-04 | ST-02 | ✓ |
| `closeAccount` (157) | `status == CLOSED` | ST-11 | ST-03 | ✓ |
| `calculateInterest` (170) | `PREMIUM ? 5 : 3` | WB-12 | WB-11 | ✓ |
| `requireActive` (187) | `status != ACTIVE` | EP-04, EP-10 | EP-01 | ✓ |
| `validateTransferParties` (194) | `source.status != ACTIVE` | DT-02 | DT-01 | ✓ |
| `ensureSufficientBalance` (200) | `amount >= balance` | BVA-06 | BVA-07 | ✓ |
| `checkDepositLimit` (206) | `PREMIUM ? 50.000 : 10.000` | BVA-11 | BVA-03 | ✓ |
| `checkDepositLimit` (207) | `amount > limit` | BVA-04, BVA-12 | BVA-03, BVA-11 | ✓ |
| `checkDailyWithdrawalLimit` (215) | `PREMIUM` | WB-14 | WB-13 | ✓ |
| `checkDailyWithdrawalLimit` (216) | `total >= 20.000` | WB-14 (20.000,01) | BVA-10 (ilk 15.000 TL çekim) | ✓ |
| `checkDailyWithdrawalLimit` (220) | `total > 5.000` | WB-13 (5.000,01), BVA-08 | BVA-07 | ✓ |
| `validateUpgrade` (250) — TDD | `status != ACTIVE` | TDD-03, TDD-04 | TDD-01 | ✓ |
| `validateUpgrade` (253) — TDD | `PREMIUM` | TDD-05 | TDD-01 | ✓ |
| `validateUpgrade` (256) — TDD | `balance < 1.000` | TDD-02 | TDD-01 | ✓ |

## 4. TDD Uygulaması

Seçilen özellik ACTIVE durumundaki STANDARD hesabın PREMIUM’a yükseltilmesidir. Bakiye en az 1.000 TL olmalıdır. Durum ve tür ihlalleri HTTP 409, yetersiz bakiye 422 ile eşleştirildi. TDD-01–05 servis davranışını, TDD-06–07 ise `POST /api/accounts/{accountNumber}/upgrade` yanıtını sınar.

`AccountUpgradeTddTest` için önce başarısız örnek, ardından onu geçiren değişiklik ayrı commit’lere kaydedildi. Aşağıdaki hata satırları ilk geliştirme kayıtlarından alınmıştır.

*Tablo 4.1. Hesap türü yükseltme özelliğinin geliştirme adımları*

| # | Test | Kırmızı çıktısı | En küçük değişiklik | Kırmızı | Yeşil |
|---|------------|-----------------|---------------------------------|------------|--------------|
| 1 | TDD-01: 1.000 TL bakiyeli ACTIVE STANDARD hesap PREMIUM olur, bakiye değişmez | `AccountUpgradeTddTest.java:[27,39] cannot find symbol` (metot yok, derleme hatası) | `upgradeAccount`: hesabı bul, türü PREMIUM yap, kaydet. Hiç kontrol yok | `182e995` | `740d286` |
| 2 | TDD-02: 999,99 TL → reddedilmeli | `Expected InsufficientBalanceException to be thrown, but nothing was thrown` | `if (balance < 1000.0) throw new InsufficientBalanceException(...)` (sabit sayı bilerek bırakıldı) | `7a29791` | `4f4efa1` |
| 3 | TDD-03: FROZEN (5.000 TL) → 409. TDD-04: CLOSED (0 TL) → 409 | FROZEN: `nothing was thrown`. CLOSED: `expected InvalidAccountStateException but was InsufficientBalanceException` | Durum kontrolü eklendi ve bakiye kontrolünün **önüne** konuldu | `7b03b0b` | `4c90723` |
| 4 | TDD-05: zaten PREMIUM (5.000 TL) → 409 | `nothing was thrown` | `if (PREMIUM.equals(type)) throw new InvalidAccountStateException(...)` | `f77cdf2` | `6dd6be5` |
| 5 | TDD-06: `POST /upgrade` → 200, `accountType = PREMIUM`. TDD-07: 999,99 TL → 422 (MockMvc) | `Status expected:<200> but was:<404>` ve `expected:<422> but was:<404>` | `AccountController`'a `@PostMapping("/{accountNumber}/upgrade")`. 422 için ek kod gerekmedi. Mevcut `GlobalExceptionHandler` istisnayı zaten 422'ye çeviriyordu | `d4f1e08` | `3a1e984` |

### Yeniden düzenleme

`450a126` commit’inde eşik `MIN_UPGRADE_BALANCE` sabitine taşındı. `validateUpgrade` sırasıyla durum, hesap türü ve bakiyeyi denetler. Bu sıra, kapalı ve sıfır bakiyeli hesabın yanlış nedenle reddedildiğini gösteren TDD-04 ile belirlendi. Yedi TDD vakası geçti.

`AccountService` ve `AccountController` sonuna özellik için gereken kod eklendi. Mevcut bankacılık hataları korundu. Kırmızı ve yeşil adımlar birlikte gönderildiğinden CI, gönderinin son commit’ini çalıştırdı.

### Sınır değerinde gözlenen davranış

Aktif bir STANDARD hesabın bakiyesi 999,99 TL olduğunda yükseltme isteği reddedilmiş, 1.000 TL olduğunda hesap PREMIUM türüne geçirilmiştir. Eşik değerinde hesap türü değişirken bakiyenin korunduğu da doğrulanmıştır.

## 5. BDD Senaryoları

`src/test/resources/features/` içinde altı özgün dosyadan 62 çalıştırma, başlangıç örneğinden iki çalıştırma elde edildi. Her Examples veri satırı ayrı sayıldı. Adım sınıfları `tr.edu.sakarya.bil002.bdd` paketindedir.

*Tablo 5.1. Cucumber senaryolarının dosya bazında sonuçları*

| Feature Dosyası | Senaryo Sayısı | Açıklama | Sonuç |
|-----------------|:--------------:|----------|-------|
| `hesap_acma.feature` | 11 | Geçerli bilgilerle açılış (STANDARD/PREMIUM, kuruşlu bakiye), bakiye verilmezse 0, geçersiz ad/tür (Outline), yalnızca boşluktan oluşan ad, negatif başlangıç bakiyesi, iki hesabın farklı numara alması | 10 ✓, 1 ✗ (H-12) |
| `para_cekme.feature` | 13 | Yeterli bakiyeyle çekim, tam bakiye, bakiyeden fazlası, sıfır/negatif tutar (Outline), günlük limit dolana kadar / aşan çekim (Outline, STANDARD ve PREMIUM), önceki günün çekimleri, dondurulmuş hesap | 9 ✓, 4 ✗ (H-02, H-05, H-11, H-10) |
| `transfer.feature` | 10 | İki aktif hesap arasında transfer, bakiyenin tamamı, bakiyeden fazlası, sıfır/negatif tutar, dondurulmuş kaynak / hedef, aynı hesap, var olmayan hesap, transferin günlük çekim limitine sayılmaması | 8 ✓, 2 ✗ (H-03, H-04) |
| `hesap_durumu.feature` | 12 | §4.2 durum geçiş tablosunun 11 satırı iki Scenario Outline ile (izin verilen / reddedilen geçişler) | 8 ✓, 4 ✗ (H-07 ×3, H-08) |
| `faiz.feature` | 9 | Faiz örnekleri (Outline: 3 tam TL + 3 kuruşlu. 5'i gereksinimdeki örnek tablosundan, PREMIUM 2.400 TL ek), faiz kaydının işlem geçmişine düşmesi, FROZEN/CLOSED hesaba faiz uygulanmaması | 6 ✓, 3 ✗ (H-06 ×3) |
| `islem_gecmisi.feature` | 7 | En yeniden en eskiye sıralama, hesap açma ve durum değişikliklerinin kayıt oluşturmaması, her durumda sorgulanabilme (Outline), var olmayan hesap, reddedilen yatırma/çekmenin FAILED kaydı | 5 ✓, 2 ✗ (H-09 ×2) |
| `ornek_senaryo.feature` (örnek) | 2 | Para yatırma örnekleri, değiştirilmedi | 2 ✓ |
| **Toplam** | **64** | | **48 ✓, 16 ✗** |

`SenaryoBaglami` hesapları, önceki bakiyeleri ve oluşan istisnayı her senaryo için ayrı tutar. `OrtakAdimlar` paylaşılan hazırlıkları ve kontrolleri yürütür. Aşağıdaki senaryo H-02’yi gösterir.

```gherkin
@hata
Scenario: Bakiyenin tamamı çekilebilmeli
  # R-3.4: bakiyenin tamamı çekilebilir, çekim sonrası bakiye 0 olabilir. Rapor: H-02
  Given STANDARD türünde aktif bir hesap var ve bakiyesi 1000 TL
  When hesaptan 1000 TL çekilir
  Then işlem başarılı olmalı
  And hesabın bakiyesi 0 TL olmalı
```

Faiz senaryosunda yalnızca kuruşlu sonuçların bulunduğu örnek grubu hata etiketi taşır. Tam TL ile sonuçlanan örnekler ana çalışmada kalır.

## 6. Entegrasyon ve API Testleri

İki denetleyici için 40 MockMvc testi hazırlandı. Bunların 35’i geçti ve 5’i bilinen hataları gösterdi. Postman koleksiyonu ise çalışan sunucuya gerçek HTTP istekleri gönderdi. Koleksiyonda 7 klasör ve hazırlık adımları dahil 67 istek bulunur.

### 6.1 Postman koleksiyonu

Newman ile 10 Aralık 2026’da kaydedilen sonuçlar aşağıdadır. Yerelde 47 + 20 = **67 istek**, canlı serviste 42 + 20 = **62 istek** çalıştırıldı.

*Tablo 6.1. Postman koleksiyonunun Newman ile çalıştırılması*

| Ortam | Klasörler | İstek | Kontrol (`pm.test`) | Başarısız kontrol | Ort. yanıt süresi |
|-------|-----------|------:|--------------------:|------------------:|------------------:|
| Yerel (`localhost:8080`) | 1 – 6 | 47 | 149 | 0 | 10 ms |
| Yerel | 7 – Bilinen hatalar | 20 | 44 | 14 (12 `[HATA]` isteği) | 5 ms |
| Canlı servis | 1 – 5 | 42 | 135 | 0 | 179 ms |
| Canlı servis | 7 – Bilinen hatalar | 20 | 44 | 14 (12 `[HATA]` isteği) | 189 ms |

Altıncı klasör iki hesap açma ve üç yükseltme isteği içerir. Yükseltme özelliği canlı sürümde bulunmadığından bu beş istek canlı koşunun kapsamı dışında bırakıldı.

### Durum, süre ve veri paylaşımı

[Koleksiyon](postman/bankaccount.postman_collection.json) sunucu için `{{baseUrl}}` değişkenini kullanır. Hesap numaraları `pm.environment.set` ile saklanır. Her istekte durum kodu ve iki saniyelik süre eşiği, seçili isteklerde de JSON alanları denetlendi.

Klasörler belirli bir sırayla çalışır. İlk beş klasör ortak bir hesap akışını izler. Yedinci klasörde H-01, H-04 ve H-06 aynı hesabı kullanır. H-03 transferinde bu hesap gönderen, H-08 ve H-10’da kullanılan dondurulmuş hesap ise alıcıdır. Bu nedenle her isteğin tamamen bağımsız olduğu varsayılamaz.

### Canlı kabul ve keşif kapsamı

Canlı ortamda 12 işlevsel sapma yerel sonuçlarla eşleşti. Önceki tarihli işlem gerektiren H-11, WB-02 ve BDD senaryosuyla doğrulandı. Eş zamanlılığa bağlı H-14 ve H-15 bölüm 7’de incelenmiştir. Yalnızca canlı ortama özgü olduğu doğrulanan bir bulgu yoktur.

### 6.1.1 Hesap, yatırma ve çekme istekleri

*Tablo 6.2. Hesap açma, sorgulama, para yatırma ve çekme*

| Test ID | Metot | Endpoint | İstek | Beklenen Kod | Gerçekleşen (yerel / canlı) | Sonuç |
|---------|-------|----------|-------|:------------:|:---------------------------:|:-----:|
| API-01 | POST | `/api/accounts` | STANDARD, 1.000 TL | 201 | 201 / 201 | ✓ |
| API-02 | POST | `/api/accounts` | Alıcı hesap, 500 TL | 201 | 201 / 201 | ✓ |
| API-03 | POST | `/api/accounts` | Bakiye gönderilmeden (→ 0,00) | 201 | 201 / 201 | ✓ |
| API-04 | POST | `/api/accounts` | PREMIUM, 2.400 TL | 201 | 201 / 201 | ✓ |
| API-05 | GET | `/api/accounts` | Tüm hesaplar | 200 | 200 / 200 | ✓ |
| API-06 | GET | `/api/accounts/{hesapNo}` | Hesap bilgisi | 200 | 200 / 200 | ✓ |
| API-07 | POST | `/api/accounts` | Boş sahip adı | 400 | 400 / 400 | ✓ |
| API-08 | POST | `/api/accounts` | Tür `GOLD` | 400 | 400 / 400 | ✓ |
| API-09 | POST | `/api/accounts` | Bozuk JSON | 400 | 400 / 400 | ✓ |
| API-10 | DELETE | `/api/accounts` | Desteklenmeyen metot | 405 | 405 / 405 | ✓ |
| API-11 | POST | `/api/accounts/{hesapNo}/deposit` | 500 TL | 200 | 200 / 200 | ✓ |
| API-12 | POST | `/api/accounts/{hesapNo}/deposit` | `amount` alanı yok | 400 | 400 / 400 | ✓ |
| API-13 | POST | `/api/accounts/{hesapNo}/deposit` | Negatif tutar | 400 | 400 / 400 | ✓ |
| API-14 | POST | `/api/accounts/{hesapNo}/deposit` | STANDARD 10.000,01 TL | 422 | 422 / 422 | ✓ |
| API-15 | POST | `/api/accounts/0000000000/deposit` | Olmayan hesap | 404 | 404 / 404 | ✓ |
| API-16 | POST | `/api/accounts/{hesapNo}/withdraw` | 200 TL | 200 | 200 / 200 | ✓ |
| API-17 | POST | `/api/accounts/{hesapNo}/withdraw` | Bakiyeden fazla (5.000 TL) | 422 | 422 / 422 | ✓ |
| API-18 | POST | `/api/accounts/{hesapNo}/withdraw` | Negatif tutar | 400 | 400 / 400 | ✓ |
| API-19 | POST | `/api/accounts/0000000000/withdraw` | Olmayan hesap | 404 | 404 / 404 | ✓ |
| API-20 | GET | `/api/accounts/{hesapNo}` | Reddedilen istekler bakiyeyi değiştirmemiş (G-4) | 200 | 200 / 200 | ✓ |

API-10, hesap listesi yoluna desteklenmeyen DELETE metodunun gönderilmesini sınar. GET ile listeleme için API referansında bir olumsuz girdi tanımlanmamıştır.

### 6.1.2 Faiz, transfer ve hesap durumu

*Tablo 6.3. Faiz, transfer, hesap durumu ve tür yükseltme*

| Test ID | Metot | Endpoint | İstek | Beklenen Kod | Gerçekleşen (yerel / canlı) | Sonuç |
|---------|-------|----------|-------|:------------:|:---------------------------:|:-----:|
| API-21 | POST | `/api/accounts/{premiumNo}/interest` | PREMIUM 2.400 TL → faiz 10 TL | 200 | 200 / 200 | ✓ |
| API-22 | GET | `/api/accounts/{hesapNo}/transactions` | Geçmiş, en yeni önce | 200 | 200 / 200 | ✓ |
| API-23 | GET | `/api/transactions/{hesapNo}` | Geçmiş (alternatif yol) | 200 | 200 / 200 | ✓ |
| API-24 | GET | `/api/accounts/0000000000/transactions` | Olmayan hesap | 404 | 404 / 404 | ✓ |
| API-25 | GET | `/api/transactions/0000000000` | Olmayan hesap (alternatif yol) | 404 | 404 / 404 | ✓ |
| API-26 | POST | `/api/transactions/transfer` | 300 TL | 200 | 200 / 200 | ✓ |
| API-27 | GET | `/api/accounts/{aliciNo}` | Alıcı bakiyesi 800 TL | 200 | 200 / 200 | ✓ |
| API-28 | GET | `/api/accounts/{hesapNo}` | Gönderen bakiyesi 1.000 TL | 200 | 200 / 200 | ✓ |
| API-29 | POST | `/api/transactions/transfer` | `toAccount` alanı yok | 400 | 400 / 400 | ✓ |
| API-30 | POST | `/api/transactions/transfer` | Tutar 0 | 400 | 400 / 400 | ✓ |
| API-31 | POST | `/api/transactions/transfer` | Olmayan alıcı | 404 | 404 / 404 | ✓ |
| API-32 | POST | `/api/transactions/transfer` | Bakiyeden fazla | 422 | 422 / 422 | ✓ |
| API-33 | POST | `/api/accounts/{aliciNo}/freeze` | ACTIVE → FROZEN | 200 | 200 / 200 | ✓ |
| API-34 | POST | `/api/accounts/{aliciNo}/deposit` | FROZEN hesaba yatırma | 409 | 409 / 409 | ✓ |
| API-35 | POST | `/api/accounts/{aliciNo}/interest` | FROZEN hesaba faiz | 409 | 409 / 409 | ✓ |
| API-36 | POST | `/api/transactions/transfer` | FROZEN hesaptan transfer | 409 | 409 / 409 | ✓ |
| API-37 | POST | `/api/accounts/{aliciNo}/unfreeze` | FROZEN → ACTIVE | 200 | 200 / 200 | ✓ |
| API-38 | POST | `/api/accounts/{aliciNo}/unfreeze` | ACTIVE hesabı çözme | 409 | 409 / 409 | ✓ |
| API-39 | GET | `/api/accounts/{aliciNo}` | Reddedilenler bakiyeyi değiştirmemiş (800 TL) | 200 | 200 / 200 | ✓ |
| API-40 | POST | `/api/accounts/{kapanacakNo}/close` | Bakiyesi 0 olan hesap → CLOSED | 200 | 200 / 200 | ✓ |
| API-41 | POST | `/api/accounts/{kapanacakNo}/close` | Kapalı hesabı tekrar kapatma | 409 | 409 / 409 | ✓ |
| API-42 | POST | `/api/accounts/{kapanacakNo}/freeze` | Kapalı hesabı dondurma | 409 | 409 / 409 | ✓ |
| API-43 | POST | `/api/accounts/{yukseltNo}/upgrade` | Bakiye tam 1.000 TL → PREMIUM (TDD) | 200 | 200 / — | ✓ |
| API-44 | POST | `/api/accounts/{yukseltAltNo}/upgrade` | Bakiye 999,99 TL (TDD) | 422 | 422 / — | ✓ |
| API-45 | POST | `/api/accounts/{yukseltNo}/upgrade` | Zaten PREMIUM (TDD) | 409 | 409 / — | ✓ |

API-43–45 öncesinde açılan iki STANDARD hesabın bakiyeleri 1.000 TL ve 999,99 TL’dir. Hazırlıklar istek sayısına dahildir. Çizgi, canlıda çalıştırılmayan isteği gösterir.

### 6.1.3 Bilinen hataların HTTP sonuçları

Yedinci klasördeki 20 isteğin sekizi hazırlıktır. Kalan 12 istekte toplam 14 doğrulama başarısız oldu. Aşağıdaki sonuçlar hem yerel hem canlı koşu için geçerlidir.

*Tablo 6.4. Bilinen hataları gösteren Postman istekleri*

| İstek | Metot | Endpoint | Beklenen | Gerçekleşen (yerel = canlı) | Sonuç |
|-------|-------|----------|----------|-----------------------------|:-----:|
| [HATA H-01] 0 TL yatırma | POST | `/api/accounts/{hata1No}/deposit` | 400 | 200, işlem kabul edildi | ✗ H-01 |
| [HATA H-04] Aynı hesaba transfer | POST | `/api/transactions/transfer` | 400 | 200 | ✗ H-04 |
| [HATA H-06] Faiz: 1.000 × %3 / 12 | POST | `/api/accounts/{hata1No}/interest` | 200, bakiye 1.002,50 | 200, bakiye 1.002,00 | ✗ H-06 |
| [HATA H-02] Bakiyenin tamamını çekme | POST | `/api/accounts/{hata2No}/withdraw` | 200, bakiye 0 | 422 | ✗ H-02 |
| [HATA H-05] PREMIUM günlük toplam tam 20.000 | POST | `/api/accounts/{hata3No}/withdraw` | 200 | 422 | ✗ H-05 |
| [HATA H-07] Bakiyesi olan hesabı kapatma | POST | `/api/accounts/{hata4No}/close` | 409 | 200, hesap CLOSED | ✗ H-07 |
| [HATA H-08] FROZEN hesabı tekrar dondurma | POST | `/api/accounts/{hata5No}/freeze` | 409 | 200 | ✗ H-08 |
| [HATA H-10] FROZEN hesaptan çekim | POST | `/api/accounts/{hata5No}/withdraw` | 409 | 200 | ✗ H-10 |
| [HATA H-03] FROZEN hesaba transfer | POST | `/api/transactions/transfer` | 409 | 200 | ✗ H-03 |
| [HATA H-09] Reddedilen çekimin FAILED kaydı | GET | `/api/accounts/{hata6No}/transactions` | 200, WITHDRAWAL / FAILED kaydı var | 200, kayıt yok | ✗ H-09 |
| [HATA H-12] Negatif başlangıç bakiyesi | POST | `/api/accounts` | 400 | 201, hesap açıldı | ✗ H-12 |
| [HATA H-13] Olmayan hesabı sorgulama | GET | `/api/accounts/0000000000` | 404 | 200, boş gövde | ✗ H-13 |

H-06 ve H-09’da HTTP 200 alınmasına rağmen JSON içeriği beklenenden farklıdır. Birincisinde faiz hesabı, ikincisinde işlem geçmişi hatalıdır.

Tablodaki durumlar farklı katmanlarda farklı verilerle de sınandı. H-02’de Postman bakiyesi 500 TL, BVA-05 bakiyesi 1.000 TL’dir. H-05’te Postman tek seferde 20.000 TL çekmeyi, BVA-09 ise 15.000 TL ve 5.000 TL’lik iki çekimi sınar. H-03 ve H-04’te Postman 100 TL, Bölüm 9’daki örnekler 300 TL aktarır. H-07’de Postman 100 TL, Bölüm 9’daki örnek 500 TL bakiyeli hesabı kapatır. Sonuç her iki veri grubunda da aynıdır.

### 6.2 MockMvc entegrasyon testleri

MockMvc, denetleyici, servis ve H2 veritabanını aynı uygulama bağlamında çalıştırdı. IT-01–30 hesap işlemlerine, IT-31–40 transfer ve geçmiş işlemlerine aittir. Yükseltme için iki HTTP testi TDD sınıfındadır.

*Tablo 6.5. HTTP işlemlerine göre MockMvc testleri*

| Endpoint | Başarılı istek | Hatalı istek(ler) | `@Tag("hata")` |
|----------|----------------|-------------------|----------------|
| `POST /api/accounts` | IT-02 (201, 10 haneli numara, ACTIVE) | IT-04 boş ad 400, IT-05 tür `GOLD` 400, IT-06 bozuk JSON 400 | IT-07: negatif bakiye 201 (H-12) |
| `GET /api/accounts` | IT-08 (200, yeni hesap listede) | IT-09 `DELETE` 405 | |
| `GET /api/accounts/{no}` | IT-10 (200, tüm alanlar) | — | IT-01: olmayan hesap 200 (H-13) |
| `POST /api/accounts/{no}/deposit` | IT-03 (200, bakiye 1.500) | IT-11 alan eksik 400, IT-12 negatif 400, IT-13 olmayan hesap 404, IT-14 FROZEN 409, IT-15 limit 422 | IT-16: 0 TL 200 (H-01) |
| `POST /api/accounts/{no}/withdraw` | IT-17 (200, bakiye 800) | IT-18 yetersiz bakiye 422, IT-19 günlük limit 422, IT-20 olmayan hesap 404 | |
| `POST /api/accounts/{no}/freeze` | IT-21 (ACTIVE → FROZEN) | IT-22 CLOSED 409 | |
| `POST /api/accounts/{no}/unfreeze` | IT-23 (FROZEN → ACTIVE) | IT-24 ACTIVE 409 | |
| `POST /api/accounts/{no}/close` | IT-25 (bakiye 0 → CLOSED) | IT-26 zaten CLOSED 409 | |
| `POST /api/accounts/{no}/interest` | IT-27 (12.000 → 12.030) | IT-28 FROZEN 409 | |
| `GET /api/accounts/{no}/transactions` | IT-29 (2 kayıt, en yeni önce) | IT-30 olmayan hesap 404 | |
| `POST /api/transactions/transfer` | IT-31 (200, iki bakiye) | IT-32 alıcı eksik 400, IT-33 tutar 0 400, IT-34 olmayan alıcı 404, IT-35 FROZEN gönderen 409, IT-36 yetersiz bakiye 422 | IT-37: aynı hesap 200 (H-04), IT-38: FROZEN alıcı 200 (H-03) |
| `GET /api/transactions/{no}` | IT-39 (iki hesapta TRANSFER kaydı) | IT-40 olmayan hesap 404 | |
| `POST /api/accounts/{no}/upgrade` (TDD) | TDD-06 (200, PREMIUM) | TDD-07 (999,99 TL → 422) | |

### 6.3 Gözlemler

Seçili işlemlerde hesap yeniden sorgulanarak kalıcı bakiye veya durum denetlendi. IT-23 gibi bazı testlerde doğrudan yanıt gövdesi kontrol edildi. Hata yanıtlarında durum kodu, hata, mesaj, yol ve zaman alanları örnekler üzerinden doğrulandı.

H-13’te bulunamayan hesabın boş gövdeli 200 yanıtı üretmesi denetleyicide gerçekleşti. Servisi doğrudan çağıran testler bu yolu kullanmadığından sapma IT-01’de saptandı.

## 7. Performans Testi Sonuçları

Apache JMeter 5.6.3 ile ölçülen canlı servis ve yerel uygulama ayrı koşular olarak değerlendirildi. Hazırlıkta A ve B hesaplarına 100.000’er TL, üçüncü senaryonun C hesabına 1.000 TL tanımlandı. Gruplar sırayla çalıştırıldı.

### 7.1 Test Planı

*Tablo 7.1. JMeter kullanıcı grupları ve işlem sayıları*

| Senaryo | Kullanıcı | Süre veya tekrar | İşlem ve denetim |
|---|---:|---|---|
| S1 | 50 | 60 sn | Her kullanıcı ayrı hesapta 100 TL yatırır ve bakiye sorgular. Kullanıcılar 10 saniyede devreye girer. İstekler arasında 300–700 ms beklenir. |
| S2 | 20 | 25 çift | A → B ve B → A yönlerinde 10 TL aktarılır. 1.000 transferden sonra toplam ve A’nın işlem geçmişi karşılaştırılır. |
| S3 | 50 | 20 | Ortak C hesabına 1.000 kez 10 TL yatırılır. Bakiye, başarılı yanıtlar ve işlem geçmişiyle ayrı ayrı karşılaştırılır. |

### 7.2 Canlı Serviste Ölçülen Değerler

*Tablo 7.2. Canlı serviste yanıt süresi, istek hızı ve hata oranı*

| İşlem | Kullanıcı | İstek | Ort. ms | p90 ms | İstek/sn | Hata % |
|---|---:|---:|---:|---:|---:|---:|
| S1 · Hesap açma | 50 | 50 | 248,20 | 273,90 | 4,95 | 0,00 |
| S1 · Yatırma | 50 | 2.215 | 116,11 | 134,00 | 37,62 | 0,00 |
| S1 · Sorgu | 50 | 2.191 | 114,01 | 129,80 | 37,67 | 0,00 |
| S2 · A → B | 20 | 500 | 128,71 | 159,00 | 75,26 | 1,80 |
| S2 · B → A | 20 | 500 | 121,36 | 142,00 | 76,77 | 2,60 |
| S3 · Ortak hesaba yatırma | 50 | 1.000 | 123,21 | 144,90 | 355,11 | 0,00 |
| **Tüm örnekler** | — | **6.464** | **119,17** | **138,00** | **88,20** | **0,40** |

Toplama üç hazırlık ve beş son kontrol isteği dahildir. 26 başarısız örneğin 22’si transferlerdeki HTTP 500 yanıtları, dördü bakiye kontrolleridir. p90, yanıtların %90’ının tamamlandığı süre eşiğidir. Her satırdaki hız kendi ölçüm aralığına aittir.

**Ölçüm yöntemi.** Her senaryo için yanıt süresi, istek hızı ve başarısız örnek oranı kaydedilmiştir. Transferlerde iki hesabın toplamı ve A hesabının geçmişi, ortak hesaba yatırmalarda ise C hesabının bakiyesi hem başarılı yanıt sayısıyla hem de işlem kayıtlarıyla karşılaştırılmıştır.

### 7.3 Canlı ve yerel sonuçların karşılaştırılması

![Canlı JMeter ölçümünün istatistik tablosu](img/jmeter-canli-istatistik.png)

*Şekil 7.1. Canlı servisin 10 Aralık 2026 tarihli JMeter istatistikleri*

[Üç senaryolu plan](../performans/bankaccount-yuk-testi.jmx) ile alınan iki ölçümde CSV kayıtları ve JMeter istatistikleri eşleşti. Her iki ölçümde de dört tutarlılık kontrolü başarısız oldu.

*Tablo 7.3. Aynı planla yürütülen iki ölçümün sonuçları*

| Ortam | Örnek | Ort. ms | p90 ms | İstek/sn | Başarısız |
|---|---:|---:|---:|---:|---:|
| [Canlı CSV](../performans/sonuclar/canli/sonuclar.csv) · [HTML](../performans/sonuclar/canli/html/index.html) | 6.464 | 119,17 | 138 | 88,20 | 26 (%0,40) |
| [Yerel CSV](../performans/sonuclar/yerel-karsilastirma/sonuclar.csv) · [HTML](../performans/sonuclar/yerel-karsilastirma/html/index.html) | 7.401 | 2,92 | 5 | 119,09 | 169 (%2,28) |

[İlk yerel ölçüm](../performans/sonuclar/sonuclar.csv) yalnız S1 ve S2 kapsamındadır. Bu koşudaki 6.487 örnekten 259’u başarısız oldu. Bunların 257’si transferlerdeki HTTP 500 yanıtları, ikisi ilk planın iki bakiye kontrolüdür. [Ayrıntılı sonuçlar](../performans/sonuclar/OZET.md) üç ölçümü ayrı gösterir.

### 7.4 Yanıt süresi ve bakiye tutarlılığı

![Canlı işlemlerin ortalama ve p90 yanıt süreleri](img/jmeter-canli-sureler.svg)

*Şekil 7.2. Canlı serviste ortalama ve 90. yüzdelik yanıt süreleri (ms)*

S1’de 4.456 istek hatasız tamamlandı. Bu yükte belirgin bir darboğaz gözlenmedi. Ağ ve sunucu işlem süreleri ayrı ölçülmediğinden yanıt süresi farkı tek bir nedene bağlanamaz.

![Canlı ölçümde zamana göre ortalama yanıt süresi ve istek sayısı](img/jmeter-canli-zaman.svg)

*Şekil 7.3. Canlı ölçümde saniyelik ortalama yanıt süresi ve saniyedeki istek sayısı. Grafik, [canlı CSV](../performans/sonuclar/canli/sonuclar.csv) kayıtlarından üretilmiştir.*

Kullanıcıların devreye girdiği ilk on saniyede S1’in saniyelik ortalama yanıt süresi 124–159 ms arasında değişmiştir. Tüm kullanıcılar etkinleştikten sonra saniyede yaklaşık 80 istek işlenmiş ve ortalama süre 108–128 ms aralığında kalmıştır. S2’nin ilk saniyesinde ortalama 167 ms, S3’ün ilk saniyesinde 241 ms ölçülmüş, sonraki saniyelerde süreler 112–134 ms aralığına inmiştir. Ölçüm boyunca istek sayısının arttığı dönemlerde kalıcı bir süre artışı gözlenmemiştir. Grup başlangıçlarındaki kısa süreli artışın nedeni bu ölçümle ayırt edilememektedir.

*Tablo 7.4. Transfer sonrası hesap bakiyeleri ve işlem geçmişi karşılaştırması (TL)*

| S2 koşusu | A | B | A + B | Geçmişe göre A | A farkı |
|---|---:|---:|---:|---:|---:|
| Yerel 1 · ilk plan | 100.070 | 100.000 | 200.070 | 99.850 | +220 |
| Yerel 2 · ilk plan, kısa S1 | 100.170 | 100.010 | 200.180 | 100.580 | −410 |
| Yerel 3 · ilk plan, kısa S1 | 99.910 | 100.090 | 200.000 | 100.240 | −330 |
| Yerel 4 · üç senaryolu plan | 99.960 | 100.090 | 200.050 | 99.930 | +30 |
| Canlı · üç senaryolu plan | 100.130 | 100.080 | 200.210 | 99.960 | +170 |

Yerel 2 ve 3’te S1 bir kullanıcı ve bir saniyeyle kısaltılmış, S2 değiştirilmemiştir. Yerel 4, canlı servisle aynı planın kullanıldığı karşılaştırma koşusudur. A + B toplamı beş koşunun dördünde beklenen 200.000 TL’den saptı. A’nın bakiyesi beş koşunun tamamında işlem geçmişiyle uyuşmadı. Üçüncü koşuda toplam doğruyken A hesabında 330 TL eksik vardı.

S3’te 1.000 başarılı yanıt ve 1.000 işlem kaydı için beklenen C bakiyesi 11.000 TL’dir. Canlıda 7.500 TL, yerelde 2.750 TL ölçüldü. Farklar sırasıyla 3.500 TL ve 8.250 TL’dir. Canlıda yatırılan tutarın %35’i bakiyeye yansımadı.

Yanıt süresi değerlendirilirken ilk senaryodaki 300–700 ms bekleme aralığı dikkate alınmalıdır. Canlı ortamda saniyede yaklaşık 38 para yatırma ve 38 bakiye sorgulama isteği işlenmiştir. Bu hızlar, kullanılan yük profiline aittir. Servisin en yüksek işlem kapasitesi bu koşuyla belirlenemez.

## 8. CI/CD Pipeline

[GitHub Actions iş akışı](../.github/workflows/ci.yml) main ve develop dallarına gönderimlerde ve bu dalları hedefleyen birleştirme isteklerinde Java 17 ile çalışır. [22 numaralı çalışmada](https://github.com/BaharGunal/bil002-bankaccount--24010903040-/actions/runs/48518779822) Checkstyle 7 saniye, derleme 3 saniye, ana testler 15 saniye, hata testleri 11 saniye sürmüştür. Toplam süre 55 saniyedir.

![GitHub Actions: commit 64a894a çalışması, durum Success](img/ci-pipeline.png)

*Şekil 8.1. GitHub Actions üzerinde 64a894a sürümünün 22 numaralı çalışması*

Ekrandaki Annotations uyarısı, ayrı yürütülen hata testlerinin çıkış kodundan kaynaklanmaktadır. Hata grubunun `continue-on-error` ayarı bu adımın başarısızlığına izin verir. `always()` ile tanımlı rapor adımları önceki sonuçtan bağımsız yürütülür. Postman ve JMeter ayrı çalıştırılmıştır.

### 8.1 Hata etiketli testlerin özeti

22 numaralı çalışmanın Summary alanından aktarılan sonuç aşağıdadır.

> **Bulunan hata testleri (@hata)**  
> Toplam 36 · Hatayı yakalayan 36 · Geçen 0

*Tablo 8.1. Hata etiketli vakaların test sınıflarına göre dağılımı*

| Test sınıfı / dosya | `@hata` testi | Kırmızı |
|---------------------|--------------:|--------:|
| `AccountServiceBlackBoxTest` (kara kutu) | 13 | 13 |
| `AccountServiceWhiteBoxTest` (beyaz kutu) | 2 | 2 |
| `AccountControllerIntegrationTest` | 3 | 3 |
| `TransactionControllerIntegrationTest` | 2 | 2 |
| Cucumber (`@hata` senaryoları, 6 feature) | 16 | 16 |
| **Toplam** | **36** | **36** |

134 etiketsiz vakanın tümü geçti. Bir bulgu farklı katmanlarda veya parametrelerle tekrar üretilebildiği için 36 işaretli vaka 13 işlevsel bulguya karşılık gelir. Yük testi bulguları bu sayıya katılmadı.

### Çalıştırma ve yorumlama

```bash
mvn checkstyle:check
mvn test -DexcludedGroups=hata
mvn test -Dgroups=hata
```

İlk iki komutun başarılı olması beklenir. Son komut bilinen hataların sürdüğünü kontrol eder. Bu grupta geçen bir vaka varsa uygulamanın davranışı ve test koşulları yeniden incelenmelidir.

[24 numaralı çalışma](https://github.com/BaharGunal/bil002-bankaccount--24010903040-/actions/runs/48562921118) dahil incelenen 24 çalışmanın her biri başarılıdır. Ana testlerden sonra hata etiketli grubun sonuçları ayrı toplanır. Böylece beklenen başarısızlıklar ana gruptaki gerilemeleri gizlemez.

### İş akışının ürettiği raporlar

*Tablo 8.2. GitHub Actions iş akışında tanımlı rapor dosyaları*

| Çıktı | Kaynak dizin veya dosya | İçerik |
|---|---|---|
| `jacoco-report` | `target/site/jacoco/` | Paket, sınıf ve metot düzeyindeki kapsam değerleri |
| `surefire-reports` | `target/test-results/` | Ana test grubu ve hata etiketli testlerin XML sonuçları |
| `checkstyle-report` | `target/checkstyle-result.xml` | Kaynak kodun biçim kurallarına uygunluk sonuçları |

Örneğin H-10 için testin nasıl sonuçlandığı Surefire kaydından, ilgili çekim metodunda hangi dalların çalıştığı ise JaCoCo raporundan incelenebilir.

## 9. Bulunan Hatalar

Toplam 15 bulgu, etkilerine göre 3 kritik, 6 yüksek, 5 orta ve 1 düşük düzeyde sınıflandırıldı. H-15, eş zamanlı çalışmada gözlenen güvenilirlik sorunu olarak ayrıca değerlendirilmiştir.

Etki düzeyleri şu ölçütlere göre belirlenmiştir. Kritik düzey, müşterinin bakiyesini doğrudan değiştiren veya paraya erişimi riske sokan sapmaları kapsar. Yüksek düzey, yasaklanmış bir işleme izin verilmesini ya da geçerli bir işlemin tamamlanamamasını ifade eder. Orta düzey, sınır değerlerde yanlış davranışı ve yanlış hata kodunu, düşük düzey ise bakiyeyi etkilemeyen kayıt eksikliğini gösterir.

*Tablo 9.1. Bulguların gereksinim ve etki düzeyine göre dağılımı*

| Hata No | Açıklama | İlgili kural | Hangi Teknikle Bulundu | Etki Seviyesi |
|---------|----------|-------------------------|------------------------|---------------|
| H-01 | 0 TL para yatırma kabul ediliyor | R-2.2, R-2.7, G-4, §6–7 | EP, BVA | Orta |
| H-02 | Bakiyenin tamamı çekilemiyor | R-3.4 | BVA | Orta |
| H-03 | Dondurulmuş (FROZEN) hesaba transfer yapılabiliyor | R-4.3, §4.3 | Karar tablosu | Yüksek |
| H-04 | Hesap kendi kendisine para transfer edebiliyor | R-4.4, §7 | Karar tablosu | Yüksek |
| H-05 | PREMIUM hesapta günlük sınır olan 20.000 TL reddediliyor | Bölüm 3, R-3.5 | BVA | Orta |
| H-06 | Aylık faizin kuruş kısmı siliniyor | R-8.3 | EP | **Kritik** |
| H-07 | Bakiyesi olan hesap kapatılabiliyor | R-7.2, §4.2 | Durum geçişi | **Kritik** |
| H-08 | Zaten dondurulmuş hesap tekrar dondurulabiliyor | R-5.1, §4.2 | Durum geçişi | Orta |
| H-09 | Reddedilen yatırma/çekme denemeleri FAILED olarak kaydedilmiyor | R-2.7, R-3.8, Bölüm 6 | EP | Düşük |
| H-10 | Dondurulmuş hesaptan para çekilebiliyor | R-3.3, §4.3 | Beyaz kutu (kod incelemesi) | Yüksek |
| H-11 | Önceki günlerin çekimleri günlük limite sayılıyor | Bölüm 3, R-3.5, G-6 | Beyaz kutu | Yüksek |
| H-12 | Negatif başlangıç bakiyesiyle hesap açılabiliyor | R-1.4, §7 | BDD | Yüksek |
| H-13 | Bulunamayan hesap için boş gövdeli HTTP 200 yanıtı dönüyor | R-10.2, §7, G-3 | API / entegrasyon | Orta |
| H-14 | Eş zamanlı transfer ve yatırmalarda bakiye değişiklikleri kayboluyor | G-5, R-4.6, R-2.5 | Performans | **Kritik** |
| H-15 | Ters yönlü eş zamanlı transferlerde HTTP 500 | §7, R-4.6 bağlamı | Performans | Yüksek |

Ayrıntılarda `{A}` ve `{B}` yeni hesap numaralarını gösterir. Aksi belirtilmedikçe hesaplar `POST /api/accounts` ile STANDARD türünde, belirtilen açılış bakiyesiyle oluşturulur. Örnek gövde `{"ownerName":"Test","accountType":"STANDARD","initialBalance":1000}` biçimindedir.

#### H-01 · 0 TL para yatırma kabul ediliyor

| Alan | Açıklama |
|------|----------|
| İhlal edilen gereksinim | R-2.2, R-2.7, G-4 ve §6–7. Var olan hesapta sayısal tutar sıfır olduğunda işlem reddedilmeli ve başarısız deneme kaydedilmelidir. |
| Yeniden üretme adımları | 1) Hesap aç (1.000 TL) → `{A}`<br>2) `POST /api/accounts/{A}/deposit` gövde `{"amount": 0}`<br>3) `GET /api/accounts/{A}/transactions` ile geçmişi kontrol et. |
| Beklenen | HTTP 400. Bakiye 1.000 TL ve durum ACTIVE kalır. `DEPOSIT / FAILED` kaydında `amount=0` ve `balanceAfter=1000` bulunur. |
| Gerçekleşen | `200 OK`. İşlem kabul ediliyor ve geçmişe 0 TL'lik bir DEPOSIT / SUCCESS kaydı düşüyor |
| Kök neden | `AccountService.java:79`: kontrol `amount < 0`, olması gereken `amount <= 0` |
| Yakalayan test | `AccountServiceBlackBoxTest.deposit_sifirMiktar_reddedilmeli` (EP-02), `AccountServiceBlackBoxTest.deposit_sifirTL_sinirDegeri` (BVA-01), `AccountControllerIntegrationTest.deposit_sifirTutar_400Donmeli` (IT-16), Postman `[HATA H-01] 0 TL yatırma` |
| Hangi teknikle bulundu | EP (geçersiz sınıf `amount ≤ 0`) ve BVA (alt sınırın kendisi). API ile tekrar gösterildi |
| Etki seviyesi | **Orta** · sınır değerde yanlış davranış ve yanlış hata kodu. Bakiye değişmiyor, ama anlamsız işlem kaydı oluşuyor |

#### H-02 · Bakiyenin tamamı çekilemiyor

| Alan | Açıklama |
|------|----------|
| İhlal edilen gereksinim | R-3.4 (`amount <= bakiye`. Bakiyenin tamamı çekilebilir, çekim sonrası bakiye 0 olabilir) |
| Yeniden üretme adımları | 1) Hesap aç (1.000 TL) → `{A}`<br>2) `POST /api/accounts/{A}/withdraw` gövde `{"amount": 1000}` |
| Beklenen | `200 OK`, bakiye 0,00 |
| Gerçekleşen | `422 Unprocessable Entity`, mesaj "Yetersiz bakiye". Bakiye 1.000 kalıyor |
| Kök neden | `AccountService.java:200`: `ensureSufficientBalance`'ta `amount >= balance`, olması gereken `amount > balance` |
| Yakalayan test | `AccountServiceBlackBoxTest.withdraw_tamBakiye_cekilebilmeli` (BVA-05), `para_cekme.feature` "Bakiyenin tamamı çekilebilmeli", Postman `[HATA H-02]` |
| Hangi teknikle bulundu | BVA (sınır = bakiyenin tamamı). BVA-06 ile sınırın bir kuruş üstü de kontrol edildi |
| Etki seviyesi | **Orta** · Tek çekimle bakiyenin tamamı alınamıyor. Transfer ayrı bir işlemdir. |

#### H-03 · Dondurulmuş (FROZEN) hesaba transfer yapılabiliyor

| Alan | Açıklama |
|------|----------|
| İhlal edilen gereksinim | R-4.3 (her iki hesap da ACTIVE olmalı), §4.3 (FROZEN hesap para alamaz) |
| Yeniden üretme adımları | 1) Hesap aç (1.000 TL) → `{A}`. Hesap aç (500 TL) → `{B}`<br>2) `POST /api/accounts/{B}/freeze`<br>3) `POST /api/transactions/transfer` gövde `{"fromAccount": "{A}", "toAccount": "{B}", "amount": 300}`<br>4) `GET /api/accounts/{A}` ve `GET /api/accounts/{B}` ile bakiyeleri oku. |
| Beklenen | `409 Conflict`. İki bakiye de değişmez (G-4) |
| Gerçekleşen | `200 OK`. A 700 TL'ye düşüyor, dondurulmuş B 800 TL'ye çıkıyor |
| Kök neden | `AccountService.java:193–197`: `validateTransferParties` yalnızca kaynağın durumunu kontrol ediyor. `target` parametresi hiç kullanılmıyor (PMD `UnusedFormalParameter`, Bölüm 1 #2) |
| Yakalayan test | `AccountServiceBlackBoxTest.transfer_hedefDondurulmus_reddedilmeli` (DT-03), `TransactionControllerIntegrationTest.transfer_aliciDondurulmus_409Donmeli` (IT-38), `transfer.feature` "Dondurulmuş hesaba transfer yapılamamalı", Postman `[HATA H-03]` |
| Hangi teknikle bulundu | Karar tablosu (transfer K3: yalnızca "hedef ACTIVE" koşulu bozuldu). Statik analiz (PMD) aynı kök nedeni gösteriyor |
| Etki seviyesi | **Yüksek** · iş kuralı atlanıyor, yasaklı işleme izin veriliyor. Dondurulmuş (ör. inceleme altındaki) hesaba para girebiliyor |

#### H-04 · Hesap kendi kendisine para transfer edebiliyor

| Alan | Açıklama |
|------|----------|
| İhlal edilen gereksinim | R-4.4 (`fromAccount == toAccount` reddedilir), §7 (aynı hesaba transfer → 400) |
| Yeniden üretme adımları | 1) Hesap aç (1.000 TL) → `{A}`<br>2) `POST /api/transactions/transfer` gövde `{"fromAccount": "{A}", "toAccount": "{A}", "amount": 300}`<br>3) `GET /api/accounts/{A}/transactions` |
| Beklenen | `400 Bad Request`. İşlem kaydı oluşmaz |
| Gerçekleşen | `200 OK`. Bakiye 1.000 kalıyor, ama işlem geçmişine iki TRANSFER / SUCCESS kaydı (giden ve gelen) düşüyor |
| Kök neden | `AccountService.java:193–197`: `validateTransferParties`'te kaynak ile hedefin aynı olup olmadığı kontrol edilmiyor (H-03 ile aynı metot) |
| Yakalayan test | `AccountServiceBlackBoxTest.transfer_ayniHesap_reddedilmeli` (DT-04), `TransactionControllerIntegrationTest.transfer_ayniHesap_400Donmeli` (IT-37), `transfer.feature` "Bir hesaptan aynı hesaba transfer yapılamamalı", Postman `[HATA H-04]` |
| Hangi teknikle bulundu | Karar tablosu (transfer K4: yalnızca "kaynak ≠ hedef" koşulu bozuldu) |
| Etki seviyesi | **Yüksek** · yasaklı işleme izin veriliyor. Bakiye değişmese de işlem geçmişi gerçekte olmamış transferleri gösteriyor |

#### H-05 · PREMIUM hesapta günlük sınır olan 20.000 TL reddediliyor

| Alan | Açıklama |
|------|----------|
| İhlal edilen gereksinim | Bölüm 3 ("limitler kapsayıcıdır": PREMIUM hesaptan bir günde toplam tam 20.000,00 TL çekilebilir), R-3.5 |
| Yeniden üretme adımları | 1) Hesap aç, tür `PREMIUM` (30.000 TL) → `{A}`<br>2) `POST /api/accounts/{A}/withdraw` gövde `{"amount": 15000}` → 200<br>3) `POST /api/accounts/{A}/withdraw` gövde `{"amount": 5000}` |
| Beklenen | `200 OK` (günlük toplam tam 20.000), bakiye 10.000 |
| Gerçekleşen | `422`, "Günlük çekim limiti aşıldı". Bakiye 15.000 kalıyor |
| Kök neden | `AccountService.java:216`: PREMIUM için `total >= 20.000`, olması gereken `total > 20.000`. STANDARD dalı (satır 220) doğru (`>`). STANDARD için tam 5.000 kabul ediliyor (BVA-07 yeşil) |
| Yakalayan test | `AccountServiceBlackBoxTest.withdraw_gunlukLimit_premiumTamSinir_kabul` (BVA-09), `para_cekme.feature` "Günlük limit dolana kadar para çekilebilir" (`@hata` Examples: PREMIUM tam sınır), Postman `[HATA H-05]` |
| Hangi teknikle bulundu | BVA. Limit karar tablosunda K7 sütunu |
| Etki seviyesi | **Orta** · sınır değerde yanlış davranış |

#### H-06 · Aylık faizin kuruş kısmı siliniyor

| Alan | Açıklama |
|------|----------|
| İhlal edilen gereksinim | R-8.3 (aylık faiz kuruşa, yarım yukarı yuvarlanır) |
| Yeniden üretme adımları | 1) Hesap aç (1.000 TL) → `{A}`<br>2) `POST /api/accounts/{A}/interest` |
| Beklenen | Faiz 1.000 × %3 / 12 = 2,50 TL. Bakiye **1.002,50** |
| Gerçekleşen | Faiz 2 TL. Bakiye **1.002,00**. Diğer örnekler: PREMIUM 1.000 TL → 4,17 yerine 4. PREMIUM 2.500,50 TL → 10,42 yerine 10 |
| Kök neden | `AccountService.java:171`: `getBalance().longValue() * annualRate / 100 / 12`. `longValue()` bakiyenin kuruşunu atıyor. İşlem `long` tamsayı bölmesiyle yapıldığı için sonuç tam TL'ye kesiliyor |
| Yakalayan test | `AccountServiceBlackBoxTest.faiz_kurusluSonuc_kurusaYuvarlanmali` (EP-09, 3 parametre), `faiz.feature` "Aktif hesaba aylık faiz eklenir" (`@hata` Examples: kuruşlu örnekler, 3 satır), Postman `[HATA H-06]` |
| Hangi teknikle bulundu | EP: "sonucu tam TL çıkan" (EP-08, yeşil) ve "sonucu kuruşlu çıkan" (EP-09, kırmızı) iki ayrı sınıf olarak test edildi |
| Etki seviyesi | **Kritik** · Kuruşlu faiz örneklerinde müşterinin hesabına eksik tutar ekleniyor. |

#### H-07 · Bakiyesi olan hesap kapatılabiliyor

| Alan | Açıklama |
|------|----------|
| İhlal edilen gereksinim | R-7.2 (bakiye tam olarak 0 olmalı), §4.2 (ACTIVE / FROZEN → close [bakiye ≠ 0] reddedilir) |
| Yeniden üretme adımları | 1) Hesap aç (500 TL) → `{A}`<br>2) `POST /api/accounts/{A}/close`<br>3) `GET /api/accounts/{A}` ile durumu ve bakiyeyi oku. |
| Beklenen | `409 Conflict`. Hesap ACTIVE kalır |
| Gerçekleşen | HTTP 200. Hesap CLOSED durumuna geçti ve 500 TL hesapta kaldı. FROZEN hesapta da kapatma kabul edildi. ACTIVE hesapta 0,01 TL örneği aynı sapmayı gösterdi. |
| Kök neden | `AccountService.java:155–163`: `closeAccount` yalnızca "zaten kapalı mı" diye bakıyor, bakiyeyi kontrol etmiyor |
| Yakalayan test | `AccountServiceBlackBoxTest.hesap_aktifHesapKapatma_bakiyeVarsa_reddedilmeli` (ST-07), `AccountServiceBlackBoxTest.hesap_dondurulmusHesapKapatma_bakiyeVarsa_reddedilmeli` (ST-09), `hesap_durumu.feature` "İzin verilmeyen durum geçişleri reddedilir" (`@hata` Examples), Postman `[HATA H-07]` |
| Hangi teknikle bulundu | Durum geçiş testi (§4.2'nin koşullu satırları) |
| Etki seviyesi | **Kritik** · §4.3 gereği kapalı hesapta çekim ve transfer yasaktır. Kalan tutara erişim riske girer. |

#### H-08 · Zaten dondurulmuş hesap tekrar dondurulabiliyor

| Alan | Açıklama |
|------|----------|
| İhlal edilen gereksinim | R-5.1 (zaten FROZEN olan hesap için reddedilir), §4.2 (FROZEN → freeze reddedilir) |
| Yeniden üretme adımları | 1) Hesap aç (500 TL) → `{A}`<br>2) `POST /api/accounts/{A}/freeze` → 200<br>3) `POST /api/accounts/{A}/freeze` |
| Beklenen | `409 Conflict` |
| Gerçekleşen | `200 OK`. Hesap FROZEN kalıyor, hata dönmüyor |
| Kök neden | `AccountService.java:135`: `freezeAccount` yalnızca CLOSED durumunu reddediyor |
| Yakalayan test | `AccountServiceBlackBoxTest.hesap_dondurulmusHesabiTekrarDondurma_reddedilmeli` (ST-08), `hesap_durumu.feature` "İzin verilmeyen durum geçişleri reddedilir" (`@hata` Examples), Postman `[HATA H-08]` |
| Hangi teknikle bulundu | Durum geçiş testi (geçersiz geçiş satırı) |
| Etki seviyesi | **Orta** · yanlış hata kodu. Durum değişmiyor, ama istemci geçersiz bir işlemin başarılı olduğunu sanıyor |

#### H-09 · Reddedilen yatırma/çekme denemeleri FAILED olarak kaydedilmiyor

| Alan | Açıklama |
|------|----------|
| İhlal edilen gereksinim | R-2.7, R-3.8 ve §6. Mevcut hesapta sayısal tutarla yapılan, iş kuralı nedeniyle reddedilen yatırma veya çekme denemesinde FAILED kaydı oluşmalıdır. |
| Yeniden üretme adımları | 1) Hesap aç (100 TL) → `{A}`<br>2) `POST /api/accounts/{A}/withdraw` gövde `{"amount": 500}` → 422<br>3) `GET /api/accounts/{A}/transactions` |
| Beklenen | Geçmişte 1 kayıt: WITHDRAWAL / FAILED, `amount` 500, `balanceAfter` 100 |
| Gerçekleşen | İşlem geçmişi boş döndü. EP-15, yatırma limitinin aşıldığı örnekte de kayıt oluşmadığını gösterdi. |
| Kök neden | `TransactionService.java:28–30`: `record` durumu her zaman `SUCCESS` yazıyor. `AccountService` `record`'u yalnızca başarılı işlemden sonra çağırıyor (satır 87, 103). Red anında kayıt yazan bir yol yok |
| Yakalayan test | `AccountServiceBlackBoxTest.deposit_reddedilenDeneme_failedKaydiOlusturulmali` (EP-15), `islem_gecmisi.feature` "Reddedilen para çekme denemesi FAILED olarak kayda geçmeli" ve "Reddedilen para yatırma denemesi FAILED olarak kayda geçmeli", Postman `[HATA H-09]` |
| Hangi teknikle bulundu | EP (reddedilen deneme sınıfı) |
| Etki seviyesi | **Düşük** · kayıt eksikliği. Bakiye etkilenmiyor. Yan etki: "FAILED kayıtlar günlük limite sayılmaz" kuralı (EP-06) hiç FAILED kaydı oluşmadığı için kendiliğinden geçiyor ve test edilemiyor |

#### H-10 · Dondurulmuş hesaptan para çekilebiliyor

| Alan | Açıklama |
|------|----------|
| İhlal edilen gereksinim | R-3.3 (hesap ACTIVE olmalı. FROZEN / CLOSED hesaptan çekim reddedilir), §4.3 |
| Yeniden üretme adımları | 1) Hesap aç (1.000 TL) → `{A}`<br>2) `POST /api/accounts/{A}/freeze`<br>3) `POST /api/accounts/{A}/withdraw` gövde `{"amount": 100}` |
| Beklenen | `409 Conflict`. Bakiye 1.000 kalır |
| Gerçekleşen | `200 OK`. Bakiye 900 |
| Kök neden | `AccountService.java:93–99`: `withdraw` metodunda `requireActive(account)` çağrısı yok. `deposit` (satır 82) ve `calculateInterest` (satır 168) bu kontrolü yapıyor |
| Yakalayan test | `AccountServiceWhiteBoxTest.withdraw_dondurulmusHesap_reddedilmeli` (WB-01), `para_cekme.feature` "Dondurulmuş hesaptan para çekilemez", Postman `[HATA H-10]` |
| Hangi teknikle bulundu | Beyaz kutu: kod incelemesinde üç metodun karşılaştırılmasıyla fark edildi, WB-01 ile doğrulandı. Kara kutu aşamasında bu durum için test yazılmamıştı |
| Etki seviyesi | **Yüksek** · iş kuralı atlanıyor. Dondurmanın amacı hesaptan para çıkışını durdurmaktır. Tam da bu işlem engellenmiyor |

#### H-11 · Önceki günlerin çekimleri günlük limite sayılıyor

| Alan | Açıklama |
|------|----------|
| İhlal edilen gereksinim | Bölüm 3 (yalnızca o gün yapılmış başarılı çekimler toplanır, her gün limit sıfırlanır), R-3.5, G-6 |
| Yeniden üretme adımları | API geçmiş tarihli işlem eklemediği için test verisi doğrudan hazırlandı.<br>1) STANDARD hesap aç (10.000 TL)<br>2) Veritabanına bu hesap için **dün** tarihli 5.000 TL'lik WITHDRAWAL / SUCCESS kaydı ekle<br>3) Bugün 1.000 TL çek |
| Beklenen | Kabul (bugünkü toplam 1.000 ≤ 5.000), bakiye 9.000 |
| Gerçekleşen | `LimitExceededException` (HTTP'de 422): dünkü 5.000 TL bugüne sayılıyor |
| Kök neden | `TransactionService.java:42–49`: `getDailyWithdrawalTotal` hesabın tüm zamanlardaki başarılı çekimlerini topluyor. Sorguda (`TransactionRepository.java:17`) tarih koşulu yok |
| Yakalayan test | `AccountServiceWhiteBoxTest.withdraw_oncekiGununCekimleri_limiteSayilmamali` (WB-02), `para_cekme.feature` "Önceki günün çekimleri günlük limite sayılmamalı" |
| Hangi teknikle bulundu | Beyaz kutu: kod okunarak fark edildi. Geçmiş tarihli kayıt hazırlanarak WB-02 ve BDD senaryosuyla doğrulandı |
| Etki seviyesi | **Yüksek** · iş kuralı yanlış uygulanıyor. Günlük limitini bir kez dolduran STANDARD müşteri, sonraki günlerde de hiç para çekemiyor |

#### H-12 · Negatif başlangıç bakiyesiyle hesap açılabiliyor

| Alan | Açıklama |
|------|----------|
| İhlal edilen gereksinim | R-1.4 (`initialBalance` negatifse reddedilir), §7 (negatif başlangıç bakiyesi → 400) |
| Yeniden üretme adımları | `POST /api/accounts` gövde `{"ownerName": "Ayşe Yılmaz", "accountType": "STANDARD", "initialBalance": -100}` |
| Beklenen | `400 Bad Request`. Hesap açılmaz |
| Gerçekleşen | `201 Created`. Bakiyesi −100,00 TL olan ACTIVE bir hesap oluşuyor |
| Kök neden | `AccountService.java:45–52`: `createAccount` başlangıç bakiyesini kontrol etmiyor. `AccountCreateRequest`'te doğrulama anotasyonu, `AccountController.java:35`'te `@Valid` yok |
| Yakalayan test | `hesap_acma.feature` "Negatif başlangıç bakiyesiyle hesap açılışı reddedilmeli", `AccountControllerIntegrationTest.createAccount_negatifBaslangicBakiyesi_400Donmeli` (IT-07), Postman `[HATA H-12]` |
| Hangi teknikle bulundu | BDD: hesap açma kuralları (R-1.1 … R-1.5) tek tek senaryoya dönüştürülünce ortaya çıktı. Kara kutu aşamasında bu sınıf için test yazılmamıştı |
| Etki seviyesi | **Yüksek** · iş kuralı atlanıyor. Sistemde eksi bakiyeli hesap oluşabiliyor. Bakiye tutarlılığı bozuluyor |

#### H-13 · Bulunamayan hesap için boş gövdeli HTTP 200 yanıtı dönüyor

| Alan | Açıklama |
|------|----------|
| İhlal edilen gereksinim | R-10.2 (hesap mevcut değilse 404), §7 (hata gövdesi formatı), G-3 (yanıtlar JSON) |
| Yeniden üretme adımları | `GET /api/accounts/0000000000` (0 ile başlayan numarayı sistem hiç üretmez, bu yüzden hesap kesinlikle yoktur) |
| Beklenen | `404 Not Found` ve §7 formatında hata gövdesi |
| Gerçekleşen | `200 OK`, gövde boş |
| Kök neden | `AccountController.java:48–50`: `findAccount(...).map(ResponseEntity::ok).orElse(ResponseEntity.ok(null))`. Aynı servisin `getAccount` metodu 404'e çevrilen istisnayı fırlatıyor, ama controller onu kullanmıyor |
| Yakalayan test | `AccountControllerIntegrationTest.getAccount_bulunamayan_404Donmeli` (IT-01), Postman `[HATA H-13]` |
| Hangi teknikle bulundu | API / entegrasyon testi. Hata controller katmanında olduğu için servisi doğrudan çağıran kara kutu, beyaz kutu ve BDD testleri bu koda hiç ulaşmaz |
| Etki seviyesi | **Orta** · yanlış hata kodu. İstemci "hesap var ama boş" ile "hesap yok" durumlarını ayırt edemiyor |

#### H-14 · Eş zamanlı transfer ve yatırmalarda bakiye değişiklikleri kayboluyor

| Alan | Açıklama |
|---|---|
| İhlal edilen gereksinim | R-2.5 ve R-4.6 bakiye değişimini, G-5 transferin bütünlüğünü tanımlar. |
| Yeniden üretme adımları | 1) A ve B’yi 100.000’er TL ile aç. 20 kullanıcıyla 25’er kez iki yönde 10 TL aktar. Toplamı ve A geçmişini karşılaştır.<br>2) Ayrı bir C hesabını 1.000 TL ile aç. 50 kullanıcıyla 20’şer kez 10 TL yatır. Son bakiyeyi başarılı yanıtlar ve geçmişle karşılaştır. |
| Beklenen | A + B = 200.000 TL. A, başlangıç bakiyesinden giden tutar düşülüp gelen tutar eklendiğinde bulunan değere eşit olmalı. C için 1.000 başarılı yatırmadan sonra 11.000 TL beklenir. |
| Gerçekleşen | Canlıda toplam 200.210 TL, A’nın kendi geçmişine göre farkı +170 TL oldu. C’nin 1.000 başarılı kaydına karşılık bakiyesi 7.500 TL’de kaldı. |
| Olası neden | `AccountService` bakiyeyi okuyup yeniden yazıyor. `Account` üzerinde sürüm alanı bulunmuyor. Bulgular aynı başlangıç bakiyesini okuyan işlemlerin birbirinin güncellemesini ezmesiyle uyumludur. |
| Yakalayan test | JMeter S2 toplam ve A geçmişi kontrolleri, S3 başarılı yanıt ve C geçmişi kontrolleri. |
| Hangi teknikle bulundu | Eş zamanlı yük testi ve işlem geçmişi karşılaştırması. |
| Etki seviyesi | **Kritik** · Başarılı görünen işlemler yanlış bakiyeyle sonuçlanıyor. |

#### H-15 · Ters yönlü eş zamanlı transferlerde HTTP 500

| Alan | Açıklama |
|---|---|
| İlgili gereksinim | R-4.6 başarılı transferin bakiye etkisini tanımlar. §7, beklenmeyen sunucu hatalarında HTTP 500 öngörür. |
| Yeniden üretme adımları | A ve B’yi 100.000’er TL ile aç. 20 kullanıcıyla 25’er kez önce A’dan B’ye, ardından B’den A’ya 10 TL aktar. Yanıt kodlarını yön bazında say. |
| Beklenen | Hesaplar aktif, farklı ve bakiyeleri yeterlidir. Bu koşullarda transferlerin başarıyla tamamlanması beklenir. |
| Gerçekleşen | Canlı ölçümde A → B yönünde 9/500, B → A yönünde 13/500 istek HTTP 500 döndürdü. Toplam oran 22/1.000 = %2,2’dir. İlk yerel koşuda 257, karşılaştırma koşusunda 165 hata kaydedildi. |
| Neden ve kanıt | Yerel uygulama kaydında `CannotAcquireLockException: Deadlock detected` görüldü. `transfer` metodu, `AccountService.java` 121–126. satırlarda kaynak ve hedef hesabı istek yönüne göre sırayla güncelliyor. Canlı sunucu kayıtları olmadan aynı kök neden doğrulanamaz. |
| Yakalayan test | JMeter S2, iki yöndeki transferlerin HTTP durum kontrolleri. |
| Hangi teknikle bulundu | Eş zamanlı yük testi ve yerel kayıt incelemesi. |
| Etki seviyesi | **Yüksek** · Geçerli isteklerin bir bölümü tamamlanamadı. |

### H-15 için değerlendirme

HTTP 500 kodu tek başına §7 ihlalini kanıtlamaz. Bulguyu önemli kılan, kurallara uygun transferlerde gözlenen başarısızlıktır. Gereksinimlerde otomatik yeniden deneme zorunluluğu tanımlanmamıştır. Bu nedenle H-15 bir güvenilirlik gözlemi olarak raporlandı. H-14’ün bakiye sapması ayrı kontrollerle gösterildi.

Çözüm önerisi olarak transferde iki hesabın her istekte aynı sırayla, örneğin hesap numarasına göre kilitlenmesi ve kilitlenme hatasında işlemin sınırlı sayıda yeniden denenmesi düşünülebilir. Bu öneri uygulamaya eklenmemiştir. Proje kapsamında mevcut hataların korunması gerekmektedir.

*Tablo 9.2. Transfer sonuçlarının yöne göre dağılımı*

| Ortam | A → B | B → A | Toplam | Oran |
|---|---:|---:|---:|---:|
| Canlı servis | 9 / 500 | 13 / 500 | 22 / 1.000 | %2,2 |
| Yerel uygulama (üç senaryolu plan) | 79 / 500 | 86 / 500 | 165 / 1.000 | %16,5 |

Tabloda her yön için HTTP 500 yanıtlarının sayısı o yöndeki toplam istek sayısına bölünmüştür. Canlı serviste 978, yerel uygulamada 835 transfer HTTP düzeyinde başarıyla tamamlanmıştır.

Her iki ortamda da son bakiye kontrollerinin dördü HTTP 200 yanıtı aldığı hâlde beklenen değer sağlanamamıştır. Bunlar A ve B’nin toplam bakiyesi, A’nın işlem geçmişiyle uyumu ve C’nin hem başarılı istek sayısıyla hem de işlem geçmişiyle uyumudur. Bu dört kontrol eklendiğinde JMeter’da kaydedilen başarısız örnek sayısı canlıda 26’ya, yerelde 169’a ulaşmaktadır.

## 10. Sonuç ve Değerlendirme

134 test geçti, 36 hata etiketli vaka 13 işlevsel sapmayı gösterdi. Yük altında iki ek bulgu kaydedildi. Yüzde 100 servis dal kapsamına ulaşıldıktan sonra hesap açma, bulunamayan hesap yanıtı ve eş zamanlı işlemlerle ilgili dört bulgu daha saptandı.

### 10.1 Test Tekniklerine Göre Bulgular

*Tablo 10.1. Test tekniklerinin saptadığı hata türleri*

| Teknik | Bulgu numarası | Gözlem |
|--------|----------------|--------|
| Denklik sınıfı (EP) | H-01, H-06, H-09 | Geçersiz bir girdi sınıfının kabul edilmesi. Bir sınıfın (kuruşlu sonuç) yanlış hesaplanması. Bir sınıfın (reddedilen deneme) hiç işlenmemesi |
| Sınır değer (BVA) | H-01, H-02, H-05 | Sıfırın kabul edilmesi veya kapsayıcı sınırlardaki geçerli çekimlerin reddedilmesi |
| Karar tablosu | H-03, H-04 | Koşul kombinasyonlarından birinin hiç kontrol edilmemesi (hedef hesap durumu, aynı hesap) |
| Durum geçişi | H-07, H-08 | Yasaklı bir durum geçişine izin verilmesi |
| Beyaz kutu (kod incelemesi + kapsama) | H-10, H-11 | Hesap durumu kontrolü ile günlük toplamda tarih filtresinin eksikliği |
| BDD | H-12 | Kara kutu aşamasında atlanmış bir kural. Gereksinimler senaryo senaryo yazılınca ortaya çıktı |
| API / entegrasyon | H-13 | Controller katmanındaki HTTP sözleşmesi hatası (yanlış durum kodu) |
| Performans | H-14, H-15 | Bakiye tutarsızlığı ve başarısız transferler. Yerel sunucu kaydında kilitlenme görüldü |
| Statik analiz | — | PMD, H-03 ve H-04’le ilişkili kullanılmayan hedef hesap parametresini gösterdi |
| TDD | — | Yükseltme davranışı ve 1.000 TL sınırı yedi testle tanımlandı |

### 10.2 Test Tekniklerinin Birbirini Tamamladığı Durumlar

Kod incelemesinde belirlenen tarih filtresi eksikliği, WB-02 ve BDD senaryosunda önceki güne ait çekim kaydıyla doğrulandı (H-11). H-13’ü saptamak için HTTP yanıtını, H-14 ve H-15’i görmek için eş zamanlı istekleri incelemek gerekti. Çekim ve yatırma kayıtları ayrıca denetlenmeden yalnızca başarılı yanıtları saymak H-14’ü gizlerdi.

### 10.3 Yeni Bir Çalışmada İzlenecek Yol

İlk adımda her gereksinimi test kimlikleriyle eşleştirmek, negatif açılış bakiyesi ile dondurulmuş hesaptan çekim gibi eksikleri erken gösterirdi. Her üst sınırın bir kuruş altı için ayrı vakalar yazmak ve yetersiz bakiye koşulunu kara kutu transfer testlerine de eklemek, sınır değer çalışmasını tamamlardı. Her bağımsız API senaryosu için yeni hesap hazırlamak, testlerin birbirinden etkilenmesini azaltırdı. Her çalıştırmada plan sürümünü ve ölçüm tarihini birlikte kaydetmek, ilk plan ile üç senaryolu planın sonuçlarını karşılaştırmayı kolaylaştırırdı.

# KISIM 2 — Selenium + Cucumber (Web Otomasyonu)

Bu bölümde bir web arayüzü, gerçek bir tarayıcı programla yönetilerek uçtan uca sınanmıştır. Senaryolar Türkçe Gherkin ile yazılmış, Cucumber-JVM ile çalıştırılmıştır. Kod ayrı bir [GitHub deposunda](https://github.com/BaharGunal/bil002-the-internet--24010903040-) yer alır. Çalışmada Java 17, Maven, Selenium WebDriver 4.55.0, Cucumber-JVM 7.18.1, JUnit 5 Platform ve Google Chrome kullanılmıştır. Sürücü, Selenium Manager tarafından kendiliğinden indirilmiştir.

## K2.1 Seçilen Uygulama

**Site:** The Internet, https://the-internet.herokuapp.com

**Neden seçildi.** Site, otomasyon denemeleri için hazırlanmış kararlı sayfalar sunmaktadır. Gerçek hesap, kişisel veri veya ödeme gerektirmeden giriş alanı kuralları, gecikmeli arayüz değişiklikleri ve tablo sıralaması sınanabilmektedir. Form doğrulamaları tarayıcı düzeyinde tutulmuş, form gönderilmemiş ve sunucuda kayıt oluşturulmamıştır. Siteye yük bindirmemek için her senaryo yalnızca birkaç istek üretir.

**Test edilen akışlar.** Dört sayfada form alanı kuralları, arayüz öğelerinin gecikmeli değişimi, tablo sıralaması ve gecikmeli içerik yükleme akışları sınanmıştır.

*Tablo K2.1. Sınanan sayfalar ve işlevler*

| Sayfa | Adres | Sınanan işlev |
|---|---|---|
| Form doğrulama | `/form_validation` | Yaş alanının 18–120 aralığı, boş bırakılabilmesi ve e-posta biçimi |
| Dinamik kontroller | `/dynamic_controls` | Metin alanının açılıp kapanması, onay kutusunun kaldırılıp geri getirilmesi |
| Tablo | `/tables` | Borç tutarına ve soyadına göre sıralama, satırların bütünlüğü |
| Gecikmeli yükleme | `/dynamic_loading/1`, `/dynamic_loading/2` | Gizli ve sonradan eklenen sonuç mesajının görünmesi |

## K2.2 Senaryo Tablosu

Dört feature dosyasında 12 senaryo tanımı bulunur. İki senaryo taslağının her biri iki örnek satırıyla çalıştığından 14 vaka elde edilmiştir.

*Tablo K2.2. Feature dosyalarına göre senaryolar*

| Feature dosyası | Senaryo sayısı (tanım / vaka) | Pozitif / Negatif ¹ | Scenario Outline? | Kısa açıklama |
|---|---|---|---|---|
| `form.feature` | 4 / 6 | 3 / 3 | Evet (F01, F02) | F01: 18 ve 120 yaş kabul edilir. F02: 17 ve 121 reddedilir. F03: yaş silinebilir. F04: hatalı e-posta düzeltildiğinde uyarı kalkar |
| `kontroller.feature` | 3 / 3 | 3 / 0 | Hayır | K01: etkinleştirilen alan Türkçe metni kabul eder. K02: alan kapandığında metin korunur. K03: geri getirilen onay kutusu işaretsiz gelir |
| `tablo.feature` | 3 / 3 | 3 / 0 | Hayır | T01–T02: tutarlar sayısal olarak artan ve azalan sıradadır. T03: soyadı sıralamasında kişilerin bilgileri birbirine karışmaz |
| `yukleme.feature` | 2 / 2 | 2 / 0 | Hayır | Y01: gizli mesaj yükleme sonunda görünür. Y02: başlangıçta bulunmayan mesaj sonradan eklenir |
| **Toplam** | **12 / 14** | **11 / 3** | **2 taslak** | |

¹ Sayılar çalıştırılan vakalara aittir. F04 geçersiz bir adresle başladığı için negatif sayılmıştır. Geçersiz girdinin reddedilmesi, testin başarılı olduğu anlamına gelir.

Aşağıdaki senaryo taslağı, yaş sınırının hemen dışındaki iki değeri aynı adımlarla sınar.

```gherkin
@F02 @negatif
Senaryo taslağı: Sınırın hemen dışındaki yaş reddedilir (<yas>)
  Eğer ki yaş alanına <yas> girersem
  O zaman yaş alanı geçersiz olmalı

  Örnekler:
    | yas |
    | 17  |
    | 121 |
```

## K2.3 Page Object Model Yapısı

Her sayfanın öğe seçicileri ve eylemleri kendi sınıfında toplanmıştır. Adım tanımları yalnızca bu sınıfların metotlarını çağırır ve sonuçları JUnit doğrulamalarıyla denetler. Adım tanımlarında doğrudan öğe arayan bir çağrı bulunmamaktadır.

*Tablo K2.3. Sayfa sınıfları ve sorumlulukları*

| Page sınıfı | Sorumluluğu |
|---|---|
| `BasePage` | Sayfayı açar, ortak bekleme nesnesini oluşturur, öğe görünür ve tıklanabilir olana kadar bekler |
| `ValidationPage` | Yaş ve e-posta alanlarına değer yazar, tarayıcının doğrulama durumunu okur |
| `ControlsPage` | Metin alanını açıp kapatır, onay kutusunu işaretler, kaldırır ve geri getirir |
| `TablePage` | Sütun başlıklarıyla sıralama yapar, tutarları ondalık sayı olarak okur, satırları döndürür |
| `LoadingPage` | Sonuç öğesinin başlangıç durumunu sorgular, yüklemeyi başlatır ve mesajı okur |

Tarayıcı oturumu `Browser` sınıfında açılıp kapatılır. PicoContainer, aynı senaryonun adımlarına aynı oturumu sağlar. Her senaryo yeni bir Chrome oturumunda başladığından vakalar birbirini etkilemez.

## K2.4 Bekleme (Wait) Stratejisi

Tüm beklemeler `WebDriverWait` ile en fazla 15 saniye sürecek biçimde tanımlanmıştır. Koşul sağlandığı anda test sonraki adıma geçer. Kodda `Thread.sleep` ile sabit süreli bekleme kullanılmamıştır.

*Tablo K2.4. Beklenen koşullar*

| Yer | Beklenen koşul | Amaç |
|---|---|---|
| `BasePage` | `visibilityOfElementLocated`, `elementToBeClickable` | Öğe görünmeden okuma, tıklanabilir olmadan tıklama yapılmaması |
| `ControlsPage` (K01, K02) | `elementToBeClickable` ve alanın kapalı duruma geçmesi | Metin alanının açılıp kapanmasının tamamlanması |
| `ControlsPage` (K03) | `numberOfElementsToBe(…, 0)`, ardından `elementToBeClickable` | Kutunun sayfadan gerçekten kalkması ve yeni kutunun hazır olması |
| `TablePage` (T01–T03) | Satır sayısı aynı kalırken sıranın değişmesi, `visibilityOfAllElementsLocatedBy` | Sıralamanın uygulanmasından sonra hücrelerin okunması |
| `LoadingPage` (Y01, Y02) | `visibilityOfElementLocated` | Yükleme sonunda mesajın görünür olması |

K03'te kutu kaldırıldıktan sonra eski öğe referansı kullanılmamıştır. Geri getirilen kutu yeniden aranmış, böylece sayfadan silinmiş bir öğeye erişim hatasının önüne geçilmiştir. Y01'de sonuç öğesi başlangıçta gizli, Y02'de ise hiç bulunmadığından bu iki başlangıç durumu ayrı ayrı doğrulanmıştır.

## K2.5 Karşılaşılan Sorunlar ve Çözümler

*Tablo K2.5. Geliştirme sırasında karşılaşılan sorunlar*

| Sorun | Neden | Çözüm |
|---|---|---|
| Maven ilk çalıştırmada hiç test bulamadı | Surefire, koşucu sınıfını varsayılan adlandırma kurallarıyla eşleştirmedi | `CucumberTestRunner` sınıfı `pom.xml` içinde açıkça tanıtıldı. Test bulunamazsa derlemenin başarısız olması sağlandı |
| Tablo senaryoları zaman aşımına uğradı | Bekleme, sıralamadan sonra başlığa eklenmeyen bir CSS sınıfına bağlanmıştı | Koşul, aynı sayıda satırın farklı sırada görünmesi olarak değiştirildi. Sıralama yönü ve satır içerikleri ayrıca doğrulandı |
| Başarısız senaryonun ekran görüntüsü adlandırılamadı | Cucumber kaynak adresi `classpath:` ile başladığında dosya yolu boş döndü | Görüntü adı, kaynak adresinin şemadan sonraki kısmı ve senaryo satır numarasıyla üretildi |

## K2.6 Çalıştırma Sonucu

Testler 17 Aralık 2026’da Windows 11 üzerinde Java 17 ve Chrome ile görünmez tarayıcı kipinde çalıştırılmıştır. 14 vakanın tamamı geçmiştir.

```text
mvn test
[INFO] Tests run: 14, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 63.62 s -- in bil002.runner.CucumberTestRunner
[INFO] BUILD SUCCESS
```

![Cucumber HTML raporunun özeti](img/kisim2-cucumber.png)

*Şekil K2.1. Yerel çalıştırmanın Cucumber HTML raporu özeti*

Aynı testler depodaki GitHub Actions iş akışıyla Ubuntu üzerinde görünmez Chrome ile de çalıştırılmaktadır. 17 Aralık 2026’daki [ilk çalıştırma](https://github.com/BaharGunal/bil002-the-internet--24010903040-/actions/runs/50094110463) 1 dakika 18 saniyede başarıyla tamamlanmıştır. Başarısız bir senaryoda tarayıcının ekran görüntüsü rapora eklenir ve `target/screenshots/` altına kaydedilir. Testleri çalıştırma komutları ve sunum kipi deponun README dosyasında açıklanmıştır.

# EKLER

Ek A, B ve C, Kısım 1’deki test kimliklerini test metotlarıyla eşleştirir.

## Ek A. Kara Kutu Test Metotları

### Ek A.1 Denklik ve sınır değer

[`AccountServiceBlackBoxTest`](../src/test/java/tr/edu/sakarya/bil002/blackbox/AccountServiceBlackBoxTest.java) sınıfında EP-08 iki, EP-09 üç farklı veri kümesiyle çalıştırılmıştır. Bu nedenle 15 denklik sınıfı metodu 18 vaka üretmiştir. On iki sınır değer testiyle birlikte bu tabloda 30 çalıştırma temsil edilmektedir.

*Tablo A.1. Denklik sınıfı ve sınır değer test metotları*

| Test ID | Test metodu |
|---|---|
| EP-01 | `deposit_gecerliMiktar_basarili` |
| EP-02 | `deposit_sifirMiktar_reddedilmeli` |
| EP-03 | `deposit_negatifMiktar_reddedilmeli` |
| EP-04 | `deposit_dondurulmusHesap_reddedilmeli` |
| EP-05 | `deposit_kapaliHesap_reddedilmeli` |
| EP-06 | `withdraw_gunlukLimit_basarisizDenemeSayilmaz` |
| EP-07 | `withdraw_gunlukLimit_transferSayilmaz` |
| EP-08 | `faiz_tamTLsonuc_ornekleri` |
| EP-09 | `faiz_kurusluSonuc_kurusaYuvarlanmali` |
| EP-10 | `faiz_dondurulmusHesap_reddedilmeli` |
| EP-11 | `faiz_kapaliHesap_reddedilmeli` |
| EP-12 | `faiz_islemKaydiOlusturulmali` |
| EP-13 | `createAccount_kucukHarfHesapTuru_reddedilmeli` |
| EP-14 | `createAccount_yalnizcaBosluktanOlusanIsim_reddedilmeli` |
| EP-15 | `deposit_reddedilenDeneme_failedKaydiOlusturulmali` |
| BVA-01 | `deposit_sifirTL_sinirDegeri` |
| BVA-02 | `deposit_birKurus_minimumGecerli` |
| BVA-03 | `deposit_standartMaksimum_10000TL` |
| BVA-04 | `deposit_standartMaksimumuAsan_10001TL` |
| BVA-05 | `withdraw_tamBakiye_cekilebilmeli` |
| BVA-06 | `withdraw_bakiyedenFazla_reddedilmeli` |
| BVA-07 | `withdraw_gunlukLimit_standartTamSinir_kabul` |
| BVA-08 | `withdraw_gunlukLimit_standartSinirAsan_reddedilmeli` |
| BVA-09 | `withdraw_gunlukLimit_premiumTamSinir_kabul` |
| BVA-10 | `withdraw_gunlukLimit_premiumSinirAsan_reddedilmeli` |
| BVA-11 | `deposit_premiumMaksimum_50000TL` |
| BVA-12 | `deposit_premiumMaksimumuAsan_50000_01TL` |

### Ek A.2 Karar ve durum geçişi

[`AccountServiceBlackBoxTest`](../src/test/java/tr/edu/sakarya/bil002/blackbox/AccountServiceBlackBoxTest.java)

*Tablo A.2. Karar tablosu ve durum geçişi test metotları*

| Test ID | Test metodu |
|---|---|
| DT-01 | `transfer_ikisiDeAktif_basarili` |
| DT-02 | `transfer_kaynakDondurulmus_reddedilmeli` |
| DT-03 | `transfer_hedefDondurulmus_reddedilmeli` |
| DT-04 | `transfer_ayniHesap_reddedilmeli` |
| ST-01 | `hesap_aktiftenDonduruldu` |
| ST-02 | `hesap_donduruldutanAktife` |
| ST-03 | `hesap_aktiftenKapali` |
| ST-04 | `hesap_kapaliHesapYenidenAcilamaz` |
| ST-05 | `hesap_dondurulmusHesapKapatma_bakiyeSifirsa` |
| ST-06 | `hesap_aktifHesapCozme_reddedilmeli` |
| ST-07 | `hesap_aktifHesapKapatma_bakiyeVarsa_reddedilmeli` |
| ST-08 | `hesap_dondurulmusHesabiTekrarDondurma_reddedilmeli` |
| ST-09 | `hesap_dondurulmusHesapKapatma_bakiyeVarsa_reddedilmeli` |
| ST-10 | `hesap_kapaliHesabiDondurma_reddedilmeli` |
| ST-11 | `hesap_kapaliHesabiTekrarKapatma_reddedilmeli` |

DT-01 ile DT-04 arasındaki dört metot, geçerli transferi, kaynağın veya hedefin dondurulduğu durumları ve kaynak ile hedefin aynı olduğu durumu sınamaktadır. Yetersiz bakiye koşulu WB-10 ve IT-36 ile sınandığı için kara kutu toplamına eklenmemiştir.

On bir durum geçişi testi ve dört karar tablosu testi, Ek A.1’deki 30 çalıştırmayla birlikte 42 metottan oluşan 45 kara kutu vakasını oluşturmaktadır.

## Ek B. Beyaz Kutu ve TDD Test Metotları

[`AccountServiceWhiteBoxTest`](../src/test/java/tr/edu/sakarya/bil002/whitebox/AccountServiceWhiteBoxTest.java)

*Tablo B.1. Beyaz kutu test metotları*

| Test ID | Test metodu |
|---|---|
| WB-01 | `withdraw_dondurulmusHesap_reddedilmeli` |
| WB-02 | `withdraw_oncekiGununCekimleri_limiteSayilmamali` |
| WB-03 | `createAccount_nullIsim_reddedilmeli` |
| WB-04 | `createAccount_nullBaslangicBakiyesi_sifirKabulEdilmeli` |
| WB-05 | `deposit_nullTutar_reddedilmeli` |
| WB-06 | `withdraw_nullTutar_reddedilmeli` |
| WB-07 | `withdraw_sifirTutar_reddedilmeli` |
| WB-08 | `transfer_nullTutar_reddedilmeli` |
| WB-09 | `transfer_sifirTutar_reddedilmeli` |
| WB-10 | `transfer_yetersizBakiye_reddedilmeli` |
| WB-11 | `calculateInterest_standartHesap_dogruFaiz` |
| WB-12 | `calculateInterest_premiumHesap_dogruFaiz` |
| WB-13 | `withdraw_gunlukLimitKontrol_standart` |
| WB-14 | `withdraw_gunlukLimitKontrol_premium` |

[`AccountUpgradeTddTest`](../src/test/java/tr/edu/sakarya/bil002/tdd/AccountUpgradeTddTest.java)

*Tablo B.2. Hesap türü yükseltme test metotları*

| Test ID | Test metodu |
|---|---|
| TDD-01 | `upgrade_aktifStandartHesap_bakiyeTamSinir_premiumOlmali` |
| TDD-02 | `upgrade_bakiyeSinirAlti_reddedilmeli` |
| TDD-03 | `upgrade_dondurulmusHesap_reddedilmeli` |
| TDD-04 | `upgrade_kapaliHesap_reddedilmeli` |
| TDD-05 | `upgrade_zatenPremiumHesap_reddedilmeli` |
| TDD-06 | `upgradeEndpoint_uygunHesap_200vePremiumDonmeli` |
| TDD-07 | `upgradeEndpoint_yetersizBakiye_422Donmeli` |

## Ek C. Entegrasyon Test Metotları

### Ek C.1 Hesap işlemleri

[`AccountControllerIntegrationTest`](../src/test/java/tr/edu/sakarya/bil002/integration/AccountControllerIntegrationTest.java)

*Tablo C.1. Hesap denetleyicisi test metotları*

| Test ID | Test metodu |
|---|---|
| IT-01 | `getAccount_bulunamayan_404Donmeli` |
| IT-02 | `createAccount_gecerliIstek_201Donmeli` |
| IT-03 | `deposit_aktifHesap_200Donmeli` |
| IT-04 | `createAccount_bosAd_400Donmeli` |
| IT-05 | `createAccount_gecersizTur_400Donmeli` |
| IT-06 | `createAccount_bozukJson_400Donmeli` |
| IT-07 | `createAccount_negatifBaslangicBakiyesi_400Donmeli` |
| IT-08 | `getAllAccounts_200VeYeniHesapListede` |
| IT-09 | `getAllAccounts_desteklenmeyenMetot_405Donmeli` |
| IT-10 | `getAccount_mevcutHesap_200Donmeli` |
| IT-11 | `deposit_tutarEksik_400Donmeli` |
| IT-12 | `deposit_negatifTutar_400Donmeli` |
| IT-13 | `deposit_bulunamayanHesap_404Donmeli` |
| IT-14 | `deposit_dondurulmusHesap_409Donmeli` |
| IT-15 | `deposit_limitAsimi_422Donmeli` |
| IT-16 | `deposit_sifirTutar_400Donmeli` |
| IT-17 | `withdraw_yeterliBakiye_200Donmeli` |
| IT-18 | `withdraw_yetersizBakiye_422Donmeli` |
| IT-19 | `withdraw_gunlukLimitAsimi_422Donmeli` |
| IT-20 | `withdraw_bulunamayanHesap_404Donmeli` |
| IT-21 | `freeze_aktifHesap_200Donmeli` |
| IT-22 | `freeze_kapaliHesap_409Donmeli` |
| IT-23 | `unfreeze_dondurulmusHesap_200Donmeli` |
| IT-24 | `unfreeze_aktifHesap_409Donmeli` |
| IT-25 | `close_sifirBakiyeliHesap_200Donmeli` |
| IT-26 | `close_zatenKapaliHesap_409Donmeli` |
| IT-27 | `interest_standartHesap_200Donmeli` |
| IT-28 | `interest_dondurulmusHesap_409Donmeli` |
| IT-29 | `transactions_islemYapilmisHesap_200EnYeniOnce` |
| IT-30 | `transactions_bulunamayanHesap_404Donmeli` |

### Ek C.2 Transfer ve işlem geçmişi

[`TransactionControllerIntegrationTest`](../src/test/java/tr/edu/sakarya/bil002/integration/TransactionControllerIntegrationTest.java)

*Tablo C.2. İşlem denetleyicisi test metotları*

| Test ID | Test metodu |
|---|---|
| IT-31 | `transfer_gecerliIstek_200Donmeli` |
| IT-32 | `transfer_aliciEksik_400Donmeli` |
| IT-33 | `transfer_sifirTutar_400Donmeli` |
| IT-34 | `transfer_aliciBulunamadi_404Donmeli` |
| IT-35 | `transfer_gonderenDondurulmus_409Donmeli` |
| IT-36 | `transfer_yetersizBakiye_422Donmeli` |
| IT-37 | `transfer_ayniHesap_400Donmeli` |
| IT-38 | `transfer_aliciDondurulmus_409Donmeli` |
| IT-39 | `gecmis_transferSonrasi_200Donmeli` |
| IT-40 | `gecmis_bulunamayanHesap_404Donmeli` |

### Dosya konumları

Test sınıfları `src/test/java/tr/edu/sakarya/bil002/` altında blackbox, whitebox, tdd ve integration paketlerindedir. Gherkin senaryoları `src/test/resources/features/` altında bulunur. Bölüm 9’da belirtilen BDD senaryoları ilgili dosya ve senaryo adlarıyla izlenebilir.

### Kaynak dosyalar

- [Sistem gereksinimleri](GEREKSINIMLER.md) iş kurallarını ve durum geçişlerini tanımlar.
- [API başvuru belgesi](API.md) istek yollarını, gövdeleri ve beklenen HTTP yanıtlarını içerir.
- [Postman koleksiyonu](postman/bankaccount.postman_collection.json) hazırlık istekleriyle birlikte Bölüm 6’daki kontrolleri içerir.
- [JaCoCo ölçüm dosyası](kapsama/jacoco.csv) Bölüm 3’teki son kapsam değerlerinin kaynağıdır.
- [GitHub Actions iş akışı](../.github/workflows/ci.yml) ana testlerle hata etiketli testlerin nasıl ayrıldığını gösterir.
- [JMeter planı](../performans/bankaccount-yuk-testi.jmx) ve [performans sonuçlarının özeti](../performans/sonuclar/OZET.md) Bölüm 7’deki ölçümleri belgeler.
