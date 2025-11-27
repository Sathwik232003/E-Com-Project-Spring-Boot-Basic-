package com.spring.ecom.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.spring.ecom.model.Product;
import com.spring.ecom.service.ProductService;

@RestController
@CrossOrigin
@RequestMapping("/ecom")
public class ProductController {
	
	@Autowired
	private ProductService service;

	
	@GetMapping("/products")
	public List<Product> getProducts(){
		return service.getProducts();
	}
	
	@GetMapping("/products/{id}")
	public Product getProduct(@PathVariable int id) {
		return service.getProductById(id);
	}
	
	@PostMapping("/products")
	public ResponseEntity<?> addProduct(
			@RequestPart("product") Product prod,
            @RequestPart("imageFile") MultipartFile imageFile) {
		try {
			Product product = service.addproduct(prod,imageFile);
			return new ResponseEntity<>(product,HttpStatus.CREATED);
		}catch(Exception e) {
			return new ResponseEntity<>(e.getMessage(),HttpStatus.INTERNAL_SERVER_ERROR);
		}
		
	}

	@GetMapping("/products/{id}/image")
	public ResponseEntity<byte[]> getImageById(@PathVariable int id){
		Product product = service.getProductById(id);
		byte[] imageFile = product.getImageData();
		return ResponseEntity.ok().contentType(MediaType.valueOf(product.getImageType())).body(imageFile);
	}
	
	
	@PutMapping("/products/{id}")
	public ResponseEntity<String> updateProduct(@PathVariable int id,@RequestPart("product") Product prod,
            @RequestPart("imageFile") MultipartFile imageFile) {
		Product product = null;
		try {
			product = service.updateProduct(id,prod,imageFile);
		}catch(Exception e) {
			return new ResponseEntity<>("Failed to Update",HttpStatus.BAD_REQUEST);
		}
				
		if(product!=null)
			return new ResponseEntity<>("Updated Successfull.!",HttpStatus.OK);
		
		return new ResponseEntity<>("Failed to Update",HttpStatus.BAD_REQUEST);
	}
	
	@DeleteMapping("/product/{id}")
	public ResponseEntity<String> deleteProduct(@PathVariable int id){
		Product product = service.getProductById(id);
		if(product!=null) {
			service.deleteProduct(id);
			return new ResponseEntity<>("Deleted",HttpStatus.OK);
		}
		return new ResponseEntity<>("Product not found",HttpStatus.BAD_REQUEST);
	}
	
	@GetMapping("/products/search")
	public ResponseEntity<List<Product>> searchProducts(@RequestParam String keyword){
		List<Product> products = service.searchProducts(keyword);
		return new ResponseEntity<>(products,HttpStatus.OK);
	}
	
	
}
