package com.example.gestionprd.services;

import com.example.gestionprd.database.ProductDao;
import com.example.gestionprd.models.Product;
import java.util.List;

public class ProductService {
    private ProductDao productDao;

    public ProductService() {
        this.productDao = new ProductDao();
        productDao.createTableIfNotExists();
        System.out.println("✅ ProductService initialisé");
    }

    public List<Product> getAllProducts() {
        return productDao.getAllProducts();
    }

    public boolean addProduct(Product product) {
        return productDao.addProduct(product);
    }

    public boolean updateProduct(Product product) {
        return productDao.updateProduct(product);
    }

    public boolean deleteProduct(int id) {
        return productDao.deleteProduct(id);
    }

    public List<Product> searchProducts(String keyword) {
        return productDao.searchProducts(keyword);
    }
}