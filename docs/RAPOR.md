# BIL 002 Dönem Projesi Test Raporu

**Öğrenci Adı:** Bahar Günal
**Öğrenci No:** 24010903040
**Tarih:** Aralık 2026
**Repo URL:** https://github.com/BaharGunal/bil002-bankaccount--24010903040-

**Özet:**
- Tüm testler (hata etiketliler hariç): **134 JUnit/Cucumber testi yeşil**.
- **15 hata** bulundu (H-01 … H-15): 3 Kritik, 6 Yüksek, 5 Orta, 1 Düşük (Bölüm 9). Hatayı yakalayan 36 testin her biri `@Tag("hata")` / `@hata` ile etiketli; kırmızı kalmaları beklenir.
- GitHub Actions'ta **22 çalışmanın tamamı yeşil** (Bölüm 8). Checkstyle 0 ihlal (Bölüm 1).
- `service` paketinde dal, komut ve satır kapsamı **%100** (Bölüm 3).
- Uygulama kodunda (`src/main`) yalnızca TDD ile yeni özellik eklendi (Bölüm 4). Mevcut satırların hiçbiri değiştirilmedi, bulunan hatalar düzeltilmedi.

---

## 1. Statik Test Sonuçları

Statik test, kod çalıştırılmadan üç yolla yapıldı:

