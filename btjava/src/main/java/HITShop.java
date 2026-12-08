import java.sql.SQLException;
import java.util.Scanner;

public class HITShop {
    public static CustomerDAO customerDAO = new CustomerDAO();
    public static ProductDAO productDAO = new ProductDAO();
    public static ProductService productService = new ProductServiceImpl();
    public static OrderService orderService = new OrderServiceImpl();
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        int choice = -1;
        do {
            System.out.println("\n===== HITSHOP - QUẢN LÝ ĐƠN HÀNG =====");
            System.out.println("1. Thêm đơn hàng");
            System.out.println("2. Xem danh sách đơn hàng");
            System.out.println("3. Sửa đơn hàng theo ID");
            System.out.println("4. Xóa đơn hàng theo ID");
            System.out.println("5. Kiểm tra sản phẩm có đắt không");
            System.out.println("6. Thanh toán đơn hàng");
            System.out.println("0. Thoát");
            System.out.print("Chọn chức năng: ");

            try {
                choice = Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                choice = -1;
                System.out.println("Lựa chọn phải là số nguyên.");
                continue;
            }

            switch (choice) {
                case 1:
                    try {
                        addNewOrder();
                    } catch (SQLException e) {
                        System.out.println("Lỗi cơ sở dữ liệu khi thêm đơn hàng: " + e.getMessage());
                    } catch (RuntimeException e) {
                        System.out.println("Lỗi dữ liệu: " + e.getMessage());
                    }
                    break;
                case 2:
                    try {
                        orderService.printOrders();
                    } catch (SQLException e) {
                        System.out.println("Lỗi cơ sở dữ liệu khi đọc danh sách đơn hàng: " + e.getMessage());
                    }
                    break;
                case 3:
                    System.out.print("Nhập ID đơn hàng cần sửa: ");
                    String updateId = scanner.nextLine();
                    try {
                        orderService.updateOrder(updateId);
                    } catch (SQLException e) {
                        System.out.println("Lỗi cơ sở dữ liệu khi sửa đơn hàng: " + e.getMessage());
                    } catch (RuntimeException e) {
                        System.out.println("Lỗi dữ liệu: " + e.getMessage());
                    }
                    break;
                case 4:
                    System.out.print("Nhập ID đơn hàng cần xóa: ");
                    String deleteId = scanner.nextLine();
                    try {
                        orderService.deleteOrder(deleteId);
                    } catch (SQLException e) {
                        System.out.println("Lỗi cơ sở dữ liệu khi xóa đơn hàng: " + e.getMessage());
                    } catch (RuntimeException e) {
                        System.out.println(e.getMessage());
                    }
                    break;
                case 5:
                    checkProductPrice();
                    break;
                case 6:
                    try {
                        payOrder();
                    } catch (RuntimeException e) {
                        System.out.println(e.getMessage());
                    }
                    break;
                case 0:
                    System.out.println("Đã thoát chương trình HitShop.");
                    break;
                default:
                    System.out.println("Lựa chọn không hợp lệ.");
            }
        } while (choice != 0);

