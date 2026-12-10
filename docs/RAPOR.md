# BIL 002 Dönem Projesi Test Raporu

**Öğrenci Adı:** Bahar Günal
**Öğrenci No:** 24010903040
**Tarih:** Aralık 2026
**Repo URL:** https://github.com/BaharGunal/bil002-bankaccount--24010903040-

**Özet:**
- Tüm testler (hata etiketliler hariç): **134 JUnit/Cucumber testi yeşil**.
- **15 hata** bulundu (H-01 … H-15). Hatayı yakalayan her test `@Tag("hata")` / `@hata` ile etiketli; kırmızı kalmaları beklenir (bkz. Bölüm 8).
- Uygulama kodunda (`src/main`) yalnızca TDD ile yeni özellik eklendi (Bölüm 4). Mevcut satırların hiçbiri değiştirilmedi, bulunan hatalar düzeltilmedi.

---

## 1. Statik Test Sonuçları
(SonarQube / Checkstyle bulguları)

| # | Araç | Dosya:Satır | Kural / Bulgu | Önem | Yorum |
|---|------|-------------|---------------|------|-------|
| 1 | | | | | |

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
(JaCoCo ekran görüntüsü ve açıklama)

- Branch Coverage: %
- Statement Coverage: %

| Metot | Dal (koşul) | Test Metodu | Kapsandı mı? |
|-------|-------------|-------------|--------------|
| | | | |

---

## 4. TDD Uygulaması
(Hangi özellik için, nasıl uygulandı)

- **Özellik:**
- **Kırmızı (Red):** Yazılan başarısız test ve hata çıktısı
- **Yeşil (Green):** Testi geçiren en küçük kod değişikliği
- **Yeniden düzenleme (Refactor):** Yapılan iyileştirme
- **İlgili commit'ler:**

---

## 5. BDD Senaryoları
(Feature dosyalarının listesi ve açıklamaları)

| Feature Dosyası | Senaryo Sayısı | Açıklama | Sonuç |
|-----------------|----------------|----------|-------|
| | | | |

---

## 6. Entegrasyon ve API Testleri
(Postman koleksiyonu özeti)

| Test ID | Metot | Endpoint | Beklenen Kod | Gerçekleşen Kod | Sonuç |
|---------|-------|----------|--------------|-----------------|-------|
| API-01 | | | | | ✔ / ✘ |

---

## 7. Performans Testi Sonuçları
(JMeter raporu özeti, grafik)

| Senaryo | Kullanıcı Sayısı | Ort. Yanıt Süresi (ms) | 90p (ms) | Throughput (istek/sn) | Hata % |
|---------|------------------|------------------------|----------|-----------------------|--------|
| | | | | | |

---

## 8. CI/CD Pipeline
(GitHub Actions ekran görüntüsü)

---

## 9. Bulunan Hatalar

| Hata No | Açıklama | Hangi Teknikle Bulundu | Etki Seviyesi |
|---------|----------|------------------------|---------------|
| | | | |

---

## 10. Sonuç ve Değerlendirme
