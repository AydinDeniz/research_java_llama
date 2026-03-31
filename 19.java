// Product entity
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

// Product repository
public interface ProductRepository extends JpaRepository<Product, Long> {
}

// Product service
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

    public Product updateProduct(Product product) {
        return productRepository.save(product);
    }

    public void deleteProduct(Long id) {
        productRepository.deleteById(id);
    }
}

// GraphQL schema
@Component
public class ProductSchema {
    @Autowired
    private ProductService productService;

    @QueryMapping
    public List<Product> products() {
        return productService.getAllProducts();
    }

    @QueryMapping
    public Product product(@Argument Long id) {
        return productService.getProductById(id);
    }

    @MutationMapping
    public Product createProduct(@Argument Product product) {
        return productService.createProduct(product);
    }

    @MutationMapping
    public Product updateProduct(@Argument Product product) {
        return productService.updateProduct(product);
    }

    @MutationMapping
    public void deleteProduct(@Argument Long id) {
        productService.deleteProduct(id);
    }
}

// DataLoader configuration
@Configuration
public class DataLoaderConfig {
    @Bean
    public DataLoaderRegistry dataLoaderRegistry() {
        DataLoaderRegistry registry = new DataLoaderRegistry();
        registry.register("products", new ProductDataLoader());
        return registry;
    }
}

// ProductDataLoader class
public class ProductDataLoader implements BatchLoader<Long, Product> {
    @Autowired
    private ProductService productService;

    @Override
    public CompletionStage<List<Product>> load(List<Long> ids) {
        return CompletableFuture.supplyAsync(() -> productService.getProductsByIds(ids));
    }
}

// Application configuration
@SpringBootApplication
public class Application {
    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}