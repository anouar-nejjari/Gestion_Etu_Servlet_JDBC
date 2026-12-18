package servlets;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import models.Etudiant;

@WebServlet("/etudiants")
public class EtudiantServlet extends HttpServlet {

    private static final String URL  = "jdbc:mysql://localhost:3306/gestion_etudiants?useSSL=false&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASS = "";   // à adapter

    @Override
    public void init() throws ServletException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new ServletException("Driver MySQL introuvable dans WEB-INF/lib", e);
        }
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }

    // Protège contre l'injection HTML (XSS)
    private String esc(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        String action = request.getParameter("action");

        try (Connection cn = getConnection()) {

            // ----- Suppression -----
            if ("delete".equals(action)) {
                int id = Integer.parseInt(request.getParameter("id"));
                try (PreparedStatement ps = cn.prepareStatement("DELETE FROM etudiant WHERE id = ?")) {
                    ps.setInt(1, id);
                    ps.executeUpdate();
                }
                response.sendRedirect("etudiants");
                return;
            }

            // ----- Étudiant à modifier -----
            Etudiant modif = null;
            if ("edit".equals(action)) {
                int id = Integer.parseInt(request.getParameter("id"));
                try (PreparedStatement ps = cn.prepareStatement("SELECT * FROM etudiant WHERE id = ?")) {
                    ps.setInt(1, id);
                    ResultSet rs = ps.executeQuery();
                    if (rs.next()) {
                        modif = new Etudiant(rs.getInt("id"), rs.getString("nom"),
                                rs.getString("prenom"), rs.getString("email"));
                    }
                }
            }

            // ----- Affichage HTML -----
            response.setContentType("text/html;charset=UTF-8");
            PrintWriter out = response.getWriter();

            out.println("<!DOCTYPE html>");
            out.println("<html><head><meta charset='UTF-8'><title>Gestion des étudiants</title>");
            out.println("<style>");
            out.println("body{font-family:Arial,sans-serif;margin:30px}");
            out.println("table{border-collapse:collapse;width:100%;margin-top:20px}");
            out.println("th,td{border:1px solid #ccc;padding:8px;text-align:left}");
            out.println("th{background:#f0f0f0}");
            out.println("input{padding:6px;margin-right:6px}");
            out.println("button{padding:6px 12px}");
            out.println("</style></head><body>");

            out.println("<h1>Gestion des étudiants</h1>");
            out.println("<h3>" + (modif == null ? "Ajouter un étudiant" : "Modifier l'étudiant") + "</h3>");

            out.println("<form action='etudiants' method='post'>");
            out.println("<input type='hidden' name='id' value='" + (modif != null ? modif.getId() : "") + "'>");
            out.println("<input type='text' name='nom' placeholder='Nom' required value='"
                    + (modif != null ? esc(modif.getNom()) : "") + "'>");
            out.println("<input type='text' name='prenom' placeholder='Prénom' required value='"
                    + (modif != null ? esc(modif.getPrenom()) : "") + "'>");
            out.println("<input type='email' name='email' placeholder='Email' value='"
                    + (modif != null ? esc(modif.getEmail()) : "") + "'>");
            out.println("<button type='submit'>" + (modif == null ? "Ajouter" : "Enregistrer") + "</button>");
            if (modif != null) {
                out.println(" <a href='etudiants'>Annuler</a>");
            }
            out.println("</form>");

            out.println("<table>");
            out.println("<tr><th>ID</th><th>Nom</th><th>Prénom</th><th>Email</th><th>Actions</th></tr>");

            try (Statement st = cn.createStatement();
                 ResultSet rs = st.executeQuery("SELECT * FROM etudiant ORDER BY id")) {
                while (rs.next()) {
                    int id = rs.getInt("id");
                    out.println("<tr>");
                    out.println("<td>" + id + "</td>");
                    out.println("<td>" + esc(rs.getString("nom")) + "</td>");
                    out.println("<td>" + esc(rs.getString("prenom")) + "</td>");
                    out.println("<td>" + esc(rs.getString("email")) + "</td>");
                    out.println("<td><a href='etudiants?action=edit&id=" + id + "'>Modifier</a> | "
                            + "<a href='etudiants?action=delete&id=" + id
                            + "' onclick=\"return confirm('Supprimer cet étudiant ?');\">Supprimer</a></td>");
                    out.println("</tr>");
                }
            }

            out.println("</table>");
            out.println("</body></html>");

        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String id     = request.getParameter("id");
        String nom    = request.getParameter("nom");
        String prenom = request.getParameter("prenom");
        String email  = request.getParameter("email");

        try (Connection cn = getConnection()) {

            if (id == null || id.isEmpty()) {
                String sql = "INSERT INTO etudiant (nom, prenom, email) VALUES (?, ?, ?)";
                try (PreparedStatement ps = cn.prepareStatement(sql)) {
                    ps.setString(1, nom);
                    ps.setString(2, prenom);
                    ps.setString(3, email);
                    ps.executeUpdate();
                }
            } else {
                String sql = "UPDATE etudiant SET nom = ?, prenom = ?, email = ? WHERE id = ?";
                try (PreparedStatement ps = cn.prepareStatement(sql)) {
                    ps.setString(1, nom);
                    ps.setString(2, prenom);
                    ps.setString(3, email);
                    ps.setInt(4, Integer.parseInt(id));
                    ps.executeUpdate();
                }
            }

        } catch (SQLException e) {
            throw new ServletException(e);
        }

        response.sendRedirect("etudiants");
    }
}
