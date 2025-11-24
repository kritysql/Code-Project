package com.info;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

public class LoginApp {

    // --- Style Constants ---
    public static final Color COL_HEADER = new Color(120, 120, 120);
    public static final Color COL_BG = Color.WHITE;
    public static final Color COL_FIELD_BG = new Color(235, 235, 235);
    public static final Color COL_BTN_BG = new Color(80, 80, 80);
    public static final Color COL_TEXT_LABEL = new Color(150, 150, 150);
    public static final Color COL_TEXT_TITLE = new Color(100, 100, 100);

    public static final Font FONT_TITLE = new Font("SansSerif", Font.BOLD, 32);
    public static final Font FONT_SUBTITLE = new Font("SansSerif", Font.PLAIN, 16);
    public static final Font FONT_LABEL = new Font("SansSerif", Font.BOLD, 11); // Slightly smaller for compact form
    public static final Font FONT_INPUT = new Font("SansSerif", Font.PLAIN, 14);

    // --- Data Store ---
    public static final Map<String, String> userCredentials = new HashMap<>();
    public static final Map<String, UserData> userDataStore = new HashMap<>();
    private static final String CSV_FILE = "users.csv";

    // --- ADMIN CREDENTIALS ---
    public static final String ADMIN_USER = "admin";
    public static final String ADMIN_PASS = "1234";

    public static void main(String[] args) {
        CsvManager.loadUsers();

        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }

