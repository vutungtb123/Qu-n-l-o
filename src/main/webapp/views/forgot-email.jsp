<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html>
<head>
    <title>Quên Mật Khẩu</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <style>.container-auth { max-width: 400px; margin-top: 50px; padding: 20px; border: 1px solid #ddd; border-radius: 10px; }</style>
</head>
<body>
<div class="container container-auth">
    <h3 class="text-center">Quên Mật Khẩu</h3>
    
    <% if(request.getAttribute("error") != null) { %>
        <div class="alert alert-danger"><%= request.getAttribute("error") %></div>
    <% } %>

    <form action="<%= request.getContextPath() %>/forgot-password" method="post">
        <input type="hidden" name="action" value="send_otp">
        <div class="mb-3">
            <label>Nhập Email của bạn:</label>
            <input type="email" name="email" class="form-control" required>
        </div>
        <button type="submit" class="btn btn-primary w-100">Gửi OTP</button>
        <div class="mt-2 text-center">
            <a href="login.jsp">Quay lại đăng nhập</a>
        </div>
    </form>
</div>
</body>
</html>