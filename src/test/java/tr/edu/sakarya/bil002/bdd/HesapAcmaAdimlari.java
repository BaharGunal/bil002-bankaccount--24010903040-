package tr.edu.sakarya.bil002.bdd;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.springframework.beans.factory.annotation.Autowired;
import tr.edu.sakarya.bil002.service.AccountService;

/** Adım tanımları: hesap_acma.feature (GEREKSINIMLER.md 5.1, R-1.x). */
public class HesapAcmaAdimlari {

    @Autowired
    private AccountService accountService;

    @Autowired
    private SenaryoBaglami baglam;

    @When("{string} adına {word} türünde {double} TL başlangıç bakiyesiyle hesap açılır")
    public void hesapAcilir(String isim, String tur, double bakiye) {
        baglam.setHesap(accountService.createAccount(isim, tur, bakiye));
    }

    @When("{string} adına {word} türünde başlangıç bakiyesi belirtilmeden hesap açılır")
    public void bakiyesizHesapAcilir(String isim, String tur) {
        baglam.setHesap(accountService.createAccount(isim, tur, null));
    }

    @When("{string} adına {word} türünde {double} TL başlangıç bakiyesiyle hesap açılmaya çalışılır")
    public void hesapAcilmayaCalisilir(String isim, String tur, double bakiye) {
        baglam.dene(() -> baglam.setHesap(accountService.createAccount(isim, tur, bakiye)));
    }

    @Then("hesap numarası 10 haneli olmalı ve 0 ile başlamamalı")
    public void hesapNumarasiGecerliOlmali() {
        String no = baglam.hesapNo();
        assertTrue(no.matches("[1-9][0-9]{9}"), "Geçersiz hesap numarası: " + no);
    }

    @Then("hesabın sahibi {string} ve türü {word} olmalı")
    public void sahibiVeTuruOlmali(String isim, String tur) {
        assertEquals(isim, accountService.getAccount(baglam.hesapNo()).getOwnerName());
        assertEquals(tur, accountService.getAccount(baglam.hesapNo()).getAccountType());
    }

    @Then("iki hesabın numaraları farklı olmalı")
    public void numaralarFarkliOlmali() {
        assertTrue(!baglam.hesapNo().equals(baglam.ikinciHesapNo()), "İki hesap aynı numarayı aldı");
    }
}
