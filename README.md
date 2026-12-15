# Mini Inventory Management Service

Hệ thống Backend API quản lý kho hàng, được xây dựng bằng Spring Boot 3.5, Spring Security (JWT + Refresh Token) và
PostgreSQL 17.

## Tính năng chính

- **Xác thực & Phân quyền (`Auth` & `Security`)**:
    - Xác thực stateless bằng **JWT Access Token** (`Bearer`) kết hợp **Refresh Token** lưu trong `HttpOnly` cookie.
    - Hỗ trợ **Refresh Token Rotation** và **Reuse Detection** (tự động thu hồi toàn bộ refresh token đang hoạt động của
      user khi phát hiện token đã bị thu hồi được dùng lại).
    - Phân quyền theo vai trò (`STAFF`, `CUSTOMER`) với `@EnableMethodSecurity`.
    - Hỗ trợ tự động tạo tài khoản `STAFF` mặc định khi khởi động qua cấu hình bootstrap (`BootstrapStaffRunner`).
- **Quản lý người dùng & khách hàng (`User` & `Customer`)**:
    - Đăng ký tài khoản `CUSTOMER` công khai (tự động tạo hồ sơ `Customer` đi kèm).
    - `STAFF` có thể tạo tài khoản theo vai trò (`STAFF` / `CUSTOMER`) và tra cứu danh sách người dùng / khách hàng.
    - Đổi mật khẩu (tự động thu hồi toàn bộ refresh token hiện có) và cập nhật thông tin cá nhân (`Customer`).
- **Quản lý kho hàng (`Location`)**: Tạo, tra cứu (theo ID / mã `code`), cập nhật, đổi kho mặc định, đổi trạng thái kho.
- **Quản lý sản phẩm & biến thể (`Product` & `Variant`)**:
    - Tạo sản phẩm kèm danh sách biến thể, tra cứu và cập nhật.
    - Phân tách dữ liệu hiển thị theo vai trò (`CUSTOMER` chỉ xem được sản phẩm đang hoạt động).
- **Quản lý tồn kho đa kho (`InventoryItem` & `InventoryLevel`)**:
    - Tự động khởi tạo `InventoryItem` (1-1) cho mỗi `Variant`.
    - Tự động kết nối tồn kho ban đầu tại kho mặc định cho các mặt hàng có `tracked = true` (trừ sản phẩm `archived`).
    - Hỗ trợ kết nối sản phẩm tới nhiều kho khác nhau và tra cứu tồn kho theo sản phẩm / kho / kết hợp cả hai.
- **Xuất/nhập kho kèm Audit Log (`InventoryAdjustment`)**:
    - Hỗ trợ xuất/nhập kho có lý do (`reason`), ghi nhận người thực hiện (`actor`), số tồn sau biến động (`onHandAfter`)
      và `requestId` chống trùng lặp.
    - Lưu lịch sử bất biến (`@Immutable`) kèm phân trang và kiểm soát các trường sort hợp lệ.

---

## Công nghệ sử dụng

| Thành phần    | Công nghệ / Phiên bản                                                    |
|---------------|--------------------------------------------------------------------------|
| Ngôn ngữ      | Java 17                                                                  |
| Framework     | Spring Boot 3.5.14 (`Web`, `Data JPA`, `Security`, `Validation`), Gradle |
| Xác thực      | `nimbus-jose-jwt` 10.11 (JWT), HttpOnly Cookie (Refresh Token)           |
| Cơ sở dữ liệu | PostgreSQL 17 (`postgres:17-alpine` qua Docker Compose), Flyway          |
| Tiện ích      | Lombok, Jakarta Bean Validation, Testcontainers                          |

---

## Cấu trúc dự án

