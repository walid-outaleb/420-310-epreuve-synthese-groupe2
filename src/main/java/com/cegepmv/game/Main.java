package com.cegepmv.game;

import com.cegepmv.game.config.ApplicationContext;
import com.cegepmv.game.player.infrastructure.Argon2idPasswordHasher;
import java.net.URI;
import org.glassfish.jersey.grizzly2.httpserver.GrizzlyHttpServerFactory;

public class Main {

    private static final String DEFAULT_PORT = "8080";

    public static void main(String[] args) {
        URI baseUri = URI.create("http://127.0.0.1:" + port() + "/");
        GrizzlyHttpServerFactory.createHttpServer(baseUri, ApplicationContext.createResourceConfig(new Argon2idPasswordHasher()));
        System.out.printf("API RPG démarrée sur %s%n", baseUri);
    }

    private static String port() {
        String port = System.getenv("PORT");
        return port == null || port.isBlank() ? DEFAULT_PORT : port;
    }
}
