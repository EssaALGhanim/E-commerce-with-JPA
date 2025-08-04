package com.example.ecommercewithjpa.Controller;


import com.example.ecommercewithjpa.Api.ApiResponse;
import com.example.ecommercewithjpa.Model.User;
import com.example.ecommercewithjpa.Service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/user")
public class UserController {

    private final UserService userService;

    @GetMapping("/get/all")
    public ResponseEntity<?> getUsers(){
        return ResponseEntity.status(HttpStatus.OK.value()).body(userService.getAllUsers());
    }

    @PostMapping("/add")
    public ResponseEntity<?> addUser(@RequestBody @Valid User user, Errors errors){
        if(errors.hasErrors()){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST.value()).body(errors.getFieldError().getDefaultMessage());
        }
        if (user.getIs_verified()){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST.value()).body(new ApiResponse(("User cannot be verified when registering")));
        }
        if (user.getIs_subscribed()){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST.value()).body(new ApiResponse(("User cannot be subscribed when registering")));
        }

        if (!userService.addUser(user)){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST.value()).body(new ApiResponse(("invalid address")));
        }
        return ResponseEntity.status(HttpStatus.CREATED.value()).body(new ApiResponse("User was added successfully"));
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable Integer id){
        if (userService.deleteUser(id)){
            return ResponseEntity.status(HttpStatus.OK.value()).body(new ApiResponse("User was deleted successfully"));
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND.value()).body(new ApiResponse("User was not found"));
    }

    @PutMapping("/update")
    public ResponseEntity<?> updateUser(@RequestBody @Valid User user, Errors errors){
        if(errors.hasErrors()){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST.value()).body(errors.getFieldError().getDefaultMessage());
        }
        String result = userService.updateUser(user);
        if (result.equals("User_Not_Found")){
            return ResponseEntity.status(HttpStatus.NOT_FOUND.value()).body(new ApiResponse("User was not found"));
        }
        if (result.equals("Cannot_Update_Verified")){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST.value()).body(new ApiResponse("Cannot update the user's verified status"));
        }
        if (result.equals("Cannot_Update_Subscribed")){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST.value()).body(new ApiResponse("Cannot update the user's subscribed status"));
        }
        if (result.equals("Cannot_Update_Balance")){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST.value()).body(new ApiResponse("Cannot update the user's balance"));
        }
        if (result.equals("Cannot_Update_OtpTries")){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST.value()).body(new ApiResponse("Cannot update the user's OTP tries"));
        }
        if (result.equals("Cannot_Update_OTPs")){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST.value()).body(new ApiResponse("Cannot update the user's OTPs"));
        }
        if (result.equals("Invalid_Location")){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST.value()).body(new ApiResponse("Invalid address"));
        }
        return ResponseEntity.status(HttpStatus.OK.value()).body(new ApiResponse("User was updated successfully"));
    }

    @PutMapping("/verify/{id}/{password}/{OTP}")
    public ResponseEntity<?> verifyUser(@PathVariable Integer id, @PathVariable String password, @PathVariable Integer OTP){
        String result = userService.verifyUser(id,password,OTP);
        if (result.equals("User_Not_Found_OR_Wrong_Password")){
            return ResponseEntity.status(HttpStatus.NOT_FOUND.value()).body(new ApiResponse("Wrong User ID OR Wrong password"));
        }
        if (result.equals("Wrong_OTP")){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST.value()).body(new ApiResponse("Wrong OTP"));
        }
        if (result.equals("Already_Verified")){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST.value()).body(new ApiResponse("User is already verified"));
        }
        if (result.equals("OTP_Limit")){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST.value()).body(new ApiResponse("OTP limit reached, please request a new OTP"));
        }
        return ResponseEntity.status(HttpStatus.OK.value()).body(new ApiResponse("User was verified successfully"));
    }

    @GetMapping("/request-otp/{id}/{password}")
    public ResponseEntity<?> requestOTP(@PathVariable Integer id, @PathVariable String password){
        String result = userService.requestOTP(id,password);
        if (result.equals("User_Not_Found_OR_Wrong_Password")){
            return ResponseEntity.status(HttpStatus.NOT_FOUND.value()).body(new ApiResponse("Wrong User ID OR Wrong password"));
        }
        if (result.equals("Already_Verified")){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST.value()).body(new ApiResponse("User is already verified"));
        }
        if (result.equals("OTP_Limit")){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST.value()).body(new ApiResponse("OTP limit reached, please try again later"));
        }
        return ResponseEntity.status(HttpStatus.OK.value()).body(new ApiResponse("OTP was requested successfully"));
    }

    @PutMapping("/update/add-balance-by-creditcard/{id}/{password}/{amount}")
    public ResponseEntity<?> addBalanceCreditCard(@PathVariable Integer id, @PathVariable String password ,@PathVariable double amount){
        String result = userService.addBalanceCreditCard(id,password,amount);
        if (result.equals("User_Not_Found_OR_Wrong_Password")){
            return ResponseEntity.status(HttpStatus.NOT_FOUND.value()).body(new ApiResponse("Wrong User ID OR Wrong password"));
        }
        if (result.equals("User_Not_Verified")){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST.value()).body(new ApiResponse("User is not verified"));
        }
        if (result.equals("Invalid_Amount")){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST.value()).body(new ApiResponse("Invalid amount, the amount must be positive"));
        }
        return ResponseEntity.status(HttpStatus.OK.value()).body(new ApiResponse("Balance was added successfully"));
    }
    @PutMapping("/subscribe/{id}/{password}")
    public ResponseEntity<?> subscribe(@PathVariable Integer id, @PathVariable String password){
        String result = userService.subscribe(id,password);
        if (result.equals("User_Not_Found_OR_Wrong_Password")){
            return ResponseEntity.status(HttpStatus.NOT_FOUND.value()).body(new ApiResponse("Wrong User ID OR Wrong password"));
        }
        if (result.equals("Not_Verified")){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST.value()).body(new ApiResponse("User is not verified"));
        }
        if (result.equals("Already_Subscribed")){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST.value()).body(new ApiResponse("User is already Subscribed"));
        }
        if (result.equals("Insufficient_Balance")){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST.value()).body(new ApiResponse("Insufficient Balance, Subscription is 60 SAR"));
        }
        return ResponseEntity.status(HttpStatus.OK.value()).body(new ApiResponse("Subscribed successfully"));
    }
}
