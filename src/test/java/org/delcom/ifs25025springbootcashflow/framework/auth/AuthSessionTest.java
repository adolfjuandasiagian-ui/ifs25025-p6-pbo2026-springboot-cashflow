package org.delcom.ifs25025springbootcashflow.framework.auth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.vaadin.flow.server.VaadinSession;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import org.delcom.ifs25025springbootcashflow.adapter.repository.InMemoryUserRepository;
import org.delcom.ifs25025springbootcashflow.domain.entity.Role;
import org.delcom.ifs25025springbootcashflow.domain.entity.User;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AuthSessionTest {

    private static final String KUNCI_USER_ID = "cashflow.userId";

    private final Map<String, Object> penyimpanan = new HashMap<>();
    private InMemoryUserRepository repository;
    private AuthSession authSession;
    private User budi;

    @BeforeEach
    void siapkan() {
        VaadinSession sesi = mock(VaadinSession.class);
        doAnswer(invocation -> {
            penyimpanan.put(invocation.getArgument(0), invocation.getArgument(1));
            return null;
        }).when(sesi).setAttribute(anyString(), any());
        when(sesi.getAttribute(anyString()))
                .thenAnswer(invocation -> penyimpanan.get(invocation.getArgument(0)));
        VaadinSession.setCurrent(sesi);

        repository = new InMemoryUserRepository();
        repository.save(new User(0, "budi", "Budi", "hash", "foto.png", Role.USER));
        budi = repository.findByUsername("budi").orElseThrow();
        authSession = new AuthSession(repository);
    }

    @AfterEach
    void bersihkan() {
        VaadinSession.setCurrent(null);
    }

    @Test
    void kunciLoggedOutTetap() {
        assertEquals("cashflow.loggedOut", AuthSession.LOGGED_OUT_KEY);
    }

    // ---------- login ----------

    @Test
    void loginDenganPenggunaNullDitolak() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> authSession.login(null));
        assertEquals("Pengguna login tidak valid", e.getMessage());
    }

    @Test
    void loginDenganIdBelumValidDitolak() {
        User belumDisimpan = new User(0, "baru", "Baru", "hash", "foto.png", Role.USER);

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> authSession.login(belumDisimpan));
        assertEquals("Pengguna login tidak valid", e.getMessage());
    }

    @Test
    void loginTanpaSesiVaadinDitolak() {
        VaadinSession.setCurrent(null);

        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> authSession.login(budi));
        assertEquals("Sesi Vaadin tidak tersedia", e.getMessage());
    }

    @Test
    void loginMenyimpanIdDanMenandaiBelumKeluar() {
        authSession.login(budi);

        assertEquals(budi.getId(), penyimpanan.get(KUNCI_USER_ID));
        assertEquals(Boolean.FALSE, penyimpanan.get(AuthSession.LOGGED_OUT_KEY));
    }

    // ---------- currentUser ----------

    @Test
    void currentUserKosongTanpaSesiVaadin() {
        VaadinSession.setCurrent(null);

        assertFalse(authSession.currentUser().isPresent());
    }

    @Test
    void currentUserKosongKetikaSudahLogout() {
        penyimpanan.put(KUNCI_USER_ID, budi.getId());
        penyimpanan.put(AuthSession.LOGGED_OUT_KEY, Boolean.TRUE);

        assertFalse(authSession.currentUser().isPresent());
    }

    @Test
    void currentUserKosongKetikaBelumAdaId() {
        assertFalse(authSession.currentUser().isPresent());
    }

    @Test
    void currentUserKosongKetikaIdBukanInteger() {
        penyimpanan.put(KUNCI_USER_ID, "bukan-angka");
        assertFalse(authSession.currentUser().isPresent());

        penyimpanan.put(KUNCI_USER_ID, 1L);
        assertFalse(authSession.currentUser().isPresent());
    }

    @Test
    void currentUserKosongKetikaPenggunaTidakAdaDiRepository() {
        penyimpanan.put(KUNCI_USER_ID, 999);

        assertFalse(authSession.currentUser().isPresent());
    }

    @Test
    void currentUserMengembalikanPenggunaSetelahLogin() {
        authSession.login(budi);

        Optional<User> hasil = authSession.currentUser();

        assertTrue(hasil.isPresent());
        assertEquals("budi", hasil.get().getUsername());
    }

    // ---------- logout ----------

    @Test
    void logoutTanpaSesiVaadinTidakMelakukanApaApa() {
        VaadinSession.setCurrent(null);

        authSession.logout();

        assertTrue(penyimpanan.isEmpty());
    }

    @Test
    void logoutMenghapusIdDanMenandaiKeluar() {
        authSession.login(budi);

        authSession.logout();

        assertNull(penyimpanan.get(KUNCI_USER_ID));
        assertEquals(Boolean.TRUE, penyimpanan.get(AuthSession.LOGGED_OUT_KEY));
        assertFalse(authSession.currentUser().isPresent());
    }

    @Test
    void bisaLoginLagiSetelahLogout() {
        authSession.login(budi);
        authSession.logout();

        authSession.login(budi);

        assertTrue(authSession.currentUser().isPresent());
    }
}