import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.*;

class Book {
    int id;
    String name;
    String author;
    boolean available;

    public Book(int id, String name, String author, boolean available) {
        this.id = id;
        this.name = name;
        this.author = author;
        this.available = available;
    }
}

public class LibraryManagementSystem extends JFrame {

    private ArrayList<Book> bookList = new ArrayList<>();
    private HashMap<Integer, Book> hashTable = new HashMap<>();
    private DefaultTableModel tableModel;

    public LibraryManagementSystem() {

        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
        } catch (Exception ignored) {}

        setTitle("Library Management System");
        setSize(1100, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // ---------- HEADER ----------
        JPanel header = new JPanel();
        header.setBackground(new Color(30, 70, 140));
        JLabel title = new JLabel("Library Management System");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        header.add(title);
        add(header, BorderLayout.NORTH);

        // ---------- TABLE ----------
        tableModel = new DefaultTableModel(new String[]{"ID", "Name", "Author", "Available"}, 0);
        JTable table = new JTable(tableModel);
        table.setRowHeight(28);

        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(JLabel.CENTER);
        table.getColumnModel().getColumn(0).setCellRenderer(center);
        table.getColumnModel().getColumn(3).setCellRenderer(center);

        add(new JScrollPane(table), BorderLayout.CENTER);

        // ---------- BUTTON PANEL ----------
        JPanel side = new JPanel(new GridLayout(10, 1, 10, 10));
        side.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JButton addBtn = modernButton("Add Book");
        JButton deleteBtn = modernButton("Delete Book");
        JButton searchIdBtn = modernButton("Search by ID");
        JButton searchNameBtn = modernButton("Search by Name");
        JButton searchAuthorBtn = modernButton("Search by Author");
        JButton multiSearchBtn = modernButton("Multi-Criteria Search");
        JButton updateBtn = modernButton("Update Availability");
        JButton refreshBtn = modernButton("Refresh");
        JButton exitBtn = modernButton("Exit");

        side.add(addBtn);
        side.add(deleteBtn);
        side.add(searchIdBtn);
        side.add(searchNameBtn);
        side.add(searchAuthorBtn);
        side.add(multiSearchBtn);
        side.add(updateBtn);
        side.add(refreshBtn);
        side.add(exitBtn);

        add(side, BorderLayout.EAST);

        // ---------- ACTIONS ----------
        addBtn.addActionListener(e -> addBook());
        deleteBtn.addActionListener(e -> deleteBook());
        searchIdBtn.addActionListener(e -> searchById());
        searchNameBtn.addActionListener(e -> searchByName());
        searchAuthorBtn.addActionListener(e -> searchByAuthor());
        multiSearchBtn.addActionListener(e -> multiCriteriaSearch());
        updateBtn.addActionListener(e -> updateAvailability());
        refreshBtn.addActionListener(e -> refreshTable());
        exitBtn.addActionListener(e -> System.exit(0));

        setVisible(true);
    }

    private JButton modernButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setBackground(new Color(200, 225, 255));
        btn.setBorder(BorderFactory.createLineBorder(new Color(30, 70, 140), 2));
        return btn;
    }

    // ---------------- FUNCTIONALITY ----------------

    private void addBook() {
        try {
            int id = Integer.parseInt(JOptionPane.showInputDialog("Enter Book ID:"));
            String name = JOptionPane.showInputDialog("Enter Book Name:");
            String author = JOptionPane.showInputDialog("Enter Author:");
            boolean available = JOptionPane.showConfirmDialog(this, "Is Available?") == 0;

            Book book = new Book(id, name, author, available);
            bookList.add(book);
            hashTable.put(id, book);
            refreshTable();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Invalid input!");
        }
    }

    private void deleteBook() {
        try {
            int id = Integer.parseInt(JOptionPane.showInputDialog("Enter Book ID:"));
            Book book = hashTable.remove(id);
            if (book != null) {
                bookList.remove(book);
                refreshTable();
            } else {
                JOptionPane.showMessageDialog(this, "Book not found!");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Invalid ID!");
        }
    }

    private void searchById() {
        try {
            int id = Integer.parseInt(JOptionPane.showInputDialog("Enter Book ID:"));
            Book b = hashTable.get(id);
            if (b != null) {
                showSingleBook(b);
            } else {
                JOptionPane.showMessageDialog(this, "Book not found!");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Invalid ID!");
        }
    }

    // ✅ Case-insensitive + partial search
    private void searchByName() {
        String key = JOptionPane.showInputDialog("Enter Book Name:");
        filterTable(b -> b.name.toLowerCase().contains(key.toLowerCase()));
    }

    // ✅ Search by Author (NEW)
    private void searchByAuthor() {
        String key = JOptionPane.showInputDialog("Enter Author Name:");
        filterTable(b -> b.author.toLowerCase().contains(key.toLowerCase()));
    }

    // ✅ Multi-criteria search (Author + Availability)
    private void multiCriteriaSearch() {
        String author = JOptionPane.showInputDialog("Enter Author (leave blank if not needed):");

        String[] options = {"Any", "Available", "Not Available"};
        int choice = JOptionPane.showOptionDialog(
                this, "Select Availability:", "Availability",
                JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE,
                null, options, options[0]);

        filterTable(b -> {
            boolean authorMatch = author == null || author.isEmpty()
                    || b.author.toLowerCase().contains(author.toLowerCase());

            boolean availabilityMatch =
                    choice == 0 ||
                            (choice == 1 && b.available) ||
                            (choice == 2 && !b.available);

            return authorMatch && availabilityMatch;
        });
    }

    private void updateAvailability() {
        try {
            int id = Integer.parseInt(JOptionPane.showInputDialog("Enter Book ID:"));
            Book b = hashTable.get(id);
            if (b != null) {
                b.available = !b.available;
                refreshTable();
            } else {
                JOptionPane.showMessageDialog(this, "Book not found!");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Invalid ID!");
        }
    }

    // ---------- HELPERS ----------
    private void showSingleBook(Book b) {
        JOptionPane.showMessageDialog(this,
                "ID: " + b.id +
                        "\nName: " + b.name +
                        "\nAuthor: " + b.author +
                        "\nAvailable: " + (b.available ? "Yes" : "No"));
    }

    private void filterTable(java.util.function.Predicate<Book> condition) {
        tableModel.setRowCount(0);
        for (Book b : bookList) {
            if (condition.test(b)) {
                tableModel.addRow(new Object[]{
                        b.id, b.name, b.author, b.available ? "Yes" : "No"
                });
            }
        }
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        for (Book b : bookList) {
            tableModel.addRow(new Object[]{
                    b.id, b.name, b.author, b.available ? "Yes" : "No"
            });
        }
    }

    public static void main(String[] args) {
        new LibraryManagementSystem();
    }
}
