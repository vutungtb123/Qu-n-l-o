<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<%@ page import="models.User" %>

<!DOCTYPE html>
<html lang="vi">
<head>
    <title>${shirt.name} - Chi tiết</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
    <style>
        .main-image {
            width: 100%;
            height: 450px;
            object-fit: cover;
            border-radius: 8px;
            border: 1px solid #ddd;
        }
        
        .thumbnail-container {
            display: flex;
            gap: 10px;
            overflow-x: auto;
            scroll-behavior: smooth;
            padding: 5px 0;
            scrollbar-width: none;
        }
        .thumbnail-container::-webkit-scrollbar {
            display: none;
        }

        .thumbnail {
            width: 80px;
            height: 80px;
            object-fit: cover;
            cursor: pointer;
            border-radius: 5px;
            border: 2px solid transparent;
            opacity: 0.6;
            transition: all 0.2s;
            flex-shrink: 0;
        }
        .thumbnail:hover, .thumbnail.active {
            border-color: #0d6efd;
            opacity: 1;
        }

        .scroll-btn {
            cursor: pointer;
            background: rgba(0,0,0,0.1);
            border: none;
            width: 30px;
            display: flex;
            align-items: center;
            justify-content: center;
            border-radius: 4px;
        }
        .scroll-btn:hover {
            background: rgba(0,0,0,0.3);
            color: white;
        }
    </style>
</head>
<body>

<nav class="navbar navbar-expand-lg navbar-dark bg-dark mb-4">
  <div class="container">
    <a class="navbar-brand" href="${pageContext.request.contextPath}/home">AoManager</a>
    <div class="d-flex align-items-center">
        <% User user = (User) session.getAttribute("currentUser");
           if (user != null) { %>
            <span class="text-white me-3">Xin chào, <strong><%= user.getFullname() %></strong></span>
            <a href="${pageContext.request.contextPath}/logout" class="btn btn-danger btn-sm">Đăng xuất</a>
        <% } else { %>
            <a href="${pageContext.request.contextPath}/views/login.jsp" class="btn btn-primary btn-sm">Đăng nhập</a>
        <% } %>
    </div>
  </div>
</nav>

<div class="container my-5">
    <nav aria-label="breadcrumb">
        <ol class="breadcrumb">
            <li class="breadcrumb-item"><a href="${pageContext.request.contextPath}/home">Trang chủ</a></li>
            <li class="breadcrumb-item"><a href="${pageContext.request.contextPath}/home?cid=${shirt.category.id}">${shirt.category.name}</a></li>
            <li class="breadcrumb-item active" aria-current="page">${shirt.name}</li>
        </ol>
    </nav>

    <div class="row gx-5">
        <div class="col-md-6">
            <div class="mb-3">
                 <c:choose>
                    <c:when test="${not empty shirt.images}">
                        <img id="mainImage" src="${pageContext.request.contextPath}/uploads/${shirt.images[0].imageUrl}" class="main-image" alt="Product Image">
                    </c:when>
                    <c:otherwise>
                        <img id="mainImage" src="https://via.placeholder.com/500x500" class="main-image" alt="No Image">
                    </c:otherwise>
                </c:choose>
            </div>

            <div class="d-flex align-items-center">
                <button class="scroll-btn me-2" onclick="scrollThumbs(-100)"><i class="fa-solid fa-chevron-left"></i></button>
                
                <div class="thumbnail-container" id="thumbContainer">
                    <c:forEach var="img" items="${shirt.images}">
                        <img src="${pageContext.request.contextPath}/uploads/${img.imageUrl}" 
                             class="thumbnail" 
                             onmouseover="changeImage(this)" 
                             alt="Thumbnail">
                    </c:forEach>
                </div>

                <button class="scroll-btn ms-2" onclick="scrollThumbs(100)"><i class="fa-solid fa-chevron-right"></i></button>
            </div>
        </div>

        <div class="col-md-6">
            <h2 class="fw-bold mb-3">${shirt.name}</h2>
            
            <div class="d-flex align-items-center mb-3 text-muted">
                <span class="me-3"><i class="fa-solid fa-eye"></i> ${shirt.viewCount} lượt xem</span>
                
                <span class="me-3">
                    <i class="fa-solid fa-heart text-danger"></i> 
                    <span id="infoLikeCount">${shirt.totalLikes}</span> lượt thích
                </span>

                <span><i class="fa-solid fa-layer-group"></i> Loại: ${shirt.category.name}</span>
            </div>

            <h3 class="text-danger fw-bold mb-4">
                <fmt:formatNumber value="${shirt.price}" type="currency" currencySymbol="VNĐ"/>
            </h3>

            <p class="lead" style="font-size: 1rem;">
                ${shirt.description}
            </p>

            <p class="fw-bold">Tồn kho: <span class="text-success">${shirt.stock}</span> sản phẩm</p>

            <hr class="my-4">

            <div class="d-flex gap-3 align-items-center">
                
                <button class="btn btn-primary btn-lg flex-grow-1">
                    <i class="fa-solid fa-cart-plus me-2"></i> Thêm vào giỏ hàng
                </button>

                <% if (user != null) { %>
                    <button id="likeBtn" class="btn btn-outline-danger btn-lg" onclick="toggleLike(${shirt.id})">
                        <i class="${isLiked ? 'fa-solid' : 'fa-regular'} fa-heart"></i>
                        <span id="likeCount">${shirt.totalLikes}</span>
                    </button>
                <% } else { %>
                    <a href="${pageContext.request.contextPath}/login?error=Vui lòng đăng nhập để thích sản phẩm!" class="btn btn-outline-danger btn-lg">
                        <i class="fa-regular fa-heart"></i> ${shirt.totalLikes}
                    </a>
                <% } %>

                <button class="btn btn-outline-secondary btn-lg" data-bs-toggle="modal" data-bs-target="#shareModal" title="Chia sẻ qua Email">
                    <i class="fa-solid fa-share-nodes"></i>
                </button>
            </div>
        </div>
    </div>
