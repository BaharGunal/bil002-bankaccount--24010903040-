# Performans Testi Sonuç Özeti

- **Plan:** `performans/bankaccount-yuk-testi.jmx` (JMeter 5.6.3)
- **Hedef:** yerel uygulama, `http://localhost:8080` (H2 bellek içi veritabanı). Canlı sunucu ortak kullanıldığı için yük testi yerelde yapıldı.
- **Tarih:** 10.12.2026
- **Komut:**

```bash
jmeter -n -t performans/bankaccount-yuk-testi.jmx -l performans/sonuclar/sonuclar.csv -e -o performans/sonuclar/html
```

- **Ham sonuçlar:** `sonuclar.csv`
- **HTML rapor:** `html/index.html`
- **İstatistikler:** `html/statistics.json`
- **Ekran görüntüleri:** `jmeter-istatistik.png` (Statistics tablosu), `jmeter-hatalar.png` (Errors tablosu)

## Senaryolar

| Senaryo | Kullanıcı | Süre / tekrar | Düşünme süresi | Akış |
|---------|-----------|---------------|----------------|------|
| 1 - Para yatırma + bakiye sorgulama | 50 (ramp-up 10 sn) | 60 sn | 300–700 ms | Her kullanıcı kendi hesabını bir kez açar, sonra döngüde 100 TL yatırır ve bakiyesini sorgular |
| 2 - Eşzamanlı transfer | 20 (aynı anda) | 25 tekrar | yok | Aynı iki hesap (A, B; 100.000'er TL) arasında A→B ve B→A yönünde 10 TL |

Gruplar sırayla çalışır. tearDown grubu iki kontrol yapar:
- A + B toplamı 200.000 TL olmalıdır.
- A'nın bakiyesi işlem geçmişindeki başarılı transferlerle uyuşmalıdır.

## Sonuçlar (koşu 1)

| Senaryo / İstek | Adet | Ort. (ms) | Medyan (ms) | 90p (ms) | 95p (ms) | Maks (ms) | İstek/sn | Hata % |
|-----------------|-----:|----------:|------------:|---------:|---------:|----------:|---------:|-------:|
| S1 - Hesap aç | 50 | 3,0 | 3 | 4 | 4 | 5 | 5,0 | 0,00 |
| S1 - Para yatır (100 TL) | 2.728 | 1,2 | 1 | 2 | 3 | 9 | 46,3 | 0,00 |
| S1 - Bakiye sorgula | 2.704 | 0,8 | 1 | 1 | 2 | 37 | 46,2 | 0,00 |
| S2 - Transfer A → B | 500 | 14,9 | 10 | 31 | 44 | 128 | 601,7 | **24,20** |
| S2 - Transfer B → A | 500 | 14,5 | 12 | 27 | 35 | 113 | 606,1 | **27,20** |
| **Toplam** (setUp/tearDown dahil) | 6.487 | 3,1 | 1 | 7 | 17 | 128 | 105,4 | 3,99 |

### Senaryo 1

50 eşzamanlı kullanıcıda hata yok. Yanıt süreleri çok düşük: para yatırmada ortalama 1,2 ms, 90p 2 ms. İstek hızı düşünme süresiyle sınırlı, toplam yaklaşık 90–100 istek/sn (yatırma 46,3 + sorgulama 46,2). Bu yükte darboğaz gözlenmedi. Not: veritabanı bellek içi H2, istemci ile sunucu aynı makinede; gerçek bir ağ ve veritabanında süreler daha yüksek olur.

### Senaryo 2

1.000 transferin 257'si (%25,7) **HTTP 500** ile sonuçlandı. Uygulama logu:

```
CannotAcquireLockException: Deadlock detected. The current transaction was rolled back. Details: "ACCOUNTS"
```

Başarılı transferler: 379 adet A→B, 364 adet B→A. Bu sayılar işlem geçmişiyle tutarlı.

## Bakiye tutarlılığı (3 koşu)

| Koşu | A | B | A + B | A (geçmişe göre beklenen) | Fark |
|------|---|---|-------|---------------------------|------|
| 1 (kayıtlı sonuç) | 100.070,00 | 100.000,00 | **200.070,00** | 99.850,00 | +220,00 |
| 2 | 100.170,00 | 100.010,00 | **200.180,00** | 100.580,00 | −410,00 |
| 3 | 99.910,00 | 100.090,00 | 200.000,00 | 100.240,00 | **−330,00** |

Toplam beklenen değer 200.000,00 TL. Koşu 2 ve 3'te Senaryo 1 kısaltıldı (1 kullanıcı, 1 sn); Senaryo 2 aynı.

Üç koşunun üçünde de bakiyeler işlem geçmişiyle uyuşmuyor. Koşu 1 ve 2'de sistem **yoktan para yarattı** (70 TL ve 180 TL). Koşu 3'te toplam tesadüfen doğru çıktı, fakat hesap bazında 330 TL fark var; bu fark yalnızca ikinci kontrolle yakalandı.

## Bulunan hatalar

| ID | Hata | Kök neden (kod incelemesi) | Önem |
|----|------|---------------------------|------|
| H-14 | Eşzamanlı transferlerde **kayıp güncelleme**: bakiyeler işlem geçmişiyle uyuşmuyor, toplam para değişiyor (G-4, transfer bütünlüğü) | `Account`'ta `@Version` veya kilit yok. Bakiye oku-hesapla-yaz şeklinde, kilitsiz güncelleniyor. Aynı anda okuyan iki işlemden ikincisi birincinin yazdığını eziyor | Kritik |
| H-15 | Ters yönlü eşzamanlı transferlerde **deadlock → HTTP 500** (%25,7) | A→B işlemi önce A'yı, B→A işlemi önce B'yi kilitliyor (kilit sırası tutarsız). Deadlock'a karşı yeniden deneme ya da anlamlı hata kodu yok; §7'ye göre 500 yalnızca beklenmeyen hatalar için | Yüksek |