| Yöntem | Araç / Kapsam | Komut | Sonuç |
|--------|---------------|-------|-------|
| Kod stili | Checkstyle 10.17.0, projedeki `checkstyle.xml` (35 kural: import düzeni, adlandırma, satır uzunluğu, girinti, süslü parantez …), `src/main` | `mvn checkstyle:check` | **0 ihlal**. CI'da her push'ta ilk adım olarak da çalışıyor |
| Statik analiz | PMD, `maven-pmd-plugin` 3.26.0 varsayılan kural seti, `src/main` (`pom.xml` değiştirilmeden komut satırından çalıştırıldı) | `mvn compile org.apache.maven.plugins:maven-pmd-plugin:3.26.0:pmd -Dformat=xml` | **1 bulgu** (aşağıda #2) |
| Kod incelemesi | `service`, `controller`, `model` ve `repository` paketleri; gereksinimlerle satır satır karşılaştırıldı | — | 15 bulgu (aşağıda #3 – #17) |

Kod incelemesi kara kutu aşamasından **sonra** yapıldı. Kara kutu testleri kural gereği koda bakılmadan tasarlandı (Bölüm 2). Kod, beyaz kutu aşamasında okundu; bu sırada testlerin bulduğu hataların kök nedenleri koda bağlandı ve testlerin göremediği iki eksik (H-10, H-11) bulundu.

| # | Araç | Dosya:Satır | Kural / Bulgu | Önem | Yorum |
|---|------|-------------|---------------|------|-------|
| 1 | Checkstyle | `src/main` (tüm dosyalar) | 35 kuralın hiçbiri ihlal edilmiyor | — | Kod stil açısından temiz. Stil kuralları mantık hatası yakalamaz: bulunan 15 hatanın hiçbiri Checkstyle'da görünmez |
| 2 | PMD | `AccountService.java:193` | `UnusedFormalParameter`: `validateTransferParties(source, target)` metodunda `target` parametresi hiç kullanılmıyor | Yüksek | Araç doğrudan bir hataya işaret ediyor: hedef hesap hiçbir kontrolden geçmiyor. **H-03** (FROZEN hedefe transfer) ve **H-04** (aynı hesaba transfer) kök nedeni |
| 3 | Kod incelemesi | `AccountService.java:79` | Yatırma tutarı kontrolü `amount < 0`; 0 geçerli sayılıyor (R-2.2'ye göre `amount <= 0` reddedilmeli) | Orta | **H-01** |
| 4 | Kod incelemesi | `AccountService.java:200` | `ensureSufficientBalance`'ta `amount >= balance`; bakiyenin tamamı reddediliyor | Orta | **H-02** |
| 5 | Kod incelemesi | `AccountService.java:216` | PREMIUM günlük limitte `total >= 20.000`; aynı kontrol STANDARD için satır 220'de doğru (`>`). İki dal tutarsız | Orta | **H-05** |
| 6 | Kod incelemesi | `AccountService.java:171` | Faiz `getBalance().longValue() * annualRate / 100 / 12`: bakiyenin kuruşu atılıyor ve `long` ile tamsayı bölmesi yapılıyor | Kritik | **H-06** |
| 7 | Kod incelemesi | `AccountService.java:155–163` | `closeAccount` bakiyeyi kontrol etmiyor | Kritik | **H-07** |
| 8 | Kod incelemesi | `AccountService.java:135` | `freezeAccount` yalnızca CLOSED'u reddediyor; FROZEN'ı reddetmiyor | Orta | **H-08** |
| 9 | Kod incelemesi | `TransactionService.java:28–30`, `AccountService.java:87, 103` | İşlem kaydı yalnızca başarılı işlemden sonra yazılıyor ve durum her zaman `SUCCESS`; reddedilen denemeler için kayıt yolu yok | Düşük | **H-09** |
| 10 | Kod incelemesi | `AccountService.java:93–99` | `withdraw` metodunda `requireActive(account)` çağrısı yok (`deposit` 82. ve `calculateInterest` 168. satırda var) | Yüksek | **H-10**. Testler bu durumu denemediği için kod okunarak bulundu, sonra WB-01 ile doğrulandı |
| 11 | Kod incelemesi | `TransactionService.java:42–49`, `TransactionRepository.java:17` | Günlük çekim toplamı hesaplanırken tarih koşulu yok; hesabın tüm geçmişi toplanıyor | Yüksek | **H-11**. Kod okunarak bulundu, WB-02 ile doğrulandı |
| 12 | Kod incelemesi | `AccountService.java:45–52`, `AccountController.java:35`, `AccountCreateRequest.java` | `initialBalance` için negatiflik kontrolü yok; DTO'da doğrulama anotasyonu, controller'da `@Valid` yok | Yüksek | **H-12** |
| 13 | Kod incelemesi | `AccountController.java:48–50` | Bulunamayan hesapta `.orElse(ResponseEntity.ok(null))`: 404 yerine boş 200 | Orta | **H-13** |
| 14 | Kod incelemesi | `Account.java` (sınıf), `AccountService.java:121–127` | Varlıkta `@Version` (iyimser kilit) yok; bakiye "oku → hesapla → yaz" biçiminde kilitsiz güncelleniyor | Kritik | Eşzamanlı erişimde kayıp güncelleme riski. Performans testinde gerçekleşti: **H-14** |
| 15 | Kod incelemesi | `AccountService.java:121–126`, `GlobalExceptionHandler.java:59–66` | Transfer hesapları istek yönüne göre (önce kaynak, sonra hedef) güncelliyor; kilit sırası tutarsız. Kilit hatası yakalanmıyor, genel işleyici 500'e çeviriyor | Yüksek | Ters yönlü eşzamanlı transferde deadlock. Performans testinde gerçekleşti: **H-15** |
| 16 | Kod incelemesi | `Account.java:24`, `AccountService.java:226–229` | Hesap numarası rastgele üretiliyor, benzersizlik kontrol edilmiyor; `accountNumber` sütununda `unique` kısıtı yok | Düşük (risk) | R-1.5 "hiçbir koşulda iki hesap aynı numarayı almamalı" diyor. Çakışma olasılığı çok düşük olduğu için testle gösterilemedi; hata olarak sayılmadı, risk olarak not edildi |
| 17 | Kod incelemesi | `Account.java:31`, tüm tutar alanları | Para `Double` (kayan nokta) ile tutuluyor | Düşük (öneri) | Ör. 0,1 + 0,2 ≠ 0,3. G-2 testlerde tolerans kullanılmasına izin verdiği için hata sayılmadı; para için `BigDecimal` önerilir |

**Değerlendirme:**
- **Stil temizliği doğruluk demek değil.** Checkstyle sıfır ihlal verdi; buna rağmen kodda 15 hata var.
- **Araç tek başına az şey buldu, ama doğru yeri gösterdi.** PMD'nin tek bulgusu (#2) iki ayrı hatanın kök nedeniydi. "Kullanılmayan parametre" gibi masum görünen bir uyarı, eksik bir iş kuralının işaretiydi.
- **Eksik kod en iyi gereksinimle karşılaştırarak bulunuyor.** H-10 ve H-11 için kodda yanlış bir satır yoktu, gereken satır hiç yazılmamıştı. Bu tür eksikleri ne araçlar ne de kapsama ölçümü gösterdi (bkz. Bölüm 3); gereksinim listesiyle kod satır satır karşılaştırılınca bulundu.
- SonarQube / SonarLint kullanılmadı; araç tabanlı analiz Checkstyle ve PMD ile yapıldı.

---

## 2. Kara Kutu Test Vakaları

- **Test sınıfı:** `src/test/java/tr/edu/sakarya/bil002/blackbox/AccountServiceBlackBoxTest.java`
- **Yöntem:** testler kaynak koda bakılmadan, yalnızca `docs/GEREKSINIMLER.md` kurallarından tasarlandı. Her testin ilk satırındaki yorum, test ID'sini ve dayandığı gereksinim kodunu gösterir (ör. `// BVA-05 | R-3.4`).
- **Kapsam:** 42 test metodu, parametreli testlerle birlikte **45 test vakası**. 32'si geçiyor, 13'ü bir hatayı yakaladığı için `@Tag("hata")` ile işaretli ve kırmızı.
- **Test verisi:** her test kendi hesabını açar. Testler ortak bellek içi veritabanında birbirini etkilemez.
- **Sonuç sütunu:** ✔ uygulama gereksinime uyuyor; ✘ test bir hatayı yakaladı (hata numarası Bölüm 9'da).

### 2.1 Denklik Sınıfı Tablosu

| Test ID | Test metodu | Giriş | Beklenen | Gerçekleşen | Sonuç |
|---------|-------------|-------|----------|-------------|-------|
| EP-01 | `deposit_gecerliMiktar_basarili` | ACTIVE hesaba 500 TL (geçerli sınıf: amount > 0) | Bakiye 1.000 → 1.500 (R-2.2, R-2.5) | Bakiye 1.500 | ✔ |
| EP-02 | `deposit_sifirMiktar_reddedilmeli` | 0 TL (geçersiz sınıf: amount ≤ 0) | 400 / `IllegalArgumentException`, bakiye değişmez (R-2.2, G-4) | İşlem kabul edildi, hata yok | ✘ H-01 |
| EP-03 | `deposit_negatifMiktar_reddedilmeli` | −100 TL (geçersiz sınıf: negatif) | 400, bakiye değişmez (R-2.2, G-4) | 400, bakiye değişmedi | ✔ |
| EP-04 | `deposit_dondurulmusHesap_reddedilmeli` | FROZEN hesaba 100 TL | 409 / `InvalidAccountStateException` (R-2.3) | 409, bakiye değişmedi | ✔ |
| EP-05 | `deposit_kapaliHesap_reddedilmeli` | CLOSED hesaba 100 TL | 409 (R-2.3) | 409 | ✔ |
| EP-06 | `withdraw_gunlukLimit_basarisizDenemeSayilmaz` | Reddedilen çekim denemesinden sonra limite kadar çekim | FAILED denemeler limite sayılmaz (Bölüm 3, §6) | Çekim kabul edildi | ✔ ¹ |
| EP-07 | `withdraw_gunlukLimit_transferSayilmaz` | Transferden sonra limite kadar çekim | Transfer günlük çekim limitine sayılmaz (R-4.8) | Çekim kabul edildi | ✔ |
| EP-08 (1) | `faiz_tamTLsonuc_ornekleri` | STANDARD, 12.000 TL | 12.030,00 TL (R-8.2, R-8.4) | 12.030,00 | ✔ |
| EP-08 (2) | `faiz_tamTLsonuc_ornekleri` | STANDARD, 0 TL | 0,00 TL | 0,00 | ✔ |
| EP-09 (1) | `faiz_kurusluSonuc_kurusaYuvarlanmali` | STANDARD, 1.000 TL | 1.002,50 TL (R-8.3, kuruşa yuvarlama) | 1.002,00 | ✘ H-06 |
| EP-09 (2) | `faiz_kurusluSonuc_kurusaYuvarlanmali` | PREMIUM, 1.000 TL | 1.004,17 TL | 1.004,00 | ✘ H-06 |
| EP-09 (3) | `faiz_kurusluSonuc_kurusaYuvarlanmali` | PREMIUM, 2.500,50 TL | 2.510,92 TL | 2.510,50 | ✘ H-06 |
| EP-10 | `faiz_dondurulmusHesap_reddedilmeli` | FROZEN hesaba faiz | 409, bakiye değişmez (R-8.1) | 409 | ✔ |
| EP-11 | `faiz_kapaliHesap_reddedilmeli` | CLOSED hesaba faiz | 409 (R-8.1) | 409 | ✔ |
| EP-12 | `faiz_islemKaydiOlusturulmali` | Faiz uygulaması | INTEREST / SUCCESS kaydı, amount = faiz (R-8.5) | Kayıt doğru | ✔ |
| EP-13 | `createAccount_kucukHarfHesapTuru_reddedilmeli` | Hesap türü `"standard"` | 400 (R-1.2, büyük harf birebir) | 400 | ✔ |
| EP-14 | `createAccount_yalnizcaBosluktanOlusanIsim_reddedilmeli` | Sahip adı `"   "` | 400 (R-1.1) | 400 | ✔ |
| EP-15 | `deposit_reddedilenDeneme_failedKaydiOlusturulmali` | Limit aşımı nedeniyle reddedilen yatırma | DEPOSIT / FAILED kaydı, balanceAfter = eski bakiye (R-2.7, §6) | Hiç kayıt oluşmadı | ✘ H-09 |

¹ EP-06, H-09 nedeniyle hiç FAILED kaydı oluşmadığı için kendiliğinden geçiyor. Kural doğru uygulanıyor olabilir, ancak bu test bunu kanıtlayamaz.

### 2.2 Sınır Değer Analizi Tablosu

| Test ID | Test metodu | Değişken | Sınır | Test Değeri | Beklenen | Gerçekleşen | Sonuç |
|---------|-------------|----------|-------|-------------|----------|-------------|-------|
| BVA-01 | `deposit_sifirTL_sinirDegeri` | Yatırma tutarı | 0 (geçersiz) | 0,00 | 400 (R-2.2) | Kabul edildi | ✘ H-01 |
| BVA-02 | `deposit_birKurus_minimumGecerli` | Yatırma tutarı | 0 | 0,01 (sınırın hemen üstü) | Kabul (R-2.2, G-1) | Kabul | ✔ |
| BVA-03 | `deposit_standartMaksimum_10000TL` | STANDARD tek seferlik yatırma | 10.000 (dahil) | 10.000,00 | Kabul (R-2.4) | Kabul | ✔ |
| BVA-04 | `deposit_standartMaksimumuAsan_10001TL` | STANDARD tek seferlik yatırma | 10.000 | 10.000,01 | 422 (R-2.4) | 422 | ✔ |
| BVA-11 | `deposit_premiumMaksimum_50000TL` | PREMIUM tek seferlik yatırma | 50.000 (dahil) | 50.000,00 | Kabul (R-2.4) | Kabul | ✔ |
| BVA-12 | `deposit_premiumMaksimumuAsan_50000_01TL` | PREMIUM tek seferlik yatırma | 50.000 | 50.000,01 | 422 (R-2.4) | 422 | ✔ |
| BVA-05 | `withdraw_tamBakiye_cekilebilmeli` | Çekim tutarı | Bakiye (dahil) | Bakiyenin tamamı | Kabul, yeni bakiye 0 (R-3.4) | 422 `InsufficientBalanceException` | ✘ H-02 |
| BVA-06 | `withdraw_bakiyedenFazla_reddedilmeli` | Çekim tutarı | Bakiye | Bakiye + 0,01 | 422 (R-3.4) | 422 | ✔ |
| BVA-07 | `withdraw_gunlukLimit_standartTamSinir_kabul` | STANDARD günlük çekim toplamı | 5.000 (dahil) | 3.000 + 2.000 = 5.000,00 | Kabul (R-3.5) | Kabul | ✔ |
| BVA-08 | `withdraw_gunlukLimit_standartSinirAsan_reddedilmeli` | STANDARD günlük çekim toplamı | 5.000 | 3.000 + 2.000,01 = 5.000,01 | 422 (R-3.5) | 422 | ✔ |
| BVA-09 | `withdraw_gunlukLimit_premiumTamSinir_kabul` | PREMIUM günlük çekim toplamı | 20.000 (dahil) | 15.000 + 5.000 = 20.000,00 | Kabul (R-3.5) | 422 `LimitExceededException` | ✘ H-05 |
| BVA-10 | `withdraw_gunlukLimit_premiumSinirAsan_reddedilmeli` | PREMIUM günlük çekim toplamı | 20.000 | 15.000 + 5.000,01 = 20.000,01 | 422 (R-3.5) | 422 | ✔ |

BVA-05 ve BVA-09, "dahil" denen sınırın uygulamada **hariç** tutulduğunu gösteriyor (`<=` yerine `<`). Sınırın hemen üstündeki eş testler (BVA-06, BVA-10) geçiyor. Hata yalnızca sınırın kendisinde görünüyor; bu da her sınırı iki taraftan test etmenin neden gerekli olduğunu gösteriyor.

### 2.3 Karar Tablosu

**a) Transfer kuralları** (R-4.1 … R-4.6). Her sütunda yalnızca bir koşul bozuldu; böylece reddin nedeni tek bir kurala bağlanabiliyor.

| Koşul / Eylem | K1 | K2 | K3 | K4 | K5 |
|---------------|:--:|:--:|:--:|:--:|:--:|
| **Koşul:** Kaynak hesap ACTIVE | E | **H** (FROZEN) | E | E | E |
| **Koşul:** Hedef hesap ACTIVE | E | E | **H** (FROZEN) | E | E |
| **Koşul:** Kaynak ≠ hedef | E | E | E | **H** | E |
| **Koşul:** Bakiye yeterli (amount ≤ bakiye) | E | E | E | E | **H** |
| **Eylem:** Transfer yapılır, iki bakiye güncellenir | ✔ | | | | |
| **Eylem:** 409 reddedilir, bakiyeler değişmez | | ✔ | ✔ | | |
| **Eylem:** 400 reddedilir | | | | ✔ | |
| **Eylem:** 422 reddedilir | | | | | ✔ |
| Test ID | DT-01 | DT-02 | DT-03 | DT-04 | WB-10, IT-36 ² |
| Sonuç | ✔ | ✔ | ✘ H-03 | ✘ H-04 | ✔ |

² K5 kara kutu aşamasında ayrıca yazılmadı. Bu durum beyaz kutu (`transfer_yetersizBakiye_reddedilmeli`, WB-10) ve entegrasyon (`transfer_yetersizBakiye_422Donmeli`, IT-36) testleriyle kapsandı.

**b) Limit kuralları** (hesap türü × tutar, Bölüm 3)

| Koşul / Eylem | K1 | K2 | K3 | K4 | K5 | K6 | K7 | K8 |
|---------------|:--:|:--:|:--:|:--:|:--:|:--:|:--:|:--:|
| **Koşul:** İşlem | Yatırma | Yatırma | Yatırma | Yatırma | Çekim | Çekim | Çekim | Çekim |
| **Koşul:** Hesap türü | STD | STD | PRM | PRM | STD | STD | PRM | PRM |
| **Koşul:** Tutar / günlük toplam ≤ limit | E (10.000) | H (10.000,01) | E (50.000) | H (50.000,01) | E (5.000) | H (5.000,01) | E (20.000) | H (20.000,01) |
| **Eylem:** Kabul | ✔ | | ✔ | | ✔ | | ✔ | |
| **Eylem:** 422 limit aşımı | | ✔ | | ✔ | | ✔ | | ✔ |
| Test ID | BVA-03 | BVA-04 | BVA-11 | BVA-12 | BVA-07 | BVA-08 | BVA-09 | BVA-10 |
| Sonuç | ✔ | ✔ | ✔ | ✔ | ✔ | ✔ | ✘ H-05 | ✔ |

### 2.4 Durum Geçiş Tablosu

[GEREKSINIMLER.md §4.2](GEREKSINIMLER.md#42-durum-geçiş-tablosu) tablosundaki 11 satırın tamamı test edildi.

| Test ID | Test metodu | Başlangıç Durumu | Olay | Beklenen Durum | Gerçekleşen Durum | Sonuç |
|---------|-------------|------------------|------|----------------|-------------------|-------|
| ST-01 | `hesap_aktiftenDonduruldu` | ACTIVE | freeze | FROZEN (başarılı) | FROZEN | ✔ |
| ST-06 | `hesap_aktifHesapCozme_reddedilmeli` | ACTIVE | unfreeze | ACTIVE (reddedilir, 409) | ACTIVE, 409 | ✔ |
| ST-03 | `hesap_aktiftenKapali` | ACTIVE, bakiye = 0 | close | CLOSED (başarılı) | CLOSED | ✔ |
| ST-07 | `hesap_aktifHesapKapatma_bakiyeVarsa_reddedilmeli` | ACTIVE, bakiye ≠ 0 | close | ACTIVE (reddedilir, 409) | **CLOSED**, bakiye hesapta kaldı | ✘ H-07 |
| ST-08 | `hesap_dondurulmusHesabiTekrarDondurma_reddedilmeli` | FROZEN | freeze | FROZEN (reddedilir, 409) | FROZEN, **hata dönmedi** | ✘ H-08 |
| ST-02 | `hesap_donduruldutanAktife` | FROZEN | unfreeze | ACTIVE (başarılı) | ACTIVE | ✔ |
| ST-05 | `hesap_dondurulmusHesapKapatma_bakiyeSifirsa` | FROZEN, bakiye = 0 | close | CLOSED (başarılı) | CLOSED | ✔ |
| ST-09 | `hesap_dondurulmusHesapKapatma_bakiyeVarsa_reddedilmeli` | FROZEN, bakiye ≠ 0 | close | FROZEN (reddedilir, 409) | **CLOSED** | ✘ H-07 |
| ST-10 | `hesap_kapaliHesabiDondurma_reddedilmeli` | CLOSED | freeze | CLOSED (reddedilir, 409) | CLOSED, 409 | ✔ |
| ST-04 | `hesap_kapaliHesapYenidenAcilamaz` | CLOSED | unfreeze | CLOSED (reddedilir, 409) | CLOSED, 409 | ✔ |
| ST-11 | `hesap_kapaliHesabiTekrarKapatma_reddedilmeli` | CLOSED | close | CLOSED (reddedilir, 409) | CLOSED, 409 | ✔ |

Satırlar §4.2'deki sırayla verildi; test ID'leri yazılış sırasını gösterir. ST-04 ve ST-11'de hesap bakiye 0 iken kapatıldı; böylece hazırlık adımı H-07'ye dayanmıyor.

---

## 3. Beyaz Kutu Test Sonuçları

- **Test sınıfı:** `src/test/java/tr/edu/sakarya/bil002/whitebox/AccountServiceWhiteBoxTest.java` (WB-01 … WB-14)
- **Araç:** JaCoCo 0.8.12. Rapor `mvn test` ile `target/site/jacoco/index.html` altında üretilir. CSV çıktısı: [`docs/kapsama/jacoco.csv`](kapsama/jacoco.csv).
- **Ölçülen paket:** `tr.edu.sakarya.bil002.service` (`AccountService`, `TransactionService`).

**Kapsama sonuçları:**

| Ölçüm anı | Branch (dal) | Statement (komut) | Satır |
|-----------|-------------:|------------------:|------:|
| Beyaz kutu testlerinden önce | %83 (40/48) | — | — |
| Beyaz kutu testlerinden sonra (commit `3d03402`, ekran görüntüsü) | **%100 (48/48)** | %97,7 (608/622) | %98,3 (119/121) |
| Son durum (TDD + entegrasyon testleri dahil) | **%100 (54/54)** | **%100 (673/673)** | **%100 (133/133)** |

- **Branch Coverage: %100**
- **Statement Coverage: %100** (JaCoCo "instruction" ölçüsü)

![JaCoCo kapsama raporu — service paketi](img/jacoco-kapsama.png)

*Ekran görüntüsü beyaz kutu aşamasında alındı. O anda kaçan iki satır (62 `findAccount`, 73 `getAllAccounts`) servis testlerinin hiç çağırmadığı yardımcı sorgulardı; dal değillerdi. Bu satırlar daha sonra entegrasyon testleri tarafından HTTP üzerinden kapsandı. Dal sayısının 48'den 54'e çıkması, TDD ile eklenen `validateUpgrade` metodundaki üç `if`'ten kaynaklanır.*

**Yöntem:**
1. Kara kutu testleri çalıştırıldı ve JaCoCo raporunda kapsanmayan dallar belirlendi (8 dal).
2. Her kaçan dal için girdisi o dala yönlendirilmiş bir test yazıldı (WB-03 … WB-10).
3. Hocanın iskeletindeki dört TODO (faiz oranı ve günlük limit dalları) dolduruldu (WB-11 … WB-14).
4. Kod okunurken gereksinimde olup kodda **hiç bulunmayan** iki kontrol fark edildi. Bunlar için WB-01 ve WB-02 yazıldı; iki hata bulundu (aşağıda).

**Dal tablosu.** `AccountService`'teki 23 karar noktası; her birinin iki yönü de kapsandı. `a || b` gibi bileşik koşullarda JaCoCo her alt koşulu ayrı dal sayar. Bu yüzden satır 46, 49, 79, 95 ve 110'da hem `null` hem değer durumu ayrı test edildi.

| Metot (satır) | Dal (koşul) | Doğru yönünü kapsayan test | Yanlış yönünü kapsayan test | Kapsandı mı? |
|---------------|-------------|----------------------------|-----------------------------|:------------:|
| `createAccount` (46) | `ownerName == null` / `isBlank()` | WB-03 `createAccount_nullIsim_reddedilmeli` / EP-14 | Geçerli her hesap açılışı (ör. EP-01) | ✔ |
| `createAccount` (49) | `!STANDARD && !PREMIUM` | EP-13 `createAccount_kucukHarfHesapTuru_reddedilmeli` | STANDARD (EP-01), PREMIUM (BVA-11) | ✔ |
| `createAccount` (52) | `initialBalance != null` | EP-01 | WB-04 `createAccount_nullBaslangicBakiyesi_sifirKabulEdilmeli` | ✔ |
| `deposit` (79) | `amount == null` / `amount < 0` | WB-05 `deposit_nullTutar_reddedilmeli` / EP-03 | EP-01 | ✔ |
| `withdraw` (95) | `amount == null` / `amount <= 0` | WB-06 `withdraw_nullTutar_reddedilmeli` / WB-07 `withdraw_sifirTutar_reddedilmeli` | BVA-06 | ✔ |
| `transfer` (110) | `amount == null` / `amount <= 0` | WB-08 `transfer_nullTutar_reddedilmeli` / WB-09 `transfer_sifirTutar_reddedilmeli` | DT-01 | ✔ |
| `transfer` (117) | `source.getBalance() < amount` | WB-10 `transfer_yetersizBakiye_reddedilmeli` | DT-01 | ✔ |
| `freezeAccount` (135) | `status == CLOSED` | ST-10 | ST-01 | ✔ |
| `unfreezeAccount` (146) | `status != FROZEN` | ST-06, ST-04 | ST-02 | ✔ |
| `closeAccount` (157) | `status == CLOSED` | ST-11 | ST-03 | ✔ |
| `calculateInterest` (170) | `PREMIUM ? 5 : 3` | WB-12 `calculateInterest_premiumHesap_dogruFaiz` | WB-11 `calculateInterest_standartHesap_dogruFaiz` | ✔ |
| `requireActive` (187) | `status != ACTIVE` | EP-04, EP-10 | EP-01 | ✔ |
| `validateTransferParties` (194) | `source.status != ACTIVE` | DT-02 | DT-01 | ✔ |
| `ensureSufficientBalance` (200) | `amount >= balance` | BVA-06 | BVA-07 | ✔ |
| `checkDepositLimit` (206) | `PREMIUM ? 50.000 : 10.000` | BVA-11 | BVA-03 | ✔ |
| `checkDepositLimit` (207) | `amount > limit` | BVA-04, BVA-12 | BVA-03, BVA-11 | ✔ |
| `checkDailyWithdrawalLimit` (215) | `PREMIUM` | WB-14 `withdraw_gunlukLimitKontrol_premium` | WB-13 `withdraw_gunlukLimitKontrol_standart` | ✔ |
| `checkDailyWithdrawalLimit` (216) | `total >= 20.000` | WB-14 (20.000,01) | BVA-10 (ilk 15.000 TL çekim) | ✔ |
| `checkDailyWithdrawalLimit` (220) | `total > 5.000` | WB-13 (5.000,01), BVA-08 | BVA-07 | ✔ |
| `validateUpgrade` (250) — TDD | `status != ACTIVE` | TDD-03, TDD-04 | TDD-01 | ✔ |
| `validateUpgrade` (253) — TDD | `PREMIUM` | TDD-05 | TDD-01 | ✔ |
| `validateUpgrade` (256) — TDD | `balance < 1.000` | TDD-02 | TDD-01 | ✔ |

`TransactionService`'te hiç `if/else` yoktur (dal sayısı 0); 14 satırın tamamı çalışıyor.

**Kapsama %100, ama hata bitmedi.** Beyaz kutu aşamasının en önemli bulgusu bu oldu. Kapsama yalnızca **var olan** dalları ölçer; kodda hiç yazılmamış bir kontrolü göremez. Gereksinimle kod satır satır karşılaştırıldığında iki eksik bulundu:

| Test | Eksik olan kontrol | Hata |
|------|--------------------|------|
| WB-01 `withdraw_dondurulmusHesap_reddedilmeli` | `withdraw` metodunda `requireActive(account)` çağrısı yok (R-3.3). `deposit` ve `calculateInterest`'te var. | H-10 |
| WB-02 `withdraw_oncekiGununCekimleri_limiteSayilmamali` | Günlük çekim toplamı hesaplanırken tarih filtresi yok, önceki günlerin çekimleri de sayılıyor (Bölüm 3, G-6). Test, dünkü tarihli bir çekim kaydını doğrudan repository'ye ekleyerek kuruldu; gerçekten bir gün beklenemeyeceği için test verisi kontrol edildi. | H-11 |

Kod okuması sırasında kara kutu hatalarının kök nedenleri de görüldü. Bunlar Bölüm 9'da ilgili hatanın yanında verildi (ör. H-02: `ensureSufficientBalance`'ta `>=`; H-06: faizde `longValue()` ve tamsayı bölmesi).

---

## 4. TDD Uygulaması

- **Özellik:** Hesap türü yükseltme, STANDARD → PREMIUM ([ODEV_REHBERI §5.3](ODEV_REHBERI.md) seçeneklerinden biri). Kurallar:
  - Yalnızca **ACTIVE** hesap yükseltilebilir; değilse 409.
  - Hesap zaten PREMIUM ise 409.
  - Bakiye **en az 1.000 TL** olmalı (sınır dahil); değilse 422.
- **Test sınıfı:** `src/test/java/tr/edu/sakarya/bil002/tdd/AccountUpgradeTddTest.java` (TDD-01 … TDD-07)
- **Kod:** `AccountService.upgradeAccount` / `validateUpgrade` ve `POST /api/accounts/{accountNumber}/upgrade` uç noktası (`AccountController`).
- **Kurallar:**
  - Yeni kod sınıfların **sonuna** eklendi; hocanın kodundaki satır numaraları (beyaz kutu tablosu) kaymadı. `git diff` ile `AccountService` satır 1–229'un değişmediği doğrulandı.
  - Her döngüde önce test (red), sonra kod (green) **ayrı commit** olarak atıldı.
  - Red commit'leri CI'ı kırmızıya çevirmesin diye yerelde tutuldu ve green commit'iyle birlikte push edildi. Pipeline yalnızca push edilen son commit'te çalıştığı için her push yeşil kaldı.

**Döngüler:**

| # | Test (red) | Kırmızı çıktısı | Yeşil: en küçük kod değişikliği | Red commit | Green commit |
|---|------------|-----------------|---------------------------------|------------|--------------|
| 1 | TDD-01: 1.000 TL bakiyeli ACTIVE STANDARD hesap PREMIUM olur, bakiye değişmez | `AccountUpgradeTddTest.java:[27,39] cannot find symbol` (metot yok, derleme hatası) | `upgradeAccount`: hesabı bul, türü PREMIUM yap, kaydet. Hiç kontrol yok | `182e995` | `740d286` |
| 2 | TDD-02: 999,99 TL → reddedilmeli | `Expected InsufficientBalanceException to be thrown, but nothing was thrown` | `if (balance < 1000.0) throw new InsufficientBalanceException(...)` (sabit sayı bilerek bırakıldı) | `7a29791` | `4f4efa1` |
| 3 | TDD-03: FROZEN (5.000 TL) → 409; TDD-04: CLOSED (0 TL) → 409 | FROZEN: `nothing was thrown`. CLOSED: `expected InvalidAccountStateException but was InsufficientBalanceException` | Durum kontrolü eklendi ve bakiye kontrolünün **önüne** konuldu | `7b03b0b` | `4c90723` |
| 4 | TDD-05: zaten PREMIUM (5.000 TL) → 409 | `nothing was thrown` | `if (PREMIUM.equals(type)) throw new InvalidAccountStateException(...)` | `f77cdf2` | `6dd6be5` |
| 5 | TDD-06: `POST /upgrade` → 200, `accountType = PREMIUM`; TDD-07: 999,99 TL → 422 (MockMvc) | `Status expected:<200> but was:<404>` ve `expected:<422> but was:<404>` | `AccountController`'a `@PostMapping("/{accountNumber}/upgrade")`. 422 için ek kod gerekmedi; mevcut `GlobalExceptionHandler` istisnayı zaten 422'ye çeviriyordu | `d4f1e08` | `3a1e984` |

**Yeniden düzenleme (Refactor), commit `450a126`:**
- `1000.0` sihirli sayısı `MIN_UPGRADE_BALANCE` sabitine taşındı.
- Üç `if` kontrolü `validateUpgrade(Account)` metoduna ayrıldı. Kontrol sırası (durum → tür → bakiye) belgelendi.
- Başarılı yükseltme loglanıyor (`LOG.info`).
- Davranış değişmedi: 7 TDD testi ve tüm test takımı yeşil kaldı.

**Gözlemler:**
- **Her kod satırını bir test zorladı.** Örneğin durum kontrolünün bakiye kontrolünden önce gelmesi bir tasarım tercihi olarak değil, TDD-04'ün kırmızı çıktısıyla ortaya çıktı: CLOSED hesap bakiye 0 olduğu için yanlış nedenle (422) reddediliyordu.
- **Sınır iki taraftan kilitli.** TDD-01 (tam 1.000) ve TDD-02 (999,99) birlikte `<` ile `<=` karışıklığını önlüyor. Uygulamadaki H-02 ve H-05 tam olarak bu tür bir karışıklıktan kaynaklanıyor.
- **Test verisi tek kuralı ölçecek şekilde seçildi.** FROZEN testinde bakiye 5.000 TL; böylece yalnızca durum kuralı devreye giriyor. CLOSED testinde hesap bakiye 0 iken kapatıldı; böylece hazırlık adımı H-07'ye dayanmıyor.
- **5. döngü bir tasarım tercihi.** Rehber bu özellik için uç nokta şart koşmuyor. Özelliğin Postman/HTTP üzerinden kullanılabilmesi ve hata kodlarının da doğrulanabilmesi için eklendi. Canlı serviste hocanın orijinal kodu çalıştığı için bu uç nokta orada yoktur (canlıda 404; bkz. Bölüm 6).

---

## 5. BDD Senaryoları

- **Feature dosyaları:** `src/test/resources/features/` (hocanın `ornek_senaryo.feature` dosyasına ek olarak 6 dosya)
- **Adım tanımları:** `src/test/java/tr/edu/sakarya/bil002/bdd/`
- **Çalıştırıcı:** Cucumber 7 (JUnit Platform), Spring ile entegre. `mvn test` sırasında diğer testlerle birlikte çalışır.
- **Toplam:** 48 senaryo geçiyor (hocanın 2 örneği dahil), 16 senaryo `@hata` etiketli ve bir hatayı yakaladığı için kırmızı. Scenario Outline'ların her Examples satırı ayrı senaryo olarak sayıldı.

| Feature Dosyası | Senaryo Sayısı | Açıklama | Sonuç |
|-----------------|:--------------:|----------|-------|
| `hesap_acma.feature` | 11 | Geçerli bilgilerle açılış (STANDARD/PREMIUM, kuruşlu bakiye), bakiye verilmezse 0, geçersiz ad/tür (Outline), yalnızca boşluktan oluşan ad, negatif başlangıç bakiyesi, iki hesabın farklı numara alması | 10 ✔, 1 ✘ (H-12) |
| `para_cekme.feature` | 13 | Yeterli bakiyeyle çekim, tam bakiye, bakiyeden fazlası, sıfır/negatif tutar (Outline), günlük limit dolana kadar / aşan çekim (Outline, STANDARD ve PREMIUM), önceki günün çekimleri, dondurulmuş hesap | 9 ✔, 4 ✘ (H-02, H-05, H-11, H-10) |
| `transfer.feature` | 10 | İki aktif hesap arasında transfer, bakiyenin tamamı, bakiyeden fazlası, sıfır/negatif tutar, dondurulmuş kaynak / hedef, aynı hesap, var olmayan hesap, transferin günlük çekim limitine sayılmaması | 8 ✔, 2 ✘ (H-03, H-04) |
| `hesap_durumu.feature` | 12 | §4.2 durum geçiş tablosunun 11 satırı iki Scenario Outline ile (izin verilen / reddedilen geçişler) | 8 ✔, 4 ✘ (H-07 ×3, H-08) |
| `faiz.feature` | 9 | Faiz örnekleri (Outline: 3 tam TL + 3 kuruşlu; 5'i gereksinimdeki örnek tablosundan, PREMIUM 2.400 TL ek), faiz kaydının işlem geçmişine düşmesi, FROZEN/CLOSED hesaba faiz uygulanmaması | 6 ✔, 3 ✘ (H-06 ×3) |
| `islem_gecmisi.feature` | 7 | En yeniden en eskiye sıralama, hesap açma ve durum değişikliklerinin kayıt oluşturmaması, her durumda sorgulanabilme (Outline), var olmayan hesap, reddedilen yatırma/çekmenin FAILED kaydı | 5 ✔, 2 ✘ (H-09 ×2) |
| `ornek_senaryo.feature` (hocanın) | 2 | Para yatırma örnekleri, değiştirilmedi | 2 ✔ |
| **Toplam** | **64** | | **48 ✔, 16 ✘** |

**Altyapı:**
- **`SenaryoBaglami`** (`@Component @ScenarioScope`): her senaryo için yeniden oluşturulur. Adım sınıfları arasında hesabı, oluşan hatayı ve işlemden önceki bakiyeleri paylaştırır. `dene(...)` metodu işlemi çalıştırır, oluşan istisnayı yakalar ve "bakiye değişmemeli" kontrolü için eski bakiyeyi saklar.
- **`OrtakAdimlar`**: birden çok feature'da kullanılan adımlar (hesap hazırlama, bakiye ve durum kontrolleri). Feature'larda iş dilinde yazılan red nedeni ("yetersiz bakiye", "hesap durumu uygun değil", "limit aşımı" …) burada istisna türüne eşlenir; senaryolarda kod ayrıntısı geçmez.
- Konuya göre adım sınıfları: `HesapAcmaAdimlari`, `ParaCekmeAdimlari`, `TransferAdimlari`, `HesapDurumuAdimlari`, `FaizAdimlari`, `IslemGecmisiAdimlari`. Hocanın `ParaYatirmaAdimlari` sınıfına dokunulmadı; onun cümleleri tekrar tanımlanmadı.

**Örnek senaryo** (`para_cekme.feature`, `@hata` etiketli; H-02'yi yakalar):

```gherkin
Scenario: Bakiyenin tamamı çekilebilmeli
  # R-3.4: bakiyenin tamamı çekilebilir, çekim sonrası bakiye 0 olabilir. Rapor: H-02
  Given STANDARD türünde aktif bir hesap var ve bakiyesi 1000 TL
  When hesaptan 1000 TL çekilir
  Then işlem başarılı olmalı
  And hesabın bakiyesi 0 TL olmalı
```

**Gözlemler:**
- `@hata` etiketi yalnızca hatalı örneklere konuldu. Örneğin faiz Outline'ında tam TL çıkan örnekler yeşil kalırken yalnızca kuruşlu örneklerin Examples bloğu `@hata` ile işaretlendi. Böylece aynı kuralın doğru çalışan kısmı CI'da test edilmeye devam ediyor.
- Hazırlık adımları başka bir hataya dayanmamalı. İşlem geçmişi senaryosunda CLOSED hesap hazırlanırken bakiye çekimle değil transferle sıfırlandı; aksi hâlde senaryo H-02'ye (tam bakiye çekilemiyor) takılırdı.
- **H-12 BDD ile bulundu.** Hesap açma senaryoları gereksinimdeki her kural için tek tek yazılınca, kara kutu aşamasında atlanan R-1.4 (negatif başlangıç bakiyesi) ortaya çıktı.

---

## 6. Entegrasyon ve API Testleri

API iki düzeyde test edildi:

| Düzey | Dosya | Nasıl çalışır | Sonuç |
|-------|-------|---------------|-------|
| **Entegrasyon (MockMvc)** | `integration/AccountControllerIntegrationTest.java` (IT-01 … IT-30), `integration/TransactionControllerIntegrationTest.java` (IT-31 … IT-40) | Spring uygulaması test içinde ayağa kalkar; istekler controller → servis → H2 veritabanı zincirinin tamamından geçer. `mvn test` ile CI'da çalışır. | 40 test: 35 ✔, 5 ✘ (`@Tag("hata")`) |
| **API (Postman)** | `docs/postman/bankaccount.postman_collection.json` (+ `yerel.postman_environment.json`) | Çalışan sunucuya gerçek HTTP istekleri. Newman (Postman'in komut satırı çalıştırıcısı) ile yerelde ve canlı serviste çalıştırıldı. | 67 istek, 7 klasör (aşağıda) |

### 6.1 Postman koleksiyonu

- **Doğrulama:** her istekte `pm.test(...)` ile durum kodu ve JSON gövdesi kontrol edilir. Koleksiyon genelinde ayrıca "yanıt süresi < 2 sn" kontrolü vardır.
- **Değişkenler:** ilk isteklerde açılan hesapların numarası `pm.environment.set("hesapNo", ...)` ile ortam değişkenine yazılır. Sonraki istekler bu numarayı adreste `{{hesapNo}}` olarak kullanır (`aliciNo`, `kapanacakNo`, `premiumNo` … aynı şekilde).
- **Ortam:** sunucu adresi `{{baseUrl}}` değişkenidir. Aynı koleksiyon yalnızca bu değer değiştirilerek hem yerelde hem canlı serviste çalıştı. Canlı adres kişisel token içerdiği için canlı ortam dosyası commit edilmedi (`.gitignore`).
- **Sıra:** klasörler sırayla çalıştırılır. Kırmızı beklenen istekler ayrı bir klasörde toplandı (klasör 7); her biri kendi hesabını açar, böylece birbirinin sonucunu etkilemez.

**Çalıştırma özeti** (Newman, 10.12.2026):

| Ortam | Klasörler | İstek | Kontrol (`pm.test`) | Başarısız kontrol | Ort. yanıt süresi |
|-------|-----------|------:|--------------------:|------------------:|------------------:|
| Yerel (`localhost:8080`) | 1 – 6 | 47 | 149 | 0 | 10 ms |
| Yerel | 7 – Bilinen hatalar | 20 | 44 | 14 (12 `[HATA]` isteği) | 5 ms |
| Canlı servis | 1 – 5 | 42 | 135 | 0 | 179 ms |
| Canlı servis | 7 – Bilinen hatalar | 20 | 44 | 14 (12 `[HATA]` isteği) | 189 ms |

Klasör 6 (TDD ile eklenen `/upgrade`) canlıda çalıştırılmadı: canlıda hocanın orijinal kodu çalıştığı için bu uç nokta orada yoktur ve 404 döner.

**Klasör 1 – 6: beklenen davranışlar.** Gerçekleşen kodlar yerel ve canlı koşudan alındı; tüm kontroller geçti.

| Test ID | Metot | Endpoint | İstek | Beklenen Kod | Gerçekleşen (yerel / canlı) | Sonuç |
|---------|-------|----------|-------|:------------:|:---------------------------:|:-----:|
| API-01 | POST | `/api/accounts` | STANDARD, 1.000 TL | 201 | 201 / 201 | ✔ |
| API-02 | POST | `/api/accounts` | Alıcı hesap, 500 TL | 201 | 201 / 201 | ✔ |
| API-03 | POST | `/api/accounts` | Bakiye gönderilmeden (→ 0,00) | 201 | 201 / 201 | ✔ |
| API-04 | POST | `/api/accounts` | PREMIUM, 2.400 TL | 201 | 201 / 201 | ✔ |
| API-05 | GET | `/api/accounts` | Tüm hesaplar | 200 | 200 / 200 | ✔ |
| API-06 | GET | `/api/accounts/{hesapNo}` | Hesap bilgisi | 200 | 200 / 200 | ✔ |
| API-07 | POST | `/api/accounts` | Boş sahip adı | 400 | 400 / 400 | ✔ |
| API-08 | POST | `/api/accounts` | Tür `GOLD` | 400 | 400 / 400 | ✔ |
| API-09 | POST | `/api/accounts` | Bozuk JSON | 400 | 400 / 400 | ✔ |
| API-10 | DELETE | `/api/accounts` | Desteklenmeyen metot | 405 | 405 / 405 | ✔ |
| API-11 | POST | `/api/accounts/{hesapNo}/deposit` | 500 TL | 200 | 200 / 200 | ✔ |
| API-12 | POST | `/api/accounts/{hesapNo}/deposit` | `amount` alanı yok | 400 | 400 / 400 | ✔ |
| API-13 | POST | `/api/accounts/{hesapNo}/deposit` | Negatif tutar | 400 | 400 / 400 | ✔ |
| API-14 | POST | `/api/accounts/{hesapNo}/deposit` | STANDARD 10.000,01 TL | 422 | 422 / 422 | ✔ |
| API-15 | POST | `/api/accounts/0000000000/deposit` | Olmayan hesap | 404 | 404 / 404 | ✔ |
| API-16 | POST | `/api/accounts/{hesapNo}/withdraw` | 200 TL | 200 | 200 / 200 | ✔ |
| API-17 | POST | `/api/accounts/{hesapNo}/withdraw` | Bakiyeden fazla (5.000 TL) | 422 | 422 / 422 | ✔ |
| API-18 | POST | `/api/accounts/{hesapNo}/withdraw` | Negatif tutar | 400 | 400 / 400 | ✔ |
| API-19 | POST | `/api/accounts/0000000000/withdraw` | Olmayan hesap | 404 | 404 / 404 | ✔ |
| API-20 | GET | `/api/accounts/{hesapNo}` | Reddedilen istekler bakiyeyi değiştirmemiş (G-4) | 200 | 200 / 200 | ✔ |
| API-21 | POST | `/api/accounts/{premiumNo}/interest` | PREMIUM 2.400 TL → faiz 10 TL | 200 | 200 / 200 | ✔ |
| API-22 | GET | `/api/accounts/{hesapNo}/transactions` | Geçmiş, en yeni önce | 200 | 200 / 200 | ✔ |
| API-23 | GET | `/api/transactions/{hesapNo}` | Geçmiş (alternatif yol) | 200 | 200 / 200 | ✔ |
| API-24 | GET | `/api/accounts/0000000000/transactions` | Olmayan hesap | 404 | 404 / 404 | ✔ |
| API-25 | GET | `/api/transactions/0000000000` | Olmayan hesap (alternatif yol) | 404 | 404 / 404 | ✔ |
| API-26 | POST | `/api/transactions/transfer` | 300 TL | 200 | 200 / 200 | ✔ |
| API-27 | GET | `/api/accounts/{aliciNo}` | Alıcı bakiyesi 800 TL | 200 | 200 / 200 | ✔ |
| API-28 | GET | `/api/accounts/{hesapNo}` | Gönderen bakiyesi 1.000 TL | 200 | 200 / 200 | ✔ |
| API-29 | POST | `/api/transactions/transfer` | `toAccount` alanı yok | 400 | 400 / 400 | ✔ |
| API-30 | POST | `/api/transactions/transfer` | Tutar 0 | 400 | 400 / 400 | ✔ |
| API-31 | POST | `/api/transactions/transfer` | Olmayan alıcı | 404 | 404 / 404 | ✔ |
| API-32 | POST | `/api/transactions/transfer` | Bakiyeden fazla | 422 | 422 / 422 | ✔ |
| API-33 | POST | `/api/accounts/{aliciNo}/freeze` | ACTIVE → FROZEN | 200 | 200 / 200 | ✔ |
| API-34 | POST | `/api/accounts/{aliciNo}/deposit` | FROZEN hesaba yatırma | 409 | 409 / 409 | ✔ |
| API-35 | POST | `/api/accounts/{aliciNo}/interest` | FROZEN hesaba faiz | 409 | 409 / 409 | ✔ |
| API-36 | POST | `/api/transactions/transfer` | FROZEN hesaptan transfer | 409 | 409 / 409 | ✔ |
| API-37 | POST | `/api/accounts/{aliciNo}/unfreeze` | FROZEN → ACTIVE | 200 | 200 / 200 | ✔ |
| API-38 | POST | `/api/accounts/{aliciNo}/unfreeze` | ACTIVE hesabı çözme | 409 | 409 / 409 | ✔ |
| API-39 | GET | `/api/accounts/{aliciNo}` | Reddedilenler bakiyeyi değiştirmemiş (800 TL) | 200 | 200 / 200 | ✔ |
| API-40 | POST | `/api/accounts/{kapanacakNo}/close` | Bakiyesi 0 olan hesap → CLOSED | 200 | 200 / 200 | ✔ |
| API-41 | POST | `/api/accounts/{kapanacakNo}/close` | Kapalı hesabı tekrar kapatma | 409 | 409 / 409 | ✔ |
| API-42 | POST | `/api/accounts/{kapanacakNo}/freeze` | Kapalı hesabı dondurma | 409 | 409 / 409 | ✔ |
| API-43 | POST | `/api/accounts/{yukseltNo}/upgrade` | Bakiye tam 1.000 TL → PREMIUM (TDD) | 200 | 200 / — | ✔ |
| API-44 | POST | `/api/accounts/{yukseltAltNo}/upgrade` | Bakiye 999,99 TL (TDD) | 422 | 422 / — | ✔ |
| API-45 | POST | `/api/accounts/{yukseltNo}/upgrade` | Zaten PREMIUM (TDD) | 409 | 409 / — | ✔ |

**Klasör 7: bilinen hatalar (kırmızı beklenir).** Bu istekler gereksinimdeki doğru davranışı bekler; uygulama hatalı olduğu için kırmızıdır (JUnit'teki `@Tag("hata")` karşılığı). Hazırlık istekleri (hesap açma, dondurma) yeşildir ve tabloda gösterilmedi. Yerel ve canlı sonuçlar birebir aynı çıktı.

| İstek | Metot | Endpoint | Beklenen | Gerçekleşen (yerel = canlı) | Sonuç |
|-------|-------|----------|----------|-----------------------------|:-----:|
| [HATA H-01] 0 TL yatırma | POST | `/api/accounts/{hata1No}/deposit` | 400 | 200, işlem kabul edildi | ✘ H-01 |
| [HATA H-04] Aynı hesaba transfer | POST | `/api/transactions/transfer` | 400 | 200 | ✘ H-04 |
| [HATA H-06] Faiz: 1.000 × %3 / 12 | POST | `/api/accounts/{hata1No}/interest` | 200, bakiye 1.002,50 | 200, bakiye 1.002,00 | ✘ H-06 |
| [HATA H-02] Bakiyenin tamamını çekme | POST | `/api/accounts/{hata2No}/withdraw` | 200, bakiye 0 | 422 | ✘ H-02 |
| [HATA H-05] PREMIUM günlük toplam tam 20.000 | POST | `/api/accounts/{hata3No}/withdraw` | 200 | 422 | ✘ H-05 |
| [HATA H-07] Bakiyesi olan hesabı kapatma | POST | `/api/accounts/{hata4No}/close` | 409 | 200, hesap CLOSED | ✘ H-07 |
| [HATA H-08] FROZEN hesabı tekrar dondurma | POST | `/api/accounts/{hata5No}/freeze` | 409 | 200 | ✘ H-08 |
| [HATA H-10] FROZEN hesaptan çekim | POST | `/api/accounts/{hata5No}/withdraw` | 409 | 200 | ✘ H-10 |
| [HATA H-03] FROZEN hesaba transfer | POST | `/api/transactions/transfer` | 409 | 200 | ✘ H-03 |
| [HATA H-09] Reddedilen çekimin FAILED kaydı | GET | `/api/accounts/{hata6No}/transactions` | 200, WITHDRAWAL / FAILED kaydı var | 200, kayıt yok | ✘ H-09 |
| [HATA H-12] Negatif başlangıç bakiyesi | POST | `/api/accounts` | 400 | 201, hesap açıldı | ✘ H-12 |
| [HATA H-13] Olmayan hesabı sorgulama | GET | `/api/accounts/0000000000` | 404 | 200, boş gövde | ✘ H-13 |

H-11 (önceki günlerin çekimleri günlük limite sayılıyor) koleksiyonda yoktur: bu hatayı göstermek için dün tarihli bir çekim kaydı gerekir ve bu kayıt HTTP üzerinden oluşturulamaz. H-11 beyaz kutu (WB-02) ve BDD testleriyle gösterildi. H-14 ve H-15 eşzamanlılık hatalarıdır; Bölüm 7'de JMeter ile gösterildi.

### 6.2 MockMvc entegrasyon testleri

Rehberin şartı olan "her endpoint için en az bir başarılı ve bir hatalı istek" aşağıdaki gibi karşılandı. Hocanın iskeletindeki üç TODO metodu aynı adlarla dolduruldu (IT-01, IT-02, IT-03).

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

Testlerde yalnızca durum kodu değil, şunlar da doğrulandı:
- **Veritabanına yansıma:** her işlemden sonra hesap ayrı bir `GET` ile yeniden okunup bakiye ve durum kontrol edildi.
- **Reddedilen işlem hiçbir şeyi değiştirmez (G-4):** hata dönen isteklerden sonra bakiyenin aynı kaldığı kontrol edildi.
- **Hata gövdesi:** §7'deki biçim (`status`, `error`, `message`, `path`, `timestamp`) doğrulandı; eksik alan hatalarında mesajın alan adını içerdiği kontrol edildi.

### 6.3 Gözlemler

- **H-13 yalnızca bu düzeyde bulunabilirdi.** Hata servis katmanında değil, controller'da: bulunamayan hesapta `ResponseEntity.ok(null)` döndürülüyor (`AccountController` satır 46–51). Kara kutu, beyaz kutu ve BDD testleri servisi doğrudan çağırdığı için bu satıra hiç ulaşmaz. Hocanın ilk TODO'su (`getAccount_bulunamayan_404Donmeli`) tam olarak bu durumu hedefliyordu.
- **Servis düzeyinde bulunan hatalar HTTP üzerinden de görülüyor.** H-01, H-03, H-04 ve H-12 MockMvc'de; H-11, H-14 ve H-15 dışındaki tüm hatalar Postman'de tekrar üretildi. Yani hatalar yalnızca bir test aracının yan etkisi değil, istemcinin gördüğü gerçek davranış.
- **Canlı serviste de aynı 12 hata var.** Yerelde test ettiğimiz kod ile canlıdaki kod aynı davranıyor; bulgular yalnızca yerel ortama özgü değil.
- **Yanıt süresi farkı ağdan kaynaklanıyor.** Aynı istekler yerelde ortalama 10 ms, canlıda 179 ms sürdü. İkisinde de kodlar aynı; fark sunucuya gidip gelme süresinden geliyor. Tüm istekler koleksiyondaki 2 saniyelik sınırın çok altında kaldı.
- **MockMvc ile Postman birbirini tamamlıyor.** MockMvc hızlıdır ve her commit'te CI'da çalışır. Postman ise gerçek bir sunucuya dışarıdan bağlanan bir istemcinin bakış açısıdır ve aynı koleksiyon canlı servise de uygulanabilir.

---

## 7. Performans Testi Sonuçları

- **Araç:** Apache JMeter 5.6.3
- **Test planı:** [`performans/bankaccount-yuk-testi.jmx`](../performans/bankaccount-yuk-testi.jmx)
- **Sonuçlar:** [`performans/sonuclar/`](../performans/sonuclar/): ham sonuçlar (`sonuclar.csv`), HTML rapor (`html/index.html`), ayrıntılı özet ([`OZET.md`](../performans/sonuclar/OZET.md)) ve ekran görüntüleri.
- **Hedef:** yerel uygulama (`http://localhost:8080`, H2 bellek içi veritabanı). Canlı sunucu diğer öğrencilerle ortak kullanıldığı için ona yük verilmedi.
- **Çalıştırma** (GUI olmadan, JMeter'in önerdiği biçim):

```bash
jmeter -n -t performans/bankaccount-yuk-testi.jmx -l performans/sonuclar/sonuclar.csv -e -o performans/sonuclar/html
```

### 7.1 Test planı

![JMeter test planı](../performans/sonuclar/jmeter-test-plani.png)

| Grup | Kullanıcı | Süre / tekrar | Ne yapar |
|------|-----------|---------------|----------|
| setUp | 1 | bir kez | Transfer senaryosu için A ve B hesaplarını 100.000'er TL ile açar |
| **Senaryo 1:** Para yatırma + bakiye sorgulama | 50 (10 sn'de kademeli) | 60 sn | Her kullanıcı kendi hesabını bir kez açar; sonra döngüde 100 TL yatırır ve bakiyesini sorgular. İstekler arasında 300–700 ms düşünme süresi var |
| **Senaryo 2:** Eşzamanlı transfer | 20 (aynı anda) | 25 tekrar | Aynı iki hesap arasında A → B ve B → A yönünde 10 TL transfer (toplam 1.000 transfer). Düşünme süresi bilerek konmadı; amaç çakışma yaratmak |
| tearDown | 1 | bir kez | Bakiye tutarlılığını kontrol eder (aşağıda) |

Gruplar sırayla çalışır, böylece iki senaryonun ölçümleri birbirine karışmaz. Kullanıcı sayısı ve süreler komut satırından değiştirilebilir (`-Jkullanici`, `-Jsure`, `-JtransferKullanici`, `-JtransferTekrar`, `-Jhost`, `-Jport`). Plan önce 2 kullanıcılık kısa bir deneme koşusuyla doğrulandı, ardından tam yük verildi.

**Bakiye tutarlılığı kontrolü** (tearDown, JSR223 doğrulaması). Rehberin "bakiye tutarlılığını da kontrol edin" maddesi için iki kontrol yazıldı:
1. **Toplam korunmalı:** A + B = 200.000,00 TL. Transfer para yaratmaz ya da yok etmez.
2. **Bakiye geçmişle uyuşmalı:** A'nın son bakiyesi = 100.000 − giden transferler + gelen transferler (A'nın işlem geçmişindeki başarılı TRANSFER kayıtlarından hesaplanır).

### 7.2 Sonuçlar

| Senaryo | Kullanıcı Sayısı | İstek | Ort. Yanıt Süresi (ms) | 90p (ms) | Throughput (istek/sn) | Hata % |
|---------|:----------------:|------:|-----------------------:|---------:|----------------------:|-------:|
| S1 – Para yatır (100 TL) | 50 | 2.728 | 1,19 | 2 | 46,3 | 0,00 |
| S1 – Bakiye sorgula | 50 | 2.704 | 0,78 | 1 | 46,2 | 0,00 |
| S1 – Hesap aç (kullanıcı başına bir kez) | 50 | 50 | 2,96 | 4 | 5,0 | 0,00 |
| S2 – Transfer A → B | 20 | 500 | 14,89 | 31 | 601,7 ¹ | **24,20** |
| S2 – Transfer B → A | 20 | 500 | 14,53 | 27 | 606,1 ¹ | **27,20** |
| **Toplam** (setUp/tearDown dahil) | — | 6.487 | 3,12 | 7 | 105,4 | 3,99 |

¹ Senaryo 2'nin 1.000 isteği yaklaşık 0,8 saniyede bitti. Bu yüzden sayı, S1'in 60 saniyelik ortalamasıyla doğrudan karşılaştırılamaz; kısa süreli bir patlamanın hızıdır.

![JMeter HTML raporu: Statistics tablosu](../performans/sonuclar/jmeter-istatistik.png)

![JMeter HTML raporu: Errors tablosu](../performans/sonuclar/jmeter-hatalar.png)

Errors tablosunda üç satır vardır:
- **257 adet HTTP 500**, transfer isteklerinden.
- **2 adet tearDown doğrulama hatası:** "toplam bakiye değişti" ve "bakiye işlem geçmişiyle uyuşmuyor".

### 7.3 Yorum

**Darboğaz var mı? Senaryo 1'de yok.**
- 50 eşzamanlı kullanıcıda hiç hata oluşmadı.
- Para yatırmada ortalama yanıt süresi 1,19 ms, 90. persentil 2 ms. Bakiye sorgulamada ortalama 0,78 ms, 90p 1 ms. Yani isteklerin %90'ı 2 ms'den kısa sürede yanıtlandı.
- Saniyede yaklaşık 92 istek işlendi (46,3 + 46,2). Bu sayıyı sunucu değil, kullanıcıların düşünme süresi sınırlıyor: 50 kullanıcı her istek arasında ortalama yarım saniye bekliyor. Sunucu bu yükte zorlanmadı.
- Yanıt süreleri 60 saniye boyunca yükselmedi (en yavaş yatırma isteği 9 ms). Bu yükte birikme ya da yavaşlama gözlenmedi.
- *Sınırlılık:* veritabanı bellek içi H2'dir ve istemci ile sunucu aynı bilgisayarda çalıştı. Gerçek bir ağda ve disk üzerindeki bir veritabanında süreler daha yüksek olur (Bölüm 6'da canlı servisin ağ gecikmesiyle ortalaması 179 ms idi).

**Eşzamanlılık bir hataya yol açtı mı? Evet, iki ayrı hataya.**

1. **Deadlock → HTTP 500 (H-15).** 1.000 transferin 257'si (%25,7) HTTP 500 ile sonuçlandı. Uygulama logunda:
   ```
   CannotAcquireLockException: Deadlock detected. The current transaction was rolled back. Details: "ACCOUNTS"
   ```
   A → B transferi önce A'yı, B → A transferi önce B'yi kilitliyor. Aynı anda çalışınca ikisi de diğerinin kilidini bekliyor; veritabanı birini geri alıyor. Uygulama bu durumda isteği yeniden denemiyor ve anlamlı bir hata kodu da vermiyor. §7'ye göre 500 yalnızca beklenmeyen hatalar için kullanılmalı. Transfer yanıt sürelerinin Senaryo 1'deki para yatırmaya göre on kattan fazla yüksek olması da (ort. ~15 ms, en yavaş 128 ms) bu kilit beklemesinden kaynaklanıyor.

2. **Kayıp güncelleme (H-14): bakiyeler bozuluyor.** tearDown'daki iki kontrol de kırmızı oldu. Tesadüf olmadığını göstermek için test üç kez koşuldu; üçünde de bakiyeler işlem geçmişiyle uyuşmadı:

   | Koşu | A | B | A + B (beklenen 200.000,00) | A (geçmişe göre beklenen) | Fark |
   |------|--:|--:|----------------------------:|--------------------------:|-----:|
   | 1 (kayıtlı sonuç) | 100.070,00 | 100.000,00 | **200.070,00** | 99.850,00 | +220,00 |
   | 2 | 100.170,00 | 100.010,00 | **200.180,00** | 100.580,00 | −410,00 |
   | 3 | 99.910,00 | 100.090,00 | 200.000,00 | 100.240,00 | **−330,00** |

   Koşu 2 ve 3'te Senaryo 1 kısaltıldı (1 kullanıcı, 1 sn); Senaryo 2 aynı kaldı.

   - Koşu 1 ve 2'de sistem **yoktan para yarattı** (70 TL ve 180 TL).
   - Koşu 3'te toplam tesadüfen doğru çıktı, ama A hesabında 330 TL fark var. Bu farkı yalnızca ikinci kontrol (geçmişle uyum) yakaladı. Sadece toplamı kontrol etseydik bu koşu "başarılı" görünecekti.

   Kod incelemesinde nedeni görüldü: `Account` sınıfında `@Version` (iyimser kilit) ya da satır kilidi yok. Bakiye "oku → hesapla → yaz" biçiminde kilitsiz güncelleniyor. Aynı bakiyeyi aynı anda okuyan iki işlemden ikincisi, birincinin yazdığını eziyor; birincinin güncellemesi kayboluyor.

**Sonuç.** Tek kullanıcının yaptığı işlemlerde performans sorunu yok. Ancak aynı hesaba eşzamanlı erişimde uygulama hem isteklerin dörtte birini 500 ile reddediyor, hem de başarılı görünen işlemlerde bakiyeleri bozuyor. İkinci sorun bir bankacılık uygulamasında en ağır hata türüdür: para kaybı ya da yoktan para oluşması (G-5: transfer bütünlüğü). Bu iki hata birim, entegrasyon ve BDD testlerinde görünmez, çünkü o testler işlemleri tek tek ve sırayla çalıştırır. Yalnızca yük altında ortaya çıktılar. Hatalar düzeltilmedi, Bölüm 9'da H-14 ve H-15 olarak raporlandı.

---

## 8. CI/CD Pipeline

- **Dosya:** [`.github/workflows/ci.yml`](../.github/workflows/ci.yml) (hocanın verdiği hâliyle kullanıldı, değiştirilmedi)
- **Tetikleyici:** `main` ve `develop` dallarına her push ve pull request
- **Ortam:** GitHub Actions, `ubuntu-latest`, Java 17 (Temurin), Maven bağımlılıkları önbellekte

**Adımlar** (commit `64a894a`'nın çalışması, #22; süreler GitHub API'sinden):

| # | Adım | Ne yapar | Kırmızı olursa pipeline kırılır mı? | Süre |
|---|------|----------|:-----------------------------------:|-----:|
| 1 | Checkstyle kontrolü | `mvn checkstyle:check` | Evet | 7 sn |
| 2 | Derleme | `mvn compile` | Evet | 3 sn |
| 3 | Testleri çalıştır | `mvn test -DexcludedGroups=hata`: `hata` etiketi olmayan tüm testler | Evet | 15 sn |
| 4 | Bulunan hata testlerini çalıştır | `mvn test -Dgroups=hata`: yalnızca hatayı yakalayan testler | **Hayır** (`continue-on-error`) | 11 sn |
| 5 | Hata testlerinin özeti | Adım 4'ün sonuçlarını sayıp Summary sayfasına yazar | Hayır | < 1 sn |
| 6 | JaCoCo raporu + yüklemeler | Kapsama raporu, Surefire XML ve Checkstyle raporu "Artifacts" olarak yüklenir | Hayır | 7 sn |
| | **Toplam** | | | **55 sn** |

**Çalışma ekranı** (Actions → BIL002 CI Pipeline → #22):

![GitHub Actions: commit 64a894a çalışması, durum Success](img/ci-pipeline.png)

Ekrandaki **"Annotations: 1 error — Process completed with exit code 1"** satırı beklenen bir durumdur: 4. adımda çalışan `@hata` testleri kırmızı olduğu için Maven 1 koduyla çıkar. Bu adım `continue-on-error: true` ile tanımlı olduğundan pipeline'ın sonucu **Success** kalır.

**Summary sayfasındaki `@hata` özeti** (5. adımın yazdığı metin):

> **Bulunan hata testleri (@hata)**
> - Toplam: **36**
> - Hatayı yakalayan (kırmızı): **36**
> - Geçen (hata artık yakalanmıyor olabilir): **0**

36 testin dağılımı:

| Test sınıfı / dosya | `@hata` testi | Kırmızı |
|---------------------|--------------:|--------:|
| `AccountServiceBlackBoxTest` (kara kutu) | 13 | 13 |
| `AccountServiceWhiteBoxTest` (beyaz kutu) | 2 | 2 |
| `AccountControllerIntegrationTest` | 3 | 3 |
| `TransactionControllerIntegrationTest` | 2 | 2 |
| Cucumber (`@hata` senaryoları, 6 feature) | 16 | 16 |
| **Toplam** | **36** | **36** |

"Geçen" sayısının 0 olması önemli bir kontroldür: `@hata` etiketli bir test geçmeye başlarsa ya hata artık yakalanmıyordur ya da test yanlış yazılmıştır. Bu durumda özet bunu hemen gösterir. Ana takımda (3. adım) **134 test** çalışır ve hepsi geçer: kara kutu 32, beyaz kutu 12, TDD 7, entegrasyon 35, BDD 48.

**Geçmiş:** repodaki **22 çalışmanın tamamı yeşil** (ilk commit'ten `64a894a`'ya kadar). Bunu sağlamak için iki kurala uyuldu:
1. Bir hatayı yakalayan her test, commit edilmeden önce `@Tag("hata")` / `@hata` ile etiketlendi.
2. TDD'nin kırmızı commit'leri yerelde tutuldu ve yeşil commit'le birlikte push edildi (Bölüm 4). Pipeline yalnızca push edilen son commit'te çalıştığı için hiçbir push kırmızı kalmadı.

---

## 9. Bulunan Hatalar

Toplam **15 hata** bulundu. Hiçbiri düzeltilmedi; her birini yakalayan testler `@Tag("hata")` / `@hata` ile etiketli ve kırmızı (Bölüm 8). "Hangi teknikle bulundu" sütunu hatayı **ilk** yakalayan tekniği gösterir. Aynı hatayı sonradan gösteren diğer testler ayrıntı tablosunda "Yakalayan test" satırındadır.

**Etki seviyelerine göre dağılım:** Kritik 3 · Yüksek 6 · Orta 5 · Düşük 1

| Hata No | Açıklama | İhlal edilen gereksinim | Hangi Teknikle Bulundu | Etki Seviyesi |
|---------|----------|-------------------------|------------------------|---------------|
| H-01 | 0 TL para yatırma kabul ediliyor | R-2.2, §7 | EP, BVA | Orta |
| H-02 | Bakiyenin tamamı çekilemiyor | R-3.4 | BVA | Orta |
| H-03 | Dondurulmuş (FROZEN) hesaba transfer yapılabiliyor | R-4.3, §4.3 | Karar tablosu | Yüksek |
| H-04 | Bir hesaptan aynı hesaba transfer yapılabiliyor | R-4.4, §7 | Karar tablosu | Yüksek |
| H-05 | PREMIUM günlük çekim limiti "dahil" değil, tam 20.000 TL reddediliyor | Bölüm 3, R-3.5 | BVA | Orta |
| H-06 | Aylık faiz kuruşa yuvarlanmıyor, tam TL'ye aşağı kesiliyor | R-8.3 | EP | **Kritik** |
| H-07 | Bakiyesi olan hesap kapatılabiliyor | R-7.2, §4.2 | Durum geçişi | **Kritik** |
| H-08 | Zaten dondurulmuş hesap tekrar dondurulabiliyor | R-5.1, §4.2 | Durum geçişi | Orta |
| H-09 | Reddedilen yatırma/çekme denemeleri FAILED olarak kaydedilmiyor | R-2.7, R-3.8, Bölüm 6 | EP | Düşük |
| H-10 | Dondurulmuş hesaptan para çekilebiliyor | R-3.3, §4.3 | Beyaz kutu (kod incelemesi) | Yüksek |
| H-11 | Önceki günlerin çekimleri günlük limite sayılıyor | Bölüm 3, R-3.5, G-6 | Beyaz kutu | Yüksek |
| H-12 | Negatif başlangıç bakiyesiyle hesap açılabiliyor | R-1.4, §7 | BDD | Yüksek |
| H-13 | Olmayan hesap sorgusunda 404 yerine boş gövdeli 200 dönüyor | R-10.2, §7, G-3 | API / entegrasyon | Orta |
| H-14 | Eşzamanlı transferlerde kayıp güncelleme: bakiyeler bozuluyor, toplam para değişiyor | G-5, R-4.6 | Performans | **Kritik** |
| H-15 | Ters yönlü eşzamanlı transferlerde deadlock, istek HTTP 500 ile düşüyor | §7, R-4.6 | Performans | Yüksek |

### Hata ayrıntıları

Yeniden üretme adımları HTTP istekleriyle verildi. `{A}`, `{B}` açılan hesapların numarasıdır. "Hesap aç (X TL)" şu isteği ifade eder:
`POST /api/accounts` gövde `{"ownerName": "Test", "accountType": "STANDARD", "initialBalance": X}`.

#### H-01: 0 TL para yatırma kabul ediliyor

| Alan | Açıklama |
|------|----------|
| İhlal edilen gereksinim | R-2.2 (`amount` kesinlikle sıfırdan büyük olmalı; 0 dahil reddedilir), §7 (geçersiz girdi → 400) |
| Yeniden üretme adımları | 1) Hesap aç (1.000 TL) → `{A}`<br>2) `POST /api/accounts/{A}/deposit` gövde `{"amount": 0}` |
| Beklenen | `400 Bad Request`; bakiye ve işlem geçmişi değişmez |
| Gerçekleşen | `200 OK`; işlem kabul ediliyor ve geçmişe 0 TL'lik bir DEPOSIT / SUCCESS kaydı düşüyor |
| Kök neden | `AccountService.java:79`: kontrol `amount < 0`, olması gereken `amount <= 0` |
| Yakalayan test | `AccountServiceBlackBoxTest.deposit_sifirMiktar_reddedilmeli` (EP-02), `AccountServiceBlackBoxTest.deposit_sifirTL_sinirDegeri` (BVA-01), `AccountControllerIntegrationTest.deposit_sifirTutar_400Donmeli` (IT-16), Postman `[HATA H-01] 0 TL yatırma` |
| Hangi teknikle bulundu | EP (geçersiz sınıf `amount ≤ 0`) ve BVA (alt sınırın kendisi); API ile tekrar gösterildi |
| Etki seviyesi | **Orta**: sınır değerde yanlış davranış ve yanlış hata kodu. Bakiye değişmiyor, ama anlamsız işlem kaydı oluşuyor |

#### H-02: Bakiyenin tamamı çekilemiyor

| Alan | Açıklama |
|------|----------|
| İhlal edilen gereksinim | R-3.4 (`amount <= bakiye`; bakiyenin tamamı çekilebilir, çekim sonrası bakiye 0 olabilir) |
| Yeniden üretme adımları | 1) Hesap aç (1.000 TL) → `{A}`<br>2) `POST /api/accounts/{A}/withdraw` gövde `{"amount": 1000}` |
| Beklenen | `200 OK`, bakiye 0,00 |
| Gerçekleşen | `422 Unprocessable Entity`, mesaj "Yetersiz bakiye"; bakiye 1.000 kalıyor |
| Kök neden | `AccountService.java:200`: `ensureSufficientBalance`'ta `amount >= balance`, olması gereken `amount > balance` |
| Yakalayan test | `AccountServiceBlackBoxTest.withdraw_tamBakiye_cekilebilmeli` (BVA-05), `para_cekme.feature` "Bakiyenin tamamı çekilebilmeli", Postman `[HATA H-02]` |
| Hangi teknikle bulundu | BVA (sınır = bakiyenin tamamı). Sınırın hemen üstü (BVA-06, bakiye + 0,01) doğru reddediliyor; hata yalnızca sınırın kendisinde |
| Etki seviyesi | **Orta**: sınır değerde yanlış davranış. Müşteri hesabını boşaltamıyor; bu yüzden hesabı kurallara uygun biçimde kapatamıyor da (R-7.2 bakiye 0 ister) |

#### H-03: Dondurulmuş (FROZEN) hesaba transfer yapılabiliyor

| Alan | Açıklama |
|------|----------|
| İhlal edilen gereksinim | R-4.3 (her iki hesap da ACTIVE olmalı), §4.3 (FROZEN hesap para alamaz) |
| Yeniden üretme adımları | 1) Hesap aç (1.000 TL) → `{A}`; hesap aç (500 TL) → `{B}`<br>2) `POST /api/accounts/{B}/freeze`<br>3) `POST /api/transactions/transfer` gövde `{"fromAccount": "{A}", "toAccount": "{B}", "amount": 300}` |
| Beklenen | `409 Conflict`; iki bakiye de değişmez (G-4) |
| Gerçekleşen | `200 OK`; A 700 TL'ye düşüyor, dondurulmuş B 800 TL'ye çıkıyor |
| Kök neden | `AccountService.java:193–197`: `validateTransferParties` yalnızca kaynağın durumunu kontrol ediyor; `target` parametresi hiç kullanılmıyor (PMD `UnusedFormalParameter`, Bölüm 1 #2) |
| Yakalayan test | `AccountServiceBlackBoxTest.transfer_hedefDondurulmus_reddedilmeli` (DT-03), `TransactionControllerIntegrationTest.transfer_aliciDondurulmus_409Donmeli` (IT-38), `transfer.feature` "Dondurulmuş hesaba transfer yapılamamalı", Postman `[HATA H-03]` |
| Hangi teknikle bulundu | Karar tablosu (transfer K3: yalnızca "hedef ACTIVE" koşulu bozuldu). Statik analiz (PMD) aynı kök nedeni gösteriyor |
| Etki seviyesi | **Yüksek**: iş kuralı atlanıyor, yasaklı işleme izin veriliyor. Dondurulmuş (ör. inceleme altındaki) hesaba para girebiliyor |

#### H-04: Bir hesaptan aynı hesaba transfer yapılabiliyor

| Alan | Açıklama |
|------|----------|
| İhlal edilen gereksinim | R-4.4 (`fromAccount == toAccount` reddedilir), §7 (aynı hesaba transfer → 400) |
| Yeniden üretme adımları | 1) Hesap aç (1.000 TL) → `{A}`<br>2) `POST /api/transactions/transfer` gövde `{"fromAccount": "{A}", "toAccount": "{A}", "amount": 300}`<br>3) `GET /api/accounts/{A}/transactions` |
| Beklenen | `400 Bad Request`; işlem kaydı oluşmaz |
| Gerçekleşen | `200 OK`; bakiye 1.000 kalıyor, ama işlem geçmişine iki TRANSFER / SUCCESS kaydı (giden ve gelen) düşüyor |
| Kök neden | `AccountService.java:193–197`: `validateTransferParties`'te kaynak ile hedefin aynı olup olmadığı kontrol edilmiyor (H-03 ile aynı metot) |
| Yakalayan test | `AccountServiceBlackBoxTest.transfer_ayniHesap_reddedilmeli` (DT-04), `TransactionControllerIntegrationTest.transfer_ayniHesap_400Donmeli` (IT-37), `transfer.feature` "Bir hesaptan aynı hesaba transfer yapılamamalı", Postman `[HATA H-04]` |
| Hangi teknikle bulundu | Karar tablosu (transfer K4: yalnızca "kaynak ≠ hedef" koşulu bozuldu) |
| Etki seviyesi | **Yüksek**: yasaklı işleme izin veriliyor. Bakiye değişmese de işlem geçmişi gerçekte olmamış transferleri gösteriyor |

