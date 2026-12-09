package tr.edu.sakarya.bil002.whitebox;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import tr.edu.sakarya.bil002.exception.InsufficientBalanceException;
import tr.edu.sakarya.bil002.exception.InvalidAccountStateException;
import tr.edu.sakarya.bil002.exception.LimitExceededException;
import tr.edu.sakarya.bil002.model.Account;
import tr.edu.sakarya.bil002.model.Transaction;
import tr.edu.sakarya.bil002.model.TransactionStatus;
import tr.edu.sakarya.bil002.model.TransactionType;
import tr.edu.sakarya.bil002.repository.TransactionRepository;
import tr.edu.sakarya.bil002.service.AccountService;

/**
 * Beyaz kutu testleri: kaynak kodu inceleyerek dal kapsama (branch coverage) hedefleyin.
 * Her if-else dalı için en az bir test olmalı. Kapsama raporu: mvn test → target/site/jacoco/index.html
 */
@ExtendWith(SpringExtension.class)
@SpringBootTest
class AccountServiceWhiteBoxTest {

    @Autowired
    private AccountService accountService;

    @Autowired
    private TransactionRepository transactionRepository;

    // ===================== Hocanın iskelet testleri =====================

    @Test
    void calculateInterest_standartHesap_dogruFaiz() {
        // WB-11 | Dal: calculateInterest satır 170, PREMIUM.equals(...) = YANLIŞ -> annualRate = 3
        // R-8.2: STANDARD %3. 12.000 x 0,03 / 12 = 30,00 (tam TL seçildi; H-06 yuvarlama hatasından bağımsız)
        String no = accountService.createAccount("Bahar", "STANDARD", 12000.0).getAccountNumber();

        Account sonuc = accountService.calculateInterest(no);

        assertEquals(12030.0, sonuc.getBalance(), 0.001);
    }

    @Test
    void calculateInterest_premiumHesap_dogruFaiz() {
        // WB-12 | Dal: calculateInterest satır 170, PREMIUM.equals(...) = DOĞRU -> annualRate = 5
        // R-8.2: PREMIUM %5. 2.400 x 0,05 / 12 = 10,00 (tam TL seçildi; H-06 yuvarlama hatasından bağımsız)
        String no = accountService.createAccount("Bahar", "PREMIUM", 2400.0).getAccountNumber();

        Account sonuc = accountService.calculateInterest(no);

        assertEquals(2410.0, sonuc.getBalance(), 0.001);
    }

    @Test
    void withdraw_gunlukLimitKontrol_standart() {
        // WB-13 | Dal: checkDailyWithdrawalLimit satır 215 PREMIUM = YANLIŞ -> satır 220 (total > 5.000) = DOĞRU
        // R-3.5: STANDARD günlük limit 5.000. Tek seferde 5.000,01 -> 422 / LimitExceededException
        String no = accountService.createAccount("Bahar", "STANDARD", 10000.0).getAccountNumber();

        assertThrows(LimitExceededException.class,
                () -> accountService.withdraw(no, 5000.01));

        assertEquals(10000.0, accountService.getAccount(no).getBalance(), 0.001);
    }

    @Test
    void withdraw_gunlukLimitKontrol_premium() {
        // WB-14 | Dal: checkDailyWithdrawalLimit satır 215 PREMIUM = DOĞRU -> satır 216 (total >= 20.000) = DOĞRU
        // R-3.5: PREMIUM günlük limit 20.000. Tek seferde 20.000,01 -> 422 / LimitExceededException
        // (Tam 20.000'in yanlışlıkla reddedilmesi H-05'tir; kara kutuda BVA-09 ile raporlandı.)
        String no = accountService.createAccount("Bahar", "PREMIUM", 30000.0).getAccountNumber();

        assertThrows(LimitExceededException.class,
                () -> accountService.withdraw(no, 20000.01));

        assertEquals(30000.0, accountService.getAccount(no).getBalance(), 0.001);
    }

    // ===================== Kod okuyarak bulunan eksik kontroller =====================

    @Tag("hata")
    @Test
    void withdraw_dondurulmusHesap_reddedilmeli() {
        // WB-01 | R-3.3, §4.3: FROZEN hesaptan çekim reddedilmeli -> 409 / InvalidAccountStateException. Rapor: H-10
        // Kod: AccountService.withdraw (satır 93-106) deposit'teki requireActive(account) çağrısını içermiyor;
        // hesap durumu hiç kontrol edilmiyor.
        Account hesap = accountService.createAccount("Bahar", "STANDARD", 1000.0);
        String no = hesap.getAccountNumber();
        accountService.freezeAccount(no);

        assertThrows(InvalidAccountStateException.class,
                () -> accountService.withdraw(no, 100.0));

        assertEquals(1000.0, accountService.getAccount(no).getBalance(), 0.001);
    }

