package tr.edu.sakarya.bil002.tdd;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import tr.edu.sakarya.bil002.exception.InsufficientBalanceException;
import tr.edu.sakarya.bil002.exception.InvalidAccountStateException;
import tr.edu.sakarya.bil002.model.Account;
import tr.edu.sakarya.bil002.service.AccountService;

/**
 * TDD: hesap türü yükseltme (STANDARD -> PREMIUM).
 * Kurallar: yalnızca ACTIVE ve STANDARD hesap yükseltilir, bakiye en az 1.000 TL olmalıdır.
 * Her test önce kırmızı (red) olarak yazıldı, ardından onu geçiren kod eklendi (green).
 */
@SpringBootTest
@AutoConfigureMockMvc
class AccountUpgradeTddTest {

    @Autowired
    private AccountService accountService;

    @Autowired
    private MockMvc mockMvc;

    @Test
    void upgrade_aktifStandartHesap_bakiyeTamSinir_premiumOlmali() {
        // TDD-01 | Bakiye tam 1.000 TL (sınır dahil), ACTIVE STANDARD hesap -> PREMIUM olur, bakiye değişmez
        String no = accountService.createAccount("Bahar", "STANDARD", 1000.0).getAccountNumber();

        Account sonuc = accountService.upgradeAccount(no);

        assertEquals("PREMIUM", sonuc.getAccountType());
        assertEquals("PREMIUM", accountService.getAccount(no).getAccountType());
        assertEquals(1000.0, sonuc.getBalance(), 0.001);
    }

    @Test
    void upgrade_bakiyeSinirAlti_reddedilmeli() {
        // TDD-02 | Bakiye 999,99 TL (sınırın hemen altı) -> 422 / InsufficientBalanceException, tür STANDARD kalır
        String no = accountService.createAccount("Bahar", "STANDARD", 999.99).getAccountNumber();

        assertThrows(InsufficientBalanceException.class,
                () -> accountService.upgradeAccount(no));

        assertEquals("STANDARD", accountService.getAccount(no).getAccountType());
    }

    @Test
    void upgrade_dondurulmusHesap_reddedilmeli() {
        // TDD-03 | FROZEN hesap (bakiye 5.000, bakiye kuralı sağlanıyor) -> 409 / InvalidAccountStateException
        String no = accountService.createAccount("Bahar", "STANDARD", 5000.0).getAccountNumber();
        accountService.freezeAccount(no);

        assertThrows(InvalidAccountStateException.class,
                () -> accountService.upgradeAccount(no));

        assertEquals("STANDARD", accountService.getAccount(no).getAccountType());
    }

    @Test
    void upgrade_kapaliHesap_reddedilmeli() {
        // TDD-04 | CLOSED hesap -> 409 / InvalidAccountStateException.
        // Bakiye 0: R-7.2'ye uygun kapatma (H-07'ye dayanmaz). Durum kontrolü bakiye kontrolünden önce yapılmalı.
        String no = accountService.createAccount("Bahar", "STANDARD", 0.0).getAccountNumber();
        accountService.closeAccount(no);

        assertThrows(InvalidAccountStateException.class,
                () -> accountService.upgradeAccount(no));

        assertEquals("STANDARD", accountService.getAccount(no).getAccountType());
    }

    @Test
    void upgrade_zatenPremiumHesap_reddedilmeli() {
        // TDD-05 | ACTIVE PREMIUM hesap (bakiye 5.000) tekrar yükseltilemez -> 409 / InvalidAccountStateException
        String no = accountService.createAccount("Bahar", "PREMIUM", 5000.0).getAccountNumber();

        assertThrows(InvalidAccountStateException.class,
                () -> accountService.upgradeAccount(no));

        Account hesap = accountService.getAccount(no);
        assertEquals("PREMIUM", hesap.getAccountType());
        assertEquals(5000.0, hesap.getBalance(), 0.001);
    }

    // ===================== HTTP uç noktası: POST /api/accounts/{no}/upgrade =====================

    @Test
    void upgradeEndpoint_uygunHesap_200vePremiumDonmeli() throws Exception {
        // TDD-06 | POST /api/accounts/{no}/upgrade -> 200, yanıt gövdesinde accountType = PREMIUM
        String no = accountService.createAccount("Bahar", "STANDARD", 2000.0).getAccountNumber();

        mockMvc.perform(post("/api/accounts/{no}/upgrade", no))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accountNumber").value(no))
                .andExpect(jsonPath("$.accountType").value("PREMIUM"));
    }

    @Test
    void upgradeEndpoint_yetersizBakiye_422Donmeli() throws Exception {
        // TDD-07 | Bakiye 999,99 -> InsufficientBalanceException, HTTP 422 olarak dönmeli
        String no = accountService.createAccount("Bahar", "STANDARD", 999.99).getAccountNumber();

        mockMvc.perform(post("/api/accounts/{no}/upgrade", no))
                .andExpect(status().isUnprocessableEntity());

        assertEquals("STANDARD", accountService.getAccount(no).getAccountType());
    }
}
