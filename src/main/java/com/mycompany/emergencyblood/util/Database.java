package com.mycompany.emergencyblood.util;

import com.mycompany.emergencyblood.model.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

// Simple MS Access JDBC helper using UCanAccess (no native ODBC required).
public class Database {
    private static String dbFile = "emergency_blood.accdb";

    public static String getUrl() {
        return "jdbc:ucanaccess://" + dbFile + ";newDatabaseVersion=V2010";
    }

    public static void setDbFile(String path) {
        if (path != null && !path.isBlank()) {
            dbFile = path;
        }
    }

    public static String getDbFile() {
        return dbFile;
    }

    public static Connection connect() throws SQLException {
        return DriverManager.getConnection(getUrl());
    }

    private static boolean tableExists(Connection c, String tableName) throws SQLException {
        DatabaseMetaData meta = c.getMetaData();
        try (ResultSet rs = meta.getTables(null, null, tableName, new String[]{"TABLE"})) {
            if (rs.next()) {
                return true;
            }
        }
        try (ResultSet rs = meta.getTables(null, null, tableName.toUpperCase(), new String[]{"TABLE"})) {
            return rs.next();
        }
    }

    public static void initialize() {
        try (Connection c = connect();
             Statement s = c.createStatement()) {

            if (!tableExists(c, "users")) {
                s.executeUpdate(
                        "CREATE TABLE users (" +
                        "id INTEGER PRIMARY KEY, " +
                        "name VARCHAR(255), " +
                        "email VARCHAR(255), " +
                        "phone VARCHAR(50), " +
                        "user_password VARCHAR(255), " +
                        "user_role VARCHAR(50), " +
                        "blood_group VARCHAR(20), " +
                        "org_name VARCHAR(255), " +
                        "available BOOLEAN, " +
                        "verified BOOLEAN, " +
                        "address VARCHAR(255), " +
                        "lat DOUBLE, " +
                        "lon DOUBLE, " +
                        "last_donation_date VARCHAR(50))"
                );
            }

            if (!tableExists(c, "blood_requests")) {
                s.executeUpdate(
                        "CREATE TABLE blood_requests (" +
                        "id INTEGER PRIMARY KEY, " +
                        "requester VARCHAR(255), " +
                        "blood_group VARCHAR(20), " +
                        "units INTEGER, " +
                        "committed_units INTEGER, " +
                        "confirmed_units INTEGER, " +
                        "urgency VARCHAR(50), " +
                        "city VARCHAR(255), " +
                        "lat DOUBLE, " +
                        "lon DOUBLE, " +
                        "radius_km DOUBLE, " +
                        "req_status VARCHAR(50))"
                );
            }

            if (!tableExists(c, "drives")) {
                s.executeUpdate(
                        "CREATE TABLE drives (" +
                        "id INTEGER PRIMARY KEY, " +
                        "title VARCHAR(255), " +
                        "organizer VARCHAR(255), " +
                        "drive_date VARCHAR(50), " +
                        "location VARCHAR(255), " +
                        "capacity INTEGER, " +
                        "organizer_email VARCHAR(255))"
                );
            } else {
                try {
                    s.executeUpdate("ALTER TABLE drives ADD COLUMN organizer_email VARCHAR(255)");
                } catch (SQLException ignored) {
                }
            }

            if (!tableExists(c, "blood_units")) {
                s.executeUpdate(
                        "CREATE TABLE blood_units (" +
                        "unit_id VARCHAR(50) PRIMARY KEY, " +
                        "blood_group VARCHAR(20), " +
                        "col_date VARCHAR(50), " +
                        "exp_date VARCHAR(50), " +
                        "screened BOOLEAN, " +
                        "bank_email VARCHAR(255))"
                );
            } else {
                try {
                    s.executeUpdate("ALTER TABLE blood_units ADD COLUMN bank_email VARCHAR(255)");
                } catch (SQLException ignored) {
                }
            }

            if (!tableExists(c, "donations")) {
                s.executeUpdate(
                        "CREATE TABLE donations (" +
                        "id INTEGER PRIMARY KEY, " +
                        "donor_email VARCHAR(255), " +
                        "request_id INTEGER, " +
                        "donation_date VARCHAR(50), " +
                        "blood_group VARCHAR(20), " +
                        "units INTEGER, " +
                        "location VARCHAR(255))"
                );
            }

            if (!tableExists(c, "medical_restrictions")) {
                s.executeUpdate(
                        "CREATE TABLE medical_restrictions (" +
                        "id INTEGER PRIMARY KEY, " +
                        "donor_email VARCHAR(255), " +
                        "reason VARCHAR(255), " +
                        "permanent BOOLEAN, " +
                        "end_date VARCHAR(50))"
                );
            }

            if (!tableExists(c, "notifications")) {
                s.executeUpdate(
                        "CREATE TABLE notifications (" +
                        "id INTEGER PRIMARY KEY, " +
                        "recipient_email VARCHAR(255), " +
                        "request_id INTEGER, " +
                        "message VARCHAR(255), " +
                        "created_at VARCHAR(50), " +
                        "notif_status VARCHAR(50))"
                );
            }

            if (!tableExists(c, "drive_registrations")) {
                s.executeUpdate(
                        "CREATE TABLE drive_registrations (" +
                        "id INTEGER PRIMARY KEY, " +
                        "drive_id INTEGER, " +
                        "user_email VARCHAR(255), " +
                        "user_name VARCHAR(255), " +
                        "user_phone VARCHAR(50), " +
                        "blood_group VARCHAR(20), " +
                        "reg_status VARCHAR(50), " +
                        "registered_at VARCHAR(50))"
                );
            }

            seedDefaultData(c, s);
        } catch (SQLException e) {
            System.out.println("MS Access JDBC unavailable: " + e.getMessage());
        }
    }

