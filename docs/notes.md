# Bài 14: Quan hệ giữa các Entity

Ngày làm: ____/____/______

---

## Thí nghiệm

Cách ghi: dán **đúng câu SQL hoặc dòng lỗi** từ log IntelliJ (không cần cả đoạn log dài, chỉ phần liên quan). Phần "Giải thích" viết bằng lời của bạn.

### A. Cascade lưu item thay mình

**A1. Code đúng (`cascade = CascadeType.ALL`), gọi K02 (thêm sản phẩm vào giỏ)**

SQL trong log:

```sql
Hibernate: 
    select
        c1_0.id,
        c1_0.created_at,
        c1_0.updated_at,
        c1_0.user_id 
    from
        carts c1_0 
    where
        c1_0.user_id=?
Hibernate: 
    select
        p1_0.id,
        p1_0.category_id,
        p1_0.created_at,
        p1_0.description,
        p1_0.name,
        p1_0.price,
        p1_0.status,
        p1_0.stock,
        p1_0.updated_at 
    from
        products p1_0 
    where
        p1_0.id=?
Hibernate: 
    select
        i1_0.cart_id,
        i1_0.id,
        i1_0.created_at,
        i1_0.product_id,
        i1_0.quantity,
        i1_0.updated_at 
    from
        cart_items i1_0 
    where
        i1_0.cart_id=?
Hibernate: 
    insert 
    into
        cart_items
        (cart_id, created_at, product_id, quantity, updated_at) 
    values
        (?, ?, ?, ?, ?)
```

Có câu `insert into cart_items` không? ( x ) Có  ( ) Không

**A2. Bỏ `cascade`, giữ `orphanRemoval`, gọi K02 rồi GET giỏ**

Response của K02:

```json
{
  "userId": 1,
  "items": [
    {
      "productId": 3,
      "productName": "Sản phẩm 3",
      "unitPrice": 1500000,
      "quantity": 3,
      "lineTotal": 4500000
    },
    {
      "productId": 4,
      "productName": "Sản phẩm 4",
      "unitPrice": 2000000,
      "quantity": 1,
      "lineTotal": 2000000
    }
  ],
  "totalAmount": 6500000
}
```

Response của GET giỏ:

```json
{
  "userId": 1,
  "items": [
    {
      "productId": 3,
      "productName": "Sản phẩm 3",
      "unitPrice": 1500000,
      "quantity": 3,
      "lineTotal": 4500000
    }
  ],
  "totalAmount": 4500000
}
```

Lỗi trong log (nếu có):

```

```

Item có được lưu vào database không? ( ) Có  ( x ) Không

**Giải thích:**
Do bỏ cascade ở Entity cha, nên thao tác lưu không được tự động lan sang Entity con

---

### B. orphanRemoval

**B1. Code đúng, thêm sản phẩm rồi gọi K08 (xóa sản phẩm khỏi giỏ)**

SQL trong log:

```sql
    delete 
    from
        cart_items 
    where
        id=?
```

Có câu `delete from cart_items` không? ( x ) Có  ( ) Không

**B2. Bỏ `orphanRemoval`, giữ `cascade`, lặp lại**

SQL trong log:

```sql
    Hibernate: 
    select
        c1_0.id,
        c1_0.created_at,
        c1_0.updated_at,
        c1_0.user_id 
    from
        carts c1_0 
    where
        c1_0.user_id=?
Hibernate: 
    select
        i1_0.cart_id,
        i1_0.id,
        i1_0.created_at,
        i1_0.product_id,
        i1_0.quantity,
        i1_0.updated_at 
    from
        cart_items i1_0 
    where
        i1_0.cart_id=?
```

Response của K08:

```json
{
  "userId": 1,
  "items": [],
  "totalAmount": 0
}
```

Response khi GET giỏ lại:

```json
{
  "userId": 1,
  "items": [
    {
      "productId": 3,
      "productName": "Sản phẩm 3",
      "unitPrice": 1500000,
      "quantity": 1,
      "lineTotal": 1500000
    }
  ],
  "totalAmount": 1500000
}
```

Sản phẩm còn trong giỏ không? ( x ) Còn  ( ) Không

**Giải thích (vì sao K08 trả giỏ trống mà GET lại vẫn còn):**
Thực tế ở bước K08, chỉ loại bỏ mối quan hệ của CartItem X với Cart của user. Nên kết quả trả ra không còn OrderItem X 
trong Cart của user.
Nhưng do không có orphanRemoval, nên việc loại bỏ chỉ thể hiện ở tầng service mà không tự động thực hiện xóa khỏi DB vậy
nên khi GET ra vẫn còn.
---

### C. Quên mappedBy

Bỏ `mappedBy = "cart"` trên `Cart.items`, chạy app.

Kết quả `SHOW TABLES;`:

```
cart_items
carts
carts_items
categories
order_items
orders
products
users
```

Tên bảng thừa: carts_items

Kết quả `SHOW CREATE TABLE <bảng thừa>;`:

```sql
CREATE TABLE `carts_items` (
   `cart_id` bigint NOT NULL,
   `items_id` bigint NOT NULL,
   UNIQUE KEY `UKqh6eu5td19tdxi31j9u6axlaf` (`items_id`),
   KEY `FKpulqfptcuw8ttvds9pihgai16` (`cart_id`),
   CONSTRAINT `FK69xi9wmv7eowgjemoxlogkcy1` FOREIGN KEY (`items_id`) REFERENCES `cart_items` (`id`),
   CONSTRAINT `FKpulqfptcuw8ttvds9pihgai16` FOREIGN KEY (`cart_id`) REFERENCES `carts` (`id`)
 ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci
```

