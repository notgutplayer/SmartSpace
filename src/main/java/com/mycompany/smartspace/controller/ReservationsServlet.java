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
import lombok.extern.java.Log;

/**
 * Servlet controller displaying all or filtered reservations in an HTML table.
 *
 * @author Paweł Kłosek
 * @version 5.0
 */
@Log
@WebServlet("/reservations")
public class ReservationsServlet extends HttpServlet {

    /**
     * Constructs ReservationsServlet.
     */
    public ReservationsServlet() {}

    /**
     * Handles HTTP GET requests to display all or filtered reservations.
     *
     * @param request  HTTP servlet request with optional query and resourceType parameters.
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
     * Retrieves reservations from {@link SpaceManager} (applying optional filters)
     * and writes an HTML table view to the response.
     *
     * @param request  HTTP servlet request.
     * @param response HTTP servlet response.
     * @throws IOException When writing the HTML response fails.
     */
    private void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        SpaceManager manager = (SpaceManager) getServletContext()
                .getAttribute(SpaceManagerContextListener.SPACE_MANAGER_ATTR);

        String query = request.getParameter("query");
        String rawType = request.getParameter("resourceType");
        ResourceType typeFilter = (rawType == null || rawType.isBlank())
                ? null
                : ResourceType.valueOf(rawType);

        List<Reservation> reservations = (query == null && typeFilter == null)
                ? manager.getReservations()
                : manager.filterReservations(query, typeFilter);

        log.info("Serving " + reservations.size() + " reservation(s).");

        response.setContentType("text/html;charset=UTF-8");
        try (PrintWriter out = response.getWriter()) {
            out.println("<!DOCTYPE html>");
            out.println("<html lang=\"en\">");
            out.println("<head>");
            out.println("    <meta charset=\"UTF-8\">");
            out.println("    <title>SmartSpace - Reservations</title>");
            out.println("    <style>");
            out.println("        body { font-family: Arial, sans-serif; max-width: 900px; margin: 32px auto; padding: 0 16px; }");
            out.println("        table { width: 100%; border-collapse: collapse; margin-top: 16px; }");
            out.println("        th, td { border: 1px solid #ccc; padding: 8px; text-align: left; }");
            out.println("        th { background-color: #f4f4f4; }");
            out.println("        .nav { margin-top: 16px; }");
            out.println("    </style>");
            out.println("</head>");
            out.println("<body>");
            out.println("    <h1>Registered Reservations</h1>");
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
                out.println("            <tr>");
                out.println("                <td>" + res.resourceId() + "</td>");
                out.println("                <td>" + res.resourceType().getDisplayName() + "</td>");
                out.println("                <td>" + res.user() + "</td>");
                out.println("                <td>" + res.startHour() + ":00</td>");
                out.println("                <td>" + res.endHour() + ":00</td>");
                out.println("                <td>" + res.getDetails() + "</td>");
                out.println("            </tr>");
            }

            out.println("        </tbody>");
            out.println("    </table>");
            out.println("    <div class=\"nav\"><a href=\"index.html\">Back to Reservation Form</a></div>");
            out.println("</body>");
            out.println("</html>");
        }
    }
}
