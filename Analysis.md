# PHẦN 1 - PHÂN TÍCH THIẾT KẾ

## 1. Bối cảnh vấn đề

Hệ thống thương mại điện tử đang gặp vấn đề khi người dùng xem lịch sử đơn hàng.

Controller hiện tại truy vấn toàn bộ đơn hàng của người dùng rồi đẩy toàn bộ dữ liệu xuống giao diện JSP hoặc Thymeleaf.

Cách làm này gây ra các vấn đề:

* Dữ liệu quá nhiều khiến website tải chậm.
* Người dùng khó tìm đơn hàng theo trạng thái.
* Không có phân trang nên giao diện dài và khó sử dụng.
* Không có sắp xếp nên dữ liệu hiển thị thiếu kiểm soát.
* Nếu người dùng sửa trực tiếp URL sai tham số, hệ thống có thể lỗi 500.

---

## 2. Dữ liệu đầu vào từ URL

Controller cần nhận các query parameters sau:

| Tham số   | Kiểu dữ liệu | Bắt buộc | Giá trị mặc định | Ý nghĩa                      |
| --------- | ------------ | -------: | ---------------- | ---------------------------- |
| `userId`  | `Long`       |       Có | Không có         | ID người dùng đang đăng nhập |
| `status`  | `String`     |    Không | Rỗng             | Trạng thái đơn hàng cần lọc  |
| `page`    | `Integer`    |    Không | `0`              | Trang hiện tại               |
| `size`    | `Integer`    |    Không | `10`             | Số bản ghi mỗi trang         |
| `sortBy`  | `String`     |    Không | `createdAt`      | Trường cần sắp xếp           |
| `sortDir` | `String`     |    Không | `desc`           | Chiều sắp xếp                |

Ví dụ URL hợp lệ:

```http
GET /orders/history?userId=1&status=SHIPPED&page=0&size=10&sortBy=createdAt&sortDir=desc
```

---

## 3. Dữ liệu đầu ra đưa xuống View

Controller cần đưa các dữ liệu sau vào `Model`:

| Tên model attribute | Kiểu dữ liệu  | Ý nghĩa                                |
| ------------------- | ------------- | -------------------------------------- |
| `orders`            | `List<Order>` | Danh sách đơn hàng của trang hiện tại  |
| `currentPage`       | `int`         | Trang hiện tại                         |
| `totalPages`        | `int`         | Tổng số trang                          |
| `totalItems`        | `long`        | Tổng số đơn hàng phù hợp điều kiện lọc |
| `status`            | `String`      | Trạng thái đang lọc                    |
| `sortBy`            | `String`      | Trường đang sắp xếp                    |
| `sortDir`           | `String`      | Chiều sắp xếp hiện tại                 |
| `reverseSortDir`    | `String`      | Chiều sắp xếp ngược lại                |
| `size`              | `int`         | Số bản ghi mỗi trang                   |
| `userId`            | `Long`        | ID người dùng                          |

---

## 4. Vai trò của Page, Pageable, Sort

### Page

`Page<T>` là kết quả phân trang trả về từ Repository.

Nó chứa:

* danh sách dữ liệu của trang hiện tại
* tổng số phần tử
* tổng số trang
* số trang hiện tại
* thông tin có trang trước hoặc trang sau hay không

Ví dụ:

```java
Page<Order> orderPage = orderRepository.findByUserId(userId, pageable);
```

---

### Pageable

`Pageable` mô tả yêu cầu phân trang.

Nó chứa:

* page number
* page size
* sort

Ví dụ:

```java
Pageable pageable = PageRequest.of(page, size, sort);
```

---

### Sort

`Sort` dùng để mô tả cách sắp xếp dữ liệu.

Ví dụ:

```java
Sort sort = Sort.by(Sort.Direction.DESC, "createdAt");
```

---

## 5. Luồng xử lý MVC

```text
Browser
  ↓
URL Query Parameters
  ↓
OrderController
  ↓
OrderService
  ↓
OrderRepository
  ↓
Database
  ↓
OrderRepository trả Page<Order>
  ↓
OrderService xử lý logic
  ↓
OrderController đưa dữ liệu vào Model
  ↓
View hiển thị danh sách + phân trang + sắp xếp
```

---

## 6. Xử lý bẫy dữ liệu

### Bẫy 1: Trang âm hoặc quá lớn

Ví dụ:

```http
/orders/history?userId=1&page=-5
```

hoặc:

```http
/orders/history?userId=1&page=9999
```

Cách xử lý:

* Nếu `page < 0` thì đưa về `0`.
* Nếu `page >= totalPages` thì đưa về trang cuối cùng.
* Không để hệ thống bị lỗi 500.

---

### Bẫy 2: Sai trường sắp xếp

Ví dụ:

```http
/orders/history?userId=1&sortBy=cc-lnht_tinh
```

Cách xử lý:

* Chỉ cho phép sort theo whitelist.
* Nếu sortBy không hợp lệ thì dùng mặc định `createdAt`.

Danh sách sort hợp lệ:

```text
createdAt
totalAmount
```
