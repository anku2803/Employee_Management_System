
// EmployeeManagementSystem.java
import java.awt.*;
import java.util.Vector;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public class EmployeeManagementSystem extends JFrame {
    private JTextField txtId, txtName, txtEmail, txtPhone, txtDepartment, txtSalary;
    private JTable employeeTable;
    private DefaultTableModel tableModel;
    private DatabaseConnection dbConnection;

    public EmployeeManagementSystem() {
        dbConnection = new DatabaseConnection();
        initializeGUI();
        loadEmployeeData();
    }

    private void initializeGUI() {
        setTitle("Employee Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Header
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(45, 62, 80));
        JLabel title = new JLabel("Employee Management System");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        headerPanel.add(title);
        headerPanel.setBorder(new EmptyBorder(10, 0, 10, 0));
        add(headerPanel, BorderLayout.NORTH);

        // Center area
        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        centerPanel.add(createInputPanel(), BorderLayout.NORTH);
        centerPanel.add(createButtonPanel(), BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);
        add(createTablePanel(), BorderLayout.SOUTH);

        setSize(900, 650);
        setLocationRelativeTo(null);
        setResizable(true);
    }

    private JPanel createInputPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Employee Information"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        Font labelFont = new Font("Segoe UI", Font.PLAIN, 14);

        // Row 0
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(labeledField("Employee ID:", labelFont, (txtId = new JTextField(15))), gbc);
        gbc.gridx = 2;
        panel.add(labeledField("Phone:", labelFont, (txtPhone = new JTextField(15))), gbc);

        // Row 1
        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(labeledField("Name:", labelFont, (txtName = new JTextField(15))), gbc);
        gbc.gridx = 2;
        panel.add(labeledField("Department:", labelFont, (txtDepartment = new JTextField(15))), gbc);

        // Row 2
        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(labeledField("Email:", labelFont, (txtEmail = new JTextField(15))), gbc);
        gbc.gridx = 2;
        panel.add(labeledField("Salary:", labelFont, (txtSalary = new JTextField(15))), gbc);

        return panel;
    }

    private JPanel labeledField(String labelText, Font font, JTextField field) {
        JPanel p = new JPanel(new BorderLayout(6, 6));
        p.setOpaque(false);
        JLabel lbl = new JLabel(labelText);
        lbl.setFont(font);
        field.setFont(font);
        p.add(lbl, BorderLayout.WEST);
        p.add(field, BorderLayout.CENTER);
        return p;
    }

    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        panel.setBorder(BorderFactory.createTitledBorder("Operations"));

        JButton btnAdd = styledButton("Add Employee", new Color(46, 204, 113));
        JButton btnUpdate = styledButton("Update Employee", new Color(52, 152, 219));
        JButton btnDelete = styledButton("Delete Employee", new Color(231, 76, 60));
        JButton btnClear = styledButton("Clear Fields", new Color(241, 196, 15));
        JButton btnSearch = styledButton("Search", new Color(155, 89, 182));

        panel.add(btnAdd);
        panel.add(btnUpdate);
        panel.add(btnDelete);
        panel.add(btnClear);
        panel.add(btnSearch);

        btnAdd.addActionListener(e -> addEmployee());
        btnUpdate.addActionListener(e -> updateEmployee());
        btnDelete.addActionListener(e -> deleteEmployee());
        btnClear.addActionListener(e -> clearFields());
        btnSearch.addActionListener(e -> searchEmployee());

        return panel;
    }

    private JButton styledButton(String text, Color bgColor) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                Color fillColor;
                if (getModel().isPressed()) {
                    fillColor = bgColor.darker();
                } else if (getModel().isRollover()) {
                    fillColor = bgColor.brighter();
                } else {
                    fillColor = bgColor;
                }

                g2.setColor(fillColor);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
                g2.dispose();

                // paint text and content
                super.paintComponent(g);
            }
        };

        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(false);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(160, 42));

        return button;
    }

    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Employee List"));

        String[] columnNames = { "ID", "Name", "Email", "Phone", "Department", "Salary" };
        tableModel = new DefaultTableModel(columnNames, 0) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        employeeTable = new JTable(tableModel);
        employeeTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        employeeTable.setRowHeight(28);
        employeeTable.setSelectionBackground(new Color(52, 152, 219));
        employeeTable.setSelectionForeground(Color.WHITE);

        // center renderer
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        for (int i = 0; i < employeeTable.getColumnCount(); i++) {
            employeeTable.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }

        // alternate row coloring
        employeeTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    c.setBackground((row % 2 == 0) ? Color.WHITE : new Color(245, 245, 245));
                }
                setHorizontalAlignment(SwingConstants.CENTER);
                return c;
            }
        });

        ListSelectionListener lsl = e -> {
            if (!e.getValueIsAdjusting())
                populateFieldsFromTable();
        };
        employeeTable.getSelectionModel().addListSelectionListener(lsl);

        JScrollPane scrollPane = new JScrollPane(employeeTable);
        scrollPane.setPreferredSize(new Dimension(850, 220));
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    /* ------------------- Backend / DB related methods ------------------- */

    private void addEmployee() {
        try {
            if (!validateInput(false))
                return;
            Employee emp = createEmployeeFromInput(false);
            if (dbConnection.addEmployee(emp)) {
                JOptionPane.showMessageDialog(this, "✅ Employee added successfully!");
                clearFields();
                loadEmployeeData();
            } else {
                JOptionPane.showMessageDialog(this, "Error adding employee (maybe duplicate email).", "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            showError("Error adding employee", ex);
        }
    }

    private void updateEmployee() {
        try {
            if (txtId.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please select an employee to update!", "Warning",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (!validateInput(true))
                return;
            Employee emp = createEmployeeFromInput(true);
            if (dbConnection.updateEmployee(emp)) {
                JOptionPane.showMessageDialog(this, "✅ Employee updated successfully!");
                clearFields();
                loadEmployeeData();
            } else {
                JOptionPane.showMessageDialog(this, "Error updating employee (check ID).", "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            showError("Error updating employee", ex);
        }
    }

    private void deleteEmployee() {
        try {
            String idStr = txtId.getText().trim();
            if (idStr.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please select an employee to delete!", "Warning",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this employee?",
                    "Confirm Delete", JOptionPane.YES_NO_OPTION);
            if (confirm != JOptionPane.YES_OPTION)
                return;
            int id = Integer.parseInt(idStr);
            if (dbConnection.deleteEmployee(id)) {
                JOptionPane.showMessageDialog(this, "✅ Employee deleted successfully!");
                clearFields();
                loadEmployeeData();
            } else {
                JOptionPane.showMessageDialog(this, "Error deleting employee.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid Employee ID!", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            showError("Error deleting employee", ex);
        }
    }

    private void searchEmployee() {
        String searchTerm = JOptionPane.showInputDialog(this, "Enter Employee Name or ID to search:");
        if (searchTerm != null && !searchTerm.trim().isEmpty()) {
            Vector<Employee> results = dbConnection.searchEmployees(searchTerm.trim());
            updateTableWithData(results);
        }
    }

    private void clearFields() {
        txtId.setText("");
        txtName.setText("");
        txtEmail.setText("");
        txtPhone.setText("");
        txtDepartment.setText("");
        txtSalary.setText("");
        employeeTable.clearSelection();
    }

    private void populateFieldsFromTable() {
        int selectedRow = employeeTable.getSelectedRow();
        if (selectedRow != -1) {
            txtId.setText(tableModel.getValueAt(selectedRow, 0).toString());
            txtName.setText(tableModel.getValueAt(selectedRow, 1).toString());
            txtEmail.setText(tableModel.getValueAt(selectedRow, 2).toString());
            txtPhone.setText(tableModel.getValueAt(selectedRow, 3) == null ? ""
                    : tableModel.getValueAt(selectedRow, 3).toString());
            txtDepartment.setText(tableModel.getValueAt(selectedRow, 4).toString());
            txtSalary.setText(tableModel.getValueAt(selectedRow, 5).toString());
        }
    }

    private boolean validateInput(boolean forUpdate) {
        if (!forUpdate && !txtId.getText().trim().isEmpty()) {
            // if user manually typed ID for insert, ignore (AUTOINCREMENT will handle)
        }
        if (txtName.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Name is required!", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        if (txtEmail.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Email is required!", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        if (txtDepartment.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Department is required!", "Validation Error",
                    JOptionPane.ERROR_MESSAGE);
            return false;
        }
        try {
            Double.parseDouble(txtSalary.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Salary must be a valid number!", "Validation Error",
                    JOptionPane.ERROR_MESSAGE);
            return false;
        }
        return true;
    }

    private Employee createEmployeeFromInput(boolean forUpdate) {
        Employee emp = new Employee();
        if (forUpdate && !txtId.getText().trim().isEmpty()) {
            emp.setId(Integer.parseInt(txtId.getText().trim()));
        }
        emp.setName(txtName.getText().trim());
        emp.setEmail(txtEmail.getText().trim());
        emp.setPhone(txtPhone.getText().trim());
        emp.setDepartment(txtDepartment.getText().trim());
        emp.setSalary(Double.parseDouble(txtSalary.getText().trim()));
        return emp;
    }

    private void loadEmployeeData() {
        Vector<Employee> employees = dbConnection.getAllEmployees();
        updateTableWithData(employees);
    }

    private void updateTableWithData(Vector<Employee> employees) {
        tableModel.setRowCount(0);
        for (Employee emp : employees) {
            Object[] row = { emp.getId(), emp.getName(), emp.getEmail(), emp.getPhone(), emp.getDepartment(),
                    String.format("%.2f", emp.getSalary()) };
            tableModel.addRow(row);
        }
    }

    private void showError(String title, Exception ex) {
        ex.printStackTrace();
        JOptionPane.showMessageDialog(this, title + ":\n" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        // Optional: set system LAF (wrapped in try/catch to avoid errors)
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }
        SwingUtilities.invokeLater(() -> new EmployeeManagementSystem().setVisible(true));
    }
}
