package project.SpringWeb.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import project.SpringWeb.model.Product;
import project.SpringWeb.repository.ProductRepository;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Service
public class ProductService {

    @Autowired
    ProductRepository productRepository;

//    List<Product> products = new ArrayList<>(Arrays.asList(new Product(101, "iphone", 50000),
//            new Product(102, "Samsung", 24456),
//            new Product(103, "Oppo", 17000)));

    public List<Product> getProducts() {
        return productRepository.findAll();
    }

    public Product getProductById(int prodId) {
        return productRepository.findById(prodId).orElse(new Product());

//        return products.stream()
//                .filter(p -> p.getProdId() == prodId)
//                .findFirst().orElse(new Product(0,"No item",0));
    }

    public void addProduct(Product product){
        productRepository.save(product);

//        products.add(product);
    }

    public void updateProduct(Product product){
        productRepository.save(product);
//        products.stream()
//                .filter(p->p.getProdId() == product.getProdId())
//                .findFirst()
//                .ifPresent(p->{
//                        p.setProdName(product.getProdName());
//                        p.setProdPrice(product.getProdPrice());
//                }
//                );
    }
    public void deleteProduct(int prodId){
        productRepository.deleteById(prodId);

//        products.removeIf(p->p.getProdId()==prodId);
    }
}
