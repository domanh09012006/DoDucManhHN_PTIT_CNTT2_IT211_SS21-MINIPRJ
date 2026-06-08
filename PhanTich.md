# KỊCH BẢN THUYẾT TRÌNH VÀ BẢO VỆ CHI TIẾT
## Dự án: Nền tảng Y tế Số "MediCore API"
## Đối tượng trình bày: Giảng viên chấm điểm

Tài liệu này đóng vai trò là kịch bản nói và demo chi tiết từng bước giúp bạn trình bày dự án một cách chuyên nghiệp và thuyết phục nhất trước thầy cô.

---

## PHẦN 1: MỞ ĐẦU VÀ GIỚI THIỆU TỔNG QUAN (Thời gian nói: 1 - 2 phút)

**Bạn sẽ nói:**
"Kính thưa thầy/cô và các bạn, hôm nay nhóm em xin phép trình bày dự án Mini Project: Nền tảng Y tế Số 'MediCore API', được phát triển cho chuỗi phòng khám đa khoa Eco-Health. 

Hiện tại, phòng khám đối tác đang quản lý dữ liệu hoàn toàn thủ công trên sổ sách và Excel. Mục tiêu của dự án là xây dựng một hệ thống Backend RESTful API nguyên khối (Monolithic), cung cấp nền tảng số hóa quy trình quản lý hồ sơ y tế, đặt lịch khám và kê đơn thuốc cho bác sĩ và bệnh nhân. 

Hệ thống được thiết kế với ba yêu cầu cốt lõi từ khách hàng: 
1. Bảo mật thông tin y tế tuyệt đối.
2. Trải nghiệm người dùng liền mạch (không bắt đăng nhập lại liên tục).
3. Hệ thống chạy ổn định và có lưu vết lịch sử lỗi chi tiết."

---

## PHẦN 2: PHÂN TÍCH KIẾN TRÚC VÀ CẤU TRÚC DỮ LIỆU (Thời gian nói: 2 phút)

**Bạn sẽ nói:**
"Về mặt công nghệ, hệ thống của tụi em được xây dựng trên nền tảng Java Spring Boot và Gradle. Do tính chất là một dịch vụ web tinh gọn, hệ thống quản lý dữ liệu In-Memory (trong bộ nhớ) sử dụng các Collection an toàn đa luồng thay vì cơ sở dữ liệu bên ngoài.

Điểm đặc biệt ở đây là toàn bộ các thao tác truy xuất dữ liệu trong các lớp Repository đều được viết bằng **Java Stream API** thay vì các mảng tĩnh truyền thống hay các vòng lặp `for`/`while` cổ điển.

Ưu điểm của việc sử dụng Stream API trong dự án này bao gồm:
1. **Lọc dữ liệu (Filter) nhanh chóng:** Lọc danh sách lịch hẹn của một bác sĩ cụ thể hoặc lịch hẹn trong ngày hôm nay chỉ với một dòng code khai báo.
2. **Tính đóng gói và an toàn dữ liệu:** Chuyển đổi dữ liệu sang dạng bất biến (Immutable List) thông qua `.toList()`, giúp tránh việc client vô tình sửa đổi dữ liệu gốc trong bộ nhớ.
3. **Ngăn chặn trùng lặp hiệu quả:** Sử dụng phương thức `.anyMatch()` của Stream để kiểm tra xem một bác sĩ đã bị trùng lịch khám vào cùng một khung giờ trong ngày hay chưa trước khi hệ thống tạo lịch hẹn mới."

---

## PHẦN 3: CƠ CHẾ BẢO MẬT JWT ĐA TẦNG VÀ THU HỒI TOKEN (Thời gian nói: 3 phút)
*(Đây là phần giảng viên sẽ hỏi sâu nhất, hãy trình bày thật kỹ)*

**Bạn sẽ nói:**
"Để đáp ứng yêu cầu bảo mật thông tin y tế của Eco-Health, chúng em đã triển khai cơ chế xác thực dựa trên JSON Web Token (JWT) đa tầng:

