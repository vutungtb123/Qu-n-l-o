<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<%-- GIỮ NGUYÊN PHẦN HIỂN THỊ THÔNG BÁO --%>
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
        <h4 class="card-title mb-4 text-primary"><i class="fa-solid fa-shirt me-2"></i>Quản lý Sản phẩm (Áo)</h4>

        <div class="row g-2 mb-4 p-3 bg-light rounded border">
            <div class="col-md-6">
                <label class="form-label fw-bold small">Tìm theo tên:</label>
                <div class="input-group">
                    <span class="input-group-text bg-white"><i class="fa-solid fa-magnifying-glass"></i></span>
                    <input type="text" id="searchName" onkeyup="filterProduct()" class="form-control" placeholder="Nhập tên áo...">
                </div>
            </div>
            <div class="col-md-6">
                <label class="form-label fw-bold small">Lọc theo loại:</label>
                <select id="searchCategory" onchange="filterProduct()" class="form-select">
                    <option value="ALL">-- Tất cả loại --</option>
                    <c:forEach items="${categories}" var="cat">
                        <option value="${cat.name}">${cat.name}</option>
                    </c:forEach>
                </select>
            </div>
        </div>

        <hr>

        <form action="${pageContext.request.contextPath}/admin/products" method="post" enctype="multipart/form-data" class="mb-5">
            <h6 class="text-uppercase fw-bold text-secondary mb-3" id="formTitle">Thêm sản phẩm mới</h6>
            
            <input type="hidden" name="id" id="productId">

            <div class="row g-3">
                <div class="col-md-6">
                    <label class="form-label">Tên sản phẩm <span class="text-danger">*</span></label>
                    <input type="text" name="name" id="name" class="form-control" required>
                </div>
                
                <div class="col-md-6">
                    <label class="form-label">Loại sản phẩm <span class="text-danger">*</span></label>
                    <select name="categoryId" id="categoryId" class="form-select" required>
                        <option value="" disabled selected>-- Chọn danh mục --</option>
                        <c:forEach items="${categories}" var="cat">
                            <option value="${cat.id}">${cat.name}</option>
                        </c:forEach>
                    </select>
                </div>

                <div class="col-md-4">
                    <label class="form-label">Giá (VNĐ) <span class="text-danger">*</span></label>
                    <input type="number" name="price" id="price" class="form-control" min="0" step="1000" required>
                </div>
                <div class="col-md-4">
                    <label class="form-label">Số lượng kho <span class="text-danger">*</span></label>
                    <input type="number" name="stock" id="stock" class="form-control" min="0" value="1" required>
                </div>

                <div class="col-md-4">
                    <label class="form-label">Hình ảnh</label>
                    <input type="file" name="imageFiles" class="form-control" multiple accept="image/*">
                    <small class="text-muted fst-italic">Chọn ảnh mới để thêm (hoặc giữ nguyên).</small>
                    
                    <div id="currentImages" class="mt-2 d-flex flex-wrap gap-2"></div>
                </div>

                <div class="col-12">
                    <label class="form-label">Mô tả chi tiết</label>
                    <textarea name="description" id="description" class="form-control" rows="2"></textarea>
                </div>

                <div class="col-12 mt-3">
                    <button type="submit" id="btnSubmit" class="btn btn-primary px-4"><i class="fa-solid fa-plus me-1"></i> Lưu Sản Phẩm</button>
                    <button type="button" id="btnReset" onclick="resetForm()" class="btn btn-secondary px-4">Làm mới / Hủy</button>
                </div>
            </div>
        </form>

        <div class="table-responsive">
            <table class="table table-hover table-bordered align-middle" id="productTable">
                <thead class="table-light text-center">
                    <tr>
                        <th width="5%">ID</th>
                        <th width="10%">Hình ảnh</th>
                        <th>Tên Áo</th>
                        <th>Loại</th>
                        <th>Giá</th>
                        <th>Kho</th>
                        <th>Mô tả</th>
                        <th width="10%">Hành động</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach items="${shirts}" var="s">
                        <c:set var="imgListStr" value="" />
                        <c:forEach items="${s.images}" var="img">
                            <c:set var="imgListStr" value="${imgListStr}${img.imageUrl}," />
                        </c:forEach>

                        <tr style="cursor: pointer;" 
                            onclick="fillForm('${s.id}', '${s.name}', '${s.category.id}', '${s.price}', '${s.stock}', '${s.description}', '${imgListStr}')">
                            
                            <td class="text-center">${s.id}</td>
                            <td class="text-center">
                                <c:if test="${not empty s.images}">
                                    <img src="${pageContext.request.contextPath}/uploads/${s.images[0].imageUrl}" 
                                         class="img-thumbnail" style="width: 50px; height: 50px; object-fit: cover;">
                                </c:if>
                            </td>
                            <td class="fw-bold text-primary">${s.name}</td>
                            <td><span class="badge bg-info text-dark">${s.category.name}</span></td>
                            <td class="text-end"><fmt:formatNumber value="${s.price}" type="currency" currencySymbol="đ"/></td>
                            <td class="text-center">${s.stock}</td>
                            <td><small class="text-muted d-block text-truncate" style="max-width: 150px;">${s.description}</small></td>
                            
                            <td class="text-center">
                                <a href="#" onclick="confirmDelete('${s.id}'); event.stopPropagation();" class="btn btn-sm btn-outline-danger">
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
    // 1. Hàm Fill dữ liệu khi click vào dòng
    function fillForm(id, name, catId, price, stock, desc, imgStr) {
        // Điền dữ liệu vào ô input
        document.getElementById("productId").value = id;
        document.getElementById("name").value = name;
        document.getElementById("categoryId").value = catId;
        
        // Chuyển định dạng số khoa học (nếu có) về số thường hoặc parse
        document.getElementById("price").value = parseFloat(price).toString(); // Xử lý 1.0E7 nếu có
        document.getElementById("stock").value = stock;
        document.getElementById("description").value = desc;

        // Đổi giao diện nút bấm
        document.getElementById("formTitle").innerText = "Cập nhật sản phẩm (ID: " + id + ")";
        var btn = document.getElementById("btnSubmit");
        btn.innerHTML = '<i class="fa-solid fa-save me-1"></i> Cập nhật';
        btn.className = "btn btn-warning px-4 text-white";

        // XỬ LÝ ẢNH (Hiển thị preview ảnh cũ)
        var imgContainer = document.getElementById("currentImages");
        imgContainer.innerHTML = ""; // Xóa ảnh cũ đang hiện
        
        if (imgStr) {
            var images = imgStr.split(",");
            for (var i = 0; i < images.length; i++) {
                if (images[i].trim() !== "") {
                    var imgTag = document.createElement("img");
                    imgTag.src = "${pageContext.request.contextPath}/uploads/" + images[i];
                    imgTag.style.width = "50px";
                    imgTag.style.height = "50px";
                    imgTag.style.objectFit = "cover";
                    imgTag.className = "border rounded";
                    imgContainer.appendChild(imgTag);
                }
            }
        }
        
        // Cuộn lên đầu trang form
        document.querySelector('.card-body').scrollIntoView({ behavior: 'smooth' });
    }

    // 2. Hàm Reset form (Hủy chế độ sửa)
    function resetForm() {
        document.getElementById("productId").value = ""; // Xóa ID ẩn
        document.getElementById("name").value = "";
        document.getElementById("price").value = "";
        document.getElementById("stock").value = "1";
        document.getElementById("description").value = "";
        document.getElementById("categoryId").selectedIndex = 0;
        document.getElementById("currentImages").innerHTML = ""; // Xóa preview ảnh

        // Đổi lại nút bấm
        document.getElementById("formTitle").innerText = "Thêm sản phẩm mới";
        var btn = document.getElementById("btnSubmit");
        btn.innerHTML = '<i class="fa-solid fa-plus me-1"></i> Lưu Sản Phẩm';
        btn.className = "btn btn-primary px-4";
    }

    // 3. Hàm Xóa
    function confirmDelete(id) {
        if (confirm("CẢNH BÁO: Bạn có chắc chắn muốn xóa? Hành động này sẽ xóa cả hình ảnh và không thể hoàn tác!")) {
            window.location.href = "${pageContext.request.contextPath}/admin/products?action=delete&id=" + id;
        }
    }

    // 4. Hàm tìm kiếm (giữ nguyên của bạn)
    function removeVietnameseTones(str) {
        if (!str) return "";
        str = str.toLowerCase();
        str = str.normalize("NFD").replace(/[\u0300-\u036f]/g, "");
        str = str.replace(/đ/g, "d");
        return str;
    }

    function filterProduct() {
        var inputName = document.getElementById("searchName").value;
        var filterName = removeVietnameseTones(inputName);
        var selectCategory = document.getElementById("searchCategory").value;
        var table = document.getElementById("productTable");
        var tr = table.getElementsByTagName("tr");

        for (var i = 1; i < tr.length; i++) {
            var tdName = tr[i].getElementsByTagName("td")[2];
            var tdCat  = tr[i].getElementsByTagName("td")[3];

            if (tdName && tdCat) {
                var txtName = tdName.textContent || tdName.innerText;
                var txtCat  = tdCat.textContent || tdCat.innerText;
                var normName = removeVietnameseTones(txtName);
                var matchName = normName.indexOf(filterName) > -1;
                var matchCat = (selectCategory === "ALL") || (txtCat.trim() === selectCategory);

                if (matchName && matchCat) tr[i].style.display = "";
                else tr[i].style.display = "none";
            }
        }
    }
</script>