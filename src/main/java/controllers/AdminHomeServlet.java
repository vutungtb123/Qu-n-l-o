package controllers;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import models.User;
import java.io.IOException;

@WebServlet("/admin/dashboard")
public class AdminHomeServlet extends HttpServlet {
    
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // 1. Kiểm tra quyền truy cập (Bắt buộc phải là Admin)
        HttpSession session = req.getSession();
        User user = (User) session.getAttribute("currentUser");

        if (user == null || !"ADMIN".equals(user.getRole())) {
            // Nếu chưa đăng nhập hoặc không phải Admin -> Đá về trang login
            resp.sendRedirect(req.getContextPath() + "/views/login.jsp");
            return;
        }

        // 2. Không set thuộc tính "contentPage" để dashboard.jsp hiển thị phần thống kê mặc định
        // req.setAttribute("contentPage", null); // Mặc định là null rồi, không cần dòng này cũng được

        // 3. Chuyển hướng về giao diện dashboard
        req.getRequestDispatcher("/admin/dashboard.jsp").forward(req, resp);
    }
}