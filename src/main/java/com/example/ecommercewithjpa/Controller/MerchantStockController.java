package com.example.ecommercewithjpa.Controller;

import com.example.ecommercewithjpa.Api.ApiResponse;
import com.example.ecommercewithjpa.Model.MerchantStock;
import com.example.ecommercewithjpa.Service.MerchantStockService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/merchant-stock")
public class MerchantStockController {

    private final MerchantStockService merchantStockService;

    @GetMapping("/get/all")
    public ResponseEntity<?> getMerchantStocks(){
        return ResponseEntity.status(HttpStatus.OK.value()).body(merchantStockService.getAllMerchantStocks());
    }

    @PostMapping("/add")
    public ResponseEntity<?> addMerchantStock(@RequestBody @Valid MerchantStock merchantStock, Errors errors){
        if(errors.hasErrors()){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST.value()).body(errors.getFieldError().getDefaultMessage());
        }
        String result = merchantStockService.addMerchantStock(merchantStock);
        if (result.equals("Product_Not_Found")){
            return ResponseEntity.status(HttpStatus.NOT_FOUND.value()).body(new ApiResponse("Product was not found"));
        }
        if (result.equals("Merchant_Not_Found")){
            return ResponseEntity.status(HttpStatus.NOT_FOUND.value()).body(new ApiResponse("Merchant was not found"));
        }
        return ResponseEntity.status(HttpStatus.CREATED.value()).body(new ApiResponse("Merchant Stock was added successfully"));
    }


    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> deleteMerchantStock(@PathVariable Integer id){
        if (merchantStockService.deleteMerchantStock(id)){
            return ResponseEntity.status(HttpStatus.OK.value()).body(new ApiResponse("Merchant Stock was deleted successfully"));
        }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST.value()).body(new ApiResponse("Merchant Stock was not found"));
    }

    @PutMapping("/update")
    public ResponseEntity<?> updateMerchantStock(@RequestBody @Valid MerchantStock merchantStock, Errors errors){
        if(errors.hasErrors()){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST.value()).body(errors.getFieldError().getDefaultMessage());
        }
        String result = merchantStockService.updateMerchantStock(merchantStock);
        if (result.equals("Product_Not_Found")){
            return ResponseEntity.status(HttpStatus.NOT_FOUND.value()).body(new ApiResponse("Product was not found"));
        }
        if (result.equals("Merchant_Not_Found")){
            return ResponseEntity.status(HttpStatus.NOT_FOUND.value()).body(new ApiResponse("Merchant was not found"));
        }
        if (result.equals("Merchant_Stock_Not_Found")){
            return ResponseEntity.status(HttpStatus.NOT_FOUND.value()).body(new ApiResponse("Merchant Stock was not found"));
        }
        return ResponseEntity.status(HttpStatus.OK.value()).body(new ApiResponse("Merchant Stock was updated successfully"));
    }

    @PutMapping("/add-stock/{merchantId}/{productId}/{amount}")
    public ResponseEntity<?> addMoreStock(@PathVariable Integer merchantId, @PathVariable Integer productId, @PathVariable Integer amount){
        String result = merchantStockService.addMoreStock(merchantId, productId, amount);
        if (result.equals("Product_Not_Found")){
            return ResponseEntity.status(HttpStatus.NOT_FOUND.value()).body(new ApiResponse("Product was not found"));
        }
        if (result.equals("Merchant_Not_Found")){
            return ResponseEntity.status(HttpStatus.NOT_FOUND.value()).body(new ApiResponse("Merchant was not found"));
        }
        if (result.equals("Merchant_Stock_Not_Found")){
            return ResponseEntity.status(HttpStatus.NOT_FOUND.value()).body(new ApiResponse("Merchant Stock for that product was not found under that merchant"));
        }
        return ResponseEntity.status(HttpStatus.OK.value()).body(new ApiResponse("Merchant Stock was updated successfully"));
    }

    @PutMapping("/buy-product/{merchantId}/{productId}/{userId}/{password}")
    public ResponseEntity<?> buyProduct(@PathVariable Integer merchantId, @PathVariable Integer productId, @PathVariable Integer userId, @PathVariable String password){
        String result = merchantStockService.buyProduct(merchantId, productId, userId,password);
        if (result.equals("Product_Not_Found")){
            return ResponseEntity.status(HttpStatus.NOT_FOUND.value()).body(new ApiResponse("Product was not found"));
        }
        if (result.equals("Merchant_Not_Found")){
            return ResponseEntity.status(HttpStatus.NOT_FOUND.value()).body(new ApiResponse("Merchant was not found"));
        }
        if (result.equals("Merchant_Stock_Not_Found")){
            return ResponseEntity.status(HttpStatus.NOT_FOUND.value()).body(new ApiResponse("Merchant Stock for that product was not found under that merchant"));
        }
        if (result.equals("User_Not_Found_OR_Wrong_Password")){
            return ResponseEntity.status(HttpStatus.NOT_FOUND.value()).body(new ApiResponse("User was not found or wrong password"));
        }
        if (result.equals("User_Not_Verified")){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST.value()).body(new ApiResponse("User is not verified, check your email inbox"));
        }
        if (result.equals("Stock_Not_Enough")){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST.value()).body(new ApiResponse("Stock is not enough"));
        }
        if (result.equals("Not_Enough_Balance")){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST.value()).body(new ApiResponse("inefficient User balance"));
        }
        if (result.equals("Invalid_Addresses")){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST.value()).body(new ApiResponse("Invalid buyer or seller address"));
        }
        return ResponseEntity.status(HttpStatus.OK.value()).body(new ApiResponse(result));
    }

    @GetMapping("/search/{query}")
    public ResponseEntity<?> smartSearch(@PathVariable String query){
        if (query.isEmpty()){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST.value()).body(new ApiResponse("Query cannot be empty"));
        }
        return ResponseEntity.status(HttpStatus.OK.value()).body(merchantStockService.smartSearch(query));
    }

    @PutMapping("/redeem/{userId}/{password}/{giftCardId}")
    public ResponseEntity<?> redeemGiftCard(@PathVariable Integer userId, @PathVariable String password, @PathVariable Integer giftCardId){
        String result = merchantStockService.redeemGiftCard(userId, password, giftCardId);
        if (result.equals("User_Not_Found_OR_Wrong_Password")){
            return ResponseEntity.status(HttpStatus.NOT_FOUND.value()).body(new ApiResponse("User was not found or wrong password"));
        }
        if (result.equals("User_Not_Verified")){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST.value()).body(new ApiResponse("User is not verified, check your email inbox"));
        }
        if (result.equals("Gift_Card_Not_Found")){
            return ResponseEntity.status(HttpStatus.NOT_FOUND.value()).body(new ApiResponse("Gift Card was not found"));
        }
        return ResponseEntity.status(HttpStatus.OK.value()).body(new ApiResponse("Gift Card was redeemed successfully"));
    }

    @GetMapping("/notfiy-users/{productId}")
    public ResponseEntity<?> notifyUsers(@PathVariable Integer productId){
        String result = merchantStockService.notifyUsers(productId);
        if (result.equals("Product_Not_Found")){
            return ResponseEntity.status(HttpStatus.NOT_FOUND.value()).body(new ApiResponse("Product was not found"));
        }
        if (result.equals("Merchant_Stock_Not_Found")){
            return ResponseEntity.status(HttpStatus.NOT_FOUND.value()).body(new ApiResponse("Merchant Stock for that product was not found"));
        }
        if (result.equals("No_Users_To_Notify")){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST.value()).body(new ApiResponse("No users subscribed to that product to notify"));
        }
        return ResponseEntity.status(HttpStatus.OK.value()).body(new ApiResponse("Notifications was sent successfully"));
    }

    @PutMapping("/notify-me/{userId}/{password}/{productId}")
    public ResponseEntity<?> notifyMe(@PathVariable Integer userId,@PathVariable String password, @PathVariable Integer productId){
        String result = merchantStockService.notifyMe(userId, password, productId);
        if (result.equals("User_Not_Found_OR_Wrong_Password")){
            return ResponseEntity.status(HttpStatus.NOT_FOUND.value()).body(new ApiResponse("User was not found or wrong password"));
        }
        if (result.equals("Product_Not_Found")){
            return ResponseEntity.status(HttpStatus.NOT_FOUND.value()).body(new ApiResponse("Product was not found"));
        }
        if (result.equals("User_Not_Verified")){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST.value()).body(new ApiResponse("User is not verified, check your email inbox"));
        }
        if (result.equals("Already_Notified")){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST.value()).body(new ApiResponse("User is already added to the list of users to notify"));
        }
        return ResponseEntity.status(HttpStatus.OK.value()).body(new ApiResponse("User is added to the notify list successfully"));
    }


}

