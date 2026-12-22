package com.mycompany.emergencyblood.ui;

import com.mycompany.emergencyblood.exception.InvalidRequestException;
import com.mycompany.emergencyblood.model.BloodBank;
import com.mycompany.emergencyblood.model.Location;
import com.mycompany.emergencyblood.model.NormalUser;
import com.mycompany.emergencyblood.model.Organization;
import com.mycompany.emergencyblood.model.User;
import com.mycompany.emergencyblood.util.AppContext;
import com.mycompany.emergencyblood.util.Validation;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.util.function.BooleanSupplier;
import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

public class LoginFrame extends JFrame {

    private static final Color BG = new Color(245, 247, 251);
    private static final Color NAVY = new Color(19, 31, 53);
    private static final Color RED = new Color(205, 45, 61);
    private static final Color WHITE = Color.WHITE;
    private static final Color MUTED = new Color(105, 116, 133);
    private static final Color LINE = new Color(225, 230, 238);

    private final JTextField email = styledField();
    private final JPasswordField password = styledPasswordField();

    public LoginFrame() {
        setTitle("LifeLink | Emergency Blood Coordination");
        setSize(980, 650);
        setMinimumSize(new Dimension(850, 560));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        getContentPane().setLayout(new GridLayout(1, 2));

        getContentPane().add(buildHeroPanel());
        getContentPane().add(buildLoginSide());
    }

    private JPanel buildHeroPanel() {
        JPanel hero = new JPanel(new BorderLayout());
        hero.setBackground(NAVY);
        hero.setBorder(new EmptyBorder(65, 55, 55, 45));

        JPanel heroTop = new JPanel();
        heroTop.setOpaque(false);
        heroTop.setLayout(new BoxLayout(heroTop, BoxLayout.Y_AXIS));

        JLabel brandLabel = new JLabel("LIFELINK");
        brandLabel.setFont(new Font("Segoe UI", Font.BOLD, 17));
        brandLabel.setForeground(new Color(255, 150, 160));
        brandLabel.setBorder(new EmptyBorder(0, 0, 38, 0));
        brandLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        heroTop.add(brandLabel);

        JLabel headlineLabel = new JLabel("<html>Every drop<br>can save a life.</html>");
        headlineLabel.setFont(new Font("Segoe UI", Font.BOLD, 38));
        headlineLabel.setForeground(WHITE);
        headlineLabel.setBorder(new EmptyBorder(0, 0, 22, 0));
        headlineLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        heroTop.add(headlineLabel);

        JLabel descLabel = new JLabel("<html>Connect blood requesters, donors,<br>blood banks and community drives<br>in one coordinated platform.</html>");
        descLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        descLabel.setForeground(new Color(205, 215, 230));
        descLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        heroTop.add(descLabel);

        hero.add(heroTop, BorderLayout.NORTH);

        JLabel heroFooter = new JLabel("EMERGENCY BLOOD DONOR COORDINATION");
        heroFooter.setFont(new Font("Segoe UI", Font.BOLD, 11));
        heroFooter.setForeground(new Color(160, 175, 195));
        hero.add(heroFooter, BorderLayout.SOUTH);

        return hero;
    }

