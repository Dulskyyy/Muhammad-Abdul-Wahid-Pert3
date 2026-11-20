package courtculture2;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.geom.RoundRectangle2D;
import java.io.File;
import java.io.InputStream;
import java.sql.Connection;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.sql.DataSource;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.view.JasperViewer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Component;

@Component
public class CourtCultureFrame extends JFrame {

    private final ProductRepository productRepository;
    private final DataSource dataSource;

    private JTable productTable;
    private DefaultTableModel tableModel;
    private JTextField txtId, txtName, txtPrice, txtStock, txtSearch;
    private JComboBox<String> cbCategory;
    private JLabel lblTotalCart, lblItemCount, lblTotalProducts;

    private List<Product> productList = new ArrayList<>();
    private double cartTotal = 0;
    private int cartItems = 0;

    private final Color BG_MAIN = new Color(241, 245, 249);
    private final Color BG_HEADER = new Color(15, 23, 42);
    private final Color ACCENT_ORANGE = new Color(234, 88, 12);
    private final Color CARD_BG = Color.WHITE;
    private final Color BORDER_COLOR = new Color(226, 232, 240);
    private final Color TEXT_PRIMARY = new Color(15, 23, 42);
    private final Color TEXT_MUTED = new Color(100, 116, 139);
    private final Color BTN_GREEN = new Color(22, 163, 74);
    private final Color BTN_RED = new Color(220, 38, 38);
    private final Color BTN_BLUE = new Color(37, 99, 235);

    @Autowired
    public CourtCultureFrame(ProductRepository productRepository, DataSource dataSource) {
        this.productRepository = productRepository;
        this.dataSource = dataSource;

        setTitle("Court Culture 2 — Basketball Store Management (Maven + Spring)");
        setSize(1100, 680);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_MAIN);
        setLayout(new BorderLayout());

        // 1. TOP NAVBAR
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(BG_HEADER);
        headerPanel.setBorder(new EmptyBorder(18, 28, 18, 28));

        JPanel brandPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        brandPanel.setOpaque(false);

        JLabel badgeIcon = new JLabel(" CC ");
        badgeIcon.setFont(new Font("Segoe UI", Font.BOLD, 16));
        badgeIcon.setForeground(Color.WHITE);
        badgeIcon.setBackground(ACCENT_ORANGE);
        badgeIcon.setOpaque(true);
        badgeIcon.setBorder(new EmptyBorder(4, 8, 4, 8));

        JPanel titleGroup = new JPanel(new GridLayout(2, 1));
        titleGroup.setOpaque(false);
        JLabel lblTitle = new JLabel("COURT CULTURE");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTitle.setForeground(Color.WHITE);

        JLabel lblSub = new JLabel("Inventory & Point of Sale System • Maven + Spring JDBC");
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSub.setForeground(new Color(148, 163, 184));

        titleGroup.add(lblTitle);
        titleGroup.add(lblSub);
        brandPanel.add(badgeIcon);
        brandPanel.add(titleGroup);
        headerPanel.add(brandPanel, BorderLayout.WEST);

        JPanel searchWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        searchWrap.setOpaque(false);

