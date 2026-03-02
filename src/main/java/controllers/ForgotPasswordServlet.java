package controllers;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import jakarta.persistence.EntityManager;
import models.User;
import utils.EmailUtil;
import utils.JpaUtil;
import java.io.IOException;
import java.time.LocalDateTime;

@WebServlet("/forgot-password")
public class ForgotPasswordServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = req.getParameter("action");
        EntityManager em = JpaUtil.getEntityManager();

        try {
            if ("send_otp".equals(action)) {
                String email = req.getParameter("email");
                String jpql = "SELECT u FROM User u WHERE u.email = :email";
                
                try {
                    User user = em.createQuery(jpql, User.class).setParameter("email", email).getSingleResult();
                    String otp = EmailUtil.generateOTP();

                    em.getTransaction().begin();
                    user.setOtpCode(otp);
                    user.setOtpExpiration(LocalDateTime.now().plusMinutes(2)); // 2 phút
                    em.getTransaction().commit();

                    EmailUtil.sendEmail(email, "Quên mật khẩu", "Mã OTP: " + otp + " (Hết hạn sau 2 phút)");
                    
                    req.getSession().setAttribute("reset_email", email);
                    req.getRequestDispatcher("/views/forgot-otp.jsp").forward(req, resp);
                } catch (Exception e) {
                    req.setAttribute("error", "Email không tồn tại!");
                    req.getRequestDispatcher("/views/forgot-email.jsp").forward(req, resp);
                }

            } else if ("verify_otp".equals(action)) {
                String inputOtp = req.getParameter("otp");
                String email = (String) req.getSession().getAttribute("reset_email");

                User user = em.createQuery("SELECT u FROM User u WHERE u.email = :email", User.class)
                              .setParameter("email", email).getSingleResult();

                if (user.getOtpCode().equals(inputOtp) && LocalDateTime.now().isBefore(user.getOtpExpiration())) {
                    // OTP đúng, cho phép đổi pass
                    req.getSession().setAttribute("allow_reset", true); 
                    req.getRequestDispatcher("/views/reset-password.jsp").forward(req, resp);
                } else {
                    req.setAttribute("error", "Mã OTP sai hoặc đã hết hạn!");
                    req.getRequestDispatcher("/views/forgot-otp.jsp").forward(req, resp);
                }

            } else if ("reset_pass".equals(action)) {
                // Check xem đã qua bước verify chưa
                if (req.getSession().getAttribute("allow_reset") == null) {
                    resp.sendRedirect("views/login.jsp"); return;
                }

                String newPass = req.getParameter("new_password");
                String confirmPass = req.getParameter("confirm_password");
                String email = (String) req.getSession().getAttribute("reset_email");

                if (!newPass.equals(confirmPass)) {
                    req.setAttribute("error", "Mật khẩu xác nhận không khớp!");
                    req.getRequestDispatcher("/views/reset-password.jsp").forward(req, resp);
                    return;
                }

                User user = em.createQuery("SELECT u FROM User u WHERE u.email = :email", User.class)
                              .setParameter("email", email).getSingleResult();

                em.getTransaction().begin();
                user.setPassword(newPass);
                user.setOtpCode(null);
                user.setOtpExpiration(null);
                em.getTransaction().commit();

                // Xóa session tạm
                req.getSession().removeAttribute("reset_email");
                req.getSession().removeAttribute("allow_reset");

                req.setAttribute("message", "Đổi mật khẩu thành công!");
                req.setAttribute("redirectUrl", "views/login.jsp"); // Về trang chủ
                req.getRequestDispatcher("/views/success.jsp").forward(req, resp);
            }
        } catch (Exception e) {
            e.printStackTrace();
            req.setAttribute("error", "Có lỗi xảy ra!");
            req.getRequestDispatcher("/views/forgot-email.jsp").forward(req, resp);
        } finally {
            em.close();
        }
    }
}