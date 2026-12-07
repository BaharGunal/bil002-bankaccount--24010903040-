package tr.edu.sakarya.bil002.whitebox;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import tr.edu.sakarya.bil002.exception.InvalidAccountStateException;
import tr.edu.sakarya.bil002.model.Account;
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
}