#### H-05: PREMIUM günlük çekim limiti "dahil" değil, tam 20.000 TL reddediliyor

| Alan | Açıklama |
|------|----------|
| İhlal edilen gereksinim | Bölüm 3 ("limitler kapsayıcıdır": PREMIUM hesaptan bir günde toplam tam 20.000,00 TL çekilebilir), R-3.5 |
| Yeniden üretme adımları | 1) Hesap aç, tür `PREMIUM` (30.000 TL) → `{A}`<br>2) `POST /api/accounts/{A}/withdraw` gövde `{"amount": 15000}` → 200<br>3) `POST /api/accounts/{A}/withdraw` gövde `{"amount": 5000}` |
| Beklenen | `200 OK` (günlük toplam tam 20.000), bakiye 10.000 |
| Gerçekleşen | `422`, "Günlük çekim limiti aşıldı"; bakiye 15.000 kalıyor |
| Kök neden | `AccountService.java:216`: PREMIUM için `total >= 20.000`, olması gereken `total > 20.000`. STANDARD dalı (satır 220) doğru (`>`); STANDARD için tam 5.000 kabul ediliyor (BVA-07 yeşil) |
| Yakalayan test | `AccountServiceBlackBoxTest.withdraw_gunlukLimit_premiumTamSinir_kabul` (BVA-09), `para_cekme.feature` "Günlük limit dolana kadar para çekilebilir" (`@hata` Examples: PREMIUM tam sınır), Postman `[HATA H-05]` |
| Hangi teknikle bulundu | BVA; limit karar tablosunda K7 sütunu |
| Etki seviyesi | **Orta**: sınır değerde yanlış davranış |

