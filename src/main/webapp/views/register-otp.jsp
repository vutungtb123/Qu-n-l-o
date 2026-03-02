<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html>
<head>
    <title>Xác thực OTP</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <style>.container-auth { max-width: 400px; margin-top: 50px; padding: 20px; border: 1px solid #ddd; border-radius: 10px; }</style>
</head>
<body>
<div class="container container-auth">
    <h3 class="text-center">Nhập Mã OTP</h3>
    <p class="text-center text-muted">Mã đã gửi về email của bạn (Hiệu lực 2 phút)</p>
    
    <% if(request.getAttribute("error") != null) { %>
        <div class="alert alert-danger"><%= request.getAttribute("error") %></div>
    <% } %>

    <form action="<%= request.getContextPath() %>/register" method="post">
        <input type="hidden" name="action" value="verify">
        <div class="mb-3">
            <input type="text" name="otp" class="form-control text-center" placeholder="Nhập 6 số OTP" maxlength="6" required style="font-size: 24px; letter-spacing: 5px;">
        </div>
        <button type="submit" class="btn btn-primary w-100">Xác nhận</button>
    </form>
</div>
</body>
</html>