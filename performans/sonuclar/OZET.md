# BankAccount performans testi sonuçları

10 Aralık 2026 · Apache JMeter 5.6.3 · [Üç senaryolu test planı](../bankaccount-yuk-testi.jmx) · [Kısım 1 raporu](../../docs/RAPOR.md)

## Aynı planla canlı ve yerel ölçüm

Her iki ölçümde de S1 için 50 kullanıcı 60 saniye boyunca ayrı hesaplarda para yatırıp bakiye sorguladı. S2’de 20 kullanıcı, 25 tekrar boyunca A ve B arasında iki yönde 10 TL transfer yaptı. S3’te 50 kullanıcı C hesabına 20’şer kez 10 TL yatırdı. Hazırlık ve son kontroller toplam örnek sayısına dahildir.

| Ölçüm | Canlı servis | Yerel karşılaştırma |
|---|---:|---:|
| Başlangıç saati (Türkiye) | 16.28 | 16.45 |
| Örnek sayısı | 6.464 | 7.401 |
| Ortalama süre | 119,17 ms | 2,92 ms |
| 90. yüzdelik | 138 ms | 5 ms |
| İstek/sn | 88,20 | 119,09 |
| Başarısız örnek | 26 (%0,40) | 169 (%2,28) |
| S2 · A → B için HTTP 500 | 9 / 500 | 79 / 500 |
| S2 · B → A için HTTP 500 | 13 / 500 | 86 / 500 |
| S2 · A + B (beklenen 200.000 TL) | 200.210 TL | 200.050 TL |
| S2 · A için geçmişe göre beklenen / ölçülen | 99.960 / 100.130 TL | 99.930 / 99.960 TL |
| S3 · Başarılı yatırma / geçmiş kaydı | 1.000 / 1.000 | 1.000 / 1.000 |
| S3 · C (beklenen 11.000 TL) | 7.500 TL | 2.750 TL |
| Başarısız tutarlılık kontrolü | 4 / 4 | 4 / 4 |

**H-14 · Bakiye tutarsızlığı.** A ve B toplamı ile A’nın geçmişi ayrı ayrı karşılaştırıldı (G-5 ve R-4.6). C hesabında 1.000 TL başlangıca 10.000 TL eklenmesi bekleniyordu (R-2.5). C’nin bakiyesi canlıda 3.500 TL, yerelde 8.250 TL eksikti. İki ortamda da tüm yatırmalar HTTP 200 döndürdü. Son kontrol istekleri bu sapmayı ortaya çıkardı.

**H-15 · Transferlerde HTTP 500.** Canlıda 22, yerel karşılaştırmada 165 transfer başarısız oldu. Her iki koşuda da bunlara dört başarısız tutarlılık kontrolü eklendi. Yerel uygulama kaydında kilitlenme görüldü. Canlıdaki neden sunucu kaydı olmadan doğrulanamaz.

| Ortam | Ham ölçümler | JMeter raporu | İstatistikler |
|---|---|---|---|
| Canlı servis | [CSV](canli/sonuclar.csv) | [HTML](canli/html/index.html) · [Görsel](canli/jmeter-canli-istatistik.png) | [JSON](canli/html/statistics.json) |
| Yerel karşılaştırma | [CSV](yerel-karsilastirma/sonuclar.csv) | [HTML](yerel-karsilastirma/html/index.html) | [JSON](yerel-karsilastirma/html/statistics.json) |

Grafikleri görmek için ilgili HTML raporunun klasörünü tüm içeriğiyle indirip `index.html` dosyasını tarayıcıda açın. CSV dosyalarındaki son beş satırda yer alan `failureMessage` alanları, dört tutarlılık kontrolünün beklenen ve gerçekleşen değerlerini içerir. Canlı CSV’de kişisel erişim anahtarı maskelenmiştir.

## İlk yerel ölçüm ve önceki koşular

