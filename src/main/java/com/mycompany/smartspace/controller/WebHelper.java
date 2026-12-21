package com.mycompany.smartspace.controller;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/**
 * Utility class providing shared cookie handling, HTML escaping, and error page rendering
 * for SmartSpace servlet controllers without using arrays.
 *
 * @author Paweł Kłosek
 * @version 5.1
 */
public final class WebHelper {

    /** Cookie storing the URL-encoded name of the last user who created a reservation. */
    public static final String COOKIE_LAST_USER = "smartspace_last_user";

    /** Cookie storing the URL-encoded identifier of the last reserved resource. */
    public static final String COOKIE_LAST_RESOURCE = "smartspace_last_resource";

    /** Cookie storing the last resource type category selected for filtering. */
    public static final String COOKIE_LAST_FILTER_TYPE = "smartspace_last_filter_type";

    /** Cookie storing the number of reservations created from the current browser. */
    public static final String COOKIE_BOOKING_COUNT = "smartspace_booking_count";

    /** Default cookie lifetime in seconds (7 days). */
    private static final int COOKIE_MAX_AGE_SECONDS = 7 * 24 * 60 * 60;

    /**
     * Private constructor preventing instantiation of this utility class.
     */
    private WebHelper() {}

    /**
     * Reads and URL-decodes the value of a named cookie from the incoming HTTP request.
     * Uses collections and Streams instead of arrays.
     *
     * @param request HTTP servlet request containing browser cookies.
     * @param name    Exact name of the cookie to look up.
     * @return Optional containing the decoded cookie value, or empty if not present.
     */
    public static Optional<String> readCookie(HttpServletRequest request, String name) {
        List<Cookie> cookies = Optional.ofNullable(request.getCookies())
                .map(Arrays::asList)
                .orElseGet(List::of);

        return cookies.stream()
                .filter(cookie -> name.equals(cookie.getName()))
                .map(Cookie::getValue)
                .filter(value -> value != null && !value.isEmpty())
                .map(value -> URLDecoder.decode(value, StandardCharsets.UTF_8))
                .findFirst();
    }

    /**
     * Creates and attaches a URL-encoded cookie to the HTTP response so that spaces, commas,
     * and non-ASCII characters are safely stored across all browsers.
     *
     * @param request  HTTP servlet request used to determine the cookie context path.
     * @param response HTTP servlet response receiving the cookie header.
     * @param name     Name of the cookie.
     * @param rawValue Plain-text value to encode and store.
     */
    public static void addEncodedCookie(
            HttpServletRequest request,
            HttpServletResponse response,
            String name,
            String rawValue) {
        String encodedValue = URLEncoder.encode(rawValue, StandardCharsets.UTF_8);
        Cookie cookie = new Cookie(name, encodedValue);
        cookie.setMaxAge(COOKIE_MAX_AGE_SECONDS);
        String contextPath = request.getContextPath();
        cookie.setPath((contextPath == null || contextPath.isEmpty()) ? "/" : contextPath);
        response.addCookie(cookie);
    }

    /**
     * Parses a non-negative integer booking count from the browser cookie.
     *
     * @param request HTTP servlet request containing browser cookies.
     * @return Stored booking count, or {@code 0} if missing or malformed.
     */
    public static int readBookingCount(HttpServletRequest request) {
        return readCookie(request, COOKIE_BOOKING_COUNT)
                .map(value -> {
                    try {
                        int parsed = Integer.parseInt(value);
                        return Math.max(parsed, 0);
                    } catch (NumberFormatException ex) {
                        return 0;
                    }
                })
                .orElse(0);
    }

    /**
     * Escapes special HTML characters to prevent markup corruption and injection.
     *
     * @param text Raw text value to escape; may be {@code null}.
     * @return HTML-safe string, or an empty string if {@code text} is {@code null}.
     */
    public static String escapeHtml(String text) {
        if (text == null) {
            return "";
        }
        return text.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    /**
     * Writes a formatted HTML error page informing the client about missing parameters,
     * invalid input formats, or business exceptions thrown by the model.
     *
     * @param request    HTTP servlet request used to read current cookie context.
     * @param response   HTTP servlet response to write the HTML page to.
     * @param statusCode HTTP status code to set on the response (e.g., 400 or 409).
     * @param title      Short heading describing the category of error.
     * @param details    List of detailed human-readable error messages.
     * @throws IOException When writing the HTML response fails.
     */
    public static void writeErrorPage(
            HttpServletRequest request,
            HttpServletResponse response,
            int statusCode,
            String title,
            List<String> details) throws IOException {
        response.setStatus(statusCode);
        response.setContentType("text/html;charset=UTF-8");

        String lastUser = readCookie(request, COOKIE_LAST_USER).orElse("None");
        String lastResource = readCookie(request, COOKIE_LAST_RESOURCE).orElse("None");
        int bookingCount = readBookingCount(request);

        try (PrintWriter out = response.getWriter()) {
            out.println("<!DOCTYPE html>");
            out.println("<html lang=\"en\">");
            out.println("<head>");
            out.println("    <meta charset=\"UTF-8\">");
            out.println("    <title>SmartSpace - " + escapeHtml(title) + "</title>");
            out.println("    <style>");
            out.println("        body { font-family: Arial, sans-serif; max-width: 760px; margin: 32px auto; padding: 0 16px; color: #222; }");
            out.println("        .error-box { border: 1px solid #d9534f; background-color: #fdf2f2; border-radius: 6px; padding: 16px; }");
            out.println("        .error-box h1 { color: #b52b27; margin-top: 0; font-size: 1.4em; }");
            out.println("        .cookie-box { border: 1px solid #b8d0e6; background-color: #f3f8fc; border-radius: 6px; padding: 12px 16px; margin-top: 16px; }");
            out.println("        .nav { margin-top: 18px; }");
            out.println("        .nav a { margin-right: 16px; }");
            out.println("    </style>");
            out.println("</head>");
            out.println("<body>");
            out.println("    <div class=\"error-box\">");
            out.println("        <h1>" + escapeHtml(title) + "</h1>");
            out.println("        <ul>");
            for (String detail : details) {
                out.println("            <li>" + escapeHtml(detail) + "</li>");
            }
            out.println("        </ul>");
            out.println("    </div>");
            out.println("    <div class=\"cookie-box\">");
            out.println("        <strong>Your Browser Cookie Info:</strong>");
            out.println("        Last user: <em>" + escapeHtml(lastUser) + "</em> |");
            out.println("        Last resource: <em>" + escapeHtml(lastResource) + "</em> |");
            out.println("        Bookings from this browser: <em>" + bookingCount + "</em>");
            out.println("    </div>");
            out.println("    <div class=\"nav\">");
            out.println("        <a href=\"index.html\">Back to Reservation Form</a>");
            out.println("        <a href=\"reservations\">View All Reservations</a>");
            out.println("    </div>");
            out.println("</body>");
            out.println("</html>");
        }
    }
}
