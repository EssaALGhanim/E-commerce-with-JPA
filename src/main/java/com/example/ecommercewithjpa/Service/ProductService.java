package com.example.ecommercewithjpa.Service;

import com.example.ecommercewithjpa.Model.Category;
import com.example.ecommercewithjpa.Model.Product;
import com.example.ecommercewithjpa.Repository.CategoryRepository;
import com.example.ecommercewithjpa.Repository.ProductRepository;
import fr.dudie.nominatim.client.JsonNominatimClient;
import fr.dudie.nominatim.model.Address;
import lombok.RequiredArgsConstructor;
import org.apache.http.client.HttpClient;
import org.apache.http.conn.ClientConnectionManager;
import org.apache.http.conn.scheme.Scheme;
import org.apache.http.conn.scheme.SchemeRegistry;
import org.apache.http.conn.ssl.SSLSocketFactory;
import org.apache.http.impl.client.DefaultHttpClient;
import org.apache.http.impl.conn.SingleClientConnManager;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public List<Product> getAllProducts(){
        return productRepository.findAll();
    }
    public String addProduct(Product product){
        List<Category> categories = categoryRepository.findAll();
        for (Category category : categories){
            if (Objects.equals(category.getId(), product.getCategory_id())){

                if (!setLocation(product)){
                    return "Invalid_Location";
                }
                product.setNumber_of_purchases(0);
                productRepository.save(product);
                return "Added";
            }
        }
        return "Invalid_Category_ID";
    }

    public String updateProduct(Product product){
        Product oldProduct = productRepository.getById(product.getId());
        if (oldProduct == null){
            return "Product_Not_Found";
        }
        List<Category> categories = categoryRepository.findAll();
        for (Category category : categories){
            if (Objects.equals(category.getId(), product.getCategory_id())){

                if (!setLocation(product)){
                    return "Invalid_Location";
                }
                oldProduct.setCategory_id(product.getCategory_id());
                oldProduct.setName(product.getName());
                oldProduct.setPrice(product.getPrice());
                oldProduct.setWarehouse_location(product.getWarehouse_location());
                return "Added";
            }
        }
        return "Invalid_Category_ID";
    }

    public Boolean deleteProduct(Integer id){
        Product oldProduct = productRepository.getById(id);
        if (oldProduct == null){
            return false;
        }
        productRepository.delete(oldProduct);
        return true;
    }

    public Boolean setLocation(Product product){

        final SchemeRegistry registry = new SchemeRegistry();
        registry.register(new Scheme("https", SSLSocketFactory.getSocketFactory(), 443));
        final ClientConnectionManager connexionManager = new SingleClientConnManager(null, registry);
        final HttpClient httpClient = new DefaultHttpClient(connexionManager, null);
        JsonNominatimClient searchClient = new JsonNominatimClient("https://nominatim.openstreetmap.org/",httpClient,"Email@gmail.com");
        try {
            List<Address> addresses = searchClient.search(product.getWarehouse_location());
            product.setWarehouse_location(addresses.get(0).getLatitude() + "," + addresses.get(0).getLongitude() );
        }catch (Exception e){
            return false;
        }
        return true;
    }
}
