#  Medicare Spring Boot Project

Medicare is a professional full-stack web application built using **Spring Boot**, **Thymeleaf**, and **MySQL**, inspired by real-world online pharmacies. It supports two roles: **User**, **Admin**, and supports core e-commerce features such as product browsing, cart, checkout, prescription upload, and order management.

---

##  Features

###  Authentication & Authorization

* Role-based registration and login using Spring Security.
* User types: `User` and `Admin`
* Secure password storage and login session management.

###  Admin Panel

* **Dashboard with Metrics**: Total Users, Orders, Products, Pending Prescriptions.

* **Product Management**:
  * Add, view, update, delete products.
  * Upload product images with unique file names.
  * Manage inventory (stock update when order placed).

* **Category Management**:
  * Add, view, update, delete categories.
  * Upload category images with unique file names.

* **User Management**:
  * View all registered users.
  * Deactivate/Delete users.
  
* **Prescription Management**:
  * View all uploaded prescriptions.
  * Approve or reject prescriptions.

* **Contact Messages**:

  * View messages submitted via Contact Us form.
  * Mark as read or delete.

* **Order Management**:
  * View all the orders placed for stock management purpose.

###  User Panel

* **Product Browsing**:

  * Search products by keyword.
  * View category-wise product listing.
  * Swiper slider to showcase products and categories.

* **Cart System**:
  * Add/Remove items.
  * Quantity increase/decrease functionality.
  * Show the stock details.

* **Checkout & Orders**:
  * Single order process for all items in the cart.
  * Handles prescription and non-prescription products in one order.
  * If the user orders medicines with precription, he/she cannot order without uploading prescription and prescription being    approved by pharmicist.
  * My Orders page with downloadable PDF invoices.

* **Prescription Upload**:
  * Upload one file but link it with multiple products.
  * Each upload includes status: `Pending`, `Approved`, `Rejected`.

* **Profile Management**:
  * Edit personal information (name, email, phone, etc).

### Contact Us Page

* Publicly available form to submit name, email, subject, and message.
* Messages visible to admin with management options.

---

##  Tech Stack

| Layer           | Technology                            |
| --------------- | ------------------------------------- |
| Frontend        | Thymeleaf, Bootstrap 5, HTML5, CSS3   |
| Backend         | Spring Boot (MVC, Security, Data JPA) |
| Database        | MySQL                                 |
| ORM             | Hibernate (JPA)                       |
| Template Engine | Thymeleaf                             |
| Build Tool      | Maven                                 |

---

##  Database Schema

* The SQL schema file is available in this repository as [`schema.sql`](./schema.sql).
* Key tables include:

  * `users`
  * `products`
  * `orders`
  * `order_items`
  * `prescription_upload`
  * `contact_messages`
  * `cart_items`

---

##  Installation & Run Locally

### Prerequisites:

* Java 17+
* MySQL Server
* Maven

### Steps:

1. Clone the repository:

   ```bash
   git clone https://github.com/ishikajain548/medicare-springboot.git
   ```
2. Create a MySQL database named `medicare_db` and run the [`schema.sql`](./schema.sql).
3. Update database credentials in `application.properties`:

   ```properties
   
spring.application.name=Medicare

spring.datasource.url=jdbc:mysql://localhost:3306/medicare_db
spring.datasource.username=your_username
spring.datasource.password=your_password

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQL8Dialect

spring.thymeleaf.cache=false
server.port=7171

upload.images.path=uploads/images
upload.prescriptions.path=uploads/prescriptions

spring.servlet.multipart.max-file-size=5MB
spring.servlet.multipart.max-request-size=5MB
   ```
4. Run the project using your IDE or terminal:

   ```bash
   mvn spring-boot:run
   ```

---

##  Screenshots

## Work Flow--

1. Home Page

Clean and beautiful landing home page of website.

![Home Page](screenshots/Home-Page.png)

2. Register/Login Page

User will register using Register Page if he is visiting the website first time. After Registering , they will login using Username and Password.

![Register](screenshots/register.png)
![Login](screenshots/login.png)

3. Product Browsing

All available products displayed with price and description. User can search through product name and view its details. After viewing they can add the product to cart.

![Products](screenshots/products.png)
![Product-details](screenshots/product-details.png)

4. Cart Page

User's selected items with quantity controls, total price, and checkout button.

![Cart](screenshots/cart.png)

5. Checkout & Orders 

* Single order process for all items in the cart.
* Handles prescription and non-prescription products in one order.

![Checkout Page](screenshots/checkout.png)

6. Prescription Upload (if required)

For prescription-required products, user must upload before checkout.

![Prescription-Upload](screenshots/prescription-upload.png)
 
Order will be placed after prescription is approved by admin/pharmicist.

![Prescription-Pending](screenshots/prescription-pending.png)

7. My orders view and Invoice download

After the prescription is approved , user can view the orders and download the invoice. They will get the message on their dashboard after receiving approval.

![User Dashboard](screenshots/user-dashboard.png)
![My Orders](screenshots/my-orders.png)
![Invoice PDF](screenshots/order-invoice.png)

8. Thank You Page

If the order doesn't requires prescription. It will be redirected to thank you page.

![thank-you](screenshots/thankyou.png)

## User Dashboard

* User can view his previous orders.

![MyOrder](screenshots/user-order.png)

* He can see his uploaded Prescription. 

![UserPrescription](screenshots/user-prescription.png)

* User can view and edit personal information.

![UserProfile](screenshots/user-profile.png)

## Admin Dashboard

* Total Users, Orders, Products, Pending Prescriptions.

![Admin-Dashboard](screenshots/admin-dashbaord.png)

* View all uploaded prescriptions.
* Approve or reject prescriptions.

![Admin-Prescription](screenshots/admin-prescription.png)

* Admin will manage users.

![Admin-Manage-User](screenshots/admin-users.png)

* Product & Category Management-

* Add, view, update, delete products and categories.
* Upload images with unique file names.

![Admin-Product](screenshots/admin-products.png)
![Admin-Product-add](screenshots/admin-products-add.png)
![Admin-product-edit](screenshots/admin-product-edit.png)
![Admin-Category](screenshots/admin-categories.png)
![Admin-Category-edit](screenshots/admin-edit-category.png)


* View and Manage Orders

![Admin-orders](screenshots/admin-orders.png)

* View Contact Messages

![Admin-contact](screenshots/admin-messages.png)

# Contact Form

Any person can fill the contact form regarding any queries related to the website. It will be read by the admin.

![Contact-form](screenshots/contact-form.png)

## License

This project is for educational purpose.

---
## Credits

This project is inspired by real-life online pharmacies like (NetMeds, 1Mg, PharmEasy ). I have tried to incorporate important features of these websites.

## Author

Ishika Jain
MCA Student | Spring Boot Developer


