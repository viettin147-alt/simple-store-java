# SimpleStore Java - Thiet Ke Tong Quat Va Luong Di

Tai lieu nay mo ta kien truc tong quat cho mot ung dung e-commerce monolith kieu SimpleStore khi chuyen sang Java Spring Boot.

Muc tieu cua thiet ke la giu ung dung o dang **modular monolith**: mot application, mot database, nhung code duoc chia theo module nghiep vu ro rang de de bao tri va co the tach microservice sau nay neu can.

## 1. Muc Tieu He Thong

SimpleStore la mot ung dung e-commerce nho, gom hai nhom nguoi dung chinh:

- Khach hang: xem san pham, them vao gio hang, checkout, xem don hang.
- Quan tri vien: quan ly category, product, customer, order va xem dashboard.

He thong can dap ung:

- Server-rendered UI bang Thymeleaf.
- Dang nhap session-based bang Spring Security.
- Gio hang luu trong HTTP session.
- Du lieu chinh luu trong PostgreSQL.
- Schema duoc quan ly bang Flyway.
- Entity/DTO/Mapper tach biet.
- Controller -> Service -> Repository ro rang.
- Khong dung microservice, message broker, gateway, saga, CQRS trong giai doan monolith.

## 2. Tong Quan Kien Truc

```mermaid
flowchart LR
    Browser["Browser / User"]
    Security["Spring Security Filter Chain"]
    Controller["Spring MVC Controllers"]
    Service["Application Services"]
    Repository["Spring Data JPA Repositories"]
    DB[("PostgreSQL")]
    Thymeleaf["Thymeleaf Templates"]

    Browser --> Security
    Security --> Controller
    Controller --> Service
    Service --> Repository
    Repository --> DB
    Controller --> Thymeleaf
    Thymeleaf --> Browser
```

He thong chay nhu mot Spring Boot application duy nhat:

```text
simple-store-java
  -> Spring Boot App
      -> Spring MVC
      -> Thymeleaf
      -> Spring Security
      -> Spring Data JPA / Hibernate
      -> PostgreSQL
```

## 3. Kien Truc Module

Code duoc chia theo feature/package thay vi chia theo layer toan cuc.

```text
com.example.simplestore
├── config
├── security
├── common
├── user
├── auth
├── category
├── product
├── cart
├── order
├── admin
└── payment
```

Y nghia tung module:

| Module | Trach nhiem |
|---|---|
| `config` | Cau hinh JPA, seed data, initializer |
| `security` | Spring Security, login session, user details |
| `common` | BaseEntity, exception, helper, web advice |
| `user` | User, Role, repository |
| `auth` | Register, login page, authentication service |
| `category` | Category entity, CRUD, validation |
| `product` | Product entity, catalog, product CRUD |
| `cart` | Session cart, add/update/remove item |
| `order` | Checkout, order, order item, order status |
| `admin` | Dashboard va UI quan tri |
| `payment` | Placeholder cho payment sau nay |

## 4. Layering Trong Moi Module

Moi module nen tuan theo cau truc:

```text
Controller -> Service -> Repository -> Database
        \-> DTO/Form/View
        \-> Mapper
```

Vai tro:

- Controller: nhan HTTP request, bind form, dieu huong template.
- Service: chua business logic, transaction boundary.
- Repository: truy van database.
- Entity: mapping database table.
- DTO/Form/View: du lieu vao/ra UI.
- Mapper: chuyen doi Entity <-> DTO.

Vi du module product:

```text
product
├── Product.java
├── ProductController.java
├── CatalogController.java
├── ProductService.java
├── ProductRepository.java
├── dto
│   ├── ProductForm.java
│   ├── ProductView.java
│   └── ProductSearchCriteria.java
└── mapper
    └── ProductMapper.java
```

## 5. Tong Quan Database

Database chinh: PostgreSQL.

Schema duoc tao bang Flyway migration:

```text
src/main/resources/db/migration
├── V1__initial_database_setup.sql
├── V2__create_auth_tables.sql
├── V3__create_categories.sql
├── V4__create_products.sql
├── V5__create_orders.sql
└── V6__add_optimistic_lock_versions.sql
```

Bang chinh:

```text
roles
users
user_roles
categories
products
orders
order_items
flyway_schema_history
```

Quan he tong quat:

