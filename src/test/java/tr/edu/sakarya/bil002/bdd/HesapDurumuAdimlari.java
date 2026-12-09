package tr.edu.sakarya.bil002.bdd;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import org.springframework.beans.factory.annotation.Autowired;
import tr.edu.sakarya.bil002.service.AccountService;

/** Adım tanımları: hesap_durumu.feature (GEREKSINIMLER.md 4.2 durum geçiş tablosu, R-5, R-6, R-7). */
public class HesapDurumuAdimlari {

    @Autowired
    private AccountService accountService;

    @Autowired
    private SenaryoBaglami baglam;

    /** Hesabı istenen başlangıç durumuna getirir. CLOSED için bakiyenin 0 olması gerekir (R-7.2). */
    @Given("hesap {word} durumuna getirilmiş")
    public void durumunaGetirilmis(String durum) {
        switch (durum) {
            case "ACTIVE" -> { }
            case "FROZEN" -> accountService.freezeAccount(baglam.hesapNo());
            case "CLOSED" -> accountService.closeAccount(baglam.hesapNo());
            default -> throw new IllegalArgumentException("Tanımsız durum: " + durum);
        }
    }

    @When("hesaba {string} işlemi uygulanır")
    public void islemUygulanir(String olay) {
        baglam.dene(() -> uygula(olay));
    }

    @When("hesaba {string} işlemi uygulanmaya çalışılır")
    public void islemUygulanmayaCalisilir(String olay) {
        baglam.dene(() -> uygula(olay));
    }

    private void uygula(String olay) {
        String no = baglam.hesapNo();
        switch (olay) {
            case "dondurma" -> accountService.freezeAccount(no);
            case "dondurmayı kaldırma" -> accountService.unfreezeAccount(no);
            case "kapatma" -> accountService.closeAccount(no);
            default -> throw new IllegalStateException("Tanımsız işlem: " + olay);
        }
    }
}