        scanner.close();
    }

    private static void addNewOrder() throws SQLException {
        System.out.print("Nhập ID đơn hàng: ");
        String orderId = scanner.nextLine();

        // 1. Nhập và kiểm tra khách hàng
        Customer customer = inputOrGetExistingCustomer();

        // 2. Nhập và kiểm tra sản phẩm
        Product product = inputOrGetExistingProduct();

        // 3. Nhập số lượng và tạo Order để kiểm tra dữ liệu hợp lệ
        System.out.print("Nhập số lượng mua: ");
        int quantity = Integer.parseInt(scanner.nextLine().trim());
        Order order = new Order(orderId, customer, product, quantity);

        // 4. Lưu khách hàng / sản phẩm mới (nếu chưa tồn tại trong DB)
        if (customerDAO.findById(customer.getId()) == null) {
            customerDAO.addCustomer(customer);
        }
        if (productDAO.findById(product.getId()) == null) {
            productService.addProduct(product);
        }

        // 5. Lưu đơn hàng vào DB
        orderService.addOrder(order);
    }

    public static void updateOrderDetails(Order orderUpdate) throws SQLException {
        System.out.println("Chọn thông tin cần sửa:");
        System.out.println("1. Sửa ID đơn hàng");
        System.out.println("2. Sửa thông tin khách hàng");
        System.out.println("3. Sửa thông tin sản phẩm");
        System.out.println("4. Sửa số lượng");
        System.out.print("Lựa chọn: ");
        int subChoice = Integer.parseInt(scanner.nextLine().trim());

        switch (subChoice) {
            case 1:
                System.out.print("Nhập ID đơn hàng mới: ");
                String newOrderId = scanner.nextLine();
                orderUpdate.setId(newOrderId);
                break;
            case 2:
                Customer customer = inputOrGetExistingCustomer();
                if (customerDAO.findById(customer.getId()) == null) {
                    customerDAO.addCustomer(customer);
                }
                orderUpdate.setCustomer(customer);
                break;
            case 3:
                Product product = inputOrGetExistingProduct();
                if (productDAO.findById(product.getId()) == null) {
                    productService.addProduct(product);
                }
                orderUpdate.setProduct(product);
                break;
            case 4:
                System.out.print("Nhập số lượng mới: ");
                int newQuantity = Integer.parseInt(scanner.nextLine().trim());
                orderUpdate.setQuantity(newQuantity);
                break;
            default:
                throw new IllegalArgumentException("Lựa chọn sửa không hợp lệ.");
        }
    }

    private static Customer inputOrGetExistingCustomer() throws SQLException {
        System.out.print("Nhập ID khách hàng: ");
        String customerId = scanner.nextLine();
        System.out.print("Nhập tên khách hàng: ");
        String customerName = scanner.nextLine();
        System.out.print("Nhập SĐT khách hàng: ");
        String customerPhone = scanner.nextLine();

        Customer inputCustomer = new Customer(customerId, customerName, customerPhone);
        Customer existingCustomer = customerDAO.findById(customerId);
        if (existingCustomer != null) {
            System.out.println("Khách hàng với ID '" + customerId + "' đã tồn tại. Sử dụng thông tin đã lưu trong database.");
            return existingCustomer;
        }
        return inputCustomer;
    }

    private static Product inputOrGetExistingProduct() throws SQLException {
        System.out.print("Chọn loại sản phẩm (1. Thông thường | 2. Sách | 3. Bánh): ");
        int type = Integer.parseInt(scanner.nextLine().trim());

        System.out.print("Nhập ID sản phẩm: ");
        String productId = scanner.nextLine();
        System.out.print("Nhập tên sản phẩm: ");
        String productName = scanner.nextLine();
        System.out.print("Nhập giá sản phẩm: ");
        double price = Double.parseDouble(scanner.nextLine().trim());
        System.out.print("Nhập số lượng tồn kho: ");
        int stock = Integer.parseInt(scanner.nextLine().trim());

        Product inputProduct;
        if (type == 2) {
            System.out.print("Nhập tác giả: ");
            String author = scanner.nextLine();
            inputProduct = new Book(productId, productName, price, stock, author);
        } else if (type == 3) {
            System.out.print("Nhập thương hiệu: ");
            String brand = scanner.nextLine();
            inputProduct = new Cake(productId, productName, price, stock, brand);
        } else {
            inputProduct = new GeneralProduct(productId, productName, price, stock);
        }

        Product existingProduct = productDAO.findById(productId);
        if (existingProduct != null) {
            System.out.println("Sản phẩm với ID '" + productId + "' đã tồn tại. Sử dụng thông tin đã lưu trong database.");
            return existingProduct;
        }
        return inputProduct;
    }

    private static void checkProductPrice() {
        System.out.print("Nhập ID sản phẩm cần kiểm tra: ");
        String productId = scanner.nextLine();
        try {
            Product product = productService.findById(productId);
            if (product.isExpensive()) {
                System.out.println("Sản phẩm \"" + product.getName() + "\" là ĐẮT.");
            } else {
                System.out.println("Sản phẩm \"" + product.getName() + "\" là KHÔNG ĐẮT.");
            }
        } catch (SQLException e) {
            System.out.println("Lỗi cơ sở dữ liệu khi kiểm tra sản phẩm: " + e.getMessage());
        } catch (RuntimeException e) {
            System.out.println(e.getMessage());
        }
    }

    private static void payOrder() {
        System.out.print("Nhập ID đơn hàng cần thanh toán: ");
        String orderId = scanner.nextLine();

        System.out.println("Chọn phương thức thanh toán:");
        System.out.println("1. MoMo");
        System.out.println("2. HITBank");
        System.out.print("Lựa chọn: ");
        int method = Integer.parseInt(scanner.nextLine().trim());

        PaymentService paymentService;
        if (method == 1) {
            paymentService = new MomoPaymentService();
        } else if (method == 2) {
            paymentService = new BankPaymentService();
        } else {
            System.out.println("Phương thức thanh toán không hợp lệ.");
            return;
        }

        paymentService.pay(orderId);
    }
}