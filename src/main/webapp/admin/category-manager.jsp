<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>


<%
    String message = (String) session.getAttribute("message");
    if (message != null) {
%>
    <script>
        alert("<%= message %>");
    </script>
<%
        session.removeAttribute("message");
    }
%>


<%
    String error = (String) session.getAttribute("error");
    if (error != null) {
%>
    <script>
        // Hiển thị popup cảnh báo
        alert("CẢNH BÁO: <%= error %>");
    </script>
<%
        // Xóa session để không hiện lại khi f5
        session.removeAttribute("error");
    }
%>

<div class="card shadow-sm">
    <div class="card-body">
        <h4 class="card-title mb-4 text-primary"><i class="fa-solid fa-list-ul me-2"></i>Quản lý Danh mục</h4>

        <div class="mb-3">
            <label class="form-label fw-bold">Tìm kiếm danh mục:</label>
            <div class="input-group">
                <span class="input-group-text bg-white"><i class="fa-solid fa-magnifying-glass text-secondary"></i></span>
                <input type="text" id="searchInput" onkeyup="searchTable()" class="form-control" placeholder="Nhập tên loại sản phẩm để lọc...">
            </div>
        </div>



        <form action="${pageContext.request.contextPath}/admin/categories" method="post" class="mb-4">
            <label class="form-label fw-bold" id="formTitle">Thêm loại mới:</label>
            <div class="input-group">
                <input type="hidden" id="categoryId" name="categoryId">
                
                <input type="text" id="categoryName" name="categoryName" class="form-control" placeholder="Nhập tên danh mục..." required>
                
                <button type="submit" id="btnSubmit" class="btn btn-success"><i class="fa-solid fa-plus me-1"></i> Thêm</button>
                
                <button type="button" id="btnReset" onclick="resetForm()" class="btn btn-secondary" style="display: none;">Hủy</button>
            </div>
            <small class="text-muted fst-italic">* Click vào dòng trong bảng để chỉnh sửa.</small>
        </form>

        <hr class="my-4 border-2">

        <div class="table-responsive">
            <table class="table table-hover table-bordered" id="categoryTable">
                <thead class="table-light">
                    <tr>
                        <th style="width: 10%">ID</th>
                        <th>Tên Danh Mục</th>
                        <th style="width: 15%" class="text-center">Hành động</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach items="${categories}" var="c">
                        <tr style="cursor: pointer;" onclick="fillForm('${c.id}', '${c.name}')">
                            <td>${c.id}</td>
                            <td>${c.name}</td>
                            <td class="text-center">
                                <a href="#" onclick="confirmDelete('${c.id}'); event.stopPropagation();" class="btn btn-sm btn-danger">
                                    <i class="fa-solid fa-trash"></i>
                                </a>
                            </td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>
        </div>
    </div>
</div>

<script>
    // --- PHẦN 1: LOGIC TÌM KIẾM TIẾNG VIỆT (ĐÃ FIX) ---

    // Hàm hỗ trợ xóa dấu Tiếng Việt (Ví dụ: "Áo dài" -> "ao dai")
    function removeVietnameseTones(str) {
        if (!str) return "";
        str = str.toLowerCase();
        str = str.normalize("NFD").replace(/[\u0300-\u036f]/g, "");
        str = str.replace(/đ/g, "d");
        return str;
    }

    // Hàm tìm kiếm chính
    function searchTable() {
        var input = document.getElementById("searchInput");
        // Chuyển từ khóa tìm kiếm về dạng không dấu
        var filter = removeVietnameseTones(input.value); 
        
        var table = document.getElementById("categoryTable");
        var tr = table.getElementsByTagName("tr");

        for (var i = 1; i < tr.length; i++) { 
            var td = tr[i].getElementsByTagName("td")[1]; // Cột tên
            if (td) {
                var txtValue = td.textContent || td.innerText;
                // Chuyển nội dung trong bảng về dạng không dấu trước khi so sánh
                var normalizedTxt = removeVietnameseTones(txtValue);
                
                if (normalizedTxt.indexOf(filter) > -1) {
                    tr[i].style.display = ""; // Hiện
                } else {
                    tr[i].style.display = "none"; // Ẩn
                }
            }
        }
    }

    // --- PHẦN 2: CÁC LOGIC KHÁC (GIỮ NGUYÊN) ---

    // Hàm điền dữ liệu lên form khi click vào bảng
    function fillForm(id, name) {
        document.getElementById("categoryId").value = id;
        document.getElementById("categoryName").value = name;
        
        // Đổi giao diện sang chế độ Cập nhật
        document.getElementById("btnSubmit").innerHTML = '<i class="fa-solid fa-save me-1"></i> Cập nhật';
        document.getElementById("btnSubmit").className = "btn btn-warning";
        document.getElementById("formTitle").innerText = "Cập nhật loại sản phẩm:";
        document.getElementById("btnReset").style.display = "block"; 
    }

    // Hàm Reset form về chế độ Thêm mới
    function resetForm() {
        document.getElementById("categoryId").value = "";
        document.getElementById("categoryName").value = "";
        
        // Đổi giao diện về chế độ Thêm
        document.getElementById("btnSubmit").innerHTML = '<i class="fa-solid fa-plus me-1"></i> Thêm';
        document.getElementById("btnSubmit").className = "btn btn-success";
        document.getElementById("formTitle").innerText = "Thêm loại mới:";
        document.getElementById("btnReset").style.display = "none";
    }

    // Hàm xác nhận xóa
    function confirmDelete(id) {
        if (confirm("Bạn có chắc chắn muốn xóa danh mục này không?")) {
            window.location.href = "${pageContext.request.contextPath}/admin/categories?action=delete&id=" + id;
        }
    }
</script>