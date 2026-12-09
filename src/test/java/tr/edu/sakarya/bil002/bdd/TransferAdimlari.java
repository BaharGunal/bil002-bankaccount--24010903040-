package tr.edu.sakarya.bil002.bdd;

import static org.junit.jupiter.api.Assertions.assertTrue;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.springframework.beans.factory.annotation.Autowired;
import tr.edu.sakarya.bil002.model.TransactionStatus;
import tr.edu.sakarya.bil002.model.TransactionType;
import tr.edu.sakarya.bil002.service.AccountService;

/** Adım tanımları: transfer.feature (GEREKSINIMLER.md 5.4, R-4.x). */
public class TransferAdimlari {

    /** İlk hanesi 0 olduğu için sistemin asla üretmeyeceği bir hesap numarası (bkz. 2.1). */
    private static final String OLMAYAN_HESAP = "0000000000";

    @Autowired
    private AccountService accountService;

    @Autowired
    private SenaryoBaglami baglam;

    @Given("ikinci hesap dondurulmuş")
    public void ikinciHesapDondurulmus() {
        accountService.freezeAccount(baglam.ikinciHesapNo());
    }

    @Given("hesaptan ikinci hesaba {double} TL transfer edilmiş")
    public void transferEdilmis(double tutar) {
        accountService.transfer(baglam.hesapNo(), baglam.ikinciHesapNo(), tutar);
    }

    @When("hesaptan ikinci hesaba {double} TL transfer edilir")
    public void transferEdilir(double tutar) {
        baglam.dene(() -> accountService.transfer(baglam.hesapNo(), baglam.ikinciHesapNo(), tutar));
    }

    @When("hesaptan ikinci hesaba {double} TL transfer edilmeye çalışılır")
    public void transferEdilmeyeCalisilir(double tutar) {
        baglam.dene(() -> accountService.transfer(baglam.hesapNo(), baglam.ikinciHesapNo(), tutar));
    }

    @When("hesaptan yine kendisine {double} TL transfer edilmeye çalışılır")
    public void ayniHesabaTransfer(double tutar) {
        baglam.dene(() -> accountService.transfer(baglam.hesapNo(), baglam.hesapNo(), tutar));
    }

    @When("hesaptan var olmayan bir hesaba {double} TL transfer edilmeye çalışılır")
    public void olmayanHesabaTransfer(double tutar) {
        baglam.dene(() -> accountService.transfer(baglam.hesapNo(), OLMAYAN_HESAP, tutar));
    }

    @Then("ikinci hesabın işlem geçmişinde {word} türünde {word} durumunda bir kayıt olmalı")
    public void ikinciHesapGecmisindeKayitOlmali(String tur, String durum) {
        TransactionType beklenenTur = TransactionType.valueOf(tur);
        TransactionStatus beklenenDurum = TransactionStatus.valueOf(durum);
        boolean varMi = accountService.getTransactionHistory(baglam.ikinciHesapNo()).stream()
                .anyMatch(t -> t.getType() == beklenenTur && t.getStatus() == beklenenDurum);
        assertTrue(varMi, "İkinci hesabın geçmişinde " + tur + " / " + durum + " kaydı bulunamadı");
    }
}