```text
product-manager/
├── build.gradle
├── database/
│   ├── db-compose.yaml                 # Docker Compose chạy PostgreSQL 17
│   └── .env.example                    # Mẫu biến môi trường cho database
└── src/
    ├── main/
    │   ├── java/com/example/productmanager/
    │   │   ├── ProductManagerApplication.java
    │   │   ├── auth/                   # AuthController, AuthService, JwtService, RefreshToken, Filter
    │   │   ├── security/               # SecurityConfig, CustomUserDetails, EntryPoint, AccessDeniedHandler
    │   │   ├── user/                   # User & Customer (Entity, Repo, Service, Controller, DTO, Mapper)
    │   │   ├── location/               # Quản lý kho hàng
    │   │   ├── product/                # Quản lý sản phẩm & biến thể
    │   │   ├── inventory/              # InventoryItem, InventoryLevel, InventoryAdjustment
    │   │   └── common/
    │   │       ├── config/             # JwtProperties, CorsProperties, RefreshCookieProperties, BootstrapStaffProperties
    │   │       ├── exception/          # GlobalExceptionHandler & custom exceptions
    │   │       ├── runner/             # BootstrapStaffRunner
    │   │       ├── utils/              # PageableValidator
    │   │       └── validator/          # @NotZero, @VNPhoneNumber
    │   └── resources/
    │       ├── application.properties
    │       └── db/migration/           # Các file SQL migration
    └── test/
        ├── java/com/example/productmanager/
        │   ├── auth/
        │   ├── common/
        │   ├── product/
        │   ├── security/
        │   └── user/
        └── resources/
            └── application-test.properties
```

---

## Mô hình dữ liệu

```mermaid
erDiagram
    USERS ||--o{ REFRESH_TOKENS: owns
    USERS ||--o| CUSTOMERS: has_profile
    USERS ||--o{ INVENTORY_ADJUSTMENTS: performs
    PRODUCTS ||--o{ VARIANTS: has
    VARIANTS ||--|| INVENTORY_ITEMS: maps_to
    INVENTORY_ITEMS ||--o{ INVENTORY_LEVELS: stocked_in
    LOCATIONS ||--o{ INVENTORY_LEVELS: stores
    INVENTORY_ITEMS ||--o{ INVENTORY_ADJUSTMENTS: logged_for
    LOCATIONS ||--o{ INVENTORY_ADJUSTMENTS: occurs_at

    USERS {
        bigint id PK
        varchar username UK
        varchar password_hash
        varchar role "STAFF | CUSTOMER"
        varchar status "ACTIVE | INACTIVE"
        timestamp created_at
        timestamp updated_at
        bigint version
    }

    REFRESH_TOKENS {
        bigint id PK
        bigint user_id FK
        varchar token_hash UK
        timestamp expires_at
        timestamp revoked_at
        timestamp created_at
    }

    CUSTOMERS {
        bigint id PK
        bigint user_id FK, UK
        varchar full_name
        varchar phone
        varchar address
        timestamp created_at
        timestamp updated_at
        bigint version
    }

    PRODUCTS {
        bigint id PK
        varchar name
        varchar description
        varchar status "DRAFT | ACTIVE | ARCHIVED"
        timestamp created_at
        timestamp updated_at
        bigint version
    }

    VARIANTS {
        bigint id PK
        bigint product_id FK
        varchar sku UK
        varchar name
        varchar description
        decimal price
        timestamp created_at
        timestamp updated_at
        bigint version
    }

    LOCATIONS {
        bigint id PK
        varchar code UK
        varchar name
        varchar description
        varchar status "ACTIVE | INACTIVE"
        boolean default_location
        timestamp created_at
        timestamp updated_at
    }

    INVENTORY_ITEMS {
        bigint id PK
        bigint variant_id FK, UK
        boolean tracked
        decimal cost_price
        timestamp created_at
        timestamp updated_at
        bigint version
    }

    INVENTORY_LEVELS {
        bigint id PK
        bigint inventory_item_id FK
        bigint location_id FK
        bigint on_hand
        bigint available
        timestamp created_at
        timestamp updated_at
        bigint version
    }

    INVENTORY_ADJUSTMENTS {
        bigint id PK
        bigint inventory_item_id FK
        bigint location_id FK
        bigint actor_id FK
        varchar request_id UK
        bigint delta
        bigint on_hand_after
        varchar reason
        varchar note
        timestamp created_at
    }
```

**Các ràng buộc ở mức cơ sở dữ liệu:**

- `inventory_levels`: `UNIQUE (inventory_item_id, location_id)` và
  `CHECK (available >= 0 AND available <= on_hand AND on_hand >= 0)`.
- `inventory_adjustments`: `UNIQUE (request_id)`, `CHECK (delta <> 0)` và `FK (actor_id -> users.id)`.

---

## Quy tắc nghiệp vụ

### Xác thực & Tài khoản (`Auth` & `User`)

1. `username` được chuẩn hóa về chữ thường (`lowercase`) và là duy nhất.
2. Tài khoản `INACTIVE` không thể đăng nhập, không thể dùng access token hiện có và không thể refresh token.
3. Khi đổi mật khẩu hoặc phát hiện refresh token bị dùng lại (reuse), toàn bộ refresh token đang hoạt động của user sẽ
   bị thu hồi.

