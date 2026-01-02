import java.awt.*;
import java.util.ArrayList;
import javax.swing.*;
import java.time.LocalDate;
import java.sql.*;
import java.io.*;

// ---------------------- Night Out Request Class ----------------------
class NightOutRequest {
    String studentName;
    String fromDate;
    String toDate;
    String reason;
    String status; // Pending / Accepted / Rejected

    public NightOutRequest(String studentName, String fromDate, String toDate, String reason) {
        this.studentName = studentName;
        this.fromDate = fromDate;
        this.toDate = toDate;
        this.reason = reason;
        this.status = "Pending";
    }
}

// ---------------------- Student Profile Class ----------------------
class StudentProfile {
    String studentName;
    String parentName;
    String studentPhone;
    String parentPhone;
    String department;
    ImageIcon photo;
    String feeStructure;

    public StudentProfile(String studentName, String parentName, String studentPhone, String parentPhone,
            String department, ImageIcon photo, String feeStructure) {
        this.studentName = studentName;
        this.parentName = parentName;
        this.studentPhone = studentPhone;
        this.parentPhone = parentPhone;
        this.department = department;
        this.photo = photo;
        this.feeStructure = feeStructure;
    }
}

// ---------------------- Complaint Class ----------------------
class Complaint {
    String studentName;
    String complaint;
    String date;
    String status;

    public Complaint(String studentName, String complaint, String date) {
        this.studentName = studentName;
        this.complaint = complaint;
        this.date = date;
        this.status = "Pending";
    }
}

// ---------------------- Visitor Class ----------------------
class Visitor {
    String studentName;
    String visitorName;
    String relation;
    String date;
    String time;
    String purpose;
    String status;

    public Visitor(String studentName, String visitorName, String relation, String date, String time, String purpose,
            String status) {
        this.studentName = studentName;
        this.visitorName = visitorName;
        this.relation = relation;
        this.date = date;
        this.time = time;
        this.purpose = purpose;
        this.status = status;
    }
}

// ---------------------- Database Connection Class ----------------------
class DatabaseConnection {
    private static final String DB_URL = "jdbc:mysql://localhost:3306/hostel_management";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "Sanket@2005";

