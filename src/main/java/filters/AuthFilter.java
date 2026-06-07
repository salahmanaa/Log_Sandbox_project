package filters;

import javax.servlet.*;
import javax.servlet.http.HttpFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import util.SessionUtil;
import java.io.IOException;

public class AuthFilter extends HttpFilter {

    @Override
    public void doFilter(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        String uri = request.getRequestURI();
        String contextPath = request.getContextPath();
        String path = uri.substring(contextPath.length());

        // Exclude public paths from authentication check
        if (path.equals("/login") || path.equals("/register") || path.startsWith("/api/stats") 
                || path.startsWith("/api/health") || path.startsWith("/css/") || path.startsWith("/js/")
                || path.equals("/share") || path.startsWith("/share")) {
            chain.doFilter(request, response);
            return;
        }

        if (SessionUtil.isLoggedIn(request)) {
            chain.doFilter(request, response);
        } else {
            response.sendRedirect(contextPath + "/login");
        }
    }
}
