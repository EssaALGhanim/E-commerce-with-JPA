package com.example.ecommercewithjpa.Service;

import com.example.ecommercewithjpa.Model.Merchant;
import com.example.ecommercewithjpa.Repository.MerchantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MerchantService {

    private final MerchantRepository merchantRepository;

    public List<Merchant> getAllMerchants(){
        return merchantRepository.findAll();
    }
    public void addMerchant(Merchant merchant){
        merchant.setSales_balance(0.0);
        merchantRepository.save(merchant);
    }
    public Boolean deleteMerchant(Integer id){
        Merchant merchant = merchantRepository.getById(id);
        if(merchant == null){
            return false;
        }
        merchantRepository.delete(merchant);
        return true;
    }
    public Boolean updateMerchant(Merchant merchant){
        Merchant oldMerchant = merchantRepository.getById(merchant.getId());
        if(oldMerchant == null){
           return false;
        }
        oldMerchant.setName(merchant.getName());
        oldMerchant.setEmail(merchant.getEmail());
        merchantRepository.save(oldMerchant);
        return true;
    }
}
