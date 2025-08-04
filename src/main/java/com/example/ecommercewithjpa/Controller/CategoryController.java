package com.example.ecommercewithjpa.Controller;

import com.example.ecommercewithjpa.Api.ApiResponse;
import com.example.ecommercewithjpa.Model.Category;
import com.example.ecommercewithjpa.Service.CategoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/category")
public class CategoryController {

    private final CategoryService categoryService;

    @GetMapping("/get/all")
    public ResponseEntity<?> getCategories(){
        return ResponseEntity.status(HttpStatus.OK.value()).body(categoryService.getAllCategories());
    }
    @PostMapping("/add")
    public ResponseEntity<?> addCategory(@RequestBody @Valid Category category, Errors errors){
        if(errors.hasErrors()){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST.value()).body(errors.getFieldError().getDefaultMessage());
        }
        categoryService.addCategory(category);
        return ResponseEntity.status(HttpStatus.CREATED.value()).body(new ApiResponse("Category was added successfully"));
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> deleteCategory(@PathVariable Integer id){
        if (categoryService.deleteCategory(id)){
            return ResponseEntity.status(HttpStatus.OK.value()).body(new ApiResponse("Category was deleted successfully"));
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND.value()).body(new ApiResponse("Category was not found"));
    }

    @PutMapping("/update")
    public ResponseEntity<?> updateCategory(@RequestBody @Valid Category category, Errors errors){
        if(errors.hasErrors()){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST.value()).body(errors.getFieldError().getDefaultMessage());
        }
        if (categoryService.updateCategory(category)){
            return ResponseEntity.status(HttpStatus.OK.value()).body(new ApiResponse("Category was updated successfully"));
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND.value()).body(new ApiResponse("Category was not found"));
    }
}
