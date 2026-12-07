package tr.edu.sakarya.bil002.blackbox;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import tr.edu.sakarya.bil002.exception.InsufficientBalanceException;
import tr.edu.sakarya.bil002.exception.InvalidAccountStateException;
import tr.edu.sakarya.bil002.exception.LimitExceededException;
import tr.edu.sakarya.bil002.model.Account;
import tr.edu.sakarya.bil002.model.AccountStatus;
import tr.edu.sakarya.bil002.model.Transaction;
import tr.edu.sakarya.bil002.model.TransactionStatus;
import tr.edu.sakarya.bil002.model.TransactionType;
import tr.edu.sakarya.bil002.service.AccountService;

/**
 * Kara kutu testleri: yalnızca docs/GEREKSINIMLER.md belgesine bakarak yazılmalıdır.
 * Kaynak kodu okumadan, girdi/çıktı davranışını test edin.
 */
@ExtendWith(SpringExtension.class)
@SpringBootTest
class AccountServiceBlackBoxTest {

    @Autowired
    private AccountService accountService;

    // ===================== EP TESTLERİ — Denklik Sınıfı Bölümleme =====================

    @Test
    void deposit_gecerliMiktar_basarili() {
        // EP-01 | R-2.2, R-2.5: amount > 0 geçerli sınıf -> bakiye = eski + amount
        Account hesap = accountService.createAccount("Bahar", "STANDARD", 1000.0);

        Account sonuc = accountService.deposit(hesap.getAccountNumber(), 500.0);

        assertEquals(1500.0, sonuc.getBalance(), 0.001);
    }

    @Tag("hata")
    @Test
    void deposit_sifirMiktar_reddedilmeli() {
        // EP-02 | R-2.2: amount <= 0 geçersiz sınıf (0) -> 400 / IllegalArgumentException
        // G-4: reddedilen işlemde bakiye değişmemeli. Rapor: H-01
        Account hesap = accountService.createAccount("Bahar", "STANDARD", 1000.0);
        String no = hesap.getAccountNumber();

        assertThrows(IllegalArgumentException.class,
                () -> accountService.deposit(no, 0.0));

        assertEquals(1000.0, accountService.getAccount(no).getBalance(), 0.001);
    }

    @Test
    void deposit_negatifMiktar_reddedilmeli() {
        // EP-03 | R-2.2: amount <= 0 geçersiz sınıf (negatif, -100) -> 400 / IllegalArgumentException
        // G-4: reddedilen işlemde bakiye değişmemeli
        Account hesap = accountService.createAccount("Bahar", "STANDARD", 1000.0);
        String no = hesap.getAccountNumber();

        assertThrows(IllegalArgumentException.class,
                () -> accountService.deposit(no, -100.0));

        assertEquals(1000.0, accountService.getAccount(no).getBalance(), 0.001);
    }

    @Test
    void deposit_dondurulmusHesap_reddedilmeli() {
        // EP-04 | R-2.3: hesap ACTIVE olmalı; FROZEN hesaba yatırma -> 409 / InvalidAccountStateException
        // G-4: reddedilen işlemde bakiye değişmemeli
        Account hesap = accountService.createAccount("Bahar", "STANDARD", 1000.0);
        String no = hesap.getAccountNumber();
        accountService.freezeAccount(no);

        assertThrows(InvalidAccountStateException.class,
                () -> accountService.deposit(no, 100.0));

        assertEquals(1000.0, accountService.getAccount(no).getBalance(), 0.001);
    }

    @Test
    void deposit_kapaliHesap_reddedilmeli() {
        // EP-05 | R-2.3: hesap ACTIVE olmalı; CLOSED hesaba yatırma -> 409 / InvalidAccountStateException
        // R-7.2: kapatmak için bakiye 0 olmalı. G-4: reddedilen işlemde bakiye değişmemeli
        Account hesap = accountService.createAccount("Bahar", "STANDARD", 0.0);
        String no = hesap.getAccountNumber();
        accountService.closeAccount(no);

        assertThrows(InvalidAccountStateException.class,
                () -> accountService.deposit(no, 100.0));

        assertEquals(0.0, accountService.getAccount(no).getBalance(), 0.001);
    }

