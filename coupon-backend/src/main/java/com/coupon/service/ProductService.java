package com.coupon.service;

import com.coupon.entity.Product;
import com.coupon.store.DataStore;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ProductService {

    private final DataStore dataStore = DataStore.getInstance();

    public List<Product> getAllProducts() {
        return new ArrayList<>(dataStore.getProducts().values());
    }

    public Product getProduct(String id) {
        return dataStore.getProducts().get(id);
    }

    public List<String> getAllCategories() {
        List<String> categories = new ArrayList<>();
        for (Product product : dataStore.getProducts().values()) {
            if (product.getCategory() != null && !categories.contains(product.getCategory())) {
                categories.add(product.getCategory());
            }
        }
        return categories;
    }
}
