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