    // --- CSV Helper Class ---
    static class CsvManager {
        public static void loadUsers() {
            File file = new File(CSV_FILE);
            if (!file.exists()) return;

            try (BufferedReader br = new BufferedReader(new FileReader(file))) {
                String line;
                while ((line = br.readLine()) != null) {
                    // Format: email,pass,name,phone,location,age,blood,religion,gender,marital
                    String[] parts = line.split(",");
                    if (parts.length >= 10) {
                        String email = parts[0];
                        String pass = parts[1];
                        
                        UserData data = new UserData(
                            parts[2], // name
                            parts[3], // phone
                            email, 
                            parts[4], // location
                            parts[5], // age
                            parts[6], // blood
                            parts[7], // religion
                            parts[8], // gender
                            parts[9]  // marital
                        );

                        userCredentials.put(email, pass);
                        userDataStore.put(email, data);
                    }
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        public static void saveAllUsers() {
            try (BufferedWriter bw = new BufferedWriter(new FileWriter(CSV_FILE))) {
                for (String email : userDataStore.keySet()) {
                    UserData d = userDataStore.get(email);
                    String pass = userCredentials.get(email);
                    if (pass == null) continue;

                    // Replace commas in user input to prevent breaking CSV
                    String line = String.format("%s,%s,%s,%s,%s,%s,%s,%s,%s,%s",
                            email, pass, 
                            d.getName().replace(",", " "), 
                            d.getNumber(), 
                            d.getLocation().replace(",", " "),
                            d.getAge(),
                            d.getBloodGroup(),
                            d.getReligion(),
                            d.getGender(),
                            d.getMaritalStatus()
                    );
                    bw.write(line);
                    bw.newLine();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}

// --- Data Class (Updated with New Fields) ---
class UserData {
    private String name, number, email, location, age, bloodGroup, religion, gender, maritalStatus;

    public UserData(String n, String num, String e, String loc, String a, String bg, String rel, String gen, String mar) {
        this.name = n; this.number = num; this.email = e; this.location = loc;
        this.age = a; this.bloodGroup = bg; this.religion = rel; this.gender = gen; this.maritalStatus = mar;
    }

    // Getters
    public String getName() { return name; }
    public String getNumber() { return number; }
    public String getEmail() { return email; }
    public String getLocation() { return location; }
    public String getAge() { return age; }
    public String getBloodGroup() { return bloodGroup; }
    public String getReligion() { return religion; }
    public String getGender() { return gender; }
    public String getMaritalStatus() { return maritalStatus; }
    
    // Setters
    public void setName(String n) { this.name = n; }
    public void setNumber(String n) { this.number = n; }
    public void setLocation(String l) { this.location = l; }
    public void setAge(String a) { this.age = a; }
    public void setBloodGroup(String b) { this.bloodGroup = b; }
    public void setReligion(String r) { this.religion = r; }
    public void setGender(String g) { this.gender = g; }
    public void setMaritalStatus(String m) { this.maritalStatus = m; }
}

/**
 * Main Frame
 */
class MainFrame extends JFrame {
    private JPanel contentArea;
    private CardLayout cardLayout;

    public MainFrame() {
        setTitle("InfoViewer App");
        setSize(1100, 750); // Increased width for the new registration form
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        add(new HeaderPanel(), BorderLayout.NORTH);

        cardLayout = new CardLayout();
        contentArea = new JPanel(cardLayout);
        contentArea.setBackground(LoginApp.COL_BG);

        contentArea.add(new LandingPanel(this), "LANDING");
        contentArea.add(new UserLoginPanel(this), "USER_LOGIN");
        contentArea.add(new AdminLoginPanel(this), "ADMIN_LOGIN");
        contentArea.add(new RegisterPanel(this), "REGISTER");

        add(contentArea, BorderLayout.CENTER);
    }

    public void showView(String name) {
        cardLayout.show(contentArea, name);
    }

    public void openDashboard(String email, boolean isAdmin) {
        dispose();
        if (isAdmin) {
            new AdminDashboard().setVisible(true);
        } else {
            new UserDashboard(LoginApp.userDataStore.get(email)).setVisible(true);
        }
    }
}

/**
 * Header Panel
 */
class HeaderPanel extends JPanel {
    public HeaderPanel() {
        setBackground(LoginApp.COL_HEADER);
        setPreferredSize(new Dimension(100, 60));
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(10, 20, 10, 20));

        JLabel menuIcon = new JLabel("☰");
        menuIcon.setForeground(Color.WHITE);
        menuIcon.setFont(new Font("SansSerif", Font.PLAIN, 24));
        add(menuIcon, BorderLayout.WEST);

        JLabel userIcon = new JLabel("👤");
        userIcon.setForeground(Color.WHITE);
        userIcon.setFont(new Font("SansSerif", Font.PLAIN, 20));
        JPanel rightContainer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 5));
        rightContainer.setOpaque(false);
        rightContainer.add(userIcon);
        add(rightContainer, BorderLayout.EAST);
    }
}

class LandingPanel extends JPanel {
    public LandingPanel(MainFrame frame) {
        setBackground(Color.WHITE); setLayout(new GridBagLayout());
        JPanel box = new JPanel(); box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS)); box.setBackground(Color.WHITE);

        JLabel title = new JLabel("Welcome"); title.setFont(LoginApp.FONT_TITLE); title.setForeground(LoginApp.COL_TEXT_TITLE); title.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel sub = new JLabel("Select your role to continue"); sub.setFont(LoginApp.FONT_SUBTITLE); sub.setForeground(Color.GRAY); sub.setAlignmentX(Component.CENTER_ALIGNMENT);

        box.add(title); box.add(Box.createVerticalStrut(10)); box.add(sub); box.add(Box.createVerticalStrut(50));

        ModernButton userBtn = new ModernButton("User Login"); userBtn.addActionListener(e -> frame.showView("USER_LOGIN"));
        ModernButton adminBtn = new ModernButton("Admin Login"); adminBtn.setBackground(new Color(60, 60, 60)); adminBtn.addActionListener(e -> frame.showView("ADMIN_LOGIN"));

        box.add(userBtn); box.add(Box.createVerticalStrut(20)); box.add(adminBtn);
        add(box);
    }
}

class UserLoginPanel extends JPanel {
    private RoundedTextField userField; private RoundedPasswordField passField;

    public UserLoginPanel(MainFrame frame) {
        setBackground(Color.WHITE); setLayout(new GridBagLayout());
        JPanel form = new JPanel(); form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS)); form.setBackground(Color.WHITE);

        JLabel title = new JLabel("User Login"); title.setFont(LoginApp.FONT_TITLE); title.setForeground(LoginApp.COL_TEXT_TITLE); title.setAlignmentX(Component.CENTER_ALIGNMENT);
        userField = new RoundedTextField(20); passField = new RoundedPasswordField(20);

