package com.mycompany.smartspace.controller;

import com.mycompany.smartspace.model.Reservation;
import com.mycompany.smartspace.model.ResourceType;
import com.mycompany.smartspace.model.SpaceManager;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import lombok.extern.java.Log;

/**
 * Servlet controller displaying all or filtered reservations in an HTML table.
 * Handles GET and POST identically, validates filter parameters, displays browser cookies,
 * highlights bookings belonging to the last cookie-stored user, and supports reapplying
 * a cookie-stored resource category filter.
 *
 * @author Paweł Kłosek
 * @version 5.1
 */
@Log
@WebServlet("/reservations")
public class ReservationsServlet extends HttpServlet {

    /**
     * Constructs ReservationsServlet.
     */
    public ReservationsServlet() {}

    /**
     * Handles HTTP GET requests by delegating to {@link #processRequest}.
     *
     * @param request  HTTP servlet request with optional query, resourceType, and useSavedFilter parameters.
     * @param response HTTP servlet response returning the rendered HTML page.
     * @throws ServletException When a servlet-specific error occurs.
     * @throws IOException      When an I/O error occurs.
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }

    /**
     * Handles HTTP POST requests by delegating to {@link #processRequest}.
     *
     * @param request  HTTP servlet request.
     * @param response HTTP servlet response.
     * @throws ServletException When a servlet-specific error occurs.
     * @throws IOException      When an I/O error occurs.
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }

    /**
     * Retrieves reservations from {@link SpaceManager}, applies query or cookie-based category filters,
     * updates the preferred filter cookie, and writes an HTML table view to the response.
     *
     * @param request  HTTP servlet request.
     * @param response HTTP servlet response.
     * @throws IOException When writing the HTML response fails.
     */
    private void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        SpaceManager manager = (SpaceManager) getServletContext()
                .getAttribute(SpaceManagerContextListener.SPACE_MANAGER_ATTR);

        if (manager == null) {
            log.severe("SpaceManager model is not initialized in ServletContext.");
            WebHelper.writeErrorPage(
                    request,
                    response,
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Application Initialization Error",
                    List.of("The shared SpaceManager model is currently unavailable."));
            return;
        }

        String query = request.getParameter("query");
        String rawType = request.getParameter("resourceType");
        boolean useSavedFilter = "true".equalsIgnoreCase(request.getParameter("useSavedFilter"));

        Optional<String> lastUserOpt = WebHelper.readCookie(request, WebHelper.COOKIE_LAST_USER);
        Optional<String> lastResourceOpt = WebHelper.readCookie(request, WebHelper.COOKIE_LAST_RESOURCE);
        Optional<String> savedFilterCookieOpt = WebHelper.readCookie(request, WebHelper.COOKIE_LAST_FILTER_TYPE);
        int bookingCount = WebHelper.readBookingCount(request);

        ResourceType typeFilter = null;
        if (rawType != null && !rawType.isBlank()) {
            try {
                typeFilter = ResourceType.valueOf(rawType.trim().toUpperCase());
                WebHelper.addEncodedCookie(request, response, WebHelper.COOKIE_LAST_FILTER_TYPE, typeFilter.name());
                savedFilterCookieOpt = Optional.of(typeFilter.name());
            } catch (IllegalArgumentException ex) {
                String allowedTypes = Stream.of(ResourceType.values())
                        .map(Enum::name)
                        .collect(Collectors.joining(", "));
                log.warning("Invalid resourceType filter parameter: " + rawType);
                WebHelper.writeErrorPage(
                        request,
                        response,
                        HttpServletResponse.SC_BAD_REQUEST,
                        "Invalid Filter Parameter",
                        List.of("Invalid resourceType value: '" + rawType
                                + "'. Allowed values: " + allowedTypes + ", or leave empty for all categories."));
                return;
            }
        } else if (useSavedFilter && savedFilterCookieOpt.isPresent()) {
            try {
                typeFilter = ResourceType.valueOf(savedFilterCookieOpt.get().trim().toUpperCase());
            } catch (IllegalArgumentException ex) {
                log.warning("Ignoring malformed saved filter cookie value: " + savedFilterCookieOpt.get());
            }
        }

        List<Reservation> reservations = (query == null && typeFilter == null)
                ? manager.getReservations()
                : manager.filterReservations(query, typeFilter);

        log.info("Serving " + reservations.size() + " reservation(s).");

        String lastUser = lastUserOpt.orElse("None");
        String lastResource = lastResourceOpt.orElse("None");
        String savedFilterDisplay = savedFilterCookieOpt
                .map(this::resolveDisplayName)
                .orElse("None");

