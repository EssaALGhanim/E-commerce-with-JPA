package com.example.ecommercewithjpa.Controller;

import com.example.ecommercewithjpa.Api.ApiResponse;
import com.example.ecommercewithjpa.Model.Product;
import com.example.ecommercewithjpa.Service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/product")
public class ProductController {

    private final ProductService productService;

    @GetMapping("/get/all")
    public ResponseEntity<?> getAllProducts(){
        return ResponseEntity.status(HttpStatus.OK.value()).body(productService.getAllProducts());
    }

    @PostMapping("/add")
    public ResponseEntity<?> addProduct(@RequestBody @Valid Product product, Errors errors){
        if(errors.hasErrors()){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST.value()).body(errors.getFieldError().getDefaultMessage());
        }
        String result = productService.addProduct(product);
        if (result.equals("Invalid_Location")){
            return ResponseEntity.status(HttpStatus.NOT_FOUND.value()).body(new ApiResponse("Invalid address"));
        }
        if (result.equals("Invalid_Category_ID")){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST.value()).body(new ApiResponse("Category was not found"));
        }
        return ResponseEntity.status(HttpStatus.CREATED.value()).body(new ApiResponse("Product was added successfully"));
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> deleteProduct(@PathVariable Integer id){
        if (productService.deleteProduct(id)){
            return ResponseEntity.status(HttpStatus.OK.value()).body(new ApiResponse("Product was deleted successfully"));
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND.value()).body(new ApiResponse("Product was not found"));
    }

    @PutMapping("/update")
    public ResponseEntity<?> updateProduct(@RequestBody @Valid Product product, Errors errors){
        if(errors.hasErrors()){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST.value()).body(errors.getFieldError().getDefaultMessage());
        }
        String result = productService.updateProduct(product);
        if (result.equals("Product_Not_Found")){
            return ResponseEntity.status(HttpStatus.NOT_FOUND.value()).body(new ApiResponse("Product was not found"));
        }
        if (result.equals("Category_Not_Found")){
            return ResponseEntity.status(HttpStatus.NOT_FOUND.value()).body(new ApiResponse("Category was not found"));
        }
        if (result.equals("Invalid_Location")){
            return ResponseEntity.status(HttpStatus.NOT_FOUND.value()).body(new ApiResponse("Invalid address"));
        }
        return ResponseEntity.status(HttpStatus.OK.value()).body(new ApiResponse("Product was updated successfully"));
    }



}