    // ===================== BVA TESTLERİ — Sınır Değer Analizi =====================

    @Tag("hata")
    @Test
    void deposit_sifirTL_sinirDegeri() {
        // BVA-01 | R-2.2: alt sınır = 0 (sınırın kendisi, geçersiz) -> 400 / IllegalArgumentException
        // EP-02 ile aynı hatayı yakalar. Rapor: H-01
        Account hesap = accountService.createAccount("Bahar", "STANDARD", 1000.0);
        String no = hesap.getAccountNumber();

        assertThrows(IllegalArgumentException.class,
                () -> accountService.deposit(no, 0.0));

        assertEquals(1000.0, accountService.getAccount(no).getBalance(), 0.001);
    }

    @Test
    void deposit_birKurus_minimumGecerli() {
        // BVA-02 | R-2.2, G-1: sınırın hemen üstü = 0,01 TL (en küçük geçerli tutar) -> kabul
        Account hesap = accountService.createAccount("Bahar", "STANDARD", 1000.0);

        Account sonuc = accountService.deposit(hesap.getAccountNumber(), 0.01);

        assertEquals(1000.01, sonuc.getBalance(), 0.001);
    }

    @Test
    void deposit_standartMaksimum_10000TL() {
        // BVA-03 | R-2.4, Bölüm 3: STANDARD tek seferlik limit = 10.000,00 TL (sınır dahil) -> kabul
        Account hesap = accountService.createAccount("Bahar", "STANDARD", 0.0);

        Account sonuc = accountService.deposit(hesap.getAccountNumber(), 10000.00);

        assertEquals(10000.00, sonuc.getBalance(), 0.001);
    }

    @Test
    void deposit_standartMaksimumuAsan_10001TL() {
        // BVA-04 | R-2.4, Bölüm 3: sınırın hemen üstü = 10.000,01 TL (G-1: 1 kuruş fazlası)
        // -> 422 / LimitExceededException. G-4: bakiye değişmemeli
        Account hesap = accountService.createAccount("Bahar", "STANDARD", 0.0);
        String no = hesap.getAccountNumber();

        assertThrows(LimitExceededException.class,
                () -> accountService.deposit(no, 10000.01));

        assertEquals(0.0, accountService.getAccount(no).getBalance(), 0.001);
    }

    @Tag("hata")
    @Test
    void withdraw_tamBakiye_cekilebilmeli() {
        // BVA-05 | R-3.4: sınır = bakiyenin tamamı (amount == bakiye) -> kabul, yeni bakiye 0. Rapor: H-02
        Account hesap = accountService.createAccount("Bahar", "STANDARD", 1000.0);

        Account sonuc = accountService.withdraw(hesap.getAccountNumber(), 1000.0);

        assertEquals(0.0, sonuc.getBalance(), 0.001);
    }

    @Test
    void withdraw_bakiyedenFazla_reddedilmeli() {
        // BVA-06 | R-3.4: sınırın hemen üstü = bakiye + 0,01 -> 422 / InsufficientBalanceException
        // G-4: bakiye değişmemeli
        Account hesap = accountService.createAccount("Bahar", "STANDARD", 1000.0);
        String no = hesap.getAccountNumber();

        assertThrows(InsufficientBalanceException.class,
                () -> accountService.withdraw(no, 1000.01));

        assertEquals(1000.0, accountService.getAccount(no).getBalance(), 0.001);
    }

    // ===================== DURUM GEÇİŞ TESTLERİ =====================

    @Test
    void hesap_aktiftenDonduruldu() {
        // ST-01 | §4.2 satır 1, R-5.1/R-5.2: ACTIVE --freeze--> FROZEN (başarılı), bakiye değişmez
        Account hesap = accountService.createAccount("Bahar", "STANDARD", 1000.0);
        String no = hesap.getAccountNumber();

        Account sonuc = accountService.freezeAccount(no);

        assertEquals(AccountStatus.FROZEN, sonuc.getStatus());
        assertEquals(1000.0, sonuc.getBalance(), 0.001);
    }

