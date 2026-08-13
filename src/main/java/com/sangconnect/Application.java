// package com.sangconnect;

// import com.vaadin.flow.component.page.AppShellConfigurator;
// import com.vaadin.flow.server.PWA;
// import com.vaadin.flow.theme.Theme;
// import org.springframework.boot.SpringApplication;
// import org.springframework.boot.autoconfigure.SpringBootApplication;
// import org.springframework.scheduling.annotation.EnableAsync;

// @SpringBootApplication
// @EnableAsync
// @Theme("sangconnect")
// @PWA(name = "SangConnect", shortName = "SangConnect",
//         iconPath = "icons/icon-512.png")
// public class Application implements AppShellConfigurator {
//     public static void main(String[] args) {
//         SpringApplication.run(Application.class, args);
//     }
// }

package com.sangconnect;

import com.vaadin.flow.component.page.AppShellConfigurator;
import com.vaadin.flow.server.PWA;
import com.vaadin.flow.theme.Theme;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
@Theme("sangconnect")
@PWA(
    name = "SangConnect",
    shortName = "SangConnect",
    iconPath = "icons/android-chrome-512x512.png",
    offlinePath = "offline.html",
    offlineResources = { "images/offline.png" }
)
public class Application implements AppShellConfigurator {

    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}