package controllers;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import models.User;
import utils.EmailUtil;
import utils.JpaUtil;
import java.io.IOException;
import java.time.LocalDateTime;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = req.getParameter("action");
        // Tạo EntityManager ở đây để dùng chung
        EntityManager em = JpaUtil.getEntityManager();

        try {
            if ("signup".equals(action)) {
                // --- XỬ LÝ ĐĂNG KÝ ---
                String email = req.getParameter("email");
                String pass = req.getParameter("password");
                String confirmPass = req.getParameter("confirm_password");
                String fullname = req.getParameter("fullname");

                // 1. Validate Mật khẩu
                if (!pass.equals(confirmPass)) {
                    req.setAttribute("error", "Mật khẩu xác nhận không khớp!");
                    req.getRequestDispatcher("/views/register.jsp").forward(req, resp);
                    return;
                }

                // 2. Check xem Fullname đã tồn tại chưa
                try {
                    Long count = em.createQuery("SELECT COUNT(u) FROM User u WHERE u.fullname = :fullname", Long.class)
                                   .setParameter("fullname", fullname)
                                   .getSingleResult();
                    
                    if (count > 0) {
                        req.setAttribute("error", "Tên đăng nhập '" + fullname + "' đã tồn tại! Vui lòng chọn tên khác.");
                        req.getRequestDispatcher("/views/register.jsp").forward(req, resp);
                        return;
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }

                // 3. Chuẩn bị dữ liệu User
                String otp = EmailUtil.generateOTP();
                User user = new User();
                user.setFullname(fullname);
                user.setEmail(email);
                user.setPassword(pass);
                user.setRole("CUSTOMER");
                user.setOtpCode(otp);
                user.setOtpExpiration(LocalDateTime.now().plusMinutes(2));
                user.setVerified(false); // Chưa xác thực

                // 4. Lưu vào DB và Gửi Email (Logic quan trọng)
                try {
                    // Bước 4.1: Lưu vào DB trước
                    em.getTransaction().begin();
                    em.persist(user);
                    em.getTransaction().commit();

                    // Bước 4.2: Cố gắng gửi Email
                    try {
                        EmailUtil.sendEmail(email, "Xác thực tài khoản AoManager", 
                            "<h3>Chào " + fullname + "!</h3>" +
                            "<p>Mã OTP xác thực của bạn là: <b style='color:red; font-size:20px'>" + otp + "</b></p>" +
                            "<p>Mã này có hiệu lực trong 2 phút.</p>");
                        
                    } catch (Exception mailEx) {
                        // NẾU GỬI MAIL LỖI -> XÓA NGAY USER VỪA TẠO ĐỂ TRÁNH RÁC
                        mailEx.printStackTrace();
                        System.out.println("Gửi mail thất bại, đang Rollback DB...");
                        
                        em.getTransaction().begin();
                        User uToDelete = em.merge(user); // Gọi lại user
                        em.remove(uToDelete);            // Xóa đi
                        em.getTransaction().commit();
                        
                        // Ném lỗi ra ngoài để báo cho người dùng
                        throw new Exception("Không thể gửi Email xác thực (Lỗi mạng hoặc cấu hình Email). Vui lòng thử lại!");
                    }

                    // Nếu mọi thứ OK -> Chuyển trang
                    req.getSession().setAttribute("reg_fullname", fullname);
                    req.getRequestDispatcher("/views/register-otp.jsp").forward(req, resp);

                } catch (Exception e) {
                    // Bắt lỗi trong quá trình Lưu DB hoặc Gửi Mail
                    if (em.getTransaction().isActive()) em.getTransaction().rollback();
                    e.printStackTrace();
                    req.setAttribute("error", "Lỗi: " + e.getMessage());
                    req.getRequestDispatcher("/views/register.jsp").forward(req, resp);
                }

            } else if ("verify".equals(action)) {
                // --- XỬ LÝ XÁC THỰC OTP ---
                String inputOtp = req.getParameter("otp");
                String fullname = (String) req.getSession().getAttribute("reg_fullname");

                if (fullname == null) {
                    resp.sendRedirect("views/register.jsp"); // Session hết hạn thì về đăng ký lại
                    return;
                }

                try {
                    String jpql = "SELECT u FROM User u WHERE u.fullname = :fullname";
                    User user = em.createQuery(jpql, User.class)
                                  .setParameter("fullname", fullname)
                                  .getSingleResult();

                    // Check logic OTP
                    if (user.getOtpCode() != null 
                            && user.getOtpCode().equals(inputOtp) 
                            && user.getOtpExpiration() != null 
                            && LocalDateTime.now().isBefore(user.getOtpExpiration())) {
                        
                        // Thành công -> Active tài khoản
                        em.getTransaction().begin();
                        user.setVerified(true);
                        user.setOtpCode(null);
                        user.setOtpExpiration(null);
                        em.getTransaction().commit();

                        req.setAttribute("message", "Đăng ký thành công! Bạn có thể đăng nhập ngay.");
                        req.setAttribute("redirectUrl", "views/login.jsp");
                        req.getRequestDispatcher("/views/success.jsp").forward(req, resp);
                    } else {
                        req.setAttribute("error", "Mã OTP sai hoặc đã hết hạn (quá 2 phút)!");
                        req.getRequestDispatcher("/views/register-otp.jsp").forward(req, resp);
                    }
                } catch (NoResultException e) {
                    req.setAttribute("error", "Không tìm thấy thông tin tài khoản!");
                    req.getRequestDispatcher("/views/register.jsp").forward(req, resp);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            req.setAttribute("error", "Lỗi hệ thống: " + e.getMessage());
            req.getRequestDispatcher("/views/register.jsp").forward(req, resp);
        } finally {
            // Luôn đóng EntityManager
            if (em.isOpen()) {
                em.close();
            }
        }
    }
}