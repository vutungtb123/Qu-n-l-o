<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<%-- HIỂN THỊ THÔNG BÁO --%>
<%
    String message = (String) session.getAttribute("message");
    String error = (String) session.getAttribute("error");
    if (message != null) {
%>
    <div class="alert alert-success alert-dismissible fade show">
        <i class="fa-solid fa-check-circle me-2"></i> <%= message %>
        <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
    </div>
<% session.removeAttribute("message"); } %>
<% if (error != null) { %>
    <div class="alert alert-danger alert-dismissible fade show">
        <i class="fa-solid fa-exclamation-triangle me-2"></i> <%= error %>
        <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
    </div>
<% session.removeAttribute("error"); } %>

<div class="card shadow-sm">
    <div class="card-body">
        <h4 class="card-title mb-4 text-primary"><i class="fa-solid fa-users me-2"></i>Quản lý Khách hàng</h4>

        <div class="mb-3">
            <label class="form-label fw-bold">Tìm kiếm người dùng:</label>
            <div class="input-group">
                <span class="input-group-text bg-white"><i class="fa-solid fa-magnifying-glass text-secondary"></i></span>
                <input type="text" id="searchInput" onkeyup="searchTable()" class="form-control" placeholder="Nhập tên hoặc email để tìm...">
            </div>
        </div>

        <hr>

        <form action="${pageContext.request.contextPath}/admin/users" method="post" class="mb-5">
            <h6 class="text-uppercase fw-bold text-secondary mb-3" id="formTitle">Thêm khách hàng mới</h6>
            
            <input type="hidden" name="id" id="userId">

            <div class="row g-3">
                <div class="col-md-6">
                    <label class="form-label">Họ và tên <span class="text-danger">*</span></label>
                    <input type="text" name="fullname" id="fullname" class="form-control" required>
                </div>
                
                <div class="col-md-6">
                    <label class="form-label">Email <span class="text-danger">*</span></label>
                    <input type="email" name="email" id="email" class="form-control" required>
                </div>

                <div class="col-md-12">
                    <label class="form-label">Mật khẩu</label>
                    <input type="password" name="password" id="password" class="form-control" placeholder="Nhập mật khẩu...">
                    <small class="text-muted fst-italic" id="passNote">* Mặc định cho khách mới.</small>
                </div>

                <div class="col-12 mt-3">
                    <button type="submit" id="btnSubmit" class="btn btn-primary px-4"><i class="fa-solid fa-plus me-1"></i> Lưu Khách Hàng</button>
                    <button type="button" id="btnReset" onclick="resetForm()" class="btn btn-secondary px-4">Làm mới</button>
                </div>
            </div>
        </form>

        <div class="table-responsive">
            <table class="table table-hover table-bordered align-middle" id="userTable">
                <thead class="table-light text-center">
                    <tr>
                        <th width="5%">ID</th>
                        <th>Họ tên</th>
                        <th>Email</th>
                        <th width="15%">Vai trò (Role)</th>
                        <th width="10%">Hành động</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach items="${users}" var="u">
                        <tr style="cursor: pointer;" onclick="fillForm('${u.id}', '${u.fullname}', '${u.email}')">
                            <td class="text-center">${u.id}</td>
                            <td class="fw-bold text-primary">${u.fullname}</td>
                            <td>${u.email}</td>
                            <td class="text-center">
                                <c:choose>
                                    <c:when test="${u.role == 'ADMIN'}">
                                        <span class="badge bg-danger">ADMIN</span>
                                    </c:when>
                                    <c:otherwise>
                                        <span class="badge bg-success">CUSTOMER</span>
                                    </c:otherwise>
                                </c:choose>
                            </td>
                            <td class="text-center">
                                <c:if test="${u.role != 'ADMIN'}">
                                    <a href="#" onclick="confirmDelete('${u.id}'); event.stopPropagation();" class="btn btn-sm btn-outline-danger" title="Xóa khách hàng">
                                        <i class="fa-solid fa-trash"></i>
                                    </a>
                                </c:if>
                                <c:if test="${u.role == 'ADMIN'}">
                                    <span class="text-muted small"><i class="fa-solid fa-lock"></i></span>
                                </c:if>
                            </td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>
        </div>
    </div>
</div>

<script>
    // 1. Hàm Fill Form
    function fillForm(id, fullname, email) {
        document.getElementById("userId").value = id;
        document.getElementById("fullname").value = fullname;
        document.getElementById("email").value = email;
        
        // Reset ô mật khẩu (để trống vì không nên hiện pass cũ)
        document.getElementById("password").value = ""; 
        document.getElementById("passNote").innerText = "* Bỏ trống nếu không muốn đổi mật khẩu.";

        // Đổi nút bấm
        document.getElementById("formTitle").innerText = "Cập nhật thông tin (ID: " + id + ")";
        var btn = document.getElementById("btnSubmit");
        btn.innerHTML = '<i class="fa-solid fa-save me-1"></i> Cập nhật';
        btn.className = "btn btn-warning px-4 text-white";
        
        // Cuộn lên form
        document.querySelector('.card-body').scrollIntoView({ behavior: 'smooth' });
    }

    // 2. Hàm Reset Form
    function resetForm() {
        document.getElementById("userId").value = "";
        document.getElementById("fullname").value = "";
        document.getElementById("email").value = "";
        document.getElementById("password").value = "";
        document.getElementById("passNote").innerText = "* Mặc định cho khách mới.";

        document.getElementById("formTitle").innerText = "Thêm khách hàng mới";
        var btn = document.getElementById("btnSubmit");
        btn.innerHTML = '<i class="fa-solid fa-plus me-1"></i> Lưu Khách Hàng';
        btn.className = "btn btn-primary px-4";
    }

    // 3. Hàm Xóa
    function confirmDelete(id) {
        if (confirm("Bạn có chắc chắn muốn xóa khách hàng này không?")) {
            window.location.href = "${pageContext.request.contextPath}/admin/users?action=delete&id=" + id;
        }
    }

    // 4. Tìm kiếm
    function removeVietnameseTones(str) {
        if (!str) return "";
        str = str.toLowerCase();
        str = str.normalize("NFD").replace(/[\u0300-\u036f]/g, "");
        str = str.replace(/đ/g, "d");
        return str;
    }

    function searchTable() {
        var input = document.getElementById("searchInput");
        var filter = removeVietnameseTones(input.value);
        var table = document.getElementById("userTable");
        var tr = table.getElementsByTagName("tr");

        for (var i = 1; i < tr.length; i++) {
            var tdName = tr[i].getElementsByTagName("td")[1]; // Cột Tên
            var tdEmail = tr[i].getElementsByTagName("td")[2]; // Cột Email

            if (tdName && tdEmail) {
                var txtName = tdName.textContent || tdName.innerText;
                var txtEmail = tdEmail.textContent || tdEmail.innerText;
                
                var normName = removeVietnameseTones(txtName);
                var normEmail = removeVietnameseTones(txtEmail);

                if (normName.indexOf(filter) > -1 || normEmail.indexOf(filter) > -1) {
                    tr[i].style.display = "";
                } else {
                    tr[i].style.display = "none";
                }
            }
        }
    }
</script>