    private static void seedDefaultData(Connection c, Statement s) throws SQLException {
        if (countRows(s, "users") == 0) {
            String defaultHash = Validation.hashPassword("1234");
            Admin admin = new Admin(1, "System Admin", "admin@demo.com", "03444444444", defaultHash);
            admin.setLocation(new Location("Hyderabad", 25.3960, 68.3578));
            saveUser(c, admin);
        }
    }

    private static int countRows(Statement s, String table) throws SQLException {
        try (ResultSet rs = s.executeQuery("SELECT COUNT(*) FROM " + table)) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    // ---- Users ----
    public static void saveUser(User u) {
        try (Connection c = connect()) {
            saveUser(c, u);
        } catch (SQLException e) {
            System.out.println("MS Access user save error: " + e.getMessage());
        }
    }

    private static void saveUser(Connection c, User u) throws SQLException {
        String bloodGroup = u instanceof NormalUser n ? n.getBloodGroup() : null;
        String orgName = u instanceof Organization o ? o.getOrganizationName() : null;
        boolean available = u instanceof NormalUser n && n.isAvailable();
        String lastDon = u instanceof NormalUser n ? n.getLastDonationDate() : null;
        String addr = u.getLocation() != null ? u.getLocation().getAddress() : null;
        double lat = u.getLocation() != null ? u.getLocation().getLatitude() : 0.0;
        double lon = u.getLocation() != null ? u.getLocation().getLongitude() : 0.0;

        String updateSql = "UPDATE users SET name=?, email=?, phone=?, user_password=?, user_role=?, blood_group=?, "
                + "org_name=?, available=?, verified=?, address=?, lat=?, lon=?, last_donation_date=? WHERE id=?";
        int updated;
        try (PreparedStatement p = c.prepareStatement(updateSql)) {
            p.setString(1, u.getName());
            p.setString(2, u.getEmail());
            p.setString(3, u.getPhone());
            p.setString(4, u.getPassword());
            p.setString(5, u.getRole());
            p.setString(6, bloodGroup);
            p.setString(7, orgName);
            p.setBoolean(8, available);
            p.setBoolean(9, u.isVerified());
            p.setString(10, addr);
            p.setDouble(11, lat);
            p.setDouble(12, lon);
            p.setString(13, lastDon);
            p.setInt(14, u.getId());
            updated = p.executeUpdate();
        }
        if (updated == 0) {
            String insertSql = "INSERT INTO users (id, name, email, phone, user_password, user_role, blood_group, "
                    + "org_name, available, verified, address, lat, lon, last_donation_date) "
                    + "VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
            try (PreparedStatement p = c.prepareStatement(insertSql)) {
                p.setInt(1, u.getId());
                p.setString(2, u.getName());
                p.setString(3, u.getEmail());
                p.setString(4, u.getPhone());
                p.setString(5, u.getPassword());
                p.setString(6, u.getRole());
                p.setString(7, bloodGroup);
                p.setString(8, orgName);
                p.setBoolean(9, available);
                p.setBoolean(10, u.isVerified());
                p.setString(11, addr);
                p.setDouble(12, lat);
                p.setDouble(13, lon);
                p.setString(14, lastDon);
                p.executeUpdate();
            }
        }
    }

    public static List<User> getUsers() {
        List<User> list = new ArrayList<>();
        String sql = "SELECT * FROM users ORDER BY id";
        try (Connection c = connect();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            while (rs.next()) {
                int id = rs.getInt("id");
                String name = rs.getString("name");
                String email = rs.getString("email");
                String phone = rs.getString("phone");
                String password = rs.getString("user_password");
                String role = rs.getString("user_role");
                String bloodGroup = rs.getString("blood_group");
                String orgName = rs.getString("org_name");
                boolean available = rs.getBoolean("available");
                boolean verified = rs.getBoolean("verified");
                String addr = rs.getString("address");
                double lat = rs.getDouble("lat");
                double lon = rs.getDouble("lon");
                String lastDon = rs.getString("last_donation_date");

                User u;
                if ("BLOOD_BANK".equalsIgnoreCase(role)) {
                    u = new BloodBank(id, name, email, phone, password, orgName);
                } else if ("ORGANIZATION".equalsIgnoreCase(role)) {
                    u = new Organization(id, name, email, phone, password, orgName);
                } else if ("ADMIN".equalsIgnoreCase(role)) {
                    u = new Admin(id, name, email, phone, password);
                } else {
                    NormalUser n = new NormalUser(id, name, email, phone, password, bloodGroup);
                    n.setAvailable(available);
                    n.setLastDonationDate(lastDon);
                    u = n;
                }
                u.setVerified(verified);
                if (addr != null && !addr.isBlank()) {
                    u.setLocation(new Location(addr, lat, lon));
                }
                list.add(u);
            }

            // Load donation history and medical restrictions for donors
            for (User u : list) {
                if (u instanceof NormalUser donor) {
                    loadDonationsFor(c, donor);
                    loadRestrictionsFor(c, donor);
                }
            }
        } catch (SQLException e) {
            System.out.println("MS Access user read error: " + e.getMessage());
        }
        return list;
    }

    // ---- Donations & Medical Restrictions ----
    public static void saveDonation(String donorEmail, Donation d) {
        try (Connection c = connect()) {
            int nextId = 1;
            try (Statement s = c.createStatement(); ResultSet rs = s.executeQuery("SELECT MAX(id) FROM donations")) {
                if (rs.next()) nextId = rs.getInt(1) + 1;
            }
            String sql = "INSERT INTO donations (id, donor_email, request_id, donation_date, blood_group, units, location) VALUES (?,?,?,?,?,?,?)";
            try (PreparedStatement p = c.prepareStatement(sql)) {
                p.setInt(1, nextId);
                p.setString(2, donorEmail);
                p.setInt(3, d.getRequestId());
                p.setString(4, d.getDate());
                p.setString(5, d.getBloodGroup());
                p.setInt(6, d.getUnits());
                p.setString(7, d.getLocation());
                p.executeUpdate();
            }
        } catch (SQLException e) {
            System.out.println("MS Access donation save error: " + e.getMessage());
        }
    }

    private static void loadDonationsFor(Connection c, NormalUser donor) throws SQLException {
        String sql = "SELECT request_id, donation_date, blood_group, units, location FROM donations WHERE donor_email=? ORDER BY id";
        try (PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, donor.getEmail());
            try (ResultSet rs = p.executeQuery()) {
                while (rs.next()) {
                    donor.addDonation(new Donation(
                            rs.getInt("request_id"),
                            rs.getString("donation_date"),
                            rs.getString("blood_group"),
                            rs.getInt("units"),
                            rs.getString("location")
                    ));
                }
            }
        }
    }

