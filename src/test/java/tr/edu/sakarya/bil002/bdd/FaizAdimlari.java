package tr.edu.sakarya.bil002.bdd;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import tr.edu.sakarya.bil002.model.Transaction;
import tr.edu.sakarya.bil002.model.TransactionType;
import tr.edu.sakarya.bil002.service.AccountService;

/** Adım tanımları: faiz.feature (GEREKSINIMLER.md 5.8, R-8.x). */
public class FaizAdimlari {

    @Autowired
    private AccountService accountService;

    @Autowired
    private SenaryoBaglami baglam;

    @When("hesaba aylık faiz uygulanır")
    public void faizUygulanir() {
        baglam.dene(() -> accountService.calculateInterest(baglam.hesapNo()));
    }

    @When("hesaba aylık faiz uygulanmaya çalışılır")
    public void faizUygulanmayaCalisilir() {
        baglam.dene(() -> accountService.calculateInterest(baglam.hesapNo()));
    }

    @Then("faiz kaydının tutarı {double} TL olmalı")
    public void faizKaydininTutari(double beklenen) {
        List<Transaction> faizKayitlari = accountService.getTransactionHistory(baglam.hesapNo()).stream()
                .filter(t -> t.getType() == TransactionType.INTEREST)
                .toList();
        assertTrue(!faizKayitlari.isEmpty(), "INTEREST kaydı bulunamadı");
        assertEquals(beklenen, faizKayitlari.get(0).getAmount(), 0.001);
    }
}