Đã trả code về và `DROP TABLE` bảng thừa? ( x ) Rồi

**Giải thích (vì sao Hibernate tạo bảng này):**
Do khi bỏ thì bên phía Cart(OneToMany) không xác định được mối quan hệ đang được quản lý ở phía nào. Nên Hibernate tạo
một bảng trung gian để lưu thông tin liên kết

---

### D. Quên cập nhật owning side

Sửa `Cart.addItem` thành `new CartItem(null, product, quantity)`, gọi K02.

Lỗi trong log:

```

2026-12-30T15:31:06.366+07:00  WARN 24916 --- [ecommerceMini] [nio-8080-exec-1] org.hibernate.orm.jdbc.error             : HHH000247: ErrorCode: 1048, SQLState: 23000
2026-12-30T15:31:06.366+07:00  WARN 24916 --- [ecommerceMini] [nio-8080-exec-1] org.hibernate.orm.jdbc.error             : Column 'cart_id' cannot be null
2026-12-30T15:31:06.378+07:00  WARN 24916 --- [ecommerceMini] [nio-8080-exec-1] c.s.e.exception.GlobalExceptionHandler   : Vi phạm ràng buộc dữ liệu: Column 'cart_id' cannot be null
```

HTTP status trả về: 409

**Giải thích (item đã nằm trong `cart.items` rồi, sao vẫn lỗi):**
Ở phía service thì add item vào cart.items thì không vấn để. Nhưng khi chạy Hibernate sẽ dùng lệnh insert kèm theo cả
cart_id, mà field này có ràng buộc not null ở DB nên xảy ra lỗi xung đột dữ liệu.

---

### E. Ràng buộc UNIQUE

Câu SQL đã chạy:

```sql
INSERT INTO cart_items (cart_id, product_id, quantity, created_at, updated_at)
VALUES (1, 3, 1, NOW(), NOW());
```

Lỗi MySQL:

```
Error Code: 1062. Duplicate entry '1-3' for key 'cart_items.uk_cart_items_cart_product'
```

**Giải thích (code đã cộng dồn trong `addItem` rồi, sao vẫn cần ràng buộc này):**
Ở trong code, khi check sản phẩm đã có trong giỏ hàng thì cộng dồn. Và Hibernate sẽ chạy câu SQL UPDATE với item tương
ứng. Còn trong SQL chạy lệnh INSERT đó sẽ vi phạm ràng buộc cặp unique key (cart_id, product_id)

---

## Tự kiểm tra

Trả lời bằng lời của bạn **trước khi** xem đáp án trong bài.

**1. Owning side là gì? Trong `@ManyToOne` / `@OneToMany`, phía nào là owning side?**
Owning side ý muốn cho ta biết Entity nào chịu trách nhiệm quản lý và cập nhật mối quan hệ trong DB. Thường nằm ở bảng
lưu trữ khóa ngoại hoặc bảng trung gian.
@ManyToOne thường là bảng nắm giữ khóa ngoại nên sẽ là owning side

**2. `mappedBy` dùng để làm gì? Quên nó thì sao?**
mappedBy dùng để xác định mối quan hệ được phía nào quản lý. Nếu quên thì khi chạy code Hibernate sẽ tự tạo thêm bảng
trung gian để lưu thông tin liên kết

**3. Vì sao quan hệ hai chiều cần helper method như `addItem`?**
Để tránh việc sử dụng add item thông qua getter, như vậy thì việc add item sẽ vô nghĩa vì nó chỉ cập nhật một chiều.

**4. FetchType mặc định của từng loại quan hệ? Vì sao nên đổi `@ManyToOne` sang LAZY?**
Mặc định Eager? Nếu để mặc định thì sẽ xảy ra trường hợp chạy 1 câu SQL select dữ liệu chính + N câu sql để lấy thông
tin kèm theo(lấy theo khóa ngoại) như vậy sẽ làm chậm chương trình và tốn bộ nhớ để lưu trữ thêm thông tin chưa cần thiết.
Vậy nên đổi sang LAZY để chỉ lấy thêm thông tin khi gọi tới.

**5. `cascade = REMOVE` khác `orphanRemoval = true` thế nào?**
cascade xóa thông tin item khỏi list nhưng không tự xóa trong DB.
orphanRemoval tự động xóa cả trong DB

**6. Vì sao không đặt cascade trên `@ManyToOne`?**
Vì xóa 1 item có thể xóa cả cha, làm ảnh hưởng đến các item còn lại

**7. Vì sao thường tránh `@ManyToMany`?**
Khó quản lý, load data dễ xảy ra loop vô hạn hoặc loop không cần thiết

**8. Vì sao `OrderItem` lưu `productName` và `unitPrice` thay vì đọc từ `Product`?**
Vì tên và giá của sản phẩm ở thời điểm mua và tương lai có thể khác nhau. Nên cần lưu lại bản chụp để sau này cần kiểm
tra lại order không bị sai lệch

**9. Vì sao xóa `Category.products`?**
Vì Category và Product là quan hệ một chiều

**10. Vì sao `addItem` trong `CartService` không cần gọi `save`?**
Vì ở Cart đã khai báo cascade = ALL(đã bao gồm insert, update). Nên khi chạy addItem thì Hibernate tự hiểu và tự động
lưu thông tin thay chúng ta

---

## Còn thắc mắc

-