#### H-06: Aylık faiz kuruşa yuvarlanmıyor, tam TL'ye aşağı kesiliyor

| Alan | Açıklama |
|------|----------|
| İhlal edilen gereksinim | R-8.3 (aylık faiz kuruşa, yarım yukarı yuvarlanır) |
| Yeniden üretme adımları | 1) Hesap aç (1.000 TL) → `{A}`<br>2) `POST /api/accounts/{A}/interest` |
| Beklenen | Faiz 1.000 × %3 / 12 = 2,50 TL; bakiye **1.002,50** |
| Gerçekleşen | Faiz 2 TL; bakiye **1.002,00**. Diğer örnekler: PREMIUM 1.000 TL → 4,17 yerine 4; PREMIUM 2.500,50 TL → 10,42 yerine 10 |
| Kök neden | `AccountService.java:171`: `getBalance().longValue() * annualRate / 100 / 12`. `longValue()` bakiyenin kuruşunu atıyor; işlem `long` tamsayı bölmesiyle yapıldığı için sonuç tam TL'ye kesiliyor |
| Yakalayan test | `AccountServiceBlackBoxTest.faiz_kurusluSonuc_kurusaYuvarlanmali` (EP-09, 3 parametre), `faiz.feature` "Aktif hesaba aylık faiz eklenir" (`@hata` Examples: kuruşlu örnekler, 3 satır), Postman `[HATA H-06]` |
| Hangi teknikle bulundu | EP: "sonucu tam TL çıkan" (EP-08, yeşil) ve "sonucu kuruşlu çıkan" (EP-09, kırmızı) iki ayrı sınıf olarak test edildi |
| Etki seviyesi | **Kritik**: yanlış bakiye. Müşteri her ay, her hesapta 1 TL'ye kadar faizini kaybediyor; hata sistematik ve sürekli |