    private JPanel buildLoginSide() {
        JPanel side = new JPanel(new GridBagLayout());
        side.setBackground(BG);

        JPanel formCard = new JPanel();
        formCard.setBackground(WHITE);
        formCard.setBorder(new CompoundBorder(new LineBorder(LINE, 1, true), new EmptyBorder(28, 28, 26, 28)));
        formCard.setPreferredSize(new Dimension(380, 445));
        formCard.setLayout(new BoxLayout(formCard, BoxLayout.Y_AXIS));

        JLabel welcomeLabel = new JLabel("Welcome back");
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 27));
        welcomeLabel.setForeground(NAVY);
        welcomeLabel.setBorder(new EmptyBorder(0, 0, 6, 0));
        welcomeLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        formCard.add(welcomeLabel);

        JLabel signInLabel = new JLabel("Sign in to continue");
        signInLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        signInLabel.setForeground(MUTED);
        signInLabel.setBorder(new EmptyBorder(0, 0, 24, 0));
        signInLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        formCard.add(signInLabel);

        JLabel emailLabel = fieldLabel("Email address");
        formCard.add(emailLabel);
        unifyControlWidth(email, 42);
        formCard.add(email);
        formCard.add(Box.createVerticalStrut(16));

        JLabel passwordLabel = fieldLabel("Password");
        formCard.add(passwordLabel);
        unifyControlWidth(password, 42);
        password.addActionListener(e -> doLogin());
        formCard.add(password);
        formCard.add(Box.createVerticalStrut(22));

        JButton loginButton = styledButton("Sign in", true);
        unifyControlWidth(loginButton, 42);
        loginButton.addActionListener(e -> doLogin());
        formCard.add(loginButton);
        formCard.add(Box.createVerticalStrut(12));

        JButton registerButton = styledButton("Create an account", false);
        unifyControlWidth(registerButton, 42);
        registerButton.addActionListener(e -> doRegister());
        formCard.add(registerButton);
        formCard.add(Box.createVerticalStrut(20));

        JLabel noteLabel = new JLabel("Register an account to get started. Admin verification is required.");
        noteLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        noteLabel.setForeground(MUTED);
        noteLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        formCard.add(noteLabel);

        side.add(formCard, new GridBagConstraints());
        return side;
    }

    private static void unifyControlWidth(JComponent c, int height) {
        Dimension pref = new Dimension(322, height);
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        c.setPreferredSize(pref);
        c.setMinimumSize(pref);
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, height));
    }

    private static JLabel fieldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 12));
        l.setForeground(NAVY);
        l.setBorder(new EmptyBorder(0, 0, 6, 0));
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private static JTextField styledField() {
        JTextField f = new JTextField();
        f.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        f.setForeground(NAVY);
        f.setBackground(WHITE);
        f.setBorder(new CompoundBorder(new LineBorder(LINE, 1, true), new EmptyBorder(8, 12, 8, 12)));
        return f;
    }

    private static JPasswordField styledPasswordField() {
        JPasswordField f = new JPasswordField();
        f.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        f.setForeground(NAVY);
        f.setBackground(WHITE);
        f.setBorder(new CompoundBorder(new LineBorder(LINE, 1, true), new EmptyBorder(8, 12, 8, 12)));
        return f;
    }

    private static JButton styledButton(String text, boolean primary) {
        JButton b = new JButton(text);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setForeground(primary ? WHITE : NAVY);
        b.setBackground(primary ? RED : WHITE);
        b.setOpaque(true);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(new CompoundBorder(new LineBorder(primary ? RED : LINE, 1, true), new EmptyBorder(10, 16, 10, 16)));
        return b;
    }

    private static void styleCombo(JComboBox<?> box) {
        box.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        box.setForeground(NAVY);
        box.setBackground(WHITE);
        box.setBorder(new LineBorder(LINE, 1, true));
        box.setPreferredSize(new Dimension(260, 38));
    }

    private void doLogin() {
        User u = AppContext.USERS.authenticate(email.getText(), new String(password.getPassword()));
        if (u == null) {
            showAlert("Sign in failed", "Email or password is incorrect.", true);
            return;
        }
        dispose();
        new DashboardFrame(u).setVisible(true);
    }

    private void doRegister() {
        JComboBox<String> roleBox = new JComboBox<>(new String[]{
                "Normal User / Donor",
                "Blood Bank",
                "Donation Drive Organization"
        });
        styleCombo(roleBox);

        JTextField nameField = styledField();
        JTextField emailField = styledField();
        JTextField phoneField = styledField();
        JPasswordField passField = styledPasswordField();

        JComboBox<String> groupBox = new JComboBox<>(new String[]{"A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"});
        styleCombo(groupBox);
        JCheckBox availableBox = new JCheckBox("I am currently available to donate blood", true);
        availableBox.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        availableBox.setForeground(NAVY);
        availableBox.setBackground(WHITE);

        JTextField orgField = styledField();

        JTextField countryField = styledField();
        countryField.setText("Pakistan");
        JTextField cityField = styledField();
        JTextField areaField = styledField();
        JTextField streetField = styledField();

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.gridx = 0;
        int row = 0;

        row = addFormRow(form, gbc, row, "Account Type", roleBox);

        JLabel nameLbl = new JLabel("Full Name");
        nameLbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        nameLbl.setForeground(NAVY);
        gbc.gridy = row++;
        gbc.insets = new Insets(10, 0, 4, 0);
        form.add(nameLbl, gbc);
        nameField.setPreferredSize(new Dimension(340, 38));
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 0, 0);
        form.add(nameField, gbc);

        row = addFormRow(form, gbc, row, "Email Address (e.g. name@example.com)", emailField);
        row = addFormRow(form, gbc, row, "Phone Number (10-15 digits, e.g. +923001234567)", phoneField);
        row = addFormRow(form, gbc, row, "Password (min 8 chars: A-Z, a-z, 0-9 & symbol)", passField);

        CardLayout roleCards = new CardLayout();
        JPanel rolePanel = new JPanel(roleCards);
        rolePanel.setBackground(WHITE);

        JPanel normalCard = new JPanel(new GridBagLayout());
        normalCard.setBackground(WHITE);
        GridBagConstraints ngbc = new GridBagConstraints();
        ngbc.fill = GridBagConstraints.HORIZONTAL;
        ngbc.weightx = 1.0;
        ngbc.gridx = 0;
        int nrow = addFormRow(normalCard, ngbc, 0, "Blood Group", groupBox);
        ngbc.gridy = nrow;
        ngbc.insets = new Insets(8, 0, 0, 0);
        normalCard.add(availableBox, ngbc);

        JPanel orgCard = new JPanel(new GridBagLayout());
        orgCard.setBackground(WHITE);
        GridBagConstraints ogbc = new GridBagConstraints();
        ogbc.fill = GridBagConstraints.HORIZONTAL;
        ogbc.weightx = 1.0;
        ogbc.gridx = 0;
        JLabel orgLbl = new JLabel("Organization / Blood Bank Name");
        orgLbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        orgLbl.setForeground(NAVY);
        ogbc.gridy = 0;
        ogbc.insets = new Insets(0, 0, 4, 0);
        orgCard.add(orgLbl, ogbc);
        orgField.setPreferredSize(new Dimension(340, 38));
        ogbc.gridy = 1;
        ogbc.insets = new Insets(0, 0, 0, 0);
        orgCard.add(orgField, ogbc);

        rolePanel.add(normalCard, "NORMAL");
        rolePanel.add(orgCard, "ORG");

        gbc.gridy = row++;
        gbc.insets = new Insets(10, 0, 0, 0);
        form.add(rolePanel, gbc);

        roleBox.addActionListener(e -> {
            int idx = roleBox.getSelectedIndex();
            if (idx == 0) {
                roleCards.show(rolePanel, "NORMAL");
                nameLbl.setText("Full Name");
            } else {
                roleCards.show(rolePanel, "ORG");
                nameLbl.setText("Contact Person Name");
                orgLbl.setText(idx == 1 ? "Blood Bank Name" : "Organization Name");
            }
        });
        roleCards.show(rolePanel, "NORMAL");

        row = addFormRow(form, gbc, row, "Country", countryField);
        row = addFormRow(form, gbc, row, "City", cityField);
        row = addFormRow(form, gbc, row, "Area / Sector", areaField);
        row = addFormRow(form, gbc, row, "Street Address", streetField);

        JLabel hint = new JLabel("Location is geocoded via OpenStreetMap for accurate nearest-donor matching.");
        hint.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        hint.setForeground(MUTED);
        gbc.gridy = row;
        gbc.insets = new Insets(10, 0, 0, 0);
        form.add(hint, gbc);

        showFormDialog("Create your account", "Select your account type — accounts require Admin verification.", form, "Create Account", () -> {
            try {
                int roleIdx = roleBox.getSelectedIndex();
                String name = nameField.getText().trim();
                String em = emailField.getText().trim();
                String ph = phoneField.getText().trim();
                String pw = new String(passField.getPassword());
                String country = countryField.getText().trim();
                String city = cityField.getText().trim();
                String area = areaField.getText().trim();
                String street = streetField.getText().trim();

                Validation.validateText(name, roleIdx == 0 ? "Name" : "Contact Person Name");
                Validation.validateEmail(em);
                Validation.validatePhone(ph);
                Validation.validatePassword(pw);

                if (AppContext.USERS.findByEmail(em) != null) {
                    throw new InvalidRequestException("An account with this email already exists.");
                }

                Location loc = AppContext.LOCATIONS.resolveLocation(country, city, area, street);
                String hashedPw = Validation.hashPassword(pw);
                int id = AppContext.USERS.nextId();
                User newUser;

                if (roleIdx == 0) {
                    String bg = String.valueOf(groupBox.getSelectedItem());
                    Validation.validateBloodGroup(bg);
                    NormalUser nu = new NormalUser(id, name, em, ph, hashedPw, bg);
                    nu.setAvailable(availableBox.isSelected());
                    newUser = nu;
                } else if (roleIdx == 1) {
                    String bankName = orgField.getText().trim();
                    Validation.validateText(bankName, "Blood Bank Name");
                    newUser = new BloodBank(id, name, em, ph, hashedPw, bankName);
                } else {
                    String orgName = orgField.getText().trim();
                    Validation.validateText(orgName, "Organization Name");
                    newUser = new Organization(id, name, em, ph, hashedPw, orgName);
                }

                newUser.setLocation(loc);
                newUser.setVerified(false);
                AppContext.USERS.add(newUser);
                email.setText(em);
                showAlert("Registration successful", "Your " + newUser.getRole().replace('_', ' ').toLowerCase()
                        + " account has been created and is waiting for Admin verification.", false);
                return true;
            } catch (InvalidRequestException ex) {
                showAlert("Validation Error", ex.getMessage(), true);
                return false;
            }
        });
    }

    private int addFormRow(JPanel form, GridBagConstraints gbc, int row, String labelText, JComponent input) {
        JLabel lbl = new JLabel(labelText);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(NAVY);
        gbc.gridy = row++;
        gbc.insets = new Insets(row == 1 ? 0 : 10, 0, 4, 0);
        form.add(lbl, gbc);

        input.setPreferredSize(new Dimension(340, 38));
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 0, 0);
        form.add(input, gbc);
        return row;
    }

    private boolean showFormDialog(String title, String subtitle, JPanel body, String okText, BooleanSupplier onSubmit) {
        final boolean[] confirmed = {false};
        JDialog dialog = new JDialog(this, title, true);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.setLayout(new BorderLayout());

        JPanel header = new JPanel();
        header.setBackground(NAVY);
        header.setBorder(new EmptyBorder(18, 24, 18, 24));
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLbl.setForeground(WHITE);
        header.add(titleLbl);
        if (subtitle != null && !subtitle.isBlank()) {
            JLabel subLbl = new JLabel(subtitle);
            subLbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            subLbl.setForeground(new Color(185, 198, 218));
            subLbl.setBorder(new EmptyBorder(4, 0, 0, 0));
            header.add(subLbl);
        }
        dialog.add(header, BorderLayout.NORTH);

        JPanel bodyWrap = new JPanel(new BorderLayout());
        bodyWrap.setBackground(WHITE);
        bodyWrap.setBorder(new EmptyBorder(20, 24, 20, 24));
        bodyWrap.add(body, BorderLayout.CENTER);
        JScrollPane scroll = new JScrollPane(bodyWrap);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        dialog.add(scroll, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 14));
        footer.setBackground(BG);
        footer.setBorder(new CompoundBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, LINE), new EmptyBorder(0, 14, 0, 14)));
        JButton cancelBtn = styledButton("Cancel", false);
        JButton okBtn = styledButton(okText, true);
        cancelBtn.addActionListener(e -> dialog.dispose());
        okBtn.addActionListener(e -> {
            if (onSubmit == null || onSubmit.getAsBoolean()) {
                confirmed[0] = true;
                dialog.dispose();
            }
        });
        footer.add(cancelBtn);
        footer.add(okBtn);
        dialog.add(footer, BorderLayout.SOUTH);

        dialog.getRootPane().setDefaultButton(okBtn);
        dialog.getRootPane().registerKeyboardAction(e -> dialog.dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);

        dialog.pack();
        dialog.setMinimumSize(new Dimension(440, Math.min(dialog.getPreferredSize().height, 600)));
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
        return confirmed[0];
    }

    private void showAlert(String title, String message, boolean isError) {
        Window active = KeyboardFocusManager.getCurrentKeyboardFocusManager().getActiveWindow();
        Window owner = (active instanceof Dialog || active instanceof Frame) ? active : this;
        JDialog dialog = new JDialog(owner, title, Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.setLayout(new BorderLayout());

        JPanel strip = new JPanel();
        strip.setBackground(isError ? RED : NAVY);
        strip.setPreferredSize(new Dimension(6, 0));
        dialog.add(strip, BorderLayout.WEST);

        JPanel content = new JPanel();
        content.setBackground(WHITE);
        content.setBorder(new EmptyBorder(20, 22, 16, 24));
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titleLbl.setForeground(isError ? RED : NAVY);
        titleLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(titleLbl);
        content.add(Box.createVerticalStrut(8));

        JLabel msgLbl = new JLabel("<html><div style='width:320px;'>" + message.replace("\n", "<br>") + "</div></html>");
        msgLbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        msgLbl.setForeground(MUTED);
        msgLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(msgLbl);
        dialog.add(content, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        footer.setBackground(BG);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, LINE));
        JButton okBtn = styledButton("OK", true);
        okBtn.addActionListener(e -> dialog.dispose());
        footer.add(okBtn);
        dialog.add(footer, BorderLayout.SOUTH);

        dialog.getRootPane().setDefaultButton(okBtn);
        dialog.getRootPane().registerKeyboardAction(e -> dialog.dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);

        dialog.pack();
        dialog.setLocationRelativeTo(owner);
        dialog.setVisible(true);
    }
}
