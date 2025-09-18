
package Controller;

import Dao.UserDao;
import Dao.UserDaoImpl;
import Entity.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

@WebServlet(urlPatterns = {"/login", "/logout"})
public class LoginController extends HttpServlet {
    private final UserDao userDao = new UserDaoImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");
        if ("/logout".equals(req.getServletPath())) {
            req.getSession().invalidate();
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }
        req.getRequestDispatcher("/views/login.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");
        String username = req.getParameter("username");
        String password = req.getParameter("password");
        User user = userDao.findByUsernamePassword(username, password); // TODO: dùng hash

        if (user != null) {
            HttpSession session = req.getSession(true);
            session.setAttribute("AUTH_USER_ID", user.getId());
            session.setAttribute("AUTH_USER", user);
            String target = (user.getRoleId() == 3) ? "/admin/home" : "/home";
            resp.sendRedirect(req.getContextPath() + target);
        } else {
            req.getSession().setAttribute("LOGIN_ERROR", "Sai thông tin đăng nhập");
            resp.sendRedirect(req.getContextPath() + "/login");
        }
    }
}
