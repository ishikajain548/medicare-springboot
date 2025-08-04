### 📦 Database Schema (MySQL)

SQL schema based on `medicare_db` Database:

```sql
CREATE TABLE users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    email VARCHAR(255),
    enabled BIT(1) NOT NULL,
    name VARCHAR(255),
    password VARCHAR(255),
    phone VARCHAR(255),
    role VARCHAR(255),
    dashboard_alert VARCHAR(255)
);

CREATE TABLE category (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    image VARCHAR(255),
    name VARCHAR(255)
);

CREATE TABLE product (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    brand VARCHAR(255),
    description VARCHAR(255),
    dosage VARCHAR(255),
    expiry_date DATE,
    image VARCHAR(255),
    name VARCHAR(255),
    prescription_required BIT(1) NOT NULL,
    price DOUBLE NOT NULL,
    rating INT NOT NULL,
    category_id BIGINT,
    quantity INT NOT NULL,
    FOREIGN KEY (category_id) REFERENCES category(id)
);

CREATE TABLE cart_item (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    quantity INT NOT NULL,
    product_id BIGINT,
    user_id BIGINT,
    FOREIGN KEY (product_id) REFERENCES product(id),
    FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE orders (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_date DATETIME(6),
    total_amount DOUBLE NOT NULL,
    user_id BIGINT,
    address VARCHAR(255),
    full_name VARCHAR(255),
    phone VARCHAR(255),
    status VARCHAR(255),
    FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE order_item (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    price DOUBLE NOT NULL,
    quantity INT NOT NULL,
    order_id BIGINT,
    product_id BIGINT,
    FOREIGN KEY (order_id) REFERENCES orders(id),
    FOREIGN KEY (product_id) REFERENCES product(id)
);

CREATE TABLE contact_message (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    email VARCHAR(255),
    is_read BIT(1) NOT NULL,
    message VARCHAR(1000),
    name VARCHAR(255),
    subject VARCHAR(255),
    timestamp DATETIME(6)
);

CREATE TABLE prescription_upload (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    file_path VARCHAR(255),
    status VARCHAR(255),
    uploaded_at DATETIME(6),
    product_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    address VARCHAR(255),
    full_name VARCHAR(255),
    phone VARCHAR(255),
    FOREIGN KEY (product_id) REFERENCES product(id),
    FOREIGN KEY (user_id) REFERENCES users(id)
);
```
