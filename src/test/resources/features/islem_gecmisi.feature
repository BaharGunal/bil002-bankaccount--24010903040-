# Kurallar: GEREKSINIMLER.md 5.9 (R-9.1 – R-9.4) ve Bölüm 6 (işlem kaydı ne zaman oluşturulur)
# Adım tanımları: IslemGecmisiAdimlari.java, ParaCekmeAdimlari.java, HesapDurumuAdimlari.java, OrtakAdimlar.java

Feature: İşlem Geçmişi
  Müşteri hesabında yapılan tüm işlemleri en yeniden en eskiye sıralı olarak görmek istiyor.
  Başarılı ve reddedilen para hareketleri kayda geçmeli; hesap açma ve durum değişiklikleri kayıt oluşturmamalıdır.

  Scenario: İşlemler en yeniden en eskiye sıralanır
    Given STANDARD türünde aktif bir hesap var ve bakiyesi 1000 TL
    And hesaba 500 TL yatırılmış
    And bugün hesaptan 200 TL çekilmiş
    When hesabın işlem geçmişi sorgulanır
    Then işlem başarılı olmalı
    And işlem geçmişinde 2 kayıt olmalı
    And işlem geçmişindeki kayıtlar en yeniden en eskiye "WITHDRAWAL, DEPOSIT" sırasında olmalı

  Scenario: Hesap açma ve durum değişiklikleri işlem kaydı oluşturmaz
    Given STANDARD türünde aktif bir hesap var ve bakiyesi 1000 TL
    And hesap FROZEN durumuna getirilmiş
    When hesabın işlem geçmişi sorgulanır
    Then işlem başarılı olmalı
    And işlem geçmişinde 0 kayıt olmalı

  Scenario Outline: Hesabın durumu işlem geçmişinin sorgulanmasını engellemez
    # Kapatmak için bakiye 0 olmalı (R-7.2). Bakiye çekimle değil transferle sıfırlanır,
    # böylece hazırlık adımı H-02 (tam bakiye çekilemiyor) hatasına takılmaz.
    Given STANDARD türünde aktif bir hesap var ve bakiyesi 0 TL
    And STANDARD türünde ikinci bir aktif hesap var ve bakiyesi 0 TL
    And hesaba 300 TL yatırılmış
    And hesaptan ikinci hesaba 300 TL transfer edilmiş
    And hesap <durum> durumuna getirilmiş
    When hesabın işlem geçmişi sorgulanır
    Then işlem başarılı olmalı
    And işlem geçmişinde 2 kayıt olmalı

    Examples:
      | durum  |
      | FROZEN |
      | CLOSED |

  Scenario: Var olmayan hesabın işlem geçmişi sorgulanamaz
    When var olmayan bir hesabın işlem geçmişi sorgulanmaya çalışılır
    Then işlem "hesap bulunamadı" nedeniyle reddedilmeli

  @hata
  Scenario: Reddedilen para çekme denemesi FAILED olarak kayda geçmeli
    # R-3.8 ve Bölüm 6: reddedilen çekim denemesi WITHDRAWAL / FAILED kaydı oluşturur. Rapor: H-09
    Given STANDARD türünde aktif bir hesap var ve bakiyesi 1000 TL
    When hesaptan 1500 TL çekilmeye çalışılır
    Then işlem "yetersiz bakiye" nedeniyle reddedilmeli
    And hesabın işlem geçmişinde WITHDRAWAL türünde FAILED durumunda bir kayıt olmalı

  @hata
  Scenario: Reddedilen para yatırma denemesi FAILED olarak kayda geçmeli
    # R-2.7 ve Bölüm 6: reddedilen yatırma denemesi DEPOSIT / FAILED kaydı oluşturur. Rapor: H-09
    Given STANDARD türünde aktif bir hesap var ve bakiyesi 1000 TL
    When hesaba 10000.01 TL yatırılması denenir
    Then işlem "limit aşımı" nedeniyle reddedilmeli
    And hesabın işlem geçmişinde DEPOSIT türünde FAILED durumunda bir kayıt olmalı