    @Test
    void hesap_donduruldutanAktife() {
        // ST-02 | §4.2, R-6.1/R-6.2: FROZEN --unfreeze--> ACTIVE (başarılı), bakiye değişmez
        Account hesap = accountService.createAccount("Bahar", "STANDARD", 1000.0);
        String no = hesap.getAccountNumber();
        accountService.freezeAccount(no);

        Account sonuc = accountService.unfreezeAccount(no);

        assertEquals(AccountStatus.ACTIVE, sonuc.getStatus());
        assertEquals(1000.0, sonuc.getBalance(), 0.001);
    }

    @Test
    void hesap_aktiftenKapali() {
        // ST-03 | §4.2, R-7.1/R-7.2/R-7.3: ACTIVE --close [bakiye=0]--> CLOSED (başarılı)
        Account hesap = accountService.createAccount("Bahar", "STANDARD", 0.0);
        String no = hesap.getAccountNumber();

        Account sonuc = accountService.closeAccount(no);

        assertEquals(AccountStatus.CLOSED, sonuc.getStatus());
    }

    @Test
    void hesap_kapaliHesapYenidenAcilamaz() {
        // ST-04 | §4.2, R-6.1/R-7.4: CLOSED --unfreeze--> reddedilir (409), durum CLOSED kalır
        Account hesap = accountService.createAccount("Bahar", "STANDARD", 0.0);
        String no = hesap.getAccountNumber();
        accountService.closeAccount(no);

        assertThrows(InvalidAccountStateException.class,
                () -> accountService.unfreezeAccount(no));

        assertEquals(AccountStatus.CLOSED, accountService.getAccount(no).getStatus());
    }

    @Test
    void hesap_dondurulmusHesapKapatma_bakiyeSifirsa() {
        // ST-05 | §4.2, R-7.1/R-7.2/R-7.3: FROZEN --close [bakiye=0]--> CLOSED (başarılı)
        Account hesap = accountService.createAccount("Bahar", "STANDARD", 0.0);
        String no = hesap.getAccountNumber();
        accountService.freezeAccount(no);

        Account sonuc = accountService.closeAccount(no);

        assertEquals(AccountStatus.CLOSED, sonuc.getStatus());
    }

    // ===================== KARAR TABLOSU — Transfer kuralları =====================

    @Test
    void transfer_ikisiDeAktif_basarili() {
        // DT-01 | R-4.1..R-4.6: kaynak ACTIVE, hedef ACTIVE, farklı hesap, bakiye yeterli -> transfer başarılı
        String kaynakNo = accountService.createAccount("Bahar", "STANDARD", 1000.0).getAccountNumber();
        String hedefNo = accountService.createAccount("Ali", "STANDARD", 500.0).getAccountNumber();

        accountService.transfer(kaynakNo, hedefNo, 300.0);

        assertEquals(700.0, accountService.getAccount(kaynakNo).getBalance(), 0.001);
        assertEquals(800.0, accountService.getAccount(hedefNo).getBalance(), 0.001);
    }

    @Test
    void transfer_kaynakDondurulmus_reddedilmeli() {
        // DT-02 | R-4.3: kaynak FROZEN (diğer koşullar sağlanıyor) -> 409 / InvalidAccountStateException
        // G-4, G-5: reddedilen transferde iki hesabın bakiyesi de değişmemeli
        String kaynakNo = accountService.createAccount("Bahar", "STANDARD", 1000.0).getAccountNumber();
        String hedefNo = accountService.createAccount("Ali", "STANDARD", 500.0).getAccountNumber();
        accountService.freezeAccount(kaynakNo);

        assertThrows(InvalidAccountStateException.class,
                () -> accountService.transfer(kaynakNo, hedefNo, 300.0));

        assertEquals(1000.0, accountService.getAccount(kaynakNo).getBalance(), 0.001);
        assertEquals(500.0, accountService.getAccount(hedefNo).getBalance(), 0.001);
    }

