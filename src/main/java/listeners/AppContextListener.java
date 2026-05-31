package listeners;

import dao.UserDAO;
import entity.User;
import org.springframework.security.crypto.bcrypt.BCrypt;

import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;

@WebListener
public class AppContextListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        UserDAO userDAO = new UserDAO();
        if (userDAO.count() == 0) {
            User admin = new User("admin",
                    BCrypt.hashpw("admin123", BCrypt.gensalt()), "ADMIN");
            userDAO.save(admin);

            User analyst = new User("analyst",
                    BCrypt.hashpw("analyst123", BCrypt.gensalt()), "ANALYST");
            userDAO.save(analyst);
        }
        sce.getServletContext().log("LogSandbox MVP initialized — default users: admin/admin123, analyst/analyst123");
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        util.JPAUtil.close();
    }
}
