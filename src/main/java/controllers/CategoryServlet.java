package controllers;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import models.Category;
import utils.JpaUtil;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import java.io.IOException;
import java.util.List;

@WebServlet("/admin/categories")
public class CategoryServlet extends HttpServlet {

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
	    EntityManager em = JpaUtil.getEntityManager();
	    String action = req.getParameter("action");
	    String idStr = req.getParameter("id");

	    try {
	        // --- LOGIC XÓA (ĐÃ NÂNG CẤP) ---
	        if ("delete".equals(action) && idStr != null) {
	            try {
	                em.getTransaction().begin();
	                int catId = Integer.parseInt(idStr);
	                Category cat = em.find(Category.class, catId);

	                if (cat != null) {
	                    // BƯỚC 1: KIỂM TRA XEM DANH MỤC CÓ CHỨA SẢN PHẨM KHÔNG?
	                    // Câu lệnh JPQL đếm số lượng áo thuộc danh mục này
	                    String countJpql = "SELECT COUNT(s) FROM Shirt s WHERE s.category.id = :catId";
	                    
	                    Long productCount = em.createQuery(countJpql, Long.class)
	                                          .setParameter("catId", catId)
	                                          .getSingleResult();

	                    if (productCount > 0) {
	                        // TRƯỜNG HỢP CÓ SẢN PHẨM -> KHÔNG CHO XÓA
	                        // Gửi thông báo lỗi về session
	                        req.getSession().setAttribute("error", "Không thể xóa! Danh mục này đang chứa " + productCount + " sản phẩm. Bạn phải xóa toàn bộ sản phẩm thuộc danh mục này trước!");
	                    } else {
	                        // TRƯỜNG HỢP KHÔNG CÓ SẢN PHẨM -> CHO PHÉP XÓA
	                        em.remove(cat);
	                        req.getSession().setAttribute("message", "Đã xóa thành công!");
	                    }
	                }
	                em.getTransaction().commit();
	            } catch (Exception e) {
	                if (em.getTransaction().isActive()) em.getTransaction().rollback();
	                e.printStackTrace();
	                req.getSession().setAttribute("error", "Lỗi hệ thống: " + e.getMessage());
	            }
	            // Xóa xong (hoặc lỗi) thì load lại trang
	            resp.sendRedirect(req.getContextPath() + "/admin/categories");
	            return; 
	        }

	        // --- LOGIC HIỂN THỊ DANH SÁCH (GIỮ NGUYÊN) ---
	        String jpql = "SELECT c FROM Category c";
	        TypedQuery<Category> query = em.createQuery(jpql, Category.class);
	        List<Category> list = query.getResultList();

	        req.setAttribute("categories", list);
	        req.setAttribute("contentPage", "/admin/category-manager.jsp");
	        req.getRequestDispatcher("/admin/dashboard.jsp").forward(req, resp);

	    } finally {
	        if (em.isOpen()) em.close();
	    }
	}

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        
        // Lấy dữ liệu từ form
        String name = req.getParameter("categoryName");
        String idStr = req.getParameter("categoryId"); // Lấy ID ẩn

        EntityManager em = JpaUtil.getEntityManager();
        try {
            em.getTransaction().begin();

            if (idStr == null || idStr.isEmpty()) {
                // --- TRƯỜNG HỢP 1: THÊM MỚI (Không có ID) ---
                Category cat = new Category();
                cat.setName(name);
                em.persist(cat);
            } else {
                // --- TRƯỜNG HỢP 2: CẬP NHẬT (Có ID) ---
                int id = Integer.parseInt(idStr);
                Category cat = em.find(Category.class, id);
                if (cat != null) {
                    cat.setName(name);
                    // Khi transaction commit, JPA tự động update những thay đổi
                }
            }

            em.getTransaction().commit();
        } catch (Exception e) {
            em.getTransaction().rollback();
            e.printStackTrace();
        } finally {
            em.close();
        }

        resp.sendRedirect(req.getContextPath() + "/admin/categories");
    }
}