package rpg;

import java.io.IOException;
import java.net.URI;

import org.glassfish.grizzly.http.server.HttpServer;
import org.glassfish.grizzly.threadpool.ThreadPoolConfig;
import org.glassfish.jersey.grizzly2.httpserver.GrizzlyHttpServerFactory;

import rpg.config.ApplicationContext;

public class Main {
    public static void main(String[] args) throws IOException {
        String port = System.getenv().getOrDefault("PORT", "8080");
        URI uri = URI.create("http://127.0.0.1:" + port + "/");
        var server = start(uri);

        System.out.println("API RPG disponible sur " + uri);
        System.out.println("Appuyer sur Enter pour arreter le serveur");

        // garder le serveur ouvert
        try {
            System.in.read();
        } finally {
            server.shutdownNow();
        }
    }

    public static HttpServer start(URI uri) throws IOException {
        var server = GrizzlyHttpServerFactory.createHttpServer(
                uri, ApplicationContext.create(), false);

        // une requete a la fois pour eviter de donner la derniere place deux fois
        var transport = server.getListeners().iterator().next().getTransport();
        transport.setWorkerThreadPoolConfig(ThreadPoolConfig.defaultConfig()
                .setCorePoolSize(1).setMaxPoolSize(1));

        server.start();
        return server;
    }
}