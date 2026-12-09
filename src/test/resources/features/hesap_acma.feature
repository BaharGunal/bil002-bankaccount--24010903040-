# Kurallar: GEREKSINIMLER.md 5.1 (R-1.1 – R-1.7)
# Adım tanımları: HesapAcmaAdimlari.java, OrtakAdimlar.java

Feature: Hesap Açma
  Bir müşteri bankada STANDARD veya PREMIUM türünde yeni bir hesap açmak istiyor.
  Hesap aktif olarak açılmalı, geçersiz bilgilerle açılış reddedilmelidir.

  Scenario Outline: Geçerli bilgilerle hesap açılır
    When "<isim>" adına <tür> türünde <bakiye> TL başlangıç bakiyesiyle hesap açılır
    Then hesabın sahibi "<isim>" ve türü <tür> olmalı
    And hesabın bakiyesi <bakiye> TL olmalı
    And hesabın durumu ACTIVE olmalı
    And hesap numarası 10 haneli olmalı ve 0 ile başlamamalı
    And hesabın işlem geçmişi boş olmalı

    Examples:
      | isim         | tür      | bakiye  |
      | Ayşe Yılmaz  | STANDARD | 1000    |
      | Mehmet Kaya  | PREMIUM  | 2500.50 |
      | Zeynep Demir | STANDARD | 0       |

  Scenario: Başlangıç bakiyesi belirtilmezse bakiye sıfır olur
    When "Ayşe Yılmaz" adına STANDARD türünde başlangıç bakiyesi belirtilmeden hesap açılır
    Then hesabın bakiyesi 0 TL olmalı
    And hesabın durumu ACTIVE olmalı

  Scenario Outline: Geçersiz bilgilerle hesap açılışı reddedilir
    When "<isim>" adına <tür> türünde 100 TL başlangıç bakiyesiyle hesap açılmaya çalışılır
    Then işlem "geçersiz girdi" nedeniyle reddedilmeli

    Examples:
      | isim        | tür      |
      |             | STANDARD |
      |             | PREMIUM  |
      | Ayşe Yılmaz | standard |
      | Ayşe Yılmaz | GOLD     |

  Scenario: Yalnızca boşluklardan oluşan isimle hesap açılışı reddedilir
    When "   " adına STANDARD türünde 100 TL başlangıç bakiyesiyle hesap açılmaya çalışılır
    Then işlem "geçersiz girdi" nedeniyle reddedilmeli

  @hata
  Scenario: Negatif başlangıç bakiyesiyle hesap açılışı reddedilmeli
    # R-1.4: negatif başlangıç bakiyesi reddedilir (400). Rapor: H-12
    When "Ayşe Yılmaz" adına STANDARD türünde -100 TL başlangıç bakiyesiyle hesap açılmaya çalışılır
    Then işlem "geçersiz girdi" nedeniyle reddedilmeli

  Scenario: Arka arkaya açılan iki hesap farklı numara alır
    Given STANDARD türünde aktif bir hesap var ve bakiyesi 100 TL
    And PREMIUM türünde ikinci bir aktif hesap var ve bakiyesi 100 TL
    Then iki hesabın numaraları farklı olmalı