    public static void saveRestriction(String donorEmail, MedicalRestriction r) {
        try (Connection c = connect()) {
            int nextId = 1;
            try (Statement s = c.createStatement(); ResultSet rs = s.executeQuery("SELECT MAX(id) FROM medical_restrictions")) {
                if (rs.next()) nextId = rs.getInt(1) + 1;
            }
            String sql = "INSERT INTO medical_restrictions (id, donor_email, reason, permanent, end_date) VALUES (?,?,?,?,?)";
            try (PreparedStatement p = c.prepareStatement(sql)) {
                p.setInt(1, nextId);
                p.setString(2, donorEmail);
                p.setString(3, r.getReason());
                p.setBoolean(4, r.isPermanent());
                p.setString(5, r.getEndDate());
                p.executeUpdate();
            }
        } catch (SQLException e) {
            System.out.println("MS Access restriction save error: " + e.getMessage());
        }
    }

    private static void loadRestrictionsFor(Connection c, NormalUser donor) throws SQLException {
        String sql = "SELECT reason, permanent, end_date FROM medical_restrictions WHERE donor_email=? ORDER BY id";
        try (PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, donor.getEmail());
            try (ResultSet rs = p.executeQuery()) {
                while (rs.next()) {
                    donor.addRestriction(new MedicalRestriction(
                            rs.getString("reason"),
                            rs.getBoolean("permanent"),
                            rs.getString("end_date")
                    ));
                }
            }
        }
    }

    // ---- Blood Requests ----
    public static void saveRequest(int id, String requester, String group, int units, String urgency, String city) {
        saveRequest(new BloodRequest(id, requester, group, units, urgency, city));
    }

    public static void saveRequest(BloodRequest r) {
        try (Connection c = connect()) {
            saveRequest(c, r);
        } catch (SQLException e) {
            System.out.println("MS Access save error: " + e.getMessage());
        }
    }

    private static void saveRequest(Connection c, BloodRequest r) throws SQLException {
        double lat = r.getLocation() != null ? r.getLocation().getLatitude() : 0.0;
        double lon = r.getLocation() != null ? r.getLocation().getLongitude() : 0.0;

        String updateSql = "UPDATE blood_requests SET requester=?, blood_group=?, units=?, committed_units=?, "
                + "confirmed_units=?, urgency=?, city=?, lat=?, lon=?, radius_km=?, req_status=? WHERE id=?";
        int updated;
        try (PreparedStatement p = c.prepareStatement(updateSql)) {
            p.setString(1, r.getRequester());
            p.setString(2, r.getBloodGroup());
            p.setInt(3, r.getRequiredUnits());
            p.setInt(4, r.getCommittedUnits());
            p.setInt(5, r.getConfirmedUnits());
            p.setString(6, r.getUrgency());
            p.setString(7, r.getCity());
            p.setDouble(8, lat);
            p.setDouble(9, lon);
            p.setDouble(10, r.getSearchRadiusKm());
            p.setString(11, r.getStatus());
            p.setInt(12, r.getId());
            updated = p.executeUpdate();
        }
        if (updated == 0) {
            String insertSql = "INSERT INTO blood_requests (id, requester, blood_group, units, committed_units, "
                    + "confirmed_units, urgency, city, lat, lon, radius_km, req_status) VALUES (?,?,?,?,?,?,?,?,?,?,?,?)";
            try (PreparedStatement p = c.prepareStatement(insertSql)) {
                p.setInt(1, r.getId());
                p.setString(2, r.getRequester());
                p.setString(3, r.getBloodGroup());
                p.setInt(4, r.getRequiredUnits());
                p.setInt(5, r.getCommittedUnits());
                p.setInt(6, r.getConfirmedUnits());
                p.setString(7, r.getUrgency());
                p.setString(8, r.getCity());
                p.setDouble(9, lat);
                p.setDouble(10, lon);
                p.setDouble(11, r.getSearchRadiusKm());
                p.setString(12, r.getStatus());
                p.executeUpdate();
            }
        }
    }

    public static List<BloodRequest> getRequests() {
        List<BloodRequest> list = new ArrayList<>();
        String sql = "SELECT * FROM blood_requests ORDER BY id";
        try (Connection c = connect();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            while (rs.next()) {
                String city = rs.getString("city");
                double lat = rs.getDouble("lat");
                double lon = rs.getDouble("lon");
                double radius = rs.getDouble("radius_km");
                Location loc = (lat != 0.0 || lon != 0.0) ? new Location(city, lat, lon) : null;
                BloodRequest r = new BloodRequest(
                        rs.getInt("id"),
                        rs.getString("requester"),
                        rs.getString("blood_group"),
                        rs.getInt("units"),
                        rs.getString("urgency"),
                        city,
                        loc,
                        radius
                );
                r.setCommittedUnits(rs.getInt("committed_units"));
                r.setConfirmedUnits(rs.getInt("confirmed_units"));
                r.setStatus(rs.getString("req_status"));
                list.add(r);
            }
        } catch (SQLException e) {
            System.out.println("MS Access request read error: " + e.getMessage());
        }
        return list;
    }

    // ---- Blood Units ----
    public static void saveBloodUnit(BloodUnit u) {
        try (Connection c = connect()) {
            saveBloodUnit(c, u);
        } catch (SQLException e) {
            System.out.println("MS Access blood unit save error: " + e.getMessage());
        }
    }

    private static void saveBloodUnit(Connection c, BloodUnit u) throws SQLException {
        String updateSql = "UPDATE blood_units SET blood_group=?, col_date=?, exp_date=?, screened=?, bank_email=? WHERE unit_id=?";
        int updated;
        try (PreparedStatement p = c.prepareStatement(updateSql)) {
            p.setString(1, u.getBloodGroup());
            p.setString(2, u.getCollectionDate());
            p.setString(3, u.getExpiryDate());
            p.setBoolean(4, u.isScreened());
            p.setString(5, u.getBankEmail());
            p.setString(6, u.getUnitId());
            updated = p.executeUpdate();
        }
        if (updated == 0) {
            String insertSql = "INSERT INTO blood_units (unit_id, blood_group, col_date, exp_date, screened, bank_email) VALUES (?,?,?,?,?,?)";
            try (PreparedStatement p = c.prepareStatement(insertSql)) {
                p.setString(1, u.getUnitId());
                p.setString(2, u.getBloodGroup());
                p.setString(3, u.getCollectionDate());
                p.setString(4, u.getExpiryDate());
                p.setBoolean(5, u.isScreened());
                p.setString(6, u.getBankEmail());
                p.executeUpdate();
            }
        }
    }

    public static List<BloodUnit> getBloodUnits() {
        List<BloodUnit> list = new ArrayList<>();
        String sql = "SELECT unit_id, blood_group, col_date, exp_date, screened, bank_email FROM blood_units ORDER BY unit_id";
        try (Connection c = connect();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new BloodUnit(
                        rs.getString("unit_id"),
                        rs.getString("blood_group"),
                        rs.getString("col_date"),
                        rs.getString("exp_date"),
                        rs.getBoolean("screened"),
                        rs.getString("bank_email")
                ));
            }
        } catch (SQLException e) {
            System.out.println("MS Access blood unit read error: " + e.getMessage());
        }
        return list;
    }

    // ---- Notifications ----
    public static void saveNotification(Notification n) {
        try (Connection c = connect()) {
            String updateSql = "UPDATE notifications SET recipient_email=?, request_id=?, message=?, created_at=?, notif_status=? WHERE id=?";
            int updated;
            try (PreparedStatement p = c.prepareStatement(updateSql)) {
                p.setString(1, n.getRecipientEmail());
                p.setInt(2, n.getRequestId());
                p.setString(3, n.getMessage());
                p.setString(4, n.getCreatedAt());
                p.setString(5, n.getStatus());
                p.setInt(6, n.getId());
                updated = p.executeUpdate();
            }
            if (updated == 0) {
                String insertSql = "INSERT INTO notifications (id, recipient_email, request_id, message, created_at, notif_status) VALUES (?,?,?,?,?,?)";
                try (PreparedStatement p = c.prepareStatement(insertSql)) {
                    p.setInt(1, n.getId());
                    p.setString(2, n.getRecipientEmail());
                    p.setInt(3, n.getRequestId());
                    p.setString(4, n.getMessage());
                    p.setString(5, n.getCreatedAt());
                    p.setString(6, n.getStatus());
                    p.executeUpdate();
                }
            }
        } catch (SQLException e) {
            System.out.println("MS Access notification save error: " + e.getMessage());
        }
    }

    public static List<Notification> getNotifications() {
        List<Notification> list = new ArrayList<>();
        String sql = "SELECT id, recipient_email, request_id, message, created_at, notif_status FROM notifications ORDER BY id";
        try (Connection c = connect();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            while (rs.next()) {
                Notification n = new Notification(
                        rs.getInt("id"),
                        rs.getString("recipient_email"),
                        rs.getInt("request_id"),
                        rs.getString("message"),
                        rs.getString("notif_status")
                );
                n.setCreatedAt(rs.getString("created_at"));
                list.add(n);
            }
        } catch (SQLException e) {
            System.out.println("MS Access notification read error: " + e.getMessage());
        }
        return list;
    }

    // ---- Drives ----
    public static int saveDrive(DonationDrive d) {
        String nextIdSql = "SELECT MAX(id) FROM drives";
        String updateSql = "UPDATE drives SET title=?, organizer=?, drive_date=?, location=?, capacity=?, organizer_email=? WHERE id=?";
        String insertSql = "INSERT INTO drives (id, title, organizer, drive_date, location, capacity, organizer_email) VALUES (?,?,?,?,?,?,?)";

        try (Connection c = connect()) {
            int id = d.getId();
            if (id <= 0) {
                try (Statement s = c.createStatement(); ResultSet rs = s.executeQuery(nextIdSql)) {
                    id = rs.next() ? rs.getInt(1) + 1 : 1;
                }
            }
            int updated;
            try (PreparedStatement p = c.prepareStatement(updateSql)) {
                p.setString(1, d.getTitle());
                p.setString(2, d.getOrganizer());
                p.setString(3, d.getDate());
                p.setString(4, d.getLocation());
                p.setInt(5, d.getCapacity());
                p.setString(6, d.getOrganizerEmail());
                p.setInt(7, id);
                updated = p.executeUpdate();
            }
            if (updated == 0) {
                try (PreparedStatement p = c.prepareStatement(insertSql)) {
                    p.setInt(1, id);
                    p.setString(2, d.getTitle());
                    p.setString(3, d.getOrganizer());
                    p.setString(4, d.getDate());
                    p.setString(5, d.getLocation());
                    p.setInt(6, d.getCapacity());
                    p.setString(7, d.getOrganizerEmail());
                    p.executeUpdate();
                }
            }
            return id;
        } catch (SQLException e) {
            System.out.println("MS Access drive save error: " + e.getMessage());
            return -1;
        }
    }

    public static List<DonationDrive> getDrives() {
        List<DonationDrive> result = new ArrayList<>();
        String sql = "SELECT id, title, organizer, drive_date, location, capacity, organizer_email FROM drives ORDER BY id";
        try (Connection c = connect();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            while (rs.next()) {
                result.add(new DonationDrive(
                        rs.getInt("id"),
                        rs.getString("title"),
                        rs.getString("organizer"),
                        rs.getString("drive_date"),
                        rs.getString("location"),
                        rs.getInt("capacity"),
                        rs.getString("organizer_email")
                ));
            }
        } catch (SQLException e) {
            System.out.println("MS Access drive read error: " + e.getMessage());
        }
        return result;
    }

    // ---- Drive Registrations ----
    public static int countDriveRegistrations(int driveId) {
        String sql = "SELECT COUNT(*) FROM drive_registrations WHERE drive_id=?";
        try (Connection c = connect(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1, driveId);
            try (ResultSet rs = p.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            System.out.println("MS Access drive count error: " + e.getMessage());
            return 0;
        }
    }

    public static boolean isRegisteredForDrive(int driveId, String userEmail) {
        String sql = "SELECT COUNT(*) FROM drive_registrations WHERE drive_id=? AND user_email=?";
        try (Connection c = connect(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1, driveId);
            p.setString(2, userEmail);
            try (ResultSet rs = p.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            return false;
        }
    }

    public static void registerForDrive(int driveId, NormalUser donor) throws SQLException {
        try (Connection c = connect()) {
            int nextId = 1;
            try (Statement s = c.createStatement(); ResultSet rs = s.executeQuery("SELECT MAX(id) FROM drive_registrations")) {
                if (rs.next()) nextId = rs.getInt(1) + 1;
            }
            String sql = "INSERT INTO drive_registrations (id, drive_id, user_email, user_name, user_phone, blood_group, reg_status, registered_at) VALUES (?,?,?,?,?,?,?,?)";
            try (PreparedStatement p = c.prepareStatement(sql)) {
                p.setInt(1, nextId);
                p.setInt(2, driveId);
                p.setString(3, donor.getEmail());
                p.setString(4, donor.getName());
                p.setString(5, donor.getPhone());
                p.setString(6, donor.getBloodGroup());
                p.setString(7, "REGISTERED");
                p.setString(8, java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
                p.executeUpdate();
            }
        }
    }

    public static List<Object[]> getDriveRegistrations(int driveId) {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT id, user_name, user_email, user_phone, blood_group, reg_status, registered_at FROM drive_registrations WHERE drive_id=? ORDER BY id";
        try (Connection c = connect(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setInt(1, driveId);
            try (ResultSet rs = p.executeQuery()) {
                while (rs.next()) {
                    list.add(new Object[]{
                            rs.getInt("id"),
                            rs.getString("user_name"),
                            rs.getString("user_email"),
                            rs.getString("user_phone"),
                            rs.getString("blood_group"),
                            rs.getString("reg_status"),
                            rs.getString("registered_at")
                    });
                }
            }
        } catch (SQLException e) {
            System.out.println("MS Access drive registration read error: " + e.getMessage());
        }
        return list;
    }

    public static void updateDriveRegistrationStatus(int registrationId, String status) {
        String sql = "UPDATE drive_registrations SET reg_status=? WHERE id=?";
        try (Connection c = connect(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, status);
            p.setInt(2, registrationId);
            p.executeUpdate();
        } catch (SQLException e) {
            System.out.println("MS Access drive registration update error: " + e.getMessage());
        }
    }
}
