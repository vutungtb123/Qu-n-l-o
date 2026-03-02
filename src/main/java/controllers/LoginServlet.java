package controllers;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import models.User;
import utils.JpaUtil;
import java.io.IOException;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.getRequestDispatcher("/views/login.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // 1. Lấy fullname thay vì email
        String fullname = req.getParameter("fullname");
        String password = req.getParameter("password");
        
        EntityManager em = JpaUtil.getEntityManager();

        try {
            // 2. Sửa câu Query tìm theo fullname
            String jpql = "SELECT u FROM User u WHERE u.fullname = :fullname";
            User user = em.createQuery(jpql, User.class)
                          .setParameter("fullname", fullname)
                          .getSingleResult();

            // 3. Kiểm tra mật khẩu
            if (!user.getPassword().equals(password)) {
                req.setAttribute("error", "Mật khẩu không đúng!");
                req.getRequestDispatcher("/views/login.jsp").forward(req, resp);
                return;
            }

            // 4. Kiểm tra xác thực
            if (!user.isVerified()) {
                req.setAttribute("error", "Tài khoản chưa được xác thực! Vui lòng kiểm tra email.");
                req.getRequestDispatcher("/views/login.jsp").forward(req, resp);
                return;
            }

            // 5. Đăng nhập thành công
            HttpSession session = req.getSession();
            session.setAttribute("currentUser", user);
            session.setAttribute("role", user.getRole());

            if ("ADMIN".equals(user.getRole())) {
                // Chuyển về trang Dashboard tổng quan
                resp.sendRedirect(req.getContextPath() + "/admin/dashboard");
            } else {
                resp.sendRedirect(req.getContextPath() + "/home");
            }

        } catch (NoResultException e) {
            // Không tìm thấy fullname
            req.setAttribute("error", "Tên tài khoản không tồn tại!");
            req.getRequestDispatcher("/views/login.jsp").forward(req, resp);
        } catch (Exception e) {
            e.printStackTrace();
            req.setAttribute("error", "Lỗi hệ thống!");
            req.getRequestDispatcher("/views/login.jsp").forward(req, resp);
        } finally {
            em.close();
        }
    }
}