package com.medicare.controller;
import com.medicare.repository.UserRepository;
import com.medicare.service.*;
import jakarta.servlet.http.HttpSession;

import com.medicare.repository.ProductRepository;
import com.medicare.entity.Order;
import com.medicare.entity.PrescriptionUpload;
import com.medicare.entity.Product;
import com.medicare.entity.User;
import com.medicare.repository.*;

import java.io.ByteArrayInputStream;
import java.nio.file.Paths;
import java.security.Principal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

   @Autowired private ContactMessageRepository contactMessageRepository;

  @Autowired  private CartService cartService;

@Autowired private UserService userService;
    @Autowired private UserRepository userRepo;
    @Autowired private ProductRepository productRepo;
    @Autowired private OrderRepository orderRepo;
  @Autowired private 	CartItemRepository cartItemRepository;
    @Autowired private OrderService orderService;
    @Autowired private InvoiceService invoiceService;
    @Autowired private ProductService productService;
    
	@Autowired private CategoryRepository categoryRepository;
	@Autowired private PrescriptionUploadRepository prescriptionUploadRepository;
  
	@Autowired private PrescriptionUploadService prescriptionUploadService;

	@Autowired private ContactMessageService contactMessageService;
   
	
    @GetMapping("/admin/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("totalUsers", userRepo.count());
        model.addAttribute("totalProducts", productRepo.count());
        model.addAttribute("totalOrders", orderRepo.count());
        model.addAttribute("totalCategories",categoryRepository.count());
        model.addAttribute("contactCount", contactMessageRepository.count());
        return "admin/dashboard";
    }
  
    @GetMapping("/admin/orders")
    public String viewAllOrders(Model model) {
        model.addAttribute("orders", orderService.getAllOrders());
        return "admin/view_orders";
    }

    @GetMapping("/admin/orders/{id}")
    public String viewOrderDetails(@PathVariable Long id, Model model) {
        model.addAttribute("order", orderService.getOrderById(id));
        return "admin/order_details";
    }
 
    @GetMapping("/admin/orders/{orderId}/invoice")
    public ResponseEntity<byte[]> downloadInvoice(@PathVariable Long orderId) {
        Order order = orderService.getOrderById(orderId); // make sure this fetches order + items
        ByteArrayInputStream bis = invoiceService.generateInvoice(order);

        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Disposition", "inline; filename=invoice_" + orderId + ".pdf");

        return ResponseEntity
                .ok()
                .headers(headers)
                .contentType(MediaType.APPLICATION_PDF)
                .body(bis.readAllBytes()); }
 
    @GetMapping("/admin/products")
    public String viewProducts(@RequestParam(defaultValue = "0") int page,
                               Model model) {

        int pageSize = 10; // number of products per page
        Page<Product> productPage = productService.getAllProducts(page, pageSize);

        model.addAttribute("products", productPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", productPage.getTotalPages());
        return "admin/products";
    }

 // Show Edit Form
 	  @GetMapping("/admin/products/edit/{id}")
 	  public String showEditForm(@PathVariable Long id, Model model) {
 	      Product product = productService.getProductById(id);
 	      model.addAttribute("product", product);
 	      model.addAttribute("categories", categoryRepository.findAll());
 	      return "admin/edit_product";
 	  }



 	  // Delete Product
 	  @GetMapping("/admin/products/delete/{id}")
 	  public String deleteProduct(@PathVariable Long id) {
 	      productService.deleteProductById(id);
 	      return "redirect:/admin/products";
 	  }

 	 @GetMapping("/admin/products/add")
 	public String showAddProductForm(Model model) {
 	    model.addAttribute("product", new Product());
 	    model.addAttribute("categories", categoryRepository.findAll()); // assuming you have category dropdown
 	    return "admin/add_product";
 	}

 	@GetMapping("/admin/prescriptions/pending")
 	@PreAuthorize("hasAuthority('ADMIN')")
 	public String showPendingPrescriptions(Model model) {
 	    List<PrescriptionUpload> pendingPrescriptions = prescriptionUploadRepository.findByStatus("Pending");
 	    model.addAttribute("pendingPrescriptions", pendingPrescriptions);
 	  
 	   for (PrescriptionUpload p : pendingPrescriptions) {
 	        String path = p.getFilePath(); // full path
 	        String fileName = Paths.get(path).getFileName().toString();
 	        p.setFilePath("/uploads/prescriptions/" + fileName); // update path for UI
 	    }

 	    
 	    return "admin/view_prescription"; // This view will show pending only
 	}

 	
 	@GetMapping("/view_prescription")
 	@PreAuthorize("isAuthenticated()")
 	public String viewUserPrescriptions(Model model, Principal principal) {
 	    String email = principal.getName();
 	    User user = userRepo.findByEmail(email).orElseThrow();

 	    List<PrescriptionUpload> prescriptions = prescriptionUploadRepository.findByUser(user);
 	    model.addAttribute("prescriptions", prescriptions);

 	    return "view_prescription"; // This is for logged-in user
 	}


 	@PostMapping("/admin/prescriptions/{id}/approve")
 	public String approvePrescription(@PathVariable Long id) {

 		PrescriptionUpload prescription = prescriptionUploadService.findById(id);
 	    User user = prescription.getUser();

 	   prescriptionUploadService.approvePrescriptionAndCreateOrder(id);
 	
 	    user.setDashboardAlert("Your prescription has been approved and your order has been placed!");
 	    userService.save(user);

 		
 	    return "redirect:/admin/prescriptions/pending";
 	}

 	@PostMapping("/admin/prescriptions/{id}/reject")
 	public String rejectPrescription(@PathVariable Long id) {
 	  
 	    PrescriptionUpload prescription = prescriptionUploadService.findById(id);
 	    User user = prescription.getUser();

 	  	prescriptionUploadService.updateStatus(id, "Rejected");

 	   user.setDashboardAlert("Your prescription has been rejected.");
 	    userService.save(user);
 	    
 	    cartService.removeByUserAndProduct(user, prescription.getProduct());

 	  	
 	    return "redirect:/admin/prescriptions/pending"; 
 	}







}