    @Tag("hata")
    @Test
    void transfer_hedefDondurulmus_reddedilmeli() {
        // DT-03 | R-4.3: hedef FROZEN (diğer koşullar sağlanıyor) -> 409 / InvalidAccountStateException
        // G-4, G-5: reddedilen transferde iki hesabın bakiyesi de değişmemeli. Rapor: H-03
        String kaynakNo = accountService.createAccount("Bahar", "STANDARD", 1000.0).getAccountNumber();
        String hedefNo = accountService.createAccount("Ali", "STANDARD", 500.0).getAccountNumber();
        accountService.freezeAccount(hedefNo);

        assertThrows(InvalidAccountStateException.class,
                () -> accountService.transfer(kaynakNo, hedefNo, 300.0));

        assertEquals(1000.0, accountService.getAccount(kaynakNo).getBalance(), 0.001);
        assertEquals(500.0, accountService.getAccount(hedefNo).getBalance(), 0.001);
    }

    @Tag("hata")
    @Test
    void transfer_ayniHesap_reddedilmeli() {
        // DT-04 | R-4.4: fromAccount == toAccount -> 400 / IllegalArgumentException
        // G-4: reddedilen transferde bakiye değişmemeli. Rapor: H-04
        String no = accountService.createAccount("Bahar", "STANDARD", 1000.0).getAccountNumber();

        assertThrows(IllegalArgumentException.class,
                () -> accountService.transfer(no, no, 300.0));

        assertEquals(1000.0, accountService.getAccount(no).getBalance(), 0.001);
    }

    // ===================== EK TESTLER — Günlük çekim limiti (Bölüm 3, R-3.5) =====================
    // Hesaplar yüksek bakiyeyle açılır; böylece reddin nedeni bakiye değil, yalnızca limit olur.

    @Test
    void withdraw_gunlukLimit_standartTamSinir_kabul() {
        // BVA-07 | R-3.5, Bölüm 3: STANDARD günlük limit 5.000 (dahil). 3.000 + 2.000 = 5.000 -> kabul
        String no = accountService.createAccount("Bahar", "STANDARD", 10000.0).getAccountNumber();
        accountService.withdraw(no, 3000.0);

        Account sonuc = accountService.withdraw(no, 2000.0);

        assertEquals(5000.0, sonuc.getBalance(), 0.001);
    }

    @Test
    void withdraw_gunlukLimit_standartSinirAsan_reddedilmeli() {
        // BVA-08 | R-3.5, Bölüm 3: 3.000 + 2.000,01 = 5.000,01 > 5.000 -> 422 / LimitExceededException
        String no = accountService.createAccount("Bahar", "STANDARD", 10000.0).getAccountNumber();
        accountService.withdraw(no, 3000.0);

        assertThrows(LimitExceededException.class,
                () -> accountService.withdraw(no, 2000.01));

        assertEquals(7000.0, accountService.getAccount(no).getBalance(), 0.001);
    }

    @Tag("hata")
    @Test
    void withdraw_gunlukLimit_premiumTamSinir_kabul() {
        // BVA-09 | R-3.5, Bölüm 3: PREMIUM günlük limit 20.000 (dahil). 15.000 + 5.000 = 20.000 -> kabul. Rapor: H-05
        String no = accountService.createAccount("Bahar", "PREMIUM", 30000.0).getAccountNumber();
        accountService.withdraw(no, 15000.0);

        Account sonuc = accountService.withdraw(no, 5000.0);

        assertEquals(10000.0, sonuc.getBalance(), 0.001);
    }

    @Test
    void withdraw_gunlukLimit_premiumSinirAsan_reddedilmeli() {
        // BVA-10 | R-3.5, Bölüm 3: 15.000 + 5.000,01 = 20.000,01 > 20.000 -> 422 / LimitExceededException
        String no = accountService.createAccount("Bahar", "PREMIUM", 30000.0).getAccountNumber();
        accountService.withdraw(no, 15000.0);

        assertThrows(LimitExceededException.class,
                () -> accountService.withdraw(no, 5000.01));

        assertEquals(15000.0, accountService.getAccount(no).getBalance(), 0.001);
    }

    @Test
    void withdraw_gunlukLimit_basarisizDenemeSayilmaz() {
        // EP-06 | Bölüm 3, §6 dipnot: FAILED çekim denemeleri günlük limite dahil edilmez.
        // 3.000 (başarılı) + 2.500 (limit nedeniyle reddedilir) -> ardından 2.000 kabul edilmeli (3.000 + 2.000 = 5.000)
        String no = accountService.createAccount("Bahar", "STANDARD", 10000.0).getAccountNumber();
        accountService.withdraw(no, 3000.0);
        assertThrows(LimitExceededException.class,
                () -> accountService.withdraw(no, 2500.0));

        Account sonuc = accountService.withdraw(no, 2000.0);

        assertEquals(5000.0, sonuc.getBalance(), 0.001);
    }

