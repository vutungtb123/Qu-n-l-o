package controllers;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import jakarta.persistence.*;
import models.Shirt;
import models.ShirtReaction;
import models.User;
import utils.JpaUtil;
import java.io.IOException;

@WebServlet("/api/toggle-like")
public class ToggleLikeServlet extends HttpServlet {
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json");
        
        HttpSession session = req.getSession();
        User user = (User) session.getAttribute("currentUser");

        // Nếu chưa đăng nhập
        if (user == null) {
            resp.setStatus(401); 
            resp.getWriter().write("{\"status\":\"error\", \"message\":\"Login required\"}");
            return;
        }

        int shirtId = Integer.parseInt(req.getParameter("shirtId"));
        EntityManager em = JpaUtil.getEntityManager();
        EntityTransaction trans = em.getTransaction();
        
        String action = "";
        int newLikeCount = 0;

        try {
            trans.begin();
            Shirt shirt = em.find(Shirt.class, shirtId);
            
            // Tìm xem đã like chưa
            String jpql = "SELECT r FROM ShirtReaction r WHERE r.user.id = :uid AND r.shirt.id = :sid AND r.reactionType = 'LIKE'";
            TypedQuery<ShirtReaction> query = em.createQuery(jpql, ShirtReaction.class)
                    .setParameter("uid", user.getId())
                    .setParameter("sid", shirtId);

            try {
                // Đã like -> Xóa (Unlike)
                ShirtReaction reaction = query.getSingleResult();
                em.remove(reaction);
                shirt.setTotalLikes(Math.max(0, shirt.getTotalLikes() - 1));
                action = "unliked";
            } catch (NoResultException e) {
                // Chưa like -> Tạo mới (Like)
                ShirtReaction reaction = new ShirtReaction();
                reaction.setUser(user); // Lưu ý: Cần fetch lại User từ DB nếu entity user bị detached, nhưng ở mức cơ bản thì set tạm object session
                reaction.setShirt(shirt);
                reaction.setReactionType("LIKE");
                em.persist(reaction);
                shirt.setTotalLikes(shirt.getTotalLikes() + 1);
                action = "liked";
            }
            
            newLikeCount = shirt.getTotalLikes();
            trans.commit();
            
            // Trả về JSON kết quả
            resp.getWriter().write("{\"status\":\"success\", \"action\":\"" + action + "\", \"totalLikes\":" + newLikeCount + "}");

        } catch (Exception e) {
            if (trans.isActive()) trans.rollback();
            e.printStackTrace();
            resp.setStatus(500);
        } finally {
            em.close();
        }
    }
}