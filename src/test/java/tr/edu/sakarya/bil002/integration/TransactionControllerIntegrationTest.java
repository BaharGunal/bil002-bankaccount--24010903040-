package tr.edu.sakarya.bil002.integration;

import static org.hamcrest.Matchers.containsString;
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
 * TransactionController entegrasyon testleri (/api/transactions).
 * Hesaplar HTTP üzerinden açılır; transferin iki hesaba da yansıdığı GET /api/accounts/{no} ile doğrulanır.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
class TransactionControllerIntegrationTest {

    private static final String TRANSFER = "/api/transactions/transfer";
    private static final String OLMAYAN_HESAP = "0000000000";

    @Autowired
    private MockMvc mockMvc;

    // ===================== POST /api/transactions/transfer =====================

    @Test
    void transfer_gecerliIstek_200Donmeli() throws Exception {
        // IT-31 | 1.000 TL hesaptan 500 TL hesaba 250 TL -> 200, yanıt gövdesi ve iki bakiye
        String gonderen = hesapAc(1000.0);
        String alici = hesapAc(500.0);

        transfer(gonderen, alici, "250.0")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Transfer başarılı"))
                .andExpect(jsonPath("$.fromAccount").value(gonderen))
                .andExpect(jsonPath("$.toAccount").value(alici))
                .andExpect(jsonPath("$.amount").value(250.0));

        bakiyeOlmali(gonderen, 750.0);
        bakiyeOlmali(alici, 750.0);
    }

    @Test
    void transfer_aliciEksik_400Donmeli() throws Exception {
        // IT-32 | toAccount alanı yok -> 400, mesaj alan adını içerir (@NotBlank)
        String gonderen = hesapAc(1000.0);

        mockMvc.perform(post(TRANSFER).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fromAccount\": \"" + gonderen + "\", \"amount\": 100.0}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("toAccount")))
                .andExpect(jsonPath("$.path").value(TRANSFER));

        bakiyeOlmali(gonderen, 1000.0);
    }

    @Test
    void transfer_sifirTutar_400Donmeli() throws Exception {
        // IT-33 | amount = 0 -> 400, iki bakiye de değişmez
        String gonderen = hesapAc(1000.0);
        String alici = hesapAc(500.0);

        transfer(gonderen, alici, "0").andExpect(status().isBadRequest());

        bakiyeOlmali(gonderen, 1000.0);
        bakiyeOlmali(alici, 500.0);
    }

    @Test
    void transfer_aliciBulunamadi_404Donmeli() throws Exception {
        // IT-34 | Var olmayan alıcı -> 404, gönderenin bakiyesi değişmez
        String gonderen = hesapAc(1000.0);

        transfer(gonderen, OLMAYAN_HESAP, "100.0")
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));

        bakiyeOlmali(gonderen, 1000.0);
    }

    @Test
    void transfer_gonderenDondurulmus_409Donmeli() throws Exception {
        // IT-35 | FROZEN gönderen -> 409
        String gonderen = hesapAc(1000.0);
        String alici = hesapAc(500.0);
        mockMvc.perform(post("/api/accounts/" + gonderen + "/freeze")).andExpect(status().isOk());

        transfer(gonderen, alici, "100.0").andExpect(status().isConflict());

        bakiyeOlmali(gonderen, 1000.0);
        bakiyeOlmali(alici, 500.0);
    }

    @Test
    void transfer_yetersizBakiye_422Donmeli() throws Exception {
        // IT-36 | 100 TL hesaptan 500 TL -> 422
        String gonderen = hesapAc(100.0);
        String alici = hesapAc(500.0);

        transfer(gonderen, alici, "500.0").andExpect(status().isUnprocessableEntity());

        bakiyeOlmali(gonderen, 100.0);
        bakiyeOlmali(alici, 500.0);
    }

    @Test
    @Tag("hata")
    void transfer_ayniHesap_400Donmeli() throws Exception {
        // IT-37 | H-04 (HTTP üzerinden): aynı hesaba transfer 400 olmalı, 200 dönüyor
        String hesap = hesapAc(1000.0);

        transfer(hesap, hesap, "100.0").andExpect(status().isBadRequest());
    }

    @Test
    @Tag("hata")
    void transfer_aliciDondurulmus_409Donmeli() throws Exception {
        // IT-38 | H-03 (HTTP üzerinden): FROZEN alıcıya transfer 409 olmalı, 200 dönüyor
        String gonderen = hesapAc(1000.0);
        String alici = hesapAc(500.0);
        mockMvc.perform(post("/api/accounts/" + alici + "/freeze")).andExpect(status().isOk());

        transfer(gonderen, alici, "100.0").andExpect(status().isConflict());
    }

    // ===================== GET /api/transactions/{no} =====================

    @Test
    void gecmis_transferSonrasi_200Donmeli() throws Exception {
        // IT-39 | Transferden sonra iki hesabın geçmişinde de TRANSFER kaydı olur
        String gonderen = hesapAc(1000.0);
        String alici = hesapAc(500.0);
        transfer(gonderen, alici, "250.0").andExpect(status().isOk());

        mockMvc.perform(get("/api/transactions/" + gonderen))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].type").value("TRANSFER"))
                .andExpect(jsonPath("$[0].amount").value(250.0))
                .andExpect(jsonPath("$[0].balanceAfter").value(750.0));

        mockMvc.perform(get("/api/transactions/" + alici))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].type").value("TRANSFER"))
                .andExpect(jsonPath("$[0].balanceAfter").value(750.0));
    }

    @Test
    void gecmis_bulunamayanHesap_404Donmeli() throws Exception {
        // IT-40 | Var olmayan hesabın geçmişi -> 404
        mockMvc.perform(get("/api/transactions/" + OLMAYAN_HESAP))
                .andExpect(status().isNotFound());
    }

    // ===================== yardımcılar =====================

    private String hesapAc(double bakiye) throws Exception {
        String yanit = mockMvc.perform(post("/api/accounts").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"ownerName\": \"Bahar Günal\", \"accountType\": \"STANDARD\", "
                                + "\"initialBalance\": " + bakiye + "}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        return JsonPath.read(yanit, "$.accountNumber");
    }

    private ResultActions transfer(String gonderen, String alici, String tutar) throws Exception {
        return mockMvc.perform(post(TRANSFER).contentType(MediaType.APPLICATION_JSON)
                .content("{\"fromAccount\": \"" + gonderen + "\", \"toAccount\": \"" + alici
                        + "\", \"amount\": " + tutar + "}"));
    }

    private void bakiyeOlmali(String no, double beklenen) throws Exception {
        mockMvc.perform(get("/api/accounts/" + no))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(beklenen));
    }
}
