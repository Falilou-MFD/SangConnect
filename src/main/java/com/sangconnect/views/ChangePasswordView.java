package com.sangconnect.views;

import com.sangconnect.config.CurrentUser;
import com.sangconnect.entity.User;
import com.sangconnect.repository.UserRepository;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.PermitAll;
import org.springframework.security.crypto.password.PasswordEncoder;

@Route("change-password")
@PageTitle("Changer mon mot de passe | SangConnect")
@PermitAll
public class ChangePasswordView extends VerticalLayout {

    public ChangePasswordView(CurrentUser currentUser, UserRepository userRepository, PasswordEncoder passwordEncoder) {
        User user = currentUser.get().orElse(null);
        if (user == null) {
            add(new Paragraph("Session invalide."));
            return;
        }

        add(new H1("Choisissez un nouveau mot de passe"));
        add(new Paragraph("Votre compte a été créé avec un mot de passe temporaire. " +
                "Vous devez le changer avant de continuer."));

        PasswordField current = new PasswordField("Mot de passe actuel");
        PasswordField next = new PasswordField("Nouveau mot de passe");
        PasswordField confirm = new PasswordField("Confirmer le nouveau mot de passe");
        add(current, next, confirm);

        Button submit = new Button("Valider", e -> {
            if (!passwordEncoder.matches(current.getValue(), user.getPasswordHash())) {
                Notification.show("Mot de passe actuel incorrect.");
                return;
            }
            if (next.getValue() == null || next.getValue().length() < 8) {
                Notification.show("Le nouveau mot de passe doit faire au moins 8 caractères.");
                return;
            }
            if (!next.getValue().equals(confirm.getValue())) {
                Notification.show("Les deux mots de passe ne correspondent pas.");
                return;
            }
            user.setPasswordHash(passwordEncoder.encode(next.getValue()));
            user.setMustChangePassword(false);
            userRepository.save(user);
            Notification.show("Mot de passe changé.");
            UI.getCurrent().getPage().executeJs("window.location.href='/'");
        });
        add(submit);
    }
}
