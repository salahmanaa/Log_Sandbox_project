package filters;

import entity.User;
import util.SessionUtil;

import javax.servlet.*;
import javax.servlet.http.HttpFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

public class RoleFilter extends HttpFilter {

    @Override
    public void doFilter(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        String path = request.getRequestURI().substring(request.getContextPath().length());
        User user = SessionUtil.getCurrentUser(request);

        if (path.startsWith("/admin") && (user == null || !"ADMIN".equalsIgnoreCase(user.getRole()))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Accès refusé : rôle Admin requis.");
            return;
        }

        if (path.startsWith("/upload") && (user == null
                || (!"ADMIN".equalsIgnoreCase(user.getRole()) && !"ANALYST".equalsIgnoreCase(user.getRole())))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Accès refusé : rôle Analyste ou Admin requis.");
            return;
        }

        chain.doFilter(request, response);
    }
}
