import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

@Entity
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String description;
    private Double price;

    // Getters and setters
}
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Long> {
}
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService {
    @Autowired
    private ProductRepository productRepository;

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public Product getProductById(Long id) {
        return productRepository.findById(id).orElse(null);
    }

    public Product createProduct(Product product) {
        return productRepository.save(product);
    }

    public Product updateProduct(Long id, Product product) {
        product.setId(id);
        return productRepository.save(product);
    }

    public void deleteProduct(Long id) {
        productRepository.deleteById(id);
    }
}
type Product {
    id: ID!
    name: String!
    description: String
    price: Float!
}

type Query {
    allProducts: [Product]
    product(id: ID!): Product
}

type Mutation {
    createProduct(name: String!, description: String, price: Float!): Product
    updateProduct(id: ID!, name: String, description: String, price: Float): Product
    deleteProduct(id: ID!): Boolean
}
import com.coxautodev.graphql.tools.GraphQLMutationResolver;
import com.coxautodev.graphql.tools.GraphQLQueryResolver;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ProductResolver implements GraphQLQueryResolver, GraphQLMutationResolver {
    @Autowired
    private ProductService productService;

    public List<Product> allProducts() {
        return productService.getAllProducts();
    }

    public Product product(Long id) {
        return productService.getProductById(id);
    }

    public Product createProduct(String name, String description, Double price) {
        Product product = new Product();
        product.setName(name);
        product.setDescription(description);
        product.setPrice(price);
        return productService.createProduct(product);
    }

    public Product updateProduct(Long id, String name, String description, Double price) {
        Product product = productService.getProductById(id);
        if (product == null) {
            return null;
        }
        if (name != null) {
            product.setName(name);
        }
        if (description != null) {
            product.setDescription(description);
        }
        if (price != null) {
            product.setPrice(price);
        }
        return productService.updateProduct(id, product);
    }

    public Boolean deleteProduct(Long id) {
        productService.deleteProduct(id);
        return true;
    }
}
import com.graphql.spring.boot.GraphQLConfigurationProperties;
import com.graphql.spring.boot.GraphQLInvocation;
import com.graphql.spring.boot.GraphQLInvocationDataLoaderRegistryFactory;
import graphql.schema.DataFetcher;
import graphql.schema.DataFetchingEnvironment;
import org.dataloader.DataLoader;
import org.dataloader.DataLoaderRegistry;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;

@Configuration
public class DataLoaderConfig {
    @Bean
    public DataLoaderRegistry dataLoaderRegistry(ProductRepository productRepository) {
        DataLoader<Long, Product> productDataLoader = DataLoader.newDataLoader(keys -> {
            Iterable<Product> products = productRepository.findAllById(keys);
            return CompletableFuture.completedFuture(products);
        });

        return new DataLoaderRegistry().register("product", productDataLoader);
    }

    @Bean
    public GraphQLInvocationDataLoaderRegistryFactory graphQLInvocationDataLoaderRegistryFactory(DataLoaderRegistry dataLoaderRegistry) {
        return new GraphQLInvocationDataLoaderRegistryFactory() {
            @Override
            public DataLoaderRegistry getDataLoaderRegistry(GraphQLInvocation invocation) {
                return dataLoaderRegistry;
            }
        };
    }
}
import org.dataloader.DataLoader;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;

@Component
public class ProductResolver implements GraphQLQueryResolver, GraphQLMutationResolver {
    @Autowired
    private ProductService productService;

    @Autowired
    private DataLoader<Long, Product> productDataLoader;

    public CompletableFuture<Product> product(Long id, DataFetchingEnvironment env) {
        return productDataLoader.load(id);
    }

    // Other methods remain the same
}