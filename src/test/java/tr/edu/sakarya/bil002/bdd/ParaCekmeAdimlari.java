package tr.edu.sakarya.bil002.bdd;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import java.time.LocalDateTime;
import org.springframework.beans.factory.annotation.Autowired;
import tr.edu.sakarya.bil002.model.Transaction;
import tr.edu.sakarya.bil002.model.TransactionStatus;
import tr.edu.sakarya.bil002.model.TransactionType;
import tr.edu.sakarya.bil002.repository.TransactionRepository;
import tr.edu.sakarya.bil002.service.AccountService;

/** Adım tanımları: para_cekme.feature (GEREKSINIMLER.md 5.3, R-3.x ve Bölüm 3 günlük limit). */
public class ParaCekmeAdimlari {

    @Autowired
    private AccountService accountService;

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private SenaryoBaglami baglam;

    @Given("bugün hesaptan {double} TL çekilmiş")
    public void bugunCekilmis(double tutar) {
        accountService.withdraw(baglam.hesapNo(), tutar);
    }

    /**
     * Bir gün bekleyemeyeceğimiz için test verisini kontrol ediyoruz:
     * dün tarihli başarılı bir çekim kaydı doğrudan veritabanına eklenir (bakiye değiştirilmez).
     */
    @Given("dün hesaptan {double} TL çekilmiş")
    public void dunCekilmis(double tutar) {
        Transaction dunku = new Transaction(baglam.hesapNo(), TransactionType.WITHDRAWAL, tutar,
                baglam.getHesap().getBalance(), "Dünkü çekim", TransactionStatus.SUCCESS);
        dunku.setTimestamp(LocalDateTime.now().minusDays(1));
        transactionRepository.save(dunku);
    }

    @When("hesaptan {double} TL çekilir")
    public void cekilir(double tutar) {
        baglam.dene(() -> accountService.withdraw(baglam.hesapNo(), tutar));
    }

    @When("hesaptan {double} TL çekilmeye çalışılır")
    public void cekilmeyeCalisilir(double tutar) {
        baglam.dene(() -> accountService.withdraw(baglam.hesapNo(), tutar));
    }
}
