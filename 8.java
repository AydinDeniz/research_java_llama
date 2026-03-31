import java.util.ArrayList;
import java.util.List;

// Product class
class Product {
    private int id;
    private String name;
    private double price;

    public Product(int id, String name, double price) {
        this.id = id;
        this.name = name;
        this.price = price;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }
}

// Product management class
class ProductManagement {
    private List<Product> products;

    public ProductManagement() {
        this.products = new ArrayList<>();
    }

    public void addProduct(Product product) {
        products.add(product);
    }

    public void removeProduct(int id) {
        products.removeIf(product -> product.getId() == id);
    }

    public Product getProduct(int id) {
        for (Product product : products) {
            if (product.getId() == id) {
                return product;
            }
        }
        return null;
    }
}

// Order class
class Order {
    private int id;
    private int productId;
    private int quantity;

    public Order(int id, int productId, int quantity) {
        this.id = id;
        this.productId = productId;
        this.quantity = quantity;
    }

    public int getId() {
        return id;
    }

    public int getProductId() {
        return productId;
    }

    public int getQuantity() {
        return quantity;
    }
}

// Order processing class
class OrderProcessing {
    private List<Order> orders;

    public OrderProcessing() {
        this.orders = new ArrayList<>();
    }

    public void placeOrder(Order order) {
        orders.add(order);
    }

    public void cancelOrder(int id) {
        orders.removeIf(order -> order.getId() == id);
    }

    public Order getOrder(int id) {
        for (Order order : orders) {
            if (order.getId() == id) {
                return order;
            }
        }
        return null;
    }
}

// User class
class User {
    private int id;
    private String username;
    private String password;

    public User(int id, String username, String password) {
        this.id = id;
        this.username = username;
        this.password = password;
    }

    public int getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }
}

// User authentication class
class UserAuthentication {
    private List<User> users;

    public UserAuthentication() {
        this.users = new ArrayList<>();
    }

    public void registerUser(User user) {
        users.add(user);
    }

    public void unregisterUser(int id) {
        users.removeIf(user -> user.getId() == id);
    }

    public User getUser(int id) {
        for (User user : users) {
            if (user.getId() == id) {
                return user;
            }
        }
        return null;
    }

    public boolean authenticateUser(String username, String password) {
        for (User user : users) {
            if (user.getUsername().equals(username) && user.getPassword().equals(password)) {
                return true;
            }
        }
        return false;
    }
}

// E-commerce system class
class ECommerceSystem {
    private ProductManagement productManagement;
    private OrderProcessing orderProcessing;
    private UserAuthentication userAuthentication;

    public ECommerceSystem() {
        this.productManagement = new ProductManagement();
        this.orderProcessing = new OrderProcessing();
        this.userAuthentication = new UserAuthentication();
    }

    public void addProduct(Product product) {
        productManagement.addProduct(product);
    }

    public void removeProduct(int id) {
        productManagement.removeProduct(id);
    }

    public Product getProduct(int id) {
        return productManagement.getProduct(id);
    }

    public void placeOrder(Order order) {
        orderProcessing.placeOrder(order);
    }

    public void cancelOrder(int id) {
        orderProcessing.cancelOrder(id);
    }

    public Order getOrder(int id) {
        return orderProcessing.getOrder(id);
    }

    public void registerUser(User user) {
        userAuthentication.registerUser(user);
    }

    public void unregisterUser(int id) {
        userAuthentication.unregisterUser(id);
    }

    public User getUser(int id) {
        return userAuthentication.getUser(id);
    }

    public boolean authenticateUser(String username, String password) {
        return userAuthentication.authenticateUser(username, password);
    }
}

public class Main {
    public static void main(String[] args) {
        ECommerceSystem eCommerceSystem = new ECommerceSystem();

        // Add products
        Product product1 = new Product(1, "Product 1", 10.99);
        Product product2 = new Product(2, "Product 2", 9.99);
        eCommerceSystem.addProduct(product1);
        eCommerceSystem.addProduct(product2);

        // Place orders
        Order order1 = new Order(1, 1, 2);
        Order order2 = new Order(2, 2, 3);
        eCommerceSystem.placeOrder(order1);
        eCommerceSystem.placeOrder(order2);

        // Register users
        User user1 = new User(1, "user1", "password1");
        User user2 = new User(2, "user2", "password2");
        eCommerceSystem.registerUser(user1);
        eCommerceSystem.registerUser(user2);

        // Authenticate users
        System.out.println(eCommerceSystem.authenticateUser("user1", "password1")); // true
        System.out.println(eCommerceSystem.authenticateUser("user2", "wrongpassword")); // false
    }
}