### Kho hàng (`Location`)

1. Kho hàng đầu tiên được tạo luôn tự động là **kho mặc định** (`defaultLocation = true`).
2. Khi tạo kho mới với `defaultLocation = true` hoặc đổi kho mặc định, kho mặc định cũ sẽ tự động bị gỡ cờ.
3. Không thể chuyển kho mặc định sang `inactive` và không thể đặt kho `inactive` làm kho mặc định.

### Sản phẩm & Biến thể (`Product` & `Variant`)

1. Sản phẩm khi tạo bắt buộc phải có ít nhất 1 biến thể; trạng thái mặc định là `draft` nếu không truyền.
2. `sku` phải duy nhất trong cùng request và trên toàn hệ thống.
3. Không thể thêm biến thể mới vào sản phẩm có trạng thái `archived`.

### Tồn kho & Biến động kho (`Inventory`)

1. Không thể kết nối (`connect`) hoặc xuất/nhập kho (`adjust`) nếu:
    - Sản phẩm đang ở trạng thái `archived`.
    - Kho hàng đang ở trạng thái `inactive`.
    - Mặt hàng có `tracked = false`.
2. Mỗi cặp `(inventoryItemId, locationId)` chỉ có tối đa 1 `InventoryLevel`.
3. Mỗi giao dịch `adjust` bắt buộc có `requestId` duy nhất để chống trùng lặp và `delta != 0`.
4. Xuất kho không được làm `available < 0` hoặc `onHand < 0`; mọi phép tính đều kiểm tra tràn số `Long`.
5. *Hiện tại nhập/xuất kho cộng/trừ đồng thời cả `onHand` và `available` theo `delta`.*

---

## API

Tất cả các API (trừ nhóm public của `/api/auth`) yêu cầu header `Authorization: Bearer <access_token>`.  
Các API phân trang sử dụng tham số chuẩn của Spring Data: `?page=0&size=10&sort=id,asc`.

### 1. Giá trị Enum trong JSON

Các enum được serialize/deserialize bằng chữ thường (`snake_case`):

| Enum                        | Giá trị JSON hợp lệ                                                                                                 |
|-----------------------------|---------------------------------------------------------------------------------------------------------------------|
| `UserRole`                  | `"staff"`, `"customer"`                                                                                             |
| `UserStatus`                | `"active"`, `"inactive"`                                                                                            |
| `LocationStatus`            | `"active"`, `"inactive"`                                                                                            |
| `ProductStatus`             | `"draft"`, `"active"`, `"archived"`                                                                                 |
| `InventoryAdjustmentReason` | `"inventory_initialize"`, `"inventory_adjust"`, `"inventory_change_by_damaged"`, `"inventory_change_by_correction"` |

---

### 2. Auth API (`/api/auth`)

| Method | Endpoint             | Quyền         | Mô tả                                                                     | Status thành công |
|--------|----------------------|---------------|---------------------------------------------------------------------------|-------------------|
| `POST` | `/api/auth/register` | Public        | Đăng ký tài khoản `customer` mới                                          | `201 Created`     |
| `POST` | `/api/auth/login`    | Public        | Đăng nhập, trả về access token và set refresh token vào `HttpOnly` cookie | `200 OK`          |
| `POST` | `/api/auth/refresh`  | Public        | Xoay vòng refresh token từ cookie và cấp access token mới                 | `200 OK`          |
| `POST` | `/api/auth/logout`   | Public        | Thu hồi refresh token hiện tại và xóa cookie                              | `204 No Content`  |
| `GET`  | `/api/auth/me`       | Authenticated | Lấy thông tin tài khoản đang đăng nhập                                    | `200 OK`          |

---

### 3. Users & Customers API (`/api/users`, `/api/customers`)

