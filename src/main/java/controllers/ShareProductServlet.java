package controllers;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import jakarta.persistence.EntityManager;
import models.Shirt;
import models.User;
import utils.EmailUtil; // Import file EmailUtil mới
import utils.JpaUtil;
import java.io.File;
import java.io.IOException;

@WebServlet("/api/share-product")
public class ShareProductServlet extends HttpServlet {
    
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // Thiết lập trả về JSON
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        HttpSession session = req.getSession();
        User currentUser = (User) session.getAttribute("currentUser");
        
        // 1. Kiểm tra đăng nhập
        if (currentUser == null) {
            resp.setStatus(401);
            resp.getWriter().write("{\"status\":\"error\", \"message\":\"Vui lòng đăng nhập để chia sẻ!\"}");
            return;
        }

        String emailTo = req.getParameter("email");
        String productIdStr = req.getParameter("productId");
        
        EntityManager em = JpaUtil.getEntityManager();
        try {
            // Kiểm tra dữ liệu đầu vào
            if (productIdStr == null || productIdStr.trim().isEmpty()) {
                throw new Exception("ID sản phẩm không hợp lệ!");
            }

            Shirt shirt = em.find(Shirt.class, Integer.parseInt(productIdStr));
            if (shirt == null) {
                throw new Exception("Sản phẩm không tồn tại!");
            }
            
            // 2. Tạo nội dung Email
            // Lấy URL cơ sở (ví dụ: http://localhost:8080/AoManager)
            String baseUrl = req.getScheme() + "://" + req.getServerName() + ":" + req.getServerPort() + req.getContextPath();
            String productLink = baseUrl + "/product-detail?id=" + shirt.getId();
            
            // --- XỬ LÝ ẢNH (Logic để hiển thị ảnh từ Localhost) ---
            String imagePathOnDisk = null; 
            String imgTagSrc = "https://via.placeholder.com/300"; // Ảnh mặc định nếu lỗi

            if (shirt.getImages() != null && !shirt.getImages().isEmpty()) {
                // Lấy tên file ảnh đầu tiên
                String fileName = shirt.getImages().get(0).getImageUrl();
                
                // Tìm đường dẫn thực tế trên ổ cứng server
                String realPath = getServletContext().getRealPath("/uploads");
                File file = new File(realPath, fileName);

                // Kiểm tra xem file có thật sự tồn tại trên ổ cứng không
                if (file.exists()) {
                    imagePathOnDisk = file.getAbsolutePath();
                    // Đổi src thành cid (Content-ID) để email hiểu là ảnh đính kèm
                    imgTagSrc = "cid:productImage"; 
                } else {
                    System.out.println("Cảnh báo: Không tìm thấy file ảnh tại " + file.getAbsolutePath());
                }
            }
            // -------------------------------

            String subject = "[AoManager] " + currentUser.getFullname() + " đã chia sẻ sản phẩm!";
            
            // Nội dung HTML
            String content = "<div style='font-family: Arial, sans-serif; border: 1px solid #ddd; padding: 20px; border-radius: 10px; max-width: 600px; margin: 0 auto;'>"
                    + "<h3 style='color: #333;'>Xin chào,</h3>"
                    + "<p>Bạn của bạn là <b>" + currentUser.getFullname() + "</b> nghĩ rằng bạn sẽ thích chiếc áo này:</p>"
                    + "<div style='text-align: center; margin: 20px 0;'>"
                    + "<img src='" + imgTagSrc + "' style='max-width: 100%; height: auto; border-radius: 8px; box-shadow: 0 0 10px rgba(0,0,0,0.1);' />"
                    + "<h2 style='color: #0d6efd; margin-top: 15px;'>" + shirt.getName() + "</h2>"
                    + "<p style='color: red; font-weight: bold; font-size: 22px; margin: 5px 0;'>" + String.format("%,.0f VNĐ", shirt.getPrice()) + "</p>"
                    + "<p style='color: #666;'>" + (shirt.getDescription() != null ? shirt.getDescription() : "") + "</p>"
                    + "<a href='" + productLink + "' style='background: #0d6efd; color: white; padding: 12px 25px; text-decoration: none; border-radius: 5px; display: inline-block; font-weight: bold;'>Xem chi tiết ngay</a>"
                    + "</div>"
                    + "<p style='font-size: 12px; color: #999; text-align: center; margin-top: 30px;'>Email tự động từ hệ thống AoManager.</p>"
                    + "</div>";

            // 3. Gửi Email (Gọi hàm mới sendEmailWithImage)
            EmailUtil.sendEmailWithImage(emailTo, subject, content, imagePathOnDisk);

            resp.getWriter().write("{\"status\":\"success\", \"message\":\"Đã gửi email thành công!\"}");

        } catch (Exception e) {
            e.printStackTrace();
            resp.setStatus(500);
            String errorMsg = e.getMessage() != null ? e.getMessage() : "Lỗi hệ thống";
            // Xử lý chuỗi lỗi để không phá vỡ cấu trúc JSON
            errorMsg = errorMsg.replace("\"", "'").replace("\n", " ");
            resp.getWriter().write("{\"status\":\"error\", \"message\":\"Lỗi: " + errorMsg + "\"}");
        } finally {
            em.close();
        }
    }
}