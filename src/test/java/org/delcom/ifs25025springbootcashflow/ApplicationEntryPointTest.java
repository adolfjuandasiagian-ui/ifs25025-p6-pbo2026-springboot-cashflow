package org.delcom.ifs25025springbootcashflow;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;

import com.vaadin.flow.server.AppShellSettings;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.boot.SpringApplication;

class ApplicationEntryPointTest {

    @Test
    void mainMemuatDotEnvLaluMenjalankanSpring() {
        String[] argumen = {"--spring.main.banner-mode=off"};

        try (MockedStatic<DotEnv> dotEnv = mockStatic(DotEnv.class);
                MockedStatic<SpringApplication> spring = mockStatic(SpringApplication.class)) {
            Ifs25025P6Pbo2026SpringbootCashflowApplication.main(argumen);

            dotEnv.verify(DotEnv::load);
            spring.verify(() -> SpringApplication.run(
                    Ifs25025P6Pbo2026SpringbootCashflowApplication.class, argumen));
        }
    }

    @Test
    void configurePageMengaturJudulDanFaviconKosong() {
        AppShellSettings pengaturan = mock(AppShellSettings.class);

        new Ifs25025P6Pbo2026SpringbootCashflowApplication().configurePage(pengaturan);

        verify(pengaturan).setPageTitle("Cashflow");
        verify(pengaturan).addLink("icon", "data:,");
    }
}