        form.add(title); form.add(Box.createVerticalStrut(40));
        addLabel(form, "EMAIL"); form.add(userField); form.add(Box.createVerticalStrut(20));
        addLabel(form, "PASSWORD"); form.add(passField); form.add(Box.createVerticalStrut(30));

        ModernButton loginBtn = new ModernButton("Login");
        loginBtn.addActionListener(e -> {
            String email = userField.getText().trim();
            String pass = new String(passField.getPassword());
            if (LoginApp.userCredentials.containsKey(email) && LoginApp.userCredentials.get(email).equals(pass)) {
                frame.openDashboard(email, false);
            } else JOptionPane.showMessageDialog(this, "Invalid User Credentials");
        });
        form.add(loginBtn);

        form.add(Box.createVerticalStrut(20));
        JButton createBtn = createLinkButton("Create new Account"); createBtn.addActionListener(e -> frame.showView("REGISTER")); form.add(createBtn);
        JButton backBtn = createLinkButton("← Back to Role Selection"); backBtn.addActionListener(e -> frame.showView("LANDING")); form.add(Box.createVerticalStrut(10)); form.add(backBtn);

        add(form);
    }
    private void addLabel(JPanel p, String t) {
        JLabel l = new JLabel(t); l.setFont(LoginApp.FONT_LABEL); l.setForeground(LoginApp.COL_TEXT_LABEL);
        JPanel a = new JPanel(new FlowLayout(FlowLayout.LEFT,0,0)); a.setBackground(Color.WHITE); a.add(l); p.add(a); p.add(Box.createVerticalStrut(5));
    }
    private JButton createLinkButton(String t) {
        JButton b = new JButton(t); b.setBorderPainted(false); b.setContentAreaFilled(false); b.setForeground(LoginApp.COL_TEXT_TITLE);
        b.setFont(new Font("SansSerif", Font.PLAIN, 12)); b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); b.setAlignmentX(Component.CENTER_ALIGNMENT); return b;
    }
}

class AdminLoginPanel extends JPanel {
    private RoundedTextField userField; private RoundedPasswordField passField;

    public AdminLoginPanel(MainFrame frame) {
        setBackground(Color.WHITE); setLayout(new GridBagLayout());
        JPanel form = new JPanel(); form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS)); form.setBackground(Color.WHITE);

        JLabel title = new JLabel("Admin Portal"); title.setFont(LoginApp.FONT_TITLE); title.setForeground(LoginApp.COL_TEXT_TITLE); title.setAlignmentX(Component.CENTER_ALIGNMENT);
        userField = new RoundedTextField(20); passField = new RoundedPasswordField(20);

        form.add(title); form.add(Box.createVerticalStrut(40));
        addLabel(form, "ADMIN USERNAME"); form.add(userField); form.add(Box.createVerticalStrut(20));
        addLabel(form, "ADMIN PASSWORD"); form.add(passField); form.add(Box.createVerticalStrut(30));

        ModernButton loginBtn = new ModernButton("Access Dashboard");
        loginBtn.addActionListener(e -> {
            if (userField.getText().trim().equals(LoginApp.ADMIN_USER) && new String(passField.getPassword()).equals(LoginApp.ADMIN_PASS)) {
                frame.openDashboard(userField.getText(), true);
            } else JOptionPane.showMessageDialog(this, "Access Denied");
        });
        form.add(loginBtn);

        form.add(Box.createVerticalStrut(20));
        JButton backBtn = new JButton("← Back to Role Selection"); backBtn.setBorderPainted(false); backBtn.setContentAreaFilled(false); backBtn.setForeground(LoginApp.COL_TEXT_TITLE); backBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); backBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        backBtn.addActionListener(e -> frame.showView("LANDING")); form.add(backBtn);

        add(form);
    }
    private void addLabel(JPanel p, String t) {
        JLabel l = new JLabel(t); l.setFont(LoginApp.FONT_LABEL); l.setForeground(LoginApp.COL_TEXT_LABEL);
        JPanel a = new JPanel(new FlowLayout(FlowLayout.LEFT,0,0)); a.setBackground(Color.WHITE); a.add(l); p.add(a); p.add(Box.createVerticalStrut(5));
    }
}

/**
 * Register Panel (Updated with 2-Column Layout for new fields)
 */
