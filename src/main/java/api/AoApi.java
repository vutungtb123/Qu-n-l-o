package api;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.TypedQuery;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import models.Shirt;
import utils.JpaUtil;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.List;

import com.fasterxml.jackson.databind.ObjectMapper;

@WebServlet("/AoApi/*")
public class AoApi extends HttpServlet {
    private static final long serialVersionUID = 1L;

    public AoApi() {
        super();
    }
    
    // Hàm thiết lập Header cho CORS (quan trọng để Vue gọi được API)
    private void setAccessControlHeaders(HttpServletResponse response) {
        response.setHeader("Access-Control-Allow-Origin", "http://localhost:5173");
        response.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        response.setHeader("Access-Control-Allow-Headers", "Content-Type, Authorization");
        response.setHeader("Access-Control-Allow-Credentials", "true");
        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/json");
    }

    // Xử lý Preflight request của trình duyệt
    @Override
    protected void doOptions(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        setAccessControlHeaders(resp);
        resp.setStatus(HttpServletResponse.SC_OK);
    }

    // --- GET: Lấy danh sách hoặc Chi tiết ---
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        setAccessControlHeaders(response);
        EntityManager em = JpaUtil.getEntityManager();
        ObjectMapper mapper = new ObjectMapper();
        String pathInfo = request.getPathInfo();

        try {
            if (pathInfo == null || pathInfo.equals("/")) {
                // Lấy tất cả
                TypedQuery<Shirt> query = em.createQuery("SELECT s FROM Shirt s", Shirt.class);
                List<Shirt> shirts = query.getResultList();
                mapper.writeValue(response.getWriter(), shirts);
            } else {
                // Lấy chi tiết theo ID (ví dụ: /AoApi/1)
                try {
                    String idStr = pathInfo.substring(1);
                    int id = Integer.parseInt(idStr);
                    Shirt shirt = em.find(Shirt.class, id);
                    
                    if (shirt != null) {
                        mapper.writeValue(response.getWriter(), shirt);
                    } else {
                        response.setStatus(404);
                        response.getWriter().write("{\"error\": \"Không tìm thấy sản phẩm\"}");
                    }
                } catch (NumberFormatException e) {
                    response.setStatus(400);
                    response.getWriter().write("{\"error\": \"ID không hợp lệ\"}");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            response.setStatus(500);
        } finally {
            em.close();
        }
    }

    // --- POST: Thêm mới ---
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        setAccessControlHeaders(response);
        EntityManager em = JpaUtil.getEntityManager();
        EntityTransaction trans = em.getTransaction();
        ObjectMapper mapper = new ObjectMapper();

        try {
            // Đọc JSON từ body request
            Shirt newShirt = mapper.readValue(request.getReader(), Shirt.class);
            
            // Logic thêm mới
            trans.begin();
            em.persist(newShirt);
            trans.commit();

            // Trả về đối tượng vừa tạo
            mapper.writeValue(response.getWriter(), newShirt);
        } catch (Exception e) {
            if (trans.isActive()) trans.rollback();
            e.printStackTrace();
            response.setStatus(500);
            response.getWriter().write("{\"error\": \"Lỗi khi thêm mới\"}");
        } finally {
            em.close();
        }
    }

    // --- PUT: Cập nhật ---
    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        setAccessControlHeaders(response);
        EntityManager em = JpaUtil.getEntityManager();
        EntityTransaction trans = em.getTransaction();
        ObjectMapper mapper = new ObjectMapper();
        String pathInfo = request.getPathInfo();

        try {
            if (pathInfo == null || pathInfo.equals("/")) {
                response.setStatus(400);
                return;
            }

            int id = Integer.parseInt(pathInfo.substring(1));
            
            // Đọc dữ liệu gửi lên
            Shirt dataInfo = mapper.readValue(request.getReader(), Shirt.class);

            trans.begin();
            Shirt existShirt = em.find(Shirt.class, id);
            
            if (existShirt != null) {
                // Cập nhật các trường dữ liệu
                existShirt.setName(dataInfo.getName());
                existShirt.setPrice(dataInfo.getPrice());
                existShirt.setStock(dataInfo.getStock());
                existShirt.setDescription(dataInfo.getDescription());
                // Cập nhật thêm category nếu cần xử lý logic riêng
                
                em.merge(existShirt);
                trans.commit();
                mapper.writeValue(response.getWriter(), existShirt);
            } else {
                response.setStatus(404);
                response.getWriter().write("{\"error\": \"Không tìm thấy để sửa\"}");
            }
        } catch (Exception e) {
            if (trans.isActive()) trans.rollback();
            e.printStackTrace();
            response.setStatus(500);
        } finally {
            em.close();
        }
    }

    // --- DELETE: Xóa ---
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        setAccessControlHeaders(response);
        EntityManager em = JpaUtil.getEntityManager();
        EntityTransaction trans = em.getTransaction();
        String pathInfo = request.getPathInfo();

        try {
            if (pathInfo == null || pathInfo.equals("/")) {
                response.setStatus(400);
                return;
            }

            int id = Integer.parseInt(pathInfo.substring(1));

            trans.begin();
            Shirt shirt = em.find(Shirt.class, id);
            if (shirt != null) {
                em.remove(shirt);
                trans.commit();
                response.getWriter().write("{\"message\": \"Xóa thành công\"}");
            } else {
                response.setStatus(404);
                response.getWriter().write("{\"error\": \"Không tìm thấy để xóa\"}");
            }
        } catch (Exception e) {
            if (trans.isActive()) trans.rollback();
            e.printStackTrace();
            response.setStatus(500);
        } finally {
            em.close();
        }
    }
}