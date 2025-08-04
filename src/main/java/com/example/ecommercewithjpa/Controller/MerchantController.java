package com.example.ecommercewithjpa.Controller;

import com.example.ecommercewithjpa.Api.ApiResponse;
import com.example.ecommercewithjpa.Model.Merchant;
import com.example.ecommercewithjpa.Service.MerchantService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/merchant")
public class MerchantController {

    private final MerchantService merchantService;

    @GetMapping("/get/all")
    public ResponseEntity<?> getMerchants(){
        return ResponseEntity.status(HttpStatus.OK.value()).body(merchantService.getAllMerchants());
    }

    @PostMapping("/add")
    public ResponseEntity<?> addMerchant(@RequestBody @Valid Merchant merchant, Errors errors){
        if(errors.hasErrors()){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST.value()).body(errors.getFieldError().getDefaultMessage());
        }
        merchantService.addMerchant(merchant);
        return ResponseEntity.status(HttpStatus.CREATED.value()).body(new ApiResponse("Merchant was added successfully"));
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> deleteMerchant(@PathVariable Integer id){
        if (merchantService.deleteMerchant(id)){
            return ResponseEntity.status(HttpStatus.OK.value()).body(new ApiResponse("Merchant was deleted successfully"));
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND.value()).body(new ApiResponse("Merchant was not found"));
    }

    @PutMapping("/update")
    public ResponseEntity<?> updateMerchant(@RequestBody @Valid Merchant merchant, Errors errors){
        if(errors.hasErrors()){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST.value()).body(errors.getFieldError().getDefaultMessage());
        }
        if (merchantService.updateMerchant(merchant)){
            return ResponseEntity.status(HttpStatus.OK.value()).body(new ApiResponse("Merchant was updated successfully"));
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND.value()).body(new ApiResponse("Merchant was not found"));
    }



}