        response.setContentType("text/html;charset=UTF-8");
        try (PrintWriter out = response.getWriter()) {
            out.println("<!DOCTYPE html>");
            out.println("<html lang=\"en\">");
            out.println("<head>");
            out.println("    <meta charset=\"UTF-8\">");
            out.println("    <title>SmartSpace - Reservations</title>");
            out.println("    <style>");
            out.println("        body { font-family: Arial, sans-serif; max-width: 960px; margin: 32px auto; padding: 0 16px; color: #222; }");
            out.println("        table { width: 100%; border-collapse: collapse; margin-top: 16px; }");
            out.println("        th, td { border: 1px solid #ccc; padding: 8px; text-align: left; }");
            out.println("        th { background-color: #f4f4f4; }");
            out.println("        tr.own-booking { background-color: #eef7ee; }");
            out.println("        .cookie-panel { border: 1px solid #b8d0e6; background-color: #f3f8fc; border-radius: 6px; padding: 12px 16px; margin: 16px 0; }");
            out.println("        .cookie-panel p { margin: 4px 0; }");
            out.println("        .filter-info { margin: 8px 0; color: #444; }");
            out.println("        .nav { margin-top: 18px; }");
            out.println("        .nav a { margin-right: 16px; }");
            out.println("    </style>");
            out.println("</head>");
            out.println("<body>");
            out.println("    <h1>Registered Reservations</h1>");

            out.println("    <div class=\"cookie-panel\">");
            out.println("        <strong>Browser Cookie Summary:</strong>");
            out.println("        <p>Last booking user: <strong>" + WebHelper.escapeHtml(lastUser) + "</strong>"
                    + " | Last booked resource: <strong>" + WebHelper.escapeHtml(lastResource) + "</strong>"
                    + " | Bookings from this browser: <strong>" + bookingCount + "</strong>"
                    + " | Saved category filter: <strong>" + WebHelper.escapeHtml(savedFilterDisplay) + "</strong></p>");
            if (lastUserOpt.isPresent()) {
                out.println("        <p>Rows highlighted in green belong to your last remembered user ("
                        + WebHelper.escapeHtml(lastUser) + ").</p>");
            }
            if (savedFilterCookieOpt.isPresent()) {
                out.println("        <p><a href=\"reservations?useSavedFilter=true\">Apply Saved Category Filter ("
                        + WebHelper.escapeHtml(savedFilterDisplay) + ")</a></p>");
            }
            out.println("    </div>");

            if ((query != null && !query.isBlank()) || typeFilter != null) {
                out.println("    <p class=\"filter-info\">Active filter — Query: <em>"
                        + WebHelper.escapeHtml((query == null || query.isBlank()) ? "Any" : query.trim())
                        + "</em>, Category: <em>"
                        + WebHelper.escapeHtml((typeFilter == null) ? "All Categories" : typeFilter.getDisplayName())
                        + "</em>"
                        + (useSavedFilter ? " (loaded from browser cookie)" : "")
                        + "</p>");
            }

            if (reservations.isEmpty()) {
                out.println("    <p>No reservations match the current criteria.</p>");
            } else {
                out.println("    <table>");
                out.println("        <thead>");
                out.println("            <tr>");
                out.println("                <th>Resource</th>");
                out.println("                <th>Type</th>");
                out.println("                <th>User</th>");
                out.println("                <th>Start Hour</th>");
                out.println("                <th>End Hour</th>");
                out.println("                <th>Details</th>");
                out.println("            </tr>");
                out.println("        </thead>");
                out.println("        <tbody>");

                for (Reservation res : reservations) {
                    boolean isOwnBooking = lastUserOpt.isPresent()
                            && res.user().equalsIgnoreCase(lastUserOpt.get());
                    out.println(isOwnBooking ? "            <tr class=\"own-booking\">" : "            <tr>");
                    out.println("                <td>" + WebHelper.escapeHtml(res.resourceId()) + "</td>");
                    out.println("                <td>" + WebHelper.escapeHtml(res.resourceType().getDisplayName()) + "</td>");
                    out.println("                <td>" + WebHelper.escapeHtml(res.user())
                            + (isOwnBooking ? " (You)" : "") + "</td>");
                    out.println("                <td>" + res.startHour() + ":00</td>");
                    out.println("                <td>" + res.endHour() + ":00</td>");
                    out.println("                <td>" + WebHelper.escapeHtml(res.getDetails()) + "</td>");
                    out.println("            </tr>");
                }

                out.println("        </tbody>");
                out.println("    </table>");
            }

            out.println("    <div class=\"nav\">");
            out.println("        <a href=\"index.html\">Back to Reservation Form</a>");
            out.println("        <a href=\"reservations\">View All Reservations</a>");
            out.println("    </div>");
            out.println("</body>");
            out.println("</html>");
        }
    }

    /**
     * Converts a stored {@link ResourceType} enum name into its human-readable display label.
     *
     * @param enumName Stored enum constant name from a browser cookie.
     * @return Display name of the resource type, or the original value if unrecognized.
     */
    private String resolveDisplayName(String enumName) {
        try {
            return ResourceType.valueOf(enumName.trim().toUpperCase()).getDisplayName();
        } catch (IllegalArgumentException ex) {
            return enumName;
        }
    }
}
