package controllers;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import models.User;
import utils.JpaUtil;

import jakarta.persistence.EntityManager;
import java.io.IOException;
import java.util.List;

@WebServlet("/admin/users")
public class UserServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        EntityManager em = JpaUtil.getEntityManager();
        String action = req.getParameter("action");
        String idStr = req.getParameter("id");

        try {
            // --- LOGIC XÓA ---
            if ("delete".equals(action) && idStr != null) {
                try {
                    em.getTransaction().begin();
                    int id = Integer.parseInt(idStr);
                    User userToDelete = em.find(User.class, id);

                    if (userToDelete != null) {
                        // KIỂM TRA: Không cho phép xóa ADMIN
                        if ("ADMIN".equals(userToDelete.getRole())) {
                            req.getSession().setAttribute("error", "Không thể xóa tài khoản Quản trị viên (ADMIN)!");
                        } else {
                            em.remove(userToDelete);
                            req.getSession().setAttribute("message", "Đã xóa khách hàng thành công!");
                        }
                    }
                    em.getTransaction().commit();
                } catch (Exception e) {
                    em.getTransaction().rollback();
                    e.printStackTrace();
                    req.getSession().setAttribute("error", "Lỗi khi xóa: " + e.getMessage());
                }
                resp.sendRedirect(req.getContextPath() + "/admin/users");
                return;
            }

            // --- HIỂN THỊ DANH SÁCH ---
            // Lấy tất cả user (cả Admin và Customer) để hiển thị
            List<User> users = em.createQuery("SELECT u FROM User u ORDER BY u.id DESC", User.class).getResultList();

            req.setAttribute("users", users);
            req.setAttribute("contentPage", "/admin/user-manager.jsp");
            req.getRequestDispatcher("/admin/dashboard.jsp").forward(req, resp);

        } finally {
            if (em.isOpen()) em.close();
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        EntityManager em = JpaUtil.getEntityManager();

        try {
            String idStr = req.getParameter("id");
            String fullname = req.getParameter("fullname");
            String email = req.getParameter("email");
            String password = req.getParameter("password");

            em.getTransaction().begin();

            if (idStr == null || idStr.isEmpty()) {
                // --- TRƯỜNG HỢP 1: THÊM MỚI ---
                User newUser = new User();
                newUser.setFullname(fullname);
                newUser.setEmail(email);
                newUser.setPassword(password); // Thực tế nên mã hóa (BCrypt/MD5)
                
                // Yêu cầu: Role mặc định là CUSTOMER khi thêm mới
                newUser.setRole("CUSTOMER"); 
                newUser.setVerified(true); // Admin tạo thì mặc định đã xác thực
                
                em.persist(newUser);
                req.getSession().setAttribute("message", "Thêm khách hàng thành công!");
            } else {
                // --- TRƯỜNG HỢP 2: CẬP NHẬT ---
                int id = Integer.parseInt(idStr);
                User existingUser = em.find(User.class, id);
                
                if (existingUser != null) {
                    existingUser.setFullname(fullname);
                    existingUser.setEmail(email);
                    
                    // Logic mật khẩu: Chỉ cập nhật nếu người dùng nhập mật khẩu mới
                    if (password != null && !password.trim().isEmpty()) {
                        existingUser.setPassword(password);
                    }
                    // Role giữ nguyên (không đổi Admin thành Customer hoặc ngược lại)
                }
                req.getSession().setAttribute("message", "Cập nhật thông tin thành công!");
            }

            em.getTransaction().commit();

        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            e.printStackTrace();
            // Lỗi thường gặp: Trùng Email hoặc Username
            req.getSession().setAttribute("error", "Lỗi: Email hoặc Tên đăng nhập đã tồn tại!");
        } finally {
            em.close();
        }

        resp.sendRedirect(req.getContextPath() + "/admin/users");
    }
}