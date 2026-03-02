<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html>
<head>
    <title>Đăng Nhập - AoManager</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <style>
        .highlight-link { color: #007bff; font-weight: bold; text-decoration: none; }
        .highlight-link:hover { text-decoration: underline; color: #0056b3; }
        .container-auth { max-width: 400px; margin-top: 50px; padding: 20px; border: 1px solid #ddd; border-radius: 10px; box-shadow: 0 0 10px rgba(0,0,0,0.1); }
    </style>
</head>
<body>
<div class="container container-auth">
    <h2 class="text-center mb-4">Đăng Nhập</h2>
    
    <% 
        // --- PHẦN SỬA ĐỔI: Logic hiển thị lỗi thông minh hơn ---
        String errorMsg = (String) request.getAttribute("error"); // 1. Lấy lỗi từ Servlet (Sai mật khẩu, ko tìm thấy user...)
        
        if (errorMsg == null) {
            errorMsg = request.getParameter("error"); // 2. Nếu không có, lấy lỗi từ URL (?error=Vui lòng đăng nhập...)
        }

        if (errorMsg != null && !errorMsg.isEmpty()) { 
    %>
        <div class="alert alert-danger text-center"><%= errorMsg %></div>
    <% } %>
    <form action="<%= request.getContextPath() %>/login" method="post">
        <div class="mb-3">
            <label>Tên đăng nhập (Họ và tên):</label>
            <input type="text" name="fullname" class="form-control" placeholder="Nhập tên tài khoản của bạn" required>
        </div>
        <div class="mb-3">
            <label>Mật khẩu:</label>
            <input type="password" name="password" class="form-control" required>
        </div>
        <button type="submit" class="btn btn-primary w-100">Đăng Nhập</button>
    </form>

    <div class="mt-3 text-center">
        <p>Bạn chưa có tài khoản? 
            <a href="<%= request.getContextPath() %>/views/register.jsp" class="highlight-link">Tạo tài khoản ngay</a>
        </p>
        <p>
            <a href="<%= request.getContextPath() %>/views/forgot-email.jsp" class="highlight-link">Quên mật khẩu?</a>
        </p>
    </div>
</div>
</body>
</html>