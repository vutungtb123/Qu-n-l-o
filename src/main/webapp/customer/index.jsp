<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<%@ page import="models.User" %>

<!DOCTYPE html>
<html lang="vi">
<head>
    <title>Trang Chủ - Shop Áo</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
    
    <style>
        .card-img-top {
            height: 200px;
            object-fit: cover;
        }
        .sidebar-link {
            text-decoration: none;
            color: #333;
            padding: 10px;
            display: block;
            border-radius: 5px;
            transition: all 0.2s;
        }
        .sidebar-link:hover {
            background-color: #f0f0f0;
            color: #0d6efd;
            padding-left: 15px;
        }
        .category-toggle {
            cursor: pointer;
            text-decoration: none;
            display: flex;
            justify-content: space-between;
            align-items: center;
        }
        .category-toggle:hover {
            color: #0d6efd !important;
        }
        /* CSS cho card sản phẩm mới */
        .card:hover {
            transform: translateY(-5px);
            transition: transform 0.3s ease;
            box-shadow: 0 .5rem 1rem rgba(0,0,0,.15)!important;
        }
    </style>
</head>
<body>

<nav class="navbar navbar-expand-lg navbar-dark bg-dark mb-4">
  <div class="container">
    <a class="navbar-brand" href="${pageContext.request.contextPath}/home">AoManager</a>
    
    <div class="d-flex align-items-center">
        <% 
            User user = (User) session.getAttribute("currentUser");
            if (user != null) { 
        %>
            <span class="text-white me-3">Xin chào, <strong><%= user.getFullname() %></strong></span>
            <a href="${pageContext.request.contextPath}/logout" class="btn btn-danger btn-sm">Đăng xuất</a>
        <% } else { %>
            <a href="${pageContext.request.contextPath}/views/login.jsp" class="btn btn-primary btn-sm">Đăng nhập</a>
        <% } %>
    </div>
  </div>
</nav>

<div class="container-fluid">
    <div class="row">
        <div class="col-md-3 col-lg-2 border-end">
            <div class="d-flex flex-column p-3">
                <h5 class="mb-3 text-muted">Danh mục</h5>
                
                <a href="${pageContext.request.contextPath}/home" class="sidebar-link fw-bold text-primary">
                    <i class="fa-solid fa-house me-2"></i> Trang chủ
                </a>

                <div class="mt-3">
                    <a class="category-toggle text-uppercase text-secondary fw-bold small mb-2" 
                       data-bs-toggle="collapse" href="#collapseCategory" role="button" aria-expanded="true" aria-controls="collapseCategory">
                        <span><i class="fa-solid fa-layer-group me-2"></i> Loại áo</span>
                        <i class="fa-solid fa-chevron-down small"></i>
                    </a>

                    <div class="collapse show" id="collapseCategory">
                        <ul class="list-unstyled mt-2 ps-2 border-start ms-2">
                           <c:forEach var="cat" items="${categories}">
                                <li class="mb-1">
                                    <a href="${pageContext.request.contextPath}/home?cid=${cat.id}" class="sidebar-link py-1 text-dark" style="font-size: 0.95rem;">
                                        <c:if test="${param.cid == cat.id}">
                                            <i class="fa-solid fa-caret-right me-1 text-primary"></i>
                                        </c:if>
                                        ${cat.name}
                                    </a>
                                </li>
                            </c:forEach>
                        </ul>
                    </div>
                </div>
                <hr>
                
                <a href="${pageContext.request.contextPath}/home?filter=liked" 
                   class="sidebar-link ${param.filter == 'liked' ? 'text-primary fw-bold' : ''}">
                    <i class="fa-solid fa-heart text-danger me-2"></i> Yêu thích
                </a>
                
                <a href="${pageContext.request.contextPath}/home?filter=disliked" 
                   class="sidebar-link ${param.filter == 'disliked' ? 'text-primary fw-bold' : ''}">
                    <i class="fa-solid fa-thumbs-down text-secondary me-2"></i> Đã ẩn
                </a>
            </div>
        </div>

        <div class="col-md-9 col-lg-10">
            
            <div class="row mb-4">
                <div class="col-md-8 mx-auto d-flex align-items-center gap-3">
                    <form action="${pageContext.request.contextPath}/home" method="get" class="d-flex flex-grow-1">
                        <input class="form-control me-2" type="search" name="keyword" 
                               value="${searchKeyword}" placeholder="Tìm kiếm áo bạn thích..." aria-label="Search">
                        <button class="btn btn-outline-success" type="submit">
                            <i class="fa-solid fa-magnifying-glass"></i>
                        </button>
                    </form>

                    <a href="#" class="btn btn-outline-primary position-relative" style="white-space: nowrap;">
                        <i class="fa-solid fa-cart-shopping fa-lg"></i>
                        <span class="position-absolute top-0 start-100 translate-middle badge rounded-pill bg-danger">
                            0
                            <span class="visually-hidden">items in cart</span>
                        </span>
                    </a>
                </div>
            </div>

            <div class="row row-cols-1 row-cols-md-2 row-cols-lg-4 g-4">
                <c:forEach var="shirt" items="${shirts}">
                    <div class="col">
                        <div class="card h-100 shadow-sm border-0">
                            <a href="${pageContext.request.contextPath}/product-detail?id=${shirt.id}" class="text-decoration-none text-dark">
                                <div class="position-relative">
                                    <c:choose>
                                        <c:when test="${not empty shirt.images}">
                                            <img src="${pageContext.request.contextPath}/uploads/${shirt.images[0].imageUrl}" class="card-img-top" alt="${shirt.name}">
                                        </c:when>
                                        <c:otherwise>
                                            <img src="https://via.placeholder.com/300x200?text=No+Image" class="card-img-top" alt="No Image">
                                        </c:otherwise>
                                    </c:choose>
                                    
                                    <span class="position-absolute bottom-0 end-0 bg-dark text-white px-2 py-1 small opacity-75">
                                        <i class="fa-solid fa-eye"></i> ${shirt.viewCount}
                                    </span>
                                </div>
    
                                <div class="card-body d-flex flex-column">
                                    <h5 class="card-title text-primary text-truncate">${shirt.name}</h5>
                                    
                                    <p class="card-text text-danger fw-bold mb-1 fs-5">
                                        <fmt:formatNumber value="${shirt.price}" type="currency" currencySymbol="VNĐ"/>
                                    </p>
                                    
                                    <p class="card-text text-muted small mb-2">Kho: ${shirt.stock}</p>
                                    
                                    <div class="mt-auto">
                                        <button class="btn btn-primary w-100 btn-sm rounded-pill">
                                            <i class="fa-solid fa-cart-plus"></i> Thêm vào giỏ
                                        </button>
                                    </div>
                                </div>
                            </a>
                        </div>
                    </div>
                </c:forEach>
            </div>
            
            <c:if test="${empty shirts}">
                <div class="alert alert-warning text-center mt-5">
                    Không tìm thấy sản phẩm nào phù hợp!
                </div>
            </c:if>

        </div>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>

</body>
</html>