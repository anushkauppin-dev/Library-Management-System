import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Connects index.html to the Java classes, using the web server built into the JDK
 * (nothing to install).
 *
 * Run it from the java folder:
 *     javac *.java
 *     java LibraryServer
 * then open http://localhost:8080 in your browser.
 *
 * The page calls these URLs with fetch():
 *     GET  /api/state     -> books, members, loans, activity log, rules (JSON)
 *     POST /api/issue     memberId, bookId, issueDate
 *     POST /api/return    loanId, returnDate
 *     POST /api/books     title, author, genre, copies
 *     POST /api/members   name, type
 */
public class LibraryServer {
    private static final int PORT = 8080;
    private static final Library library = Library.withSampleData();

    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress("localhost", PORT), 0);

        server.createContext("/", LibraryServer::servePage);
        server.createContext("/api/state", ex -> sendJson(ex, 200, stateJson()));

        server.createContext("/api/issue", ex -> handleAction(ex, form ->
                library.issueBook(form.get("memberId"), form.get("bookId"), form.getDate("issueDate"))));

        server.createContext("/api/return", ex -> handleAction(ex, form ->
                library.returnBook(form.getInt("loanId"), form.getDate("returnDate"))));

        server.createContext("/api/books", ex -> handleAction(ex, form -> {
            Book book = library.addBook(form.get("title"), form.get("author"), form.get("genre"), form.getInt("copies"));
            return "Added \"" + book.getTitle() + "\" as " + book.getBookId() + ".";
        }));

        server.createContext("/api/members", ex -> handleAction(ex, form -> {
            LibraryUser member = library.addMember(form.get("name"), form.get("type"));
            return "Added " + member.getUserType() + " " + member.getName() + " (" + member.getMemberId() + ").";
        }));

        server.start();
        System.out.println("Athenaeum server is running. Open http://localhost:" + PORT);
        System.out.println("Press Ctrl+C to stop.");
    }

    // ---------------- request handling ----------------

    /** Runs one library action and replies with its message plus the new state. */
    private static void handleAction(HttpExchange ex, Function<Form, String> action) throws IOException {
        if (!"POST".equals(ex.getRequestMethod())) {
            sendJson(ex, 405, "{\"ok\":false,\"message\":\"Use POST\"}");
            return;
        }
        try {
            String message = action.apply(readForm(ex));
            sendJson(ex, 200, "{\"ok\":true,\"message\":" + q(message) + ",\"state\":" + stateJson() + "}");
        } catch (LibraryException e) {
            // A broken library rule: send the message so the page can show it
            sendJson(ex, 400, "{\"ok\":false,\"message\":" + q(e.getMessage()) + "}");
        } catch (RuntimeException e) {
            e.printStackTrace();
            sendJson(ex, 500, "{\"ok\":false,\"message\":" + q("Server error: " + e) + "}");
        }
    }

    private static void servePage(HttpExchange ex) throws IOException {
        if (!ex.getRequestURI().getPath().equals("/")) {
            send(ex, 404, "text/plain; charset=utf-8", "Not found");
            return;
        }
        // index.html sits next to the java folder (or inside it)
        Path page = Files.exists(Path.of("index.html")) ? Path.of("index.html") : Path.of("..", "index.html");
        if (!Files.exists(page)) {
            send(ex, 500, "text/plain; charset=utf-8", "index.html not found. Start the server from the java folder.");
            return;
        }
        send(ex, 200, "text/html; charset=utf-8", Files.readString(page));
    }

    /** The fields of a submitted form. get() fails with a clear message if a field is missing. */
    private static class Form {
        private final Map<String, String> values = new HashMap<>();

        String get(String key) {
            String value = values.get(key);
            if (value == null || value.isBlank()) {
                throw new LibraryException("Missing field: " + key);
            }
            return value.trim();
        }

        int getInt(String key) {
            try {
                return Integer.parseInt(get(key));
            } catch (NumberFormatException e) {
                throw new LibraryException(key + " must be a number.");
            }
        }

        LocalDate getDate(String key) {
            try {
                return LocalDate.parse(get(key));
            } catch (DateTimeParseException e) {
                throw new LibraryException(key + " must be a date like 2026-12-06.");
            }
        }
    }

    /** Reads a body like "memberId=S101&bookId=B105". */
    private static Form readForm(HttpExchange ex) throws IOException {
        String body = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        Form form = new Form();
        for (String pair : body.split("&")) {
            if (pair.isEmpty()) continue;
            String[] kv = pair.split("=", 2);
            form.values.put(URLDecoder.decode(kv[0], StandardCharsets.UTF_8),
                    kv.length > 1 ? URLDecoder.decode(kv[1], StandardCharsets.UTF_8) : "");
        }
        return form;
    }

    // ---------------- JSON output ----------------

    private static String stateJson() {
        String books = library.getBooks().stream().map(b -> "{"
                + "\"id\":" + q(b.getBookId())
                + ",\"title\":" + q(b.getTitle())
                + ",\"author\":" + q(b.getAuthor())
                + ",\"genre\":" + q(b.getGenre())
                + ",\"total\":" + b.getTotalCopies()
                + ",\"available\":" + b.getAvailableCopies()
                + "}").collect(Collectors.joining(",", "[", "]"));

        String members = library.getMembers().stream().map(m -> "{"
                + "\"id\":" + q(m.getMemberId())
                + ",\"name\":" + q(m.getName())
                + ",\"type\":" + q(m.getUserType())
                + ",\"maxBooks\":" + m.getMaxBooks()
                + ",\"loanDays\":" + m.getLoanDays()
                + ",\"finePerDay\":" + m.getFinePerDay()
                + ",\"finesPaid\":" + m.getFinesPaid()
                + ",\"borrowed\":" + m.getBorrowedBooks().stream()
                        .map(b -> q(b.getBookId())).collect(Collectors.joining(",", "[", "]"))
                + "}").collect(Collectors.joining(",", "[", "]"));

        String loans = library.getLoans().stream().map(l -> "{"
                + "\"id\":" + l.getLoanId()
                + ",\"memberId\":" + q(l.getMember().getMemberId())
                + ",\"bookId\":" + q(l.getBook().getBookId())
                + ",\"issued\":" + q(l.getIssueDate().toString())
                + ",\"due\":" + q(l.getDueDate().toString())
                + "}").collect(Collectors.joining(",", "[", "]"));

        String log = library.getActivityLog().stream().map(a -> "{"
                + "\"date\":" + q(a.date.toString())
                + ",\"kind\":" + q(a.kind)
                + ",\"text\":" + q(a.text)
                + "}").collect(Collectors.joining(",", "[", "]"));

        // Borrowing rules, read straight from each subclass
        List<LibraryUser> types = List.of(new Student("", ""), new ResearchScholar("", ""), new Faculty("", ""));
        String rules = types.stream().map(u -> "{"
                + "\"type\":" + q(u.getUserType())
                + ",\"maxBooks\":" + u.getMaxBooks()
                + ",\"loanDays\":" + u.getLoanDays()
                + ",\"finePerDay\":" + u.getFinePerDay()
                + "}").collect(Collectors.joining(",", "[", "]"));

        return "{\"books\":" + books + ",\"members\":" + members + ",\"loans\":" + loans
                + ",\"log\":" + log + ",\"rules\":" + rules + "}";
    }

    /** Turns text into a JSON string with quotes and escapes. */
    private static String q(String s) {
        StringBuilder sb = new StringBuilder("\"");
        for (char c : s.toCharArray()) {
            switch (c) {
                case '"':  sb.append("\\\""); break;
                case '\\': sb.append("\\\\"); break;
                case '\n': sb.append("\\n"); break;
                case '\r': sb.append("\\r"); break;
                case '\t': sb.append("\\t"); break;
                default:
                    if (c < 0x20) sb.append(String.format("\\u%04x", (int) c));
                    else sb.append(c);
            }
        }
        return sb.append('"').toString();
    }

    private static void sendJson(HttpExchange ex, int status, String json) throws IOException {
        send(ex, status, "application/json; charset=utf-8", json);
    }

    private static void send(HttpExchange ex, int status, String contentType, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", contentType);
        // Lets the page also work when opened from VS Code Live Server
        ex.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        ex.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(bytes);
        }
    }
}