#### H-07: Bakiyesi olan hesap kapatılabiliyor

| Alan | Açıklama |
|------|----------|
| İhlal edilen gereksinim | R-7.2 (bakiye tam olarak 0 olmalı; "müşterinin parası kaybolmamalıdır"), §4.2 (ACTIVE / FROZEN → close [bakiye ≠ 0] reddedilir) |
| Yeniden üretme adımları | 1) Hesap aç (500 TL) → `{A}`<br>2) `POST /api/accounts/{A}/close` |
| Beklenen | `409 Conflict`; hesap ACTIVE kalır |
| Gerçekleşen | `200 OK`; hesap CLOSED, 500 TL hesapta kalıyor. Gereksinime göre kapalı hesaptan para çekilemez ve transfer gönderilemez (§4.3), yani para müşterinin erişemeyeceği bir hesapta kalır. FROZEN hesapta da aynı sonuç; 0,01 TL bakiyede bile kapanıyor |
| Kök neden | `AccountService.java:155–163`: `closeAccount` yalnızca "zaten kapalı mı" diye bakıyor, bakiyeyi kontrol etmiyor |
| Yakalayan test | `AccountServiceBlackBoxTest.hesap_aktifHesapKapatma_bakiyeVarsa_reddedilmeli` (ST-07), `AccountServiceBlackBoxTest.hesap_dondurulmusHesapKapatma_bakiyeVarsa_reddedilmeli` (ST-09), `hesap_durumu.feature` "İzin verilmeyen durum geçişleri reddedilir" (`@hata` Examples), Postman `[HATA H-07]` |
| Hangi teknikle bulundu | Durum geçiş testi (§4.2'nin koşullu satırları) |
| Etki seviyesi | **Kritik**: para kaybı. Gereksinim bu kuralı özellikle "müşterinin parası kaybolmamalıdır" diye gerekçelendiriyor |

#### H-08: Zaten dondurulmuş hesap tekrar dondurulabiliyor

| Alan | Açıklama |
|------|----------|
| İhlal edilen gereksinim | R-5.1 (zaten FROZEN olan hesap için reddedilir), §4.2 (FROZEN → freeze reddedilir) |
| Yeniden üretme adımları | 1) Hesap aç (500 TL) → `{A}`<br>2) `POST /api/accounts/{A}/freeze` → 200<br>3) `POST /api/accounts/{A}/freeze` |
| Beklenen | `409 Conflict` |
| Gerçekleşen | `200 OK`; hesap FROZEN kalıyor, hata dönmüyor |
| Kök neden | `AccountService.java:135`: `freezeAccount` yalnızca CLOSED durumunu reddediyor |
| Yakalayan test | `AccountServiceBlackBoxTest.hesap_dondurulmusHesabiTekrarDondurma_reddedilmeli` (ST-08), `hesap_durumu.feature` "İzin verilmeyen durum geçişleri reddedilir" (`@hata` Examples), Postman `[HATA H-08]` |
| Hangi teknikle bulundu | Durum geçiş testi (geçersiz geçiş satırı) |
| Etki seviyesi | **Orta**: yanlış hata kodu. Durum değişmiyor, ama istemci geçersiz bir işlemin başarılı olduğunu sanıyor |

