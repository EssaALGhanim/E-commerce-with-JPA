package com.example.ecommercewithjpa.Service;

import com.example.ecommercewithjpa.Model.Category;
import com.example.ecommercewithjpa.Repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public List<Category> getAllCategories(){
        return categoryRepository.findAll();
    }

    public void addCategory(Category category){
        categoryRepository.save(category);
    }
    public Boolean deleteCategory(Integer id){
        Category category = categoryRepository.getById(id);
        if(category == null){
            return false;
        }

        categoryRepository.delete(category);
        return true;
    }

    public Boolean updateCategory(Category category){
        Category oldCategory = categoryRepository.getById(category.getId());
        if(oldCategory == null){
           return false;
        }
        oldCategory.setName(category.getName());
        categoryRepository.save(oldCategory);
        return true;
    }

}