İlk JMeter planı yalnızca S1 ve S2’yi içeriyordu. [İlk plan](https://github.com/BaharGunal/bil002-bankaccount--24010903040-/blob/4baf55a/performans/bankaccount-yuk-testi.jmx) ile alınan 6.487 örneğin 259’u başarısız oldu. Bu sonuçlar yukarıdaki üç senaryolu karşılaştırmadan ayrıdır.

[İlk CSV](sonuclar.csv) · [HTML](html/index.html) · [İstatistikler](html/statistics.json) · [İlk plan görseli](jmeter-test-plani.png) · [Ölçüm](jmeter-istatistik.png) · [Hatalar](jmeter-hatalar.png)

### İlk planın senaryoları

| Senaryo | Kullanıcı | Süre / tekrar | Düşünme süresi | Akış |
|---------|-----------|---------------|----------------|------|
| 1 - Para yatırma + bakiye sorgulama | 50 (ramp-up 10 sn) | 60 sn | 300–700 ms | Her kullanıcı kendi hesabını bir kez açar, sonra döngüde 100 TL yatırır ve bakiyesini sorgular |
| 2 - Eşzamanlı transfer | 20 (aynı anda) | 25 tekrar | yok | Aynı iki hesap (A, B; 100.000'er TL) arasında A→B ve B→A yönünde 10 TL |

Gruplar sırayla çalışır. tearDown grubu iki kontrol yapar:
- A + B toplamı 200.000 TL olmalıdır.
- A'nın bakiyesi işlem geçmişindeki başarılı transferlerle uyuşmalıdır.

### İlk yerel ölçüm (koşu 1)

| Senaryo / İstek | Adet | Ort. (ms) | Medyan (ms) | 90p (ms) | 95p (ms) | Maks (ms) | İstek/sn | Hata % |
|-----------------|-----:|----------:|------------:|---------:|---------:|----------:|---------:|-------:|
| S1 - Hesap aç | 50 | 3,0 | 3 | 4 | 4 | 5 | 5,0 | 0,00 |
| S1 - Para yatır (100 TL) | 2.728 | 1,2 | 1 | 2 | 3 | 9 | 46,3 | 0,00 |
| S1 - Bakiye sorgula | 2.704 | 0,8 | 1 | 1 | 2 | 37 | 46,2 | 0,00 |
| S2 - Transfer A → B | 500 | 14,9 | 10 | 31 | 44 | 128 | 601,7 | **24,20** |
| S2 - Transfer B → A | 500 | 14,5 | 12 | 27 | 35 | 113 | 606,1 | **27,20** |
| **Toplam** (setUp/tearDown dahil) | 6.487 | 3,1 | 1 | 7 | 17 | 128 | 105,4 | 3,99 |

### Senaryo 1

50 kullanıcıyla yapılan S1 koşusunda hata gözlenmedi. Para yatırmada ortalama süre 1,2 ms, p90 ise 2 ms olarak ölçüldü. İstemci ve H2 bellek içi veritabanı aynı bilgisayarda çalıştı.

### Senaryo 2

1.000 transferin 257'si (%25,7) **HTTP 500** ile sonuçlandı. Yerel uygulamanın kaydında şu satır yer aldı.

```
CannotAcquireLockException: Deadlock detected. The current transaction was rolled back. Details: "ACCOUNTS"
```

A’dan B’ye 379, B’den A’ya 364 transfer başarılı oldu. Bu sayılar işlem geçmişiyle tutarlı.

### İlk üç yerel koşuda bakiye tutarlılığı

| Koşu | A | B | A + B | A (geçmişe göre beklenen) | Fark |
|------|---|---|-------|---------------------------|------|
| 1 (kayıtlı sonuç) | 100.070,00 | 100.000,00 | **200.070,00** | 99.850,00 | +220,00 |
| 2 | 100.170,00 | 100.010,00 | **200.180,00** | 100.580,00 | −410,00 |
| 3 | 99.910,00 | 100.090,00 | 200.000,00 | 100.240,00 | **−330,00** |

Toplam beklenen değer 200.000,00 TL. Koşu 2 ve 3'te Senaryo 1 kısaltıldı (1 kullanıcı, 1 sn); Senaryo 2 aynı.

A’nın bakiyesi üç koşuda da geçmişten hesaplanan tutardan farklıydı. Toplam ilk iki koşuda 70 TL ve 180 TL arttı. Üçüncü koşuda toplam korunmasına rağmen A hesabında 330 TL eksik vardı.