class RegisterPanel extends JPanel {
    private RoundedTextField nameF, emailF, phoneF, locF, ageF;
    private RoundedPasswordField passF;
    private JComboBox<String> bloodBox, religionBox, genderBox, maritalBox;

    public RegisterPanel(MainFrame frame) {
        setBackground(Color.WHITE);
        setLayout(new GridBagLayout());

        // Use a GridBag for the form structure to support 2 columns
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 10, 5, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("Create Account");
        title.setFont(LoginApp.FONT_TITLE);
        title.setForeground(LoginApp.COL_TEXT_TITLE);
        gbc.gridx=0; gbc.gridy=0; gbc.gridwidth=2;
        form.add(title, gbc);
        
        JButton loginLink = new JButton("Already Registered? Login");
        loginLink.setBorderPainted(false); loginLink.setContentAreaFilled(false); loginLink.setForeground(Color.GRAY);
        loginLink.addActionListener(e -> frame.showView("USER_LOGIN"));
        gbc.gridy=1;
        form.add(loginLink, gbc);

        // --- FIELDS ---
        
        // Column 1
        nameF = new RoundedTextField(15);
        addField(form, "Full Name", nameF, 0, 2);
        
        emailF = new RoundedTextField(15);
        addField(form, "Email", emailF, 0, 4);
        
        passF = new RoundedPasswordField(15);
        addField(form, "Password", passF, 0, 6);
        
        phoneF = new RoundedTextField(15);
        addField(form, "Phone Number", phoneF, 0, 8);
        
        ageF = new RoundedTextField(15);
        addField(form, "Age", ageF, 0, 10);

        // Column 2
        locF = new RoundedTextField(15);
        addField(form, "Location", locF, 1, 2);

        String[] genders = {"Male", "Female", "Other"};
        genderBox = new JComboBox<>(genders);
        addField(form, "Gender", genderBox, 1, 4);

        String[] bloods = {"A+", "A-", "B+", "B-", "O+", "O-", "AB+", "AB-"};
        bloodBox = new JComboBox<>(bloods);
        addField(form, "Blood Group", bloodBox, 1, 6);

        String[] religions = {"Islam", "Hinduism", "Christianity", "Buddhism", "Others"};
        religionBox = new JComboBox<>(religions);
        addField(form, "Religion", religionBox, 1, 8);

        String[] statuses = {"Single", "Married", "Divorced"};
        maritalBox = new JComboBox<>(statuses);
        addField(form, "Marital Status", maritalBox, 1, 10);

        // --- Submit Button ---
        gbc.gridx = 0; gbc.gridy = 12; gbc.gridwidth = 2; gbc.insets = new Insets(20, 10, 10, 10);
        ModernButton btn = new ModernButton("Sign Up");
        btn.addActionListener(e -> performRegistration(frame));
        form.add(btn, gbc);

        add(form);
    }

    private void addField(JPanel p, String label, JComponent field, int col, int row) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 10, 0, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = col; gbc.gridy = row;
        
        JLabel l = new JLabel(label);
        l.setFont(LoginApp.FONT_LABEL);
        l.setForeground(LoginApp.COL_TEXT_LABEL);
        p.add(l, gbc);

        gbc.gridy = row + 1;
        gbc.insets = new Insets(0, 10, 15, 10);
        
        if(field instanceof JComboBox) field.setBackground(LoginApp.COL_FIELD_BG);
        
        p.add(field, gbc);
    }

    private void performRegistration(MainFrame frame) {
        if (nameF.getText().isEmpty() || emailF.getText().isEmpty() || new String(passF.getPassword()).isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill required fields"); return;
        }
        if (LoginApp.userCredentials.containsKey(emailF.getText())) {
            JOptionPane.showMessageDialog(this, "Email already exists!"); return;
        }

        UserData newUser = new UserData(
            nameF.getText(), phoneF.getText(), emailF.getText(), locF.getText(),
            ageF.getText(), (String)bloodBox.getSelectedItem(), (String)religionBox.getSelectedItem(),
            (String)genderBox.getSelectedItem(), (String)maritalBox.getSelectedItem()
        );

        LoginApp.userCredentials.put(emailF.getText(), new String(passF.getPassword()));
        LoginApp.userDataStore.put(emailF.getText(), newUser);
        LoginApp.CsvManager.saveAllUsers();

        JOptionPane.showMessageDialog(this, "Registration Successful!");
        frame.showView("USER_LOGIN");
    }
}

