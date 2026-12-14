package br.mcc.site;

import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStream;
import java.net.InetSocketAddress;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

public class App implements HttpHandler {
    private String tipoDoArquivo(String caminho) {
        if (caminho.endsWith(".html")) return "text/html; charset=utf-8";
        if (caminho.endsWith(".css")) return "text/css; charset=utf-8";
        if (caminho.endsWith(".js")) return "text/javascript; charset=utf-8";
        if (caminho.endsWith(".png")) return "image/png";
        return null;
    }

    @Override
    public void handle(HttpExchange troca) throws IOException {
        String caminho = troca.getRequestURI().getPath();
        if (caminho.equals("/")) {
            caminho = "/index.html";
        }
        String tipo = tipoDoArquivo(caminho);
        try (troca) {
            if (tipo == null || caminho.contains("..")) {
                troca.sendResponseHeaders(404, -1);
                return;
            }
            try (InputStream arquivo = App.class.getResourceAsStream("/web" + caminho)) {
                if (arquivo == null) {
                    troca.sendResponseHeaders(404, -1);
                    return;
                }
                byte[] dados = arquivo.readAllBytes();
                troca.getResponseHeaders().set("Content-Type", tipo);
                troca.sendResponseHeaders(200, dados.length);
                troca.getResponseBody().write(dados);
            }
        }
    }

    public static void main(String[] args) throws IOException {
        ApiCampeonato api = new ApiCampeonato(new LeitorMcc().lerLocal());
        HttpServer servidor = HttpServer.create(new InetSocketAddress(8080), 0);
        servidor.createContext("/api/campeonato", api);
        servidor.createContext("/", new App());
        servidor.start();
        System.out.println("Site em http://localhost:8080");
        System.out.println("Resultados em http://localhost:8080/api/campeonato");
    }
}
