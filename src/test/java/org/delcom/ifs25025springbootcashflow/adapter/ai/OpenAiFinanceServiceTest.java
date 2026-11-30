package org.delcom.ifs25025springbootcashflow.adapter.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doCallRealMethod;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import org.delcom.ifs25025springbootcashflow.domain.entity.AiGeneratedTransaction;
import org.delcom.ifs25025springbootcashflow.domain.entity.TransactionType;
import org.delcom.ifs25025springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs25025springbootcashflow.domain.exception.ValidationException;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.ArgumentMatchers;

class OpenAiFinanceServiceTest {

    private static final String ENDPOINT = "https://example.test/api/v1";

    private static final String ISI_VALID = """
            [{"description":"Gaji","amount":5000000,"type":"INCOME"},
             {"description":"Makan siang","amount":25000,"type":" expense "}]
            """;

    // ---------- helper ----------

    private static HttpResponse.BodyHandler<String> handlerAny() {
        return ArgumentMatchers.any();
    }

    private static void ganti(Object target, String nama, Object nilai) throws Exception {
        Field field = OpenAiFinanceService.class.getDeclaredField(nama);
        field.setAccessible(true);
        field.set(target, nilai);
    }

    private static String bungkus(String isi) throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        ObjectNode root = mapper.createObjectNode();
        root.putArray("choices").addObject().putObject("message").put("content", isi);
        return mapper.writeValueAsString(root);
    }

    @SuppressWarnings("unchecked")
    private static HttpResponse<String> responseDengan(int status, String body) {
        HttpResponse<String> response = mock(HttpResponse.class);
        when(response.statusCode()).thenReturn(status);
        when(response.body()).thenReturn(body);
        return response;
    }

    private static OpenAiFinanceService serviceDenganRespons(int status, String body)
            throws Exception {
        HttpClient client = mock(HttpClient.class);
        HttpResponse<String> response = responseDengan(status, body);
        when(client.send(any(HttpRequest.class), handlerAny())).thenReturn(response);
        OpenAiFinanceService service = new OpenAiFinanceService(ENDPOINT, "kunci-uji", "model-uji");
        ganti(service, "httpClient", client);
        return service;
    }

    private static OpenAiFinanceService serviceDenganIsi(String isi) throws Exception {
        return serviceDenganRespons(200, bungkus(isi));
    }

    private static void harapkanDomain(OpenAiFinanceService service, String pesan) {
        DomainException e = assertThrows(DomainException.class,
                () -> service.generateTransactions("catat transaksi"));
        assertEquals(pesan, e.getMessage());
    }

    private static HttpRequest tangkapRequest(String endpoint, String kunci) throws Exception {
        HttpClient client = mock(HttpClient.class);
        HttpResponse<String> response = responseDengan(200, bungkus(ISI_VALID));
        when(client.send(any(HttpRequest.class), handlerAny())).thenReturn(response);
        OpenAiFinanceService service = new OpenAiFinanceService(endpoint, kunci, "model-uji");
        ganti(service, "httpClient", client);

        service.generateTransactions("catat gaji");

        ArgumentCaptor<HttpRequest> captor = ArgumentCaptor.forClass(HttpRequest.class);
        verify(client).send(captor.capture(), handlerAny());
        return captor.getValue();
    }

    // ---------- konstruktor ----------

    @Test
    void konstruktorMenolakArgumenKosong() {
        assertThrows(IllegalArgumentException.class,
                () -> new OpenAiFinanceService(null, "k", "m"));
        assertThrows(IllegalArgumentException.class,
                () -> new OpenAiFinanceService(" ", "k", "m"));
        assertThrows(IllegalArgumentException.class,
                () -> new OpenAiFinanceService("e", null, "m"));
        assertThrows(IllegalArgumentException.class,
                () -> new OpenAiFinanceService("e", " ", "m"));
        assertThrows(IllegalArgumentException.class,
                () -> new OpenAiFinanceService("e", "k", null));
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> new OpenAiFinanceService("e", "k", " "));
        assertEquals("Endpoint, API key, dan model AI wajib diisi", e.getMessage());
    }

    @Test
    void endpointDitambahiChatCompletionsDanSlashAkhirDibuang() throws Exception {
        HttpRequest request = tangkapRequest(ENDPOINT + "///", "kunci-uji");

        assertEquals("https://example.test/api/v1/chat/completions", request.uri().toString());
    }

    @Test
    void endpointYangSudahChatCompletionsTidakDitambahiLagi() throws Exception {
        HttpRequest request = tangkapRequest(
                "  https://example.test/v1/chat/completions/ ", "kunci-uji");

        assertEquals("https://example.test/v1/chat/completions", request.uri().toString());
    }

    @Test
    void apiKeyDipangkasDanDikirimSebagaiBearer() throws Exception {
        HttpRequest request = tangkapRequest(ENDPOINT, "  kunci-uji  ");

        assertEquals("Bearer kunci-uji",
                request.headers().firstValue("Authorization").orElse(""));
        assertEquals("application/json",
                request.headers().firstValue("Content-Type").orElse(""));
    }

    // ---------- prompt ----------

    @Test
    void promptNullKosongDanSpasiDitolak() {
        OpenAiFinanceService service = new OpenAiFinanceService(ENDPOINT, "kunci-uji", "model-uji");

        ValidationException a = assertThrows(ValidationException.class,
                () -> service.generateTransactions(null));
        ValidationException b = assertThrows(ValidationException.class,
                () -> service.generateTransactions(""));
        ValidationException c = assertThrows(ValidationException.class,
                () -> service.generateTransactions("   "));
        assertEquals("Prompt tidak boleh kosong", a.getMessage());
        assertEquals("Prompt tidak boleh kosong", b.getMessage());
        assertEquals("Prompt tidak boleh kosong", c.getMessage());
    }

    // ---------- HTTP sungguhan ----------

    @Test
    void mengirimPermintaanHttpSungguhanKeServerLokal() throws Exception {
        AtomicReference<String> header = new AtomicReference<>();
        AtomicReference<String> bodyPermintaan = new AtomicReference<>();
        byte[] jawaban = bungkus(ISI_VALID).getBytes(StandardCharsets.UTF_8);

        HttpServer server = HttpServer.create(
                new InetSocketAddress(InetAddress.getByName("127.0.0.1"), 0), 0);
        server.createContext("/api/v1/chat/completions", exchange -> {
            header.set(exchange.getRequestHeaders().getFirst("Authorization"));
            bodyPermintaan.set(new String(
                    exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, jawaban.length);
            try (OutputStream out = exchange.getResponseBody()) {
                out.write(jawaban);
            }
        });
        server.start();
        try {
            int port = server.getAddress().getPort();
            OpenAiFinanceService service = new OpenAiFinanceService(
                    "http://127.0.0.1:" + port + "/api/v1", "kunci-uji", "model-uji");

            List<AiGeneratedTransaction> hasil = service.generateTransactions("  catat gaji  ");

            assertEquals(2, hasil.size());
            assertEquals("Bearer kunci-uji", header.get());
            assertTrue(bodyPermintaan.get().contains("\"model\":\"model-uji\""));
            assertTrue(bodyPermintaan.get().contains("catat gaji"));
            assertTrue(bodyPermintaan.get().contains("\"role\":\"system\""));
        } finally {
            server.stop(0);
        }
    }

    // ---------- respons berhasil ----------

    @Test
    void responsValidDiubahMenjadiTransaksi() throws Exception {
        List<AiGeneratedTransaction> hasil = serviceDenganIsi(ISI_VALID)
                .generateTransactions("catat transaksi");

        assertEquals(2, hasil.size());
        assertEquals("Gaji", hasil.get(0).description());
        assertEquals(5_000_000L, hasil.get(0).amount());
        assertEquals(TransactionType.INCOME, hasil.get(0).type());
        assertEquals("Makan siang", hasil.get(1).description());
        assertEquals(25_000L, hasil.get(1).amount());
        assertEquals(TransactionType.EXPENSE, hasil.get(1).type());
    }

    @Test
    void pagarMarkdownDibuangSebelumParsing() throws Exception {
        String berpagar = "```json\n" + ISI_VALID + "\n```";

        List<AiGeneratedTransaction> hasil = serviceDenganIsi(berpagar)
                .generateTransactions("catat transaksi");

        assertEquals(2, hasil.size());
    }

    @Test
    void pagarMarkdownTanpaBarisBaruDitolak() throws Exception {
        harapkanDomain(serviceDenganIsi("```"), "Format respons AI tidak valid");
    }

    @Test
    void pagarMarkdownTanpaPenutupDitolak() throws Exception {
        harapkanDomain(serviceDenganIsi("```json\n[{\"description\":\"A\"}]"),
                "Format respons AI tidak valid");
    }

    // ---------- status HTTP ----------

    @Test
    void statusDiAtas299Ditolak() throws Exception {
        harapkanDomain(serviceDenganRespons(500, "galat"), "Layanan AI mengembalikan HTTP 500");
        harapkanDomain(serviceDenganRespons(300, "pindah"), "Layanan AI mengembalikan HTTP 300");
    }

    @Test
    void statusDiBawah200Ditolak() throws Exception {
        harapkanDomain(serviceDenganRespons(199, ""), "Layanan AI mengembalikan HTTP 199");
    }

    // ---------- kegagalan koneksi ----------

    @Test
    void ioExceptionDibungkusDomainException() throws Exception {
        HttpClient client = mock(HttpClient.class);
        when(client.send(any(HttpRequest.class), handlerAny()))
                .thenThrow(new IOException("koneksi putus"));
        OpenAiFinanceService service = new OpenAiFinanceService(ENDPOINT, "kunci-uji", "model-uji");
        ganti(service, "httpClient", client);

        harapkanDomain(service, "Gagal menghubungi layanan AI: koneksi putus");
    }

    @Test
    void interruptedExceptionMenandaiThreadDanMelemparDomainException() throws Exception {
        HttpClient client = mock(HttpClient.class);
        when(client.send(any(HttpRequest.class), handlerAny()))
                .thenThrow(new InterruptedException("dihentikan"));
        OpenAiFinanceService service = new OpenAiFinanceService(ENDPOINT, "kunci-uji", "model-uji");
        ganti(service, "httpClient", client);

        try {
            harapkanDomain(service, "Permintaan ke layanan AI terhenti");
            assertTrue(Thread.currentThread().isInterrupted());
        } finally {
            Thread.interrupted();
        }
    }

    // ---------- gagal membuat body ----------

    @Test
    void gagalMenyiapkanBodyPermintaan() throws Exception {
        OpenAiFinanceService service = new OpenAiFinanceService(ENDPOINT, "kunci-uji", "model-uji");
        ObjectMapper mapper = spy(new ObjectMapper());
        doThrow(new JsonProcessingException("gagal") { })
                .when(mapper).writeValueAsString(any());
        ganti(service, "objectMapper", mapper);

        harapkanDomain(service, "Gagal menyiapkan permintaan AI");
    }

        // ---------- respons tidak valid ----------

    @Test
    void bodyBukanJsonDitolak() throws Exception {
        harapkanDomain(serviceDenganRespons(200, "<html>bukan json</html>"),
                "Respons layanan AI bukan JSON yang valid");
    }

    @Test
    void isiKontenBukanJsonDitolak() throws Exception {
        harapkanDomain(serviceDenganIsi("bukan json"),
                "Respons layanan AI bukan JSON yang valid");
    }

    @Test
    void kontenTidakAdaDitolak() throws Exception {
        harapkanDomain(serviceDenganRespons(200, "{\"choices\":[]}"),
                "Respons AI tidak berisi konten transaksi");
        harapkanDomain(serviceDenganRespons(200,
                "{\"choices\":[{\"message\":{\"content\":null}}]}"),
                "Respons AI tidak berisi konten transaksi");
    }

    @Test
    void kontenBukanArrayDitolak() throws Exception {
        harapkanDomain(serviceDenganIsi("{}"), "Respons AI harus berupa JSON array");
    }

    @Test
    void hasilParsingNullDitolak() throws Exception {
        OpenAiFinanceService service = serviceDenganIsi("[]");
        ObjectMapper mapper = spy(new ObjectMapper());
        doCallRealMethod().doReturn(null).when(mapper).readTree(anyString());
        ganti(service, "objectMapper", mapper);

        harapkanDomain(service, "Respons AI harus berupa JSON array");
    }

    @Test
    void arrayKosongDitolak() throws Exception {
        harapkanDomain(serviceDenganIsi("[]"), "AI tidak menghasilkan transaksi");
    }

    @Test
    void formatItemTidakValidDitolak() throws Exception {
        List<String> itemRusak = List.of(
                "[{\"description\":1,\"amount\":100,\"type\":\"INCOME\"}]",
                "[{\"description\":\"A\",\"amount\":1.5,\"type\":\"INCOME\"}]",
                "[{\"description\":\"A\",\"amount\":\"100\",\"type\":\"INCOME\"}]",
                "[{\"description\":\"A\",\"amount\":99999999999999999999,\"type\":\"INCOME\"}]",
                "[{\"description\":\"A\",\"amount\":100,\"type\":1}]",
                "[{}]");

        for (String isi : itemRusak) {
            harapkanDomain(serviceDenganIsi(isi), "Format transaksi dari AI tidak valid");
        }
    }

    @Test
    void tipeTransaksiTidakDikenalDitolak() throws Exception {
        harapkanDomain(
                serviceDenganIsi("[{\"description\":\"A\",\"amount\":100,\"type\":\"TRANSFER\"}]"),
                "Tipe transaksi dari AI tidak valid");
    }
}