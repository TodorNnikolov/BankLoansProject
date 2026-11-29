import java.awt.BorderLayout;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.io.FileInputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.*;
import java.util.Properties;
import java.util.Vector;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableModel;

// Курсова работа: Система за управление на банкови кредити.
// Тодор Николов - 24180039 - 1971

public class BankLoansApp {
    JScrollPane scrollPane;
    JTable table;
    JLabel statusLabel = new JLabel("Свързване с базата данни...");
    String connectionUrl = "jdbc:sqlserver://localhost;instanceName=SQLEXPRESS;"
            + "databaseName=BankLoansDB;encrypt=true;trustServerCertificate=true;loginTimeout=5;";
    Properties config = new Properties();

    // Зареждане на съществуващите настройки за връзка.
    public BankLoansApp() {
        try (FileInputStream input = new FileInputStream("db.properties")) {
            config.load(input);
            connectionUrl = config.getProperty("url", connectionUrl);
        } catch (IOException ex) {
            // Използват се стандартните параметри за локалната база.
        }
    }

    private Connection getConnection() throws SQLException {
        Properties credentials = new Properties();
        if (Boolean.parseBoolean(config.getProperty("integratedSecurity", "true"))) {
            credentials.setProperty("integratedSecurity", "true");
        } else {
            credentials.setProperty("user", config.getProperty("user", ""));
            credentials.setProperty("password", config.getProperty("password", ""));
        }
        return DriverManager.getConnection(connectionUrl, credentials);
    }