    @Test
    void withdraw_gunlukLimit_transferSayilmaz() {
        // EP-07 | R-4.8, Bölüm 3: transferler günlük çekim limitine dahil edilmez.
        // 4.000 transfer -> ardından tek seferde 5.000 çekim kabul edilmeli
        String no = accountService.createAccount("Bahar", "STANDARD", 10000.0).getAccountNumber();
        String hedefNo = accountService.createAccount("Ali", "STANDARD", 0.0).getAccountNumber();
        accountService.transfer(no, hedefNo, 4000.0);

        Account sonuc = accountService.withdraw(no, 5000.0);

        assertEquals(1000.0, sonuc.getBalance(), 0.001);
    }

    // ===================== EK TESTLER — Faiz hesaplama (R-8.x) =====================

    // §5.8 örnek tablosu iki denklik sınıfına ayrıldı: faizi tam TL çıkanlar ve kuruşlu çıkanlar.
    // Böylece H-06 (kuruşların kesilmesi) yalnızca ikinci sınıfı kırmızıya çevirir; oran kontrolü ayrı kalır.

    @ParameterizedTest(name = "EP-08 {index}: {0} {1} TL -> {2} TL")
    @CsvSource({
        "STANDARD, 12000.00, 12030.00",
        "STANDARD, 0.00,     0.00"
    })
    void faiz_tamTLsonuc_ornekleri(String tur, double bakiye, double beklenenYeniBakiye) {
        // EP-08 | R-8.2, R-8.4: faizi tam TL çıkan örnekler (yuvarlama gerekmez). Oran ve 0 bakiye sınırı.
        String no = accountService.createAccount("Bahar", tur, bakiye).getAccountNumber();

        Account sonuc = accountService.calculateInterest(no);

        assertEquals(beklenenYeniBakiye, sonuc.getBalance(), 0.001);
    }

    @Tag("hata")
    @ParameterizedTest(name = "EP-09 {index}: {0} {1} TL -> {2} TL")
    @CsvSource({
        "STANDARD, 1000.00, 1002.50",
        "PREMIUM,  1000.00, 1004.17",
        "PREMIUM,  2500.50, 2510.92"
    })
    void faiz_kurusluSonuc_kurusaYuvarlanmali(String tur, double bakiye, double beklenenYeniBakiye) {
        // EP-09 | R-8.3: faiz kuruşa, yarım yukarı yuvarlanır (4,1666 -> 4,17). Rapor: H-06
        // Gözlem: uygulama faizi tam TL'ye aşağı kesiyor (2,50 -> 2; 4,17 -> 4; 9,90 -> 9).
        String no = accountService.createAccount("Bahar", tur, bakiye).getAccountNumber();

        Account sonuc = accountService.calculateInterest(no);

        assertEquals(beklenenYeniBakiye, sonuc.getBalance(), 0.001);
    }

    @Test
    void faiz_dondurulmusHesap_reddedilmeli() {
        // EP-10 | R-8.1, §4.3: FROZEN hesaba faiz uygulanmaz -> 409 / InvalidAccountStateException. G-4
        String no = accountService.createAccount("Bahar", "STANDARD", 1000.0).getAccountNumber();
        accountService.freezeAccount(no);

        assertThrows(InvalidAccountStateException.class,
                () -> accountService.calculateInterest(no));

        assertEquals(1000.0, accountService.getAccount(no).getBalance(), 0.001);
    }

    @Test
    void faiz_kapaliHesap_reddedilmeli() {
        // EP-11 | R-8.1, §4.3: CLOSED hesaba faiz uygulanmaz -> 409 / InvalidAccountStateException
        String no = accountService.createAccount("Bahar", "STANDARD", 0.0).getAccountNumber();
        accountService.closeAccount(no);

        assertThrows(InvalidAccountStateException.class,
                () -> accountService.calculateInterest(no));
    }

