
package com.zinhle.studentregistration;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet(urlPatterns = {"/register", "/students"})
public class StudentRegistrationServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");

        String action = request.getParameter("action");

        if ("edit".equals(action)) {
            showEditForm(request, response);
            return;
        }

        String search = request.getParameter("search");

        if (search == null) {
            search = "";
        }

        try (PrintWriter out = response.getWriter();
             Connection conn = DatabaseConnection.getConnection()) {

            int totalStudents = 0;
            int totalCourses = 0;

            // Total students
            String countSQL = "SELECT COUNT(*) FROM Students";

            try (PreparedStatement ps = conn.prepareStatement(countSQL);
                 ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    totalStudents = rs.getInt(1);
                }
            }

            // Different courses
            String courseSQL = "SELECT COUNT(DISTINCT Course) FROM Students "
                    + "WHERE Course IS NOT NULL AND TRIM(Course) <> ''";

            try (PreparedStatement ps = conn.prepareStatement(courseSQL);
                 ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    totalCourses = rs.getInt(1);
                }
            }

            printHeader(out, "Student Dashboard");

            out.println("<div class='dashboard-header'>");
            out.println("<div>");
            out.println("<p class='eyebrow'>STUDENT MANAGEMENT SYSTEM</p>");
            out.println("<h1>Dashboard</h1>");
            out.println("<p class='subtitle'>Manage registrations and monitor student activity.</p>");
            out.println("</div>");
            out.println("<a class='primary-button' href='index.html'>+ Register Student</a>");
            out.println("</div>");

            // Dashboard statistics
            out.println("<div class='stats-grid'>");

            out.println("<div class='stat-card'>");
            out.println("<div class='stat-icon blue'>👥</div>");
            out.println("<div class='stat-label'>Total Students</div>");
            out.println("<div class='stat-number'>" + totalStudents + "</div>");
            out.println("<div class='stat-note'>Registered students</div>");
            out.println("</div>");

            out.println("<div class='stat-card'>");
            out.println("<div class='stat-icon teal'>📚</div>");
            out.println("<div class='stat-label'>Different Courses</div>");
            out.println("<div class='stat-number'>" + totalCourses + "</div>");
            out.println("<div class='stat-note'>Courses represented</div>");
            out.println("</div>");

            out.println("</div>");

            // Recent registrations
            out.println("<section class='panel'>");
            out.println("<div class='section-heading'>");
            out.println("<div>");
            out.println("<h2>Recent Registrations</h2>");
            out.println("<p>Latest five student registrations</p>");
            out.println("</div>");
            out.println("</div>");

            String recentSQL = "SELECT StudentID, FirstName, Surname, Email, "
                    + "Course, RegistrationDate FROM Students "
                    + "ORDER BY StudentID DESC LIMIT 5";

            try (PreparedStatement ps = conn.prepareStatement(recentSQL);
                 ResultSet rs = ps.executeQuery()) {

                out.println("<div class='table-wrap'><table>");
                out.println("<thead><tr>");
                out.println("<th>Student</th>");
                out.println("<th>Email</th>");
                out.println("<th>Course</th>");
                out.println("<th>Registration Date</th>");
                out.println("</tr></thead><tbody>");

                boolean hasRecent = false;

                while (rs.next()) {

                    hasRecent = true;

                    out.println("<tr>");

                    out.println("<td><strong>"
                            + escape(rs.getString("FirstName")) + " "
                            + escape(rs.getString("Surname")) + "</strong></td>");

                    out.println("<td>" + escape(rs.getString("Email")) + "</td>");
                    out.println("<td>" + escape(rs.getString("Course")) + "</td>");
                    out.println("<td>" + escape(rs.getString("RegistrationDate")) + "</td>");

                    out.println("</tr>");
                }

                if (!hasRecent) {
                    out.println("<tr><td colspan='4' class='empty'>"
                            + "No registrations yet. New students will appear here."
                            + "</td></tr>");
                }

                out.println("</tbody></table></div>");
            }

            out.println("</section>");

            // Student management
            out.println("<section class='panel'>");

            out.println("<div class='section-heading'>");
            out.println("<div>");
            out.println("<h2>Student Management</h2>");
            out.println("<p>Search, edit and manage student records</p>");
            out.println("</div>");
            out.println("</div>");

            // Search form
            out.println("<form class='search-form' method='GET' action='students'>");

            out.println("<input type='text' name='search' "
                    + "placeholder='Search by name or email...' "
                    + "value='" + escape(search) + "'>");

            out.println("<button type='submit'>Search</button>");
            out.println("<a class='clear-button' href='students'>Clear</a>");

            out.println("</form>");

            String studentSQL = "SELECT StudentID, FirstName, Surname, Email, "
                    + "Phone, Course, RegistrationDate FROM Students "
                    + "WHERE FirstName LIKE ? OR Surname LIKE ? OR Email LIKE ? "
                    + "ORDER BY StudentID DESC";

            try (PreparedStatement ps = conn.prepareStatement(studentSQL)) {

                String keyword = "%" + search + "%";

                ps.setString(1, keyword);
                ps.setString(2, keyword);
                ps.setString(3, keyword);

                try (ResultSet rs = ps.executeQuery()) {

                    out.println("<div class='table-wrap'><table>");

                    out.println("<thead><tr>");
                    out.println("<th>ID</th>");
                    out.println("<th>First Name</th>");
                    out.println("<th>Surname</th>");
                    out.println("<th>Email</th>");
                    out.println("<th>Phone</th>");
                    out.println("<th>Course</th>");
                    out.println("<th>Registered</th>");
                    out.println("<th>Actions</th>");
                    out.println("</tr></thead><tbody>");

                    boolean hasStudents = false;

                    while (rs.next()) {

                        hasStudents = true;

                        int id = rs.getInt("StudentID");

                        out.println("<tr>");

                        out.println("<td>" + id + "</td>");
                        out.println("<td>" + escape(rs.getString("FirstName")) + "</td>");
                        out.println("<td>" + escape(rs.getString("Surname")) + "</td>");
                        out.println("<td>" + escape(rs.getString("Email")) + "</td>");
                        out.println("<td>" + escape(rs.getString("Phone")) + "</td>");
                        out.println("<td>" + escape(rs.getString("Course")) + "</td>");
                        out.println("<td>" + escape(rs.getString("RegistrationDate")) + "</td>");

                        out.println("<td class='actions'>");

                        out.println("<a class='edit-button' href='students?action=edit&id="
                                + id + "'>Edit</a>");

                        out.println("<form method='POST' action='students' "
                                + "onsubmit=\"return confirm('Are you sure you want to delete this student?');\">");

                        out.println("<input type='hidden' name='action' value='delete'>");
                        out.println("<input type='hidden' name='studentId' value='" + id + "'>");

                        out.println("<button class='delete-button' type='submit'>Delete</button>");

                        out.println("</form>");
                        out.println("</td>");
                        out.println("</tr>");
                    }

                    if (!hasStudents) {

                        out.println("<tr><td colspan='8' class='empty'>"
                                + (search.isEmpty()
                                ? "No student records found."
                                : "No students matched your search.")
                                + "</td></tr>");
                    }

                    out.println("</tbody></table></div>");
                }
            }

            out.println("</section>");

            printFooter(out);

        } catch (Exception e) {

            response.getWriter().println(
                    "Dashboard error: " + escape(e.getMessage()));
        }
    }

    // Edit student form
    private void showEditForm(HttpServletRequest request,
                              HttpServletResponse response)
            throws IOException {

        response.setContentType("text/html;charset=UTF-8");

        String idValue = request.getParameter("id");

        try {

            int id = Integer.parseInt(idValue);

            try (PrintWriter out = response.getWriter();
                 Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(
                         "SELECT * FROM Students WHERE StudentID = ?")) {

                ps.setInt(1, id);

                try (ResultSet rs = ps.executeQuery()) {

                    if (!rs.next()) {
                        response.sendRedirect("students");
                        return;
                    }

                    printHeader(out, "Edit Student");

                    out.println("<div class='form-panel'>");
                    out.println("<h1>Edit Student</h1>");
                    out.println("<p class='subtitle'>Update the student's information below.</p>");

                    out.println("<form method='POST' action='students'>");

                    out.println("<input type='hidden' name='action' value='update'>");
                    out.println("<input type='hidden' name='studentId' value='" + id + "'>");

                    printField(out, "First Name", "firstName",
                            rs.getString("FirstName"));

                    printField(out, "Surname", "surname",
                            rs.getString("Surname"));

                    printField(out, "Email Address", "email",
                            rs.getString("Email"));

                    printField(out, "Phone Number", "phone",
                            rs.getString("Phone"));

                    printField(out, "Course", "course",
                            rs.getString("Course"));

                    out.println("<div class='form-actions'>");

                    out.println("<button class='primary-button' type='submit'>Save Changes</button>");

                    out.println("<a class='clear-button' href='students'>Cancel</a>");

                    out.println("</div></form></div>");

                    printFooter(out);
                }
            }

        } catch (NumberFormatException e) {

            response.sendRedirect("students");

        } catch (Exception e) {

            response.getWriter().println("Unable to open student record.");
        }
    }

    // Register, update and delete
    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String action = request.getParameter("action");

        try (Connection conn = DatabaseConnection.getConnection()) {

            // Delete student
            if ("delete".equals(action)) {

                int id = Integer.parseInt(request.getParameter("studentId"));

                try (PreparedStatement ps = conn.prepareStatement(
                        "DELETE FROM Students WHERE StudentID = ?")) {

                    ps.setInt(1, id);
                    ps.executeUpdate();
                }

                response.sendRedirect("students");
                return;
            }

            // Update student
            if ("update".equals(action)) {

                int id = Integer.parseInt(request.getParameter("studentId"));

                String sql = "UPDATE Students SET FirstName = ?, "
                        + "Surname = ?, Email = ?, Phone = ?, Course = ? "
                        + "WHERE StudentID = ?";

                try (PreparedStatement ps = conn.prepareStatement(sql)) {

                    ps.setString(1, request.getParameter("firstName"));
                    ps.setString(2, request.getParameter("surname"));
                    ps.setString(3, request.getParameter("email"));
                    ps.setString(4, request.getParameter("phone"));
                    ps.setString(5, request.getParameter("course"));
                    ps.setInt(6, id);

                    ps.executeUpdate();
                }

                response.sendRedirect("students");
                return;
            }

            // Register new student
            String sql = "INSERT INTO Students "
                    + "(FirstName, Surname, Email, Phone, Course) "
                    + "VALUES (?, ?, ?, ?, ?)";

            try (PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setString(1, request.getParameter("firstName"));
                ps.setString(2, request.getParameter("surname"));
                ps.setString(3, request.getParameter("email"));
                ps.setString(4, request.getParameter("phone"));
                ps.setString(5, request.getParameter("course"));

                ps.executeUpdate();
            }

            response.sendRedirect("students");

        } catch (Exception e) {

            response.setContentType("text/html;charset=UTF-8");

            response.getWriter().println(
                    "<h2>Something went wrong</h2><p>"
                    + escape(e.getMessage())
                    + "</p><a href='index.html'>Go back</a>");
        }
    }

    // Reusable form fields
    private void printField(PrintWriter out,
                            String label,
                            String name,
                            String value) {

        out.println("<label>" + label + "</label>");

        out.println("<input type='text' name='" + name
                + "' value='" + escape(value) + "' required>");
    }

    // HTML escaping
    private String escape(String value) {

        if (value == null) {
            return "";
        }

        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    // Page header and styling
    private void printHeader(PrintWriter out, String pageTitle) {

        out.println("<!DOCTYPE html><html lang='en'><head>");

        out.println("<meta charset='UTF-8'>");
        out.println("<meta name='viewport' content='width=device-width, initial-scale=1.0'>");
        out.println("<title>" + pageTitle + "</title>");

        out.println("<style>");

        out.println("*{box-sizing:border-box}");

        out.println("body{margin:0;background:#f3f6fb;color:#1d2939;"
                + "font-family:Arial,Helvetica,sans-serif}");

        out.println(".topbar{background:#142b4a;color:white;padding:20px 5%;"
                + "display:flex;justify-content:space-between;align-items:center}");

        out.println(".brand{font-size:19px;font-weight:bold;letter-spacing:.3px}");

        out.println(".brand span{color:#35d0c0}");

        out.println(".topbar small{color:#c6d4e5}");

        out.println(".container{width:92%;max-width:1400px;margin:35px auto}");

        out.println(".dashboard-header{display:flex;justify-content:space-between;"
                + "align-items:center;gap:20px;margin-bottom:28px}");

        out.println("h1{font-size:30px;margin:5px 0;color:#142b4a}");

        out.println(".eyebrow{font-size:11px;font-weight:bold;letter-spacing:2px;"
                + "color:#159e9b;margin:0}");

        out.println(".subtitle{color:#718096;margin:8px 0}");

        out.println(".primary-button{background:#12a89f;color:white;border:0;"
                + "padding:12px 19px;border-radius:8px;text-decoration:none;"
                + "font-weight:bold;display:inline-block;cursor:pointer}");

        out.println(".primary-button:hover{background:#0b8d86}");

        out.println(".stats-grid{display:grid;grid-template-columns:repeat(2,minmax(0,1fr));"
                + "gap:20px;margin-bottom:25px}");

        out.println(".stat-card,.panel,.form-panel{background:white;border-radius:13px;"
                + "padding:24px;box-shadow:0 4px 18px rgba(20,43,74,.06)}");

        out.println(".stat-icon{width:43px;height:43px;border-radius:11px;"
                + "display:flex;align-items:center;justify-content:center;font-size:21px}");

        out.println(".blue{background:#e8efff}.teal{background:#e1f8f5}");

        out.println(".stat-label{color:#718096;font-size:14px;margin-top:15px}");

        out.println(".stat-number{font-size:34px;font-weight:bold;"
                + "color:#142b4a;margin:5px 0}");

        out.println(".stat-note{font-size:12px;color:#98a2b3}");

        out.println(".panel{margin-bottom:25px}");

        out.println(".section-heading{display:flex;justify-content:space-between;"
                + "align-items:center;margin-bottom:20px}");

        out.println("h2{font-size:20px;color:#142b4a;margin:0 0 6px}");

        out.println(".section-heading p{color:#8492a6;font-size:13px;margin:0}");

        out.println(".table-wrap{width:100%;overflow-x:auto}");

        out.println("table{width:100%;border-collapse:collapse;min-width:700px}");

        out.println("th{background:#f0f5fa;color:#53657d;text-align:left;"
                + "font-size:12px;text-transform:uppercase;letter-spacing:.5px}");

        out.println("th,td{padding:14px 12px;border-bottom:1px solid #edf0f5;"
                + "font-size:13px;white-space:nowrap}");

        out.println("td{color:#475467}");

        out.println("tbody tr:nth-child(even){background:#fafcff}");

        out.println("tbody tr:hover{background:#f1fbfa}");

        out.println(".empty{text-align:center;color:#8492a6;padding:25px}");

        out.println(".search-form{display:flex;gap:10px;margin-bottom:20px;flex-wrap:wrap}");

        out.println(".search-form input{flex:1;min-width:200px}");

        out.println("input{width:100%;padding:12px;border:1px solid #d9e1eb;"
                + "border-radius:7px;font-size:14px;margin:7px 0 17px}");

        out.println(".search-form input{margin:0}");

        out.println(".search-form button,.edit-button,.delete-button{border:0;"
                + "border-radius:6px;padding:10px 13px;font-weight:bold;cursor:pointer}");

        out.println(".search-form button{background:#142b4a;color:white}");

        out.println(".clear-button{color:#53657d;text-decoration:none;"
                + "padding:10px 12px;display:inline-block}");

        out.println(".actions{display:flex;align-items:center;gap:7px}");

        out.println(".actions form{margin:0}");

        out.println(".edit-button{background:#e6f0ff;color:#2457a6;"
                + "text-decoration:none;display:inline-block;font-size:12px}");

        out.println(".delete-button{background:#fff0f0;color:#c03939;font-size:12px}");

        out.println(".form-panel{max-width:650px;margin:40px auto}");

        out.println(".form-panel label{display:block;font-size:13px;"
                + "font-weight:bold;color:#344054}");

        out.println(".form-actions{display:flex;gap:12px;align-items:center}");

        out.println(".footer{text-align:center;color:#98a2b3;font-size:12px;padding:20px}");

        out.println("@media(max-width:650px){"
                + ".container{width:94%;margin:22px auto}"
                + ".dashboard-header{align-items:flex-start;flex-direction:column}"
                + ".stats-grid{grid-template-columns:1fr}"
                + ".topbar{padding:17px 5%}"
                + ".stat-card,.panel{padding:18px}"
                + ".form-actions{flex-wrap:wrap}"
                + "}");

        out.println("</style></head><body>");

        out.println("<div class='topbar'>");
        out.println("<div class='brand'>STUDENT<span>HUB</span></div>");
        out.println("<small>Student Administration</small>");
        out.println("</div>");

        out.println("<main class='container'>");
    }

    // Page footer
    private void printFooter(PrintWriter out) {

        out.println("</main>");

        out.println("<div class='footer'>"
                + "StudentHub Student Management System"
                + "</div>");

        out.println("</body></html>");
    }
}
