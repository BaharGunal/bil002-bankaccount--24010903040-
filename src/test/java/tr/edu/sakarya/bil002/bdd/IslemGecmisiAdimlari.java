package tr.edu.sakarya.bil002.bdd;

import static org.junit.jupiter.api.Assertions.assertEquals;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import tr.edu.sakarya.bil002.model.Transaction;
import tr.edu.sakarya.bil002.service.AccountService;

/** Adım tanımları: islem_gecmisi.feature (GEREKSINIMLER.md 5.9 R-9.x ve Bölüm 6). */
public class IslemGecmisiAdimlari {

    @Autowired
    private AccountService accountService;

    @Autowired
    private SenaryoBaglami baglam;

    /** Bu sınıfın Then adımlarının kontrol ettiği, en son sorgulanan geçmiş. */
    private List<Transaction> gecmis;

    @Given("hesaba {double} TL yatırılmış")
    public void yatirilmis(double tutar) {
        accountService.deposit(baglam.hesapNo(), tutar);
    }

    @When("hesaba {double} TL yatırılması denenir")
    public void yatirilmasiDenenir(double tutar) {
        baglam.dene(() -> accountService.deposit(baglam.hesapNo(), tutar));
    }

    @When("hesabın işlem geçmişi sorgulanır")
    public void gecmisSorgulanir() {
        baglam.dene(() -> gecmis = accountService.getTransactionHistory(baglam.hesapNo()));
    }

    @When("var olmayan bir hesabın işlem geçmişi sorgulanmaya çalışılır")
    public void olmayanHesapSorgulanir() {
        baglam.dene(() -> gecmis = accountService.getTransactionHistory("0000000000"));
    }

    @Then("işlem geçmişinde {int} kayıt olmalı")
    public void kayitSayisi(int beklenen) {
        assertEquals(beklenen, gecmis.size());
    }

    @Then("işlem geçmişindeki kayıtlar en yeniden en eskiye {string} sırasında olmalı")
    public void kayitSirasi(String beklenenSira) {
        String gercekSira = String.join(", ", gecmis.stream().map(t -> t.getType().name()).toList());
        assertEquals(beklenenSira, gercekSira);
    }
}
