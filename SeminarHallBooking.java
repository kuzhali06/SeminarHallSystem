import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

// =================== DATABASE CONNECTION ===================
class DB {
    static final String URL = "jdbc:mysql://localhost:3306/seminar_booking";
    static final String USER = "root"; // change if needed
    static final String PASS = "shan_nagu_06";     // your MySQL password

    public static Connection getConnection() throws Exception {
        Class.forName("com.mysql.cj.jdbc.Driver");
        return DriverManager.getConnection(URL, USER, PASS);
    }
}

// =================== MAIN APP ===================
public class SeminarHallBooking extends JFrame {
    private CardLayout cardLayout = new CardLayout();
    private JPanel mainPanel = new JPanel(cardLayout);
    private AdminPanel adminPanel;
    private UserPanel userPanel;

    public SeminarHallBooking() {
        setTitle("Seminar Hall Booking System (MySQL)");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(700, 500);
        setLocationRelativeTo(null);

        mainPanel.add(new RoleSelectionPanel(this), "ROLE");
        mainPanel.add(new UserLoginPanel(this), "USER_LOGIN");
        mainPanel.add(new AdminLoginPanel(this), "ADMIN_LOGIN");
        mainPanel.add(new UserRegisterPanel(this), "USER_REGISTER");
        mainPanel.add(new AdminRegisterPanel(this), "ADMIN_REGISTER");

        adminPanel = new AdminPanel(this);
        userPanel = new UserPanel(this);
        mainPanel.add(adminPanel, "ADMIN");
        mainPanel.add(userPanel, "USER");

        add(mainPanel);
        cardLayout.show(mainPanel, "ROLE");
    }

    public void showPanel(String name) {
        cardLayout.show(mainPanel, name);
    }

    public void showAdmin(String name) {
        adminPanel.setAdmin(name);
        cardLayout.show(mainPanel, "ADMIN");
    }

    public void showUser(String name) {
        userPanel.setUser(name);
        cardLayout.show(mainPanel, "USER");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SeminarHallBooking().setVisible(true));
    }
}

// =================== ROLE SELECTION ===================
class RoleSelectionPanel extends JPanel {
    public RoleSelectionPanel(SeminarHallBooking app) {
        setLayout(new GridLayout(3, 1, 10, 10));
        JLabel label = new JLabel("Select Role", SwingConstants.CENTER);
        label.setFont(new Font("Arial", Font.BOLD, 22));

        JButton userBtn = new JButton("User Login");
        JButton adminBtn = new JButton("Admin Login");

        add(label);
        add(userBtn);
        add(adminBtn);

        userBtn.addActionListener(e -> app.showPanel("USER_LOGIN"));
        adminBtn.addActionListener(e -> app.showPanel("ADMIN_LOGIN"));
    }
}

// =================== USER LOGIN ===================
class UserLoginPanel extends JPanel {
    public UserLoginPanel(SeminarHallBooking app) {
        setLayout(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5,5,5,5);
        c.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("User Login", JLabel.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 20));
        JTextField name = new JTextField(15);
        JPasswordField pass = new JPasswordField(15);
        JButton login = new JButton("Login");
        JButton signup = new JButton("Sign Up");
        JButton back = new JButton("Back");

        c.gridx=0;c.gridy=0;c.gridwidth=2;add(title,c);
        c.gridwidth=1;
        c.gridy++; add(new JLabel("Username:"),c);
        c.gridx=1; add(name,c);
        c.gridx=0;c.gridy++; add(new JLabel("Password:"),c);
        c.gridx=1; add(pass,c);
        c.gridx=0;c.gridy++; add(login,c);
        c.gridx=1; add(signup,c);
        c.gridy++;c.gridx=0;c.gridwidth=2;add(back,c);

        login.addActionListener(e -> {
            String u = name.getText().trim(), p = new String(pass.getPassword());
            try (Connection con = DB.getConnection()) {
                PreparedStatement ps = con.prepareStatement("SELECT * FROM users WHERE username=? AND password=?");
                ps.setString(1, u);
                ps.setString(2, p);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) app.showUser(u);
                else JOptionPane.showMessageDialog(this, "Invalid credentials");
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Database error!");
            }
        });

        signup.addActionListener(e -> app.showPanel("USER_REGISTER"));
        back.addActionListener(e -> app.showPanel("ROLE"));
    }
}

// =================== ADMIN LOGIN ===================
class AdminLoginPanel extends JPanel {
    public AdminLoginPanel(SeminarHallBooking app) {
        setLayout(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5,5,5,5);
        c.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("Admin Login", JLabel.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 20));
        JTextField name = new JTextField(15);
        JPasswordField pass = new JPasswordField(15);
        JButton login = new JButton("Login");
        JButton signup = new JButton("Sign Up");
        JButton back = new JButton("Back");

