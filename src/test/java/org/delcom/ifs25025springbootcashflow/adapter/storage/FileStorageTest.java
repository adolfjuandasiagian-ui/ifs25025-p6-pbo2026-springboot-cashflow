package org.delcom.ifs25025springbootcashflow.adapter.storage;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class FileStorageTest {

    @TempDir
    Path folderSementara;

    private Path folderUpload;
    private FileStorage penyimpanan;

    @BeforeEach
    void siapkan() {
        folderUpload = folderSementara.resolve("uploads");
        penyimpanan = new FileStorage(folderUpload.toString());
    }

    private static ByteArrayInputStream isi(String teks) {
        return new ByteArrayInputStream(teks.getBytes(StandardCharsets.UTF_8));
    }

    @Test
    void konstruktorMenolakDirektoriNull() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> new FileStorage(null));
        assertEquals("Direktori upload tidak boleh kosong", e.getMessage());
    }

    @Test
    void konstruktorMenolakDirektoriKosong() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> new FileStorage("   "));
        assertEquals("Direktori upload tidak boleh kosong", e.getMessage());
    }

    @Test
    void getUploadDirectoryMengembalikanPathAbsolutDanNormal() {
        String berbelit = folderSementara + File.separator + "a" + File.separator
                + ".." + File.separator + "uploads";
        FileStorage fs = new FileStorage(berbelit);
        assertTrue(fs.getUploadDirectory().isAbsolute());
        assertEquals(folderSementara.resolve("uploads").toAbsolutePath().normalize(),
                fs.getUploadDirectory());
    }

    @Test
    void storeMenolakNamaFileNull() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> penyimpanan.store(null, isi("x")));
        assertEquals("Nama file tidak boleh kosong", e.getMessage());
    }

    @Test
    void storeMenolakNamaFileKosong() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> penyimpanan.store("  ", isi("x")));
        assertEquals("Nama file tidak boleh kosong", e.getMessage());
    }

    @Test
    void storeMenolakKontenNull() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> penyimpanan.store("bukti.png", null));
        assertEquals("Konten file tidak boleh kosong", e.getMessage());
    }

    @Test
    void storeMenolakFileTanpaEkstensi() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> penyimpanan.store("foto", isi("x")));
        assertEquals("File harus berupa gambar", e.getMessage());
    }

    @Test
    void storeMenolakEkstensiYangTidakDidukung() {
        for (String nama : new String[] {"dokumen.pdf", "arsip.png.exe", "foto."}) {
            IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                    () -> penyimpanan.store(nama, isi("x")));
            assertEquals("Format gambar tidak didukung", e.getMessage());
        }
    }

    @Test
    void storeMenyimpanFileDenganEkstensiHurufKecilDanMembuatFolder() throws Exception {
        assertFalse(Files.exists(folderUpload));

        String tersimpan = penyimpanan.store("Bukti.PNG", isi("isi gambar"));

        assertTrue(tersimpan.endsWith(".png"));
        assertEquals(40, tersimpan.length());
        Path file = folderUpload.resolve(tersimpan);
        assertTrue(Files.exists(file));
        assertEquals("isi gambar", Files.readString(file));
    }

    @Test
    void storeMenerimaSemuaEkstensiGambarYangDiizinkan() throws Exception {
        for (String nama : new String[] {"a.jpg", "b.jpeg", "c.png", "d.gif", "e.webp"}) {
            String ekstensi = nama.substring(nama.indexOf('.'));
            String tersimpan = penyimpanan.store(nama, isi("x"));
            assertTrue(tersimpan.endsWith(ekstensi));
            assertTrue(Files.exists(folderUpload.resolve(tersimpan)));
        }
    }

    @Test
    void storeMenghasilkanNamaTersimpanYangUnik() throws Exception {
        String pertama = penyimpanan.store("sama.png", isi("1"));
        String kedua = penyimpanan.store("sama.png", isi("2"));
        assertNotEquals(pertama, kedua);
    }

    @Test
    void storeMenolakLokasiDiLuarFolderUpload() throws Exception {
        Path dalam = folderSementara.resolve("dalam");
        Files.createDirectories(dalam);
        Field field = FileStorage.class.getDeclaredField("uploadDirectory");
        field.setAccessible(true);
        field.set(penyimpanan, dalam.resolve("..").toAbsolutePath());

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> penyimpanan.store("a.png", isi("x")));
        assertEquals("Lokasi file tidak valid", e.getMessage());
    }

    @Test
    void deleteTidakMelakukanApaApaUntukNamaNullAtauKosong() {
        assertDoesNotThrow(() -> penyimpanan.delete(null));
        assertDoesNotThrow(() -> penyimpanan.delete("   "));
    }

    @Test
    void deleteMenolakNamaYangMengandungPemisahFolder() {
        for (String nama : new String[] {"a/b.png", "a\\b.png"}) {
            IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                    () -> penyimpanan.delete(nama));
            assertEquals("Nama file tersimpan tidak valid", e.getMessage());
        }
    }

    @Test
    void deleteMenolakLokasiDiLuarAtauSamaDenganFolderUpload() {
        for (String nama : new String[] {"..", "."}) {
            IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                    () -> penyimpanan.delete(nama));
            assertEquals("Lokasi file tidak valid", e.getMessage());
        }
    }

    @Test
    void deleteMenghapusFileYangAda() throws Exception {
        String tersimpan = penyimpanan.store("hapus.png", isi("x"));
        Path file = folderUpload.resolve(tersimpan);
        assertTrue(Files.exists(file));

        penyimpanan.delete(tersimpan);

        assertFalse(Files.exists(file));
    }

    @Test
    void deleteTidakMelemparErrorUntukFileYangTidakAda() {
        assertDoesNotThrow(() -> penyimpanan.delete("tidak-ada.png"));
    }
}