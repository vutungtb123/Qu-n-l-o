package controllers;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession; // Nhớ import HttpSession
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import utils.JpaUtil;
import models.Shirt;
import models.Category;
import models.User; // Nhớ import User

import java.io.IOException;
import java.util.List;

@WebServlet({"/home", ""})
public class HomeServlet extends HttpServlet {
    
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        EntityManager em = JpaUtil.getEntityManager();

        try {
            // 1. LẤY DANH MỤC (Giữ nguyên)
            String jpqlCat = "SELECT c FROM Category c";
            List<Category> categories = em.createQuery(jpqlCat, Category.class).getResultList();
            req.setAttribute("categories", categories);

            // --- 2. XỬ LÝ LỌC SẢN PHẨM ---
            
            // Lấy các tham số
            String keyword = req.getParameter("keyword");
            String categoryIdStr = req.getParameter("cid");
            String filter = req.getParameter("filter"); // Lấy tham số filter (liked/disliked)
            
            // Lấy User hiện tại để biết ai đang like/dislike
            HttpSession session = req.getSession();
            User currentUser = (User) session.getAttribute("currentUser");

            StringBuilder jpqlShirt = new StringBuilder("SELECT s FROM Shirt s WHERE 1=1");

            // LOGIC MỚI: Xử lý lọc Yêu thích / Đã ẩn
            if (filter != null) {
                // Nếu chưa đăng nhập mà bấm vào đây -> bắt đăng nhập
                if (currentUser == null) {
                    resp.sendRedirect(req.getContextPath() + "/views/login.jsp");
                    return;
                }

                if ("liked".equals(filter)) {
                    // Subquery: Tìm áo có trong bảng Reaction với type LIKE của user này
                    jpqlShirt.append(" AND s.id IN (SELECT r.shirt.id FROM ShirtReaction r WHERE r.user.id = :uid AND r.reactionType = 'LIKE')");
                } else if ("disliked".equals(filter)) {
                     // Subquery: Tìm áo có trong bảng Reaction với type DISLIKE của user này
                    jpqlShirt.append(" AND s.id IN (SELECT r.shirt.id FROM ShirtReaction r WHERE r.user.id = :uid AND r.reactionType = 'DISLIKE')");
                }
            }
            
            // Logic cũ: Tìm kiếm từ khóa
            if (keyword != null && !keyword.trim().isEmpty()) {
                jpqlShirt.append(" AND (s.name LIKE :keyword OR s.description LIKE :keyword)");
            }
            
            // Logic cũ: Lọc theo danh mục
            if (categoryIdStr != null && !categoryIdStr.trim().isEmpty()) {
                jpqlShirt.append(" AND s.category.id = :cid");
            }
            
            jpqlShirt.append(" ORDER BY s.id DESC");

            // Tạo Query
            TypedQuery<Shirt> query = em.createQuery(jpqlShirt.toString(), Shirt.class);

            // Set tham số
            if (filter != null && currentUser != null) {
                query.setParameter("uid", currentUser.getId());
            }
            if (keyword != null && !keyword.trim().isEmpty()) {
                query.setParameter("keyword", "%" + keyword + "%");
            }
            if (categoryIdStr != null && !categoryIdStr.trim().isEmpty()) {
                try {
                    query.setParameter("cid", Integer.parseInt(categoryIdStr));
                } catch (NumberFormatException e) {}
            }

            List<Shirt> shirts = query.getResultList();
            
            req.setAttribute("shirts", shirts);
            req.setAttribute("searchKeyword", keyword);

            req.getRequestDispatcher("/customer/index.jsp").forward(req, resp);

        } catch (Exception e) {
            e.printStackTrace();
            req.getRequestDispatcher("/customer/index.jsp").forward(req, resp);
        } finally {
            em.close();
        }
    }
    
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        doGet(req, resp);
    }
}