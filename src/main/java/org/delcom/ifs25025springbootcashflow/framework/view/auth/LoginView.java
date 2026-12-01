package org.delcom.ifs25025springbootcashflow.framework.view.auth;

import org.delcom.ifs25025springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs25025springbootcashflow.framework.auth.AuthSession;
import org.delcom.ifs25025springbootcashflow.usecase.AuthUseCase;
import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;

@Route("login")
@PageTitle("Masuk | Cashflow")
public class LoginView extends VerticalLayout implements BeforeEnterObserver {

    private final AuthUseCase authUseCase;
    private final AuthSession authSession;

    public LoginView(AuthUseCase authUseCase, AuthSession authSession) {
        this.authUseCase = authUseCase;
        this.authSession = authSession;

        setSizeFull();
        addClassName("auth-view");
        getElement().setAttribute("role", "main");
        setAlignItems(Alignment.CENTER);
        setJustifyContentMode(JustifyContentMode.CENTER);

        TextField usernameField = new TextField("Username");
        usernameField.setRequired(true);
        usernameField.setId("login-username");
        usernameField.setWidthFull();

        PasswordField passwordField = new PasswordField("Password");
        passwordField.setRequired(true);
        passwordField.setId("login-password");
        passwordField.setWidthFull();

        Button loginButton = new Button("Masuk");
        loginButton.setId("login-submit");
        loginButton.addClassNames("cursor-pointer", "auth-button");
        loginButton.setWidthFull();
        loginButton.addClickListener(event ->
                login(usernameField.getValue(), passwordField.getValue()));
        loginButton.addClickShortcut(Key.ENTER);

        Anchor registerLink = new Anchor("register", "Belum punya akun? Daftar");
        registerLink.addClassName("auth-link");

        Icon walletIcon = VaadinIcon.WALLET.create();
        walletIcon.getElement().setAttribute("aria-hidden", "true");
        Div logo = new Div(walletIcon);
        logo.addClassName("auth-logo");

        H1 title = new H1("Cashflow");
        title.addClassName("auth-title");
        Paragraph subtitle = new Paragraph("Masuk untuk mengelola keuangan Anda.");
        subtitle.addClassName("auth-subtitle");

        Div card = new Div(
                logo,
                title,
                subtitle,
                usernameField,
                passwordField,
                loginButton,
                registerLink);
        card.addClassName("auth-card");

        add(card);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (authSession.currentUser().isPresent()) {
            event.forwardTo("");
        }
    }

    private void login(String username, String password) {
        try {
            authSession.login(authUseCase.login(username, password));
            UI.getCurrent().navigate("");
        } catch (DomainException exception) {
            Notification.show(exception.getMessage());
        }
    }
}