        c.gridx=0;c.gridy=0;c.gridwidth=2;add(title,c);
        c.gridwidth=1;
        c.gridy++; add(new JLabel("Username:"),c);
        c.gridx=1; add(name,c);
        c.gridx=0;c.gridy++; add(new JLabel("Password:"),c);
        c.gridx=1; add(pass,c);
        c.gridx=0;c.gridy++; add(login,c);
        c.gridx=1; add(signup,c);
        c.gridy++;c.gridx=0;c.gridwidth=2;add(back,c);

        login.addActionListener(e -> {
            String u = name.getText().trim(), p = new String(pass.getPassword());
            try (Connection con = DB.getConnection()) {
                PreparedStatement ps = con.prepareStatement("SELECT * FROM admins WHERE username=? AND password=?");
                ps.setString(1, u);
                ps.setString(2, p);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) app.showAdmin(u);
                else JOptionPane.showMessageDialog(this, "Invalid admin credentials");
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Database error!");
            }
        });

        signup.addActionListener(e -> app.showPanel("ADMIN_REGISTER"));
        back.addActionListener(e -> app.showPanel("ROLE"));
    }
}

// =================== USER REGISTER ===================
class UserRegisterPanel extends JPanel {
    public UserRegisterPanel(SeminarHallBooking app){
        setLayout(new GridBagLayout());
        GridBagConstraints c=new GridBagConstraints();
        c.insets=new Insets(5,5,5,5);
        c.fill=GridBagConstraints.HORIZONTAL;

        JLabel title=new JLabel("User Registration",JLabel.CENTER);
        title.setFont(new Font("Arial",Font.BOLD,20));
        JTextField name=new JTextField(15);
        JPasswordField pass=new JPasswordField(15);
        JButton reg=new JButton("Register");
        JButton back=new JButton("Back");

        c.gridx=0;c.gridy=0;c.gridwidth=2;add(title,c);
        c.gridwidth=1;
        c.gridy++; add(new JLabel("Username:"),c);
        c.gridx=1; add(name,c);
        c.gridx=0;c.gridy++; add(new JLabel("Password:"),c);
        c.gridx=1; add(pass,c);
        c.gridy++;c.gridx=0;add(reg,c);
        c.gridx=1;add(back,c);

        reg.addActionListener(e -> {
            String u = name.getText().trim(), p = new String(pass.getPassword());
            try (Connection con = DB.getConnection()) {
                PreparedStatement ps = con.prepareStatement("SELECT * FROM users WHERE username=?");
                ps.setString(1, u);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    JOptionPane.showMessageDialog(this, "User already exists!");
                    return;
                }
                ps = con.prepareStatement("INSERT INTO users(username,password) VALUES(?,?)");
                ps.setString(1, u);
                ps.setString(2, p);
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Registration successful!");
                app.showPanel("USER_LOGIN");
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Database error!");
            }
        });

        back.addActionListener(e -> app.showPanel("USER_LOGIN"));
    }
}

// =================== ADMIN REGISTER ===================
class AdminRegisterPanel extends JPanel {
    public AdminRegisterPanel(SeminarHallBooking app){
        setLayout(new GridBagLayout());
        GridBagConstraints c=new GridBagConstraints();
        c.insets=new Insets(5,5,5,5);
        c.fill=GridBagConstraints.HORIZONTAL;

        JLabel title=new JLabel("Admin Registration",JLabel.CENTER);
        title.setFont(new Font("Arial",Font.BOLD,20));
        JTextField name=new JTextField(15);
        JPasswordField pass=new JPasswordField(15);
        JButton reg=new JButton("Register");
        JButton back=new JButton("Back");

        c.gridx=0;c.gridy=0;c.gridwidth=2;add(title,c);
        c.gridwidth=1;
        c.gridy++; add(new JLabel("Username:"),c);
        c.gridx=1; add(name,c);
        c.gridx=0;c.gridy++; add(new JLabel("Password:"),c);
        c.gridx=1; add(pass,c);
        c.gridy++;c.gridx=0;add(reg,c);
        c.gridx=1;add(back,c);

        reg.addActionListener(e -> {
            String u = name.getText().trim(), p = new String(pass.getPassword());
            try (Connection con = DB.getConnection()) {
                PreparedStatement ps = con.prepareStatement("SELECT * FROM admins WHERE username=?");
                ps.setString(1, u);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    JOptionPane.showMessageDialog(this, "Admin already exists!");
                    return;
                }
                ps = con.prepareStatement("INSERT INTO admins(username,password) VALUES(?,?)");
                ps.setString(1, u);
                ps.setString(2, p);
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Admin registered!");
                app.showPanel("ADMIN_LOGIN");
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Database error!");
            }
        });

