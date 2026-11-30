import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

/**
 * 標準ライブラリでWeb APIを呼び出すサンプル(学習用)
 * 呼び出し先: https://jsonplaceholder.typicode.com
 */
public class ApiClient {
    public static void main(String[] args) throws IOException, InterruptedException {
        HttpClient client = HttpClient.newHttpClient();

        // GET: 1件取得
        HttpRequest get = HttpRequest.newBuilder()
                .uri(URI.create("https://jsonplaceholder.typicode.com/posts/1"))
                .build();
        HttpResponse<String> getRes = client.send(get, HttpResponse.BodyHandlers.ofString());
        System.out.println(getRes.statusCode());
        System.out.println(getRes.body());

        // POST: 新規作成(JSONPlaceholderでは実際には保存されない)
        String json = """
                {"title": "hello", "body": "world", "userId": 1}
                """;
        HttpRequest post = HttpRequest.newBuilder()
                .uri(URI.create("https://jsonplaceholder.typicode.com/posts"))
                .header("Content-Type", "application/json; charset=UTF-8")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();
        HttpResponse<String> postRes = client.send(post, HttpResponse.BodyHandlers.ofString());
        System.out.println(postRes.statusCode());
        System.out.println(postRes.body());
    }
}
