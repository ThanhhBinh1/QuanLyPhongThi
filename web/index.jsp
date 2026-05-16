<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html>
<head>
    <title>Hệ Thống Phân Công Gác Thi</title>
    <style>
        body { font-family: Arial, sans-serif; margin: 40px; background-color: #f4f4f9; }
        .container { background: #fff; padding: 30px; border-radius: 8px; box-shadow: 0 4px 8px rgba(0,0,0,0.1); max-width: 500px; margin: auto; }
        h2 { text-align: center; color: #333; }
        .form-group { margin-bottom: 20px; }
        label { font-weight: bold; display: block; margin-bottom: 8px; }
        input[type="file"] { width: 100%; padding: 8px; box-sizing: border-box; }
        .btn-submit { width: 100%; padding: 12px; background-color: #007bff; color: white; border: none; border-radius: 4px; font-size: 16px; cursor: pointer; }
        .btn-submit:hover { background-color: #0056b3; }
        .error-msg { color: red; font-weight: bold; padding: 10px; background-color: #ffe6e6; border-radius: 4px; border: 1px solid red; margin-bottom: 15px; }
    </style>
</head>
<body>
    <div class="container">
        <h2>Phân Công Gác Thi</h2>
        
        <% 
            String error = (String) request.getAttribute("errorMessage");
            if (error != null && !error.isEmpty()) { 
        %>
            <div class="error-msg">Lỗi: <%= error %></div>
        <% } %>

        <form action="PhanCongServlet" method="post" enctype="multipart/form-data">
            
            <div class="form-group">
                <label>File Danh sách cán bộ (.xlsx):</label>
                <input type="file" name="fileCanBo" accept=".xlsx" required>
            </div>

            <div class="form-group">
                <label>File Danh sách phòng thi (.xlsx):</label>
                <input type="file" name="filePhongThi" accept=".xlsx" required>
            </div>

            <button type="submit" class="btn-submit">Chạy Thuật Toán & Tải Kết Quả</button>
        </form>
    </div>
</body>
</html>