1. **Access Token (Thời hạn ngắn - 15 phút):** Được đính kèm vào header `Authorization: Bearer <token>` trong mỗi request để bảo vệ các API nghiệp vụ y tế. Thời hạn ngắn giúp hạn chế rủi ro nếu chẳng may token bị lộ.
2. **Refresh Token (Thời hạn dài - 7 ngày):** Lưu trữ ở phía client, chỉ dùng để gọi lên endpoint làm mới token nhằm lấy Access Token mới khi cái cũ hết hạn, giúp người bệnh không phải đăng nhập liên tục khi dùng app.

Để giải quyết bài toán thu hồi quyền truy cập (ép đăng xuất), chúng em đã kết hợp hai cơ chế thông minh:
- **Đăng xuất (Logout) thông thường:** Đưa Access Token và Refresh Token hiện tại vào một danh sách đen (Blacklist) trong DataStore. Bộ lọc bảo mật sẽ từ chối ngay lập tức nếu các token này được tái sử dụng.
- **Admin ép buộc tài khoản đăng xuất (Revoke Access):** Khi Admin phát hiện tài khoản có dấu hiệu rủi ro và bấm nút khóa/thu hồi, hệ thống sẽ cập nhật mốc thời gian `minTokenValidTimestamp` của User đó bằng thời điểm hiện tại. Bộ lọc `JwtAuthenticationFilter` khi giải mã token sẽ so sánh thời điểm phát hành (IssuedAt) của token với mốc thời gian này. Nếu token được phát hành trước khi Admin thực hiện thu hồi, nó sẽ lập tức bị coi là vô hiệu, bất kể hạn dùng trên token vẫn còn hiệu lực. Giải pháp này giúp Admin ép buộc bất kỳ ai đăng xuất ngay lập tức mà không cần tốn bộ nhớ lưu trữ từng token riêng lẻ."

---

## PHẦN 4: KỊCH BẢN DEMO THỰC TẾ TRÊN POSTMAN (Thời gian thực hiện: 3 - 4 phút)
*(Mở Postman lên và thao tác theo đúng các bước sau)*

**Bạn sẽ nói và thao tác:**
"Sau đây, em xin phép demo kịch bản kiểm thử bảo mật hoàn chỉnh trên Postman theo đúng quy trình nghiệp vụ:

- **Bước 1: Đăng nhập thành công**
  Em gửi yêu cầu đăng nhập bằng tài khoản của Bệnh nhân (`patient1` / `pat123`). Hệ thống trả về mã 200 OK cùng cặp Access Token và Refresh Token. Script trong Postman sẽ tự động lưu các mã này vào biến môi trường để dùng cho các bước sau.
  
- **Bước 2: Gọi API nghiệp vụ an toàn**
  Em gọi API lấy hồ sơ cá nhân bệnh nhân (`/api/patient/profile`). Yêu cầu gửi kèm Access Token thành công và trả về thông tin bệnh nhân Lê Văn C.
  
- **Bước 3: Gia hạn Access Token**
  Gia lập trường hợp Access Token hết hạn, em gửi Refresh Token lên endpoint `/api/auth/refresh`. Hệ thống xác thực Refresh Token thành công và trả về một Access Token mới mà không yêu cầu nhập mật khẩu.
  
- **Bước 4: Đăng xuất (Thu hồi Token)**
  Em gọi API đăng xuất `/api/auth/logout`. Cả Access Token và Refresh Token đều được hệ thống ghi nhận đưa vào danh sách đen.
  
- **Bước 5: Thử nghiệm sử dụng Token đã bị thu hồi**
  Em dùng lại Access Token cũ vừa đăng xuất để gọi lại API hồ sơ cá nhân. Hệ thống từ chối ngay lập tức và trả về mã **401 Unauthorized** kèm thông báo lỗi bằng tiếng Việt có dấu: *'Token đã hết hạn, không hợp lệ hoặc bạn chưa đăng nhập'*.
  
