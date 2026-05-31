package filters;

import entity.User;
import util.SessionUtil;

import javax.servlet.*;
import javax.servlet.http.HttpFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.logging.Logger;

public class LoggingFilter extends HttpFilter {

    private static final Logger LOGGER = Logger.getLogger(LoggingFilter.class.getName());

    @Override
    public void doFilter(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        chain.doFilter(request, response);

        User user = SessionUtil.getCurrentUser(request);
        String username = user != null ? user.getUsername() : "ANONYMOUS";
        LOGGER.info(String.format("%s %s by %s from %s",
                request.getMethod(), request.getRequestURI(), username, request.getRemoteAddr()));
    }
}