#### H-09: Reddedilen yatırma/çekme denemeleri FAILED olarak kaydedilmiyor

| Alan | Açıklama |
|------|----------|
| İhlal edilen gereksinim | R-2.7, R-3.8, Bölüm 6 (reddedilen denemede DEPOSIT / WITHDRAWAL tipinde, FAILED durumunda kayıt oluşur; `balanceAfter` = değişmemiş bakiye) |
| Yeniden üretme adımları | 1) Hesap aç (100 TL) → `{A}`<br>2) `POST /api/accounts/{A}/withdraw` gövde `{"amount": 500}` → 422<br>3) `GET /api/accounts/{A}/transactions` |
| Beklenen | Geçmişte 1 kayıt: WITHDRAWAL / FAILED, `amount` 500, `balanceAfter` 100 |
| Gerçekleşen | Geçmiş boş. Hiçbir red nedeni (geçersiz tutar, durum, yetersiz bakiye, limit) için kayıt oluşmuyor |
| Kök neden | `TransactionService.java:28–30`: `record` durumu her zaman `SUCCESS` yazıyor. `AccountService` `record`'u yalnızca başarılı işlemden sonra çağırıyor (satır 87, 103); red anında kayıt yazan bir yol yok |
| Yakalayan test | `AccountServiceBlackBoxTest.deposit_reddedilenDeneme_failedKaydiOlusturulmali` (EP-15), `islem_gecmisi.feature` "Reddedilen para çekme denemesi FAILED olarak kayda geçmeli" ve "Reddedilen para yatırma denemesi FAILED olarak kayda geçmeli", Postman `[HATA H-09]` |
| Hangi teknikle bulundu | EP (reddedilen deneme sınıfı) |
| Etki seviyesi | **Düşük**: kayıt eksikliği; bakiye etkilenmiyor. Yan etki: "FAILED kayıtlar günlük limite sayılmaz" kuralı (EP-06) hiç FAILED kaydı oluşmadığı için kendiliğinden geçiyor ve test edilemiyor |

