package com.mycompany.smartspace.controller;

import com.mycompany.smartspace.model.SpaceManager;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import lombok.extern.java.Log;

/**
 * Web application lifecycle listener responsible for initializing the shared
 * {@link SpaceManager} model instance in the {@link jakarta.servlet.ServletContext}.
 *
 * @author Paweł Kłosek
 * @version 5.0
 */
@Log
@WebListener
public class SpaceManagerContextListener implements ServletContextListener {

    /** ServletContext attribute key storing the shared SpaceManager model. */
    public static final String SPACE_MANAGER_ATTR = "spaceManager";

    /**
     * Constructs SpaceManagerContextListener.
     */
    public SpaceManagerContextListener() {}

    /**
     * Initializes the shared {@link SpaceManager} model when the web application starts.
     *
     * @param sce Servlet context lifecycle event.
     */
    @Override
    public void contextInitialized(ServletContextEvent sce) {
        sce.getServletContext().setAttribute(SPACE_MANAGER_ATTR, new SpaceManager());
        log.info("Initialized shared SpaceManager model in ServletContext.");
    }

    /**
     * Cleans up the {@link SpaceManager} reference when the web application shuts down.
     *
     * @param sce Servlet context lifecycle event.
     */
    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        sce.getServletContext().removeAttribute(SPACE_MANAGER_ATTR);
        log.info("Removed SpaceManager model from ServletContext.");
    }
}