    @Test
    void faiz_islemKaydiOlusturulmali() {
        // EP-12 | R-8.5, §6: INTEREST tipinde, SUCCESS durumunda kayıt; amount = faiz tutarı, balanceAfter = yeni bakiye.
        // R-1.7: hesap açılışı kayıt oluşturmaz, bu yüzden geçmişteki tek kayıt faiz kaydı olmalı.
        // Faizi tam TL çıkan örnek (12.000 -> 30,00) seçildi; böylece test H-06'dan bağımsız olarak yalnızca R-8.5'i ölçer.
        String no = accountService.createAccount("Bahar", "STANDARD", 12000.0).getAccountNumber();
        accountService.calculateInterest(no);

        List<Transaction> gecmis = accountService.getTransactionHistory(no);

        assertEquals(1, gecmis.size());
        Transaction kayit = gecmis.get(0);
        assertEquals(TransactionType.INTEREST, kayit.getType());
        assertEquals(TransactionStatus.SUCCESS, kayit.getStatus());
        assertEquals(30.0, kayit.getAmount(), 0.001);
        assertEquals(12030.0, kayit.getBalanceAfter(), 0.001);
    }

    // ===================== EK TESTLER — §4.2'nin iskelette olmayan "Reddedilir" satırları =====================
    // Hepsi 409 / InvalidAccountStateException bekler; G-4 gereği durum (ve varsa bakiye) değişmemelidir.

    @Test
    void hesap_aktifHesapCozme_reddedilmeli() {
        // ST-06 | §4.2, R-6.1: ACTIVE --unfreeze--> reddedilir, ACTIVE kalır
        String no = accountService.createAccount("Bahar", "STANDARD", 0.0).getAccountNumber();

        assertThrows(InvalidAccountStateException.class,
                () -> accountService.unfreezeAccount(no));

        assertEquals(AccountStatus.ACTIVE, accountService.getAccount(no).getStatus());
    }

    @Tag("hata")
    @Test
    void hesap_aktifHesapKapatma_bakiyeVarsa_reddedilmeli() {
        // ST-07 | §4.2, R-7.2: ACTIVE --close [bakiye≠0]--> reddedilir, ACTIVE kalır, bakiye korunur. Rapor: H-07
        String no = accountService.createAccount("Bahar", "STANDARD", 1000.0).getAccountNumber();

        assertThrows(InvalidAccountStateException.class,
                () -> accountService.closeAccount(no));

        Account guncel = accountService.getAccount(no);
        assertEquals(AccountStatus.ACTIVE, guncel.getStatus());
        assertEquals(1000.0, guncel.getBalance(), 0.001);
    }

    @Tag("hata")
    @Test
    void hesap_dondurulmusHesabiTekrarDondurma_reddedilmeli() {
        // ST-08 | §4.2, R-5.1: FROZEN --freeze--> reddedilir (zaten dondurulmuş), FROZEN kalır. Rapor: H-08
        String no = accountService.createAccount("Bahar", "STANDARD", 0.0).getAccountNumber();
        accountService.freezeAccount(no);

        assertThrows(InvalidAccountStateException.class,
                () -> accountService.freezeAccount(no));

        assertEquals(AccountStatus.FROZEN, accountService.getAccount(no).getStatus());
    }

    @Tag("hata")
    @Test
    void hesap_dondurulmusHesapKapatma_bakiyeVarsa_reddedilmeli() {
        // ST-09 | §4.2, R-7.2: FROZEN --close [bakiye≠0]--> reddedilir, FROZEN kalır, bakiye korunur. Rapor: H-07
        String no = accountService.createAccount("Bahar", "STANDARD", 1000.0).getAccountNumber();
        accountService.freezeAccount(no);

        assertThrows(InvalidAccountStateException.class,
                () -> accountService.closeAccount(no));

        Account guncel = accountService.getAccount(no);
        assertEquals(AccountStatus.FROZEN, guncel.getStatus());
        assertEquals(1000.0, guncel.getBalance(), 0.001);
    }

