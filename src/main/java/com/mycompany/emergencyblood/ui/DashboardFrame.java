package com.mycompany.emergencyblood.ui;

import com.mycompany.emergencyblood.exception.InvalidRequestException;
import com.mycompany.emergencyblood.model.*;
import com.mycompany.emergencyblood.repository.BloodBankRepository;
import com.mycompany.emergencyblood.service.*;
import com.mycompany.emergencyblood.util.AppContext;
import com.mycompany.emergencyblood.util.AppData;
import com.mycompany.emergencyblood.util.Database;
import com.mycompany.emergencyblood.util.DonationHistoryExporter;
import com.mycompany.emergencyblood.util.Exportable;
import com.mycompany.emergencyblood.util.Validation;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public class DashboardFrame extends JFrame {

    private static final Color BG = new Color(245, 247, 251);
    private static final Color NAVY = new Color(19, 31, 53);
    private static final Color NAVY_HOVER = new Color(32, 48, 78);
    private static final Color RED = new Color(205, 45, 61);
    private static final Color WHITE = Color.WHITE;
    private static final Color MUTED = new Color(105, 116, 133);
    private static final Color LINE = new Color(225, 230, 238);

    private final User user;
    private final RequestService requests = AppContext.REQUESTS;
    private final DriveService drives = AppContext.DRIVES;
    private final BloodBankRepository bank = AppContext.BANK;

    private final JPanel navPanel = new JPanel();
    private final JLabel pageTitle = new JLabel("Overview");
    private final JLabel userNameLabel = new JLabel();
    private final JPanel content = new JPanel(new BorderLayout(16, 16));
    private final List<JButton> navButtons = new ArrayList<>();
    private JButton activeNav;

    public DashboardFrame(User user) {
        this.user = user;
        setTitle("LifeLink | " + user.getRole());
        setSize(1200, 780);
        setMinimumSize(new Dimension(1000, 650));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        add(buildSidebar(), BorderLayout.WEST);
        add(buildMainPanel(), BorderLayout.CENTER);

        nav("Overview", this::home);
        if (user instanceof Admin) {
            buildAdminNav();
        } else if (user instanceof NormalUser) {
            buildUserNav();
        } else if (user instanceof BloodBank) {
            buildBankNav();
        } else {
            buildOrgNav();
        }

        if (!navButtons.isEmpty()) {
            setActiveNav(navButtons.get(0));
        }
        home();
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(NAVY);
        sidebar.setBorder(new EmptyBorder(25, 15, 20, 15));
        sidebar.setPreferredSize(new Dimension(225, 0));

        JPanel sideTop = new JPanel();
        sideTop.setOpaque(false);
        sideTop.setLayout(new BoxLayout(sideTop, BoxLayout.Y_AXIS));

        JLabel brandLabel = new JLabel("LIFELINK");
        brandLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        brandLabel.setForeground(WHITE);
        brandLabel.setBorder(new EmptyBorder(0, 6, 4, 0));
        brandLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        sideTop.add(brandLabel);

        JLabel taglineLabel = new JLabel("BLOOD COORDINATION");
        taglineLabel.setFont(new Font("Segoe UI", Font.BOLD, 10));
        taglineLabel.setForeground(new Color(160, 175, 195));
        taglineLabel.setBorder(new EmptyBorder(0, 6, 26, 0));
        taglineLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        sideTop.add(taglineLabel);

        navPanel.setOpaque(false);
        navPanel.setLayout(new BoxLayout(navPanel, BoxLayout.Y_AXIS));
        navPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        sideTop.add(navPanel);

        JScrollPane navScroll = new JScrollPane(sideTop);
        navScroll.setBorder(null);
        navScroll.setOpaque(false);
        navScroll.getViewport().setOpaque(false);
        navScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        sidebar.add(navScroll, BorderLayout.CENTER);

        JPanel sideBottom = new JPanel();
        sideBottom.setOpaque(false);
        sideBottom.setBorder(new EmptyBorder(14, 0, 0, 0));
        sideBottom.setLayout(new BoxLayout(sideBottom, BoxLayout.Y_AXIS));

        userNameLabel.setText(user.getName());
        userNameLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        userNameLabel.setForeground(WHITE);
        userNameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        sideBottom.add(userNameLabel);

        JLabel userRoleLabel = new JLabel(user.getRole().replace('_', ' '));
        userRoleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        userRoleLabel.setForeground(new Color(170, 185, 205));
        userRoleLabel.setBorder(new EmptyBorder(2, 0, 12, 0));
        userRoleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        sideBottom.add(userRoleLabel);

        JButton logoutButton = button("Log out", false);
        logoutButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        logoutButton.setMaximumSize(new Dimension(195, 42));
        logoutButton.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });
        sideBottom.add(logoutButton);

        sidebar.add(sideBottom, BorderLayout.SOUTH);
        return sidebar;
    }

    private JPanel buildMainPanel() {
        JPanel mainPanel = new JPanel(new BorderLayout(18, 18));
        mainPanel.setBackground(BG);
        mainPanel.setBorder(new EmptyBorder(24, 28, 25, 28));

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        pageTitle.setFont(new Font("Segoe UI", Font.BOLD, 23));
        pageTitle.setForeground(NAVY);
        headerPanel.add(pageTitle, BorderLayout.WEST);

        JLabel subtitleLabel = new JLabel("Emergency Blood Donor Coordination");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitleLabel.setForeground(MUTED);
        headerPanel.add(subtitleLabel, BorderLayout.EAST);

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        content.setOpaque(false);
        mainPanel.add(content, BorderLayout.CENTER);
        return mainPanel;
    }

    private void buildUserNav() {
        nav("Find Blood", this::findBlood);
        nav("Create Request", this::createRequest);
        nav("My Requests", this::myRequests);
        nav("Donate Blood", this::donate);
        nav("Eligibility", this::eligibility);
        nav("Donation History", this::history);
        nav("Donation Drives", this::drives);
        nav("Blood Banks", this::bloodBanks);
        nav("Notifications", this::notifications);
        nav("My Profile", this::profile);
    }

    private void buildBankNav() {
        nav("Blood Requests", this::bankRequests);
        nav("Blood Inventory", this::inventory);
        nav("Screening Records", this::screening);
        nav("Expiry Tracking", this::expiry);
        nav("Donation Drives", this::drives);
        nav("Notifications", this::notifications);
        nav("My Profile", this::profile);
    }

    private void buildOrgNav() {
        nav("Donation Drives", this::drives);
        nav("Notifications", this::notifications);
        nav("My Profile", this::profile);
    }

    private void buildAdminNav() {
        nav("Users", this::adminUsers);
        nav("Blood Requests", this::bankRequests);
        nav("Donation Drives", this::drives);
        nav("Notifications", this::notifications);
        nav("My Profile", this::profile);
    }

    private void nav(String text, Runnable action) {
        JButton b = new JButton(text);
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setForeground(new Color(225, 232, 242));
        b.setBackground(NAVY);
        b.setOpaque(true);
        b.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(11, 12, 11, 8));
        b.setMaximumSize(new Dimension(195, 42));
        b.setPreferredSize(new Dimension(195, 42));
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addActionListener(e -> {
            setActiveNav(b);
            action.run();
        });
        navButtons.add(b);
        navPanel.add(b);
        navPanel.add(Box.createVerticalStrut(2));
    }

    private void setActiveNav(JButton selected) {
        if (activeNav != null) {
            activeNav.setBackground(NAVY);
            activeNav.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            activeNav.setForeground(new Color(225, 232, 242));
        }
        activeNav = selected;
        if (activeNav != null) {
            activeNav.setBackground(NAVY_HOVER);
            activeNav.setFont(new Font("Segoe UI", Font.BOLD, 14));
            activeNav.setForeground(WHITE);
        }
    }

    private void page(String title, Component c) {
        pageTitle.setText(title);
        content.removeAll();
        content.add(c, BorderLayout.CENTER);
        content.revalidate();
        content.repaint();
    }

    private JPanel vertical() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        return p;
    }

    private void home() {
        JPanel p = vertical();
        JPanel cards = new JPanel(new GridLayout(1, 3, 14, 14));
        cards.setOpaque(false);
        cards.setMaximumSize(new Dimension(Integer.MAX_VALUE, 140));
        int unitCount = (user instanceof BloodBank)
                ? bank.getByBankEmail(user.getEmail()).size()
                : bank.getAvailableUnits().size();
        String unitLabel = (user instanceof BloodBank) ? "Your blood units" : "Available blood units";
        String unitDesc = (user instanceof BloodBank) ? "Units owned by your blood bank" : "Screened & non-expired stock";

        int driveCount = (user instanceof BloodBank || user instanceof Organization)
                ? drives.getByOrganizerEmail(user.getEmail()).size()
                : drives.getAll().size();
        String driveLabel = (user instanceof BloodBank || user instanceof Organization)
                ? "Your donation drives" : "Donation drives";
        String driveDesc = (user instanceof BloodBank || user instanceof Organization)
                ? "Drives organized by your account" : "Scheduled community drives";

        cards.add(stat("Active blood requests", requests.getPrioritizedRequests().size(), "Prioritized requests in system"));
        cards.add(stat(unitLabel, unitCount, unitDesc));
        cards.add(stat(driveLabel, driveCount, driveDesc));
        p.add(cards);
        p.add(Box.createVerticalStrut(20));

        JPanel welcome = card();
        welcome.setLayout(new BoxLayout(welcome, BoxLayout.Y_AXIS));
        welcome.setAlignmentX(Component.LEFT_ALIGNMENT);
        welcome.add(label("Welcome, " + user.getName(), 22, NAVY, true));
        welcome.add(Box.createVerticalStrut(8));
        welcome.add(label("<html>Use the navigation sidebar to coordinate blood requests, donations, inventory, and community drives.<br>Your role: <b>"
                + user.getRole().replace('_', ' ') + "</b> &nbsp;|&nbsp; Account status: <b>"
                + (user.isVerified() ? "Verified" : "Pending Admin Verification") + "</b></html>", 14, MUTED, false));
        p.add(welcome);
        page("Overview", p);
    }

    private JPanel stat(String title, int value, String desc) {
        JPanel c = card();
        c.setLayout(new BoxLayout(c, BoxLayout.Y_AXIS));
        c.add(label(title, 13, MUTED, true));
        c.add(Box.createVerticalStrut(10));
        c.add(label(String.valueOf(value), 31, RED, true));
        c.add(Box.createVerticalStrut(6));
        c.add(label(desc, 11, MUTED, false));
        return c;
    }

    private void findBlood() {
        JPanel p = vertical();
        p.add(toolbar("Prioritized Blood Requests", "Create Request", this::createRequest));
        p.add(Box.createVerticalStrut(8));

        String[] reqCols = {"ID", "Requester", "Blood Group", "Required", "Remaining", "Urgency", "Location", "Radius (km)", "Status"};
        List<Object[]> reqRows = new ArrayList<>();
        for (BloodRequest r : requests.getPrioritizedRequests()) {
            reqRows.add(new Object[]{r.getId(), r.getRequester(), r.getBloodGroup(), r.getRequiredUnits(),
                    r.getRemainingUnits(), r.getUrgency(), r.getCity(),
                    r.getSearchRadiusKm() > 0 ? r.getSearchRadiusKm() : "—", r.getStatus()});
        }
        p.add(styledTableScroll(reqCols, reqRows));
        p.add(Box.createVerticalStrut(18));

        p.add(label("Available Screened & Non-Expired Blood Units", 15, NAVY, true));
        p.add(Box.createVerticalStrut(8));
        p.add(styledTableScroll(unitColumns(), unitRows(bank.getAvailableUnits())));
        page("Find Blood", p);
    }

    private boolean requireVerified() {
        if (!user.isVerified()) {
            error("Your account is pending Admin verification. This action is restricted until verified.");
            return false;
        }
        return true;
    }

    private void createRequest() {
        if (!requireVerified()) {
            return;
        }
        Location ul = user.getLocation();
        JComboBox<String> groupBox = styledCombo(new String[]{"A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"});
        JTextField unitsField = field("1");
        JComboBox<String> urgencyBox = styledCombo(new String[]{"CRITICAL", "HIGH", "MEDIUM", "LOW"});
        JTextField countryField = field(ul != null && !ul.getCountry().isBlank() ? ul.getCountry() : "Pakistan");
        JTextField cityField = field(ul != null ? ul.getCity() : "");
        JTextField areaField = field(ul != null ? ul.getArea() : "");
        JTextField streetField = field(ul != null ? ul.getStreetAddress() : "");
        JTextField radiusField = field("10");
        JComboBox<String> strategyBox = styledCombo(new String[]{
                "Balanced (Compatibility + Distance + Urgency)",
                "Nearest Donor First"
        });

        JPanel form = formPanel();
        GridBagConstraints gbc = formGbc();
        int row = 0;
        row = addFormRow(form, gbc, row, "Blood Group", groupBox);
        row = addFormRow(form, gbc, row, "Units Required", unitsField);
        row = addFormRow(form, gbc, row, "Urgency Level", urgencyBox);
        row = addFormRow(form, gbc, row, "Country", countryField);
        row = addFormRow(form, gbc, row, "City", cityField);
        row = addFormRow(form, gbc, row, "Area / Sector", areaField);
        row = addFormRow(form, gbc, row, "Street Address", streetField);
        row = addFormRow(form, gbc, row, "Search Radius (km)", radiusField);
        addFormRow(form, gbc, row, "Donor Ranking Strategy", strategyBox);

        showFormDialog("Create Blood Request", "Location is resolved via OpenStreetMap for nearest-donor matching.", form, "Submit Request", () -> {
            try {
                String bg = String.valueOf(groupBox.getSelectedItem());
                int units = Integer.parseInt(unitsField.getText().trim());
                String urgency = String.valueOf(urgencyBox.getSelectedItem());
                double radiusKm = Double.parseDouble(radiusField.getText().trim());
                Validation.validateBloodGroup(bg);
                Validation.validateUnits(units);
                Validation.validateRadiusKm(radiusKm);
                Location loc = AppContext.LOCATIONS.resolveLocation(
                        countryField.getText().trim(),
                        cityField.getText().trim(),
                        areaField.getText().trim(),
                        streetField.getText().trim());
                RankingStrategy strategy = strategyBox.getSelectedIndex() == 1
                        ? new DistanceFirstStrategy() : new UrgencyWeightedStrategy();
                AppContext.MATCHING.setRankingStrategy(strategy);

                BloodRequest req = new BloodRequest(requests.nextId(), user.getName(), bg, units, urgency, loc.getAddress(), loc, radiusKm);
                requests.addRequest(req);
                List<MatchingService.MatchResult> matches = AppContext.MATCHING.matchAndNotifyDonors(
                        req, user, AppContext.USERS.getAll(), radiusKm, AppContext.NOTIFICATIONS);
                Database.saveRequest(req);
                AppData.saveRequests(requests.getRequests());

                JPanel result = vertical();
                JPanel summary = card();
                summary.setLayout(new BoxLayout(summary, BoxLayout.Y_AXIS));
                summary.setAlignmentX(Component.LEFT_ALIGNMENT);
                summary.add(label("Request #" + req.getId() + " Created", 18, NAVY, true));
                summary.add(Box.createVerticalStrut(6));
                summary.add(label("Blood Group: " + req.getBloodGroup() + "  |  Units: " + req.getRequiredUnits()
                        + "  |  Urgency: " + req.getUrgency() + "  |  Radius: " + radiusKm + " km", 13, NAVY, false));
                summary.add(Box.createVerticalStrut(4));
                summary.add(label("Map Location: " + loc + "  |  Strategy: " + strategy.getName(), 12, MUTED, false));
                result.add(summary);
                result.add(Box.createVerticalStrut(16));

                result.add(label("Matched Eligible Donors (" + matches.size() + ")", 15, NAVY, true));
                result.add(Box.createVerticalStrut(6));
                if (matches.isEmpty()) {
                    result.add(label("No eligible compatible donor matched within " + radiusKm + " km. A default notification was sent to you.", 13, MUTED, false));
                } else {
                    List<Object[]> matchRows = new ArrayList<>();
                    for (MatchingService.MatchResult m : matches) {
                        Location dl = m.getDonor().getLocation();
                        String areaCity = dl != null ? Location.formatFullAddress("", dl.getArea(), dl.getCity(), dl.getCountry()) : "Unknown";
                        String addr = dl != null ? dl.getAddress() : "Unknown";
                        matchRows.add(new Object[]{m.getDonor().getName(), m.getDonor().getBloodGroup(), areaCity, addr,
                                String.format("%.2f km", m.getDistanceKm()), String.format("%.1f / 100", m.getScore())});
                    }
                    result.add(styledTableScroll(new String[]{"Donor", "Blood Group", "Area / City", "Full Address", "Distance", "Match Score"}, matchRows));
                }
                result.add(Box.createVerticalStrut(16));

                List<BloodUnit> compatUnits = AppContext.MATCHING.findAvailableBloodUnits(bg, bank.getAll());
                result.add(label("Available Compatible Blood Units (" + compatUnits.size() + ")", 15, NAVY, true));
                result.add(Box.createVerticalStrut(6));
                result.add(styledTableScroll(unitColumns(), unitRows(compatUnits)));

                page("Request Created", result);
                return true;
            } catch (NumberFormatException e) {
                error("Units and radius (km) must be valid numbers.");
                return false;
            } catch (InvalidRequestException e) {
                error(e.getMessage());
                return false;
            }
        });
    }

    private void myRequests() {
        List<BloodRequest> mine = requests.getRequestsByRequester(user.getName());
        JPanel p = vertical();
        p.add(toolbar("Your Blood Requests", "Create Request", this::createRequest));
        p.add(Box.createVerticalStrut(8));
        if (mine.isEmpty()) {
            JPanel empty = card();
            empty.setLayout(new BoxLayout(empty, BoxLayout.Y_AXIS));
            empty.add(label("No personal requests yet", 16, NAVY, true));
            empty.add(Box.createVerticalStrut(6));
            empty.add(label("Use 'Create Request' above to submit a new blood request.", 13, MUTED, false));
            p.add(empty);
        } else {
            String[] cols = {"ID", "Blood Group", "Required", "Committed", "Remaining", "Urgency", "Location", "Status"};
            List<Object[]> rows = new ArrayList<>();
            for (BloodRequest r : mine) {
                rows.add(new Object[]{r.getId(), r.getBloodGroup(), r.getRequiredUnits(), r.getCommittedUnits(),
                        r.getRemainingUnits(), r.getUrgency(), r.getCity(), r.getStatus()});
            }
            p.add(styledTableScroll(cols, rows));
        }
        page("My Requests", p);
    }

    private void donate() {
        if (!(user instanceof NormalUser donor)) {
            error("Access denied: Donor account required.");
            return;
        }
        if (!requireVerified()) {
            return;
        }
        EligibilityService es = new EligibilityService();
        if (!es.isEligible(donor)) {
            JPanel p = card();
            p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
            p.add(label("Currently Not Eligible to Donate", 18, RED, true));
            p.add(Box.createVerticalStrut(8));
            p.add(label(es.getIneligibilityReason(donor), 14, NAVY, false));
            p.add(Box.createVerticalStrut(6));
            p.add(label("Next eligible date: " + es.nextDonationDate(donor), 12, MUTED, false));
            page("Donate Blood", p);
            return;
        }

        List<BloodRequest> matched = requests.match(donor);
        JPanel p = vertical();
        p.add(label("Matched Compatible Requests for " + donor.getBloodGroup(), 15, NAVY, true));
        p.add(Box.createVerticalStrut(8));

        if (matched.isEmpty()) {
            JPanel empty = card();
            empty.setLayout(new BoxLayout(empty, BoxLayout.Y_AXIS));
            empty.add(label("No eligible compatible requests found right now.", 14, MUTED, false));
            p.add(empty);
            page("Donate Blood", p);
            return;
        }

        String[] cols = {"ID", "Requester", "Blood Group", "Required", "Remaining", "Urgency", "Location", "Status"};
        List<Object[]> rows = new ArrayList<>();
        for (BloodRequest r : matched) {
            rows.add(new Object[]{r.getId(), r.getRequester(), r.getBloodGroup(), r.getRequiredUnits(),
                    r.getRemainingUnits(), r.getUrgency(), r.getCity(), r.getStatus()});
        }
        JTable table = tableComponent(cols, rows);
        p.add(new JScrollPane(table));
        p.add(Box.createVerticalStrut(12));

        JButton acceptBtn = button("Accept Selected Request (Commit 1 Unit)", true);
        acceptBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        acceptBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                info("Select a request row from the table first.");
                return;
            }
            int id = Integer.parseInt(table.getValueAt(row, 0).toString());
            for (BloodRequest r : matched) {
                if (r.getId() == id) {
                    r.commit(1);
                    r.setStatus(r.getRemainingUnits() == 0 ? RequestStatus.COMPLETED : RequestStatus.ACCEPTED);
                    Donation d = new Donation(r.getId(), LocalDate.now().toString(), donor.getBloodGroup(), 1, r.getCity());
                    donor.addDonation(d);
                    Database.saveDonation(donor.getEmail(), d);
                    Database.saveUser(donor);
                    AppData.saveRequests(requests.getRequests());
                    Database.saveRequest(r);
                    info("Donation commitment recorded for Request #" + r.getId()
                            + ".\nRemaining request quantity: " + r.getRemainingUnits() + "\nStatus: " + r.getStatus());
                    donate();
                    return;
                }
            }
        });
        p.add(acceptBtn);
        page("Donate Blood", p);
    }

    private void eligibility() {
        if (!(user instanceof NormalUser d)) {
            return;
        }
        EligibilityService e = new EligibilityService();
        JPanel p = vertical();

        JPanel c = card();
        c.setLayout(new BoxLayout(c, BoxLayout.Y_AXIS));
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        c.add(label("Donation Eligibility Overview", 19, NAVY, true));
        c.add(Box.createVerticalStrut(12));
        c.add(label("Verified Account: " + (d.isVerified() ? "Yes" : "Pending"), 14, NAVY, false));
        c.add(Box.createVerticalStrut(4));
        c.add(label("Availability Setting: " + (d.isAvailable() ? "Available" : "Not Available"), 14, NAVY, false));
        c.add(Box.createVerticalStrut(4));
        boolean elig = e.isEligible(d);
        c.add(label("Eligible Now: " + (elig ? "Yes" : "No"), 14, elig ? NAVY : RED, true));
        c.add(Box.createVerticalStrut(4));
        c.add(label("Status Detail: " + e.getIneligibilityReason(d), 13, MUTED, false));
        c.add(Box.createVerticalStrut(4));
        c.add(label("Next Eligible Donation Date: " + e.nextDonationDate(d), 13, MUTED, false));
        p.add(c);

        if (!d.getRestrictions().isEmpty()) {
            p.add(Box.createVerticalStrut(16));
            p.add(label("Medical Restrictions", 15, NAVY, true));
            p.add(Box.createVerticalStrut(8));
            List<Object[]> rows = new ArrayList<>();
            for (MedicalRestriction r : d.getRestrictions()) {
                rows.add(new Object[]{r.getReason(), r.isPermanent() ? "Permanent" : "Temporary",
                        r.isPermanent() ? "N/A" : r.getEndDate()});
            }
            p.add(styledTableScroll(new String[]{"Reason", "Type", "End Date"}, rows));
        }
        page("Eligibility", p);
    }

    private void history() {
        if (!(user instanceof NormalUser d)) {
            return;
        }
        JPanel p = vertical();
        p.add(toolbar("Your Donation History", "Download History (.txt)", this::downloadHistory));
        p.add(Box.createVerticalStrut(12));

        JPanel stats = new JPanel(new GridLayout(1, 3, 14, 14));
        stats.setOpaque(false);
        stats.setAlignmentX(Component.LEFT_ALIGNMENT);
        stats.setMaximumSize(new Dimension(Integer.MAX_VALUE, 125));
        String last = (d.getLastDonationDate() == null || d.getLastDonationDate().isBlank())
                ? "None" : d.getLastDonationDate();
        stats.add(statText("Total donations", String.valueOf(d.getDonations()), "Confirmed commitments", RED));
        stats.add(statText("Blood group", d.getBloodGroup(), "Registered donor type", NAVY));
        stats.add(statText("Last donation", last, "Most recent donation date", NAVY));
        p.add(stats);
        p.add(Box.createVerticalStrut(18));

        List<Donation> list = d.getDonationHistory();
        if (list.isEmpty()) {
            JPanel empty = card();
            empty.setLayout(new BoxLayout(empty, BoxLayout.Y_AXIS));
            empty.setAlignmentX(Component.LEFT_ALIGNMENT);
            empty.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));
            empty.add(label("No donation records yet", 16, NAVY, true));
            empty.add(Box.createVerticalStrut(6));
            empty.add(label("Accepted blood donation commitments will appear here once recorded.", 13, MUTED, false));
            p.add(empty);
        } else {
            p.add(label("Recorded Donations (" + list.size() + ")", 15, NAVY, true));
            p.add(Box.createVerticalStrut(8));
            List<Object[]> rows = new ArrayList<>();
            for (Donation don : list) {
                rows.add(new Object[]{"#" + don.getRequestId(), don.getDate(), don.getBloodGroup(), don.getUnits(), don.getLocation()});
            }
            JScrollPane tableScroll = styledTableScroll(new String[]{"Request ID", "Date", "Blood Group", "Units", "Location"}, rows);
            tableScroll.setAlignmentX(Component.LEFT_ALIGNMENT);
            p.add(tableScroll);
        }
        page("Donation History", p);
    }

    private JPanel statText(String title, String value, String desc, Color valueColor) {
        JPanel c = card();
        c.setLayout(new BoxLayout(c, BoxLayout.Y_AXIS));
        c.add(label(title, 13, MUTED, true));
        c.add(Box.createVerticalStrut(10));
        c.add(label(value, 26, valueColor, true));
        c.add(Box.createVerticalStrut(6));
        c.add(label(desc, 11, MUTED, false));
        return c;
    }

    private void downloadHistory() {
        if (!(user instanceof NormalUser d)) {
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("donation_history_" + d.getId() + ".txt"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        Exportable exporter = new DonationHistoryExporter(d);
        try {
            File file = chooser.getSelectedFile();
            exporter.exportToFile(file.getAbsolutePath());
            info("Donation history saved to:\n" + file.getAbsolutePath());
        } catch (IOException ex) {
            error("Export error: " + ex.getMessage());
        }
    }

    private void drives() {
        boolean orgOwner = (user instanceof BloodBank || user instanceof Organization);
        List<DonationDrive> list = orgOwner ? drives.getByOrganizerEmail(user.getEmail()) : drives.getAll();
        JPanel p = vertical();
        if (orgOwner) {
            p.add(toolbar("Your Donation Drives (" + list.size() + ")", "Add Drive", this::addDrive));
        } else {
            p.add(label("Upcoming & Scheduled Donation Drives", 15, NAVY, true));
        }
        p.add(Box.createVerticalStrut(8));

        if (list.isEmpty()) {
            JPanel empty = card();
            empty.setLayout(new BoxLayout(empty, BoxLayout.Y_AXIS));
            empty.add(label("No donation drives scheduled yet", 16, NAVY, true));
            empty.add(Box.createVerticalStrut(6));
            empty.add(label(orgOwner ? "Click 'Add Drive' above to schedule a drive for your organization."
                    : "No community donation drives are currently scheduled.", 13, MUTED, false));
            p.add(empty);
        } else {
            List<Object[]> rows = new ArrayList<>();
            for (DonationDrive d : list) {
                int regCount = Database.countDriveRegistrations(d.getId());
                rows.add(new Object[]{d.getId(), d.getTitle(), d.getOrganizer(), d.getDate(),
                        d.getLocation(), regCount + " / " + d.getCapacity()});
            }
            JTable table = tableComponent(new String[]{"ID", "Title", "Organizer", "Date", "Location", "Registrations"}, rows);
            JScrollPane scroll = new JScrollPane(table);
            scroll.setBorder(new LineBorder(LINE, 1, true));
            scroll.getViewport().setBackground(WHITE);
            p.add(scroll);
            p.add(Box.createVerticalStrut(12));

            if (user instanceof NormalUser) {
                JButton regBtn = button("Register for Selected Drive", true);
                regBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
                regBtn.addActionListener(e -> registerForSelectedDrive(table, list));
                p.add(regBtn);
            } else if (orgOwner) {
                JButton manageBtn = button("Manage Registrations / Attendance", false);
                manageBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
                manageBtn.addActionListener(e -> manageDriveRegistrations(table, list));
                p.add(manageBtn);
            }
        }

        if (!orgOwner) {
            DonationDrive first = drives.findDriveRecursive(1);
            if (first != null) {
                p.add(Box.createVerticalStrut(10));
                p.add(label("Featured upcoming drive (#1): " + first.getTitle(), 12, MUTED, false));
            }
        }
        page("Donation Drives", p);
    }

    private void registerForSelectedDrive(JTable table, List<DonationDrive> list) {
        if (!(user instanceof NormalUser donor)) {
            return;
        }
        if (!requireVerified()) {
            return;
        }
        int row = table.getSelectedRow();
        if (row < 0) {
            info("Select a donation drive from the table first.");
            return;
        }
        int driveId = Integer.parseInt(table.getValueAt(row, 0).toString());
        DonationDrive selected = null;
        for (DonationDrive d : list) {
            if (d.getId() == driveId) {
                selected = d;
                break;
            }
        }
        if (selected == null) {
            error("Selected drive not found.");
            return;
        }
        try {
            if (LocalDate.parse(selected.getDate()).isBefore(LocalDate.now())) {
                error("Registration for this past drive is closed.");
                return;
            }
            if (Database.isRegisteredForDrive(driveId, donor.getEmail())) {
                error("You are already registered for \"" + selected.getTitle() + "\".");
                return;
            }
            int currentCount = Database.countDriveRegistrations(driveId);
            if (currentCount >= selected.getCapacity()) {
                error("This drive has reached its capacity (" + selected.getCapacity() + ").");
                return;
            }
            Database.registerForDrive(driveId, donor);
            if (selected.getOrganizerEmail() != null && !selected.getOrganizerEmail().isBlank()) {
                User organizer = AppContext.USERS.findByEmail(selected.getOrganizerEmail());
                if (organizer != null) {
                    AppContext.NOTIFICATIONS.sendNotification(organizer, driveId,
                            donor.getName() + " (" + donor.getBloodGroup() + ") registered for drive \"" + selected.getTitle() + "\".",
                            "INFO");
                }
            }
            info("You are registered for \"" + selected.getTitle() + "\" on " + selected.getDate() + ".");
            drives();
        } catch (Exception ex) {
            error("Could not complete drive registration: " + ex.getMessage());
        }
    }

    private void manageDriveRegistrations(JTable table, List<DonationDrive> list) {
        if (!(user instanceof BloodBank || user instanceof Organization)) {
            error("Access denied: Blood Bank or Organization privileges required.");
            return;
        }
        int row = table.getSelectedRow();
        if (row < 0) {
            info("Select one of your donation drives from the table first.");
            return;
        }
        int driveId = Integer.parseInt(table.getValueAt(row, 0).toString());
        DonationDrive selected = null;
        for (DonationDrive d : list) {
            if (d.getId() == driveId) {
                selected = d;
                break;
            }
        }
        if (selected == null || !user.getEmail().equalsIgnoreCase(selected.getOrganizerEmail())) {
            error("Access denied: You can only manage registrations for your own drives.");
            return;
        }

        List<Object[]> regs = Database.getDriveRegistrations(driveId);
        if (regs.isEmpty()) {
            info("No participants have registered for \"" + selected.getTitle() + "\" yet.");
            return;
        }

        String[] cols = {"Reg ID", "Name", "Email", "Phone", "Blood Group", "Status", "Registered At"};
        JTable regTable = tableComponent(cols, regs);
        JScrollPane scroll = new JScrollPane(regTable);
        scroll.setPreferredSize(new Dimension(720, 320));
        scroll.setBorder(new LineBorder(LINE, 1, true));
        scroll.getViewport().setBackground(WHITE);

        JDialog dialog = new JDialog(this, "Drive Registrations", true);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.setLayout(new BorderLayout());

        JPanel header = new JPanel();
        header.setBackground(NAVY);
        header.setBorder(new EmptyBorder(16, 22, 16, 22));
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        JLabel titleLbl = new JLabel(selected.getTitle() + " — Registrations (" + regs.size() + " / " + selected.getCapacity() + ")");
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 17));
        titleLbl.setForeground(WHITE);
        header.add(titleLbl);
        JLabel subLbl = new JLabel(selected.getDate() + "  |  " + selected.getLocation());
        subLbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subLbl.setForeground(new Color(185, 198, 218));
        subLbl.setBorder(new EmptyBorder(4, 0, 0, 0));
        header.add(subLbl);
        dialog.add(header, BorderLayout.NORTH);

        JPanel bodyWrap = new JPanel(new BorderLayout());
        bodyWrap.setBackground(WHITE);
        bodyWrap.setBorder(new EmptyBorder(18, 22, 18, 22));
        bodyWrap.add(scroll, BorderLayout.CENTER);
        dialog.add(bodyWrap, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        footer.setBackground(BG);
        footer.setBorder(new CompoundBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, LINE), new EmptyBorder(0, 14, 0, 14)));
        JButton notifyBtn = button("Notify All Registrants", false);
        JButton attendBtn = button("Mark Selected Attended", true);
        JButton closeBtn = button("Close", false);

        attendBtn.addActionListener(e -> {
            int r = regTable.getSelectedRow();
            if (r < 0) {
                info("Select a participant row first.");
                return;
            }
            int regId = Integer.parseInt(regTable.getValueAt(r, 0).toString());
            Database.updateDriveRegistrationStatus(regId, "ATTENDED");
            regTable.setValueAt("ATTENDED", r, 5);
            info("Attendance marked as ATTENDED for registration #" + regId + ".");
        });

        final DonationDrive targetDrive = selected;
        notifyBtn.addActionListener(e -> {
            JTextField msgField = field("");
            JPanel msgForm = formPanel();
            addFormRow(msgForm, formGbc(), 0, "Message to all registered participants", msgField);
            showFormDialog("Notify Registrants", "Send an update to everyone registered for \"" + targetDrive.getTitle() + "\".", msgForm, "Send Notification", () -> {
                String msg = msgField.getText().trim();
                if (msg.isBlank()) {
                    error("Message cannot be empty.");
                    return false;
                }
                int sent = 0;
                for (Object[] rec : regs) {
                    String recEmail = String.valueOf(rec[2]);
                    User recipient = AppContext.USERS.findByEmail(recEmail);
                    if (recipient != null) {
                        AppContext.NOTIFICATIONS.sendNotification(recipient, driveId,
                                "[" + targetDrive.getTitle() + "] " + msg, "INFO");
                        sent++;
                    }
                }
                info("Notification sent to " + sent + " registered participant(s).");
                return true;
            });
        });

        closeBtn.addActionListener(e -> dialog.dispose());
        footer.add(notifyBtn);
        footer.add(attendBtn);
        footer.add(closeBtn);
        dialog.add(footer, BorderLayout.SOUTH);

        dialog.getRootPane().registerKeyboardAction(e -> dialog.dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void addDrive() {
        if (!(user instanceof BloodBank || user instanceof Organization)) {
            error("Access denied: Blood Bank or Organization privileges required.");
            return;
        }
        if (!requireVerified()) {
            return;
        }
        JTextField title = field("");
        JTextField date = field(LocalDate.now().plusDays(10).toString());
        JTextField location = field("");
        JTextField capacity = field("30");

        JPanel form = formPanel();
        GridBagConstraints gbc = formGbc();
        int row = 0;
        row = addFormRow(form, gbc, row, "Drive Title", title);
        row = addFormRow(form, gbc, row, "Date (YYYY-MM-DD)", date);
        row = addFormRow(form, gbc, row, "Location / Venue", location);
        addFormRow(form, gbc, row, "Capacity", capacity);

        showFormDialog("Create Donation Drive", "Schedule a new community blood donation drive.", form, "Save Drive", () -> {
            try {
                Validation.validateText(title.getText(), "Title");
                Validation.validateText(date.getText(), "Date");
                Validation.validateAddress(location.getText());
                int cap = Integer.parseInt(capacity.getText().trim());
                Validation.validateUnits(cap);
                String organizerName = (user instanceof Organization org) ? org.getOrganizationName() : user.getName();
                int id = drives.add(user.getId(), new DonationDrive(0, title.getText().trim(), organizerName,
                        date.getText().trim(), location.getText().trim(), cap, user.getEmail()));
                info("Donation drive saved with ID #" + id + ".");
                drives();
                return true;
            } catch (Exception e) {
                error("Invalid drive data: " + e.getMessage());
                return false;
            }
        });
    }

    private void bloodBanks() {
        JPanel p = vertical();
        p.add(label("Registered Blood Banks", 15, NAVY, true));
        p.add(Box.createVerticalStrut(8));
        List<Object[]> rows = new ArrayList<>();
        for (User u : AppContext.USERS.getAll()) {
            if (u instanceof BloodBank bb) {
                rows.add(new Object[]{bb.getOrganizationName(), bb.getEmail(), bb.getPhone(),
                        bb.getLocation() != null ? bb.getLocation().getAddress() : "N/A",
                        bb.isVerified() ? "Verified" : "Pending"});
            }
        }
        p.add(styledTableScroll(new String[]{"Organization", "Email", "Phone", "Location", "Status"}, rows));
        page("Blood Banks", p);
    }

    private void notifications() {
        List<Notification> list = AppContext.NOTIFICATIONS.getNotificationsFor(user.getEmail());
        JPanel p = vertical();
        p.add(label("Your Notifications (" + list.size() + ")", 15, NAVY, true));
        p.add(Box.createVerticalStrut(8));

        if (list.isEmpty()) {
            JPanel empty = card();
            empty.setLayout(new BoxLayout(empty, BoxLayout.Y_AXIS));
            empty.add(label("No new notifications.", 14, MUTED, false));
            p.add(empty);
            page("Notifications", p);
            return;
        }

        List<Object[]> rows = new ArrayList<>();
        for (Notification n : list) {
            rows.add(new Object[]{n.getId(), n.getRequestId(), n.getMessage(), n.getCreatedAt(), n.getStatus()});
        }
        JTable table = tableComponent(new String[]{"ID", "Request ID", "Message", "Created At", "Status"}, rows);
        p.add(new JScrollPane(table));

        if (list.stream().anyMatch(n -> "PENDING".equalsIgnoreCase(n.getStatus()))) {
            p.add(Box.createVerticalStrut(12));
            JButton respondBtn = button("Respond to Selected Notification", true);
            respondBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
            respondBtn.addActionListener(e -> {
                int row = table.getSelectedRow();
                if (row < 0) {
                    info("Select a pending notification row first.");
                    return;
                }
                int nid = Integer.parseInt(table.getValueAt(row, 0).toString());
                JComboBox<String> choiceBox = styledCombo(new String[]{"ACCEPTED", "REJECTED"});
                JPanel form = formPanel();
                addFormRow(form, formGbc(), 0, "Response for Notification #" + nid, choiceBox);
                showFormDialog("Respond to Notification", "Accept or decline this blood coordination notification.", form, "Submit Response", () -> {
                    String choice = String.valueOf(choiceBox.getSelectedItem());
                    if (AppContext.NOTIFICATIONS.respond(nid, user.getEmail(), choice)) {
                        info("Notification #" + nid + " updated to " + choice + ".");
                        notifications();
                    }
                    return true;
                });
            });
            p.add(respondBtn);
        }
        page("Notifications", p);
    }

    private void profile() {
        user.displayDetails();
        JPanel p = vertical();
        p.add(toolbar("Account Profile", "Edit Profile", this::editProfile));
        p.add(Box.createVerticalStrut(12));

        JPanel headerCard = card();
        headerCard.setLayout(new BorderLayout(12, 6));
        headerCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        headerCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 96));

        JPanel titleBox = new JPanel();
        titleBox.setOpaque(false);
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        titleBox.add(label(user.getName(), 21, NAVY, true));
        titleBox.add(Box.createVerticalStrut(4));
        titleBox.add(label(user.getRole().replace('_', ' ') + "  •  " + user.getEmail(), 13, MUTED, false));
        headerCard.add(titleBox, BorderLayout.WEST);

        JLabel badge = label(user.isVerified() ? "Verified Account" : "Pending Verification", 12,
                user.isVerified() ? NAVY : RED, true);
        badge.setBorder(new CompoundBorder(new LineBorder(user.isVerified() ? LINE : RED, 1, true), new EmptyBorder(6, 12, 6, 12)));
        JPanel badgeWrap = new JPanel(new GridBagLayout());
        badgeWrap.setOpaque(false);
        badgeWrap.add(badge);
        headerCard.add(badgeWrap, BorderLayout.EAST);
        p.add(headerCard);
        p.add(Box.createVerticalStrut(14));

        JPanel detailsCard = card();
        detailsCard.setLayout(new GridLayout(0, 2, 24, 16));
        detailsCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        detailsCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 320));

        addProfileField(detailsCard, "Full Name", user.getName());
        addProfileField(detailsCard, "Email Address", user.getEmail());
        addProfileField(detailsCard, "Phone Number", user.getPhone());
        Location loc = user.getLocation();
        addProfileField(detailsCard, "Country", loc != null && !loc.getCountry().isBlank() ? loc.getCountry() : "—");
        addProfileField(detailsCard, "City", loc != null && !loc.getCity().isBlank() ? loc.getCity() : "—");
        addProfileField(detailsCard, "Area", loc != null && !loc.getArea().isBlank() ? loc.getArea() : "—");
        addProfileField(detailsCard, "Street Address", loc != null && !loc.getStreetAddress().isBlank() ? loc.getStreetAddress() : (loc != null ? loc.getAddress() : "—"));
        addProfileField(detailsCard, "Map Coordinates", loc != null ? String.format("%.4f, %.4f", loc.getLatitude(), loc.getLongitude()) : "—");

        if (user instanceof NormalUser d) {
            addProfileField(detailsCard, "Blood Group", d.getBloodGroup());
            addProfileField(detailsCard, "Donation Availability", d.isAvailable() ? "Available to Donate" : "Not Available");
            addProfileField(detailsCard, "Total Donations", String.valueOf(d.getDonations()));
            String last = (d.getLastDonationDate() == null || d.getLastDonationDate().isBlank())
                    ? "None" : d.getLastDonationDate();
            addProfileField(detailsCard, "Last Donation Date", last);
        } else if (user instanceof Organization org) {
            addProfileField(detailsCard, "Organization Name", org.getOrganizationName());
        }
        p.add(detailsCard);

        if (user instanceof NormalUser d) {
            p.add(Box.createVerticalStrut(14));
            JPanel availCard = card();
            availCard.setLayout(new BorderLayout());
            availCard.setAlignmentX(Component.LEFT_ALIGNMENT);
            availCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));

            JCheckBox availCheck = new JCheckBox("I am currently available to donate blood", d.isAvailable());
            availCheck.setFont(new Font("Segoe UI", Font.BOLD, 13));
            availCheck.setForeground(NAVY);
            availCheck.setBackground(WHITE);
            availCheck.setFocusPainted(false);
            availCheck.addActionListener(e -> {
                d.setAvailable(availCheck.isSelected());
                AppContext.USERS.update(d);
                info("Donation availability updated to: " + (d.isAvailable() ? "Available" : "Not Available") + ".");
                profile();
            });
            availCard.add(availCheck, BorderLayout.WEST);
            p.add(availCard);
        }

        page("My Profile", p);
    }

    private void addProfileField(JPanel grid, String title, String value) {
        JPanel item = new JPanel();
        item.setOpaque(false);
        item.setLayout(new BoxLayout(item, BoxLayout.Y_AXIS));
        item.add(label(title.toUpperCase(), 11, MUTED, true));
        item.add(Box.createVerticalStrut(4));
        item.add(label(value != null && !value.isBlank() ? value : "—", 14, NAVY, false));
        grid.add(item);
    }

    private void editProfile() {
        Location ul = user.getLocation();
        JTextField nameField = field(user.getName());
        JTextField phoneField = field(user.getPhone());
        JTextField countryField = field(ul != null && !ul.getCountry().isBlank() ? ul.getCountry() : "Pakistan");
        JTextField cityField = field(ul != null ? ul.getCity() : "");
        JTextField areaField = field(ul != null ? ul.getArea() : "");
        JTextField streetField = field(ul != null ? ul.getStreetAddress() : "");
        JComboBox<String> groupBox = styledCombo(new String[]{"A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"});
        JCheckBox availBox = new JCheckBox("Available to donate blood");
        availBox.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        availBox.setForeground(NAVY);
        availBox.setBackground(WHITE);
        JTextField orgField = field("");

        JPanel form = formPanel();
        GridBagConstraints gbc = formGbc();
        int row = 0;
        row = addFormRow(form, gbc, row, "Full Name", nameField);
        row = addFormRow(form, gbc, row, "Phone Number (10-15 digits, e.g. +923001234567)", phoneField);
        row = addFormRow(form, gbc, row, "Country", countryField);
        row = addFormRow(form, gbc, row, "City", cityField);
        row = addFormRow(form, gbc, row, "Area / Sector", areaField);
        row = addFormRow(form, gbc, row, "Street Address", streetField);

        if (user instanceof NormalUser d) {
            groupBox.setSelectedItem(d.getBloodGroup());
            availBox.setSelected(d.isAvailable());
            row = addFormRow(form, gbc, row, "Blood Group", groupBox);
            addFormRow(form, gbc, row, "Donation Availability", availBox);
        } else if (user instanceof Organization org) {
            orgField.setText(org.getOrganizationName());
            addFormRow(form, gbc, row, "Organization Name", orgField);
        }

        showFormDialog("Edit Profile", "Location is geocoded via OpenStreetMap for accurate matching.", form, "Save Changes", () -> {
            try {
                String newName = nameField.getText().trim();
                String newPhone = phoneField.getText().trim();
                Validation.validateText(newName, "Name");
                Validation.validatePhone(newPhone);
                Location newLoc = AppContext.LOCATIONS.resolveLocation(
                        countryField.getText().trim(),
                        cityField.getText().trim(),
                        areaField.getText().trim(),
                        streetField.getText().trim());

                if (user instanceof NormalUser d) {
                    String newBg = String.valueOf(groupBox.getSelectedItem());
                    Validation.validateBloodGroup(newBg);
                    d.setBloodGroup(newBg);
                    d.setAvailable(availBox.isSelected());
                } else if (user instanceof Organization org) {
                    String newOrg = orgField.getText().trim();
                    Validation.validateText(newOrg, "Organization Name");
                    org.setOrganizationName(newOrg);
                }

                user.setName(newName);
                user.setPhone(newPhone);
                user.setLocation(newLoc);
                AppContext.USERS.update(user);
                userNameLabel.setText(user.getName());
                info("Your profile has been updated.");
                profile();
                return true;
            } catch (InvalidRequestException ex) {
                error(ex.getMessage());
                return false;
            }
        });
    }

    private void bankRequests() {
        if (!(user instanceof BloodBank || user instanceof Admin)) {
            error("Access denied: Blood Bank or Admin privileges required.");
            return;
        }
        List<BloodRequest> list = requests.getPrioritizedRequests();
        String[] cols = {"ID", "Requester", "Blood Group", "Required", "Remaining", "Urgency", "Location", "Status"};
        List<Object[]> rows = new ArrayList<>();
        for (BloodRequest r : list) {
            rows.add(new Object[]{r.getId(), r.getRequester(), r.getBloodGroup(), r.getRequiredUnits(),
                    r.getRemainingUnits(), r.getUrgency(), r.getCity(), r.getStatus()});
        }
        JTable table = tableComponent(cols, rows);
        JPanel p = vertical();
        p.add(toolbar("Prioritized Blood Requests", "Update Status", () -> {
            int row = table.getSelectedRow();
            String prefill = row >= 0 ? table.getValueAt(row, 0).toString() : "";
            updateRequestStatus(prefill);
        }));
        p.add(Box.createVerticalStrut(8));
        p.add(new JScrollPane(table));
        page("Blood Requests", p);
    }

    private void updateRequestStatus(String prefillId) {
        if (!(user instanceof BloodBank || user instanceof Admin)) {
            error("Access denied: Blood Bank or Admin privileges required.");
            return;
        }
        if (!requireVerified()) {
            return;
        }
        JTextField idField = field(prefillId);
        JComboBox<RequestStatus> statusBox = styledCombo(RequestStatus.values());

        JPanel form = formPanel();
        GridBagConstraints gbc = formGbc();
        int row = 0;
        row = addFormRow(form, gbc, row, "Request ID", idField);
        addFormRow(form, gbc, row, "New Status", statusBox);

        showFormDialog("Update Request Status", "Change the coordination status for a blood request.", form, "Update Status", () -> {
            try {
                BloodRequest r = requests.findRequest(Integer.parseInt(idField.getText().trim()));
                if (r == null) {
                    error("Request not found.");
                    return false;
                }
                r.setStatus((RequestStatus) statusBox.getSelectedItem());
                Database.saveRequest(r);
                AppData.saveRequests(requests.getRequests());
                info("Request #" + r.getId() + " updated to " + r.getStatus() + ".");
                bankRequests();
                return true;
            } catch (NumberFormatException e) {
                error("Invalid request ID.");
                return false;
            }
        });
    }

    private void inventory() {
        if (!(user instanceof BloodBank)) {
            error("Access denied: Blood Bank privileges required.");
            return;
        }
        List<BloodUnit> owned = bank.getByBankEmail(user.getEmail());
        JPanel p = vertical();
        p.add(toolbar("Your Blood Bank Inventory (" + owned.size() + ")", "Add Unit", this::addBloodUnit));
        p.add(Box.createVerticalStrut(8));
        if (owned.isEmpty()) {
            JPanel empty = card();
            empty.setLayout(new BoxLayout(empty, BoxLayout.Y_AXIS));
            empty.add(label("No blood units recorded for your blood bank yet", 16, NAVY, true));
            empty.add(Box.createVerticalStrut(6));
            empty.add(label("Click 'Add Unit' above to register blood units owned by your facility.", 13, MUTED, false));
            p.add(empty);
        } else {
            p.add(styledTableScroll(unitColumns(), unitRows(owned)));
        }
        page("Blood Inventory", p);
    }

    private void addBloodUnit() {
        if (!(user instanceof BloodBank)) {
            error("Access denied: Blood Bank privileges required.");
            return;
        }
        if (!requireVerified()) {
            return;
        }
        JTextField idField = field("");
        JComboBox<String> groupBox = styledCombo(new String[]{"A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"});
        JTextField colField = field(LocalDate.now().toString());
        JTextField expField = field(LocalDate.now().plusDays(30).toString());
        JCheckBox screened = new JCheckBox("Screening completed by authorized staff", true);
        screened.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        screened.setForeground(NAVY);
        screened.setBackground(WHITE);

        JPanel form = formPanel();
        GridBagConstraints gbc = formGbc();
        int row = 0;
        row = addFormRow(form, gbc, row, "Unit ID", idField);
        row = addFormRow(form, gbc, row, "Blood Group", groupBox);
        row = addFormRow(form, gbc, row, "Collection Date (YYYY-MM-DD)", colField);
        row = addFormRow(form, gbc, row, "Expiry Date (YYYY-MM-DD)", expField);
        addFormRow(form, gbc, row, "Screening Status", screened);

        showFormDialog("Add Blood Unit", "Record a new blood unit in inventory.", form, "Save Unit", () -> {
            try {
                Validation.validateText(idField.getText(), "Unit ID");
                LocalDate c = LocalDate.parse(colField.getText().trim());
                LocalDate e = LocalDate.parse(expField.getText().trim());
                if (e.isBefore(c)) {
                    throw new InvalidRequestException("Expiry date cannot be before collection date.");
                }
                BloodUnit u = new BloodUnit(idField.getText().trim(), String.valueOf(groupBox.getSelectedItem()),
                        c.toString(), e.toString(), screened.isSelected(), user.getEmail());
                bank.add(u);
                info("Blood unit " + u.getUnitId() + " added to inventory.");
                inventory();
                return true;
            } catch (Exception ex) {
                error("Invalid unit data: " + ex.getMessage());
                return false;
            }
        });
    }

    private void screening() {
        if (!(user instanceof BloodBank)) {
            error("Access denied: Blood Bank privileges required.");
            return;
        }
        List<BloodUnit> owned = bank.getByBankEmail(user.getEmail());
        JPanel p = vertical();
        p.add(label("Medical Screening Records (" + owned.size() + ")", 15, NAVY, true));
        p.add(Box.createVerticalStrut(8));
        List<Object[]> rows = new ArrayList<>();
        for (BloodUnit u : owned) {
            rows.add(new Object[]{u.getUnitId(), u.getBloodGroup(), u.isScreened() ? "Screened / Suitable" : "Unscreened"});
        }
        p.add(styledTableScroll(new String[]{"Unit ID", "Blood Group", "Screening Status"}, rows));
        p.add(Box.createVerticalStrut(10));
        p.add(label("Medical screening is recorded by authorized staff; the system does not diagnose disease.", 12, MUTED, false));
        page("Screening Records", p);
    }

    private void expiry() {
        if (!(user instanceof BloodBank)) {
            error("Access denied: Blood Bank privileges required.");
            return;
        }
        List<BloodUnit> owned = bank.getByBankEmail(user.getEmail());
        JPanel p = vertical();
        p.add(label("Blood Unit Expiry Tracking (" + owned.size() + ")", 15, NAVY, true));
        p.add(Box.createVerticalStrut(8));
        p.add(styledTableScroll(unitColumns(), unitRows(owned)));
        page("Expiry Tracking", p);
    }

    private void adminUsers() {
        if (!(user instanceof Admin)) {
            error("Access denied: Admin privileges required.");
            return;
        }
        List<User> all = AppContext.USERS.getAll();
        List<Object[]> rows = new ArrayList<>();
        for (User u : all) {
            rows.add(new Object[]{u.getId(), u.getName(), u.getEmail(), u.getRole(), u.isVerified() ? "Yes" : "Pending"});
        }
        JTable table = tableComponent(new String[]{"ID", "Name", "Email", "Role", "Verified"}, rows);

        JPanel p = vertical();
        JPanel top = new JPanel(new BorderLayout(10, 0));
        top.setOpaque(false);
        top.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        top.add(label("Registered System Users (" + all.size() + ")", 15, NAVY, true), BorderLayout.WEST);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        JButton restrictBtn = button("Add Restriction", false);
        restrictBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            String prefill = row >= 0 ? table.getValueAt(row, 2).toString() : "";
            adminAddRestriction(prefill);
        });
        JButton verifyBtn = button("Verify User", true);
        verifyBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            String prefill = row >= 0 ? table.getValueAt(row, 2).toString() : "";
            adminVerifyUser(prefill);
        });
        actions.add(restrictBtn);
        actions.add(verifyBtn);
        top.add(actions, BorderLayout.EAST);

        p.add(top);
        p.add(Box.createVerticalStrut(8));
        p.add(new JScrollPane(table));
        page("Users", p);
    }

    private void adminVerifyUser(String prefillEmail) {
        if (!(user instanceof Admin)) {
            error("Access denied: Admin privileges required.");
            return;
        }
        JTextField emailField = field(prefillEmail);
        JPanel form = formPanel();
        addFormRow(form, formGbc(), 0, "User Email to Verify", emailField);

        showFormDialog("Verify User Account", "Approve a registered user account for full platform access.", form, "Verify User", () -> {
            String em = emailField.getText().trim();
            if (em.isBlank()) {
                error("User email is required.");
                return false;
            }
            User t = AppContext.USERS.findByEmail(em);
            if (t == null) {
                error("User not found.");
                return false;
            }
            t.setVerified(true);
            AppContext.USERS.update(t);
            AppContext.NOTIFICATIONS.sendNotification(t, 0, "Your account has been verified by Admin.", "INFO");
            info("Verified: " + t.getName() + " (" + t.getEmail() + ")");
            adminUsers();
            return true;
        });
    }

    private void adminAddRestriction(String prefillEmail) {
        if (!(user instanceof Admin)) {
            error("Access denied: Admin privileges required.");
            return;
        }
        JTextField em = field(prefillEmail);
        JTextField reason = field("");
        JCheckBox perm = new JCheckBox("Permanent medical restriction");
        perm.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        perm.setForeground(NAVY);
        perm.setBackground(WHITE);
        JTextField end = field(LocalDate.now().plusDays(30).toString());
        perm.addActionListener(e -> end.setEnabled(!perm.isSelected()));

        JPanel form = formPanel();
        GridBagConstraints gbc = formGbc();
        int row = 0;
        row = addFormRow(form, gbc, row, "Donor Email", em);
        row = addFormRow(form, gbc, row, "Restriction Reason", reason);
        row = addFormRow(form, gbc, row, "Restriction Type", perm);
        addFormRow(form, gbc, row, "End Date (YYYY-MM-DD)", end);

        showFormDialog("Add Medical Restriction", "Record a temporary or permanent donation restriction.", form, "Save Restriction", () -> {
            User t = AppContext.USERS.findByEmail(em.getText().trim());
            if (!(t instanceof NormalUser donor)) {
                error("Donor not found.");
                return false;
            }
            try {
                Validation.validateText(reason.getText(), "Reason");
                String endDate = perm.isSelected() ? null : end.getText().trim();
                if (!perm.isSelected()) {
                    LocalDate.parse(endDate);
                }
                MedicalRestriction r = new MedicalRestriction(reason.getText().trim(), perm.isSelected(), endDate);
                donor.addRestriction(r);
                Database.saveRestriction(donor.getEmail(), r);
                info("Restriction added for " + donor.getName() + ":\n" + r);
                return true;
            } catch (Exception ex) {
                error("Invalid restriction data: " + ex.getMessage());
                return false;
            }
        });
    }

    private String[] unitColumns() {
        return new String[]{"Unit ID", "Blood Group", "Collected", "Expiry", "Screened", "State"};
    }

    private List<Object[]> unitRows(List<BloodUnit> units) {
        List<Object[]> rows = new ArrayList<>();
        for (BloodUnit u : units) {
            String state = !u.isScreened() ? "UNSCREENED" : (u.isExpired() ? "EXPIRED" : "AVAILABLE");
            rows.add(new Object[]{u.getUnitId(), u.getBloodGroup(), u.getCollectionDate(),
                    u.getExpiryDate(), u.isScreened() ? "Yes" : "No", state});
        }
        return rows;
    }

    private static JButton button(String s, boolean primary) {
        JButton b = new JButton(s);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setForeground(primary ? WHITE : NAVY);
        b.setBackground(primary ? RED : WHITE);
        b.setOpaque(true);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(new CompoundBorder(new LineBorder(primary ? RED : LINE, 1, true), new EmptyBorder(9, 16, 9, 16)));
        return b;
    }

    private static JLabel label(String s, int size, Color color, boolean bold) {
        JLabel l = new JLabel(s);
        l.setFont(new Font("Segoe UI", bold ? Font.BOLD : Font.PLAIN, size));
        l.setForeground(color);
        return l;
    }

    private static JPanel card() {
        JPanel p = new JPanel();
        p.setBackground(WHITE);
        p.setBorder(new CompoundBorder(new LineBorder(LINE, 1, true), new EmptyBorder(18, 18, 18, 18)));
        return p;
    }

    private static JTextField field(String initial) {
        JTextField f = new JTextField(initial);
        f.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        f.setForeground(NAVY);
        f.setBackground(WHITE);
        f.setBorder(new CompoundBorder(new LineBorder(LINE, 1, true), new EmptyBorder(8, 10, 8, 10)));
        return f;
    }

    private static <T> JComboBox<T> styledCombo(T[] items) {
        JComboBox<T> box = new JComboBox<>(items);
        box.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        box.setForeground(NAVY);
        box.setBackground(WHITE);
        box.setBorder(new LineBorder(LINE, 1, true));
        return box;
    }

    private JPanel toolbar(String title, String action, Runnable run) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.add(label(title, 15, NAVY, true), BorderLayout.WEST);
        JButton b = button(action, true);
        b.addActionListener(e -> run.run());
        p.add(b, BorderLayout.EAST);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        return p;
    }

    private JTable tableComponent(String[] cols, List<Object[]> rows) {
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        for (Object[] row : rows) {
            model.addRow(row);
        }
        JTable t = new JTable(model);
        t.setRowHeight(30);
        t.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        t.setForeground(NAVY);
        t.setBackground(WHITE);
        t.setGridColor(LINE);
        t.setShowVerticalLines(false);
        t.setSelectionBackground(new Color(235, 240, 250));
        t.setSelectionForeground(NAVY);
        t.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        t.getTableHeader().setForeground(NAVY);
        t.getTableHeader().setBackground(BG);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer();
        cellRenderer.setBorder(new EmptyBorder(0, 8, 0, 8));
        for (int i = 0; i < t.getColumnCount(); i++) {
            t.getColumnModel().getColumn(i).setCellRenderer(cellRenderer);
        }
        return t;
    }

    private JScrollPane styledTableScroll(String[] cols, List<Object[]> rows) {
        JScrollPane scroll = new JScrollPane(tableComponent(cols, rows));
        scroll.setBorder(new LineBorder(LINE, 1, true));
        scroll.getViewport().setBackground(WHITE);
        return scroll;
    }

    private JPanel formPanel() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(WHITE);
        return p;
    }

    private GridBagConstraints formGbc() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.gridx = 0;
        return gbc;
    }

    private int addFormRow(JPanel form, GridBagConstraints gbc, int row, String labelText, JComponent input) {
        JLabel lbl = new JLabel(labelText);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(NAVY);
        gbc.gridy = row++;
        gbc.insets = new Insets(row == 1 ? 0 : 10, 0, 4, 0);
        form.add(lbl, gbc);

        if (!(input instanceof JCheckBox)) {
            input.setPreferredSize(new Dimension(350, 38));
        }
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
        JButton cancelBtn = button("Cancel", false);
        JButton okBtn = button(okText, true);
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
        dialog.setMinimumSize(new Dimension(440, Math.min(dialog.getPreferredSize().height, 620)));
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
        return confirmed[0];
    }

    private void info(String message) {
        showAlert("LifeLink", message, false);
    }

    private void error(String message) {
        showAlert("Operation failed", message, true);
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

        JPanel box = new JPanel();
        box.setBackground(WHITE);
        box.setBorder(new EmptyBorder(20, 22, 16, 24));
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titleLbl.setForeground(isError ? RED : NAVY);
        titleLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        box.add(titleLbl);
        box.add(Box.createVerticalStrut(8));

        String safeMsg = message == null ? "Unexpected error." : message.replace("\n", "<br>");
        JLabel msgLbl = new JLabel("<html><div style='width:340px;'>" + safeMsg + "</div></html>");
        msgLbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        msgLbl.setForeground(MUTED);
        msgLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        box.add(msgLbl);
        dialog.add(box, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        footer.setBackground(BG);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, LINE));
        JButton okBtn = button("OK", true);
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
