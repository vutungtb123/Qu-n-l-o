<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="models.User" %>
<%
    // --- BẢO MẬT: GIỮ NGUYÊN CODE CŨ ---
    User user = (User) session.getAttribute("currentUser");
    if (user == null || !"ADMIN".equals(user.getRole())) {
        response.sendRedirect("../views/login.jsp");
        return;
    }

    // Lấy tên trang con cần hiển thị (do Servlet truyền về)
    // Nếu biến này null -> Tức là đang ở trang chủ Dashboard
    String contentPage = (String) request.getAttribute("contentPage");
%>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>Admin Dashboard</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css" rel="stylesheet">

    <style>
        /* --- GIỮ NGUYÊN CSS CŨ CỦA BẠN --- */
        body { background-color: #f5f7fa; }
        .sidebar-container {
            background-color: #ffffff;
            min-height: calc(100vh - 56px);
            box-shadow: 2px 0 10px rgba(0,0,0,0.05);
            padding-top: 20px;
            padding-bottom: 20px;
        }
        .sidebar-link {
            display: flex; align-items: center; padding: 15px 25px;
            color: #6c757d; text-decoration: none; transition: all 0.3s ease;
            font-weight: 500; border-left: 4px solid transparent;
        }
        .sidebar-link i { margin-right: 15px; width: 20px; text-align: center; font-size: 1.1rem; }
        .sidebar-link:hover { background-color: #f8f9fa; color: #0d6efd; border-left-color: #0d6efd; }
        .sidebar-link:hover i { color: #0d6efd; }
        
        /* Class active sẽ được gán động bằng Java bên dưới */
        .sidebar-link.active {
            background-color: #eef2ff; color: #0d6efd; border-left-color: #0d6efd; font-weight: 600;
        }
        .sidebar-link.active i { color: #0d6efd; }
        .main-content { padding: 30px; }
    </style>
</head>
<body>

<nav class="navbar navbar-expand-lg navbar-dark bg-primary sticky-top">
  <div class="container-fluid">
    <a class="navbar-brand fw-bold ps-3" href="dashboard.jsp"><i class="fa-solid fa-user-shield me-2"></i>ADMIN PAGE</a>
   <div class="d-flex align-items-center pe-3">
    <span class="text-white me-3">Xin chào, <strong><%= user.getFullname() %></strong></span>
    
    <a href="${pageContext.request.contextPath}/logout" 
       class="btn btn-outline-light btn-sm"
       onclick="return confirm('Bạn có chắc chắn muốn đăng xuất không?');">
        <i class="fa-solid fa-right-from-bracket me-1"></i> Đăng xuất
    </a>
</div>
  </div>
</nav>

<div class="container-fluid">
    <div class="row">
        <div class="col-md-3 col-lg-2 p-0 sidebar-container">
            <div class="d-flex flex-column">
                
                <a href="dashboard.jsp" class="sidebar-link <%= contentPage == null ? "active" : "" %>">
                    <i class="fa-solid fa-house"></i>
                    Tổng quan (Dashboard)
                </a>

                <a href="${pageContext.request.contextPath}/admin/categories" 
                   class="sidebar-link <%= (contentPage != null && contentPage.contains("category")) ? "active" : "" %>">
                    <i class="fa-solid fa-list-ul"></i>
                    Quản lý Danh mục
                </a>

               <a href="${pageContext.request.contextPath}/admin/products" 
   class="sidebar-link <%= (contentPage != null && contentPage.contains("product")) ? "active" : "" %>">
    <i class="fa-solid fa-shirt"></i>
    Quản lý Sản phẩm (Áo)
</a>

                <a href="#" class="sidebar-link">
                    <i class="fa-solid fa-cart-shopping"></i>
                    Quản lý Đơn hàng
                </a>
                <a href="${pageContext.request.contextPath}/admin/users" 
   class="sidebar-link <%= (contentPage != null && contentPage.contains("user")) ? "active" : "" %>">
    <i class="fa-solid fa-users"></i>
    Quản lý Người dùng
</a>
                 <hr class="my-2 text-secondary opacity-25">
                 <a href="#" class="sidebar-link">
                    <i class="fa-solid fa-gear"></i>
                    Cấu hình hệ thống
                </a>
            </div>
        </div>

        <div class="col-md-9 col-lg-10 main-content">
            
            <% 
                // LOGIC QUAN TRỌNG:
                // Nếu contentPage khác null -> Nhúng file JSP con vào (Ví dụ: category-manager.jsp)
                // Nếu contentPage bằng null -> Hiển thị Dashboard mặc định
                if (contentPage != null) {
            %>
            
                <jsp:include page="<%= contentPage %>" />
                
            <% 
                } else { 
            %>
            
                <div class="alert alert-info" role="alert">
                  <i class="fa-solid fa-info-circle me-2"></i> Chào mừng quay trở lại! Đây là trang tổng quan hệ thống.
                </div>

                <div class="row mb-4">
                    <div class="col-md-4">
                        <div class="card text-white bg-primary mb-3 shadow-sm">
                            <div class="card-body">
                                <h5 class="card-title">Tổng đơn hàng</h5>
                                <p class="card-text fs-3 fw-bold">120</p>
                            </div>
                        </div>
                    </div>
                    <div class="col-md-4">
                        <div class="card text-white bg-success mb-3 shadow-sm">
                            <div class="card-body">
                                <h5 class="card-title">Doanh thu ngày</h5>
                                <p class="card-text fs-3 fw-bold">5.000.000 đ</p>
                            </div>
                        </div>
                    </div>
                    <div class="col-md-4">
                        <div class="card text-white bg-warning mb-3 shadow-sm">
                            <div class="card-body">
                                <h5 class="card-title">Khách hàng mới</h5>
                                <p class="card-text fs-3 fw-bold">15</p>
                            </div>
                        </div>
                    </div>
                </div>

                <div style="height: 300px; border: 2px dashed #ccc; display: flex; align-items: center; justify-content: center; color: #999; border-radius: 8px;">
                    <h3 class="fw-light">Khu vực biểu đồ thống kê</h3>
                </div>

            <% 
                } 
            %>
            
        </div>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>