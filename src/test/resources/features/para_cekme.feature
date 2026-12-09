# Kurallar: GEREKSINIMLER.md 5.3 (R-3.1 – R-3.8) ve Bölüm 3 (günlük çekim limiti)
# Adım tanımları: ParaCekmeAdimlari.java, OrtakAdimlar.java

Feature: Para Çekme
  Bir müşteri hesabından para çekmek istiyor.
  Çekim; tutar, bakiye, hesap durumu ve günlük çekim limiti kurallarına uymalıdır.

  Scenario: Bakiye yeterliyse para çekilir
    Given STANDARD türünde aktif bir hesap var ve bakiyesi 1000 TL
    When hesaptan 300 TL çekilir
    Then işlem başarılı olmalı
    And hesabın bakiyesi 700 TL olmalı
    And hesabın işlem geçmişinde WITHDRAWAL türünde SUCCESS durumunda bir kayıt olmalı

  @hata
  Scenario: Bakiyenin tamamı çekilebilmeli
    # R-3.4: bakiyenin tamamı çekilebilir, çekim sonrası bakiye 0 olabilir. Rapor: H-02
    Given STANDARD türünde aktif bir hesap var ve bakiyesi 1000 TL
    When hesaptan 1000 TL çekilir
    Then işlem başarılı olmalı
    And hesabın bakiyesi 0 TL olmalı

  Scenario: Bakiyeden fazla para çekilemez
    Given STANDARD türünde aktif bir hesap var ve bakiyesi 1000 TL
    When hesaptan 1500 TL çekilmeye çalışılır
    Then işlem "yetersiz bakiye" nedeniyle reddedilmeli
    And hesabın bakiyesi değişmemeli

  Scenario Outline: Sıfır veya negatif tutar çekilemez
    Given STANDARD türünde aktif bir hesap var ve bakiyesi 1000 TL
    When hesaptan <tutar> TL çekilmeye çalışılır
    Then işlem "geçersiz girdi" nedeniyle reddedilmeli
    And hesabın bakiyesi değişmemeli

    Examples:
      | tutar |
      | 0     |
      | -50   |

  Scenario Outline: Günlük limit dolana kadar para çekilebilir
    Given <tür> türünde aktif bir hesap var ve bakiyesi 30000 TL
    And bugün hesaptan <önceki> TL çekilmiş
    When hesaptan <tutar> TL çekilir
    Then işlem başarılı olmalı

    Examples: Limitin altında ve STANDARD tam sınır (5.000 dahil)
      | tür      | önceki | tutar |
      | STANDARD | 1000   | 2000  |
      | STANDARD | 3000   | 2000  |
      | PREMIUM  | 10000  | 5000  |

    @hata
    Examples: PREMIUM tam sınır (20.000 dahil). Rapor: H-05
      | tür     | önceki | tutar |
      | PREMIUM | 15000  | 5000  |

  Scenario Outline: Günlük limiti aşan çekim reddedilir
    Given <tür> türünde aktif bir hesap var ve bakiyesi 30000 TL
    And bugün hesaptan <önceki> TL çekilmiş
    When hesaptan <tutar> TL çekilmeye çalışılır
    Then işlem "limit aşımı" nedeniyle reddedilmeli
    And hesabın bakiyesi değişmemeli

    Examples:
      | tür      | önceki | tutar   |
      | STANDARD | 3000   | 2000.01 |
      | PREMIUM  | 15000  | 5000.01 |

  @hata
  Scenario: Önceki günün çekimleri günlük limite sayılmamalı
    # Bölüm 3 ve G-6: yalnızca bugünün çekimleri toplanır, her gün limit sıfırlanır. Rapor: H-11
    Given STANDARD türünde aktif bir hesap var ve bakiyesi 10000 TL
    And dün hesaptan 5000 TL çekilmiş
    When hesaptan 1000 TL çekilir
    Then işlem başarılı olmalı
    And hesabın bakiyesi 9000 TL olmalı

  @hata
  Scenario: Dondurulmuş hesaptan para çekilemez
    # R-3.3 ve §4.3: FROZEN hesaptan çekim reddedilir (409). Rapor: H-10
    Given STANDARD türünde aktif bir hesap var ve bakiyesi 1000 TL
    And hesap dondurulmuş
    When hesaptan 100 TL çekilmeye çalışılır
    Then işlem "hesap durumu uygun değil" nedeniyle reddedilmeli
    And hesabın bakiyesi değişmemeli
