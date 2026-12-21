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
import lombok.extern.java.Log;

/**
 * Servlet controller handling registration of new reservations submitted from the HTML form.
 *
 * @author Paweł Kłosek
 * @version 5.0
 */
@Log
@WebServlet("/add-reservation")
public class AddReservationServlet extends HttpServlet {

    /**
     * Constructs AddReservationServlet.
     */
    public AddReservationServlet() {}

    /**
     * Redirects GET requests to the main HTML form page.
     *
     * @param request  HTTP servlet request.
     * @param response HTTP servlet response.
     * @throws ServletException When a servlet-specific error occurs.
     * @throws IOException      When an I/O error occurs.
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.sendRedirect("index.html");
    }

    /**
     * Processes reservation creation form data and registers a new reservation in the model.
     *
     * @param request  HTTP servlet request containing form parameters.
     * @param response HTTP servlet response used to redirect to the reservations list.
     * @throws ServletException When a business rule exception or servlet error occurs.
     * @throws IOException      When an I/O error occurs.
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }

    /**
     * Reads form parameters, invokes {@link SpaceManager#addReservation}, and redirects to the reservations view.
     *
     * @param request  HTTP servlet request.
     * @param response HTTP servlet response.
     * @throws ServletException When {@link SmartSpaceException} occurs in the model.
     * @throws IOException      When an I/O error occurs.
     */
    private void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        SpaceManager manager = (SpaceManager) getServletContext()
                .getAttribute(SpaceManagerContextListener.SPACE_MANAGER_ATTR);

        String resourceId = request.getParameter("resourceId");
        ResourceType resourceType = ResourceType.valueOf(request.getParameter("resourceType"));
        String user = request.getParameter("user");
        int startHour = Integer.parseInt(request.getParameter("startHour"));
        int endHour = Integer.parseInt(request.getParameter("endHour"));

        try {
            manager.addReservation(resourceId, resourceType, user, startHour, endHour);
            log.info("Registered reservation via web form for resource: " + resourceId);
        } catch (SmartSpaceException ex) {
            throw new ServletException(ex.getMessage(), ex);
        }

        response.sendRedirect("reservations");
    }
}
