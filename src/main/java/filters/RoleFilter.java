package filters;

import javax.servlet.*;
import javax.servlet.http.HttpFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import model.User;
import util.SessionUtil;
import java.io.IOException;

public class RoleFilter extends HttpFilter {

    @Override
    public void doFilter(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        String uri = request.getRequestURI();
        String contextPath = request.getContextPath();
        String path = uri.substring(contextPath.length());

        User user = SessionUtil.getCurrentUser(request);

        if (path.startsWith("/admin") && (user == null || !"ADMIN".equalsIgnoreCase(user.getRole()))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Access Denied: Admin role required.");
            return;
        }

        if (path.startsWith("/upload") && (user == null 
                || (!"ADMIN".equalsIgnoreCase(user.getRole()) && !"ANALYST".equalsIgnoreCase(user.getRole())))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Access Denied: Analyst or Admin role required.");
            return;
        }

        chain.doFilter(request, response);
    }
}
