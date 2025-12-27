import com.sun.net.httpserver.*;
import java.io.*;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;

public class Main {
    public static void main(String[] args) throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress(8000), 0);
        System.out.println("Server running at http://localhost:8000");

        server.createContext("/", Main::serveIndex);
        server.createContext("/style.css", Main::serveCSS);
        server.createContext("/predict", Main::handlePrediction);

        server.setExecutor(null);
        server.start();
    }

    // Serve index.html
    static void serveIndex(HttpExchange exchange) throws IOException {
        byte[] response = Files.readAllBytes(Paths.get("index.html"));
        exchange.getResponseHeaders().set("Content-Type", "text/html");
        exchange.sendResponseHeaders(200, response.length);
        OutputStream os = exchange.getResponseBody();
        os.write(response);
        os.close();
    }

    // Serve style.css
    static void serveCSS(HttpExchange exchange) throws IOException {
        byte[] response = Files.readAllBytes(Paths.get("style.css"));
        exchange.getResponseHeaders().set("Content-Type", "text/css");
        exchange.sendResponseHeaders(200, response.length);
        OutputStream os = exchange.getResponseBody();
        os.write(response);
        os.close();
    }

    // Handle prediction
    static void handlePrediction(HttpExchange exchange) throws IOException {
        if (!exchange.getRequestMethod().equalsIgnoreCase("POST")) {
            exchange.sendResponseHeaders(405, -1); // Method Not Allowed
            return;
        }

        InputStreamReader isr = new InputStreamReader(exchange.getRequestBody(), "utf-8");
        BufferedReader br = new BufferedReader(isr);
        StringBuilder buf = new StringBuilder();
        String line;
        while ((line = br.readLine()) != null) {
            buf.append(line);
        }

        Map<String, String> params = parseFormData(buf.toString());

        String name = params.get("name");
        String age = params.get("age");
        String gender = params.get("gender");
        String symptoms = params.get("symptoms").toLowerCase();

        // Simple disease prediction logic
        String disease;
        if (symptoms.contains("fever") && symptoms.contains("cough")) {
            disease = "You may have Common Cold or Flu.";
        } else if (symptoms.contains("headache") && symptoms.contains("nausea")) {
            disease = "Possible sign of Migraine.";
        } else if (symptoms.contains("chest pain")) {
            disease = "Possible symptom of Heart issue — consult a doctor.";
        } else if (symptoms.contains("tired") || symptoms.contains("weakness")) {
            disease = "You might have Fatigue or Anemia.";
        } else {
            disease = "Symptoms not specific. Please consult a doctor.";
        }

        String html = "<html><body style='font-family:Arial;text-align:center;background:#f2f9ff;'>"
                + "<h1>🩺 Health Recommendation</h1>"
                + "<h3>Hello, " + name + " (" + gender + ", " + age + " years)</h3>"
                + "<p><b>Symptoms:</b> " + symptoms + "</p>"
                + "<h2 style='color:green'>" + disease + "</h2>"
                + "<a href='/'>Back to form</a>"
                + "</body></html>";

        byte[] response = html.getBytes();
        exchange.getResponseHeaders().set("Content-Type", "text/html");
        exchange.sendResponseHeaders(200, response.length);
        OutputStream os = exchange.getResponseBody();
        os.write(response);
        os.close();
    }

    // Parse POST form data
    static Map<String, String> parseFormData(String formData) throws UnsupportedEncodingException {
        Map<String, String> map = new HashMap<>();
        String[] pairs = formData.split("&");
        for (String pair : pairs) {
            String[] keyValue = pair.split("=");
            String key = URLDecoder.decode(keyValue[0], "UTF-8");
            String value = keyValue.length > 1 ? URLDecoder.decode(keyValue[1], "UTF-8") : "";
            map.put(key, value);
        }
        return map;
    }
}
