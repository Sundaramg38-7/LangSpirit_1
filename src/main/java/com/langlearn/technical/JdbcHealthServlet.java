package com.langlearn.technical;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.jdbc.core.JdbcTemplate;
import java.io.IOException;
/** Servlet endpoint demonstrating JDBC connectivity using a read-only query. */
public class JdbcHealthServlet extends HttpServlet {
    private final JdbcTemplate jdbcTemplate;
    public JdbcHealthServlet(JdbcTemplate jdbcTemplate) { this.jdbcTemplate = jdbcTemplate; }
    @Override protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("text/plain"); response.setCharacterEncoding("UTF-8");
        try {
            Integer result = jdbcTemplate.queryForObject("SELECT 1", Integer.class);
            response.setStatus(HttpServletResponse.SC_OK);
            response.getWriter().println("JDBC connection successful. Database test result: " + result);
        } catch (Exception exception) {
            response.setStatus(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
            response.getWriter().println("JDBC connection failed. Check datasource configuration.");
        }
    }
}