```mermaid
erDiagram
    USERS ||--o{ USER_ROLES : has
    ROLES ||--o{ USER_ROLES : assigned
    CATEGORIES ||--o{ PRODUCTS : contains
    USERS ||--o{ ORDERS : places
    ORDERS ||--o{ ORDER_ITEMS : contains
    PRODUCTS ||--o{ ORDER_ITEMS : referenced_by

    USERS {
        bigint id
        string email
        string password
        string full_name
        string phone_number
        boolean enabled
        boolean account_locked
        timestamp created_at
        timestamp updated_at
        bigint version
    }

    CATEGORIES {
        bigint id
        string name
        text description
        timestamp created_at
        timestamp updated_at
        bigint version
    }

    PRODUCTS {
        bigint id
        bigint category_id
        string name
        text description
        decimal price
        string image_url
        int stock
        timestamp created_at
        timestamp updated_at
        bigint version
    }

    ORDERS {
        bigint id
        bigint user_id
        timestamp order_date
        decimal total_amount
        string status
        text shipping_address
        timestamp created_at
        timestamp updated_at
        bigint version
    }

    ORDER_ITEMS {
        bigint id
        bigint order_id
        bigint product_id
        string product_name
        int quantity
        decimal unit_price
        timestamp created_at
        timestamp updated_at
        bigint version
    }
```

## 6. BaseEntity Va Auditing

Moi entity nghiep vu ke thua `BaseEntity`:

```text
id
created_at
updated_at
version
```

Y nghia:

- `id`: primary key.
- `created_at`: thoi diem tao record.
- `updated_at`: thoi diem cap nhat gan nhat.
- `version`: optimistic locking.

Spring Data JPA auditing tu dong dien `created_at` va `updated_at`.

## 7. Security Architecture

He thong dung Spring Security voi session-based authentication.

Phan quyen route:

| Route | Quyen |
|---|---|
| `/`, `/catalog/**` | Public |
| `/cart/**` | Public |
| `/login`, `/register` | Public |
| `/checkout`, `/orders/**` | Authenticated |
| `/admin/**` | Admin |

Luong login:

```mermaid
sequenceDiagram
    participant U as User
    participant B as Browser
    participant S as Spring Security
    participant UDS as CustomUserDetailsService
    participant DB as PostgreSQL

    U->>B: Nhap email/password
    B->>S: POST /login
    S->>UDS: loadUserByUsername(email)
    UDS->>DB: find user + roles
    DB-->>UDS: user data
    UDS-->>S: UserDetails
    S->>S: verify BCrypt password
    S-->>B: create session + redirect /
```

Luong register:

```mermaid
sequenceDiagram
    participant B as Browser
    participant C as AuthController
    participant A as AuthenticationService
    participant R as RoleRepository
    participant U as UserRepository
    participant DB as PostgreSQL

    B->>C: POST /register
    C->>A: register(request)
    A->>U: check email exists
    A->>R: load ROLE_USER
    A->>A: encode password
    A->>U: save user
    U->>DB: insert users/user_roles
    C-->>B: redirect /login
```

## 8. Storefront Catalog Flow

Route chinh:

```text
GET /
GET /catalog
GET /catalog?categoryId=1
GET /catalog?search=laptop
GET /catalog/{id}
```

Luong xem catalog:

```mermaid
sequenceDiagram
    participant B as Browser
    participant C as CatalogController
    participant S as ProductService
    participant R as ProductRepository
    participant DB as PostgreSQL
    participant T as Thymeleaf

    B->>C: GET /catalog
    C->>S: search(criteria)
    S->>R: search products with category
    R->>DB: select products
    DB-->>R: rows
    R-->>S: Page<Product>
    S-->>C: Page<ProductView>
    C->>T: model products/categories
    T-->>B: catalog/index.html
```

Product detail:

```mermaid
sequenceDiagram
    participant B as Browser
    participant C as CatalogController
    participant S as ProductService
    participant R as ProductRepository
    participant DB as PostgreSQL

    B->>C: GET /catalog/{id}
    C->>S: getDetails(id)
    S->>R: findWithCategoryById(id)
    R->>DB: select product join category
    DB-->>R: product
    S-->>C: ProductView
    C-->>B: catalog/details.html
```

## 9. Cart Flow

Cart duoc luu trong HTTP session, khong luu database.

Ly do:

