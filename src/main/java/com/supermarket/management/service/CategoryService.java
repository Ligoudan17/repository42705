package com.supermarket.management.service;

import com.supermarket.management.entity.Category;
import com.supermarket.management.repository.CategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class CategoryService {

    @Autowired
    private CategoryRepository categoryRepository;

    public List<Category> findAll() {
        return categoryRepository.findAll();
    }

    public Optional<Category> findById(Long id) {
        return categoryRepository.findById(id);
    }

    public Optional<Category> findByName(String name) {
        return categoryRepository.findByName(name);
    }

    public List<Category> search(String keyword) {
        return categoryRepository.findByNameContainingIgnoreCase(keyword);
    }

    public Category save(Category category) {
        if (category.getId() == null) {
            if (categoryRepository.existsByName(category.getName())) {
                throw new RuntimeException("分类名称已存在");
            }
        } else {
            Optional<Category> existingCategory = categoryRepository.findByName(category.getName());
            if (existingCategory.isPresent() && !existingCategory.get().getId().equals(category.getId())) {
                throw new RuntimeException("分类名称已存在");
            }
        }
        return categoryRepository.save(category);
    }

    public void deleteById(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("分类不存在"));
        
        if (!category.getProducts().isEmpty()) {
            throw new RuntimeException("该分类下还有商品，无法删除");
        }
        
        categoryRepository.deleteById(id);
    }

    public boolean existsByName(String name) {
        return categoryRepository.existsByName(name);
    }
}