#### H-10: Dondurulmuş hesaptan para çekilebiliyor

| Alan | Açıklama |
|------|----------|
| İhlal edilen gereksinim | R-3.3 (hesap ACTIVE olmalı; FROZEN / CLOSED hesaptan çekim reddedilir), §4.3 |
| Yeniden üretme adımları | 1) Hesap aç (1.000 TL) → `{A}`<br>2) `POST /api/accounts/{A}/freeze`<br>3) `POST /api/accounts/{A}/withdraw` gövde `{"amount": 100}` |
| Beklenen | `409 Conflict`; bakiye 1.000 kalır |
| Gerçekleşen | `200 OK`; bakiye 900 |
| Kök neden | `AccountService.java:93–99`: `withdraw` metodunda `requireActive(account)` çağrısı yok. `deposit` (satır 82) ve `calculateInterest` (satır 168) bu kontrolü yapıyor |
| Yakalayan test | `AccountServiceWhiteBoxTest.withdraw_dondurulmusHesap_reddedilmeli` (WB-01), `para_cekme.feature` "Dondurulmuş hesaptan para çekilemez", Postman `[HATA H-10]` |
| Hangi teknikle bulundu | Beyaz kutu: kod incelemesinde üç metodun karşılaştırılmasıyla fark edildi, WB-01 ile doğrulandı. Kara kutu aşamasında bu durum için test yazılmamıştı |
| Etki seviyesi | **Yüksek**: iş kuralı atlanıyor. Dondurmanın amacı hesaptan para çıkışını durdurmaktır; tam da bu işlem engellenmiyor |

#### H-11: Önceki günlerin çekimleri günlük limite sayılıyor