- Cart la du lieu tam thoi.
- Cho phep user chua login them san pham.
- Don gian hon cho monolith.
- Chi tao order trong database khi checkout thanh cong.

Route:

```text
GET /cart
POST /cart/items
POST /cart/items/{productId}
POST /cart/items/{productId}/remove
POST /cart/clear
```

Luong add to cart:

```mermaid
sequenceDiagram
    participant B as Browser
    participant C as CartController
    participant S as CartService
    participant P as ProductRepository
    participant DB as PostgreSQL
    participant Session as HTTP Session

    B->>C: POST /cart/items productId quantity
    C->>S: addItem(session, productId, quantity)
    S->>P: findById(productId)
    P->>DB: select product
    DB-->>P: product
    S->>Session: create/update shopping_cart
    C-->>B: redirect /cart
```

Cart object nen chi chua snapshot:

```text
productId
productName
imageUrl
unitPrice
quantity
subtotal
```

Khong nen luu JPA entity trong session.

## 10. Checkout Va Order Flow

Checkout yeu cau user da dang nhap.

Route:

```text
GET /checkout
POST /checkout
GET /orders
GET /orders/{id}
GET /orders/confirmation/{id}
```

Luong checkout:

```mermaid
sequenceDiagram
    participant B as Browser
    participant C as OrderController
    participant Cart as CartService
    participant O as OrderService
    participant U as UserRepository
    participant P as ProductRepository
    participant OR as OrderRepository
    participant DB as PostgreSQL
    participant Session as HTTP Session

    B->>C: POST /checkout
    C->>Cart: getCart(session)
    Cart->>Session: read shopping_cart
    C->>O: checkout(userEmail, cart, form)
    O->>U: find user by email
    U->>DB: select user
    loop each cart item
        O->>P: findByIdForUpdate(productId)
        P->>DB: select product for update
        O->>O: validate stock
        O->>O: decrease stock
        O->>O: create OrderItem snapshot
    end
    O->>OR: save order
    OR->>DB: insert orders/order_items + update products
    O-->>C: saved order
    C->>Cart: clear(session)
    C-->>B: redirect /orders/confirmation/{id}
```

Transaction boundary nam o:

```text
OrderService.checkout()
```

Day la noi phai dung `@Transactional`, vi cac thao tac sau can thanh cong/thất bai cung nhau:

- Load user.
- Lock product.
- Validate stock.
- Tru ton kho.
- Tao order.
- Tao order items.
- Luu database.

## 11. Admin Flow

Admin module la UI quan tri, khong so huu domain data rieng.

Route:

```text
GET /admin
GET /admin/products
POST /admin/products
POST /admin/products/{id}
POST /admin/products/{id}/delete
GET /admin/categories
POST /admin/categories
POST /admin/categories/{id}
POST /admin/categories/{id}/delete
GET /admin/orders
POST /admin/orders/{id}/status
GET /admin/customers
POST /admin/customers/{id}
POST /admin/customers/{id}/toggle-lock
```

Admin dashboard:

```mermaid
flowchart TD
    A["GET /admin"] --> B["AdminDashboardController"]
    B --> C["AdminDashboardService"]
    C --> D["count users"]
    C --> E["count categories"]
    C --> F["count products"]
    C --> G["count orders"]
    C --> H["sum revenue"]
    D --> I["admin/index.html"]
    E --> I
    F --> I
    G --> I
    H --> I
```

Admin product/category nen dung inline CRUD:

```text
Page gom:
- Form create/edit o ben trai.
- Table list o ben phai.
- Save, Edit, Delete actions.
```

Cach nay gan voi Blazor admin ban dau, nhung van dung Spring MVC + Thymeleaf.

## 12. Error Handling

Loi nen chia thanh 3 nhom:

| Loai loi | Vi du | Cach xu ly |
|---|---|---|
| Validation error | form rong, price am | tra ve form voi error |
| Business error | out of stock, duplicate category | flash message hoac form error |
| Not found | product/order khong ton tai | trang 404 hoac redirect |

Common exceptions:

```text
ApplicationException
BusinessRuleException
ResourceNotFoundException
```

Global handler:

```text
GlobalExceptionHandler
```

Controller khong nen hien stacktrace ra UI.

## 13. Transaction Strategy

Nguyen tac:

