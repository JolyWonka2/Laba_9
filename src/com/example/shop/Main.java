package com.example.shop;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final ProductDAO productDAO = new ProductDAO();
    private static final OrderDAO orderDAO = new OrderDAO();
    private static final CustomerDAO customerDAO = new CustomerDAO();
    private static final BrandDAO brandDAO = new BrandDAO();

    public static void main(String[] args) {
        DBUtil.initDatabase();
        initTestData();

        Scanner sc = new Scanner(System.in);
        while (true) {
            printMenu();
            System.out.print("Choose command: ");
            String cmd = sc.nextLine().trim();

            try {
                switch (cmd) {
                    case "1": addProduct(sc); break;
                    case "2": listProducts(sc); break;
                    case "3": findProducts(sc); break;
                    case "4": createOrder(sc); break;
                    case "5": updateOrderStatus(sc); break;
                    case "6": addBrand(sc); break;
                    case "0":
                        System.out.println("Exit. Goodbye!");
                        return;
                    default:
                        System.out.println("Unknown command. Try again.");
                }
            } catch (SQLException ex) {
                System.err.println("DB error: " + ex.getMessage());
            } catch (NumberFormatException ex) {
                System.err.println("Input error: Please enter a valid number or correct input format.");
            }
        }
    }

    private static void printMenu() {
        System.out.println("\n--- MAIN MENU ---");
        System.out.println("1. Add product   2. List products   3. Find products (Filter/Sort)");
        System.out.println("4. Create order  5. Update order status  6. Add new brand");
        System.out.println("0. Exit");
    }

    private static void initTestData() {
        try {
            Customer testCustomer = customerDAO.findById(1);
            if (testCustomer == null) {
                testCustomer = customerDAO.create(new Customer(null, "Test User", "test@example.com", "555-1234"));
                System.out.println("Test Customer created with ID: " + testCustomer.getId());
            }

            if (brandDAO.findById(1) == null) {
                brandDAO.create(new Brand(null, "Nike", "USA"));
                brandDAO.create(new Brand(null, "Adidas", "Germany"));
                System.out.println("Initial brands created (IDs 1 and 2).");
            }

            Product p1 = productDAO.findById(1);
            if (p1 == null) {
                productDAO.create(new Product(null, "T-shirt Air Max", "TS001", 39.99, null, 1)); // Brand ID 1 (Nike)
                productDAO.create(new Product(null, "Sneakers Run X", "SR002", 99.50, null, 2)); // Brand ID 2 (Adidas)
                System.out.println("Initial products created (IDs 1 and 2).");
            }
        } catch (SQLException ex) {
            System.err.println("Error initializing test data: " + ex.getMessage());
        }
    }

    private static void addBrand(Scanner sc) throws SQLException {
        System.out.print("Brand Name: ");
        String name = sc.nextLine();
        System.out.print("Country: ");
        String country = sc.nextLine();
        Brand b = new Brand(null, name, country);
        brandDAO.create(b);
        System.out.println("Created brand id " + b.getId() + ": " + b.getName());
    }

    private static void addProduct(Scanner sc) throws SQLException {
        System.out.print("Name: ");
        String name = sc.nextLine();
        System.out.print("SKU: ");
        String sku = sc.nextLine();
        System.out.print("Price: ");
        double price = Double.parseDouble(sc.nextLine());

        List<Brand> brands = brandDAO.findAll();
        System.out.println("Available Brands:");
        brands.forEach(b -> System.out.println("ID " + b.getId() + ": " + b.getName()));
        System.out.print("Brand ID (or empty): ");
        String brandIdInput = sc.nextLine().trim();
        Integer brandId = brandIdInput.isEmpty() ? null : Integer.parseInt(brandIdInput);

        Product p = new Product(null, name, sku, price, null, brandId);
        productDAO.create(p);
        System.out.println("Created product id " + p.getId());
    }

    private static void listProducts(Scanner sc) throws SQLException {
        List<Product> list = productDAO.findAll(null, null, null, null, true);
        for (Product p : list) {
            System.out.printf("ID %d: %s (SKU: %s) Price: %.2f (Brand ID: %s)\n", p.getId(), p.getName(), p.getSku(), p.getPrice(), p.getBrandId() != null ? String.valueOf(p.getBrandId()) : "N/A");
        }
    }

    private static void findProducts(Scanner sc) throws SQLException {
        System.out.print("Name contains (or empty): ");
        String nameLike = sc.nextLine().trim();
        System.out.print("Brand ID (or empty): ");
        String brandIdInput = sc.nextLine().trim();
        Integer brandId = brandIdInput.isEmpty() ? null : Integer.parseInt(brandIdInput);

        System.out.print("Sort by (name/price) or empty: ");
        String sort = sc.nextLine().trim();
        System.out.print("Asc? (y/n): ");
        boolean asc = "y".equalsIgnoreCase(sc.nextLine().trim());

        List<Product> list = productDAO.findAll(
                nameLike.isEmpty() ? null : nameLike,
                null, // categoryId - поки не використовуємо
                brandId,
                sort.isEmpty() ? null : sort,
                asc
        );

        System.out.println("--- Search Results ---");
        for (Product p : list) {
            System.out.printf("ID %d: %s (Brand ID: %s) Price: %.2f\n", p.getId(), p.getName(), p.getBrandId() != null ? String.valueOf(p.getBrandId()) : "N/A", p.getPrice());
        }
        System.out.println("----------------------");
    }

    private static void createOrder(Scanner sc) throws SQLException {
        System.out.print("Customer id (Use 1 for Test User): ");
        int customerId = Integer.parseInt(sc.nextLine());
        Customer c = customerDAO.findById(customerId);
        if (c == null) {
            System.out.println("Customer not found. Cannot create order.");
            return;
        }

        List<OrderItem> items = new ArrayList<>();
        while (true) {
            System.out.print("Product id (or empty to finish): ");
            String in = sc.nextLine().trim();
            if (in.isEmpty()) break;
            int pid = Integer.parseInt(in);

            Product p = productDAO.findById(pid);
            if (p == null) {
                System.out.println("Product not found. Try again.");
                continue;
            }

            System.out.print("Quantity: ");
            int qty = Integer.parseInt(sc.nextLine());

            OrderItem it = new OrderItem();
            it.setProductId(pid);
            it.setQuantity(qty);
            it.setUnitPrice(p.getPrice());
            items.add(it);
        }

        if (items.isEmpty()) {
            System.out.println("No items, order cancelled");
            return;
        }

        Order order = orderDAO.createOrder(customerId, items);
        System.out.println("--- Order successfully created ---");
        System.out.println("Order ID: " + order.getId() + ", Total: " + order.getTotal() + ", Status: " + order.getStatus());
        System.out.println("----------------------------------");
    }

    private static void updateOrderStatus(Scanner sc) throws SQLException {
        System.out.print("Order ID to update: ");
        int orderId = Integer.parseInt(sc.nextLine());
        System.out.print("New status (e.g., DELIVERED, SHIPPED, PENDING): ");
        String newStatus = sc.nextLine().trim().toUpperCase();

        boolean updated = orderDAO.updateStatus(orderId, newStatus);

        if (updated) {
            System.out.println("Order ID " + orderId + " status updated to: " + newStatus);
        } else {
            System.out.println("Order ID " + orderId + " not found or status update failed.");
        }
    }
}