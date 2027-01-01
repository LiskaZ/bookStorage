package bookstore.testutil;

import bookstore.isbn.OpenLibraryJSONQuery;
import com.sun.net.httpserver.HttpServer;

import java.lang.reflect.Field;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/** Answers ISBN queries on this computer, so the tests need no internet connection. */
public class FakeOpenLibrary implements AutoCloseable {

    private final HttpServer server;
    private final Map<String, String> answers = new HashMap<>();
    private final Field urlPrefix;
    private final Object originalUrlPrefix;

    public FakeOpenLibrary() throws Exception {
        server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        server.createContext("/", exchange -> {
            // the real server also accepts several slashes in a row; getPath() would take "//isbn" for a host name
            String answer = answers.get(exchange.getRequestURI().toString().replaceAll("/+", "/"));
            byte[] body = (answer == null ? "" : answer).getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(answer == null ? 404 : 200, body.length == 0 ? -1 : body.length);
            exchange.getResponseBody().write(body);
            exchange.close();
        });
        server.start();

        urlPrefix = OpenLibraryJSONQuery.class.getDeclaredField("URL_PREFIX");
        urlPrefix.setAccessible(true);
        originalUrlPrefix = urlPrefix.get(null);
        urlPrefix.set(null, "http://" + server.getAddress().getHostString() + ":" + server.getAddress().getPort() + "/");
    }

    public void answer(String path, String json) {
        answers.put(path, json);
    }

    @Override
    public void close() throws Exception {
        urlPrefix.set(null, originalUrlPrefix);
        server.stop(0);
    }
}
