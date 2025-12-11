package com.example.springBootProj.controller;


import com.example.springBootProj.model.Products;
import com.example.springBootProj.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:5173")  // CrossOrigin is used to run frontend and backend(server) simultaniously on different ports
public class ProductController {
    @Autowired
    ProductService service;

    @RequestMapping("/")
    public String greeting(){
        return "Hello World";
    }

    @GetMapping("/products")
    public ResponseEntity<List<Products>> getAllProducts(){
        return new ResponseEntity<>(service.getAllProducts(), HttpStatus.OK);
    }

    @GetMapping("products/{id}")
    public ResponseEntity<Products> getProduct(@PathVariable int id){    //ResponseEntity is used when you want more control over what your API sends back — not just the data, but also the HTTP status code.
                                                                         // 👉 Without ResponseEntity, Spring would always return 200 OK, even if the product doesn't exist.
                                                                        // 👉 With ResponseEntity, you can return:
        Products product = service.getProductById(id);
        if(product != null){
            return new ResponseEntity<>(product, HttpStatus.OK);
        }else{
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }

    }
    @PostMapping("products")
    public ResponseEntity<?> updateProduct(@RequestPart Products product,
                                           @RequestPart MultipartFile imageFile) {
        try {
            Products product1 = service.addProduct(product, imageFile);
            return new ResponseEntity<>(product1, HttpStatus.CREATED);
        } catch (Exception e) {
                return new  ResponseEntity<>(e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/products/{productId}/image")
    public ResponseEntity<byte[]> getImageByProductId(@PathVariable int productId){
        Products product = service.getProductById(productId);
        byte[] imageFile=product.getImageData();

        return ResponseEntity.ok().body(imageFile);
}
//@CrossOrigin("http://localhost:5173")
@PutMapping("/products/{id}")
public ResponseEntity<String> updateProduct(@PathVariable int id, @RequestPart Products product,
                                            @RequestPart MultipartFile imageFile)  {
    Products product1 = null;
     try {
          product1 = service.updateProduct(id, product, imageFile);
     }catch (IOException e){
         return new ResponseEntity<>("Failed to Update",HttpStatus.BAD_REQUEST);

     }
      if (product1 != null){
          return new ResponseEntity<>("Updated Successfully", HttpStatus.OK);
      }else{
          return new ResponseEntity<>("Failed to Update",HttpStatus.NOT_FOUND);
      }
}
    @DeleteMapping("products/{id}")
    public ResponseEntity<String> deleteProduct(@PathVariable int id) {
        Products product = service.getProductById(id);
        if (product != null) {
           service.deleteProduct(id);
           return new ResponseEntity<>("Deleted Successfully", HttpStatus.OK);
        } else {
            return new ResponseEntity<>("Failed to Delete Product", HttpStatus.NOT_FOUND);
        }
    }

    @GetMapping("products/search")
    public ResponseEntity<List<Products>> searchProducts(@RequestParam String keyword){
        System.out.println("Searching with "+ keyword);
        List<Products> products=service.searchProduct(keyword);
        return new ResponseEntity<>(products, HttpStatus.OK);
    }

}
