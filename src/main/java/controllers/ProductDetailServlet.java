package controllers;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import jakarta.persistence.*;
import models.Shirt;
import models.User;
import utils.JpaUtil;
import java.io.IOException;

@WebServlet("/product-detail")
public class ProductDetailServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String idStr = req.getParameter("id");
        if (idStr == null) {
            resp.sendRedirect(req.getContextPath() + "/home");
            return;
        }

        EntityManager em = JpaUtil.getEntityManager();
        EntityTransaction trans = em.getTransaction();

        try {
            trans.begin();

            // 1. Tìm sản phẩm
            Shirt shirt = em.find(Shirt.class, Integer.parseInt(idStr));
            if (shirt == null) {
                resp.sendRedirect(req.getContextPath() + "/home");
                return;
            }

            // 2. Tăng view (Mỗi lần F5 là tăng 1)
            shirt.setViewCount(shirt.getViewCount() + 1);
            
            // 3. Kiểm tra User đã Like chưa (Để hiển thị trái tim đỏ hay xám)
            boolean isLiked = false;
            HttpSession session = req.getSession();
            User currentUser = (User) session.getAttribute("currentUser");
            
            if (currentUser != null) {
                String jpql = "SELECT COUNT(r) FROM ShirtReaction r WHERE r.user.id = :uid AND r.shirt.id = :sid AND r.reactionType = 'LIKE'";
                Long count = em.createQuery(jpql, Long.class)
                        .setParameter("uid", currentUser.getId())
                        .setParameter("sid", shirt.getId())
                        .getSingleResult();
                isLiked = count > 0;
            }

            trans.commit(); // Lưu viewCount mới vào DB

            req.setAttribute("shirt", shirt);
            req.setAttribute("isLiked", isLiked);
            
            req.getRequestDispatcher("/customer/product-detail.jsp").forward(req, resp);

        } catch (Exception e) {
            if (trans.isActive()) trans.rollback();
            e.printStackTrace();
            resp.sendRedirect(req.getContextPath() + "/home");
        } finally {
            em.close();
        }
    }
}