```text
Read operation  -> @Transactional(readOnly = true)
Write operation -> @Transactional
```

Vi du:

| Method | Transaction |
|---|---|
| `ProductService.search()` | readOnly |
| `ProductService.create()` | write |
| `CategoryService.findAll()` | readOnly |
| `OrderService.checkout()` | write |
| `AdminOrderService.updateStatus()` | write |
| `AdminDashboardService.getStats()` | readOnly |

Controller khong nen quan ly transaction. Transaction nen nam o service layer.

## 14. JPA Relationship Strategy

Mac dinh nen uu tien lazy loading:

```text
Product -> Category: ManyToOne LAZY
Order -> User: ManyToOne LAZY
Order -> OrderItem: OneToMany LAZY
OrderItem -> Product: ManyToOne LAZY
```

Khi can hien thi du lieu lien quan, dung:

```text
@EntityGraph
join fetch
DTO projection
```

Khong nen bat `spring.jpa.open-in-view=true`.

Nen dung:

```yaml
spring.jpa.open-in-view: false
```

Ly do:

- Tranh lazy loading bat ngo trong template.
- Buoc service layer phai chuan bi day du data.
- De kiem soat performance hon.

## 15. Deployment Local Bang Docker Compose

Ung dung dung Docker Compose cho PostgreSQL.

```mermaid
flowchart LR
    App["Spring Boot App :8080"]
    PG[("PostgreSQL Docker :15432")]
    Volume["Docker named volume"]

    App --> PG
    PG --> Volume
```

Thong tin ket noi:

```text
Host: localhost
Port: 15432
Database: simple_store
Username: simple_store
Password: simple_store
```

Lenh thuong dung:

```pwsh
docker compose up -d
docker compose stop
docker compose down
```

Khong dung lenh nay neu muon giu data:

```pwsh
docker compose down -v
```

Vi `-v` se xoa volume PostgreSQL.

## 16. Luong Chay Tong Quat Cua Mot Request

```mermaid
flowchart TD
    A["HTTP Request"] --> B["Spring Security"]
    B --> C{"Allowed?"}
    C -- No --> D["Redirect login / Access denied"]
    C -- Yes --> E["Controller"]
    E --> F["Validate input"]
    F --> G["Service"]
    G --> H["Repository"]
    H --> I["PostgreSQL"]
    I --> H
    H --> G
    G --> E
    E --> J["Model"]
    J --> K["Thymeleaf Template"]
    K --> L["HTML Response"]
```

## 17. Boundary Neu Sau Nay Tach Microservice

Ngay trong monolith nen dinh nghia ownership:

| Boundary | So huu |
|---|---|
| Auth | users, roles, login/register |
| Catalog | categories, products, search |
| Cart | temporary cart state |
| Order | orders, order_items, checkout |
| Admin | UI quan tri, khong so huu data |

Neu chuan bi tach microservice, khong nen de module `order` phu thuoc qua sau vao `ProductRepository`.

Nen tao port:

```java
public interface ProductCatalogPort {
    ProductSnapshot getProductForCheckout(Long productId);
    void reserveStock(Long productId, int quantity);
}
```

Trong monolith, port nay co implementation dung JPA repository.

Sau nay khi tach Catalog service, implementation co the doi sang HTTP client ma OrderService it bi anh huong.

## 18. Non-Goals O Giai Doan Monolith

Khong lam trong giai doan nay:

- Microservices.
- RabbitMQ/Kafka.
- Saga.
- CQRS/Event Sourcing.
- API Gateway.
- Redis cart.
- Distributed transaction.
- Multi-database per service.

Nhung co the chuan bi bang code boundary sach.

## 19. Tong Ket Kien Truc

Kien truc khuyen dung:

```text
Spring Boot Modular Monolith
Package by Feature
Spring MVC + Thymeleaf
Spring Security Session Auth
Session-based Cart
JPA/Hibernate + PostgreSQL
Flyway Migration
Service-level Transactions
Admin as Management UI
Ready-to-extract Boundaries
```

He thong tot khi:

- Moi module co boundary ro.
- Controller mong, service chua logic.
- Repository chi lo persistence.
- Entity khong bi expose tuy tien.
- Transaction nam dung cho.
- Schema nam trong Flyway.
- UI route click duoc end-to-end.
- Co the tach Catalog/Order sau nay ma khong phai viet lai toan bo.
