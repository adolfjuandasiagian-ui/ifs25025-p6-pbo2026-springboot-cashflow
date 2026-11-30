package org.delcom.ifs25025springbootcashflow;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class DotEnvTest {

    @TempDir
    Path folder;

    private Set<String> propertiSebelum;

    @BeforeEach
    void catatPropertiAwal() {
        propertiSebelum = new HashSet<>(System.getProperties().stringPropertyNames());
    }

    @AfterEach
    void bersihkanPropertiBaru() {
        for (String nama : System.getProperties().stringPropertyNames()) {
            if (!propertiSebelum.contains(nama)) {
                System.clearProperty(nama);
            }
        }
    }

    private Path tulis(String isi) throws IOException {
        Path file = folder.resolve(".env");
        Files.writeString(file, isi);
        return file;
    }

    private Set<String> namaPropertiBaru() {
        Set<String> baru = new HashSet<>(System.getProperties().stringPropertyNames());
        baru.removeAll(propertiSebelum);
        return baru;
    }

    @Test
    void fileTidakAdaDiabaikanTanpaError() {
        assertDoesNotThrow(() -> DotEnv.loadFrom(folder.resolve("tidak-ada.env")));
        assertEquals(Set.of(), namaPropertiBaru());
    }

    @Test
    void membacaPasanganKeyValueDanMemangkasSpasi() throws Exception {
        DotEnv.loadFrom(tulis("DOTENV_TEST_A=nilai1\n  DOTENV_TEST_B = nilai dua  \n"));

        assertEquals("nilai1", System.getProperty("DOTENV_TEST_A"));
        assertEquals("nilai dua", System.getProperty("DOTENV_TEST_B"));
    }

    @Test
    void barisKosongDanKomentarDiabaikan() throws Exception {
        DotEnv.loadFrom(tulis(
                "\n   \n# komentar\n   # komentar berspasi\nDOTENV_TEST_C=ok\n"));

        assertEquals(Set.of("DOTENV_TEST_C"), namaPropertiBaru());
        assertEquals("ok", System.getProperty("DOTENV_TEST_C"));
    }

    @Test
    void kutipanGandaDilepas() throws Exception {
        DotEnv.loadFrom(tulis("DOTENV_TEST_D=\"halo dunia\"\n"));

        assertEquals("halo dunia", System.getProperty("DOTENV_TEST_D"));
    }

    @Test
    void kutipanTunggalDilepas() throws Exception {
        DotEnv.loadFrom(tulis("DOTENV_TEST_E='halo dunia'\n"));

        assertEquals("halo dunia", System.getProperty("DOTENV_TEST_E"));
    }

    @Test
    void kutipanTidakLengkapAtauTidakAdaDipertahankan() throws Exception {
        DotEnv.loadFrom(tulis(
                "DOTENV_TEST_F=\"abc\n"
                        + "DOTENV_TEST_G='abc\n"
                        + "DOTENV_TEST_H=\"\n"
                        + "DOTENV_TEST_I=abc\n"
                        + "DOTENV_TEST_J=\n"
                        + "DOTENV_TEST_K=\"abc'\n"));

        assertEquals("\"abc", System.getProperty("DOTENV_TEST_F"));
        assertEquals("'abc", System.getProperty("DOTENV_TEST_G"));
        assertEquals("\"", System.getProperty("DOTENV_TEST_H"));
        assertEquals("abc", System.getProperty("DOTENV_TEST_I"));
        assertEquals("", System.getProperty("DOTENV_TEST_J"));
        assertEquals("\"abc'", System.getProperty("DOTENV_TEST_K"));
    }

    @Test
    void nilaiBolehMengandungTandaSamaDengan() throws Exception {
        DotEnv.loadFrom(tulis("DOTENV_TEST_L=a=b=c\n"));

        assertEquals("a=b=c", System.getProperty("DOTENV_TEST_L"));
    }

    @Test
    void propertiYangSudahAdaTidakDitimpa() throws Exception {
        System.setProperty("DOTENV_TEST_M", "asli");

        DotEnv.loadFrom(tulis("DOTENV_TEST_M=baru\n"));

        assertEquals("asli", System.getProperty("DOTENV_TEST_M"));
    }

    @Test
    void variabelEnvironmentTidakDitimpa() throws Exception {
        String namaEnv = System.getenv().keySet().stream()
                .filter(n -> n.matches("[A-Za-z_][A-Za-z0-9_]*"))
                .filter(n -> System.getProperty(n) == null)
                .findFirst()
                .orElseThrow();

        DotEnv.loadFrom(tulis(namaEnv + "=dari-file\n"));

        assertNull(System.getProperty(namaEnv));
    }

    @Test
    void barisTanpaTandaSamaDenganDitolakDenganNomorBaris() throws Exception {
        Path file = tulis("DOTENV_TEST_N=1\nbaristanpasamadengan\n");

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> DotEnv.loadFrom(file));

        assertEquals("Format .env tidak valid pada baris 2; gunakan KEY=VALUE",
                e.getMessage());
    }

    @Test
    void barisDenganTandaSamaDenganDiAwalDitolak() throws Exception {
        Path file = tulis("=nilai\n");

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> DotEnv.loadFrom(file));

        assertEquals("Format .env tidak valid pada baris 1; gunakan KEY=VALUE",
                e.getMessage());
    }

    @Test
    void fileYangTidakBisaDibacaMenghasilkanIllegalStateException() throws Exception {
        Path direktori = Files.createDirectory(folder.resolve("bukan-file"));

        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> DotEnv.loadFrom(direktori));

        assertEquals("Tidak dapat membaca file .env", e.getMessage());
        assertInstanceOf(IOException.class, e.getCause());
    }

    @Test
    void loadTanpaArgumenMembacaDariFolderKerjaTanpaError() {
        assertDoesNotThrow(() -> DotEnv.load());
    }
}