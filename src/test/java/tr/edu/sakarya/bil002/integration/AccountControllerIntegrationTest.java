package tr.edu.sakarya.bil002.integration;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.matchesPattern;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/**
 * Entegrasyon testleri: HTTP katmanından veritabanına kadar tüm akışı test edin.
 * Endpoint ve durum kodları için docs/API.md belgesine bakın.
 *
 * <p>Her test kendi hesabını HTTP üzerinden açar (POST /api/accounts); servis sınıfı doğrudan çağrılmaz.
 * İşlemin veritabanına yansıdığı, ayrı bir GET isteğiyle hesap yeniden okunarak doğrulanır.
 * Hata yanıtlarında GEREKSINIMLER.md §7'deki JSON formatı (status, error, message, path) kontrol edilir.
 * Bilinen bir hatayı yakalayan testler {@code @Tag("hata")} ile etiketlidir (CI'da ayrı çalışır).
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
class AccountControllerIntegrationTest {

    private static final String HESAPLAR = "/api/accounts";
    private static final String OLMAYAN_HESAP = "0000000000";

    @Autowired
    private MockMvc mockMvc;

    @Test
    @Tag("hata")
    void getAccount_bulunamayan_404Donmeli() throws Exception {
        // IT-01 | H-13: controller bulunamayan hesapta ResponseEntity.ok(null) döndürüyor -> 404 yerine boş 200
        mockMvc.perform(get(HESAPLAR + "/" + OLMAYAN_HESAP))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.path").value(HESAPLAR + "/" + OLMAYAN_HESAP));
    }

    @Test
    void createAccount_gecerliIstek_201Donmeli() throws Exception {
        // IT-02 | Geçerli istek -> 201, 10 haneli ve 0 ile başlamayan numara, ACTIVE, gönderilen bakiye
        mockMvc.perform(post(HESAPLAR).contentType(MediaType.APPLICATION_JSON)
                        .content(hesapGovdesi("Bahar Günal", "STANDARD", "1500.0")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.accountNumber").value(matchesPattern("[1-9]\\d{9}")))
                .andExpect(jsonPath("$.ownerName").value("Bahar Günal"))
                .andExpect(jsonPath("$.accountType").value("STANDARD"))
                .andExpect(jsonPath("$.balance").value(1500.0))
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    void deposit_aktifHesap_200Donmeli() throws Exception {
        // IT-03 | ACTIVE hesaba 500 TL -> 200, yanıtta ve veritabanında bakiye 1.500
        String no = hesapAc("STANDARD", 1000.0);

        islem(no, "deposit", "{\"amount\": 500.0}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accountNumber").value(no))
                .andExpect(jsonPath("$.balance").value(1500.0));

        bakiyeOlmali(no, 1500.0);
    }

    // ===================== POST /api/accounts =====================

    @Test
    void createAccount_bosAd_400Donmeli() throws Exception {
        // IT-04 | Boş sahip adı -> 400, hata gövdesi §7 formatında
        mockMvc.perform(post(HESAPLAR).contentType(MediaType.APPLICATION_JSON)
                        .content(hesapGovdesi("   ", "STANDARD", "100.0")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").isNotEmpty())
                .andExpect(jsonPath("$.path").value(HESAPLAR))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    void createAccount_gecersizTur_400Donmeli() throws Exception {
        // IT-05 | Hesap türü GOLD -> 400
        mockMvc.perform(post(HESAPLAR).contentType(MediaType.APPLICATION_JSON)
                        .content(hesapGovdesi("Bahar Günal", "GOLD", "100.0")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void createAccount_bozukJson_400Donmeli() throws Exception {
        // IT-06 | Okunamayan JSON gövdesi -> 400
        mockMvc.perform(post(HESAPLAR).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"ownerName\": \"Bahar\", "))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    @Tag("hata")
    void createAccount_negatifBaslangicBakiyesi_400Donmeli() throws Exception {
        // IT-07 | H-12 (HTTP üzerinden): negatif başlangıç bakiyesi 400 olmalı, 201 ile hesap açılıyor
        mockMvc.perform(post(HESAPLAR).contentType(MediaType.APPLICATION_JSON)
                        .content(hesapGovdesi("Bahar Günal", "STANDARD", "-100.0")))
                .andExpect(status().isBadRequest());
    }

    // ===================== GET /api/accounts =====================

    @Test
    void getAllAccounts_200VeYeniHesapListede() throws Exception {
        // IT-08 | Liste 200 döner ve az önce açılan hesabı içerir
        String no = hesapAc("PREMIUM", 0.0);

        mockMvc.perform(get(HESAPLAR))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[*].accountNumber", hasItem(no)));
    }

    @Test
    void getAllAccounts_desteklenmeyenMetot_405Donmeli() throws Exception {
        // IT-09 | Listeleme uç noktasının iş kuralı hatası yok; hatalı istek olarak desteklenmeyen metot (DELETE)
        mockMvc.perform(delete(HESAPLAR))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.status").value(405));
    }

    // ===================== GET /api/accounts/{no} =====================

    @Test
    void getAccount_mevcutHesap_200Donmeli() throws Exception {
        // IT-10 | Var olan hesap -> 200 ve tüm alanlar
        String no = hesapAc("PREMIUM", 2500.5);

        mockMvc.perform(get(HESAPLAR + "/" + no))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accountNumber").value(no))
                .andExpect(jsonPath("$.accountType").value("PREMIUM"))
                .andExpect(jsonPath("$.balance").value(2500.5))
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andExpect(jsonPath("$.createdAt").exists());
    }

    // ===================== POST /api/accounts/{no}/deposit =====================

    @Test
    void deposit_tutarEksik_400Donmeli() throws Exception {
        // IT-11 | amount alanı yok -> 400, mesaj alanı adını içerir (@NotNull doğrulaması)
        String no = hesapAc("STANDARD", 1000.0);

        islem(no, "deposit", "{}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("amount")));

        bakiyeOlmali(no, 1000.0);
    }

    @Test
    void deposit_negatifTutar_400Donmeli() throws Exception {
        // IT-12 | amount < 0 -> 400, bakiye değişmez
        String no = hesapAc("STANDARD", 1000.0);

        islem(no, "deposit", "{\"amount\": -50.0}").andExpect(status().isBadRequest());

        bakiyeOlmali(no, 1000.0);
    }

    @Test
    void deposit_bulunamayanHesap_404Donmeli() throws Exception {
        // IT-13 | Var olmayan hesap -> 404
        islem(OLMAYAN_HESAP, "deposit", "{\"amount\": 100.0}")
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.path").value(HESAPLAR + "/" + OLMAYAN_HESAP + "/deposit"));
    }

    @Test
    void deposit_dondurulmusHesap_409Donmeli() throws Exception {
        // IT-14 | FROZEN hesaba yatırma -> 409, bakiye değişmez
        String no = hesapAc("STANDARD", 1000.0);
        islem(no, "freeze", null).andExpect(status().isOk());

        islem(no, "deposit", "{\"amount\": 100.0}")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("Conflict"));

        bakiyeOlmali(no, 1000.0);
    }

    @Test
    void deposit_limitAsimi_422Donmeli() throws Exception {
        // IT-15 | STANDARD tek seferlik limit 10.000 -> 10.000,01 TL 422
        String no = hesapAc("STANDARD", 0.0);

        islem(no, "deposit", "{\"amount\": 10000.01}")
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.status").value(422));

        bakiyeOlmali(no, 0.0);
    }

    @Test
    @Tag("hata")
    void deposit_sifirTutar_400Donmeli() throws Exception {
        // IT-16 | H-01 (HTTP üzerinden): amount = 0 için 400 beklenir, 200 dönüyor
        String no = hesapAc("STANDARD", 1000.0);

        islem(no, "deposit", "{\"amount\": 0}").andExpect(status().isBadRequest());
    }

    // ===================== POST /api/accounts/{no}/withdraw =====================

    @Test
    void withdraw_yeterliBakiye_200Donmeli() throws Exception {
        // IT-17 | 1.000 TL hesaptan 200 TL -> 200, bakiye 800
        String no = hesapAc("STANDARD", 1000.0);

        islem(no, "withdraw", "{\"amount\": 200.0}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(800.0));

        bakiyeOlmali(no, 800.0);
    }

    @Test
    void withdraw_yetersizBakiye_422Donmeli() throws Exception {
        // IT-18 | 100 TL hesaptan 500 TL -> 422, bakiye değişmez
        String no = hesapAc("STANDARD", 100.0);

        islem(no, "withdraw", "{\"amount\": 500.0}")
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.error").value("Unprocessable Entity"));

        bakiyeOlmali(no, 100.0);
    }

    @Test
    void withdraw_gunlukLimitAsimi_422Donmeli() throws Exception {
        // IT-19 | STANDARD günlük limit 5.000 -> tek seferde 5.000,01 TL 422
        String no = hesapAc("STANDARD", 10000.0);

        islem(no, "withdraw", "{\"amount\": 5000.01}").andExpect(status().isUnprocessableEntity());

        bakiyeOlmali(no, 10000.0);
    }

    @Test
    void withdraw_bulunamayanHesap_404Donmeli() throws Exception {
        // IT-20 | Var olmayan hesap -> 404
        islem(OLMAYAN_HESAP, "withdraw", "{\"amount\": 100.0}").andExpect(status().isNotFound());
    }

    // ===================== POST /api/accounts/{no}/freeze | unfreeze | close =====================

    @Test
    void freeze_aktifHesap_200Donmeli() throws Exception {
        // IT-21 | ACTIVE -> FROZEN
        String no = hesapAc("STANDARD", 500.0);

        islem(no, "freeze", null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("FROZEN"));

        durumOlmali(no, "FROZEN");
    }

    @Test
    void freeze_kapaliHesap_409Donmeli() throws Exception {
        // IT-22 | CLOSED hesap dondurulamaz -> 409 (bakiye 0, H-07'ye dayanmadan kapatıldı)
        String no = hesapAc("STANDARD", 0.0);
        islem(no, "close", null).andExpect(status().isOk());

        islem(no, "freeze", null).andExpect(status().isConflict());

        durumOlmali(no, "CLOSED");
    }

    @Test
    void unfreeze_dondurulmusHesap_200Donmeli() throws Exception {
        // IT-23 | FROZEN -> ACTIVE
        String no = hesapAc("STANDARD", 500.0);
        islem(no, "freeze", null).andExpect(status().isOk());

        islem(no, "unfreeze", null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    void unfreeze_aktifHesap_409Donmeli() throws Exception {
        // IT-24 | Dondurulmamış hesabın dondurması kaldırılamaz -> 409
        String no = hesapAc("STANDARD", 500.0);

        islem(no, "unfreeze", null).andExpect(status().isConflict());

        durumOlmali(no, "ACTIVE");
    }

    @Test
    void close_sifirBakiyeliHesap_200Donmeli() throws Exception {
        // IT-25 | Bakiyesi 0 olan ACTIVE hesap -> CLOSED
        String no = hesapAc("STANDARD", 0.0);

        islem(no, "close", null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CLOSED"));

        durumOlmali(no, "CLOSED");
    }

    @Test
    void close_zatenKapaliHesap_409Donmeli() throws Exception {
        // IT-26 | CLOSED hesap tekrar kapatılamaz -> 409
        String no = hesapAc("STANDARD", 0.0);
        islem(no, "close", null).andExpect(status().isOk());

        islem(no, "close", null).andExpect(status().isConflict());
    }

    // ===================== POST /api/accounts/{no}/interest =====================

    @Test
    void interest_standartHesap_200Donmeli() throws Exception {
        // IT-27 | STANDARD yıllık %3 -> 12.000 TL'ye aylık 30 TL faiz, bakiye 12.030
        String no = hesapAc("STANDARD", 12000.0);

        islem(no, "interest", null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(12030.0));

        bakiyeOlmali(no, 12030.0);
    }

    @Test
    void interest_dondurulmusHesap_409Donmeli() throws Exception {
        // IT-28 | FROZEN hesaba faiz uygulanamaz -> 409, bakiye değişmez
        String no = hesapAc("STANDARD", 12000.0);
        islem(no, "freeze", null).andExpect(status().isOk());

        islem(no, "interest", null).andExpect(status().isConflict());

        bakiyeOlmali(no, 12000.0);
    }

    // ===================== GET /api/accounts/{no}/transactions =====================

    @Test
    void transactions_islemYapilmisHesap_200EnYeniOnce() throws Exception {
        // IT-29 | Yatırma sonra çekme -> 200, 2 kayıt, en yeni (WITHDRAWAL) ilk sırada
        String no = hesapAc("STANDARD", 1000.0);
        islem(no, "deposit", "{\"amount\": 500.0}").andExpect(status().isOk());
        islem(no, "withdraw", "{\"amount\": 200.0}").andExpect(status().isOk());

        mockMvc.perform(get(HESAPLAR + "/" + no + "/transactions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].type").value("WITHDRAWAL"))
                .andExpect(jsonPath("$[0].balanceAfter").value(1300.0))
                .andExpect(jsonPath("$[0].status").value("SUCCESS"))
                .andExpect(jsonPath("$[1].type").value("DEPOSIT"))
                .andExpect(jsonPath("$[1].accountNumber").value(no));
    }

    @Test
    void transactions_bulunamayanHesap_404Donmeli() throws Exception {
        // IT-30 | Var olmayan hesabın işlem geçmişi -> 404
        mockMvc.perform(get(HESAPLAR + "/" + OLMAYAN_HESAP + "/transactions"))
                .andExpect(status().isNotFound());
    }

    // Not: POST /api/accounts/{no}/upgrade (TDD ile eklenen) için 200 ve 422 testleri
    // tdd/AccountUpgradeTddTest içinde MockMvc ile yazıldı (TDD-06, TDD-07).

    // ===================== yardımcılar =====================

    private static String hesapGovdesi(String ad, String tur, String bakiye) {
        return "{\"ownerName\": \"" + ad + "\", \"accountType\": \"" + tur + "\", \"initialBalance\": " + bakiye + "}";
    }

    /** HTTP üzerinden hesap açar ve yanıttaki hesap numarasını döndürür. */
    private String hesapAc(String tur, double bakiye) throws Exception {
        String yanit = mockMvc.perform(post(HESAPLAR).contentType(MediaType.APPLICATION_JSON)
                        .content(hesapGovdesi("Bahar Günal", tur, String.valueOf(bakiye))))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        return JsonPath.read(yanit, "$.accountNumber");
    }

    /** POST /api/accounts/{no}/{eylem}; govde null ise gövdesiz istek gönderilir. */
    private ResultActions islem(String no, String eylem, String govde) throws Exception {
        var istek = post(HESAPLAR + "/" + no + "/" + eylem);
        if (govde != null) {
            istek.contentType(MediaType.APPLICATION_JSON).content(govde);
        }
        return mockMvc.perform(istek);
    }

    /** Hesabı ayrı bir GET isteğiyle yeniden okuyup bakiyeyi doğrular (veritabanına yansıma). */
    private void bakiyeOlmali(String no, double beklenen) throws Exception {
        mockMvc.perform(get(HESAPLAR + "/" + no))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(beklenen));
    }

    private void durumOlmali(String no, String beklenen) throws Exception {
        mockMvc.perform(get(HESAPLAR + "/" + no))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(beklenen));
    }
}
