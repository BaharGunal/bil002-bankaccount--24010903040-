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

import tr.edu.sakarya.bil002.exception.InvalidAccountStateException;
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

    @Test
    void calculateInterest_standartHesap_dogruFaiz() {
        // TODO
    }

    @Test
    void calculateInterest_premiumHesap_dogruFaiz() {
        // TODO
    }

    @Test
    void withdraw_gunlukLimitKontrol_standart() {
        // TODO
    }

    @Test
    void withdraw_gunlukLimitKontrol_premium() {
        // TODO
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
}