    @Tag("hata")
    @Test
    void withdraw_oncekiGununCekimleri_limiteSayilmamali() {
        // WB-02 | Bölüm 3, R-3.5, G-6: yalnızca bugünün başarılı çekimleri limite dahildir; her gün limit sıfırlanır.
        // Rapor: H-11. Kod: TransactionService.getDailyWithdrawalTotal (satır 42-49) tarih filtresi uygulamıyor,
        // hesabın tüm zamanlardaki başarılı çekimlerini topluyor.
        // Teknik: zaman test içinde beklenemediği için test verisi kontrol edildi. Transaction.onCreate()
        // (@PrePersist) timestamp yalnızca null ise "şimdi" atıyor; bu yüzden dünkü bir kayıt doğrudan eklenebiliyor.
        String no = accountService.createAccount("Bahar", "STANDARD", 10000.0).getAccountNumber();

        Transaction dunkuCekim = new Transaction(no, TransactionType.WITHDRAWAL, 5000.0, 5000.0,
                "Dünkü çekim", TransactionStatus.SUCCESS);
        dunkuCekim.setTimestamp(LocalDateTime.now().minusDays(1));
        transactionRepository.save(dunkuCekim);

        Account sonuc = accountService.withdraw(no, 1000.0);

        assertEquals(9000.0, sonuc.getBalance(), 0.001);
    }

    // ===================== JaCoCo'da kapsanmayan dallar (başlangıç: 40/48 dal) =====================

    @Test
    void createAccount_nullIsim_reddedilmeli() {
        // WB-03 | Dal: createAccount satır 46, (ownerName == null) = DOĞRU. R-1.1 -> 400 / IllegalArgumentException
        assertThrows(IllegalArgumentException.class,
                () -> accountService.createAccount(null, "STANDARD", 100.0));
    }

    @Test
    void createAccount_nullBaslangicBakiyesi_sifirKabulEdilmeli() {
        // WB-04 | Dal: createAccount satır 52, (initialBalance != null) = YANLIŞ -> 0.0. R-1.3
        Account hesap = accountService.createAccount("Bahar", "STANDARD", null);

        assertEquals(0.0, hesap.getBalance(), 0.001);
    }

    @Test
    void deposit_nullTutar_reddedilmeli() {
        // WB-05 | Dal: deposit satır 79, (amount == null) = DOĞRU. R-2.2 -> 400 / IllegalArgumentException
        String no = accountService.createAccount("Bahar", "STANDARD", 1000.0).getAccountNumber();

        assertThrows(IllegalArgumentException.class,
                () -> accountService.deposit(no, null));

        assertEquals(1000.0, accountService.getAccount(no).getBalance(), 0.001);
    }

    @Test
    void withdraw_nullTutar_reddedilmeli() {
        // WB-06 | Dal: withdraw satır 95, (amount == null) = DOĞRU. R-3.2 -> 400 / IllegalArgumentException
        String no = accountService.createAccount("Bahar", "STANDARD", 1000.0).getAccountNumber();

        assertThrows(IllegalArgumentException.class,
                () -> accountService.withdraw(no, null));

        assertEquals(1000.0, accountService.getAccount(no).getBalance(), 0.001);
    }

    @Test
    void withdraw_sifirTutar_reddedilmeli() {
        // WB-07 | Dal: withdraw satır 95, (amount <= 0) = DOĞRU. R-3.2 -> 400 / IllegalArgumentException
        String no = accountService.createAccount("Bahar", "STANDARD", 1000.0).getAccountNumber();

        assertThrows(IllegalArgumentException.class,
                () -> accountService.withdraw(no, 0.0));

        assertEquals(1000.0, accountService.getAccount(no).getBalance(), 0.001);
    }

    @Test
    void transfer_nullTutar_reddedilmeli() {
        // WB-08 | Dal: transfer satır 110, (amount == null) = DOĞRU. R-4.1 -> 400 / IllegalArgumentException
        String kaynakNo = accountService.createAccount("Bahar", "STANDARD", 1000.0).getAccountNumber();
        String hedefNo = accountService.createAccount("Ali", "STANDARD", 500.0).getAccountNumber();

        assertThrows(IllegalArgumentException.class,
                () -> accountService.transfer(kaynakNo, hedefNo, null));

        assertEquals(1000.0, accountService.getAccount(kaynakNo).getBalance(), 0.001);
        assertEquals(500.0, accountService.getAccount(hedefNo).getBalance(), 0.001);
    }

    @Test
    void transfer_sifirTutar_reddedilmeli() {
        // WB-09 | Dal: transfer satır 110, (amount <= 0) = DOĞRU. R-4.1 -> 400 / IllegalArgumentException
        String kaynakNo = accountService.createAccount("Bahar", "STANDARD", 1000.0).getAccountNumber();
        String hedefNo = accountService.createAccount("Ali", "STANDARD", 500.0).getAccountNumber();

        assertThrows(IllegalArgumentException.class,
                () -> accountService.transfer(kaynakNo, hedefNo, 0.0));

        assertEquals(1000.0, accountService.getAccount(kaynakNo).getBalance(), 0.001);
        assertEquals(500.0, accountService.getAccount(hedefNo).getBalance(), 0.001);
    }

    @Test
    void transfer_yetersizBakiye_reddedilmeli() {
        // WB-10 | Dal: transfer satır 117, (source.getBalance() < amount) = DOĞRU.
        // R-4.5 -> 422 / InsufficientBalanceException. G-4, G-5: iki bakiye de değişmemeli
        String kaynakNo = accountService.createAccount("Bahar", "STANDARD", 1000.0).getAccountNumber();
        String hedefNo = accountService.createAccount("Ali", "STANDARD", 500.0).getAccountNumber();

        assertThrows(InsufficientBalanceException.class,
                () -> accountService.transfer(kaynakNo, hedefNo, 1000.01));

        assertEquals(1000.0, accountService.getAccount(kaynakNo).getBalance(), 0.001);
        assertEquals(500.0, accountService.getAccount(hedefNo).getBalance(), 0.001);
    }
}