</div>

<div class="modal fade" id="shareModal" tabindex="-1" aria-hidden="true">
  <div class="modal-dialog">
    <div class="modal-content">
      <div class="modal-header">
        <h5 class="modal-title">Chia sẻ sản phẩm với bạn bè</h5>
        <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
      </div>
      <div class="modal-body">
        <form id="shareForm">
            <div class="mb-3">
                <label for="friendEmail" class="form-label">Nhập Email bạn bè:</label>
                <input type="email" class="form-control" id="friendEmail" required placeholder="name@example.com">
            </div>
            <div id="shareAlert" class="alert d-none"></div>
        </form>
      </div>
      <div class="modal-footer">
        <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Đóng</button>
        <button type="button" class="btn btn-primary" onclick="submitShare()">
            <i class="fa-solid fa-paper-plane me-2"></i> Gửi ngay
        </button>
      </div>
    </div>
  </div>
</div>

<script>
    function changeImage(element) {
        document.getElementById('mainImage').src = element.src;
        document.querySelectorAll('.thumbnail').forEach(el => el.classList.remove('active'));
        element.classList.add('active');
    }

    function scrollThumbs(distance) {
        document.getElementById('thumbContainer').scrollBy({
            left: distance,
            behavior: 'smooth'
        });
    }

    function toggleLike(shirtId) {
        fetch('${pageContext.request.contextPath}/api/toggle-like?shirtId=' + shirtId, {
            method: 'POST'
        })
        .then(response => {
            // SỬA 2: Nếu trả về 401 (chưa đăng nhập/hết phiên), chuyển về trang login kèm thông báo
            if (response.status === 401) {
                const msg = encodeURIComponent('Phiên đăng nhập hết hạn, vui lòng đăng nhập lại!');
                window.location.href = '${pageContext.request.contextPath}/views/login.jsp?error=' + msg;
                return;
            }
            return response.json();
        })
        .then(data => {
            if (data && data.status === 'success') {
                const btnLikeCount = document.getElementById('likeCount');
                const infoLikeCount = document.getElementById('infoLikeCount');
                const likeIcon = document.querySelector('#likeBtn i');
                
                if (btnLikeCount) btnLikeCount.innerText = data.totalLikes;
                if (infoLikeCount) infoLikeCount.innerText = data.totalLikes;

                if (data.action === 'liked') {
                    likeIcon.classList.remove('fa-regular');
                    likeIcon.classList.add('fa-solid'); 
                } else {
                    likeIcon.classList.remove('fa-solid');
                    likeIcon.classList.add('fa-regular'); 
                }
            }
        })
        .catch(error => console.error('Error:', error));
    }

    function submitShare() {
        const email = document.getElementById('friendEmail').value;
        const alertBox = document.getElementById('shareAlert');
        const shirtId = '${shirt.id}'; 

        if (!email) {
            alert('Vui lòng nhập email!');
            return;
        }

        alertBox.className = 'alert alert-info';
        alertBox.innerText = 'Đang gửi email, vui lòng đợi...';
        alertBox.classList.remove('d-none');

        fetch('${pageContext.request.contextPath}/api/share-product', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/x-www-form-urlencoded',
            },
            body: 'email=' + encodeURIComponent(email) + '&productId=' + shirtId
        })
        .then(response => {
             // SỬA 3: Nếu 401, chuyển về login ngay lập tức kèm thông báo
             if (response.status === 401) {
                const msg = encodeURIComponent('Vui lòng đăng nhập để chia sẻ sản phẩm!');
                window.location.href = '${pageContext.request.contextPath}/views/login.jsp?error=' + msg;
                throw new Error('Redirecting...'); // Dừng xử lý tiếp
             }
             return response.json();
        })
        .then(data => {
            if (data.status === 'success') {
                alertBox.className = 'alert alert-success';
                alertBox.innerText = data.message;
                
                document.getElementById('friendEmail').value = ''; 
                setTimeout(() => {
                    const modalEl = document.getElementById('shareModal');
                    const modalInstance = bootstrap.Modal.getInstance(modalEl);
                    if (modalInstance) {
                        modalInstance.hide();
                    }
                    alertBox.classList.add('d-none');
                }, 2000);
            } else {
                throw new Error(data.message);
            }
        })
        .catch(error => {
            if (error.message !== 'Redirecting...') {
                alertBox.className = 'alert alert-danger';
                alertBox.innerText = error.message;
            }
        });
    }
</script>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>