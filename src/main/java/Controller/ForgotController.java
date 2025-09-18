
package Controller;

import Dao.UserDao;
import Dao.UserDaoImpl;
import Entity.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/forgot")
public class ForgotController extends HttpServlet {
    private final UserDao userDao = new UserDaoImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");
        req.getRequestDispatcher("/views/forgot.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");
        String email = req.getParameter("email");
        if (email == null || email.isBlank()) {
            req.setAttribute("error", "Vui lòng nhập email.");
        } else {
            User u = userDao.findByEmail(email);
            req.setAttribute("message", (u == null)
                    ? "Nếu email tồn tại, hệ thống sẽ gửi hướng dẫn đặt lại mật khẩu."
                    : ("DEV MODE: Mật khẩu hiện tại là: " + u.getPassword()));
        }
        req.getRequestDispatcher("/views/forgot.jsp").forward(req, resp);
    }
}
