package com.volunteerhub.service;

import com.volunteerhub.model.Category;
import com.volunteerhub.repository.CategoryRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class CategoryService {
    private final CategoryRepository categories;

    public CategoryService(CategoryRepository categories) { this.categories = categories; }

    public List<Category> findAll() { return categories.findAll(); }

    public Category get(Long id) { return categories.findById(id).orElseThrow(); }

    public void save(Long id, String name) {
        Category c = (id == null) ? new Category() : get(id);
        c.setName(name);
        categories.save(c);
    }

    public void delete(Long id) {
        Category c = get(id);
        if (!c.getEvents().isEmpty())                       // rule: category in use cannot be deleted
            throw new IllegalStateException("Cannot delete: this category has events.");
        categories.delete(c);
    }
}