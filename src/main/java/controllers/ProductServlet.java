package controllers;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;
import models.Category;
import models.Shirt;
import models.ShirtImage;
import utils.JpaUtil;

import jakarta.persistence.EntityManager;
import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@WebServlet("/admin/products")
@MultipartConfig(
    fileSizeThreshold = 1024 * 1024 * 2,
    maxFileSize = 1024 * 1024 * 10,
    maxRequestSize = 1024 * 1024 * 50
)
public class ProductServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        EntityManager em = JpaUtil.getEntityManager();
        String action = req.getParameter("action");
        String idStr = req.getParameter("id");

        try {
            // --- LOGIC 1: XÓA SẢN PHẨM ---
            if ("delete".equals(action) && idStr != null) {
                try {
                    em.getTransaction().begin();
                    int id = Integer.parseInt(idStr);
                    Shirt shirt = em.find(Shirt.class, id);

                    if (shirt != null) {
                        // 1. Xóa file ảnh vật lý trên ổ cứng (cho sạch server)
                        String uploadPath = req.getServletContext().getRealPath("") + File.separator + "uploads";
                        if (shirt.getImages() != null) {
                            for (ShirtImage img : shirt.getImages()) {
                                File file = new File(uploadPath + File.separator + img.getImageUrl());
                                if (file.exists()) file.delete();
                            }
                        }
                        
                        // 2. Xóa trong Database (Cascade sẽ tự xóa ShirtImage)
                        em.remove(shirt);
                        req.getSession().setAttribute("message", "Đã xóa sản phẩm thành công!");
                    }
                    em.getTransaction().commit();
                } catch (Exception e) {
                    em.getTransaction().rollback();
                    e.printStackTrace();
                    req.getSession().setAttribute("error", "Lỗi khi xóa: " + e.getMessage());
                }
                resp.sendRedirect(req.getContextPath() + "/admin/products");
                return;
            }

            // --- LOGIC 2: HIỂN THỊ DANH SÁCH ---
            List<Shirt> shirts = em.createQuery("SELECT s FROM Shirt s ORDER BY s.id DESC", Shirt.class).getResultList();
            List<Category> categories = em.createQuery("SELECT c FROM Category c", Category.class).getResultList();

            req.setAttribute("shirts", shirts);
            req.setAttribute("categories", categories);
            req.setAttribute("contentPage", "/admin/product-manager.jsp");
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
            String idStr = req.getParameter("id"); // Lấy ID ẩn
            String name = req.getParameter("name");
            Double price = Double.parseDouble(req.getParameter("price"));
            int stock = Integer.parseInt(req.getParameter("stock"));
            String description = req.getParameter("description");
            int categoryId = Integer.parseInt(req.getParameter("categoryId"));

            em.getTransaction().begin();
            
            Shirt shirt;
            Category category = em.find(Category.class, categoryId);

            // --- KIỂM TRA: THÊM MỚI HAY CẬP NHẬT? ---
            if (idStr == null || idStr.isEmpty()) {
                // TRƯỜNG HỢP THÊM MỚI
                shirt = new Shirt();
                em.persist(shirt); // Tạo ID trước
                req.getSession().setAttribute("message", "Thêm sản phẩm thành công!");
            } else {
                // TRƯỜNG HỢP CẬP NHẬT
                shirt = em.find(Shirt.class, Integer.parseInt(idStr));
                req.getSession().setAttribute("message", "Cập nhật sản phẩm thành công!");
            }

            // Cập nhật thông tin chung
            shirt.setName(name);
            shirt.setPrice(price);
            shirt.setStock(stock);
            shirt.setDescription(description);
            shirt.setCategory(category);

            // --- XỬ LÝ ẢNH (DÙNG CHUNG CHO CẢ THÊM VÀ SỬA) ---
            // Nếu là sửa: Ảnh mới sẽ được THÊM VÀO danh sách ảnh cũ
            String uploadPath = req.getServletContext().getRealPath("") + File.separator + "uploads";
            File uploadDir = new File(uploadPath);
            if (!uploadDir.exists()) uploadDir.mkdir();

            List<ShirtImage> currentImages = shirt.getImages();
            if (currentImages == null) currentImages = new ArrayList<>();

            Collection<Part> parts = req.getParts();
            for (Part part : parts) {
                if (part.getName().equals("imageFiles") && part.getSize() > 0) {
                    String fileName = Paths.get(part.getSubmittedFileName()).getFileName().toString();
                    String uniqueFileName = System.currentTimeMillis() + "_" + fileName;
                    part.write(uploadPath + File.separator + uniqueFileName);

                    ShirtImage imgObj = new ShirtImage();
                    imgObj.setImageUrl(uniqueFileName);
                    imgObj.setShirt(shirt);
                    
                    em.persist(imgObj);
                    currentImages.add(imgObj); // Thêm vào list hiện tại
                }
            }
            
            shirt.setImages(currentImages);
            em.getTransaction().commit();

        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            e.printStackTrace();
            req.getSession().setAttribute("error", "Lỗi: " + e.getMessage());
        } finally {
            em.close();
        }

        resp.sendRedirect(req.getContextPath() + "/admin/products");
    }
}