| Method  | Endpoint                     | Quyền               | Mô tả                                                          | Status thành công |
|---------|------------------------------|---------------------|----------------------------------------------------------------|-------------------|
| `POST`  | `/api/users`                 | `STAFF`             | Tạo tài khoản mới theo vai trò (`staff` hoặc `customer`)       | `201 Created`     |
| `GET`   | `/api/users`                 | `STAFF`             | Danh sách người dùng (phân trang, mặc định `size=10, sort=id`) | `200 OK`          |
| `GET`   | `/api/users/{id}`            | `STAFF`             | Xem chi tiết người dùng theo ID                                | `200 OK`          |
| `POST`  | `/api/users/change-password` | `STAFF`, `CUSTOMER` | Đổi mật khẩu của tài khoản đang đăng nhập                      | `200 OK`          |
| `GET`   | `/api/customers`             | `STAFF`             | Danh sách khách hàng (phân trang, mặc định `size=10, sort=id`) | `200 OK`          |
| `GET`   | `/api/customers/{id}`        | `STAFF`             | Xem chi tiết khách hàng theo ID                                | `200 OK`          |
| `GET`   | `/api/customers/me`          | `CUSTOMER`          | Xem hồ sơ khách hàng của bản thân                              | `200 OK`          |
| `PATCH` | `/api/customers/me`          | `CUSTOMER`          | Cập nhật hồ sơ khách hàng của bản thân                         | `200 OK`          |

---

### 4. Locations API (`/api/locations`) — Yêu cầu quyền `STAFF`

| Method  | Endpoint                      | Mô tả                                                            | Status thành công |
|---------|-------------------------------|------------------------------------------------------------------|-------------------|
| `GET`   | `/api/locations`              | Danh sách kho (phân trang, mặc định `size=20, sort=id`)          | `200 OK`          |
| `GET`   | `/api/locations/{id}`         | Xem chi tiết kho theo ID                                         | `200 OK`          |
| `GET`   | `/api/locations/code/{code}`  | Xem chi tiết kho theo mã `code`                                  | `200 OK`          |
| `POST`  | `/api/locations`              | Tạo kho hàng mới                                                 | `201 Created`     |
| `PATCH` | `/api/locations/{id}`         | Cập nhật thông tin kho (`code`, `name`, `description`, `status`) | `200 OK`          |
| `PATCH` | `/api/locations/{id}/default` | Chuyển kho có mã `id` thành kho mặc định                         | `200 OK`          |

---

### 5. Products & Variants API (`/api/products`, `/api/variants`)

| Method  | Endpoint                             | Quyền               | Mô tả                                                         | Status thành công |
|---------|--------------------------------------|---------------------|---------------------------------------------------------------|-------------------|
| `GET`   | `/api/products`                      | `STAFF`, `CUSTOMER` | Danh sách sản phẩm kèm variants (mặc định `size=10, sort=id`) | `200 OK`          |
| `GET`   | `/api/products/{id}`                 | `STAFF`, `CUSTOMER` | Xem chi tiết sản phẩm kèm variants theo ID                    | `200 OK`          |
| `POST`  | `/api/products`                      | `STAFF`             | Tạo mới sản phẩm kèm danh sách biến thể                       | `201 Created`     |
| `PATCH` | `/api/products/{id}`                 | `STAFF`             | Cập nhật sản phẩm (`name`, `description`, `status`)           | `200 OK`          |
| `GET`   | `/api/variants`                      | `STAFF`             | Danh sách biến thể (phân trang, mặc định `size=20, sort=id`)  | `200 OK`          |
| `GET`   | `/api/variants/{id}`                 | `STAFF`             | Xem chi tiết biến thể theo ID                                 | `200 OK`          |
| `GET`   | `/api/variants/sku/{sku}`            | `STAFF`             | Xem chi tiết biến thể theo SKU                                | `200 OK`          |
| `POST`  | `/api/products/{productId}/variants` | `STAFF`             | Thêm biến thể mới cho sản phẩm                                | `201 Created`     |
| `PATCH` | `/api/variants/{id}`                 | `STAFF`             | Cập nhật biến thể (`sku`, `name`, `description`, `price`)     | `200 OK`          |

---

### 6. Inventory API (`/api/inventory`) — Yêu cầu quyền `STAFF`

| Method  | Endpoint                     | Mô tả                                                                                                                                                 | Status thành công |
|---------|------------------------------|-------------------------------------------------------------------------------------------------------------------------------------------------------|-------------------|
| `GET`   | `/api/inventory`             | Tra cứu tồn kho. Hỗ trợ lọc tùy chọn `?inventoryItemId=&locationId=` (mặc định `size=10, sort=id`)                                                    | `200 OK`          |
| `POST`  | `/api/inventory/connect`     | Kết nối một `inventoryItem` vào một kho (`location`)                                                                                                  | `201 Created`     |
| `POST`  | `/api/inventory/adjust`      | Điều chỉnh tồn kho (nhập/xuất/hỏng/kiểm kê) và ghi audit log kèm `actor`                                                                              | `201 Created`     |
| `GET`   | `/api/inventory/adjustments` | Xem lịch sử biến động kho. **Bắt buộc** truyền `?inventoryItemId=&locationId=` (mặc định `size=10`, sắp xếp mới nhất trước theo `createdAt, id DESC`) | `200 OK`          |
| `PATCH` | `/api/inventory/items/{id}`  | Cập nhật cấu hình mặt hàng tồn kho (`tracked`, `costPrice`)                                                                                           | `200 OK`          |

