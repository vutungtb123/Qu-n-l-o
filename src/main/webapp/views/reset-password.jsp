<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html>
<head>
    <title>Đặt lại mật khẩu</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <style>.container-auth { max-width: 400px; margin-top: 50px; padding: 20px; border: 1px solid #ddd; border-radius: 10px; }</style>
</head>
<body>
<div class="container container-auth">
    <h3 class="text-center">Mật khẩu mới</h3>
    
    <% if(request.getAttribute("error") != null) { %>
        <div class="alert alert-danger"><%= request.getAttribute("error") %></div>
    <% } %>

    <form action="<%= request.getContextPath() %>/forgot-password" method="post">
        <input type="hidden" name="action" value="reset_pass">
        <div class="mb-3">
            <label>Mật khẩu mới:</label>
            <input type="password" name="new_password" class="form-control" required>
        </div>
        <div class="mb-3">
            <label>Xác nhận mật khẩu:</label>
            <input type="password" name="confirm_password" class="form-control" required>
        </div>
        <button type="submit" class="btn btn-success w-100">Xác nhận</button>
    </form>
</div>
</body>
</html>