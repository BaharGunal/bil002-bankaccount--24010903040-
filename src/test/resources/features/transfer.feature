# Kurallar: GEREKSINIMLER.md 5.4 (R-4.1 – R-4.8), G-4, G-5
# Adım tanımları: TransferAdimlari.java, OrtakAdimlar.java, ParaCekmeAdimlari.java

Feature: Hesaplar Arası Transfer
  Bir müşteri kendi hesabından başka bir hesaba para göndermek istiyor.
  Transfer ya tamamen gerçekleşmeli ya da hiç gerçekleşmemelidir.

  Background:
    Given STANDARD türünde aktif bir hesap var ve bakiyesi 20000 TL
    And STANDARD türünde ikinci bir aktif hesap var ve bakiyesi 500 TL

  Scenario: İki aktif hesap arasında transfer yapılır
    When hesaptan ikinci hesaba 300 TL transfer edilir
    Then işlem başarılı olmalı
    And hesabın bakiyesi 19700 TL olmalı
    And ikinci hesabın bakiyesi 800 TL olmalı
    And hesabın işlem geçmişinde TRANSFER türünde SUCCESS durumunda bir kayıt olmalı
    And ikinci hesabın işlem geçmişinde TRANSFER türünde SUCCESS durumunda bir kayıt olmalı

  Scenario: Bakiyenin tamamı transfer edilebilir
    When hesaptan ikinci hesaba 20000 TL transfer edilir
    Then işlem başarılı olmalı
    And hesabın bakiyesi 0 TL olmalı
    And ikinci hesabın bakiyesi 20500 TL olmalı

  Scenario: Bakiyeden fazla tutar transfer edilemez
    When hesaptan ikinci hesaba 20000.01 TL transfer edilmeye çalışılır
    Then işlem "yetersiz bakiye" nedeniyle reddedilmeli
    And hesabın bakiyesi değişmemeli
    And ikinci hesabın bakiyesi değişmemeli

  Scenario Outline: Sıfır veya negatif tutar transfer edilemez
    When hesaptan ikinci hesaba <tutar> TL transfer edilmeye çalışılır
    Then işlem "geçersiz girdi" nedeniyle reddedilmeli
    And hesabın bakiyesi değişmemeli
    And ikinci hesabın bakiyesi değişmemeli

    Examples:
      | tutar |
      | 0     |
      | -100  |

  Scenario: Dondurulmuş hesaptan transfer yapılamaz
    Given hesap dondurulmuş
    When hesaptan ikinci hesaba 300 TL transfer edilmeye çalışılır
    Then işlem "hesap durumu uygun değil" nedeniyle reddedilmeli
    And hesabın bakiyesi değişmemeli
    And ikinci hesabın bakiyesi değişmemeli

  @hata
  Scenario: Dondurulmuş hesaba transfer yapılamamalı
    # R-4.3 ve §4.3: hedef hesap da ACTIVE olmalıdır (409). Rapor: H-03
    Given ikinci hesap dondurulmuş
    When hesaptan ikinci hesaba 300 TL transfer edilmeye çalışılır
    Then işlem "hesap durumu uygun değil" nedeniyle reddedilmeli
    And hesabın bakiyesi değişmemeli
    And ikinci hesabın bakiyesi değişmemeli

  @hata
  Scenario: Bir hesaptan aynı hesaba transfer yapılamamalı
    # R-4.4: fromAccount == toAccount reddedilir (400). Rapor: H-04
    When hesaptan yine kendisine 300 TL transfer edilmeye çalışılır
    Then işlem "geçersiz girdi" nedeniyle reddedilmeli
    And hesabın bakiyesi değişmemeli

  Scenario: Var olmayan bir hesaba transfer yapılamaz
    When hesaptan var olmayan bir hesaba 300 TL transfer edilmeye çalışılır
    Then işlem "hesap bulunamadı" nedeniyle reddedilmeli
    And hesabın bakiyesi değişmemeli

  Scenario: Transfer günlük para çekme limitine sayılmaz
    # R-4.8: 6.000 TL transferden sonra aynı gün STANDARD limitin tamamı (5.000 TL) hâlâ çekilebilir
    Given hesaptan ikinci hesaba 6000 TL transfer edilmiş
    When hesaptan 5000 TL çekilir
    Then işlem başarılı olmalı
    And hesabın bakiyesi 9000 TL olmalı