    // Създаване на менюто на приложението.
    public JMenuBar createMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        JMenu menu;
        JMenuItem menuItem;
        // Първо меню – Файл.
        menu = new JMenu("Файл");
        menu.setMnemonic(KeyEvent.VK_F);
        menuItem = new JMenuItem("Изход", KeyEvent.VK_X);
        menuItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) { System.exit(0); }
        });
        menu.add(menuItem);
        menuBar.add(menu);
        // Второ меню – Данни.
        menu = new JMenu("Данни");
        menu.setMnemonic(KeyEvent.VK_D);
        menuItem = new JMenuItem("Добавяне на кредит", KeyEvent.VK_N);
        menuItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) { createNew(); }
        });
        menu.add(menuItem);
        menuItem = new JMenuItem("Изтриване на кредит", KeyEvent.VK_D);
        menuItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) { deleteRow(); }
        });
        menu.add(menuItem);
        menuItem = new JMenuItem("Обновяване на таблицата", KeyEvent.VK_R);
        menuItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) { refreshTable(); }
        });
        menu.add(menuItem);
        // Допълнително условие – редактиране на запис.
        menuItem = new JMenuItem("Редактиране на кредит", KeyEvent.VK_E);
        menuItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) { editRow(); }
        });
        menu.add(menuItem);
        menuBar.add(menu);
        return menuBar;
    }

    // Създаване на панел с таблицата и бутони за бърз достъп.
    public Container createContentPane() {
        JPanel contentPane = new JPanel(new BorderLayout(0, 12));
        contentPane.setBorder(BorderFactory.createEmptyBorder(16, 16, 12, 16));

        JPanel top = new JPanel(new BorderLayout(0, 12));
        JLabel title = new JLabel("Регистър на банковите кредити");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 22f));
        top.add(title, BorderLayout.NORTH);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        addButton(buttons, "Добави", new ActionListener() {
            public void actionPerformed(ActionEvent e) { createNew(); }
        });
        addButton(buttons, "Редактирай", new ActionListener() {
            public void actionPerformed(ActionEvent e) { editRow(); }
        });
        addButton(buttons, "Изтрий", new ActionListener() {
            public void actionPerformed(ActionEvent e) { deleteRow(); }
        });
        addButton(buttons, "Обнови", new ActionListener() {
            public void actionPerformed(ActionEvent e) { refreshTable(); }
        });
        top.add(buttons, BorderLayout.SOUTH);

        table = new JTable(selectData());
        table.setPreferredScrollableViewportSize(new Dimension(1000, 350));
        table.setFillsViewportHeight(true);
        table.setAutoCreateRowSorter(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(27);
        table.getTableHeader().setReorderingAllowed(false);
        table.getColumnModel().getColumn(0).setPreferredWidth(45);
        table.getColumnModel().getColumn(1).setPreferredWidth(160);
        scrollPane = new JScrollPane(table);

        contentPane.add(top, BorderLayout.NORTH);
        contentPane.add(scrollPane, BorderLayout.CENTER);
        contentPane.add(statusLabel, BorderLayout.SOUTH);
        return contentPane;
    }

    private void addButton(JPanel panel, String text, ActionListener listener) {
        JButton button = new JButton(text);
        button.addActionListener(listener);
        panel.add(button);
    }

    // SELECT – извличане на данни от таблицата Loans.
    private TableModel selectData() {
        Vector<String> columnNames = new Vector<>();
        columnNames.add("ID");
        columnNames.add("Клиент");
        columnNames.add("Вид кредит");
        columnNames.add("Сума (EUR)");
        columnNames.add("Лихва (%)");
        columnNames.add("Срок (месеци)");
        columnNames.add("Статус");
        Vector<Vector<Object>> data = new Vector<>();
        // Стъпки 1 и 2: Създаване на връзка и Statement.
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            // Стъпка 3: Изпълнение на SQL заявка.
            String strSelect = "SELECT * FROM dbo.Loans ORDER BY LoanID";
            try (ResultSet rset = stmt.executeQuery(strSelect)) {
                // Стъпка 4: Обработване на всеки ред от ResultSet.
                while (rset.next()) {
                    Vector<Object> currentRow = new Vector<>();
                    currentRow.add(rset.getInt("LoanID"));
                    currentRow.add(rset.getString("ClientName"));
                    currentRow.add(rset.getString("LoanType"));
                    currentRow.add(rset.getBigDecimal("Amount"));
                    currentRow.add(rset.getBigDecimal("InterestRate"));
                    currentRow.add(rset.getInt("TermMonths"));
                    currentRow.add(rset.getString("Status"));
                    data.add(currentRow);
                }
            }
            statusLabel.setText("Успешна връзка | Брой кредити: " + data.size());
        } catch (SQLException ex) {
            statusLabel.setText("Грешка при връзка или SQL операция");
            JOptionPane.showMessageDialog(scrollPane, ex.toString());
            // При грешка запазваме старите данни, ако таблицата вече съществува.
            if (table != null) return table.getModel();
            data.clear();
        }
        // Стъпка 5: Ресурсите се затварят автоматично.
        return new DefaultTableModel(data, columnNames) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
            @Override
            public Class<?> getColumnClass(int column) {
                if (column == 0 || column == 5) return Integer.class;
                if (column == 3 || column == 4) return BigDecimal.class;
                return String.class;
            }
        };
    }

    // Обновяване на таблицата чрез повторно изпълнение на SELECT.
    private void refreshTable() {
        TableModel model = selectData();
        if (model != table.getModel()) {
            table.setModel(model);
            table.getColumnModel().getColumn(0).setPreferredWidth(45);
            table.getColumnModel().getColumn(1).setPreferredWidth(160);
        }
    }

    // Създаване на интерфейс за въвеждане на нов кредит.
    private void createNew() {
        createForm(-1);
    }

    // Създаване на прозорец за въвеждане или редактиране.
    private void createForm(int row) {
        final boolean editing = row >= 0;
        final int id = editing
                ? Integer.parseInt(table.getModel().getValueAt(row, 0).toString()) : 0;
        // 1. Създаване на прозореца.
        JFrame frame = new JFrame(editing ? "Редактиране на кредит" : "Нов кредит");
        // 2. Настройка при затваряне.
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        // 3. Създаване на компонентите и добавяне в панела.
        JPanel contentPane = new JPanel(new GridLayout(0, 2, 8, 8));
        contentPane.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 12, 12, 12));
        contentPane.add(new JLabel("Клиент:"));
        JTextField tfClient = new JTextField(20);
        contentPane.add(tfClient);
        contentPane.add(new JLabel("Вид кредит:"));
        JComboBox<String> cbType = new JComboBox<>(new String[]{
                "Потребителски", "Ипотечен", "Инвестиционен", "Оборотен", "Друг"});
        contentPane.add(cbType);
        contentPane.add(new JLabel("Сума (EUR):"));
        JTextField tfAmount = new JTextField(12);
        contentPane.add(tfAmount);
        contentPane.add(new JLabel("Лихва (%):"));
        JTextField tfInterest = new JTextField(6);
        contentPane.add(tfInterest);
        contentPane.add(new JLabel("Срок (месеци):"));
        JTextField tfMonths = new JTextField(6);
        contentPane.add(tfMonths);
        contentPane.add(new JLabel("Статус:"));
        JComboBox<String> cbStatus = new JComboBox<>(new String[]{
                "В процес", "Активен", "Погасен", "Отказан"});
        contentPane.add(cbStatus);
        if (editing) {
            TableModel model = table.getModel();
            tfClient.setText(model.getValueAt(row, 1).toString());
            cbType.setSelectedItem(model.getValueAt(row, 2));
            tfAmount.setText(model.getValueAt(row, 3).toString());
            tfInterest.setText(model.getValueAt(row, 4).toString());
            tfMonths.setText(model.getValueAt(row, 5).toString());
            cbStatus.setSelectedItem(model.getValueAt(row, 6));
        }
        JButton bInsert = new JButton(editing ? "Запази" : "Добави");
        bInsert.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    String client = tfClient.getText().trim();
                    String type = (String) cbType.getSelectedItem();
                    BigDecimal amount = new BigDecimal(tfAmount.getText().trim().replace(',', '.'));
                    BigDecimal interest = new BigDecimal(tfInterest.getText().trim().replace(',', '.'));
                    int months = Integer.parseInt(tfMonths.getText().trim());
                    String status = (String) cbStatus.getSelectedItem();
                    if (client.isEmpty() || client.length() > 100
                            || amount.signum() <= 0 || amount.scale() > 2
                            || amount.compareTo(new BigDecimal("9999999999999999.99")) > 0
                            || interest.signum() < 0 || interest.scale() > 2
                            || interest.compareTo(new BigDecimal("100")) > 0 || months <= 0) {
                        throw new IllegalArgumentException("Проверете името, сумата, лихвата и срока.");
                    }
                    boolean success = editing
                            ? updateData(id, client, type, amount, interest, months, status)
                            : insertData(client, type, amount, interest, months, status);
                    if (success) {
                        frame.dispose();
                        refreshTable();
                    }
                } catch (IllegalArgumentException ex) {
                    JOptionPane.showMessageDialog(frame, "Невалидни данни: " + ex.getMessage());
                }
            }
        });
        contentPane.add(new JLabel(""));
        contentPane.add(bInsert);
        frame.add(contentPane);
        // 4 и 5. Определяне на размера и показване.
        frame.pack();
        frame.setLocationRelativeTo(scrollPane);
        frame.setVisible(true);
    }

    // DELETE – изтриване на избран ред.
    private void deleteRow() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(scrollPane, "Изберете кредит от таблицата.");
            return;
        }
        // При сортиране индексът в таблицата може да е различен от този в модела.
        row = table.convertRowIndexToModel(row);
        int id = Integer.parseInt(table.getModel().getValueAt(row, 0).toString());
        if (JOptionPane.showConfirmDialog(scrollPane, "Изтриване на кредит №" + id + "?",
                "Потвърждение", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        String sqlDelete = "DELETE FROM dbo.Loans WHERE LoanID=?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sqlDelete)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        } catch (SQLException ex) {
            statusLabel.setText("Грешка при връзка или SQL операция");
            JOptionPane.showMessageDialog(scrollPane, ex.toString());
            return;
        }
        refreshTable();
    }

    // INSERT – вмъкване на нов ред.
    private boolean insertData(String client, String type, BigDecimal amount,
                               BigDecimal interest, int months, String status) {
        String sqlInsert = "INSERT INTO dbo.Loans "
                + "(ClientName, LoanType, Amount, InterestRate, TermMonths, Status)"
                + " VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sqlInsert)) {
            pstmt.setNString(1, client);
            pstmt.setNString(2, type);
            pstmt.setBigDecimal(3, amount);
            pstmt.setBigDecimal(4, interest);
            pstmt.setInt(5, months);
            pstmt.setNString(6, status);
            pstmt.executeUpdate();
            return true;
        } catch (SQLException ex) {
            statusLabel.setText("Грешка при връзка или SQL операция");
            JOptionPane.showMessageDialog(scrollPane, ex.toString());
        }
        return false;
    }

    // Допълнително условие – избор на запис за редактиране.
    private void editRow() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(scrollPane, "Изберете кредит от таблицата.");
            return;
        }
        createForm(table.convertRowIndexToModel(row));
    }

    // UPDATE – редактиране на данни в избрания ред.
    private boolean updateData(int id, String client, String type, BigDecimal amount,
                               BigDecimal interest, int months, String status) {
        String sqlUpdate = "UPDATE dbo.Loans SET ClientName=?, LoanType=?, Amount=?, "
                + "InterestRate=?, TermMonths=?, Status=? WHERE LoanID=?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sqlUpdate)) {
            pstmt.setNString(1, client);
            pstmt.setNString(2, type);
            pstmt.setBigDecimal(3, amount);
            pstmt.setBigDecimal(4, interest);
            pstmt.setInt(5, months);
            pstmt.setNString(6, status);
            pstmt.setInt(7, id);
            if (pstmt.executeUpdate() == 0) {
                JOptionPane.showMessageDialog(scrollPane, "Кредитът вече не съществува.");
                return false;
            }
            return true;
        } catch (SQLException ex) {
            statusLabel.setText("Грешка при връзка или SQL операция");
            JOptionPane.showMessageDialog(scrollPane, ex.toString());
        }
        return false;
    }

    // Създаване и показване на графичния интерфейс.
    private static void createAndShowGUI() {
        JFrame frame = new JFrame("Система за управление на банкови кредити");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        BankLoansApp demo = new BankLoansApp();
        frame.setJMenuBar(demo.createMenuBar());
        frame.setContentPane(demo.createContentPane());
        frame.pack();
        frame.setSize(1050, 540);
        frame.setMinimumSize(new Dimension(720, 400));
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    public static void main(String[] args) {
        javax.swing.SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                createAndShowGUI();
            }
        });
    }
}
