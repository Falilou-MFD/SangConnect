// package com.sangconnect.views;

// import com.vaadin.flow.component.login.LoginOverlay;
// import com.vaadin.flow.router.BeforeEnterEvent;
// import com.vaadin.flow.router.BeforeEnterObserver;
// import com.vaadin.flow.router.PageTitle;
// import com.vaadin.flow.router.Route;
// import com.vaadin.flow.server.auth.AnonymousAllowed;

// @Route("login")
// @PageTitle("Connexion | SangConnect")
// @AnonymousAllowed
// public class LoginView extends LoginOverlay implements BeforeEnterObserver {

//     public LoginView() {
//         setTitle("SangConnect");
//         setDescription("Connectez-vous avec votre numéro de donneur ou votre identifiant.");
//         setForgotPasswordButtonVisible(false);
//         setLogo("images/favicon-32x32.png");
//         setOpened(true);
//         setAction("login");
//     }

//     @Override
//     public void beforeEnter(BeforeEnterEvent event) {
//         if (event.getLocation().getQueryParameters().getParameters().containsKey("error")) {
//             setError(true);
//         }
//     }
// }


package com.sangconnect.views;

import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.login.LoginForm;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

@Route("login")
@PageTitle("Connexion | SangConnect")
@AnonymousAllowed
public class LoginView extends VerticalLayout implements BeforeEnterObserver {

    private final LoginForm login = new LoginForm();

    public LoginView() {
        setSizeFull();
        setAlignItems(FlexComponent.Alignment.CENTER);
        setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);

        Image logo = new Image("images/favicon-32x32.png", "SangConnect Logo");

        login.setAction("login");
        login.setForgotPasswordButtonVisible(false);

        add(logo, login);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (event.getLocation().getQueryParameters().getParameters().containsKey("error")) {
            login.setError(true);
        }
    }
}