/**
 * Admin Dashboard
 */
class AdminDashboard extends JFrame {
    private JList<String> userList;
    private DefaultListModel<String> listModel;
    private RoundedTextField nameF, phoneF, locF, ageF, bloodF; 
    private String currentEmail = null;

    public AdminDashboard() {
        setTitle("Admin Dashboard"); setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); setLocationRelativeTo(null);
        setLayout(new BorderLayout()); add(new HeaderPanel(), BorderLayout.NORTH);

        JSplitPane splitPane = new JSplitPane(); splitPane.setDividerLocation(300); splitPane.setBorder(null);
        
        JPanel left = new JPanel(new BorderLayout()); left.setBackground(Color.WHITE); left.setBorder(new EmptyBorder(10,10,10,10));
        RoundedTextField search = new RoundedTextField(20);
        search.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { filter(search.getText()); }
            public void removeUpdate(DocumentEvent e) { filter(search.getText()); }
            public void changedUpdate(DocumentEvent e) {}
        });
        left.add(search, BorderLayout.NORTH);
        listModel = new DefaultListModel<>(); refreshList();
        userList = new JList<>(listModel); userList.setFont(LoginApp.FONT_INPUT);
        userList.addListSelectionListener(e -> loadUser());
        left.add(new JScrollPane(userList), BorderLayout.CENTER);
        splitPane.setLeftComponent(left);

        JPanel right = new JPanel(new GridBagLayout()); right.setBackground(Color.WHITE);
        GridBagConstraints g = new GridBagConstraints(); g.insets=new Insets(5,5,5,5); g.fill=GridBagConstraints.HORIZONTAL;
        
        nameF = new RoundedTextField(15); addRow(right, "Name", nameF, g, 0);
        phoneF = new RoundedTextField(15); addRow(right, "Phone", phoneF, g, 1);
        locF = new RoundedTextField(15); addRow(right, "Location", locF, g, 2);
        ageF = new RoundedTextField(15); addRow(right, "Age", ageF, g, 3);
        bloodF = new RoundedTextField(15); addRow(right, "Blood", bloodF, g, 4);

        ModernButton save = new ModernButton("Save"); save.addActionListener(e->saveChanges());
        g.gridy=5; right.add(save,g);
        ModernButton del = new ModernButton("Delete"); del.setBackground(Color.RED); del.addActionListener(e->deleteUser());
        g.gridy=6; right.add(del,g);
        ModernButton out = new ModernButton("Logout"); out.setBackground(Color.GRAY); out.addActionListener(e->{new MainFrame().setVisible(true);dispose();});
        g.gridy=7; right.add(out,g);

        splitPane.setRightComponent(right);
        add(splitPane, BorderLayout.CENTER);
    }

    private void addRow(JPanel p, String l, JComponent f, GridBagConstraints g, int y) {
        g.gridx=0; g.gridy=y; p.add(new JLabel(l), g);
        g.gridx=1; p.add(f, g);
    }

    private void refreshList() { listModel.clear(); for(String e : LoginApp.userDataStore.keySet()) listModel.addElement(e); }
    private void filter(String t) { listModel.clear(); for(String e : LoginApp.userDataStore.keySet()) if(e.contains(t)) listModel.addElement(e); }
    
    private void loadUser() {
        currentEmail = userList.getSelectedValue();
        if(currentEmail==null) return;
        UserData d = LoginApp.userDataStore.get(currentEmail);
        nameF.setText(d.getName()); phoneF.setText(d.getNumber()); locF.setText(d.getLocation());
        ageF.setText(d.getAge()); bloodF.setText(d.getBloodGroup());
    }
    
    private void saveChanges() {
        if(currentEmail==null)return;
        UserData d = LoginApp.userDataStore.get(currentEmail);
        d.setName(nameF.getText()); d.setNumber(phoneF.getText()); d.setLocation(locF.getText());
        d.setAge(ageF.getText()); d.setBloodGroup(bloodF.getText());
        LoginApp.CsvManager.saveAllUsers(); JOptionPane.showMessageDialog(this,"Saved");
    }
    
    private void deleteUser() {
        if(currentEmail==null)return;
        LoginApp.userDataStore.remove(currentEmail); LoginApp.userCredentials.remove(currentEmail);
        LoginApp.CsvManager.saveAllUsers(); refreshList(); nameF.setText("");
    }
}

