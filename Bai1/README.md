1.Sự khác biệt giữa Access Token và Refresh Token
1.1. Access Token
*Mục đích:
-Dùng để xác thực truy cập vào các API nghiệp vụ như:
+Xem hồ sơ nhân viên 
+Xem dữ liệu lương
+Quản lý hợp đồng
*Vòng đời:
-Thời gian sống ngắn (ví dụ: 15 phút)
+Điều này giúp giảm thiểu rủi ro nếu token bị đánh cắp.
-Lưu trữ phía Client:
+Nên lưu trong Memory, Session Storage
+Không nên lưu lâu dài để tránh nguy cơ bị đánh cắp thông qua tấn công XSS.
1.2. Refresh Token
*Mục đích:
-Dùng để yêu cầu hệ thống cấp lại **Access Token mới** mà không cần người dùng đăng nhập lại.
+Nhờ đó nhân viên không bị đăng xuất liên tục khi Access Token hết hạn.
*Vòng đời:
-Thời gian sống dài (ví dụ: 7 ngày)
*Lưu trữ phía Client:
-Nên lưu trong:
+HttpOnly Cookie
để giảm nguy cơ bị JavaScript truy cập trái phép.
2.Rủi ro bảo mật khi bị lộ Token
2.1. Rò rỉ Access Token
*Rủi ro:
-Nếu hacker lấy được Access Token, họ có thể truy cập API trong thời gian token còn hiệu lực.
*Biện pháp giảm thiểu:
-Hệ thống áp dụng:
+Access Token có thời gian sống ngắn
+Kiểm tra trạng thái token trong database
+Thu hồi token khi đăng xuất
+Khi người dùng logout:
```text
revoked = true
expired = true
```
Token sẽ bị vô hiệu hóa ngay lập tức dù JWT vẫn chưa hết hạn.
2.2. Rò rỉ Refresh Token
*Rủi ro:
-Nếu hacker đánh cắp Refresh Token, họ có thể liên tục tạo Access Token mới và duy trì quyền truy cập lâu
dài.
*Biện pháp giảm thiểu:
-Hệ thống lưu trạng thái token trong bảng **Token** của cơ sở dữ liệu với các cờ:
+`revoked`
+`expired`
-Khi Admin hoặc nhân viên thực hiện logout/revoke:
```text
revoked = true
expired = true
```
+Refresh Token sẽ mất hiệu lực hoàn toàn.
+Do đó, kể cả khi hacker sở hữu token đã bị đánh cắp, họ vẫn không thể tạo Access Token mới.
3.Cơ chế phòng vệ của hệ thống
*Hệ thống không chỉ kiểm tra:
-Chữ ký JWT
-Thời hạn token
mà còn bắt buộc kiểm tra token trong database nhằm đảm bảo:
+Token chưa bị thu hồi (`revoked = false`)
+Token chưa hết hiệu lực (`expired = false`)
-Điều này giúp xử lý hiệu quả trường hợp:
+Nhân viên nghỉ việc
+Tài khoản bị khóa đột xuất
+Admin cần thu hồi quyền truy cập ngay lập tức
mà không phải chờ JWT tự hết hạn.