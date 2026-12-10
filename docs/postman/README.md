# Postman Koleksiyonu

- `bankaccount.postman_collection.json` — 67 istek, 7 klasör (API-01 … API-45 + bilinen hatalar)
- `yerel.postman_environment.json` — yerel ortam (`baseUrl = http://localhost:8080`)

Hesap numaraları ilk isteklerde `pm.environment.set(...)` ile ortam değişkenlerine
(`hesapNo`, `aliciNo`, `kapanacakNo`, `premiumNo` …) kaydedilir ve sonraki isteklerin
adresinde `{{hesapNo}}` biçiminde kullanılır. Klasörler sırayla çalıştırılmalıdır.

| Klasör | Beklenen sonuç |
|--------|----------------|
| 1 – 5 | Tümü yeşil |
| 6 - TDD Hesap Yükseltme | Yeşil; **yalnız yerel** (canlı serviste `/upgrade` yoktur) |
| 7 - Bilinen Hatalar | `[HATA H-xx]` istekleri **kırmızı** (JUnit `@Tag("hata")` karşılığı); hazırlık istekleri yeşil |

## Çalıştırma

Uygulamayı başlatın (`mvn spring-boot:run`), ardından Postman'de iki dosyayı **Import** edip
"BIL002 Yerel" ortamını seçin ve **Run collection** deyin. Komut satırından:

```bash
cd docs/postman
# Yeşil kısım (1-6)
npx newman run bankaccount.postman_collection.json -e yerel.postman_environment.json \
  --folder "1 - Hesaplar" --folder "2 - Para Yatırma ve Çekme" --folder "3 - Faiz ve İşlem Geçmişi" \
  --folder "4 - Transfer" --folder "5 - Durum Geçişleri" --folder "6 - TDD Hesap Yükseltme (yalnız yerel)"
# Bilinen hatalar (kırmızı beklenir)
npx newman run bankaccount.postman_collection.json -e yerel.postman_environment.json \
  --folder "7 - Bilinen Hatalar (beklenen kırmızı)"
```

Canlı servis için `baseUrl` değeri canlı adres olan ayrı bir ortam oluşturun. Adres kişisel
token içerdiğinden bu ortam dosyası **commit edilmez** (`canli*.postman_environment.json`
`.gitignore`'dadır).
