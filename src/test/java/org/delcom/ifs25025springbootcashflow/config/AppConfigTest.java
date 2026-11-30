package org.delcom.ifs25025springbootcashflow.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.nio.file.Files;
import java.nio.file.Path;
import org.delcom.ifs25025springbootcashflow.adapter.storage.FileStorage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.ArgumentCaptor;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

class AppConfigTest {

    @TempDir
    Path folderSementara;

    private final AppConfig konfigurasi = new AppConfig();

    private String lokasiYangDidaftarkan(Path folder) {
        FileStorage storage = new FileStorage(folder.toString());
        WebMvcConfigurer configurer = konfigurasi.uploadResourceHandler(storage);

        ResourceHandlerRegistry registry = mock(ResourceHandlerRegistry.class);
        ResourceHandlerRegistration registration = mock(ResourceHandlerRegistration.class);
        when(registry.addResourceHandler("/uploads/**")).thenReturn(registration);

        configurer.addResourceHandlers(registry);

        ArgumentCaptor<String> penangkap = ArgumentCaptor.forClass(String.class);
        verify(registration).addResourceLocations(penangkap.capture());
        return penangkap.getValue();
    }

    @Test
    void lokasiUploadBerakhirDenganGarisMiringUntukFolderYangSudahAda() throws Exception {
        Path folder = folderSementara.resolve("sudah-ada");
        Files.createDirectories(folder);

        String lokasi = lokasiYangDidaftarkan(folder);

        assertTrue(lokasi.startsWith("file:"));
        assertTrue(lokasi.endsWith("/"));
        assertTrue(lokasi.endsWith("sudah-ada/"));
    }

    @Test
    void lokasiUploadDitambahiGarisMiringUntukFolderYangBelumAda() {
        Path folder = folderSementara.resolve("belum-ada");

        String lokasi = lokasiYangDidaftarkan(folder);

        assertTrue(lokasi.startsWith("file:"));
        assertTrue(lokasi.endsWith("belum-ada/"));
        assertTrue(!lokasi.endsWith("//"));
    }

    @Test
    void beanFileStorageMemakaiDirektoriDariKonfigurasi() {
        FileStorage storage = konfigurasi.fileStorage(folderSementara.toString());

        assertEquals(folderSementara.toAbsolutePath().normalize(), storage.getUploadDirectory());
    }
}