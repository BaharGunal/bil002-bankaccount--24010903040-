# Kurallar: GEREKSINIMLER.md 4.1 – 4.2 (durum geçiş tablosu), R-5.x, R-6.x, R-7.x
# Adım tanımları: HesapDurumuAdimlari.java, OrtakAdimlar.java

Feature: Hesap Durumu Yönetimi
  Banka bir hesabı dondurabilir, dondurmayı kaldırabilir veya kapatabilir.
  Her geçiş yalnızca izin verilen durumlardan yapılabilir; CLOSED son durumdur.
  Dondurma ve çözme bakiyeyi değiştirmez; bakiyesi olan hesap kapatılamaz.

  Scenario Outline: İzin verilen durum geçişleri yapılır
    Given STANDARD türünde aktif bir hesap var ve bakiyesi <bakiye> TL
    And hesap <mevcut> durumuna getirilmiş
    When hesaba "<işlem>" işlemi uygulanır
    Then işlem başarılı olmalı
    And hesabın durumu <yeni> olmalı
    And hesabın bakiyesi <bakiye> TL olmalı

    Examples:
      | mevcut | işlem               | bakiye | yeni   |
      | ACTIVE | dondurma            | 500    | FROZEN |
      | FROZEN | dondurmayı kaldırma | 500    | ACTIVE |
      | ACTIVE | kapatma             | 0      | CLOSED |
      | FROZEN | kapatma             | 0      | CLOSED |

  Scenario Outline: İzin verilmeyen durum geçişleri reddedilir
    Given STANDARD türünde aktif bir hesap var ve bakiyesi <bakiye> TL
    And hesap <mevcut> durumuna getirilmiş
    When hesaba "<işlem>" işlemi uygulanmaya çalışılır
    Then işlem "hesap durumu uygun değil" nedeniyle reddedilmeli
    And hesabın durumu <mevcut> olmalı
    And hesabın bakiyesi değişmemeli

    Examples: Geçersiz geçişler
      | mevcut | işlem               | bakiye |
      | ACTIVE | dondurmayı kaldırma | 500    |
      | CLOSED | dondurma            | 0      |
      | CLOSED | dondurmayı kaldırma | 0      |
      | CLOSED | kapatma             | 0      |

    @hata
    Examples: Bakiyesi olan hesap kapatılamaz (R-7.2). Rapor: H-07
      | mevcut | işlem   | bakiye |
      | ACTIVE | kapatma | 500    |
      | FROZEN | kapatma | 500    |
      | ACTIVE | kapatma | 0.01   |

    @hata
    Examples: Zaten dondurulmuş hesap tekrar dondurulamaz (R-5.1). Rapor: H-08
      | mevcut | işlem    | bakiye |
      | FROZEN | dondurma | 500    |
