import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * JDKのみで動くTODO API(学習用)
 *
 *   GET  /todos      一覧を取得する
 *   GET  /todos/{番号} 1件を取得する(番号は1から)
 *   POST /todos      追加する(本文はタイトルの文字列)
 */
public class TodoApi {

    // データはメモリ上に保持する(終了すると消える)
    private static final List<String> todos = new ArrayList<>();

    public static void main(String[] args) throws IOException {
        todos.add("Javaを学ぶ");

        // 自分のPCからのみ接続できるようにする
        HttpServer server = HttpServer.create(new InetSocketAddress("localhost", 8080), 0);
        // 既定の設定ではリクエストを1件ずつ処理する
        server.createContext("/todos", TodoApi::handle);
        server.start();

        System.out.println("起動しました: http://localhost:8080/todos");
    }

    private static void handle(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();

        if (path.equals("/todos")) {
            if (method.equals("GET")) {
                getAll(exchange);
            } else if (method.equals("POST")) {
                create(exchange);
            } else {
                send(exchange, 405, "{\"error\": \"method not allowed\"}");
            }
        } else if (path.startsWith("/todos/")) {
            if (method.equals("GET")) {
                getOne(exchange, path.substring("/todos/".length()));
            } else {
                send(exchange, 405, "{\"error\": \"method not allowed\"}");
            }
        } else {
            send(exchange, 404, "{\"error\": \"not found\"}");
        }
    }

    private static void getAll(HttpExchange exchange) throws IOException {
        List<String> items = new ArrayList<>();
        for (int i = 0; i < todos.size(); i++) {
            items.add(toJson(i + 1, todos.get(i)));
        }
        send(exchange, 200, "[" + String.join(",", items) + "]");
    }

    private static void getOne(HttpExchange exchange, String idText) throws IOException {
        int id;
        try {
            id = Integer.parseInt(idText);
        } catch (NumberFormatException e) {
            send(exchange, 400, "{\"error\": \"id must be a number\"}");
            return;
        }

        if (id < 1 || id > todos.size()) {
            send(exchange, 404, "{\"error\": \"not found\"}");
            return;
        }
        send(exchange, 200, toJson(id, todos.get(id - 1)));
    }

    private static void create(HttpExchange exchange) throws IOException {
        byte[] bytes = exchange.getRequestBody().readAllBytes();
        String title = new String(bytes, StandardCharsets.UTF_8).strip();

        if (title.isEmpty()) {
            send(exchange, 400, "{\"error\": \"title is required\"}");
            return;
        }
        todos.add(title);
        send(exchange, 201, toJson(todos.size(), title));
    }

    // 標準APIの範囲で書くため、JSONは文字列として組み立てる
    private static String toJson(int id, String title) {
        return "{\"id\": " + id + ", \"title\": \"" + escape(title) + "\"}";
    }

    private static String escape(String text) {
        StringBuilder result = new StringBuilder();
        for (char c : text.toCharArray()) {
            if (c == '"' || c == '\\') {
                result.append('\\').append(c);
            } else if (c < 0x20) {
                // 改行やタブなどの制御文字
                result.append(String.format("\\u%04x", (int) c));
            } else {
                result.append(c);
            }
        }
        return result.toString();
    }

    private static void send(HttpExchange exchange, int status, String json) throws IOException {
        byte[] body = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        exchange.sendResponseHeaders(status, body.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(body);
        }
    }
}
