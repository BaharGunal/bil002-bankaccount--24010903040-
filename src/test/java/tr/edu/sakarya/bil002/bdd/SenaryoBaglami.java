package tr.edu.sakarya.bil002.bdd;

import io.cucumber.spring.ScenarioScope;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import tr.edu.sakarya.bil002.model.Account;
import tr.edu.sakarya.bil002.service.AccountService;

/**
 * Bir senaryonun adımları arasında paylaşılan durum: üzerinde çalışılan hesaplar, yakalanan hata
 * ve işlemden önceki bakiyeler. @ScenarioScope sayesinde her senaryo için yeni bir örnek oluşur,
 * senaryolar birbirini etkilemez. Farklı adım sınıfları bu nesneyi @Autowired ile paylaşır.
 */
@Component
@ScenarioScope
public class SenaryoBaglami {

    @Autowired
    private AccountService accountService;

    private Account hesap;
    private Account ikinciHesap;
    private RuntimeException hata;
    private Double oncekiBakiye;
    private Double oncekiIkinciBakiye;

    /**
     * Reddedilmesi beklenebilecek bir işlemi dener: önce mevcut bakiyeleri saklar,
     * işlem bir istisna atarsa onu yakalayıp saklar (senaryo burada durmaz).
     */
    public void dene(Runnable islem) {
        oncekiBakiye = guncelBakiye(hesap);
        oncekiIkinciBakiye = guncelBakiye(ikinciHesap);
        hata = null;
        try {
            islem.run();
        } catch (RuntimeException e) {
            hata = e;
        }
    }

    private Double guncelBakiye(Account a) {
        return a == null ? null : accountService.getAccount(a.getAccountNumber()).getBalance();
    }

    public Account getHesap() {
        return hesap;
    }

    public void setHesap(Account hesap) {
        this.hesap = hesap;
    }

    public String hesapNo() {
        return hesap.getAccountNumber();
    }

    public Account getIkinciHesap() {
        return ikinciHesap;
    }

    public void setIkinciHesap(Account ikinciHesap) {
        this.ikinciHesap = ikinciHesap;
    }

    public String ikinciHesapNo() {
        return ikinciHesap.getAccountNumber();
    }

    public RuntimeException getHata() {
        return hata;
    }

    public Double getOncekiBakiye() {
        return oncekiBakiye;
    }

    public Double getOncekiIkinciBakiye() {
        return oncekiIkinciBakiye;
    }
}