        back.addActionListener(e -> app.showPanel("ADMIN_LOGIN"));
    }
}

// =================== ADMIN PANEL ===================
class AdminPanel extends JPanel {
    private SeminarHallBooking app;
    private DefaultListModel<String> hallListModel = new DefaultListModel<>();

    public AdminPanel(SeminarHallBooking app) {
        this.app = app;
        setLayout(new BorderLayout());
        JPanel top = new JPanel();
        JLabel label = new JLabel("Admin Panel");
        JButton logout = new JButton("Logout");
        top.add(label); top.add(logout);
        add(top, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(4, 2, 5, 5));
        JTextField name = new JTextField();
        JTextField loc = new JTextField();
        JTextField cap = new JTextField();
        JButton add = new JButton("Add Hall");
        form.add(new JLabel("Name:")); form.add(name);
        form.add(new JLabel("Location:")); form.add(loc);
        form.add(new JLabel("Capacity:")); form.add(cap);
        form.add(new JLabel("")); form.add(add);
        add(form, BorderLayout.CENTER);

        JList<String> hallList = new JList<>(hallListModel);
        add(new JScrollPane(hallList), BorderLayout.EAST);

        logout.addActionListener(e -> app.showPanel("ROLE"));
        add.addActionListener(e -> {
            try (Connection con = DB.getConnection()) {
                String n = name.getText().trim(), l = loc.getText().trim();
                int c = Integer.parseInt(cap.getText().trim());
                PreparedStatement ps = con.prepareStatement("INSERT INTO halls(name,location,capacity) VALUES(?,?,?)");
                ps.setString(1, n);
                ps.setString(2, l);
                ps.setInt(3, c);
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Hall added successfully");
                updateHallList();
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Invalid input or DB error");
            }
        });
    }

    public void setAdmin(String name) {
        updateHallList();
    }

    private void updateHallList() {
        hallListModel.clear();
        try (Connection con = DB.getConnection()) {
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery("SELECT * FROM halls");
            while (rs.next()) {
                hallListModel.addElement(rs.getString("name") + " - " + rs.getString("location") +
                        " (" + rs.getInt("capacity") + ")");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

// =================== USER PANEL ===================
class UserPanel extends JPanel {
    private SeminarHallBooking app;
    private String userName;
    private DefaultListModel<String> hallListModel = new DefaultListModel<>();

    public UserPanel(SeminarHallBooking app) {
        this.app = app;
        setLayout(new BorderLayout());
        JPanel top = new JPanel();
        JLabel label = new JLabel("User Panel");
        JButton logout = new JButton("Logout");
        top.add(label); top.add(logout);
        add(top, BorderLayout.NORTH);

        JPanel bottom = new JPanel();
        JTextField date = new JTextField(10);
        JButton book = new JButton("Book Hall");
        bottom.add(new JLabel("Date (YYYY-MM-DD):"));
        bottom.add(date); bottom.add(book);
        add(bottom, BorderLayout.SOUTH);

        JList<String> hallList = new JList<>(hallListModel);
        add(new JScrollPane(hallList), BorderLayout.CENTER);

        logout.addActionListener(e -> app.showPanel("ROLE"));

        book.addActionListener(e -> {
            int idx = hallList.getSelectedIndex();
            if (idx == -1) { JOptionPane.showMessageDialog(this, "Select a hall"); return; }
            String d = date.getText().trim();
            if (d.isEmpty()) { JOptionPane.showMessageDialog(this, "Enter date"); return; }

            try (Connection con = DB.getConnection()) {
                PreparedStatement ps = con.prepareStatement("SELECT * FROM halls");
                ResultSet rs = ps.executeQuery();
                int i = 0;
                while (rs.next()) {
                    if (i == idx) {
                        String hallName = rs.getString("name");
                        PreparedStatement ps2 = con.prepareStatement("INSERT INTO bookings(user,hall,date) VALUES(?,?,?)");
                        ps2.setString(1, userName);
                        ps2.setString(2, hallName);
                        ps2.setString(3, d);
                        ps2.executeUpdate();
                        JOptionPane.showMessageDialog(this, "Hall booked successfully!");
                        break;
                    }
                    i++;
                }
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Database error!");
            }
        });
    }

    public void setUser(String name) {
        this.userName = name;
        updateHallList();
    }

    private void updateHallList() {
        hallListModel.clear();
        try (Connection con = DB.getConnection()) {
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery("SELECT * FROM halls");
            while (rs.next()) {
                hallListModel.addElement(rs.getString("name") + " - " + rs.getString("location") +
                        " (" + rs.getInt("capacity") + ")");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}