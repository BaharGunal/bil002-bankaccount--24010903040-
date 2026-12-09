package tr.edu.sakarya.bil002.bdd;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import tr.edu.sakarya.bil002.exception.AccountNotFoundException;
import tr.edu.sakarya.bil002.exception.InsufficientBalanceException;
import tr.edu.sakarya.bil002.exception.InvalidAccountStateException;
import tr.edu.sakarya.bil002.exception.LimitExceededException;
import tr.edu.sakarya.bil002.model.Account;
import tr.edu.sakarya.bil002.model.TransactionStatus;
import tr.edu.sakarya.bil002.model.TransactionType;
import tr.edu.sakarya.bil002.service.AccountService;

/**
 * Birden fazla feature dosyasında kullanılan ortak adımlar (hesap hazırlama ve sonuç kontrolleri).
 * Bir adım cümlesi yalnızca tek bir sınıfta tanımlanır.
 */
public class OrtakAdimlar {

    /** İş dilindeki red nedeni -> GEREKSINIMLER.md Bölüm 7'deki hata türü. */
    private static final Map<String, Class<? extends RuntimeException>> RED_NEDENLERI = Map.of(
            "geçersiz girdi", IllegalArgumentException.class,                // 400
            "hesap bulunamadı", AccountNotFoundException.class,              // 404
            "hesap durumu uygun değil", InvalidAccountStateException.class,  // 409
            "yetersiz bakiye", InsufficientBalanceException.class,           // 422
            "limit aşımı", LimitExceededException.class);                    // 422

    @Autowired
    private AccountService accountService;

    @Autowired
    private SenaryoBaglami baglam;

    // ===================== Given: başlangıç durumu =====================

    @Given("{word} türünde aktif bir hesap var ve bakiyesi {double} TL")
    public void aktifHesapVar(String tur, double bakiye) {
        baglam.setHesap(accountService.createAccount("Ayşe Yılmaz", tur, bakiye));
    }

    @Given("{word} türünde ikinci bir aktif hesap var ve bakiyesi {double} TL")
    public void ikinciAktifHesapVar(String tur, double bakiye) {
        baglam.setIkinciHesap(accountService.createAccount("Mehmet Kaya", tur, bakiye));
    }

    @Given("hesap dondurulmuş")
    public void hesapDondurulmus() {
        accountService.freezeAccount(baglam.hesapNo());
    }

    @Given("hesap kapatılmış")
    public void hesapKapatilmis() {
        accountService.closeAccount(baglam.hesapNo());
    }

    // ===================== Then: sonuç kontrolleri =====================

    @Then("işlem başarılı olmalı")
    public void islemBasariliOlmali() {
        assertNull(baglam.getHata(), () -> "İşlemin başarılı olması bekleniyordu ama reddedildi: "
                + baglam.getHata().getMessage());
    }

    @Then("işlem {string} nedeniyle reddedilmeli")
    public void islemReddedilmeli(String neden) {
        Class<? extends RuntimeException> beklenen = RED_NEDENLERI.get(neden);
        assertNotNull(beklenen, "Tanımsız red nedeni: " + neden);
        assertNotNull(baglam.getHata(), "İşlemin '" + neden + "' nedeniyle reddedilmesi bekleniyordu ama kabul edildi");
        assertInstanceOf(beklenen, baglam.getHata(), "Red nedeni farklı: " + baglam.getHata().getMessage());
    }

    @Then("hesabın bakiyesi {double} TL olmalı")
    public void hesabinBakiyesiOlmali(double beklenen) {
        assertEquals(beklenen, guncel(baglam.hesapNo()).getBalance(), 0.001);
    }

    @Then("ikinci hesabın bakiyesi {double} TL olmalı")
    public void ikinciHesabinBakiyesiOlmali(double beklenen) {
        assertEquals(beklenen, guncel(baglam.ikinciHesapNo()).getBalance(), 0.001);
    }

    @Then("hesabın bakiyesi değişmemeli")
    public void hesabinBakiyesiDegismemeli() {
        assertEquals(baglam.getOncekiBakiye(), guncel(baglam.hesapNo()).getBalance(), 0.001);
    }

    @Then("ikinci hesabın bakiyesi değişmemeli")
    public void ikinciHesabinBakiyesiDegismemeli() {
        assertEquals(baglam.getOncekiIkinciBakiye(), guncel(baglam.ikinciHesapNo()).getBalance(), 0.001);
    }

    @Then("hesabın durumu {word} olmalı")
    public void hesabinDurumuOlmali(String durum) {
        assertEquals(durum, guncel(baglam.hesapNo()).getStatus().name());
    }

    @Then("hesabın işlem geçmişinde {word} türünde {word} durumunda bir kayıt olmalı")
    public void islemGecmisindeKayitOlmali(String tur, String durum) {
        TransactionType beklenenTur = TransactionType.valueOf(tur);
        TransactionStatus beklenenDurum = TransactionStatus.valueOf(durum);
        boolean varMi = accountService.getTransactionHistory(baglam.hesapNo()).stream()
                .anyMatch(t -> t.getType() == beklenenTur && t.getStatus() == beklenenDurum);
        assertTrue(varMi, "İşlem geçmişinde " + tur + " / " + durum + " kaydı bulunamadı");
    }

    @Then("hesabın işlem geçmişi boş olmalı")
    public void islemGecmisiBosOlmali() {
        assertTrue(accountService.getTransactionHistory(baglam.hesapNo()).isEmpty(),
                "İşlem geçmişinin boş olması bekleniyordu");
    }

    private Account guncel(String hesapNo) {
        return accountService.getAccount(hesapNo);
    }
}