- **Bước 6: Admin ép buộc tài khoản đăng xuất**
  Em dùng tài khoản Admin để đăng nhập. Sau đó, em gọi API `/api/admin/users/2/revoke` để thu hồi quyền truy cập của Bác sĩ 1 (ID: 2). Lúc này, tất cả các token đã cấp trước đó cho Bác sĩ 1 đều bị vô hiệu hóa ngay lập tức. Em thử lấy token đang hoạt động của Bác sĩ 1 để truy vấn lịch khám, hệ thống sẽ trả về lỗi **401 Unauthorized**."

---

## PHẦN 5: KỸ THUẬT AOP, LOGGING VÀ UNIT TEST (Thời gian nói: 1 phút)

**Bạn sẽ nói:**
"Hệ thống kiểm soát luồng lỗi tập trung bằng kỹ thuật AOP kết hợp với `@RestControllerAdvice`. Toàn bộ các exception tự định nghĩa như `ResourceNotFoundException` (404), `BadRequestException` (400) hay `UnauthorizedException` (401) đều được xử lý và định dạng JSON lỗi chuẩn hóa bằng tiếng Việt có dấu.

Chúng em cũng sử dụng Aspect-Oriented Programming (AOP) để ghi log hệ thống:
- Ghi log `INFO` khi người dùng đăng nhập/đăng xuất/refresh/thu hồi token thành công.
- Ghi log `ERROR` tự động khi có bất kỳ ngoại lệ hệ thống nào phát sinh ở tầng Service/Controller.

Cuối cùng, dự án được viết bộ Unit Test đầy đủ cho các nghiệp vụ cốt lõi và tích hợp công cụ Jacoco để đo lường chất lượng mã nguồn. Kết quả chạy thử nghiệm đạt 100% test case thành công."

---

## PHẦN 6: CÁC CÂU HỎI THƯỜNG GẶP TỪ GIẢNG VIÊN VÀ CÁCH TRẢ LỜI

**1. Câu hỏi: Tại sao không dùng cơ sở dữ liệu thật như MySQL hay PostgreSQL?**
- *Trả lời:* Dạ thưa thầy/cô, theo yêu cầu của khách hàng Eco-Health ở giai đoạn hiện tại (giai đoạn nguyên mẫu thử nghiệm), họ cần một hệ thống Backend nguyên khối tinh gọn để đội ngũ Mobile/Web App tích hợp thử nghiệm trước. Do đó, việc lưu trữ In-Memory kết hợp Stream API giúp hệ thống vận hành cực kỳ nhanh, không phụ thuộc vào hạ tầng CSDL bên ngoài và dễ dàng triển khai demo. Trong tương lai khi đưa vào sản xuất, các lớp Repository chỉ cần thay đổi mã nguồn truy vấn SQL mà không ảnh hưởng đến logic của tầng Service và Controller.

**2. Câu hỏi: AOP hoạt động như thế nào trong phần Logging của dự án?**
- *Trả lời:* Dạ, tụi em sử dụng thư viện Spring AOP để tạo lớp `LoggingAspect`. Bằng cách định nghĩa các điểm cắt (Pointcuts) trên các phương thức của `AuthService` và các gói Controller, hệ thống tự động chèn mã ghi nhật ký (Log INFO và ERROR) mà không cần lập trình viên phải viết thủ công dòng lệnh ghi log vào từng phương thức nghiệp vụ. Điều này giúp mã nguồn nghiệp vụ rất sạch sẽ và tuân thủ nguyên lý Single Responsibility.

**3. Câu hỏi: Làm thế nào để giải quyết vấn đề đồng thời (Concurrency) khi lưu trữ dữ liệu In-Memory?**
- *Trả lời:* Dạ, nếu sử dụng các lớp List thông thường như `ArrayList`, khi có nhiều request đồng thời ghi dữ liệu (ví dụ cùng lúc đặt lịch hẹn), hệ thống sẽ gặp lỗi `ConcurrentModificationException`. Vì vậy, tụi em đã sử dụng `CopyOnWriteArrayList` cho danh sách dữ liệu và `ConcurrentHashMap` để lưu trữ blacklist token. Các cấu trúc dữ liệu này được thiết kế tối ưu cho các thao tác đọc ghi đồng thời trong môi trường đa luồng của Spring Boot.