**Ví dụ điều chỉnh tồn kho (`POST /api/inventory/adjust`):**

```json
{
  "inventoryItemId": 1,
  "locationId": 1,
  "requestId": "ADJ-20261215-001",
  "delta": 50,
  "reason": "inventory_initialize",
  "note": "Nhap kho dot dau"
}
```

---

## Chuẩn phản hồi lỗi

Toàn bộ ngoại lệ được xử lý tập trung tại `GlobalExceptionHandler` (kết hợp `CustomAuthenticationEntryPoint` và
`CustomAccessDeniedHandler` cho các lỗi bảo mật).

| HTTP Status                 | Nguyên nhân                                                                                                                                                                     |
|-----------------------------|---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| `400 Bad Request`           | Vi phạm nghiệp vụ (`BusinessException`), lỗi validation DTO (`@Valid`), sai trường sort (`PropertyReferenceException`), thiếu query param bắt buộc, JSON hoặc enum không hợp lệ |
| `401 Unauthorized`          | Chưa xác thực, access/refresh token không hợp lệ hoặc hết hạn (`AuthenticationException`, `InvalidTokenException`)                                                              |
| `403 Forbidden`             | Không đủ quyền truy cập endpoint (`AccessDeniedException`)                                                                                                                      |
| `404 Not Found`             | Không tìm thấy tài nguyên (`ResourceNotFoundException`) hoặc đường dẫn không tồn tại                                                                                            |
| `405 Method Not Allowed`    | Gọi sai HTTP method cho endpoint                                                                                                                                                |
| `409 Conflict`              | Trùng tài nguyên (`DuplicateResourceException`), vi phạm ràng buộc DB (`DataIntegrityViolationException`), xung đột Optimistic Lock (`ObjectOptimisticLockingFailureException`) |
| `500 Internal Server Error` | Lỗi hệ thống                                                                                                                                                                    |

```json
{
  "status": 404,
  "error": "Not Found",
  "message": "Location not found",
  "path": "/api/locations/999",
  "timestamp": "2026-12-15T08:30:00"
}
```

---

## Cài đặt & Chạy ứng dụng

### Môi trường

- **JDK 17** trở lên
- **Docker** và **Docker Compose** (để chạy PostgreSQL cục bộ)

### Bước 1: Khởi động PostgreSQL bằng Docker Compose

Sao chép file mẫu và điền thông tin kết nối cục bộ vào `database/.env` (không commit lên Git):

```bash
cp database/.env.example database/.env
docker compose -f database/db-compose.yaml --env-file database/.env up -d
```

### Bước 2: Thiết lập biến môi trường

Ứng dụng đọc cấu hình từ biến môi trường trong `src/main/resources/application.properties`. Thiết lập các biến sau ở môi
trường cục bộ trên máy (thay bằng giá trị thực tế):

```bash
# Database
DS_URL=your_postgres_url    # Example: jdbc:postgresql://localhost:5432/product_manager
DS_USERNAME=your_postgres_user
DS_PASSWORD=your_postgres_password

# CORS
CORS_ALLOWED_ORIGINS=http://localhost:3000

# JWT & Refresh Cookie
JWT_SECRET=your_base64_or_strong_jwt_secret_key_here
JWT_ACCESS_TOKEN_EXPIRATION=15m
JWT_REFRESH_TOKEN_EXPIRATION=7d
REFRESH_COOKIE_NAME=refresh_token
REFRESH_COOKIE_SECURE=false
REFRESH_COOKIE_SAME_SITE=Lax
REFRESH_COOKIE_PATH=/api/auth

# Bootstrap tài khoản STAFF mặc định (tùy chọn)
BOOTSTRAP_STAFF_ENABLED=true
BOOTSTRAP_STAFF_USERNAME=admin
BOOTSTRAP_STAFF_PASSWORD=your_initial_staff_password
```

### Bước 3: Chạy ứng dụng

```bash
./gradlew bootRun
```

Ứng dụng mặc định lắng nghe tại `http://localhost:8080`.