    @Test
    void hesap_kapaliHesabiDondurma_reddedilmeli() {
        // ST-10 | §4.2, R-5.1: CLOSED --freeze--> reddedilir, CLOSED kalır
        String no = accountService.createAccount("Bahar", "STANDARD", 0.0).getAccountNumber();
        accountService.closeAccount(no);

        assertThrows(InvalidAccountStateException.class,
                () -> accountService.freezeAccount(no));

        assertEquals(AccountStatus.CLOSED, accountService.getAccount(no).getStatus());
    }

    @Test
    void hesap_kapaliHesabiTekrarKapatma_reddedilmeli() {
        // ST-11 | §4.2, R-7.1: CLOSED --close--> reddedilir (zaten kapalı), CLOSED kalır
        String no = accountService.createAccount("Bahar", "STANDARD", 0.0).getAccountNumber();
        accountService.closeAccount(no);

        assertThrows(InvalidAccountStateException.class,
                () -> accountService.closeAccount(no));

        assertEquals(AccountStatus.CLOSED, accountService.getAccount(no).getStatus());
    }

    // ===================== EK TESTLER — Limit karar tablosu: PREMIUM yatırma limiti (Bölüm 3, R-2.4) =====================

    @Test
    void deposit_premiumMaksimum_50000TL() {
        // BVA-11 | R-2.4, Bölüm 3: PREMIUM tek seferlik limit = 50.000,00 TL (sınır dahil) -> kabul
        String no = accountService.createAccount("Bahar", "PREMIUM", 0.0).getAccountNumber();

        Account sonuc = accountService.deposit(no, 50000.00);

        assertEquals(50000.00, sonuc.getBalance(), 0.001);
    }

    @Test
    void deposit_premiumMaksimumuAsan_50000_01TL() {
        // BVA-12 | R-2.4, Bölüm 3: sınırın hemen üstü = 50.000,01 TL -> 422 / LimitExceededException. G-4
        String no = accountService.createAccount("Bahar", "PREMIUM", 0.0).getAccountNumber();

        assertThrows(LimitExceededException.class,
                () -> accountService.deposit(no, 50000.01));

        assertEquals(0.0, accountService.getAccount(no).getBalance(), 0.001);
    }

    // ===================== EK TESTLER — Hesap açma (R-1.x) =====================

    @Test
    void createAccount_kucukHarfHesapTuru_reddedilmeli() {
        // EP-13 | R-1.2: accountType büyük harf, birebir eşleşme ("standard" geçersiz sınıf) -> 400 / IllegalArgumentException
        assertThrows(IllegalArgumentException.class,
                () -> accountService.createAccount("Bahar", "standard", 100.0));
    }

    @Test
    void createAccount_yalnizcaBosluktanOlusanIsim_reddedilmeli() {
        // EP-14 | R-1.1: ownerName yalnızca boşluklardan oluşuyorsa ("   ") reddedilir -> 400 / IllegalArgumentException
        assertThrows(IllegalArgumentException.class,
                () -> accountService.createAccount("   ", "STANDARD", 100.0));
    }

    // ===================== EK TESTLER — İşlem kaydı (§6) =====================

    @Tag("hata")
    @Test
    void deposit_reddedilenDeneme_failedKaydiOlusturulmali() {
        // Rapor: H-09 (gözlem: yatırma ve çekmede hiçbir red nedeni için FAILED kaydı oluşmuyor)
        // EP-15 | R-2.7, §6: var olan hesapta iş kuralı nedeniyle reddedilen yatırma denemesi
        // DEPOSIT tipinde, FAILED durumunda, balanceAfter = değişmemiş bakiye olan bir kayıt oluşturur.
        // Red nedeni olarak limit aşımı seçildi (H-01'deki 0 TL hatasından bağımsız olsun diye).
        String no = accountService.createAccount("Bahar", "STANDARD", 1000.0).getAccountNumber();
        assertThrows(LimitExceededException.class,
                () -> accountService.deposit(no, 10000.01));

        List<Transaction> gecmis = accountService.getTransactionHistory(no);

        assertEquals(1, gecmis.size());
        Transaction kayit = gecmis.get(0);
        assertEquals(TransactionType.DEPOSIT, kayit.getType());
        assertEquals(TransactionStatus.FAILED, kayit.getStatus());
        assertEquals(1000.0, kayit.getBalanceAfter(), 0.001);
    }
}
