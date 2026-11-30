package org.delcom.ifs25025springbootcashflow;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import com.vaadin.flow.component.dependency.StyleSheet;
import com.vaadin.flow.component.page.AppShellConfigurator;
import com.vaadin.flow.component.page.Meta;
import com.vaadin.flow.component.page.Push;
import com.vaadin.flow.server.AppShellSettings;
import com.vaadin.flow.theme.lumo.Lumo;

@SpringBootApplication
@Push
@StyleSheet(Lumo.STYLESHEET)
@StyleSheet("/styles.css")
@Meta(name = "description", content = "Cashflow: aplikasi pencatat keuangan pribadi dengan bantuan AI.")
public class Ifs25025P6Pbo2026SpringbootCashflowApplication
        implements AppShellConfigurator {

    public static void main(String[] args) {
        DotEnv.load();
        SpringApplication.run(Ifs25025P6Pbo2026SpringbootCashflowApplication.class, args);
    }

    @Override
    public void configurePage(AppShellSettings settings) {
        settings.setPageTitle("Cashflow");
        // Favicon kosong: mencegah request /favicon.ico yang 404
        settings.addLink("icon", "data:,");
    }
}