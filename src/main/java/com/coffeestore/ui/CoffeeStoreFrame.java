package com.coffeestore.ui;

import com.coffeestore.model.Customer;
import com.coffeestore.model.Order;
import com.coffeestore.model.PaymentMethod;
import com.coffeestore.model.Product;
import com.coffeestore.service.CoffeeStoreService;
import com.coffeestore.service.CoffeeStoreService.ProductPerformance;
import com.coffeestore.service.CoffeeStoreService.SalesReport;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.JPasswordField;
import javax.swing.JProgressBar;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CoffeeStoreFrame extends JFrame {
    private final CoffeeStoreService service;

    private final DefaultTableModel productTableModel;
    private final JTable productTable;
    private final JTextField productIdField = new JTextField(5);
    private final JTextField productNameField = new JTextField(14);
    private final JTextField productCategoryField = new JTextField(10);
    private final JTextField productPriceField = new JTextField(8);
    private final JTextField productStockField = new JTextField(6);

    private final DefaultTableModel customerTableModel;
    private final JTable customerTable;
    private final JTextField customerIdField = new JTextField(5);
    private final JTextField customerNameField = new JTextField(14);
    private final JTextField customerPhoneField = new JTextField(12);
    private final JTextField customerEmailField = new JTextField(18);

    private final DefaultTableModel orderTableModel;
    private final JTable orderTable;

    private final DefaultTableModel orderProductTableModel;
    private final JTable orderProductTable;
    private final JComboBox<CustomerOption> orderCustomerCombo = new JComboBox<>();
    private final JComboBox<PaymentMethod> paymentCombo = new JComboBox<>(PaymentMethod.values());
    private final JTextField orderProductIdField = new JTextField(6);
    private final JTextField orderQtyField = new JTextField(6);
    private final DefaultTableModel orderCartTableModel;
    private final JTable orderCartTable;
    private final Map<Integer, Integer> cart = new LinkedHashMap<>();

    private final JComboBox<CustomerOption> buyCustomerCombo = new JComboBox<>();
    private final JLabel buyCustomerPhoneLabel = new JLabel("Phone: -");
    private final JLabel buyCustomerEmailLabel = new JLabel("Email: -");
    private final JComboBox<ProductOption> buyProductCombo = new JComboBox<>();
    private final JTextField buyQtyField = new JTextField(5);
    private final JComboBox<PaymentMethod> buyPaymentCombo = new JComboBox<>(PaymentMethod.values());
    private final DefaultTableModel buyCartTableModel;
    private final JTable buyCartTable;
    private final JLabel buyTotalLabel = new JLabel("$0.00");
    private final Map<Integer, Integer> buyCart = new LinkedHashMap<>();

    private final JLabel totalOrdersLabel = new JLabel("0");
    private final JLabel totalItemsLabel = new JLabel("0");
    private final JLabel totalRevenueLabel = new JLabel("$0.00");
    private final JLabel avgOrderValueLabel = new JLabel("$0.00");
    private final JProgressBar ordersProgressBar = createReportBar(new Color(31, 111, 235));
    private final JProgressBar itemsProgressBar = createReportBar(new Color(12, 148, 92));
    private final JProgressBar revenueProgressBar = createReportBar(new Color(217, 119, 6));
    private final DefaultTableModel paymentReportTableModel = createTableModel(new Object[]{"Payment", "Revenue", "Share"});
    private final JTable paymentReportTable = new JTable(paymentReportTableModel);
    private final DefaultTableModel topProductsTableModel = createTableModel(new Object[]{"Product", "Qty Sold"});
    private final JTable topProductsTable = new JTable(topProductsTableModel);
    private final String ownerPin = System.getenv().getOrDefault("STORE_OWNER_PIN", "1234");

    public CoffeeStoreFrame(CoffeeStoreService service) {
        super("Coffee Store UI");
        this.service = service;

        this.productTableModel = createTableModel(new Object[]{"ID", "Name", "Category", "Price", "Stock"});
        this.productTable = new JTable(productTableModel);

        this.customerTableModel = createTableModel(new Object[]{"ID", "Name", "Phone", "Email"});
        this.customerTable = new JTable(customerTableModel);

        this.orderTableModel = createTableModel(new Object[]{"Order ID", "Customer", "Items", "Total", "Payment", "Created"});
        this.orderTable = new JTable(orderTableModel);

        this.orderProductTableModel = createTableModel(new Object[]{"ID", "Name", "Category", "Price", "Stock"});
        this.orderProductTable = new JTable(orderProductTableModel);

        this.orderCartTableModel = createTableModel(new Object[]{"Product ID", "Name", "Qty", "Unit Price", "Line Total"});
        this.orderCartTable = new JTable(orderCartTableModel);

        this.buyCartTableModel = createTableModel(new Object[]{"Product ID", "Name", "Qty", "Unit Price", "Line Total"});
        this.buyCartTable = new JTable(buyCartTableModel);

        configureFrame();
        setContentPane(buildContent());
        refreshAll();
    }

    private DefaultTableModel createTableModel(Object[] columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private void configureFrame() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1060, 680));
        setLocationRelativeTo(null);
    }

    private JPanel buildContent() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Products", buildProductsTab());
        tabs.addTab("Customers", buildCustomersTab());
        tabs.addTab("Orders", buildOrdersTab());
        tabs.addTab("Customer Buy", buildCustomerBuyTab());
        tabs.addTab("Reports", buildReportsTab());

        root.add(tabs, BorderLayout.CENTER);
        return root;
    }

    private JPanel buildProductsTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));

        productTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        productTable.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) {
                return;
            }
            int row = productTable.getSelectedRow();
            if (row >= 0) {
                productIdField.setText(productTableModel.getValueAt(row, 0).toString());
                productNameField.setText(productTableModel.getValueAt(row, 1).toString());
                productCategoryField.setText(productTableModel.getValueAt(row, 2).toString());
                productPriceField.setText(productTableModel.getValueAt(row, 3).toString());
                productStockField.setText(productTableModel.getValueAt(row, 4).toString());
            }
        });

        panel.add(new JScrollPane(productTable), BorderLayout.CENTER);
        panel.add(buildProductForm(), BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildProductForm() {
        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        form.setBorder(BorderFactory.createTitledBorder("Manage Products"));

        productIdField.setEditable(false);

        JButton addBtn = new JButton("Add");
        addBtn.addActionListener(e -> handleAddProduct());

        JButton updateBtn = new JButton("Update");
        updateBtn.addActionListener(e -> handleUpdateProduct());

        JButton deleteBtn = new JButton("Delete");
        deleteBtn.addActionListener(e -> handleDeleteProduct());

        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> refreshProducts());

        form.add(new JLabel("ID"));
        form.add(productIdField);
        form.add(new JLabel("Name"));
        form.add(productNameField);
        form.add(new JLabel("Category"));
        form.add(productCategoryField);
        form.add(new JLabel("Price"));
        form.add(productPriceField);
        form.add(new JLabel("Stock"));
        form.add(productStockField);
        form.add(addBtn);
        form.add(updateBtn);
        form.add(deleteBtn);
        form.add(refreshBtn);

        return form;
    }

    private JPanel buildCustomersTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));

        customerTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        customerTable.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) {
                return;
            }
            int row = customerTable.getSelectedRow();
            if (row >= 0) {
                customerIdField.setText(customerTableModel.getValueAt(row, 0).toString());
                customerNameField.setText(customerTableModel.getValueAt(row, 1).toString());
                customerPhoneField.setText(customerTableModel.getValueAt(row, 2).toString());
                customerEmailField.setText(customerTableModel.getValueAt(row, 3).toString());
            }
        });

        panel.add(new JScrollPane(customerTable), BorderLayout.CENTER);
        panel.add(buildCustomerForm(), BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildCustomerForm() {
        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        form.setBorder(BorderFactory.createTitledBorder("Manage Customers"));

        customerIdField.setEditable(false);

        JButton addBtn = new JButton("Add");
        addBtn.addActionListener(e -> handleAddCustomer());

        JButton updateBtn = new JButton("Update");
        updateBtn.addActionListener(e -> handleUpdateCustomer());

        JButton deleteBtn = new JButton("Delete");
        deleteBtn.addActionListener(e -> handleDeleteCustomer());

        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> refreshCustomers());

        form.add(new JLabel("ID"));
        form.add(customerIdField);
        form.add(new JLabel("Name"));
        form.add(customerNameField);
        form.add(new JLabel("Phone"));
        form.add(customerPhoneField);
        form.add(new JLabel("Email"));
        form.add(customerEmailField);
        form.add(addBtn);
        form.add(updateBtn);
        form.add(deleteBtn);
        form.add(refreshBtn);

        return form;
    }

    private JPanel buildOrdersTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        split.setResizeWeight(0.56);
        split.setTopComponent(new JScrollPane(orderTable));
        split.setBottomComponent(buildCreateOrderPanel());

        panel.add(split, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildCreateOrderPanel() {
        JPanel wrapper = new JPanel(new BorderLayout(8, 8));
        wrapper.setBorder(BorderFactory.createTitledBorder("Create Order"));

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT));
        controls.add(new JLabel("Customer"));
        controls.add(orderCustomerCombo);
        controls.add(new JLabel("Payment"));
        controls.add(paymentCombo);

        controls.add(new JLabel("Product ID"));
        controls.add(orderProductIdField);
        controls.add(new JLabel("Qty"));
        controls.add(orderQtyField);

        JButton addItemBtn = new JButton("Add Item");
        addItemBtn.addActionListener(e -> handleAddOrderItem());
        JButton clearCartBtn = new JButton("Clear Cart");
        clearCartBtn.addActionListener(e -> clearOrderCart());
        JButton placeOrderBtn = new JButton("Place Order");
        placeOrderBtn.addActionListener(e -> handlePlaceOrder());
        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> refreshOrders());

        controls.add(addItemBtn);
        controls.add(clearCartBtn);
        controls.add(placeOrderBtn);
        controls.add(refreshBtn);

        JSplitPane cartSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        cartSplit.setResizeWeight(0.50);
        cartSplit.setLeftComponent(new JScrollPane(orderProductTable));
        cartSplit.setRightComponent(new JScrollPane(orderCartTable));

        wrapper.add(controls, BorderLayout.NORTH);
        wrapper.add(cartSplit, BorderLayout.CENTER);
        return wrapper;
    }

    private JPanel buildCustomerBuyTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createTitledBorder("Customer Purchase"));

        buyCustomerCombo.addActionListener(e -> updateSelectedBuyCustomer());

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Registered Customer"));
        top.add(buyCustomerCombo);
        top.add(buyCustomerPhoneLabel);
        top.add(buyCustomerEmailLabel);

        JPanel middle = new JPanel(new FlowLayout(FlowLayout.LEFT));
        middle.add(new JLabel("Product"));
        middle.add(buyProductCombo);
        middle.add(new JLabel("Qty"));
        middle.add(buyQtyField);
        middle.add(new JLabel("Payment"));
        middle.add(buyPaymentCombo);

        JButton addBtn = new JButton("Add To Cart");
        addBtn.addActionListener(e -> handleCustomerAddToCart());
        JButton clearBtn = new JButton("Clear Cart");
        clearBtn.addActionListener(e -> clearBuyCart());
        JButton checkoutBtn = new JButton("Checkout");
        checkoutBtn.addActionListener(e -> handleCustomerCheckout());

        middle.add(addBtn);
        middle.add(clearBtn);
        middle.add(checkoutBtn);

        JPanel totalPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        totalPanel.add(new JLabel("Cart Total:"));
        totalPanel.add(buyTotalLabel);

        JPanel topWrapper = new JPanel();
        topWrapper.setLayout(new BoxLayout(topWrapper, BoxLayout.Y_AXIS));
        topWrapper.add(top);
        topWrapper.add(middle);

        panel.add(topWrapper, BorderLayout.NORTH);
        panel.add(new JScrollPane(buyCartTable), BorderLayout.CENTER);
        panel.add(totalPanel, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildReportsTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));

        JPanel metrics = new JPanel(new GridLayout(2, 2, 10, 10));
        metrics.add(buildMetricCard("Total Orders", totalOrdersLabel, ordersProgressBar));
        metrics.add(buildMetricCard("Items Sold", totalItemsLabel, itemsProgressBar));
        metrics.add(buildMetricCard("Total Revenue", totalRevenueLabel, revenueProgressBar));
        metrics.add(buildMetricCard("Average Order Value", avgOrderValueLabel, null));

        JPanel insights = new JPanel(new GridLayout(1, 2, 10, 10));
        insights.add(wrapInTitledPanel("Revenue by Payment", new JScrollPane(paymentReportTable)));
        insights.add(wrapInTitledPanel("Top Selling Products", new JScrollPane(topProductsTable)));

        JButton refreshBtn = new JButton("Refresh Report");
        refreshBtn.addActionListener(e -> refreshReport());
        JButton resetBtn = new JButton("Reset To Default");
        resetBtn.addActionListener(e -> handleResetData());

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actionPanel.add(resetBtn);
        actionPanel.add(refreshBtn);

        panel.add(metrics, BorderLayout.NORTH);
        panel.add(insights, BorderLayout.CENTER);
        panel.add(actionPanel, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildMetricCard(String title, JLabel valueLabel, JProgressBar progressBar) {
        JPanel card = new JPanel(new BorderLayout(0, 8));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(title),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));

        valueLabel.setHorizontalAlignment(SwingConstants.CENTER);
        valueLabel.setFont(valueLabel.getFont().deriveFont(22f));
        card.add(valueLabel, BorderLayout.CENTER);
        if (progressBar != null) {
            card.add(progressBar, BorderLayout.SOUTH);
        }
        return card;
    }

    private JPanel wrapInTitledPanel(String title, JScrollPane content) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder(title));
        panel.add(content, BorderLayout.CENTER);
        return panel;
    }

    private JProgressBar createReportBar(Color color) {
        JProgressBar bar = new JProgressBar(0, 100);
        bar.setStringPainted(true);
        bar.setForeground(color);
        bar.setValue(0);
        return bar;
    }

    private void refreshAll() {
        refreshProducts();
        refreshCustomers();
        refreshOrders();
        refreshOrderCartTable();
        refreshBuyCartTable();
        refreshReport();
    }

    private void refreshProducts() {
        List<Product> products = service.listProducts();
        reloadProductModel(products);
        reloadOrderProductModel(products);
        reloadBuyProductOptions(products);
    }

    private void reloadProductModel(List<Product> products) {
        productTableModel.setRowCount(0);
        for (Product p : products) {
            productTableModel.addRow(new Object[]{
                    p.getId(), p.getName(), p.getCategory(),
                    String.format("%.2f", p.getPrice()), p.getStock()
            });
        }
    }

    private void reloadOrderProductModel(List<Product> products) {
        orderProductTableModel.setRowCount(0);
        for (Product p : products) {
            orderProductTableModel.addRow(new Object[]{
                    p.getId(), p.getName(), p.getCategory(),
                    String.format("%.2f", p.getPrice()), p.getStock()
            });
        }
    }

    private void reloadBuyProductOptions(List<Product> products) {
        buyProductCombo.removeAllItems();
        for (Product product : products) {
            buyProductCombo.addItem(new ProductOption(product.getId(), product.getName(), product.getPrice()));
        }
    }

    private void refreshCustomers() {
        List<Customer> customers = service.listCustomers();
        customerTableModel.setRowCount(0);
        orderCustomerCombo.removeAllItems();
        buyCustomerCombo.removeAllItems();

        for (Customer c : customers) {
            customerTableModel.addRow(new Object[]{c.getId(), c.getName(), c.getPhone(), c.getEmail()});
            CustomerOption option = new CustomerOption(c.getId(), c.getName(), c.getPhone(), c.getEmail());
            orderCustomerCombo.addItem(option);
            buyCustomerCombo.addItem(option);
        }

        updateSelectedBuyCustomer();
    }

    private void refreshOrders() {
        List<Order> orders = service.listOrders();
        orderTableModel.setRowCount(0);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

        for (Order order : orders) {
            orderTableModel.addRow(new Object[]{
                    order.getId(),
                    order.getCustomerName(),
                    order.getItems().size(),
                    String.format("%.2f", order.getTotal()),
                    order.getPaymentMethod(),
                    order.getCreatedAt().format(formatter)
            });
        }
    }

    private void refreshReport() {
        SalesReport report = service.generateSalesReport();
        totalOrdersLabel.setText(String.valueOf(report.totalOrders()));
        totalItemsLabel.setText(String.valueOf(report.totalItemsSold()));
        totalRevenueLabel.setText(String.format("$%.2f", report.totalRevenue()));
        avgOrderValueLabel.setText(String.format("$%.2f", report.averageOrderValue()));
        ordersProgressBar.setValue(Math.min(report.totalOrders() * 10, 100));
        ordersProgressBar.setString(report.totalOrders() + " orders");
        itemsProgressBar.setValue(Math.min(report.totalItemsSold() * 5, 100));
        itemsProgressBar.setString(report.totalItemsSold() + " items");
        int revenueScore = report.totalRevenue() <= 0 ? 0 : Math.min((int) Math.round(report.totalRevenue()), 100);
        revenueProgressBar.setValue(revenueScore);
        revenueProgressBar.setString(String.format("$%.2f revenue", report.totalRevenue()));

        paymentReportTableModel.setRowCount(0);
        for (PaymentMethod method : PaymentMethod.values()) {
            double revenue = report.revenueByPaymentMethod().getOrDefault(method, 0.0);
            double share = report.totalRevenue() == 0 ? 0 : (revenue / report.totalRevenue()) * 100;
            paymentReportTableModel.addRow(new Object[]{
                    method.name(),
                    String.format("$%.2f", revenue),
                    String.format("%.1f%%", share)
            });
        }

        topProductsTableModel.setRowCount(0);
        for (ProductPerformance product : report.topProducts()) {
            topProductsTableModel.addRow(new Object[]{product.productName(), product.quantitySold()});
        }
    }

    private void handleAddProduct() {
        try {
            if (!verifyOwnerAccess()) {
                return;
            }
            Product product = service.addProduct(
                    productNameField.getText(),
                    productCategoryField.getText(),
                    parseDouble(productPriceField.getText(), "Price"),
                    parseInt(productStockField.getText(), "Stock")
            );
            refreshProducts();
            clearProductFields();
            showInfo("Product added: " + product.getName());
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void handleUpdateProduct() {
        try {
            int productId = parseInt(productIdField.getText(), "Product ID");
            service.updateProduct(
                    productId,
                    productNameField.getText(),
                    productCategoryField.getText(),
                    parseDouble(productPriceField.getText(), "Price"),
                    parseInt(productStockField.getText(), "Stock")
            );
            refreshProducts();
            clearProductFields();
            showInfo("Product updated.");
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void handleDeleteProduct() {
        try {
            int productId = parseInt(productIdField.getText(), "Product ID");
            service.deleteProduct(productId);
            refreshProducts();
            clearProductFields();
            showInfo("Product deleted.");
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void handleAddCustomer() {
        try {
            Customer customer = service.addCustomer(
                    customerNameField.getText(),
                    customerPhoneField.getText(),
                    customerEmailField.getText()
            );
            refreshCustomers();
            clearCustomerFields();
            showInfo("Customer added: " + customer.getName());
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void handleUpdateCustomer() {
        try {
            int customerId = parseInt(customerIdField.getText(), "Customer ID");
            service.updateCustomer(
                    customerId,
                    customerNameField.getText(),
                    customerPhoneField.getText(),
                    customerEmailField.getText()
            );
            refreshCustomers();
            clearCustomerFields();
            showInfo("Customer updated.");
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void handleDeleteCustomer() {
        try {
            int customerId = parseInt(customerIdField.getText(), "Customer ID");
            service.deleteCustomer(customerId);
            refreshCustomers();
            clearCustomerFields();
            showInfo("Customer deleted.");
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void handleAddOrderItem() {
        try {
            int productId = parseInt(orderProductIdField.getText(), "Product ID");
            int qty = parseInt(orderQtyField.getText(), "Quantity");
            if (qty <= 0) {
                throw new IllegalArgumentException("Quantity must be greater than 0");
            }

            Product product = findProduct(productId);
            cart.merge(productId, qty, Integer::sum);
            refreshOrderCartTable();
            showInfo("Added to cart: " + product.getName());
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void handlePlaceOrder() {
        try {
            if (cart.isEmpty()) {
                throw new IllegalArgumentException("Cart is empty");
            }
            CustomerOption selectedCustomer = (CustomerOption) orderCustomerCombo.getSelectedItem();
            if (selectedCustomer == null) {
                throw new IllegalArgumentException("No customer selected");
            }

            PaymentMethod paymentMethod = (PaymentMethod) paymentCombo.getSelectedItem();
            if (paymentMethod == null) {
                throw new IllegalArgumentException("No payment method selected");
            }

            Order order = service.placeOrder(selectedCustomer.id, paymentMethod, new LinkedHashMap<>(cart));
            clearOrderCart();
            refreshAll();
            showInfo("Order created (#" + order.getId() + ") total: $" + String.format("%.2f", order.getTotal()));
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void handleCustomerAddToCart() {
        try {
            ProductOption selectedProduct = (ProductOption) buyProductCombo.getSelectedItem();
            if (selectedProduct == null) {
                throw new IllegalArgumentException("No product selected");
            }

            int qty = parseInt(buyQtyField.getText(), "Quantity");
            if (qty <= 0) {
                throw new IllegalArgumentException("Quantity must be greater than 0");
            }

            buyCart.merge(selectedProduct.id, qty, Integer::sum);
            refreshBuyCartTable();
            showInfo("Added to cart: " + selectedProduct.name);
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void handleCustomerCheckout() {
        try {
            if (buyCart.isEmpty()) {
                throw new IllegalArgumentException("Cart is empty");
            }
            CustomerOption selectedCustomer = (CustomerOption) buyCustomerCombo.getSelectedItem();
            if (selectedCustomer == null) {
                throw new IllegalArgumentException("Only registered customers can checkout");
            }

            PaymentMethod paymentMethod = (PaymentMethod) buyPaymentCombo.getSelectedItem();
            if (paymentMethod == null) {
                throw new IllegalArgumentException("No payment method selected");
            }

            Order order = service.customerBuy(
                    selectedCustomer.id,
                    paymentMethod,
                    new LinkedHashMap<>(buyCart)
            );

            clearBuyCart();
            refreshAll();
            showInfo("Purchase successful. Order #" + order.getId() + " total: $" + String.format("%.2f", order.getTotal()));
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void handleResetData() {
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "This will erase all current products, customers, and orders and load defaults. Continue?",
                "Confirm Reset",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            service.resetToDefaultData();
            clearOrderCart();
            clearBuyCart();
            clearProductFields();
            clearCustomerFields();
            clearBuyCustomerFields();
            refreshAll();
            showInfo("Data reset to default.");
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private Product findProduct(int productId) {
        return service.listProducts().stream()
                .filter(p -> p.getId() == productId)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Product not found: " + productId));
    }

    private void refreshOrderCartTable() {
        orderCartTableModel.setRowCount(0);
        List<Product> products = service.listProducts();

        for (Map.Entry<Integer, Integer> entry : cart.entrySet()) {
            Product product = products.stream().filter(p -> p.getId() == entry.getKey()).findFirst().orElse(null);
            if (product == null) {
                continue;
            }

            double lineTotal = product.getPrice() * entry.getValue();
            orderCartTableModel.addRow(new Object[]{
                    product.getId(),
                    product.getName(),
                    entry.getValue(),
                    String.format("%.2f", product.getPrice()),
                    String.format("%.2f", lineTotal)
            });
        }
    }

    private void refreshBuyCartTable() {
        buyCartTableModel.setRowCount(0);
        List<Product> products = service.listProducts();
        double total = 0;

        for (Map.Entry<Integer, Integer> entry : buyCart.entrySet()) {
            Product product = products.stream().filter(p -> p.getId() == entry.getKey()).findFirst().orElse(null);
            if (product == null) {
                continue;
            }

            double lineTotal = product.getPrice() * entry.getValue();
            total += lineTotal;
            buyCartTableModel.addRow(new Object[]{
                    product.getId(),
                    product.getName(),
                    entry.getValue(),
                    String.format("%.2f", product.getPrice()),
                    String.format("%.2f", lineTotal)
            });
        }

        buyTotalLabel.setText(String.format("$%.2f", total));
    }

    private void clearOrderCart() {
        cart.clear();
        refreshOrderCartTable();
    }

    private void clearBuyCart() {
        buyCart.clear();
        refreshBuyCartTable();
    }

    private void clearProductFields() {
        productIdField.setText("");
        productNameField.setText("");
        productCategoryField.setText("");
        productPriceField.setText("");
        productStockField.setText("");
    }

    private void clearCustomerFields() {
        customerIdField.setText("");
        customerNameField.setText("");
        customerPhoneField.setText("");
        customerEmailField.setText("");
    }

    private void clearBuyCustomerFields() {
        buyQtyField.setText("");
        if (buyCustomerCombo.getItemCount() > 0) {
            buyCustomerCombo.setSelectedIndex(0);
        }
        updateSelectedBuyCustomer();
    }

    private void updateSelectedBuyCustomer() {
        CustomerOption selectedCustomer = (CustomerOption) buyCustomerCombo.getSelectedItem();
        if (selectedCustomer == null) {
            buyCustomerPhoneLabel.setText("Phone: -");
            buyCustomerEmailLabel.setText("Email: -");
            return;
        }
        buyCustomerPhoneLabel.setText("Phone: " + selectedCustomer.phone);
        buyCustomerEmailLabel.setText("Email: " + selectedCustomer.email);
    }

    private boolean verifyOwnerAccess() {
        JPasswordField passwordField = new JPasswordField();
        int option = JOptionPane.showConfirmDialog(
                this,
                passwordField,
                "Enter owner PIN to add products",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );
        if (option != JOptionPane.OK_OPTION) {
            return false;
        }

        String submittedPin = new String(passwordField.getPassword());
        if (!ownerPin.equals(submittedPin)) {
            showError("Only the store owner can add products.");
            return false;
        }
        return true;
    }

    private int parseInt(String value, String fieldName) {
        try {
            return Integer.parseInt(value.trim());
        } catch (Exception e) {
            throw new IllegalArgumentException(fieldName + " must be a valid integer");
        }
    }

    private double parseDouble(String value, String fieldName) {
        try {
            return Double.parseDouble(value.trim());
        } catch (Exception e) {
            throw new IllegalArgumentException(fieldName + " must be a valid number");
        }
    }

    private void showInfo(String message) {
        JOptionPane.showMessageDialog(this, message, "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private static class CustomerOption {
        private final int id;
        private final String name;
        private final String phone;
        private final String email;

        private CustomerOption(int id, String name, String phone, String email) {
            this.id = id;
            this.name = name;
            this.phone = phone;
            this.email = email;
        }

        @Override
        public String toString() {
            return id + " - " + name;
        }
    }

    private static class ProductOption {
        private final int id;
        private final String name;
        private final double price;

        private ProductOption(int id, String name, double price) {
            this.id = id;
            this.name = name;
            this.price = price;
        }

        @Override
        public String toString() {
            return String.format("%s ($%.2f)", name, price);
        }
    }
}