        txtSearch = new JTextField(20);
        txtSearch.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtSearch.setBackground(new Color(30, 41, 59));
        txtSearch.setForeground(Color.WHITE);
        txtSearch.setCaretColor(Color.WHITE);
        txtSearch.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(51, 65, 85), 1, true),
                new EmptyBorder(7, 12, 7, 12)
        ));
        txtSearch.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                filterTable(txtSearch.getText().trim().toLowerCase());
            }
        });

        JLabel lblSearchIcon = new JLabel("Cari:");
        lblSearchIcon.setForeground(new Color(203, 213, 225));
        lblSearchIcon.setFont(new Font("Segoe UI", Font.BOLD, 13));

        searchWrap.add(lblSearchIcon);
        searchWrap.add(txtSearch);
        headerPanel.add(searchWrap, BorderLayout.EAST);
        add(headerPanel, BorderLayout.NORTH);

        // 2. CENTER WORKSPACE
        JPanel workspace = new JPanel(new BorderLayout(20, 0));
        workspace.setBackground(BG_MAIN);
        workspace.setBorder(new EmptyBorder(20, 24, 20, 24));

        RoundedPanel formCard = new RoundedPanel(16, CARD_BG);
        formCard.setLayout(new BorderLayout());
        formCard.setPreferredSize(new Dimension(340, 0));
        formCard.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel lblFormTitle = new JLabel("Tambah / Kelola Produk");
        lblFormTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblFormTitle.setForeground(TEXT_PRIMARY);
        lblFormTitle.setBorder(new EmptyBorder(0, 0, 14, 0));
        formCard.add(lblFormTitle, BorderLayout.NORTH);

        JPanel inputGrid = new JPanel(new GridLayout(10, 1, 0, 4));
        inputGrid.setOpaque(false);

        txtId = createModernInput();
        txtName = createModernInput();
        txtPrice = createModernInput();
        txtStock = createModernInput();

        String[] categories = {"Footwear", "Apparel", "Basketballs", "Accessories"};
        cbCategory = new JComboBox<>(categories);
        cbCategory.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cbCategory.setBackground(Color.WHITE);

        inputGrid.add(createLabel("ID Produk (Misal: CC-005)"));
        inputGrid.add(txtId);
        inputGrid.add(createLabel("Nama Produk"));
        inputGrid.add(txtName);
        inputGrid.add(createLabel("Kategori"));
        inputGrid.add(cbCategory);
        inputGrid.add(createLabel("Harga Satuan (Rp)"));
        inputGrid.add(txtPrice);
        inputGrid.add(createLabel("Stok Awal"));
        inputGrid.add(txtStock);
        formCard.add(inputGrid, BorderLayout.CENTER);

        JPanel actionGrid = new JPanel(new GridLayout(1, 2, 10, 0));
        actionGrid.setOpaque(false);
        actionGrid.setBorder(new EmptyBorder(18, 0, 0, 0));

        JButton btnAdd = createModernButton("+ Simpan", BTN_GREEN);
        btnAdd.addActionListener(this::addProduct);

        JButton btnDelete = createModernButton("Hapus", BTN_RED);
        btnDelete.addActionListener(this::deleteProduct);

        actionGrid.add(btnAdd);
        actionGrid.add(btnDelete);
        formCard.add(actionGrid, BorderLayout.SOUTH);
        workspace.add(formCard, BorderLayout.WEST);

        RoundedPanel tableCard = new RoundedPanel(16, CARD_BG);
        tableCard.setLayout(new BorderLayout());
        tableCard.setBorder(new EmptyBorder(18, 20, 18, 20));

        JPanel tableTopBar = new JPanel(new BorderLayout());
        tableTopBar.setOpaque(false);
        tableTopBar.setBorder(new EmptyBorder(0, 0, 12, 0));

        JLabel lblCatalog = new JLabel("Katalog Produk");
        lblCatalog.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblCatalog.setForeground(TEXT_PRIMARY);

        lblTotalProducts = new JLabel("0 produk terdaftar");
        lblTotalProducts.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblTotalProducts.setForeground(TEXT_MUTED);

        tableTopBar.add(lblCatalog, BorderLayout.WEST);
        tableTopBar.add(lblTotalProducts, BorderLayout.EAST);
        tableCard.add(tableTopBar, BorderLayout.NORTH);

        String[] columns = {"ID", "Nama Produk", "Kategori", "Harga (IDR)", "Stok"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        productTable = new JTable(tableModel);
        applyTableStyling(productTable);

        JScrollPane scrollPane = new JScrollPane(productTable);
        scrollPane.setBorder(new LineBorder(BORDER_COLOR, 1));
        scrollPane.getViewport().setBackground(Color.WHITE);
        tableCard.add(scrollPane, BorderLayout.CENTER);

        workspace.add(tableCard, BorderLayout.CENTER);
        add(workspace, BorderLayout.CENTER);

        // 3. BOTTOM CHECKOUT & REPORT BAR
        JPanel bottomBar = new JPanel(new BorderLayout());
        bottomBar.setBackground(CARD_BG);
        bottomBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_COLOR),
                new EmptyBorder(14, 28, 14, 28)
        ));

        JPanel cartButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        cartButtons.setOpaque(false);

        JButton btnBuy = createModernButton("+ Masukkan Keranjang", ACCENT_ORANGE);
        btnBuy.addActionListener(this::addToCart);

        JButton btnCheckout = createModernButton("Checkout Sekarang", BG_HEADER);
        btnCheckout.addActionListener(this::checkoutCart);

        JButton btnCetakPdf = createModernButton("Cetak Laporan PDF", BTN_BLUE);
        btnCetakPdf.addActionListener(this::cetakLaporanPdf);

        cartButtons.add(btnBuy);
        cartButtons.add(btnCheckout);
        cartButtons.add(btnCetakPdf);
        bottomBar.add(cartButtons, BorderLayout.WEST);

        JPanel totalInfo = new JPanel(new GridLayout(2, 1));
        totalInfo.setOpaque(false);

        lblItemCount = new JLabel("Keranjang: 0 item", SwingConstants.RIGHT);
        lblItemCount.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblItemCount.setForeground(TEXT_MUTED);

        lblTotalCart = new JLabel("Total: Rp 0", SwingConstants.RIGHT);
        lblTotalCart.setFont(new Font("Segoe UI", Font.BOLD, 19));
        lblTotalCart.setForeground(ACCENT_ORANGE);

        totalInfo.add(lblItemCount);
        totalInfo.add(lblTotalCart);
        bottomBar.add(totalInfo, BorderLayout.EAST);
        add(bottomBar, BorderLayout.SOUTH);

        loadDataFromDatabase();
    }

    private JLabel createLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(new Color(71, 85, 105));
        return lbl;
    }

    private JTextField createModernInput() {
        JTextField field = new JTextField();
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(203, 213, 225), 1, true),
                new EmptyBorder(6, 10, 6, 10)
        ));
        return field;
    }

    private JButton createModernButton(String text, Color bgColor) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setBackground(bgColor);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(btn.getPreferredSize().width + 24, 38));
        return btn;
    }

    private void applyTableStyling(JTable table) {
        table.setRowHeight(36);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setShowVerticalLines(false);
        table.setGridColor(new Color(241, 245, 249));
        table.setSelectionBackground(new Color(255, 237, 213));
        table.setSelectionForeground(TEXT_PRIMARY);

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setBackground(new Color(248, 250, 252));
        header.setForeground(new Color(51, 65, 85));
        header.setPreferredSize(new Dimension(0, 38));

        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer() {
            @Override
            public java.awt.Component getTableCellRendererComponent(JTable tbl, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
                java.awt.Component c = super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, col);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(248, 250, 252));
                }
                setBorder(new EmptyBorder(0, 12, 0, 12));
                setForeground(TEXT_PRIMARY);

                if (col == 0) {
                    setHorizontalAlignment(SwingConstants.CENTER);
                    setFont(new Font("Segoe UI", Font.BOLD, 12));
                } else if (col == 3) {
                    setHorizontalAlignment(SwingConstants.RIGHT);
                    setFont(new Font("Segoe UI", Font.BOLD, 13));
                } else if (col == 4) {
                    setHorizontalAlignment(SwingConstants.CENTER);
                    int stok = Integer.parseInt(value.toString());
                    setForeground(stok <= 5 ? BTN_RED : BTN_GREEN);
                    setFont(new Font("Segoe UI", Font.BOLD, 13));
                } else {
                    setHorizontalAlignment(SwingConstants.LEFT);
                }
                return c;
            }
        };

        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(cellRenderer);
        }

        table.getColumnModel().getColumn(0).setPreferredWidth(80);
        table.getColumnModel().getColumn(1).setPreferredWidth(240);
        table.getColumnModel().getColumn(2).setPreferredWidth(120);
        table.getColumnModel().getColumn(3).setPreferredWidth(140);
        table.getColumnModel().getColumn(4).setPreferredWidth(70);
    }

    private static class RoundedPanel extends JPanel {
        private final int radius;
        private final Color bgColor;

        public RoundedPanel(int radius, Color bgColor) {
            this.radius = radius;
            this.bgColor = bgColor;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(bgColor);
            g2.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, radius, radius));
            g2.setColor(new Color(226, 232, 240));
            g2.draw(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, radius, radius));
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private void loadDataFromDatabase() {
        tableModel.setRowCount(0);
        try {
            productList = productRepository.findAll();
            for (Product p : productList) {
                tableModel.addRow(new Object[]{
                    p.getId(),
                    p.getName(),
                    p.getCategory(),
                    formatRupiah(p.getPrice()),
                    p.getStock()
                });
            }
            lblTotalProducts.setText(productList.size() + " produk terdaftar");
        } catch (DataAccessException e) {
            JOptionPane.showMessageDialog(this, "Gagal load data: " + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void filterTable(String keyword) {
        tableModel.setRowCount(0);
        int count = 0;
        for (Product p : productList) {
            if (p.getName().toLowerCase().contains(keyword)
                    || p.getId().toLowerCase().contains(keyword)
                    || p.getCategory().toLowerCase().contains(keyword)) {
                tableModel.addRow(new Object[]{
                    p.getId(),
                    p.getName(),
                    p.getCategory(),
                    formatRupiah(p.getPrice()),
                    p.getStock()
                });
                count++;
            }
        }
        lblTotalProducts.setText(count + " produk ditampilkan");
    }

    private void addProduct(ActionEvent e) {
        try {
            String id = txtId.getText().trim();
            String name = txtName.getText().trim();
            String category = (String) cbCategory.getSelectedItem();
            double price = Double.parseDouble(txtPrice.getText().trim());
            int stock = Integer.parseInt(txtStock.getText().trim());

            if (id.isEmpty() || name.isEmpty()) {
                JOptionPane.showMessageDialog(this, "ID dan Nama produk wajib diisi!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            productRepository.save(new Product(id, name, category, price, stock));
            loadDataFromDatabase();

            txtId.setText("");
            txtName.setText("");
            txtPrice.setText("");
            txtStock.setText("");

            JOptionPane.showMessageDialog(this, "Produk berhasil disimpan!");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Harga dan Stok harus berupa angka valid!", "Input Error", JOptionPane.WARNING_MESSAGE);
        } catch (DataAccessException ex) {
            JOptionPane.showMessageDialog(this, "Gagal simpan ke Database: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteProduct(ActionEvent e) {
        int selectedRow = productTable.getSelectedRow();
        if (selectedRow >= 0) {
            String productId = (String) tableModel.getValueAt(selectedRow, 0);
            int confirm = JOptionPane.showConfirmDialog(this, "Hapus produk " + productId + " dari database?", "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                try {
                    productRepository.deleteById(productId);
                    loadDataFromDatabase();
                    JOptionPane.showMessageDialog(this, "Produk berhasil dihapus!");
                } catch (DataAccessException ex) {
                    JOptionPane.showMessageDialog(this, "Gagal hapus data: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        } else {
            JOptionPane.showMessageDialog(this, "Pilih baris produk terlebih dahulu!", "Peringatan", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void addToCart(ActionEvent e) {
        int selectedRow = productTable.getSelectedRow();
        if (selectedRow >= 0) {
            String selectedId = (String) tableModel.getValueAt(selectedRow, 0);
            Product p = productList.stream()
                    .filter(item -> item.getId().equals(selectedId))
                    .findFirst()
                    .orElse(null);

            if (p != null && p.getStock() > 0) {
                try {
                    productRepository.updateStock(p.getId(), p.getStock() - 1);
                    cartTotal += p.getPrice();
                    cartItems++;
                    lblItemCount.setText("Keranjang: " + cartItems + " item");
                    lblTotalCart.setText("Total: " + formatRupiah(cartTotal));
                    loadDataFromDatabase();
                    if (!txtSearch.getText().trim().isEmpty()) {
                        filterTable(txtSearch.getText().trim().toLowerCase());
                    }
                } catch (DataAccessException ex) {
                    JOptionPane.showMessageDialog(this, "Gagal update stok: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
                }
            } else {
                JOptionPane.showMessageDialog(this, "Stok produk habis!", "Stok Kosong", JOptionPane.WARNING_MESSAGE);
            }
        } else {
            JOptionPane.showMessageDialog(this, "Pilih produk dari tabel dulu!", "Informasi", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void checkoutCart(ActionEvent e) {
        if (cartItems == 0) {
            JOptionPane.showMessageDialog(this, "Keranjang masih kosong!", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        JOptionPane.showMessageDialog(this,
                "Checkout Berhasil!\nTotal Item: " + cartItems + " pcs\nTotal Bayar: " + formatRupiah(cartTotal),
                "Transaksi Selesai", JOptionPane.INFORMATION_MESSAGE);
        cartTotal = 0;
        cartItems = 0;
        lblItemCount.setText("Keranjang: 0 item");
        lblTotalCart.setText("Total: Rp 0");
    }

    private void cetakLaporanPdf(ActionEvent e) {
        try (Connection conn = dataSource.getConnection()) {
            InputStream reportStream = getClass().getResourceAsStream("/LaporanCourtCulture.jrxml");
            if (reportStream == null) {
                JOptionPane.showMessageDialog(this,
                        "File LaporanCourtCulture.jrxml tidak ditemukan di folder src/main/resources!",
                        "File Tidak Ditemukan", JOptionPane.ERROR_MESSAGE);
                return;
            }

            JasperReport jasperReport = JasperCompileManager.compileReport(reportStream);
            JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, null, conn);

            // Tampilkan jendela Preview JasperViewer
            JasperViewer.viewReport(jasperPrint, false);

            // Export otomatis ke file PDF dan buka hasilnya
            String pdfPath = "Laporan_CourtCulture.pdf";
            JasperExportManager.exportReportToPdfFile(jasperPrint, pdfPath);

            File pdfFile = new File(pdfPath);
            if (pdfFile.exists() && Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(pdfFile);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Gagal memproses laporan: " + ex.getMessage(),
                    "Report Error", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }

    private String formatRupiah(double amount) {
        NumberFormat formatter = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
        return formatter.format(amount);
    }
}