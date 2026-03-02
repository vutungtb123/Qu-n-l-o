<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Insert title here</title>
</head>
<body>
<script type="text/javascript">
        alert("<%= request.getAttribute("message") %>");
        window.location.href = "<%= request.getContextPath() %>/<%= request.getAttribute("redirectUrl") %>";
    </script>
</body>
</html>