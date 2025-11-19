import java.util.ArrayList;
import java.util.List;

class DuplicateIdException extends Exception {
    public DuplicateIdException(String message) { super(message); }
}

class InvalidPriceException extends Exception {
    public InvalidPriceException(String message) { super(message); }
}

class NotFoundException extends Exception {
    public NotFoundException(String message) { super(message); }
}

class NonRefundableException extends Exception {
    public NonRefundableException(String message) { super(message); }
}

interface Identifiable {
    String getId();
}

interface Deliverable {
    void deliver();
}

interface Refundable {
    void refund() throws NonRefundableException;
}

interface Payment {
    void pay(Order order);
}

abstract class Product implements Identifiable, Deliverable, Refundable {
    protected String id;
    protected String name;
    protected double price;

    public Product(String id, String name, double price) throws InvalidPriceException {
        if (price < 0) {
            throw new InvalidPriceException("Giá sản phẩm không được âm: " + price);
        }
        this.id = id;
        this.name = name;
        this.price = price;
    }

    @Override
    public String getId() { return id; }

    public double getPrice() { return price; }
    public String getName() { return name; }

    @Override
    public String toString() {
        return "Product[ID=" + id + ", Name=" + name + ", Price=" + price + "]";
    }
}

class Book extends Product {
    private String author;

    public Book(String id, String name, double price, String author) throws InvalidPriceException {
        super(id, name, price);
        this.author = author;
    }

    @Override
    public void deliver() {
        System.out.println("📦 Đang giao sách: " + name + " của tác giả " + author);
    }

    @Override
    public void refund() {
        System.out.println("💰 Đã hoàn tiền cho sách: " + name);
    }
}

class Laptop extends Product {
    private String brand;

    public Laptop(String id, String name, double price, String brand) throws InvalidPriceException {
        super(id, name, price);
        this.brand = brand;
    }

    @Override
    public void deliver() {
        System.out.println("💻 Đang vận chuyển Laptop " + brand + " cẩn thận.");
    }

    @Override
    public void refund() throws NonRefundableException {
        throw new NonRefundableException("❌ Laptop " + name + " không thể hoàn tiền do quy định bảo hành.");
    }
}

class Customer implements Identifiable {
    private String id;
    private String name;

    public Customer(String id, String name) {
        this.id = id;
        this.name = name;
    }

    @Override
    public String getId() { return id; }

    @Override
    public String toString() { return "Customer[ID=" + id + ", Name=" + name + "]"; }
}

class Order implements Identifiable {
    private String id;
    private Customer customer;
    private List<Product> products;
    private double totalAmount;

    public Order(String id, Customer customer) {
        this.id = id;
        this.customer = customer;
        this.products = new ArrayList<>();
    }

    public void addProduct(Product product) {
        products.add(product);
        totalAmount += product.getPrice();
    }

    public double getTotalAmount() { return totalAmount; }

    @Override
    public String getId() { return id; }
}

class CreditCardPayment implements Payment {
    @Override
    public void pay(Order order) {
        System.out.println("💳 Thanh toán " + order.getTotalAmount() + " qua thẻ tín dụng.");
    }
}

class PaypalPayment implements Payment {
    @Override
    public void pay(Order order) {
        System.out.println("🅿️ Thanh toán " + order.getTotalAmount() + " qua PayPal.");
    }
}

class CashPayment implements Payment {
    @Override
    public void pay(Order order) {
        System.out.println("💵 Thanh toán " + order.getTotalAmount() + " bằng tiền mặt khi nhận hàng.");
    }
}

interface Repository<T> {
    void add(T item) throws DuplicateIdException;
    void update(T item) throws NotFoundException;
    void delete(String id) throws NotFoundException;
    List<T> findAll();
}

class GenericRepository<T extends Identifiable> implements Repository<T> {
    private List<T> items = new ArrayList<>();

    @Override
    public void add(T item) throws DuplicateIdException {
        for (T existingItem : items) {
            if (existingItem.getId().equals(item.getId())) {
                throw new DuplicateIdException("⚠️ Lỗi: ID " + item.getId() + " đã tồn tại!");
            }
        }
        items.add(item);
        System.out.println("✅ Đã thêm: " + item.getClass().getSimpleName() + " ID=" + item.getId());
    }

    @Override
    public void update(T item) throws NotFoundException {
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).getId().equals(item.getId())) {
                items.set(i, item);
                System.out.println("🔄 Đã cập nhật ID=" + item.getId());
                return;
            }
        }
        throw new NotFoundException("⚠️ Không tìm thấy ID " + item.getId() + " để cập nhật.");
    }

    @Override
    public void delete(String id) throws NotFoundException {
        boolean removed = items.removeIf(item -> item.getId().equals(id));
        if (!removed) {
            throw new NotFoundException("⚠️ Không tìm thấy ID " + id + " để xóa.");
        }
        System.out.println("🗑️ Đã xóa ID=" + id);
    }

    @Override
    public List<T> findAll() {
        return new ArrayList<>(items);
    }
}

public class Main {
    public static void main(String[] args) {
        System.out.println("=== KHỞI TẠO HỆ THỐNG ===");
        
        Repository<Product> productRepo = new GenericRepository<>();
        Repository<Customer> customerRepo = new GenericRepository<>();

        try {
            System.out.println("\n--- TEST 1: Thêm sản phẩm ---");
            Product b1 = new Book("B001", "Lập trình Java", 150.0, "Trần Minh Hiếu");
            Product l1 = new Laptop("L001", "MacBook Pro", 2000.0, "Apple");
            
            productRepo.add(b1);
            productRepo.add(l1);

        } catch (DuplicateIdException | InvalidPriceException e) {
            System.err.println(e.getMessage());
        }

        System.out.println("\n--- TEST 2: Danh sách sản phẩm ---");
        for (Product p : productRepo.findAll()) {
            System.out.println(p);
        }

        System.out.println("\n--- TEST 3: Giao hàng & Hoàn tiền ---");
        List<Product> allProducts = productRepo.findAll();
        for (Product p : allProducts) {
            p.deliver();
            try {
                p.refund();
            } catch (NonRefundableException e) {
                System.err.println(e.getMessage());
            }
        }

        System.out.println("\n--- TEST 4: Thanh toán ---");
        Customer cus = new Customer("C001", "Lê Minh Đạo");
        try {
            customerRepo.add(cus);
        } catch (Exception e) {}

        Order order1 = new Order("ORD01", cus);
        order1.addProduct(allProducts.get(0));
        order1.addProduct(allProducts.get(1));

        Payment method1 = new CreditCardPayment();
        method1.pay(order1);

        Payment method2 = new PaypalPayment();
        method2.pay(order1);
        
        Payment method3 = new CashPayment();
        method3.pay(order1);
    }
}