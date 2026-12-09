# Kurallar: GEREKSINIMLER.md 5.8 (R-8.1 – R-8.5); örnekler belgedeki faiz tablosundan alınmıştır
# Adım tanımları: FaizAdimlari.java, HesapDurumuAdimlari.java, OrtakAdimlar.java

Feature: Aylık Faiz Uygulama
  Banka aktif hesaplara her ay faiz uygular.
  Aylık faiz = bakiye x yıllık oran / 12 (STANDARD %3, PREMIUM %5), kuruşa yuvarlanır (yarım yukarı).

  Scenario Outline: Aktif hesaba aylık faiz eklenir
    Given <tür> türünde aktif bir hesap var ve bakiyesi <bakiye> TL
    When hesaba aylık faiz uygulanır
    Then işlem başarılı olmalı
    And hesabın bakiyesi <yeni bakiye> TL olmalı

    Examples: Faiz tam TL çıkan örnekler
      | tür      | bakiye | yeni bakiye |
      | STANDARD | 12000  | 12030       |
      | PREMIUM  | 2400   | 2410        |
      | STANDARD | 0      | 0           |

    @hata
    Examples: Faiz kuruşlu çıkan örnekler, kuruşa yuvarlanmalı (R-8.3). Rapor: H-06
      | tür      | bakiye  | yeni bakiye |
      | STANDARD | 1000    | 1002.50     |
      | PREMIUM  | 1000    | 1004.17     |
      | PREMIUM  | 2500.50 | 2510.92     |

  Scenario: Faiz uygulandığında işlem geçmişine faiz kaydı düşer
    Given STANDARD türünde aktif bir hesap var ve bakiyesi 12000 TL
    When hesaba aylık faiz uygulanır
    Then işlem başarılı olmalı
    And hesabın işlem geçmişinde INTEREST türünde SUCCESS durumunda bir kayıt olmalı
    And faiz kaydının tutarı 30 TL olmalı

  Scenario Outline: Aktif olmayan hesaba faiz uygulanmaz
    Given STANDARD türünde aktif bir hesap var ve bakiyesi <bakiye> TL
    And hesap <durum> durumuna getirilmiş
    When hesaba aylık faiz uygulanmaya çalışılır
    Then işlem "hesap durumu uygun değil" nedeniyle reddedilmeli
    And hesabın bakiyesi değişmemeli

    Examples:
      | durum  | bakiye |
      | FROZEN | 1000   |
      | CLOSED | 0      |
