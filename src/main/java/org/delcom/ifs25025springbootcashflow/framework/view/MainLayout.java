package org.delcom.ifs25025springbootcashflow.framework.view;

import org.delcom.ifs25025springbootcashflow.framework.auth.AuthSession;
import org.delcom.ifs25025springbootcashflow.framework.view.auth.LoginView;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.RouterLink;
import org.delcom.ifs25025springbootcashflow.domain.entity.Role;

public class MainLayout extends AppLayout implements BeforeEnterObserver {

    private final AuthSession authSession;

    public MainLayout(AuthSession authSession) {
        this.authSession = authSession;

        Button logoutButton = new Button(VaadinIcon.SIGN_OUT.create(), event -> {
            authSession.logout();
            UI.getCurrent().navigate("login");
        });
        logoutButton.setText("Keluar");
        logoutButton.addClassNames("cursor-pointer", "logout-button");

        H1 brand = new H1("Cashflow");
        brand.addClassName("app-brand");

        HorizontalLayout nav = new HorizontalLayout(
                createNavLink("Ringkasan", VaadinIcon.DASHBOARD, FinanceView.class),
                createNavLink("Profil", VaadinIcon.USER, ProfileView.class));
        nav.addClassName("nav-menu");
        nav.setSpacing(false);
        nav.setDefaultVerticalComponentAlignment(HorizontalLayout.Alignment.CENTER);

        authSession.currentUser().ifPresent(user -> {
            if (user.getRole() == Role.ADMIN) {
                nav.add(
                        createNavLink("Pengguna", VaadinIcon.USERS, UsersView.class),
                        createNavLink("Transaksi pengguna", VaadinIcon.LIST, UserTransactionsView.class));
            }
        });

        HorizontalLayout header = new HorizontalLayout(brand, nav, logoutButton);
        header.addClassName("app-header");
        header.setWidthFull();
        header.setSpacing(false);
        header.setPadding(false);
        header.setDefaultVerticalComponentAlignment(HorizontalLayout.Alignment.CENTER);
        header.expand(nav);

        addToNavbar(header);
    }

    private RouterLink createNavLink(String text, VaadinIcon icon, Class<? extends Component> target) {
        RouterLink link = new RouterLink(text, target);
        link.addClassName("nav-link");
        link.addComponentAsFirst(icon.create());
        return link;
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (authSession.currentUser().isEmpty()) {
            event.rerouteTo(LoginView.class);
        }
    }
}