| Alan | Açıklama |
|------|----------|
| İhlal edilen gereksinim | Bölüm 3 (yalnızca o gün yapılmış başarılı çekimler toplanır, her gün limit sıfırlanır), R-3.5, G-6 |
| Yeniden üretme adımları | HTTP ile üretilemez (dün tarihli kayıt gerekir). Test verisiyle:<br>1) STANDARD hesap aç (10.000 TL)<br>2) Veritabanına bu hesap için **dün** tarihli 5.000 TL'lik WITHDRAWAL / SUCCESS kaydı ekle<br>3) Bugün 1.000 TL çek |
| Beklenen | Kabul (bugünkü toplam 1.000 ≤ 5.000), bakiye 9.000 |
| Gerçekleşen | `LimitExceededException` (HTTP'de 422): dünkü 5.000 TL bugüne sayılıyor |
| Kök neden | `TransactionService.java:42–49`: `getDailyWithdrawalTotal` hesabın tüm zamanlardaki başarılı çekimlerini topluyor; sorguda (`TransactionRepository.java:17`) tarih koşulu yok |
| Yakalayan test | `AccountServiceWhiteBoxTest.withdraw_oncekiGununCekimleri_limiteSayilmamali` (WB-02), `para_cekme.feature` "Önceki günün çekimleri günlük limite sayılmamalı" |
| Hangi teknikle bulundu | Beyaz kutu: kod okunarak fark edildi. Test, zamanı beklemek yerine test verisini kontrol ederek kuruldu (geçmiş tarihli kayıt doğrudan repository'ye eklendi) |
| Etki seviyesi | **Yüksek**: iş kuralı yanlış uygulanıyor. Günlük limitini bir kez dolduran STANDARD müşteri, sonraki günlerde de hiç para çekemiyor |

#### H-12: Negatif başlangıç bakiyesiyle hesap açılabiliyor

| Alan | Açıklama |
|------|----------|
| İhlal edilen gereksinim | R-1.4 (`initialBalance` negatifse reddedilir), §7 (negatif başlangıç bakiyesi → 400) |
| Yeniden üretme adımları | `POST /api/accounts` gövde `{"ownerName": "Ayşe Yılmaz", "accountType": "STANDARD", "initialBalance": -100}` |
| Beklenen | `400 Bad Request`; hesap açılmaz |
| Gerçekleşen | `201 Created`; bakiyesi −100,00 TL olan ACTIVE bir hesap oluşuyor |
| Kök neden | `AccountService.java:45–52`: `createAccount` başlangıç bakiyesini kontrol etmiyor. `AccountCreateRequest`'te doğrulama anotasyonu, `AccountController.java:35`'te `@Valid` yok |
| Yakalayan test | `hesap_acma.feature` "Negatif başlangıç bakiyesiyle hesap açılışı reddedilmeli", `AccountControllerIntegrationTest.createAccount_negatifBaslangicBakiyesi_400Donmeli` (IT-07), Postman `[HATA H-12]` |
| Hangi teknikle bulundu | BDD: hesap açma kuralları (R-1.1 … R-1.5) tek tek senaryoya dönüştürülünce ortaya çıktı. Kara kutu aşamasında bu sınıf için test yazılmamıştı |
| Etki seviyesi | **Yüksek**: iş kuralı atlanıyor. Sistemde eksi bakiyeli hesap oluşabiliyor; bakiye tutarlılığı bozuluyor |

#### H-13: Olmayan hesap sorgusunda 404 yerine boş gövdeli 200 dönüyor

| Alan | Açıklama |
|------|----------|
| İhlal edilen gereksinim | R-10.2 (hesap mevcut değilse 404), §7 (hata gövdesi formatı), G-3 (yanıtlar JSON) |
| Yeniden üretme adımları | `GET /api/accounts/0000000000` (0 ile başlayan numarayı sistem hiç üretmez, bu yüzden hesap kesinlikle yoktur) |
| Beklenen | `404 Not Found` ve §7 formatında hata gövdesi |
| Gerçekleşen | `200 OK`, gövde boş |
| Kök neden | `AccountController.java:48–50`: `findAccount(...).map(ResponseEntity::ok).orElse(ResponseEntity.ok(null))`. Aynı servisin `getAccount` metodu 404'e çevrilen istisnayı fırlatıyor, ama controller onu kullanmıyor |
| Yakalayan test | `AccountControllerIntegrationTest.getAccount_bulunamayan_404Donmeli` (IT-01), Postman `[HATA H-13]` |
| Hangi teknikle bulundu | API / entegrasyon testi. Hata controller katmanında olduğu için servisi doğrudan çağıran kara kutu, beyaz kutu ve BDD testleri bu koda hiç ulaşmaz |
| Etki seviyesi | **Orta**: yanlış hata kodu. İstemci "hesap var ama boş" ile "hesap yok" durumlarını ayırt edemiyor |

#### H-14: Eşzamanlı transferlerde kayıp güncelleme

| Alan | Açıklama |
|------|----------|
| İhlal edilen gereksinim | G-5 (transfer ya tamamen ya hiç gerçekleşir), R-4.6 (kaynaktan `amount` düşülür, hedefe eklenir) |
| Yeniden üretme adımları | 1) Hesap aç (100.000 TL) → `{A}`; hesap aç (100.000 TL) → `{B}`<br>2) 20 eşzamanlı kullanıcı × 25 tekrar, düşünme süresi olmadan: `{A}`→`{B}` ve `{B}`→`{A}` yönünde 10 TL transfer (JMeter Senaryo 2)<br>3) İki hesabın bakiyesini ve `{A}`'nın işlem geçmişini oku |
| Beklenen | A + B = 200.000,00; A = 100.000 − giden + gelen (geçmişteki başarılı transferlere göre) |
| Gerçekleşen | Üç koşuda A + B = **200.070** / **200.180** / 200.000; A'nın bakiyesi ile geçmiş arasındaki fark +220 / −410 / −330 TL. Sistem iki koşuda yoktan para yarattı |
| Kök neden | `Account.java`'da `@Version` (iyimser kilit) ya da satır kilidi yok. `AccountService.java:121–127` bakiyeyi "oku → hesapla → yaz" biçiminde kilitsiz güncelliyor; aynı bakiyeyi aynı anda okuyan iki işlemden ikincisi, birincinin yazdığını eziyor |
| Yakalayan test | `performans/bankaccount-yuk-testi.jmx` tearDown doğrulamaları: "tearDown - B bakiyesi ve toplam kontrolü (A + B = 200.000)" ve "tearDown - A bakiyesi işlem geçmişiyle uyuşmalı" |
| Hangi teknikle bulundu | Performans (yük) testi. Diğer tüm testler işlemleri tek tek ve sırayla çalıştırdığı için bu hatayı göremez |
| Etki seviyesi | **Kritik**: yanlış bakiye, para kaybı / yoktan para oluşması. Başarılı (200) dönen işlemlerde oluşuyor; istemci bir sorun olduğunu bilmiyor |

#### H-15: Ters yönlü eşzamanlı transferlerde deadlock ve HTTP 500

| Alan | Açıklama |
|------|----------|
| İhlal edilen gereksinim | §7 (500 yalnızca beklenmeyen sunucu hataları için), R-4.6 (geçerli transfer gerçekleştirilir) |
| Yeniden üretme adımları | H-14 ile aynı (JMeter Senaryo 2) |
| Beklenen | Kurallara uygun her transfer başarılı olur (gerekirse beklenip yeniden denenir) |
| Gerçekleşen | 1.000 transferin **257'si (%25,7)** `500 Internal Server Error`, "Beklenmeyen bir hata oluştu". Uygulama logu: `CannotAcquireLockException: Deadlock detected ... "ACCOUNTS"` |
| Kök neden | A → B transferi önce A'yı, B → A transferi önce B'yi güncelliyor (`AccountService.java:121–126`). Kilit sırası tutarsız olduğu için iki işlem birbirini bekliyor ve veritabanı birini geri alıyor. Yeniden deneme yok; `GlobalExceptionHandler.java:59–66` istisnayı 500'e çeviriyor |
| Yakalayan test | `performans/bankaccount-yuk-testi.jmx` Senaryo 2 örnekleyicileri: "S2 - Transfer A → B (10 TL)" (%24,2 hata), "S2 - Transfer B → A (10 TL)" (%27,2 hata) |
| Hangi teknikle bulundu | Performans (yük) testi |
| Etki seviyesi | **Yüksek**: geçerli işlemlerin dörtte biri reddediliyor ve istemciye anlamsız bir sunucu hatası dönüyor. Bakiye bozulmuyor (işlem geri alınıyor), bu yüzden Kritik sayılmadı |

---

## 10. Sonuç ve Değerlendirme

**Sayılarla proje:**
- **134 test** CI'da yeşil: kara kutu 32, beyaz kutu 12, TDD 7, entegrasyon 35, BDD 48.
- **36 `@hata` testi** kırmızı.
- **67 Postman isteği**, yerelde ve canlı serviste çalıştırıldı.
- **2 JMeter senaryosu**, toplam 6.487 istek.
- `service` paketinde dal, komut ve satır kapsamının üçü de %100.
- **15 hata** bulundu: 3 Kritik, 6 Yüksek, 5 Orta, 1 Düşük.

### 10.1 Hangi teknik hangi tür hatayı buldu?

| Teknik | İlk bulduğu hatalar | Bulduğu hata türü |
|--------|---------------------|-------------------|
| Denklik sınıfı (EP) | H-01, H-06, H-09 | Geçersiz bir girdi sınıfının kabul edilmesi; bir sınıfın (kuruşlu sonuç) yanlış hesaplanması; bir sınıfın (reddedilen deneme) hiç işlenmemesi |
| Sınır değer (BVA) | H-01, H-02, H-05 | `<` ile `<=` karışıklığı. Üçünde de hata yalnızca **sınırın kendisinde** görünüyor; sınırın bir kuruş üstü ve altı doğru çalışıyor |
| Karar tablosu | H-03, H-04 | Koşul kombinasyonlarından birinin hiç kontrol edilmemesi (hedef hesap durumu, aynı hesap) |
| Durum geçişi | H-07, H-08 | Yasaklı bir durum geçişine izin verilmesi |
| Beyaz kutu (kod incelemesi + kapsama) | H-10, H-11 | Kodda **hiç yazılmamış** kontrol; zamana bağlı kural |
| BDD | H-12 | Kara kutu aşamasında atlanmış bir kural. Gereksinimler senaryo senaryo yazılınca ortaya çıktı |
| API / entegrasyon | H-13 | Controller katmanındaki HTTP sözleşmesi hatası (yanlış durum kodu) |
| Performans | H-14, H-15 | Eşzamanlılık hataları: kayıp güncelleme ve deadlock |
| Statik analiz | — (yeni hata yok) | PMD, H-03 ve H-04'ün kök nedenini doğrudan gösterdi; Checkstyle mantık hatası bulmadı |
| TDD | — | Hata bulma değil, yeni özellik geliştirme tekniği. Testler önce yazıldığı için eklenen özellikte `<` / `<=` türü bir hata oluşmadı (sınır TDD-01 ve TDD-02 ile iki taraftan kilitlendi) |

### 10.2 Yalnızca belirli bir teknikle bulunabilen hatalar

- **H-13 → yalnızca API / entegrasyon.** Hata controller'da. Servis metotlarını doğrudan çağıran kara kutu, beyaz kutu ve BDD testleri o satırdan hiç geçmez.
- **H-14, H-15 → yalnızca performans (eşzamanlılık) testi.** Diğer tüm testler işlemleri sırayla çalıştırır. Aynı anda gelen istekler olmadan bu hatalar oluşmaz. H-14 ayrıca sessiz bir hatadır: istekler 200 döner, sorunu yalnızca sonradan yapılan bakiye tutarlılığı kontrolü gösterir.
- **H-11 → yalnızca beyaz kutu (test verisinin kontrolü).** "Dün yapılmış çekim" HTTP üzerinden oluşturulamaz; test içinde bir gün de beklenemez. Hata, ancak kod okunup geçmiş tarihli bir kayıt doğrudan veritabanına eklenerek gösterilebildi.
- **Diğer hatalar birden fazla teknikle görülebiliyor.** H-10 ve H-12 kara kutu aşamasında da bulunabilirdi (R-3.3 ve R-1.4 açık kurallar), ama o aşamada bu durumlar için test tasarlanmamıştı. Sonraki teknikler bu boşluğu kapattı.

**En önemli gözlem: tek bir teknik yetmiyor.**
- Dal kapsamını %100'e çıkaran beyaz kutu testleri (WB-03 … WB-14) hiçbir yeni hata bulmadı. O aşamadaki iki hata (H-10, H-11) kapsama raporundan değil, kodun gereksinimle karşılaştırılmasından geldi.
- Kapsama %100 olduktan sonra dört hata daha bulundu: H-12 (BDD), H-13 (API), H-14 ve H-15 (performans).
- Kapsama "hangi satırlar çalıştı" sorusunu cevaplar; "kod doğru mu" ve "eksik bir şey var mı" sorularını cevaplamaz. Hataların teknikler arasındaki dağılımı da bunu gösteriyor: 15 hatayı sekiz farklı teknik ilk kez buldu.

### 10.3 Projeye yeniden başlasaydık neyi farklı yapardık?

1. **Önce bir gereksinim izlenebilirlik matrisi çıkarırdık.** Her `R-x.y` kuralı için en az bir test olup olmadığını gösteren bir tablo. Kara kutu aşamasında atlanan iki kural (R-1.4 → H-12, R-3.3 → H-10) bu tabloda boş satır olarak hemen görünürdü ve iki hata ilk aşamada bulunurdu.
2. **Eşzamanlılığı daha erken ve CI içinde test ederdik.** H-14 ve H-15 projenin sonunda, JMeter ile bulundu. JUnit içinde `ExecutorService` ile yazılmış küçük bir eşzamanlı transfer testi aynı hatayı haftalar önce gösterir ve her push'ta CI'da çalışırdı.
3. **Statik analiz araçlarını ilk gün çalıştırırdık.** PMD'nin tek uyarısı (kullanılmayan `target` parametresi) H-03 ve H-04'ün kök nedenini doğrudan gösteriyordu. Araç çıktısı kara kutu tasarımını etkilemeden ayrı bir ipucu listesi olarak tutulabilirdi.
4. **Hazırlık adımlarının başka bir hataya dayanmamasına baştan dikkat ederdik.** Örneğin CLOSED bir hesap hazırlamak için bakiyesi olan hesabı kapatmak H-07'ye, hesabı çekimle sıfırlamak H-02'ye dayanır. Bunu projenin ortasında fark edip hazırlıkları değiştirdik (bakiye 0 iken kapatma, transferle sıfırlama). Baştan bilinseydi hiçbir test yanlış nedenle kırmızı ya da yeşil olma riski taşımazdı.
