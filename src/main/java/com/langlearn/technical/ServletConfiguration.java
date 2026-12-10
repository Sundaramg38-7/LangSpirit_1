package com.langlearn.technical;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
@Configuration
public class ServletConfiguration {
    @Bean public ServletRegistrationBean<JdbcHealthServlet> jdbcHealthServlet(JdbcTemplate jdbcTemplate) {
        return new ServletRegistrationBean<>(new JdbcHealthServlet(jdbcTemplate), "/technical/jdbc-check");
    }
}