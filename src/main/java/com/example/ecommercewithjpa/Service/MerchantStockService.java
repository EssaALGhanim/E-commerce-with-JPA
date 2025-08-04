package com.example.ecommercewithjpa.Service;

import com.example.ecommercewithjpa.Model.*;
import com.example.ecommercewithjpa.Repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class MerchantStockService {

    private final MerchantStockRepository merchantStockRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final UserService userService;
    private final CategoryRepository categoryRepository;
    private final MerchantRepository merchantRepository;
    private HashMap<User, Integer> notifyUsers = new HashMap<>();


    public List<MerchantStock> getAllMerchantStocks() {
        return merchantStockRepository.findAll();
    }

    public String addMerchantStock(MerchantStock merchantStock) {
        Product product = productRepository.getById(merchantStock.getProduct_id());
        if (product == null) {
            return "Product_Not_Found";
        }

       Merchant merchant = merchantRepository.getById(merchantStock.getMerchant_id());
        if (merchant == null) {
            return "Merchant_Not_Found";
        }
        merchantStockRepository.save(merchantStock);
        return "Added";
    }

    public String updateMerchantStock(MerchantStock merchantStock) {
        MerchantStock oldMerchantStock = merchantStockRepository.getById(merchantStock.getId());
        if (oldMerchantStock == null) {
            return "Merchant_Stock_Not_Found";
        }
        Product product = productRepository.getById(merchantStock.getProduct_id());
        if (product == null) {
            return "Product_Not_Found";
        }

        Merchant merchant = merchantRepository.getById(merchantStock.getMerchant_id());
        if (merchant == null) {
            return "Merchant_Not_Found";
        }
        oldMerchantStock.setStock(merchantStock.getStock());
        oldMerchantStock.setProduct_id(merchantStock.getProduct_id());
        oldMerchantStock.setMerchant_id(merchantStock.getMerchant_id());
        merchantStockRepository.save(oldMerchantStock);
        return "Updated";
    }

    public Boolean deleteMerchantStock(Integer id) {
        MerchantStock merchantStock = merchantStockRepository.getById(id);
        if (merchantStock == null) {
            return false;
        }
        merchantStockRepository.delete(merchantStock);
        return true;
    }

    public String addMoreStock(Integer merchant_id, Integer product_id, Integer amount) {
        Merchant merchant = merchantRepository.getById(merchant_id);
        if (merchant == null) {
            return "Merchant_Not_Found";
        }
        Product product = productRepository.getById(product_id);
        if (merchant == null) {
            return "Product_Not_Found";
        }

        List<MerchantStock> merchantStocks = merchantStockRepository.findAll();
        for (MerchantStock merchantStock : merchantStocks) {
            if (merchantStock.getMerchant_id() == merchant_id && merchantStock.getProduct_id() == product_id) {
                merchantStock.setStock(merchantStock.getStock() + amount);
                merchantStockRepository.save(merchantStock);
                return "Updated";
            }
        }
        return "Merchant_Stock_Not_Found";
    }


    public String buyProduct(Integer merchantId, Integer productId, Integer userId, String password) {
        // Get gift card category ID
        Integer giftCardCategoryId = 0;
        List<Category> categories = categoryRepository.findAll();
        for (Category category : categories) {
            if (category.getName().equalsIgnoreCase("Gift Card")) {
                giftCardCategoryId = category.getId();
                break;
            }
        }

        // Find merchant
        Merchant seller = merchantRepository.getById(merchantId);
        if (seller == null) {
            return "Merchant_Not_Found";
        }


        // Find product
        Product purchasedProduct = productRepository.getById(productId);
        if (purchasedProduct == null) {
            return "Product_Not_Found";
        }


        // Verify user
        User buyer = userRepository.getById(userId);

        if (buyer == null || !buyer.getPassword().equals(password)) {
            return "User_Not_Found_OR_Wrong_Password";
        }
        if (!buyer.getIs_verified()) {
            return "User_Not_Verified";
        }

        // Check merchant stock
        MerchantStock merchantStock = null;
        List<MerchantStock> merchantStocks = merchantStockRepository.findAll();
        for (MerchantStock ms : merchantStocks) {
            if (ms.getMerchant_id() == merchantId && ms.getProduct_id() == productId) {
                merchantStock = ms;
            }
        }
        if (merchantStock == null) {
            return "Merchant_Stock_Not_Found";
        }

        if (merchantStock.getStock() < 1) {
            notifyMerchant(merchantId, productId);
            return "Stock_Not_Enough";
        }

        if (buyer.getBalance() < purchasedProduct.getPrice()) {
            return "Not_Enough_Balance";
        }

        boolean isGiftCard = (int) purchasedProduct.getCategory_id() == (int) giftCardCategoryId;
        double deliveryFee = 0;

        // Handle purchase
        if (!isGiftCard) {
            deliveryFee = decideDeliveryFee(buyer, purchasedProduct);
            if (deliveryFee < 0) {
                return "Invalid_Addresses";
            }
            buyer.setBalance(buyer.getBalance() - purchasedProduct.getPrice() - deliveryFee);
        } else {
            buyer.setBalance(buyer.getBalance() - purchasedProduct.getPrice());
        }

        // Update stock and balances
        merchantStock.setStock(merchantStock.getStock() - 1);
        seller.setSales_balance(seller.getSales_balance() + purchasedProduct.getPrice());
        purchasedProduct.setNumber_of_purchases(purchasedProduct.getNumber_of_purchases() + 1);


        if (isGiftCard) {
            String message = "invoice:\n" +
                    "Merchant: " + seller.getName() + "\n" +
                    "Product: " + purchasedProduct.getName() + "\n" +
                    "GiftCard ID: " + purchasedProduct.getId() + "\n" +
                    "Value: " + purchasedProduct.getPrice() + " SAR\n";

            userService.sendEmail(buyer.getEmail(), buyer.getUsername(), buyer.getTitle(), message, "Hi " + buyer.getTitle() + ". " + buyer.getUsername() + ",\n\n" +
                    "Here is your invoice: \n" + message +
                    "\n\n Thank you for shopping with us!!" +
                    "\nE-commerce Team");

        } else {
            String message =
                    "Merchant: " + seller.getName() + "\n" +
                            "Product: " + purchasedProduct.getName() + "\n" +
                            "Product ID: " + purchasedProduct.getId() + "\n" +
                            "Price: " + purchasedProduct.getPrice() + " SAR\n" +
                            "Delivery fee: " + deliveryFee + " SAR";

            userService.sendEmail(buyer.getEmail(), buyer.getUsername(), buyer.getTitle(), message, "Hi " + buyer.getTitle() + ". " + buyer.getUsername() + ",\n\n" +
                    "Here is your invoice: \n" + message +
                    "\nDelivery location: https://www.google.com/maps?ll=" + buyer.getUserLocation() +
                    "\n\n Thank you for shopping with us!!" +
                    "\nE-commerce Team");

        }

        // Save all changes
        merchantStockRepository.save(merchantStock);
        merchantRepository.save(seller);
        productRepository.save(purchasedProduct);
        userRepository.save(buyer);
        return "Check your email for more information";
    }

    public Double decideDeliveryFee(User buyer, Product product) {
        double distance = calculateDistance(buyer.getId(), product.getId());
        if (buyer.getIs_subscribed()) {
            return 0.0;
        }
        return Math.floor(distance * 0.1);
    }


    public String redeemGiftCard(Integer userId, String password, Integer giftCardId) {

        List<Category> categories = categoryRepository.findAll();
        Integer giftCardCategory = 0;
        for (Category category : categories) {
            if (category.getName().equalsIgnoreCase("Gift Card")) {
                giftCardCategory = category.getId();
                break;
            }
        }

        if (giftCardCategory == 0) {
            return "Gift_Card_Category_Not_Found";
        }

        User user = userRepository.getById(userId);
        if (user == null || !user.getPassword().equals(password)) {
            return "User_Not_Found_OR_Wrong_Password";
        }

        if (!user.getIs_verified()) {
            return "User_Not_Verified";
        }
        Product giftCard = productRepository.getById(giftCardId);
        if (giftCard == null || (int) giftCard.getCategory_id() != giftCardCategory) {
            return "Gift_Card_Not_Found";
        }
        user.setBalance(user.getBalance() + giftCard.getPrice());
        userRepository.save(user);
        productRepository.delete(giftCard);
        return "Redeemed";
    }

    public Double calculateDistance(Integer buyerId, Integer productId) {

        User buyer = userRepository.getById(buyerId);

        if (buyer == null) {
            return -1.0;
        }


        Product product = productRepository.getById(productId);

        if (product == null) {
            return -2.0;
        }

        String[] buyerLoc = buyer.getUserLocation().split(",");
        double buyerLatitude = Double.parseDouble(buyerLoc[0]);
        double buyerLongitude = Double.parseDouble(buyerLoc[1]);

        String[] productLoc = product.getWarehouse_location().split(",");
        double productLatitude = Double.parseDouble(productLoc[0]);
        double productLongitude = Double.parseDouble(productLoc[1]);

        double latRad = Math.toRadians(productLatitude - buyerLatitude);
        double lonRad = Math.toRadians(productLongitude - buyerLongitude);
        double a = Math.sin(latRad / 2) * Math.sin(latRad / 2) +
                Math.cos(Math.toRadians(productLatitude)) *
                        Math.cos(Math.toRadians(buyerLatitude)) *
                        Math.sin(lonRad / 2) * Math.sin(lonRad / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        double distance = 6371 * c;
        return (double) Math.round(distance * 1000) / 1000;
    }

    public ArrayList<Product> smartSearch(String searchQuery) {
        String[] query = searchQuery.toLowerCase().split(" ");
        return searchRec(new ArrayList<>(), query, query.length);
    }

    public ArrayList<Product> searchRec(ArrayList<Product> results, String[] query, int size) {
        List<Product> allProducts = productRepository.findAll();
        if (size == 0) {
            return results;
        }
        for (int i = 0; i + size <= query.length; i++) {
            StringBuilder searchQuery = new StringBuilder();
            for (int j = i; j < size + i; j++) {
                searchQuery.append(query[j]).append(" ");
            }
            String searchQueryTrimmed = searchQuery.toString().trim();
            for (Product product : allProducts) {
                if (results.contains(product)) {
                    results.remove(product);
                    results.add(product);
                    continue;
                }
                if (product.getName().toLowerCase().contains(searchQueryTrimmed)) {
                    results.add(product);
                }
            }
        }
        return searchRec(results, query, size - 1);
    }


    public String notifyMe(Integer userId, String password, Integer productId) {
        Product product = productRepository.getById(productId);
        if (product == null) {
            return "Product_Not_Found";
        }

        User user = userRepository.getById(userId);
        if (user == null || !user.getPassword().equals(password)) {
            return "User_Not_Found_OR_Wrong_Password";
        }

        if (!user.getIs_verified()) {
            return "User_Not_Verified";
        }

        if (notifyUsers.containsKey(user)) {
            return "Already_Notified";
        }

        notifyUsers.put(user, productId);
        return "Added";

    }

    public String notifyUsers(Integer productId) {
        Product targetProduct = productRepository.getById(productId);
        if (targetProduct == null) {
            return "Product_Not_Found";
        }

        MerchantStock merchantStock = null;
        List<MerchantStock> merchantStocks = merchantStockRepository.findAll();
        for (MerchantStock ms : merchantStocks) {
            if (ms.getProduct_id() == productId) {
                merchantStock = ms;
            }
        }
        if (merchantStock == null) {
            return "Merchant_Stock_Not_Found";
        }

        if (notifyUsers.isEmpty()) {
            return "No_Users_To_Notify";
        }


        ArrayList<User> sendTo = new ArrayList<>();

        for (Map.Entry<User, Integer> entry : notifyUsers.entrySet()) {
            if (entry.getValue().equals(productId)) {
                sendTo.add(entry.getKey());
            }
        }

        for (User user : sendTo) {
            userService.sendEmail(user.getEmail(), user.getUsername(), user.getTitle(), targetProduct.getName() + " is back in stock!!", "Hi " + user.getTitle() + ". " + user.getUsername() + ",\n\n"
                    + "Great news! The product \"" + targetProduct.getName() + "\" is now back in stock.\n"
                    + "Product ID: " + targetProduct.getId() + "\n"
                    + "Price: " + targetProduct.getPrice() + " SAR\n\n"
                    + "Don't miss out—order now before it sells out again!\n\n"
                    + "Thank you for choosing us.\n"
                    + "Best regards,\n"
                    + "Your E-commerce Team");
        }
        return "Sent";


    }

    public String notifyMerchant(Integer merchantId, Integer productId) {
        Merchant targetMerchant = merchantRepository.getById(merchantId);
        if (targetMerchant == null) {
            return "Merchant_Not_Found";
        }

        Product targetProduct = productRepository.getById(productId);
        if (targetProduct == null) {
            return "Product_Not_Found";
        }


        userService.sendEmail(targetMerchant.getEmail(), targetMerchant.getName(), "Dear", "One of your products is out of stock!!", "Hi " + targetMerchant.getName() + ",\n\n"
                + "We wanted to inform you that one of your products is now out of stock:\n\n"
                + "Product Name: " + targetProduct.getName() + "\n"
                + "Product ID: " + targetProduct.getId() + "\n"
                + "Price: " + targetProduct.getPrice() + "SAR \n\n"
                + "Please take the necessary steps to restock the item as soon as possible to avoid losing potential sales.\n\n"
                + "Thank you for your continued partnership.\n"
                + "Best regards,\n"
                + "Your E-commerce Team");
        return "Sent";
    }
}