/**
 * User Dashboard
 */
class UserDashboard extends JFrame {
    public UserDashboard(UserData data) {
        setTitle("User Dashboard"); setSize(800, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); setLocationRelativeTo(null);
        setLayout(new BorderLayout()); add(new HeaderPanel(), BorderLayout.NORTH);

        JPanel main = new JPanel(new GridBagLayout()); main.setBackground(Color.WHITE);
        JPanel card = new JPanel(); card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS)); card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(200,200,200), 1), new EmptyBorder(30, 50, 30, 50)));

        JLabel title = new JLabel("Welcome, " + data.getName()); title.setFont(LoginApp.FONT_TITLE); title.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(title); card.add(Box.createVerticalStrut(30));
        
        addInfo(card, "EMAIL", data.getEmail());
        addInfo(card, "PHONE", data.getNumber());
        addInfo(card, "LOCATION", data.getLocation());
        addInfo(card, "AGE", data.getAge());
        addInfo(card, "GENDER", data.getGender());
        addInfo(card, "BLOOD GROUP", data.getBloodGroup());
        addInfo(card, "RELIGION", data.getReligion());
        addInfo(card, "MARITAL STATUS", data.getMaritalStatus());
        
        card.add(Box.createVerticalStrut(30));
        ModernButton logoutBtn = new ModernButton("Logout"); logoutBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        logoutBtn.addActionListener(e -> { new MainFrame().setVisible(true); dispose(); });
        card.add(logoutBtn); main.add(card); add(main, BorderLayout.CENTER);
    }
    private void addInfo(JPanel p, String label, String value) {
        JLabel l = new JLabel(label); l.setFont(LoginApp.FONT_LABEL); l.setForeground(LoginApp.COL_TEXT_LABEL); l.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel v = new JLabel(value); v.setFont(LoginApp.FONT_SUBTITLE); v.setAlignmentX(Component.CENTER_ALIGNMENT);
        p.add(l); p.add(v); p.add(Box.createVerticalStrut(15));
    }
}

// --- Custom Components ---
class RoundedTextField extends JTextField {
    public RoundedTextField(int size) { super(size); setOpaque(false); setFont(LoginApp.FONT_INPUT); setBorder(new EmptyBorder(10, 15, 10, 15)); }
    protected void paintComponent(Graphics g) { g.setColor(LoginApp.COL_FIELD_BG); g.fillRoundRect(0, 0, getWidth()-1, getHeight()-1, 10, 10); super.paintComponent(g); }
}
class RoundedPasswordField extends JPasswordField {
    public RoundedPasswordField(int size) { super(size); setOpaque(false); setBorder(new EmptyBorder(10, 15, 10, 15)); }
    protected void paintComponent(Graphics g) { g.setColor(LoginApp.COL_FIELD_BG); g.fillRoundRect(0, 0, getWidth()-1, getHeight()-1, 10, 10); super.paintComponent(g); }
}
class ModernButton extends JButton {
    public ModernButton(String text) { super(text); setContentAreaFilled(false); setFocusPainted(false); setBorderPainted(false); setFont(new Font("SansSerif", Font.BOLD, 14)); setForeground(Color.WHITE); setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); setAlignmentX(Component.CENTER_ALIGNMENT); setMaximumSize(new Dimension(150, 45)); setPreferredSize(new Dimension(150, 45)); }
    protected void paintComponent(Graphics g) { if (getModel().isRollover()) g.setColor(getBackground().equals(UIManager.getColor("Button.background")) ? LoginApp.COL_BTN_BG.brighter() : getBackground().brighter()); else g.setColor(getBackground().equals(UIManager.getColor("Button.background")) ? LoginApp.COL_BTN_BG : getBackground()); g.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10); super.paintComponent(g); }
}