    static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL JDBC Driver not found", e);
        }
    }

    static void initializeDatabase() {
        try (Connection conn = getConnection()) {
            // Check if database exists/is reachable
            try (Statement stmt = conn.createStatement()) {
                stmt.execute("SELECT 1");
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Database connection error: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
}

// ---------------------- Main Class ----------------------
public class HostelManagementSystem {
    static JFrame frame;
    static String selectedCampus;

    // Custom formatted button
    static class ModernButton extends JButton {
        public ModernButton(String text, Color baseColor) {
            super(text);
            setFont(new Font("Segoe UI", Font.BOLD, 16));
            setForeground(Color.WHITE);
            setBackground(baseColor);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(true);
            setCursor(new Cursor(Cursor.HAND_CURSOR));

            addMouseListener(new java.awt.event.MouseAdapter() {
                public void mouseEntered(java.awt.event.MouseEvent evt) {
                    setBackground(baseColor.brighter());
                }

                public void mouseExited(java.awt.event.MouseEvent evt) {
                    setBackground(baseColor);
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
            super.paintComponent(g2);
            g2.dispose();
        }
    }

    // Gradient Background Panel
    static class GradientPanel extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            int width = getWidth();
            int height = getHeight();
            Color color1 = new Color(230, 240, 255);
            Color color2 = new Color(255, 255, 255);
            GradientPaint gp = new GradientPaint(0, 0, color1, 0, height, color2);
            g2d.setPaint(gp);
            g2d.fillRect(0, 0, width, height);
        }
    }

    public static void main(String[] args) {
        // Initialize database
        DatabaseConnection.initializeDatabase();
        SwingUtilities.invokeLater(() -> showCampusSelection());
    }

    // ---------- Database Helper Methods ----------
    static boolean checkStudentLogin(String username, String password) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            PreparedStatement pstmt = conn.prepareStatement("SELECT password FROM students WHERE username = ?");
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getString("password").equals(password);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    static boolean checkParentLogin(String username, String password) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            PreparedStatement pstmt = conn.prepareStatement("SELECT password FROM parents WHERE username = ?");
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getString("password").equals(password);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    static void registerParent(String username, String password, String studentUsername) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            PreparedStatement pstmt = conn.prepareStatement(
                    "INSERT INTO parents (username, password, student_username) VALUES (?, ?, ?)");
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            pstmt.setString(3, studentUsername);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(frame, "Registration error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    static StudentProfile getStudentProfile(String username) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            PreparedStatement pstmt = conn.prepareStatement(
                    "SELECT student_name, parent_name, student_phone, parent_phone, department, photo, campus, fee_structure FROM students WHERE username = ?");
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                ImageIcon photo = null;
                byte[] photoBytes = rs.getBytes("photo");
                if (photoBytes != null && photoBytes.length > 0) {
                    try {
                        ByteArrayInputStream bais = new ByteArrayInputStream(photoBytes);
                        java.awt.image.BufferedImage img = javax.imageio.ImageIO.read(bais);
                        if (img != null) {
                            Image scaledImg = img.getScaledInstance(100, 100, Image.SCALE_SMOOTH);
                            photo = new ImageIcon(scaledImg);
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
                return new StudentProfile(
                        rs.getString("student_name"),
                        rs.getString("parent_name"),
                        rs.getString("student_phone"),
                        rs.getString("parent_phone"),
                        rs.getString("department"),
                        photo,
                        rs.getString("fee_structure"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    static void registerStudent(String username, String password, StudentProfile profile, ImageIcon photo) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            PreparedStatement pstmt = conn.prepareStatement(
                    "INSERT INTO students (username, password, student_name, parent_name, student_phone, parent_phone, department, photo, campus, fee_structure) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)");
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            pstmt.setString(3, profile.studentName);
            pstmt.setString(4, profile.parentName);
            pstmt.setString(5, profile.studentPhone);
            pstmt.setString(6, profile.parentPhone);
            pstmt.setString(7, profile.department);

            // Convert ImageIcon to byte array
            byte[] photoBytes = null;
            if (photo != null && photo.getImage() != null) {
                try {
                    java.awt.image.BufferedImage img = new java.awt.image.BufferedImage(
                            photo.getIconWidth(), photo.getIconHeight(), java.awt.image.BufferedImage.TYPE_INT_RGB);
                    Graphics g = img.createGraphics();
                    photo.paintIcon(null, g, 0, 0);
                    g.dispose();
                    ByteArrayOutputStream baos = new ByteArrayOutputStream();
                    javax.imageio.ImageIO.write(img, "png", baos);
                    photoBytes = baos.toByteArray();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            pstmt.setBytes(8, photoBytes);
            pstmt.setString(9, selectedCampus);
            pstmt.setString(10, profile.feeStructure); // Fix: Set fee_structure
            pstmt.executeUpdate();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(frame, "Registration error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    static String getParentStudentMapping(String parentUsername) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            PreparedStatement pstmt = conn.prepareStatement("SELECT student_username FROM parents WHERE username = ?");
            pstmt.setString(1, parentUsername);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getString("student_username");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    static boolean updateStudentFees(String username, String feeStructure) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String query = "UPDATE students SET fee_structure = ? WHERE username = ?";
            PreparedStatement pstmt = conn.prepareStatement(query);
            pstmt.setString(1, feeStructure);
            pstmt.setString(2, username);
            return pstmt.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    static ArrayList<String> getAllStudentUsernames() {
        ArrayList<String> students = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection()) {
            PreparedStatement pstmt = conn.prepareStatement("SELECT username FROM students WHERE campus = ?");
            pstmt.setString(1, selectedCampus);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                students.add(rs.getString("username"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return students;
    }

    static ArrayList<String> getRules() {
        ArrayList<String> rules = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection()) {
            PreparedStatement pstmt = conn
                    .prepareStatement("SELECT rule_text FROM rules WHERE campus = ? ORDER BY id ASC");
            pstmt.setString(1, selectedCampus);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                rules.add(rs.getString("rule_text"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        // If empty, return defaults (and maybe save them to DB for next time?
        // For now, if empty lets just return the hardcoded list so it's not blank)
        if (rules.isEmpty()) {
            String[] defaultRules = {
                    "1. Maintain discipline and respect towards all residents and staff",
                    "2. No outside food/mess allowed without permission",
                    "3. Follow hostel timings strictly (Entry: 10:00 PM, Exit: 6:00 AM)",
                    "4. Maintain cleanliness in rooms and common areas",
                    "5. No loud music or noise after 10:00 PM",
                    "6. Visitors must be registered and approved",
                    "7. Night out requests must be submitted 24 hours in advance",
                    "8. Smoking and alcohol are strictly prohibited",
                    "9. Damage to hostel property will result in fines",
                    "10. Regular attendance checks will be conducted",
                    "11. Follow dress code in common areas",
                    "12. Report any issues or complaints to the admin immediately"
            };

            for (String r : defaultRules)
                rules.add(r);
        }
        return rules;
    }

    static void saveRules(String text) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            // Clear existing rules for campus
            PreparedStatement delStmt = conn.prepareStatement("DELETE FROM rules WHERE campus = ?");
            delStmt.setString(1, selectedCampus);
            delStmt.executeUpdate();

            // Insert new rules
            String[] lines = text.split("\\n");
            PreparedStatement insStmt = conn.prepareStatement("INSERT INTO rules (rule_text, campus) VALUES (?, ?)");
            for (String line : lines) {
                if (line.trim().isEmpty())
                    continue;
                // Remove numbering if user typed it, we will auto-number in display
                // Actually, let's just save exactly what they typed to be safe,
                // but the prompt implies we auto-number.
                // Let's rely on the user typing clean text or we clean it.
                // For simplicity, let's just save the text line as is.
                insStmt.setString(1, line.trim());
                insStmt.setString(2, selectedCampus);
                insStmt.executeUpdate();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Complaint operations
    static void addComplaint(String studentUsername, String complaint, String date) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            PreparedStatement pstmt = conn.prepareStatement(
                    "INSERT INTO complaints (student_username, complaint, date, status) VALUES (?, ?, ?, 'Pending')");
            pstmt.setString(1, studentUsername);
            pstmt.setString(2, complaint);
            pstmt.setString(3, date);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    static ArrayList<Complaint> getComplaints(String studentUsername) {
        ArrayList<Complaint> complaints = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection()) {
            PreparedStatement pstmt = conn.prepareStatement(
                    "SELECT complaint, date, status FROM complaints WHERE student_username = ? ORDER BY id DESC");
            pstmt.setString(1, studentUsername);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Complaint c = new Complaint(studentUsername, rs.getString("complaint"), rs.getString("date"));
                c.status = rs.getString("status");
                complaints.add(c);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return complaints;
    }

    static ArrayList<Complaint> getAllComplaints() {
        ArrayList<Complaint> complaints = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection()) {
            PreparedStatement pstmt = conn.prepareStatement(
                    "SELECT c.student_username, c.complaint, c.date, c.status FROM complaints c " +
                            "JOIN students s ON c.student_username = s.username " +
                            "WHERE s.campus = ? ORDER BY c.id DESC");
            pstmt.setString(1, selectedCampus);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Complaint c = new Complaint(rs.getString("student_username"), rs.getString("complaint"),
                        rs.getString("date"));
                c.status = rs.getString("status");
                complaints.add(c);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return complaints;
    }

    static void updateComplaintStatus(String studentUsername, String complaint, String date, String status) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            PreparedStatement pstmt = conn.prepareStatement(
                    "UPDATE complaints SET status = ? WHERE student_username = ? AND complaint = ? AND date = ?");
            pstmt.setString(1, status);
            pstmt.setString(2, studentUsername);
            pstmt.setString(3, complaint);
            pstmt.setString(4, date);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Attendance operations
    static void addAttendance(String studentUsername, String date, String status) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            PreparedStatement pstmt = conn.prepareStatement(
                    "INSERT INTO attendance (student_username, date, status) VALUES (?, ?, ?)");
            pstmt.setString(1, studentUsername);
            pstmt.setString(2, date);
            pstmt.setString(3, status);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    static ArrayList<String> getAttendance(String studentUsername) {
        ArrayList<String> attendance = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection()) {
            PreparedStatement pstmt = conn.prepareStatement(
                    "SELECT date, status FROM attendance WHERE student_username = ? ORDER BY id DESC");
            pstmt.setString(1, studentUsername);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                attendance.add(rs.getString("date") + " - " + rs.getString("status"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return attendance;
    }

    // Visitor operations
    static void addVisitor(String studentUsername, String visitorName, String relation, String date, String time,
            String purpose) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            PreparedStatement pstmt = conn.prepareStatement(
                    "INSERT INTO visitors (student_username, visitor_name, relation, date, time, purpose, status) VALUES (?, ?, ?, ?, ?, ?, 'Pending')");
            pstmt.setString(1, studentUsername);
            pstmt.setString(2, visitorName);
            pstmt.setString(3, relation);
            pstmt.setString(4, date);
            pstmt.setString(5, time);
            pstmt.setString(6, purpose);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    static ArrayList<Visitor> getVisitors(String studentUsername) {
        ArrayList<Visitor> visitors = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection()) {
            PreparedStatement pstmt = conn.prepareStatement(
                    "SELECT visitor_name, relation, date, time, purpose, status FROM visitors WHERE student_username = ? ORDER BY id DESC");
            pstmt.setString(1, studentUsername);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                visitors.add(new Visitor(studentUsername, rs.getString("visitor_name"), rs.getString("relation"),
                        rs.getString("date"), rs.getString("time"), rs.getString("purpose"), rs.getString("status")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return visitors;
    }

    static ArrayList<Visitor> getAllVisitors() {
        ArrayList<Visitor> visitors = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection()) {
            PreparedStatement pstmt = conn.prepareStatement(
                    "SELECT v.student_username, v.visitor_name, v.relation, v.date, v.time, v.purpose, v.status " +
                            "FROM visitors v JOIN students s ON v.student_username = s.username " +
                            "WHERE s.campus = ? ORDER BY v.id DESC");
            pstmt.setString(1, selectedCampus);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                visitors.add(new Visitor(rs.getString("student_username"), rs.getString("visitor_name"),
                        rs.getString("relation"), rs.getString("date"), rs.getString("time"), rs.getString("purpose"),
                        rs.getString("status")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return visitors;
    }

    static void updateVisitorStatus(String studentUsername, String visitorName, String date, String status) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            PreparedStatement pstmt = conn.prepareStatement(
                    "UPDATE visitors SET status = ? WHERE student_username = ? AND visitor_name = ? AND date = ?");
            pstmt.setString(1, status);
            pstmt.setString(2, studentUsername);
            pstmt.setString(3, visitorName);
            pstmt.setString(4, date);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Night out operations
    static void addNightOutRequest(String studentUsername, String fromDate, String toDate, String reason) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            PreparedStatement pstmt = conn.prepareStatement(
                    "INSERT INTO night_out_requests (student_username, from_date, to_date, reason, status) VALUES (?, ?, ?, ?, 'Pending')");
            pstmt.setString(1, studentUsername);
            pstmt.setString(2, fromDate);
            pstmt.setString(3, toDate);
            pstmt.setString(4, reason);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    static ArrayList<NightOutRequest> getNightOutRequests(String studentUsername) {
        ArrayList<NightOutRequest> requests = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection()) {
            PreparedStatement pstmt = conn.prepareStatement(
                    "SELECT from_date, to_date, reason, status FROM night_out_requests WHERE student_username = ? ORDER BY id DESC");
            pstmt.setString(1, studentUsername);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                NightOutRequest req = new NightOutRequest(studentUsername, rs.getString("from_date"),
                        rs.getString("to_date"), rs.getString("reason"));
                req.status = rs.getString("status");
                requests.add(req);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return requests;
    }

    static ArrayList<NightOutRequest> getAllNightOutRequests() {
        ArrayList<NightOutRequest> requests = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection()) {
            PreparedStatement pstmt = conn.prepareStatement(
                    "SELECT n.student_username, n.from_date, n.to_date, n.reason, n.status " +
                            "FROM night_out_requests n JOIN students s ON n.student_username = s.username " +
                            "WHERE s.campus = ? ORDER BY n.id DESC");
            pstmt.setString(1, selectedCampus);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                NightOutRequest req = new NightOutRequest(rs.getString("student_username"),
                        rs.getString("from_date"), rs.getString("to_date"), rs.getString("reason"));
                req.status = rs.getString("status");
                requests.add(req);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return requests;
    }

    static void updateNightOutStatus(String studentUsername, String fromDate, String toDate, String status) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            PreparedStatement pstmt = conn.prepareStatement(
                    "UPDATE night_out_requests SET status = ? WHERE student_username = ? AND from_date = ? AND to_date = ?");
            pstmt.setString(1, status);
            pstmt.setString(2, studentUsername);
            pstmt.setString(3, fromDate);
            pstmt.setString(4, toDate);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    static ArrayList<StudentProfile> getAllStudentProfiles() {
        ArrayList<StudentProfile> profiles = new ArrayList<>();
        ArrayList<String> usernames = getAllStudentUsernames();
        for (String username : usernames) {
            StudentProfile prof = getStudentProfile(username);
            if (prof != null) {
                profiles.add(prof);
            }
        }
        return profiles;
    }

    // ---------- Campus Selection ----------
    static void showCampusSelection() {
        frame = new JFrame("Hostel Campus Selection");
        frame.setSize(800, 600);
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        GradientPanel mainPanel = new GradientPanel();
        mainPanel.setLayout(new GridBagLayout());

        JPanel contentPanel = new JPanel();
        contentPanel.setOpaque(false);
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));

        JLabel logoLabel = new JLabel("HOSTEL MANAGEMENT SYSTEM", SwingConstants.CENTER);
        logoLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        logoLabel.setForeground(new Color(44, 62, 80));
        logoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subLabel = new JLabel("Select Your Campus", SwingConstants.CENTER);
        subLabel.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        subLabel.setForeground(new Color(127, 140, 141));
        subLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        contentPanel.add(logoLabel);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        contentPanel.add(subLabel);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 40)));

        ModernButton churchgateBtn = new ModernButton("Churchgate Campus", new Color(41, 128, 185));
        churchgateBtn.setPreferredSize(new Dimension(250, 50));
        churchgateBtn.setMaximumSize(new Dimension(250, 50));
        churchgateBtn.setAlignmentX(Component.CENTER_ALIGNMENT);

        ModernButton juhuBtn = new ModernButton("Juhu Campus", new Color(39, 174, 96));
        juhuBtn.setPreferredSize(new Dimension(250, 50));
        juhuBtn.setMaximumSize(new Dimension(250, 50));
        juhuBtn.setAlignmentX(Component.CENTER_ALIGNMENT);

        churchgateBtn.addActionListener(e -> {
            selectedCampus = "Churchgate Campus";
            showLoginOptions();
        });

        juhuBtn.addActionListener(e -> {
            selectedCampus = "Juhu Campus";
            showLoginOptions();
        });

        contentPanel.add(churchgateBtn);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        contentPanel.add(juhuBtn);

        mainPanel.add(contentPanel);
        frame.add(mainPanel);
        frame.setVisible(true);
    }

    // ---------- Login Options ----------
    static void showLoginOptions() {
        frame.getContentPane().removeAll();
        frame.setTitle("Login Options");
        frame.setSize(800, 600);

        GradientPanel mainPanel = new GradientPanel();
        mainPanel.setLayout(new GridBagLayout());

        JPanel contentPanel = new JPanel();
        contentPanel.setOpaque(false);
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));

        JLabel titleLabel = new JLabel("Welcome to " + selectedCampus, SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(new Color(44, 62, 80));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subLabel = new JLabel("Please select your role to login", SwingConstants.CENTER);
        subLabel.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        subLabel.setForeground(new Color(127, 140, 141));
        subLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        contentPanel.add(titleLabel);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        contentPanel.add(subLabel);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 40)));

        // Updated Professional Colors
        ModernButton adminBtn = new ModernButton("Login as Admin", new Color(52, 73, 94)); // Dark Blue-Grey
        ModernButton studentBtn = new ModernButton("Login as Student", new Color(22, 160, 133)); // Teal
        ModernButton parentBtn = new ModernButton("Login as Parent", new Color(142, 68, 173)); // Purple

        Dimension btnSize = new Dimension(250, 50);
        adminBtn.setMaximumSize(btnSize);
        studentBtn.setMaximumSize(btnSize);
        parentBtn.setMaximumSize(btnSize);

        adminBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        studentBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        parentBtn.setAlignmentX(Component.CENTER_ALIGNMENT);

        adminBtn.addActionListener(e -> showLogin("Admin"));
        studentBtn.addActionListener(e -> showLogin("Student"));
        parentBtn.addActionListener(e -> showLogin("Parent"));

        contentPanel.add(adminBtn);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        contentPanel.add(studentBtn);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        contentPanel.add(parentBtn);

        mainPanel.add(contentPanel);
        frame.setContentPane(mainPanel);
        frame.revalidate();
        frame.repaint();
    }

    static JButton createButton(String text, Color color) {
        JButton btn = new JButton(text);
        btn.setMaximumSize(new Dimension(200, 40));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btn.setFocusPainted(false);
        return btn;
    }

    // Helper to create styled JComboBox
    static <T> JComboBox<T> createStyledComboBox(T[] items) {
        JComboBox<T> box = new JComboBox<>(items);
        box.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        box.setBackground(Color.WHITE);
        box.setForeground(new Color(44, 62, 80));
        box.setFocusable(false);
        if (box.getEditor().getEditorComponent() instanceof JComponent) {
            ((JComponent) box.getEditor().getEditorComponent()).setOpaque(false);
        }
        return box;
    }

    // ---------- Date Picker Component (Day Month Year format) ----------
    static JPanel createDatePicker(String defaultValue) {
        JPanel datePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        datePanel.setOpaque(false);
        datePanel.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));

        // Parse default value if provided
        int day = 1, month = 1, year = LocalDate.now().getYear();
        if (defaultValue != null && !defaultValue.isEmpty()) {
            try {
                // Try parsing ISO format first
                LocalDate date = LocalDate.parse(defaultValue);
                day = date.getDayOfMonth();
                month = date.getMonthValue();
                year = date.getYear();
            } catch (Exception e) {
                try {
                    // Try parsing DD MM YYYY format
                    String[] parts = defaultValue.split(" ");
                    day = Integer.parseInt(parts[0]);
                    month = Integer.parseInt(parts[1]);
                    year = Integer.parseInt(parts[2]);
                } catch (Exception ex) {
                    LocalDate now = LocalDate.now();
                    day = now.getDayOfMonth();
                    month = now.getMonthValue();
                    year = now.getYear();
                }
            }
        } else {
            LocalDate now = LocalDate.now();
            day = now.getDayOfMonth();
            month = now.getMonthValue();
            year = now.getYear();
        }

        // Days
        Integer[] days = new Integer[31];
        for (int i = 0; i < 31; i++)
            days[i] = i + 1;
        JComboBox<Integer> dayCombo = createStyledComboBox(days);
        dayCombo.setSelectedItem(day);
        dayCombo.setPreferredSize(new Dimension(60, 30));

        // Months
        String[] months = { "January", "February", "March", "April", "May", "June",
                "July", "August", "September", "October", "November", "December" };
        JComboBox<String> monthCombo = createStyledComboBox(months);
        monthCombo.setSelectedIndex(month - 1);
        monthCombo.setPreferredSize(new Dimension(110, 30));

        // Years
        Integer[] years = new Integer[21];
        int startYear = year - 10;
        for (int i = 0; i < 21; i++)
            years[i] = startYear + i;
        JComboBox<Integer> yearCombo = createStyledComboBox(years);
        yearCombo.setSelectedItem(year);
        yearCombo.setPreferredSize(new Dimension(80, 30));

        datePanel.add(dayCombo);
        datePanel.add(monthCombo);
        datePanel.add(yearCombo);

        // Store combos in client property for later retrieval
        datePanel.putClientProperty("dayCombo", dayCombo);
        datePanel.putClientProperty("monthCombo", monthCombo);
        datePanel.putClientProperty("yearCombo", yearCombo);

        return datePanel;
    }

    // Get date string from date picker in DD MM YYYY format
    static String getDateFromPicker(JPanel datePicker) {
        JComboBox<Integer> dayCombo = (JComboBox<Integer>) datePicker.getClientProperty("dayCombo");
        JComboBox<String> monthCombo = (JComboBox<String>) datePicker.getClientProperty("monthCombo");
        JComboBox<Integer> yearCombo = (JComboBox<Integer>) datePicker.getClientProperty("yearCombo");

        int day = (Integer) dayCombo.getSelectedItem();
        String monthStr = (String) monthCombo.getSelectedItem();
        int year = (Integer) yearCombo.getSelectedItem();

        // Convert month name to number
        String[] months = { "January", "February", "March", "April", "May", "June",
                "July", "August", "September", "October", "November", "December" };
        int month = 1;
        for (int i = 0; i < months.length; i++) {
            if (months[i].equals(monthStr)) {
                month = i + 1;
                break;
            }
        }

        return String.format("%02d %02d %04d", day, month, year);
    }

    // ---------- Time Picker Component ----------
    static JPanel createTimePicker(String defaultValue) {
        JPanel timePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        timePanel.setOpaque(false);
        timePanel.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));

        int hour = 10, minute = 0;
        String ampm = "AM";
        if (defaultValue != null && !defaultValue.isEmpty()) {
            try {
                if (defaultValue.contains(":")) {
                    String[] parts = defaultValue.split(":");
                    hour = Integer.parseInt(parts[0].trim());
                    String[] minParts = parts[1].trim().split(" ");
                    minute = Integer.parseInt(minParts[0]);
                    if (minParts.length > 1)
                        ampm = minParts[1].toUpperCase();
                }
            } catch (Exception e) {
                // Use defaults
            }
        }

        // Hour (1-12)
        Integer[] hours = new Integer[12];
        for (int i = 0; i < 12; i++)
            hours[i] = i + 1;
        JComboBox<Integer> hourCombo = createStyledComboBox(hours);
        hourCombo.setSelectedItem(hour > 12 ? hour - 12 : (hour == 0 ? 12 : hour));
        hourCombo.setPreferredSize(new Dimension(60, 30));

        // Minute (0-55 step 5)
        Integer[] minutes = new Integer[12];
        for (int i = 0; i < 12; i++)
            minutes[i] = i * 5;
        JComboBox<Integer> minuteCombo = createStyledComboBox(minutes);
        minuteCombo.setSelectedItem((minute / 5) * 5);
        minuteCombo.setPreferredSize(new Dimension(60, 30));

        // AM/PM
        JComboBox<String> ampmCombo = createStyledComboBox(new String[] { "AM", "PM" });
        ampmCombo.setSelectedItem(ampm);
        ampmCombo.setPreferredSize(new Dimension(60, 30));

        timePanel.add(hourCombo);
        timePanel.add(new JLabel(":"));
        timePanel.add(minuteCombo);
        timePanel.add(ampmCombo);

        timePanel.putClientProperty("hourCombo", hourCombo);
        timePanel.putClientProperty("minuteCombo", minuteCombo);
        timePanel.putClientProperty("ampmCombo", ampmCombo);

        return timePanel;
    }

    // Get time string from time picker
    @SuppressWarnings("unchecked")
    static String getTimeFromPicker(JPanel timePicker) {
        JComboBox<Integer> hourCombo = (JComboBox<Integer>) timePicker.getClientProperty("hourCombo");
        JComboBox<Integer> minuteCombo = (JComboBox<Integer>) timePicker.getClientProperty("minuteCombo");
        JComboBox<String> ampmCombo = (JComboBox<String>) timePicker.getClientProperty("ampmCombo");

        int hour = (Integer) hourCombo.getSelectedItem();
        int minute = (Integer) minuteCombo.getSelectedItem();
        String ampm = (String) ampmCombo.getSelectedItem();

        if (ampm.equals("PM") && hour != 12)
            hour += 12;
        if (ampm.equals("AM") && hour == 12)
            hour = 0;

        return String.format("%02d:%02d %s", hour, minute, ampm);
    }

    // ---------- Login ----------
    static void showLogin(String userType) {
        frame.getContentPane().removeAll();
        frame.setTitle(userType + " Login");
        frame.setSize(800, 600);
        frame.setLocationRelativeTo(null);

        GradientPanel mainPanel = new GradientPanel();
        mainPanel.setLayout(new GridBagLayout());

        JPanel contentPanel = new JPanel();
        contentPanel.setOpaque(false);
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));

        // Title
        JLabel titleLabel = new JLabel(userType + " Login", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(new Color(44, 62, 80));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Subtitle/Instruction
        String subText = userType.equals("Admin") ? "Please enter your administrative credentials"
                : "Enter your details to access your dashboard";
        JLabel subLabel = new JLabel(subText, SwingConstants.CENTER);
        subLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        subLabel.setForeground(new Color(127, 140, 141));
        subLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        contentPanel.add(titleLabel);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        contentPanel.add(subLabel);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 40)));

        // Form Panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Username
        JLabel userLabel = new JLabel("Username:");
        userLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        userLabel.setForeground(new Color(52, 73, 94));
        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(userLabel, gbc);

        JTextField usernameField = new JTextField(20);
        usernameField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        usernameField.setPreferredSize(new Dimension(200, 30));
        gbc.gridx = 1;
        formPanel.add(usernameField, gbc);

        // Password
        JLabel passLabel = new JLabel("Password:");
        passLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        passLabel.setForeground(new Color(52, 73, 94));
        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(passLabel, gbc);

        JPasswordField passwordField = new JPasswordField(20);
        passwordField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        passwordField.setPreferredSize(new Dimension(200, 30));
        gbc.gridx = 1;
        formPanel.add(passwordField, gbc);

        contentPanel.add(formPanel);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 30)));

        // Buttons
        JPanel buttonPanel = new JPanel();
        buttonPanel.setOpaque(false);
        buttonPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 15, 0));

        ModernButton loginBtn = new ModernButton("Login", new Color(41, 128, 185));
        loginBtn.setPreferredSize(new Dimension(120, 40));

        ModernButton backBtn = new ModernButton("Back", new Color(149, 165, 166)); // Grey for back
        backBtn.setPreferredSize(new Dimension(100, 40));

        buttonPanel.add(backBtn);
        buttonPanel.add(loginBtn);

        if (!userType.equals("Admin")) {
            ModernButton registerBtn = new ModernButton("Register", new Color(39, 174, 96));
            registerBtn.setPreferredSize(new Dimension(120, 40));
            buttonPanel.add(registerBtn);
            registerBtn.addActionListener(e -> showRegistration(userType));
        }

        contentPanel.add(buttonPanel);

        // Actions
        backBtn.addActionListener(e -> showLoginOptions());

        loginBtn.addActionListener(e -> {
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword()).trim();
            boolean loginSuccess = false;
            if (userType.equals("Admin")) {
                loginSuccess = (selectedCampus.equals("Churchgate Campus") && username.equals("admin")
                        && password.equals("ch@123"))
                        || (selectedCampus.equals("Juhu Campus") && username.equals("admin")
                                && password.equals("jh@123"));
            } else if (userType.equals("Student")) {
                loginSuccess = checkStudentLogin(username, password);
            } else {
                loginSuccess = checkParentLogin(username, password);
            }

            if (loginSuccess)
                showDashboard(userType, username);
            else
                JOptionPane.showMessageDialog(frame, "Invalid credentials!", "Login Failed", JOptionPane.ERROR_MESSAGE);
        });

        mainPanel.add(contentPanel);
        frame.setContentPane(mainPanel);
        frame.revalidate();
        frame.repaint();
    }

    // ---------- Registration ----------
    static void showRegistration(String userType) {
        frame.getContentPane().removeAll();
        frame.setTitle(userType + " Registration");
        frame.setSize(550, 650); // Increased height for better spacing
        frame.setLocationRelativeTo(null);

        GradientPanel mainPanel = new GradientPanel();
        mainPanel.setLayout(new BorderLayout());

        // Header
        JPanel headerPanel = new JPanel();
        headerPanel.setOpaque(false);
        headerPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 20));
        JLabel title = new JLabel(userType + " Registration", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(new Color(44, 62, 80));
        headerPanel.add(title);
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // Form Container (Scrollable if needed, but we'll try to fit it nicely)
        JPanel formWrapper = new JPanel(new GridBagLayout());
        formWrapper.setOpaque(false);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        // Common Fields
        // Username
        JLabel userLabel = new JLabel("Username:");
        userLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        userLabel.setForeground(new Color(52, 73, 94));
        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(userLabel, gbc);

        JTextField usernameField = new JTextField(20);
        usernameField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        usernameField.setPreferredSize(new Dimension(220, 30));
        gbc.gridx = 1;
        formPanel.add(usernameField, gbc);

        // Password
        JLabel passLabel = new JLabel("Password:");
        passLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        passLabel.setForeground(new Color(52, 73, 94));
        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(passLabel, gbc);

        JPasswordField passwordField = new JPasswordField(20);
        passwordField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        passwordField.setPreferredSize(new Dimension(220, 30));
        gbc.gridx = 1;
        formPanel.add(passwordField, gbc);

        // Student profile fields
        final JTextField[] studentNameField = new JTextField[1];
        final JTextField[] parentNameField = new JTextField[1];
        final JTextField[] studentPhoneField = new JTextField[1];
        final JTextField[] parentPhoneField = new JTextField[1];
        final JTextField[] deptField = new JTextField[1];
        final JLabel[] photoLabel = new JLabel[1];
        final ImageIcon[] photoIcon = new ImageIcon[1];

        int gridY = 2;

        if (userType.equals("Student")) {
            // Student Name
            gbc.gridx = 0;
            gbc.gridy = gridY++;
            JLabel lbl1 = new JLabel("Student Name:");
            lbl1.setFont(new Font("Segoe UI", Font.BOLD, 14));
            lbl1.setForeground(new Color(52, 73, 94));
            formPanel.add(lbl1, gbc);

            studentNameField[0] = new JTextField(20);
            studentNameField[0].setFont(new Font("Segoe UI", Font.PLAIN, 14));
            studentNameField[0].setPreferredSize(new Dimension(220, 30));
            gbc.gridx = 1;
            formPanel.add(studentNameField[0], gbc);

            // Parent Name
            gbc.gridx = 0;
            gbc.gridy = gridY++;
            JLabel lbl2 = new JLabel("Parent Name:");
            lbl2.setFont(new Font("Segoe UI", Font.BOLD, 14));
            lbl2.setForeground(new Color(52, 73, 94));
            formPanel.add(lbl2, gbc);

            parentNameField[0] = new JTextField(20);
            parentNameField[0].setFont(new Font("Segoe UI", Font.PLAIN, 14));
            parentNameField[0].setPreferredSize(new Dimension(220, 30));
            gbc.gridx = 1;
            formPanel.add(parentNameField[0], gbc);

            // Student Phone
            gbc.gridx = 0;
            gbc.gridy = gridY++;
            JLabel lbl3 = new JLabel("Student Phone:");
            lbl3.setFont(new Font("Segoe UI", Font.BOLD, 14));
            lbl3.setForeground(new Color(52, 73, 94));
            formPanel.add(lbl3, gbc);

            studentPhoneField[0] = new JTextField(20);
            studentPhoneField[0].setFont(new Font("Segoe UI", Font.PLAIN, 14));
            studentPhoneField[0].setPreferredSize(new Dimension(220, 30));
            gbc.gridx = 1;
            formPanel.add(studentPhoneField[0], gbc);

            // Parent Phone
            gbc.gridx = 0;
            gbc.gridy = gridY++;
            JLabel lbl4 = new JLabel("Parent Phone:");
            lbl4.setFont(new Font("Segoe UI", Font.BOLD, 14));
            lbl4.setForeground(new Color(52, 73, 94));
            formPanel.add(lbl4, gbc);

            parentPhoneField[0] = new JTextField(20);
            parentPhoneField[0].setFont(new Font("Segoe UI", Font.PLAIN, 14));
            parentPhoneField[0].setPreferredSize(new Dimension(220, 30));
            gbc.gridx = 1;
            formPanel.add(parentPhoneField[0], gbc);

            // Department
            gbc.gridx = 0;
            gbc.gridy = gridY++;
            JLabel lbl5 = new JLabel("Department:");
            lbl5.setFont(new Font("Segoe UI", Font.BOLD, 14));
            lbl5.setForeground(new Color(52, 73, 94));
            formPanel.add(lbl5, gbc);

            deptField[0] = new JTextField(20);
            deptField[0].setFont(new Font("Segoe UI", Font.PLAIN, 14));
            deptField[0].setPreferredSize(new Dimension(220, 30));
            gbc.gridx = 1;
            formPanel.add(deptField[0], gbc);

            // Photo
            gbc.gridx = 0;
            gbc.gridy = gridY++;
            JLabel lbl6 = new JLabel("Photo:");
            lbl6.setFont(new Font("Segoe UI", Font.BOLD, 14));
            lbl6.setForeground(new Color(52, 73, 94));
            formPanel.add(lbl6, gbc);

            photoLabel[0] = new JLabel("No Image Selected", SwingConstants.CENTER);
            photoLabel[0].setPreferredSize(new Dimension(100, 100));
            photoLabel[0].setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
            gbc.gridx = 1;
            formPanel.add(photoLabel[0], gbc);

            // Upload Button
            gbc.gridx = 1;
            gbc.gridy = gridY++;
            ModernButton uploadBtn = new ModernButton("Upload Photo", new Color(41, 128, 185));
            uploadBtn.setPreferredSize(new Dimension(150, 35));
            formPanel.add(uploadBtn, gbc);

            uploadBtn.addActionListener(e -> {
                JFileChooser chooser = new JFileChooser();
                int r = chooser.showOpenDialog(frame);
                if (r == JFileChooser.APPROVE_OPTION) {
                    try {
                        photoIcon[0] = new ImageIcon(
                                new ImageIcon(chooser.getSelectedFile().getAbsolutePath()).getImage()
                                        .getScaledInstance(100, 100, Image.SCALE_SMOOTH));
                        photoLabel[0].setText("");
                        photoLabel[0].setIcon(photoIcon[0]);
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(frame, "Error loading image");
                    }
                }
            });
        }

        formWrapper.add(formPanel);
        // Wrap form in ScrollPane if it gets too tall
        JScrollPane scrollPane = new JScrollPane(formWrapper);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setBorder(null);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        // Footer Buttons
        JPanel buttonPanel = new JPanel();
        buttonPanel.setOpaque(false);
        buttonPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 20));

        ModernButton backBtn = new ModernButton("Back", new Color(149, 165, 166));
        backBtn.setPreferredSize(new Dimension(120, 45));

        ModernButton registerBtn = new ModernButton("Register", new Color(39, 174, 96));
        registerBtn.setPreferredSize(new Dimension(150, 45));

        buttonPanel.add(backBtn);
        buttonPanel.add(registerBtn);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        // Actions
        backBtn.addActionListener(e -> showLogin(userType));

        registerBtn.addActionListener(e -> {
            String user = usernameField.getText().trim();
            String pass = new String(passwordField.getPassword()).trim();
            if (user.isEmpty() || pass.isEmpty()) {
                JOptionPane.showMessageDialog(frame, "Fill all fields!");
                return;
            }
            if (pass.length() < 6) {
                JOptionPane.showMessageDialog(frame, "Password must be at least 6 characters long!");
                return;
            }
            if (userType.equals("Student")) {
                if (studentNameField[0].getText().trim().isEmpty() || parentNameField[0].getText().trim().isEmpty()
                        || studentPhoneField[0].getText().trim().isEmpty()
                        || parentPhoneField[0].getText().trim().isEmpty()
                        || deptField[0].getText().trim().isEmpty() || photoIcon[0] == null) {
                    JOptionPane.showMessageDialog(frame, "Fill all profile details including photo!");
                    return;
                }
                String sPhone = studentPhoneField[0].getText().trim();
                String pPhone = parentPhoneField[0].getText().trim();
                if (!sPhone.matches("\\d{10}")) {
                    JOptionPane.showMessageDialog(frame, "Student phone number must be exactly 10 digits!");
                    return;
                }
                if (!pPhone.matches("\\d{10}")) {
                    JOptionPane.showMessageDialog(frame, "Parent phone number must be exactly 10 digits!");
                    return;
                }
                StudentProfile profile = new StudentProfile(studentNameField[0].getText().trim(),
                        parentNameField[0].getText().trim(),
                        studentPhoneField[0].getText().trim(),
                        parentPhoneField[0].getText().trim(),
                        deptField[0].getText().trim(),
                        photoIcon[0],
                        null);
                registerStudent(user, pass, profile, photoIcon[0]);
            } else {
                // Ask which student this parent belongs to
                ArrayList<String> studentList = getAllStudentUsernames();
                if (!studentList.isEmpty()) {
                    String[] studentArray = studentList.toArray(new String[0]);
                    String studentUsername = (String) JOptionPane.showInputDialog(frame,
                            "Select your student:", "Student Selection",
                            JOptionPane.QUESTION_MESSAGE, null, studentArray, studentArray[0]);
                    if (studentUsername != null && !studentUsername.trim().isEmpty()) {
                        registerParent(user, pass, studentUsername.trim());
                    } else {
                        return;
                    }
                } else {
                    String studentUsername = JOptionPane.showInputDialog(frame,
                            "Enter your student's username (will be available after student registration):");
                    if (studentUsername != null && !studentUsername.trim().isEmpty()) {
                        registerParent(user, pass, studentUsername.trim());
                    } else {
                        return;
                    }
                }
            }

            JOptionPane.showMessageDialog(frame, userType + " registered successfully!");
            showLogin(userType);
        });

        frame.setContentPane(mainPanel);
        frame.revalidate();
        frame.repaint();
    }

    // ---------- Dashboard ----------
    static void showDashboard(String userType, String username) {
        frame.getContentPane().removeAll();
        frame.setSize(1000, 700);
        frame.setLocationRelativeTo(null);
        frame.setLayout(new BorderLayout());

        // --- Header Panel ---
        GradientPanel headerPanel = new GradientPanel();
        headerPanel.setLayout(new BorderLayout());
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 25, 15, 25));

        JLabel welcomeLabel = new JLabel("Welcome, " + username);
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        welcomeLabel.setForeground(new Color(44, 62, 80));

        JLabel campusLabel = new JLabel(selectedCampus + " | " + userType);
        campusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        campusLabel.setForeground(new Color(127, 140, 141));

        JPanel titleBox = new JPanel(new GridLayout(2, 1));
        titleBox.setOpaque(false);
        titleBox.add(welcomeLabel);
        titleBox.add(campusLabel);

        headerPanel.add(titleBox, BorderLayout.WEST);
        frame.add(headerPanel, BorderLayout.NORTH);

        // --- Content Panel (Right Side) ---
        JPanel rightPanel = new JPanel();
        rightPanel.setBackground(new Color(245, 247, 250)); // Light Grey-Blue
        rightPanel.setLayout(new BorderLayout());
        JLabel contentLabel = new JLabel(
                "<html><div style='text-align:center;'><h1 style='color:#34495E;'>Dashboard</h1><p style='color:#7F8C8D; font-size:14px;'>Select an option from the sidebar to view details</p></div></html>",
                SwingConstants.CENTER);
        rightPanel.add(contentLabel, BorderLayout.CENTER);
        frame.add(rightPanel, BorderLayout.CENTER);

        // --- Sidebar (Left Side) ---
        JPanel sidebarPanel = new JPanel();
        sidebarPanel.setBackground(new Color(44, 62, 80)); // Dark Blue-Grey
        sidebarPanel.setLayout(new BoxLayout(sidebarPanel, BoxLayout.Y_AXIS));
        sidebarPanel.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));
        sidebarPanel.setPreferredSize(new Dimension(220, 0));

        String[] buttons;
        if (userType.equals("Admin"))
            buttons = new String[] { "Profile", "Student Details", "Fees", "Rules", "Complaint Box", "Attendance",
                    "Visitor", "Night Out", "Logout" };
        else if (userType.equals("Student"))
            buttons = new String[] { "Profile", "Fees", "Rules", "Complaint Box", "Attendance", "Visitor", "Night Out",
                    "Logout" };
        else
            buttons = new String[] { "Profile", "Fees", "Night Out", "Visitor", "Logout" };

        for (String b : buttons) {
            JButton btn = new JButton(b);
            btn.setMaximumSize(new Dimension(200, 45));
            btn.setAlignmentX(Component.CENTER_ALIGNMENT);
            btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
            btn.setFocusPainted(false);
            btn.setBorderPainted(false);
            btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

            if (b.equals("Logout")) {
                btn.setBackground(new Color(192, 57, 43)); // Red
                btn.setForeground(Color.WHITE);
            } else {
                btn.setBackground(new Color(52, 73, 94));
                btn.setForeground(new Color(236, 240, 241));
            }

            // Hover Effect
            btn.addMouseListener(new java.awt.event.MouseAdapter() {
                public void mouseEntered(java.awt.event.MouseEvent evt) {
                    if (b.equals("Logout"))
                        btn.setBackground(new Color(231, 76, 60));
                    else
                        btn.setBackground(new Color(41, 128, 185)); // Bright Blue
                }

                public void mouseExited(java.awt.event.MouseEvent evt) {
                    if (b.equals("Logout"))
                        btn.setBackground(new Color(192, 57, 43));
                    else
                        btn.setBackground(new Color(52, 73, 94));
                }
            });

            btn.addActionListener(e -> handleDashboardAction(b, userType, username, rightPanel));

            sidebarPanel.add(btn);
            sidebarPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        }

        frame.add(sidebarPanel, BorderLayout.WEST);

        frame.revalidate();
        frame.repaint();
    }

    // ---------- Dashboard Actions ----------
    static void handleDashboardAction(String b, String userType, String username, JPanel rightPanel) {
        rightPanel.removeAll();
        switch (b) {
            case "Profile":
                handleProfile(userType, username, rightPanel);
                break;
            case "Fees":
                handleFees(userType, username, rightPanel);
                break;
            case "Rules":
                handleRules(userType, rightPanel);
                break;
            case "Complaint Box":
                handleComplaints(userType, username, rightPanel);
                break;
            case "Attendance":
                handleAttendance(userType, username, rightPanel);
                break;
            case "Visitor":
                handleVisitor(userType, username, rightPanel);
                break;
            case "Student Details":
                handleStudentDetails(rightPanel);
                break;
            case "Night Out":
                handleNightOut(userType, username, rightPanel);
                break;
            case "Logout":
                showLoginOptions();
                break;
        }
        rightPanel.revalidate();
        rightPanel.repaint();
    }

    // ---------- Profile Handler ----------
    // ---------- Profile Handler ----------
    static void handleProfile(String userType, String username, JPanel rightPanel) {
        rightPanel.setLayout(new BorderLayout());
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));
        contentPanel.setBackground(Color.WHITE);

        if (userType.equals("Student")) {
            StudentProfile prof = getStudentProfile(username);
            if (prof != null) {
                JLabel title = new JLabel("Student Profile", SwingConstants.CENTER);
                title.setFont(new Font("Segoe UI", Font.BOLD, 28));
                title.setForeground(new Color(44, 62, 80));
                title.setAlignmentX(Component.CENTER_ALIGNMENT);
                contentPanel.add(title);
                contentPanel.add(Box.createRigidArea(new Dimension(0, 30)));

                JLabel photoLabel = new JLabel(prof.photo);
                photoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
                photoLabel.setBorder(BorderFactory.createLineBorder(new Color(189, 195, 199), 1));
                contentPanel.add(photoLabel);
                contentPanel.add(Box.createRigidArea(new Dimension(0, 30)));

                addInfoLabel(contentPanel, "Student Name:", prof.studentName);
                addInfoLabel(contentPanel, "Parent Name:", prof.parentName);
                addInfoLabel(contentPanel, "Student Phone:", prof.studentPhone);
                addInfoLabel(contentPanel, "Parent Phone:", prof.parentPhone);
                addInfoLabel(contentPanel, "Department:", prof.department);

                // Quick Fee Status
                String fStatus = "Pending";
                if (prof.feeStructure != null && prof.feeStructure.contains("Status:")) {
                    String[] parts = prof.feeStructure.split(",");
                    for (String p : parts)
                        if (p.startsWith("Status:"))
                            fStatus = p.substring(7);
                }
                addInfoLabel(contentPanel, "Fee Status:", fStatus);
            } else {
                contentPanel.add(new JLabel("Profile not found"));
            }
        } else if (userType.equals("Admin")) {
            JLabel title = new JLabel("Admin Profile", SwingConstants.CENTER);
            title.setFont(new Font("Segoe UI", Font.BOLD, 28));
            title.setForeground(new Color(44, 62, 80));
            title.setAlignmentX(Component.CENTER_ALIGNMENT);
            contentPanel.add(title);
            contentPanel.add(Box.createRigidArea(new Dimension(0, 30)));
            addInfoLabel(contentPanel, "Username:", username);
            addInfoLabel(contentPanel, "Campus:", selectedCampus);
            addInfoLabel(contentPanel, "Role:", "Administrator");

            // Campus Stats Section
            contentPanel.add(Box.createRigidArea(new Dimension(0, 30)));
            JLabel statsTitle = new JLabel("Campus Summary", SwingConstants.LEFT);
            statsTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
            statsTitle.setForeground(new Color(52, 152, 219));
            statsTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
            contentPanel.add(statsTitle);
            contentPanel.add(Box.createRigidArea(new Dimension(0, 15)));

            ArrayList<StudentProfile> all = getAllStudentProfiles();
            int totalStuds = all.size();
            int paidCount = 0, pendingCount = 0, overdueCount = 0;
            for (StudentProfile p : all) {
                String s = "Pending";
                if (p.feeStructure != null && p.feeStructure.contains("Status:")) {
                    String[] parts = p.feeStructure.split(",");
                    for (String part : parts)
                        if (part.startsWith("Status:"))
                            s = part.substring(7);
                }
                if (s.equalsIgnoreCase("Paid"))
                    paidCount++;
                else if (s.equalsIgnoreCase("Overdue"))
                    overdueCount++;
                else
                    pendingCount++;
            }

            addInfoLabel(contentPanel, "Total Students:", String.valueOf(totalStuds));
            addInfoLabel(contentPanel, "Fees Paid:", String.valueOf(paidCount));
            addInfoLabel(contentPanel, "Fees Pending:", String.valueOf(pendingCount + overdueCount));

            // Standard Rate Reference
            contentPanel.add(Box.createRigidArea(new Dimension(0, 20)));
            JLabel rateRef = new JLabel(
                    "<html><i style='color:#95a5a6;'>Standard Rates - Rent: ₹5000 | Mess: ₹3000 | Elec: ₹500</i></html>");
            rateRef.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            rateRef.setAlignmentX(Component.LEFT_ALIGNMENT);
            contentPanel.add(rateRef);
        } else { // Parent
            String studentUsername = getParentStudentMapping(username);
            if (studentUsername != null) {
                StudentProfile prof = getStudentProfile(studentUsername);
                if (prof != null) {
                    JLabel title = new JLabel("Child's Profile", SwingConstants.CENTER);
                    title.setFont(new Font("Segoe UI", Font.BOLD, 28));
                    title.setForeground(new Color(44, 62, 80));
                    title.setAlignmentX(Component.CENTER_ALIGNMENT);
                    contentPanel.add(title);
                    contentPanel.add(Box.createRigidArea(new Dimension(0, 30)));

                    JLabel photoLabel = new JLabel(prof.photo);
                    photoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
                    photoLabel.setBorder(BorderFactory.createLineBorder(new Color(189, 195, 199), 1));
                    contentPanel.add(photoLabel);
                    contentPanel.add(Box.createRigidArea(new Dimension(0, 30)));

                    addInfoLabel(contentPanel, "Student Name:", prof.studentName);
                    addInfoLabel(contentPanel, "Parent Name:", prof.parentName);
                    addInfoLabel(contentPanel, "Student Phone:", prof.studentPhone);
                    addInfoLabel(contentPanel, "Parent Phone:", prof.parentPhone);
                    addInfoLabel(contentPanel, "Department:", prof.department);
                } else {
                    contentPanel.add(new JLabel("Student profile not found"));
                }
            } else {
                contentPanel.add(new JLabel("Student mapping not found"));
            }
        }

        JScrollPane scroll = new JScrollPane(contentPanel);
        scroll.setBorder(null);
        rightPanel.add(scroll, BorderLayout.CENTER);
    }

    static void addInfoLabel(JPanel panel, String label, String value) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT));
        p.setOpaque(false);
        JLabel l = new JLabel("<html><b style='color:#2c3e50;'>" + label + "</b> <span style='color:#7f8c8d;'>" + value
                + "</span></html>");
        l.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        p.add(l);
        panel.add(p);
        panel.add(Box.createRigidArea(new Dimension(0, 5)));
    }

    // ---------- Fees Handler ----------
    // ---------- Fees Handler ----------
    static void handleFees(String userType, String username, JPanel rightPanel) {
        rightPanel.setLayout(new BorderLayout());
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));
        contentPanel.setBackground(Color.WHITE);

        JLabel title = new JLabel("Fee Management", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(new Color(44, 62, 80));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        contentPanel.add(title);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 30)));

        if (userType.equals("Admin")) {
            // --- Admin View: Editor Form ---
            JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            controlPanel.setOpaque(false);
            controlPanel.add(new JLabel("Select Student: "));
            JComboBox<String> studentCombo = createStyledComboBox(getAllStudentUsernames().toArray(new String[0]));
            controlPanel.add(studentCombo);
            contentPanel.add(controlPanel);
            contentPanel.add(Box.createRigidArea(new Dimension(0, 20)));

            JPanel formPanel = new JPanel(new GridLayout(0, 2, 10, 15));
            formPanel.setOpaque(false);
            formPanel.setMaximumSize(new Dimension(500, 250));
            formPanel.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
            formPanel.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(Color.LIGHT_GRAY),
                    BorderFactory.createEmptyBorder(20, 20, 20, 20)));

            // Fields
            JTextField rentField = new JTextField("5000");
            JTextField messField = new JTextField("3000");
            JTextField electricityField = new JTextField("500");
            String[] statuses = { "Pending", "Paid", "Overdue" };
            JComboBox<String> statusCombo = new JComboBox<>(statuses);

            // Add to form
            formPanel.add(new JLabel("Room Rent (₹):"));
            formPanel.add(rentField);
            formPanel.add(new JLabel("Mess Charges (₹):"));
            formPanel.add(messField);
            formPanel.add(new JLabel("Electricity/Other (₹):"));
            formPanel.add(electricityField);
            formPanel.add(new JLabel("Status:"));
            formPanel.add(statusCombo);

            contentPanel.add(formPanel);
            contentPanel.add(Box.createRigidArea(new Dimension(0, 20)));

            ModernButton saveBtn = new ModernButton("Update Invoice", new Color(39, 174, 96));
            saveBtn.setPreferredSize(new Dimension(200, 45));
            saveBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
            contentPanel.add(saveBtn);

            // Logic
            studentCombo.addActionListener(e -> {
                String s = (String) studentCombo.getSelectedItem();
                StudentProfile p = getStudentProfile(s);
                if (p != null && p.feeStructure != null && p.feeStructure.contains(":")) {
                    // Parse: Rent:5000,Mess:3000,Elec:500,Status:Pending
                    try {
                        String[] parts = p.feeStructure.split(",");
                        for (String part : parts) {
                            String[] kv = part.split(":");
                            if (kv[0].trim().equals("Rent"))
                                rentField.setText(kv[1].trim());
                            if (kv[0].trim().equals("Mess"))
                                messField.setText(kv[1].trim());
                            if (kv[0].trim().equals("Elec"))
                                electricityField.setText(kv[1].trim());
                            if (kv[0].trim().equals("Status"))
                                statusCombo.setSelectedItem(kv[1].trim());
                        }
                    } catch (Exception ex) {
                        // Error parsing, revert to defaults
                        rentField.setText("5000");
                        messField.setText("3000");
                        electricityField.setText("500");
                        statusCombo.setSelectedItem("Pending");
                    }
                } else {
                    // Defaults
                    rentField.setText("5000");
                    messField.setText("3000");
                    electricityField.setText("500");
                    statusCombo.setSelectedItem("Pending");
                }
            });

            saveBtn.addActionListener(e -> {
                String s = (String) studentCombo.getSelectedItem();
                String data = "Rent:" + rentField.getText() + ",Mess:" + messField.getText() +
                        ",Elec:" + electricityField.getText() + ",Status:" + statusCombo.getSelectedItem();
                updateStudentFees(s, data);
                JOptionPane.showMessageDialog(frame, "Invoice Updated for " + s);
            });

            // Initial load for the first student
            if (studentCombo.getItemCount() > 0) {
                studentCombo.setSelectedIndex(0);
                // Trigger action listener manually to load fields
                java.awt.event.ActionListener[] listeners = studentCombo.getActionListeners();
                for (java.awt.event.ActionListener l : listeners) {
                    l.actionPerformed(new java.awt.event.ActionEvent(studentCombo,
                            java.awt.event.ActionEvent.ACTION_PERFORMED, null));
                }
            }

        } else {
            // --- Student/Parent View: Invoice Card ---
            String targetUser = userType.equals("Student") ? username : getParentStudentMapping(username);
            StudentProfile p = getStudentProfile(targetUser);

            String rent = "5000", mess = "3000", elec = "500", status = "Pending";

            if (p != null && p.feeStructure != null && p.feeStructure.contains(":")) {
                try {
                    String[] parts = p.feeStructure.split(",");
                    for (String part : parts) {
                        String[] kv = part.split(":");
                        if (kv[0].trim().equals("Rent"))
                            rent = kv[1].trim();
                        if (kv[0].trim().equals("Mess"))
                            mess = kv[1].trim();
                        if (kv[0].trim().equals("Elec"))
                            elec = kv[1].trim();
                        if (kv[0].trim().equals("Status"))
                            status = kv[1].trim();
                    }
                } catch (Exception ex) {
                }
            }

            int total = 0;
            try {
                total = Integer.parseInt(rent) + Integer.parseInt(mess) + Integer.parseInt(elec);
            } catch (Exception ex) {
            }

            // Invoice Panel
            JPanel invoiceCard = new JPanel();
            invoiceCard.setLayout(new BoxLayout(invoiceCard, BoxLayout.Y_AXIS));
            invoiceCard.setBackground(Color.WHITE);
            invoiceCard.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                    BorderFactory.createEmptyBorder(20, 20, 20, 20)));
            invoiceCard.setMaximumSize(new Dimension(400, 350));
            invoiceCard.setAlignmentX(Component.CENTER_ALIGNMENT);

            JLabel invTitle = new JLabel("INVOICE");
            invTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
            invTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
            invoiceCard.add(invTitle);
            invoiceCard.add(Box.createRigidArea(new Dimension(0, 20)));

            // Items
            invoiceCard.add(createInvoiceRow("Room Rent", "₹" + rent));
            invoiceCard.add(Box.createRigidArea(new Dimension(0, 10)));
            invoiceCard.add(createInvoiceRow("Mess Charges", "₹" + mess));
            invoiceCard.add(Box.createRigidArea(new Dimension(0, 10)));
            invoiceCard.add(createInvoiceRow("Electricity/Other", "₹" + elec));
            invoiceCard.add(Box.createRigidArea(new Dimension(0, 15)));

            JSeparator sep = new JSeparator();
            sep.setMaximumSize(new Dimension(350, 1));
            invoiceCard.add(sep);
            invoiceCard.add(Box.createRigidArea(new Dimension(0, 15)));

            // Total
            JPanel totalPanel = new JPanel(new BorderLayout());
            totalPanel.setOpaque(false);
            totalPanel.setMaximumSize(new Dimension(350, 30));
            JLabel totalLbl = new JLabel("Total Amount");
            totalLbl.setFont(new Font("Segoe UI", Font.BOLD, 18));
            JLabel totalVal = new JLabel("₹" + total);
            totalVal.setFont(new Font("Segoe UI", Font.BOLD, 18));
            totalPanel.add(totalLbl, BorderLayout.WEST);
            totalPanel.add(totalVal, BorderLayout.EAST);
            invoiceCard.add(totalPanel);
            invoiceCard.add(Box.createRigidArea(new Dimension(0, 20)));

            // Status Badge
            JLabel statusBadge = new JLabel(status, SwingConstants.CENTER);
            statusBadge.setOpaque(true);
            statusBadge.setFont(new Font("Segoe UI", Font.BOLD, 14));
            statusBadge.setForeground(Color.WHITE);
            statusBadge.setPreferredSize(new Dimension(100, 30));
            statusBadge.setMaximumSize(new Dimension(100, 30));
            statusBadge.setAlignmentX(Component.CENTER_ALIGNMENT);

            if (status.equalsIgnoreCase("Paid"))
                statusBadge.setBackground(new Color(39, 174, 96));
            else if (status.equalsIgnoreCase("Overdue"))
                statusBadge.setBackground(new Color(192, 57, 43));
            else
                statusBadge.setBackground(new Color(243, 156, 18)); // Orange for Pending

            invoiceCard.add(statusBadge);

            contentPanel.add(invoiceCard);
        }

        JScrollPane scroll = new JScrollPane(contentPanel);
        scroll.setBorder(null);
        rightPanel.add(scroll, BorderLayout.CENTER);
    }

    static JPanel createInvoiceRow(String label, String value) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.setMaximumSize(new Dimension(350, 25));
        JLabel l = new JLabel(label);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        l.setForeground(Color.GRAY);
        JLabel v = new JLabel(value);
        v.setFont(new Font("Segoe UI", Font.BOLD, 14));
        v.setForeground(Color.DARK_GRAY);
        p.add(l, BorderLayout.WEST);
        p.add(v, BorderLayout.EAST);
        return p;
    }

    // ---------- Rules Handler ----------
    // ---------- Rules Handler ----------
    // ---------- Rules Handler ----------
    // ---------- Rules Handler ----------
    static void handleRules(String userType, JPanel rightPanel) {
        rightPanel.setLayout(new BorderLayout());
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));
        contentPanel.setBackground(Color.WHITE);

        JLabel title = new JLabel("Hostel Rules & Regulations", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(new Color(44, 62, 80));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        contentPanel.add(title);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 30)));

        ArrayList<String> rulesList = getRules(); // Fetch from DB

        if (userType.equals("Admin")) {
            JTextArea editor = new JTextArea(20, 50);
            editor.setFont(new Font("Segoe UI", Font.PLAIN, 16));
            editor.setLineWrap(true);
            editor.setWrapStyleWord(true);
            editor.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(Color.LIGHT_GRAY),
                    BorderFactory.createEmptyBorder(10, 10, 10, 10)));

            // Join rules for editor
            StringBuilder sb = new StringBuilder();
            for (String r : rulesList) {
                sb.append(r).append("\n");
            }
            editor.setText(sb.toString().trim());

            JScrollPane editorScroll = new JScrollPane(editor);
            editorScroll.setBorder(null);
            contentPanel.add(editorScroll);
            contentPanel.add(Box.createRigidArea(new Dimension(0, 20)));

            ModernButton saveBtn = new ModernButton("Save Rules", new Color(39, 174, 96));
            saveBtn.setPreferredSize(new Dimension(200, 45));
            saveBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
            saveBtn.addActionListener(e -> {
                saveRules(editor.getText());
                JOptionPane.showMessageDialog(frame, "Rules updated successfully!");
                handleRules(userType, rightPanel); // Refresh
            });
            contentPanel.add(saveBtn);

        } else {
            // Student / Parent View
            for (int i = 0; i < rulesList.size(); i++) {
                String ruleText = rulesList.get(i);

                JPanel ruleCard = new JPanel(new BorderLayout());
                ruleCard.setBackground(new Color(248, 250, 252)); // Light grey-blue
                ruleCard.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(224, 224, 224), 1),
                        BorderFactory.createEmptyBorder(15, 15, 15, 15)));
                ruleCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80)); // Fixed height constraint

                // Rule Number Circle
                JLabel numberLabel = new JLabel(String.valueOf(i + 1), SwingConstants.CENTER);
                numberLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
                numberLabel.setForeground(Color.WHITE);
                numberLabel.setOpaque(true);
                numberLabel.setBackground(new Color(52, 152, 219)); // Blue circle
                numberLabel.setPreferredSize(new Dimension(30, 30));

                JPanel numberPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
                numberPanel.setOpaque(false);
                numberPanel.add(numberLabel);
                numberPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 15));

                // Rule Text
                JLabel textLabel = new JLabel("<html><body style='width: 400px;'>"
                        + ruleText // Display full text, assuming DB stores clean text
                        + "</body></html>");
                textLabel.setFont(new Font("Segoe UI", Font.PLAIN, 15));
                textLabel.setForeground(new Color(44, 62, 80));

                ruleCard.add(numberPanel, BorderLayout.WEST);
                ruleCard.add(textLabel, BorderLayout.CENTER);

                contentPanel.add(ruleCard);
                contentPanel.add(Box.createRigidArea(new Dimension(0, 10)));
            }
        }

        JScrollPane scroll = new JScrollPane(contentPanel);
        scroll.setBorder(null);
        rightPanel.add(scroll, BorderLayout.CENTER);
    }

    // ---------- Complaints Handler ----------
    // ---------- Complaints Handler ----------
    static void handleComplaints(String userType, String username, JPanel rightPanel) {
        rightPanel.setLayout(new BorderLayout());
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));
        contentPanel.setBackground(Color.WHITE);

        if (userType.equals("Student")) {
            JLabel title = new JLabel("Complaint Box", SwingConstants.CENTER);
            title.setFont(new Font("Segoe UI", Font.BOLD, 28));
            title.setForeground(new Color(44, 62, 80));
            title.setAlignmentX(Component.CENTER_ALIGNMENT);
            contentPanel.add(title);
            contentPanel.add(Box.createRigidArea(new Dimension(0, 30)));

            JPanel formPanel = new JPanel(new GridBagLayout());
            formPanel.setOpaque(false);
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(10, 10, 10, 10);
            gbc.fill = GridBagConstraints.HORIZONTAL;

            gbc.gridx = 0;
            gbc.gridy = 0;
            JLabel lbl = new JLabel("Complaint:");
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
            formPanel.add(lbl, gbc);

            JTextArea complaintField = new JTextArea(4, 30);
            complaintField.setLineWrap(true);
            complaintField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            complaintField.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
            JScrollPane textScroll = new JScrollPane(complaintField);
            gbc.gridx = 1;
            formPanel.add(textScroll, gbc);

            ModernButton submitBtn = new ModernButton("Submit Complaint", new Color(46, 204, 113));
            submitBtn.setPreferredSize(new Dimension(200, 40));
            gbc.gridx = 1;
            gbc.gridy = 1;
            formPanel.add(submitBtn, gbc);

            submitBtn.addActionListener(e -> {
                String complaint = complaintField.getText().trim();
                if (complaint.isEmpty()) {
                    JOptionPane.showMessageDialog(frame, "Please enter your complaint!");
                    return;
                }
                LocalDate now = LocalDate.now();
                String dateStr = String.format("%02d %02d %04d", now.getDayOfMonth(), now.getMonthValue(),
                        now.getYear());
                addComplaint(username, complaint, dateStr);
                JOptionPane.showMessageDialog(frame, "Complaint submitted successfully!");
                handleComplaints(userType, username, rightPanel);
            });

            contentPanel.add(formPanel);
            contentPanel.add(Box.createRigidArea(new Dimension(0, 40)));

            JLabel historyLabel = new JLabel("Your Complaints:", SwingConstants.LEFT);
            historyLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
            historyLabel.setForeground(new Color(52, 73, 94));
            historyLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            contentPanel.add(historyLabel);
            contentPanel.add(Box.createRigidArea(new Dimension(0, 15)));

            ArrayList<Complaint> complaints = getComplaints(username);
            if (complaints != null && !complaints.isEmpty()) {
                for (Complaint c : complaints) {
                    JPanel compPanel = new JPanel(new BorderLayout());
                    compPanel.setBackground(new Color(248, 250, 252));
                    compPanel.setBorder(BorderFactory.createCompoundBorder(
                            BorderFactory.createLineBorder(new Color(189, 195, 199)),
                            BorderFactory.createEmptyBorder(15, 15, 15, 15)));
                    compPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));

                    String statusColor = c.status.equals("Pending") ? "#f39c12"
                            : c.status.equals("Resolved") ? "#27ae60" : "#c0392b";
                    JLabel compLabel = new JLabel(
                            "<html><b style='color:#34495E; font-size:14px;'>Date:</b> <span style='font-size:14px;'>"
                                    + c.date +
                                    "</span> | <b style='color:#34495E; font-size:14px;'>Status:</b> <span style='color:"
                                    + statusColor + "; font-weight:bold; font-size:14px;'>" + c.status
                                    + "</span><br><br>" +
                                    "<span style='color:#7F8C8D; font-size:14px;'>" + c.complaint + "</span></html>");
                    compPanel.add(compLabel, BorderLayout.CENTER);
                    contentPanel.add(compPanel);
                    contentPanel.add(Box.createRigidArea(new Dimension(0, 15)));
                }
            } else {
                contentPanel.add(new JLabel("No complaints submitted yet"));
            }

        } else { // Admin
            JLabel title = new JLabel("All Complaints", SwingConstants.CENTER);
            title.setFont(new Font("Segoe UI", Font.BOLD, 28));
            title.setForeground(new Color(44, 62, 80));
            title.setAlignmentX(Component.CENTER_ALIGNMENT);
            contentPanel.add(title);
            contentPanel.add(Box.createRigidArea(new Dimension(0, 30)));

            ArrayList<Complaint> allComplaints = getAllComplaints();
            boolean hasComplaints = !allComplaints.isEmpty();
            for (Complaint c : allComplaints) {
                JPanel compPanel = new JPanel(new BorderLayout());
                compPanel.setBackground(new Color(248, 250, 252));
                compPanel.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(189, 195, 199)),
                        BorderFactory.createEmptyBorder(15, 15, 15, 15)));
                compPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 140));

                String statusColor = c.status.equals("Pending") ? "#f39c12"
                        : c.status.equals("Resolved") ? "#27ae60" : "#c0392b";
                JLabel compLabel = new JLabel(
                        "<html><b style='color:#34495E; font-size:14px;'>Student:</b> <span style='font-size:14px;'>"
                                + c.studentName +
                                "</span> | <b style='color:#34495E; font-size:14px;'>Date:</b> <span style='font-size:14px;'>"
                                + c.date +
                                "</span> | <b style='color:#34495E; font-size:14px;'>Status:</b> <span style='color:"
                                + statusColor + "; font-weight:bold; font-size:14px;'>" + c.status + "</span><br><br>" +
                                "<span style='color:#7F8C8D; font-size:14px;'>" + c.complaint + "</span></html>");
                compPanel.add(compLabel, BorderLayout.CENTER);

                if (c.status.equals("Pending")) {
                    ModernButton resolveBtn = new ModernButton("Mark Resolved", new Color(39, 174, 96));
                    resolveBtn.setPreferredSize(new Dimension(150, 35));

                    final Complaint complaint = c;
                    resolveBtn.addActionListener(ev -> {
                        updateComplaintStatus(complaint.studentName, complaint.complaint, complaint.date, "Resolved");
                        handleComplaints(userType, username, rightPanel);
                    });

                    JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
                    btnPanel.setOpaque(false);
                    btnPanel.add(resolveBtn);
                    compPanel.add(btnPanel, BorderLayout.SOUTH);
                }

                contentPanel.add(compPanel);
                contentPanel.add(Box.createRigidArea(new Dimension(0, 15)));
            }

            if (!hasComplaints) {
                contentPanel.add(new JLabel("No complaints available"));
            }
        }

        JScrollPane scroll = new JScrollPane(contentPanel);
        scroll.setBorder(null);
        rightPanel.add(scroll, BorderLayout.CENTER);
    }

    // ---------- Attendance Handler ----------
    // ---------- Attendance Handler ----------
    static void handleAttendance(String userType, String username, JPanel rightPanel) {
        rightPanel.setLayout(new BorderLayout());
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));
        contentPanel.setBackground(Color.WHITE);

        if (userType.equals("Admin")) {
            JLabel title = new JLabel("Mark Attendance", SwingConstants.CENTER);
            title.setFont(new Font("Segoe UI", Font.BOLD, 28));
            title.setForeground(new Color(44, 62, 80));
            title.setAlignmentX(Component.CENTER_ALIGNMENT);
            contentPanel.add(title);
            contentPanel.add(Box.createRigidArea(new Dimension(0, 30)));

            JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            controlPanel.setOpaque(false);
            controlPanel.add(new JLabel("Date: "));
            JPanel datePicker = createDatePicker(null);
            datePicker.setOpaque(false);
            controlPanel.add(datePicker);
            contentPanel.add(controlPanel);
            contentPanel.add(Box.createRigidArea(new Dimension(0, 10)));

            // List of students with checkboxes
            JPanel listPanel = new JPanel();
            listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
            listPanel.setBackground(Color.WHITE);

            ArrayList<JCheckBox> checkBoxes = new ArrayList<>();
            ArrayList<String> students = getAllStudentUsernames();
            if (students.isEmpty()) {
                listPanel.add(new JLabel("No students found in this campus."));
            } else {
                for (String s : students) {
                    JCheckBox cb = new JCheckBox(s);
                    cb.setFont(new Font("Segoe UI", Font.PLAIN, 16));
                    cb.setOpaque(false);
                    cb.setSelected(true); // Default present
                    checkBoxes.add(cb);
                    listPanel.add(cb);
                }
            }
            JScrollPane listScroll = new JScrollPane(listPanel);
            listScroll.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
            listScroll.setPreferredSize(new Dimension(500, 300));
            contentPanel.add(listScroll);
            contentPanel.add(Box.createRigidArea(new Dimension(0, 20)));

            ModernButton submitBtn = new ModernButton("Submit Attendance", new Color(39, 174, 96));
            submitBtn.setPreferredSize(new Dimension(200, 40));
            submitBtn.addActionListener(e -> {
                String date = getDateFromPicker(datePicker);
                int presentCount = 0;
                for (JCheckBox cb : checkBoxes) {
                    String status = cb.isSelected() ? "Present" : "Absent";
                    addAttendance(cb.getText(), date, status);
                    if (cb.isSelected())
                        presentCount++;
                }
                JOptionPane.showMessageDialog(frame,
                        "Attendance Marked!\nPresent: " + presentCount + "\nAbsent: "
                                + (checkBoxes.size() - presentCount));
            });
            contentPanel.add(submitBtn);

        } else { // Student
            JLabel title = new JLabel("Your Attendance", SwingConstants.CENTER);
            title.setFont(new Font("Segoe UI", Font.BOLD, 28));
            title.setForeground(new Color(44, 62, 80));
            title.setAlignmentX(Component.CENTER_ALIGNMENT);
            contentPanel.add(title);
            contentPanel.add(Box.createRigidArea(new Dimension(0, 30)));

            ArrayList<String> attendance = getAttendance(username);
            if (attendance != null && !attendance.isEmpty()) {
                int present = 0, absent = 0;
                for (String record : attendance) {
                    JPanel attPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
                    attPanel.setBackground(new Color(248, 250, 252));
                    attPanel.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
                    attPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

                    JLabel attLabel = new JLabel(record);
                    attLabel.setFont(new Font("Segoe UI", Font.PLAIN, 15));
                    if (record.contains("Present")) {
                        attLabel.setForeground(new Color(39, 174, 96));
                        present++;
                    } else {
                        attLabel.setForeground(new Color(192, 57, 43));
                        absent++;
                    }
                    attPanel.add(attLabel);
                    contentPanel.add(attPanel);
                    contentPanel.add(Box.createRigidArea(new Dimension(0, 8)));
                }

                int total = present + absent;
                double percentage = total > 0 ? (present * 100.0 / total) : 0;
                JLabel summary = new JLabel(String.format(
                        "<html><div style='text-align:center; padding:10px; border:1px solid #bdc3c7; border-radius:5px;'><b>Total:</b> %d | <span style='color:#27ae60;'><b>Present:</b> %d</span> | <span style='color:#c0392b;'><b>Absent:</b> %d</span> | <b>Percentage:</b> %.1f%%</div></html>",
                        total, present, absent, percentage));
                summary.setFont(new Font("Segoe UI", Font.PLAIN, 16));
                summary.setAlignmentX(Component.CENTER_ALIGNMENT);
                contentPanel.add(Box.createRigidArea(new Dimension(0, 25)));
                contentPanel.add(summary);
            } else {
                contentPanel.add(new JLabel("No attendance records found"));
            }
        }

        JScrollPane scroll = new JScrollPane(contentPanel);
        scroll.setBorder(null);
        rightPanel.add(scroll, BorderLayout.CENTER);
    }

    // ---------- Visitor Handler ----------
    // ---------- Visitor Handler ----------
    static void handleVisitor(String userType, String username, JPanel rightPanel) {
        rightPanel.setLayout(new BorderLayout());
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));
        contentPanel.setBackground(Color.WHITE);

        if (userType.equals("Student")) {
            JLabel title = new JLabel("Visitor Registration", SwingConstants.CENTER);
            title.setFont(new Font("Segoe UI", Font.BOLD, 28));
            title.setForeground(new Color(44, 62, 80));
            title.setAlignmentX(Component.CENTER_ALIGNMENT);
            contentPanel.add(title);
            contentPanel.add(Box.createRigidArea(new Dimension(0, 30)));

            JPanel formPanel = new JPanel(new GridBagLayout());
            formPanel.setOpaque(false);
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(10, 10, 10, 10);
            gbc.fill = GridBagConstraints.HORIZONTAL;

            gbc.gridx = 0;
            gbc.gridy = 0;
            JLabel lbl1 = new JLabel("Visitor Name:");
            lbl1.setFont(new Font("Segoe UI", Font.BOLD, 14));
            formPanel.add(lbl1, gbc);
            JTextField visitorNameField = new JTextField(15);
            visitorNameField.setPreferredSize(new Dimension(200, 30));
            gbc.gridx = 1;
            formPanel.add(visitorNameField, gbc);

            gbc.gridx = 0;
            gbc.gridy = 1;
            JLabel lbl2 = new JLabel("Relation:");
            lbl2.setFont(new Font("Segoe UI", Font.BOLD, 14));
            formPanel.add(lbl2, gbc);
            JTextField relationField = new JTextField(15);
            relationField.setPreferredSize(new Dimension(200, 30));
            gbc.gridx = 1;
            formPanel.add(relationField, gbc);

            gbc.gridx = 0;
            gbc.gridy = 2;
            JLabel lbl3 = new JLabel("Date:");
            lbl3.setFont(new Font("Segoe UI", Font.BOLD, 14));
            formPanel.add(lbl3, gbc);
            JPanel datePicker = createDatePicker(null);
            datePicker.setOpaque(false);
            gbc.gridx = 1;
            formPanel.add(datePicker, gbc);

            gbc.gridx = 0;
            gbc.gridy = 3;
            JLabel lbl4 = new JLabel("Time:");
            lbl4.setFont(new Font("Segoe UI", Font.BOLD, 14));
            formPanel.add(lbl4, gbc);
            JPanel timePicker = createTimePicker("10:00 AM");
            timePicker.setOpaque(false);
            gbc.gridx = 1;
            formPanel.add(timePicker, gbc);

            gbc.gridx = 0;
            gbc.gridy = 4;
            JLabel lbl5 = new JLabel("Purpose:");
            lbl5.setFont(new Font("Segoe UI", Font.BOLD, 14));
            formPanel.add(lbl5, gbc);
            JTextField purposeField = new JTextField(15);
            purposeField.setPreferredSize(new Dimension(200, 30));
            gbc.gridx = 1;
            formPanel.add(purposeField, gbc);

            ModernButton submitBtn = new ModernButton("Register Visitor", new Color(39, 174, 96));
            submitBtn.setPreferredSize(new Dimension(200, 40));
            gbc.gridx = 1;
            gbc.gridy = 5;
            formPanel.add(submitBtn, gbc);

            submitBtn.addActionListener(e -> {
                String visitorName = visitorNameField.getText().trim();
                String relation = relationField.getText().trim();
                String date = getDateFromPicker(datePicker);
                String time = getTimeFromPicker(timePicker);
                String purpose = purposeField.getText().trim();

                if (visitorName.isEmpty() || relation.isEmpty() || purpose.isEmpty()) {
                    JOptionPane.showMessageDialog(frame, "Fill all fields!");
                    return;
                }

                addVisitor(username, visitorName, relation, date, time, purpose);
                JOptionPane.showMessageDialog(frame, "Visitor registered successfully!");
                handleVisitor(userType, username, rightPanel);
            });

            contentPanel.add(formPanel);
            contentPanel.add(Box.createRigidArea(new Dimension(0, 40)));

            JLabel historyLabel = new JLabel("Visitor History:", SwingConstants.LEFT);
            historyLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
            historyLabel.setForeground(new Color(44, 62, 80));
            historyLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            contentPanel.add(historyLabel);
            contentPanel.add(Box.createRigidArea(new Dimension(0, 15)));

            ArrayList<Visitor> visitors = getVisitors(username);
            if (visitors != null && !visitors.isEmpty()) {
                for (Visitor v : visitors) {
                    addVisitorCard(contentPanel, v, false);
                }
            } else {
                contentPanel.add(new JLabel("No visitors registered yet"));
            }

        } else { // Admin or Parent
            JLabel title = new JLabel(userType.equals("Admin") ? "All Visitors" : "Child's Visitors",
                    SwingConstants.CENTER);
            title.setFont(new Font("Segoe UI", Font.BOLD, 28));
            title.setForeground(new Color(44, 62, 80));
            title.setAlignmentX(Component.CENTER_ALIGNMENT);
            contentPanel.add(title);
            contentPanel.add(Box.createRigidArea(new Dimension(0, 30)));

            boolean hasVisitors = false;
            if (userType.equals("Admin")) {
                ArrayList<Visitor> allVisitors = getAllVisitors();
                hasVisitors = !allVisitors.isEmpty();
                for (Visitor v : allVisitors) {
                    addVisitorCard(contentPanel, v, true);
                }
            } else { // Parent
                String studentUsername = getParentStudentMapping(username);
                if (studentUsername != null) {
                    ArrayList<Visitor> visitors = getVisitors(studentUsername);
                    if (visitors != null && !visitors.isEmpty()) {
                        hasVisitors = true;
                        for (Visitor v : visitors) {
                            addVisitorCard(contentPanel, v, false);
                        }
                    }
                }
            }

            if (!hasVisitors) {
                contentPanel.add(new JLabel("No visitors found"));
            }
        }

        JScrollPane scroll = new JScrollPane(contentPanel);
        scroll.setBorder(null);
        rightPanel.add(scroll, BorderLayout.CENTER);
    }

    static void addVisitorCard(JPanel panel, Visitor v, boolean showActionButtons) {
        JPanel visPanel = new JPanel(new BorderLayout());
        visPanel.setBackground(new Color(248, 250, 252));
        visPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(189, 195, 199)),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)));
        visPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));

        String studentInfo = showActionButtons ? "<b>Student:</b> " + v.studentName + " | " : "";

        // Status Badge Color
        String statusColor = "#7f8c8d"; // Default grey
        if (v.status.equalsIgnoreCase("Approved"))
            statusColor = "#27ae60"; // Green
        else if (v.status.equalsIgnoreCase("Rejected"))
            statusColor = "#c0392b"; // Red
        else if (v.status.equalsIgnoreCase("Pending"))
            statusColor = "#f39c12"; // Orange

        JLabel visLabel = new JLabel(
                "<html>" + studentInfo + "<b>Visitor:</b> " + v.visitorName + " (" + v.relation + ")<br>" +
                        "<span style='color:#7f8c8d;'>Date: " + v.date + " | Time: " + v.time + "</span><br>" +
                        "<b>Purpose:</b> " + v.purpose + "<br>" +
                        "<b>Status:</b> <span style='color:" + statusColor + ";'>" + v.status + "</span></html>");
        visLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        visLabel.setForeground(new Color(44, 62, 80));

        visPanel.add(visLabel, BorderLayout.CENTER);

        if (showActionButtons && v.status.equalsIgnoreCase("Pending")) {
            JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            actionPanel.setOpaque(false);

            ModernButton approveBtn = new ModernButton("Approve", new Color(46, 204, 113));
            approveBtn.setPreferredSize(new Dimension(100, 30));
            approveBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));

            ModernButton rejectBtn = new ModernButton("Reject", new Color(231, 76, 60));
            rejectBtn.setPreferredSize(new Dimension(100, 30));
            rejectBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));

            approveBtn.addActionListener(e -> {
                updateVisitorStatus(v.studentName, v.visitorName, v.date, "Approved");
                JOptionPane.showMessageDialog(frame, "Visitor Approved!");
                // Refresh the visitor panel - this is tricky because we're inside the card.
                // For simplicity, we just notify and suggest a manual refresh or reload the
                // dashboard handler
                // Actually, let's just trigger the dashboard refresh for visitor if we can
                handleVisitor("Admin", null, (JPanel) panel.getParent().getParent().getParent()); // This is a hacky way
                                                                                                  // to find the right
                                                                                                  // panel
            });

            rejectBtn.addActionListener(e -> {
                updateVisitorStatus(v.studentName, v.visitorName, v.date, "Rejected");
                JOptionPane.showMessageDialog(frame, "Visitor Rejected!");
                handleVisitor("Admin", null, (JPanel) panel.getParent().getParent().getParent());
            });

            actionPanel.add(approveBtn);
            actionPanel.add(rejectBtn);
            visPanel.add(actionPanel, BorderLayout.SOUTH);
            visPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 160));
        }

        panel.add(visPanel);
        panel.add(Box.createRigidArea(new Dimension(0, 15)));
    }

    // ---------- Student Details Handler ----------
    // ---------- Student Details Handler ----------
    static void handleStudentDetails(JPanel rightPanel) {
        rightPanel.setLayout(new BorderLayout());
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));
        contentPanel.setBackground(Color.WHITE);

        JLabel title = new JLabel("All Students", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(new Color(44, 62, 80));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        contentPanel.add(title);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 30)));

        ArrayList<StudentProfile> allProfiles = getAllStudentProfiles();
        ArrayList<String> allUsernames = getAllStudentUsernames();
        if (allProfiles.isEmpty()) {
            contentPanel.add(new JLabel("No students registered yet"));
        } else {
            for (int i = 0; i < allProfiles.size() && i < allUsernames.size(); i++) {
                String username = allUsernames.get(i);
                StudentProfile prof = allProfiles.get(i);

                // Parse Fee Details
                String rent = "5000", mess = "3000", elec = "500", feeStatus = "Not Set", feeColor = "#7f8c8d";
                if (prof.feeStructure != null && !prof.feeStructure.isEmpty()) {
                    try {
                        String[] fParts = prof.feeStructure.split(",");
                        for (String fP : fParts) {
                            String[] kv = fP.split(":");
                            if (kv[0].trim().equals("Rent"))
                                rent = kv[1].trim();
                            if (kv[0].trim().equals("Mess"))
                                mess = kv[1].trim();
                            if (kv[0].trim().equals("Elec"))
                                elec = kv[1].trim();
                            if (kv[0].trim().equals("Status"))
                                feeStatus = kv[1].trim();
                        }
                    } catch (Exception ex) {
                    }
                }

                if (feeStatus.equalsIgnoreCase("Paid"))
                    feeColor = "#27ae60";
                else if (feeStatus.equalsIgnoreCase("Pending"))
                    feeColor = "#f39c12";
                else if (feeStatus.equalsIgnoreCase("Overdue"))
                    feeColor = "#c0392b";

                int totalFee = 0;
                try {
                    totalFee = Integer.parseInt(rent) + Integer.parseInt(mess) + Integer.parseInt(elec);
                } catch (Exception ex) {
                }

                JPanel studentPanel = new JPanel(new BorderLayout());
                studentPanel.setBackground(new Color(248, 250, 252));
                studentPanel.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(46, 204, 113), 2),
                        BorderFactory.createEmptyBorder(20, 20, 20, 20)));
                studentPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 220));

                JPanel leftPart = new JPanel();
                leftPart.setOpaque(false);
                leftPart.setLayout(new BoxLayout(leftPart, BoxLayout.Y_AXIS));

                JLabel nameLabel = new JLabel("<html><b style='font-size:18px; color:#2c3e50;'>" + prof.studentName
                        + " <span style='font-weight:normal; color:#95a5a6;'>(" + username + ")</span></b></html>");
                leftPart.add(nameLabel);
                leftPart.add(Box.createRigidArea(new Dimension(0, 10)));

                leftPart.add(new JLabel(
                        "<html><span style='color:#7f8c8d;'>Department:</span> " + prof.department + "</html>"));
                leftPart.add(Box.createRigidArea(new Dimension(0, 5)));
                leftPart.add(new JLabel(
                        "<html><span style='color:#7f8c8d;'>Contact:</span> " + prof.studentPhone + "</html>"));
                leftPart.add(Box.createRigidArea(new Dimension(0, 5)));
                leftPart.add(new JLabel("<html><span style='color:#7f8c8d;'>Parent:</span> " + prof.parentName + " ("
                        + prof.parentPhone + ")</html>"));
                leftPart.add(Box.createRigidArea(new Dimension(0, 10)));

                // Info Badges
                JPanel badgePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
                badgePanel.setOpaque(false);

                JLabel feeBadge = new JLabel("<html><div style='background-color:" + feeColor
                        + "; color:white; padding:3px 10px; border-radius:10px;'>Status: " + feeStatus
                        + "</div></html>");
                feeBadge.setFont(new Font("Segoe UI", Font.BOLD, 12));
                badgePanel.add(feeBadge);

                badgePanel.add(Box.createRigidArea(new Dimension(10, 0)));

                JLabel campusBadge = new JLabel(
                        "<html><div style='background-color:#34495e; color:white; padding:3px 10px; border-radius:10px;'>Campus: "
                                + selectedCampus + "</div></html>");
                campusBadge.setFont(new Font("Segoe UI", Font.BOLD, 12));
                badgePanel.add(campusBadge);

                leftPart.add(badgePanel);
                leftPart.add(Box.createRigidArea(new Dimension(0, 10)));

                // Show Breakdown
                JLabel breakdownLabel = new JLabel(
                        "<html><span style='color:#7f8c8d; font-size:11px;'>Rent: ₹" + rent + " | Mess: ₹" + mess
                                + " | Elec: ₹" + elec + " | <b>Total: ₹" + totalFee + "</b></span></html>");
                breakdownLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                leftPart.add(breakdownLabel);

                studentPanel.add(leftPart, BorderLayout.CENTER);

                if (prof.photo != null) {
                    JLabel photo = new JLabel(prof.photo);
                    photo.setBorder(BorderFactory.createLineBorder(new Color(224, 224, 224), 2));
                    JPanel photoWrap = new JPanel(new BorderLayout());
                    photoWrap.setOpaque(false);
                    photoWrap.add(photo, BorderLayout.NORTH);
                    studentPanel.add(photoWrap, BorderLayout.EAST);
                }

                contentPanel.add(studentPanel);
                contentPanel.add(Box.createRigidArea(new Dimension(0, 20)));
            }
        }

        JScrollPane scroll = new JScrollPane(contentPanel);
        scroll.setBorder(null);
        rightPanel.add(scroll, BorderLayout.CENTER);
    }

    // ---------- Night Out Handler ----------
    // ---------- Night Out Handler ----------
    static void handleNightOut(String userType, String username, JPanel rightPanel) {
        rightPanel.setLayout(new BorderLayout());
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));
        contentPanel.setBackground(Color.WHITE);

        if (userType.equals("Student")) {
            JLabel title = new JLabel("Night Out Request", SwingConstants.CENTER);
            title.setFont(new Font("Segoe UI", Font.BOLD, 28));
            title.setForeground(new Color(44, 62, 80));
            title.setAlignmentX(Component.CENTER_ALIGNMENT);
            contentPanel.add(title);
            contentPanel.add(Box.createRigidArea(new Dimension(0, 30)));

            JPanel formPanel = new JPanel(new GridBagLayout());
            formPanel.setOpaque(false);
            GridBagConstraints gbcNO = new GridBagConstraints();
            gbcNO.insets = new Insets(10, 10, 10, 10);
            gbcNO.fill = GridBagConstraints.HORIZONTAL;

            gbcNO.gridx = 0;
            gbcNO.gridy = 0;
            JLabel lbl1 = new JLabel("From Date:");
            lbl1.setFont(new Font("Segoe UI", Font.BOLD, 14));
            formPanel.add(lbl1, gbcNO);
            JPanel fromDatePicker = createDatePicker(null);
            fromDatePicker.setOpaque(false);
            gbcNO.gridx = 1;
            formPanel.add(fromDatePicker, gbcNO);

            gbcNO.gridx = 0;
            gbcNO.gridy = 1;
            JLabel lbl2 = new JLabel("To Date:");
            lbl2.setFont(new Font("Segoe UI", Font.BOLD, 14));
            formPanel.add(lbl2, gbcNO);
            JPanel toDatePicker = createDatePicker(null);
            toDatePicker.setOpaque(false);
            gbcNO.gridx = 1;
            formPanel.add(toDatePicker, gbcNO);

            gbcNO.gridx = 0;
            gbcNO.gridy = 2;
            JLabel lbl3 = new JLabel("Reason:");
            lbl3.setFont(new Font("Segoe UI", Font.BOLD, 14));
            formPanel.add(lbl3, gbcNO);
            JTextArea reasonField = new JTextArea(3, 20);
            reasonField.setLineWrap(true);
            reasonField.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
            JScrollPane reasonScroll = new JScrollPane(reasonField);
            gbcNO.gridx = 1;
            formPanel.add(reasonScroll, gbcNO);

            ModernButton submitBtn = new ModernButton("Submit Request", new Color(39, 174, 96));
            submitBtn.setPreferredSize(new Dimension(200, 40));
            gbcNO.gridx = 1;
            gbcNO.gridy = 3;
            formPanel.add(submitBtn, gbcNO);

            submitBtn.addActionListener(ev -> {
                String from = getDateFromPicker(fromDatePicker);
                String to = getDateFromPicker(toDatePicker);
                String reason = reasonField.getText().trim();
                if (reason.isEmpty()) {
                    JOptionPane.showMessageDialog(frame, "Fill all fields!");
                    return;
                }
                addNightOutRequest(username, from, to, reason);
                JOptionPane.showMessageDialog(frame, "Request Submitted!");
                handleNightOut(userType, username, rightPanel);
            });

            contentPanel.add(formPanel);
            contentPanel.add(Box.createRigidArea(new Dimension(0, 40)));

            JLabel historyLabel = new JLabel("Your Requests:", SwingConstants.LEFT);
            historyLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
            historyLabel.setForeground(new Color(44, 62, 80));
            historyLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            contentPanel.add(historyLabel);
            contentPanel.add(Box.createRigidArea(new Dimension(0, 15)));

            ArrayList<NightOutRequest> requests = getNightOutRequests(username);
            if (requests != null && !requests.isEmpty()) {
                for (NightOutRequest req : requests) {
                    JPanel reqPanel = new JPanel(new BorderLayout());
                    reqPanel.setBackground(new Color(248, 250, 252));
                    reqPanel.setBorder(BorderFactory.createCompoundBorder(
                            BorderFactory.createLineBorder(new Color(189, 195, 199)),
                            BorderFactory.createEmptyBorder(15, 15, 15, 15)));
                    reqPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));

                    String statusColor = req.status.equals("Pending") ? "#f39c12"
                            : req.status.equals("Accepted") ? "#27ae60" : "#c0392b";
                    JLabel lbl = new JLabel("<html><b style='color:#34495E;'>From:</b> " + req.fromDate +
                            " | <b style='color:#34495E;'>To:</b> " + req.toDate +
                            " | <b>Status:</b> <span style='color:" + statusColor + "; font-weight:bold;'>" + req.status
                            + "</span><br><br>" +
                            "<span style='color:#7f8c8d;'>" + req.reason + "</span></html>");
                    lbl.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                    reqPanel.add(lbl, BorderLayout.CENTER);
                    contentPanel.add(reqPanel);
                    contentPanel.add(Box.createRigidArea(new Dimension(0, 15)));
                }
            } else {
                contentPanel.add(new JLabel("No requests submitted yet"));
            }

            JScrollPane scroll = new JScrollPane(contentPanel);
            scroll.setBorder(null);
            rightPanel.add(scroll, BorderLayout.CENTER);

        } else if (userType.equals("Admin")) { // Admin view
            JLabel title = new JLabel("Night Out Requests", SwingConstants.CENTER);
            title.setFont(new Font("Segoe UI", Font.BOLD, 28));
            title.setForeground(new Color(44, 62, 80));
            title.setAlignmentX(Component.CENTER_ALIGNMENT);
            contentPanel.add(title);
            contentPanel.add(Box.createRigidArea(new Dimension(0, 30)));

            ArrayList<NightOutRequest> allRequests = getAllNightOutRequests();
            boolean hasRequests = !allRequests.isEmpty();
            for (NightOutRequest req : allRequests) {
                JPanel reqPanel = new JPanel(new BorderLayout());
                reqPanel.setBackground(new Color(248, 250, 252));
                reqPanel.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(189, 195, 199)),
                        BorderFactory.createEmptyBorder(15, 15, 15, 15)));
                reqPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 140));

                String statusColor = req.status.equals("Pending") ? "#f39c12"
                        : req.status.equals("Accepted") ? "#27ae60" : "#c0392b";
                JLabel lbl = new JLabel("<html><b style='color:#34495E;'>Student:</b> " + req.studentName +
                        " | <b>From:</b> " + req.fromDate +
                        " | <b>To:</b> " + req.toDate +
                        " | <b>Status:</b> <span style='color:" + statusColor + "; font-weight:bold;'>" + req.status
                        + "</span><br><br>" +
                        "<span style='color:#7f8c8d;'>" + req.reason + "</span></html>");
                lbl.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                reqPanel.add(lbl, BorderLayout.CENTER);

                if (req.status.equals("Pending")) {
                    JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
                    btnPanel.setOpaque(false);

                    ModernButton accept = new ModernButton("Accept", new Color(39, 174, 96));
                    accept.setPreferredSize(new Dimension(100, 35));

                    ModernButton reject = new ModernButton("Reject", new Color(192, 57, 43));
                    reject.setPreferredSize(new Dimension(100, 35));

                    final NightOutRequest request = req;
                    accept.addActionListener(ev -> {
                        updateNightOutStatus(request.studentName, request.fromDate, request.toDate, "Accepted");
                        handleNightOut(userType, username, rightPanel);
                    });
                    reject.addActionListener(ev -> {
                        updateNightOutStatus(request.studentName, request.fromDate, request.toDate, "Rejected");
                        handleNightOut(userType, username, rightPanel);
                    });
                    btnPanel.add(accept);
                    btnPanel.add(reject);
                    reqPanel.add(btnPanel, BorderLayout.SOUTH);
                }
                contentPanel.add(reqPanel);
                contentPanel.add(Box.createRigidArea(new Dimension(0, 15)));
            }

            if (!hasRequests) {
                contentPanel.add(new JLabel("No night out requests available"));
            }

            JScrollPane scroll = new JScrollPane(contentPanel);
            scroll.setBorder(null);
            rightPanel.add(scroll, BorderLayout.CENTER);
        } else { // Parent view
            rightPanel.setLayout(new BorderLayout());
            JPanel parentContentPanel = new JPanel();
            parentContentPanel.setLayout(new BoxLayout(parentContentPanel, BoxLayout.Y_AXIS));
            parentContentPanel.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));
            parentContentPanel.setBackground(Color.WHITE);

            JLabel title = new JLabel("Child's Night Out Requests", SwingConstants.CENTER);
            title.setFont(new Font("Segoe UI", Font.BOLD, 28));
            title.setForeground(new Color(44, 62, 80));
            title.setAlignmentX(Component.CENTER_ALIGNMENT);
            parentContentPanel.add(title);
            parentContentPanel.add(Box.createRigidArea(new Dimension(0, 30)));

            String studentUsername = getParentStudentMapping(username);
            if (studentUsername != null) {
                ArrayList<NightOutRequest> requests = getNightOutRequests(studentUsername);
                if (requests != null && !requests.isEmpty()) {
                    for (NightOutRequest req : requests) {
                        JPanel reqPanel = new JPanel(new BorderLayout());
                        reqPanel.setBackground(new Color(248, 250, 252));
                        reqPanel.setBorder(BorderFactory.createCompoundBorder(
                                BorderFactory.createLineBorder(new Color(189, 195, 199)),
                                BorderFactory.createEmptyBorder(15, 15, 15, 15)));
                        reqPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));

                        String statusColor = req.status.equals("Pending") ? "#f39c12"
                                : req.status.equals("Accepted") ? "#27ae60" : "#c0392b";
                        JLabel lbl = new JLabel("<html><b style='color:#34495E;'>From:</b> " + req.fromDate +
                                " | <b>To:</b> " + req.toDate +
                                " | <b>Status:</b> <span style='color:" + statusColor + "; font-weight:bold;'>"
                                + req.status
                                + "</span><br><br>" +
                                "<span style='color:#7f8c8d;'>" + req.reason + "</span></html>");
                        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                        reqPanel.add(lbl, BorderLayout.CENTER);
                        parentContentPanel.add(reqPanel);
                        parentContentPanel.add(Box.createRigidArea(new Dimension(0, 15)));
                    }
                } else {
                    parentContentPanel.add(new JLabel("No night out requests found"));
                }
            } else {
                parentContentPanel.add(new JLabel("Student mapping not found"));
            }

            JScrollPane scroll = new JScrollPane(parentContentPanel);
            scroll.setBorder(null);
            rightPanel.add(scroll, BorderLayout.CENTER);
        }
        rightPanel.revalidate();
        rightPanel.repaint();
    }
}