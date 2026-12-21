package com.mycompany.smartspace.controller;

import com.mycompany.smartspace.model.ResourceType;
import com.mycompany.smartspace.model.SmartSpaceException;
import com.mycompany.smartspace.model.SpaceManager;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import lombok.extern.java.Log;

/**
 * Servlet controller handling registration of new reservations via identical GET and POST processing.
 * Validates missing and malformed request parameters, reports model exceptions to the client,
 * and persists browser-scoped booking cookies.
 *
 * @author Paweł Kłosek
 * @version 5.1
 */
@Log
@WebServlet("/add-reservation")
public class AddReservationServlet extends HttpServlet {

    /**
     * Constructs AddReservationServlet.
     */
    public AddReservationServlet() {}

    /**
     * Handles HTTP GET requests by delegating to {@link #processRequest}.
     *
     * @param request  HTTP servlet request containing reservation parameters.
     * @param response HTTP servlet response used to redirect or report errors.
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
     * @param request  HTTP servlet request containing reservation parameters.
     * @param response HTTP servlet response used to redirect or report errors.
     * @throws ServletException When a servlet-specific error occurs.
     * @throws IOException      When an I/O error occurs.
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }

    /**
     * Validates incoming request parameters, registers a reservation in the shared
     * {@link SpaceManager} model, updates browser cookies, and redirects to the reservations list.
     * Informs the client with an HTML error page on missing/invalid inputs or model exceptions.
     *
     * @param request  HTTP servlet request.
     * @param response HTTP servlet response.
     * @throws IOException When writing the HTML response or redirecting fails.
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

        String resourceId = request.getParameter("resourceId");
        String rawResourceType = request.getParameter("resourceType");
        String user = request.getParameter("user");
        String rawStartHour = request.getParameter("startHour");
        String rawEndHour = request.getParameter("endHour");

        List<String> validationErrors = new ArrayList<>();
        if (resourceId == null || resourceId.isBlank()) {
            validationErrors.add("Missing required parameter: resourceId (Resource ID).");
        }
        if (rawResourceType == null || rawResourceType.isBlank()) {
            validationErrors.add("Missing required parameter: resourceType (Resource Type).");
        }
        if (user == null || user.isBlank()) {
            validationErrors.add("Missing required parameter: user (User Name).");
        }
        if (rawStartHour == null || rawStartHour.isBlank()) {
            validationErrors.add("Missing required parameter: startHour (Start Hour, 0-23).");
        }
        if (rawEndHour == null || rawEndHour.isBlank()) {
            validationErrors.add("Missing required parameter: endHour (End Hour, 1-24).");
        }

        ResourceType resourceType = null;
        if (rawResourceType != null && !rawResourceType.isBlank()) {
            try {
                resourceType = ResourceType.valueOf(rawResourceType.trim().toUpperCase());
            } catch (IllegalArgumentException ex) {
                String allowedTypes = Stream.of(ResourceType.values())
                        .map(Enum::name)
                        .collect(Collectors.joining(", "));
                validationErrors.add("Invalid resourceType value: '" + rawResourceType
                        + "'. Allowed values: " + allowedTypes + ".");
            }
        }

        Integer startHour = null;
        if (rawStartHour != null && !rawStartHour.isBlank()) {
            try {
                startHour = Integer.valueOf(rawStartHour.trim());
            } catch (NumberFormatException ex) {
                validationErrors.add("Invalid startHour value: '" + rawStartHour
                        + "'. Expected an integer between 0 and 23.");
            }
        }

        Integer endHour = null;
        if (rawEndHour != null && !rawEndHour.isBlank()) {
            try {
                endHour = Integer.valueOf(rawEndHour.trim());
            } catch (NumberFormatException ex) {
                validationErrors.add("Invalid endHour value: '" + rawEndHour
                        + "'. Expected an integer between 1 and 24.");
            }
        }

        if (!validationErrors.isEmpty()) {
            log.warning("Rejected reservation request due to missing or invalid parameters: " + validationErrors);
            WebHelper.writeErrorPage(
                    request,
                    response,
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Missing or Invalid Request Data",
                    validationErrors);
            return;
        }

        try {
            manager.addReservation(resourceId, resourceType, user, startHour, endHour);
            log.info("Registered reservation for resource: " + resourceId.trim());
        } catch (SmartSpaceException ex) {
            log.warning("Model rejected reservation: " + ex.getMessage());
            WebHelper.writeErrorPage(
                    request,
                    response,
                    HttpServletResponse.SC_CONFLICT,
                    "Model Validation / Business Rule Exception",
                    List.of(ex.getMessage()));
            return;
        } catch (NullPointerException ex) {
            log.warning("Model received null argument: " + ex.getMessage());
            WebHelper.writeErrorPage(
                    request,
                    response,
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Model Null Argument Exception",
                    List.of("Required reservation data was missing: " + ex.getMessage()));
            return;
        }

        int updatedCount = WebHelper.readBookingCount(request) + 1;
        WebHelper.addEncodedCookie(request, response, WebHelper.COOKIE_LAST_USER, user.trim());
        WebHelper.addEncodedCookie(request, response, WebHelper.COOKIE_LAST_RESOURCE, resourceId.trim());
        WebHelper.addEncodedCookie(request, response, WebHelper.COOKIE_BOOKING_COUNT, String.valueOf(updatedCount));

        response.sendRedirect("reservations");
    }
}
