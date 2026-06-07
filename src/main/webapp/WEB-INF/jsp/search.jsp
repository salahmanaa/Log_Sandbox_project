<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>LogSandbox - Recherche</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/bootstrap.min.css">
    <link href="https://fonts.googleapis.com/css2?family=Outfit:wght@300;400;600;700&display=swap" rel="stylesheet">
    <style>
        body { font-family: 'Outfit', sans-serif; }
        .table-custom td { color: var(--text-main) !important; }
    </style>
</head>
<body>

<!-- Navbar -->
<nav class="navbar navbar-expand-lg navbar-dark navbar-custom mb-4">
    <div class="container-fluid">
        <a class="navbar-brand fw-bold" href="${pageContext.request.contextPath}/dashboard">LogSandbox</a>
        <div class="collapse navbar-collapse">
            <ul class="navbar-nav me-auto mb-2 mb-lg-0">
                <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/dashboard">Dashboard</a></li>
                <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/upload">Upload</a></li>
                <li class="nav-item"><a class="nav-link active" href="${pageContext.request.contextPath}/search">Recherche</a></li>
                <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/reports">Rapports</a></li>
                <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/admin">Admin</a></li>
            </ul>
            <div class="d-flex align-items-center">
                <span class="me-3 text-muted">Session active</span>
                <a href="${pageContext.request.contextPath}/logout" class="btn btn-outline-danger btn-sm glow-btn">Déconnexion</a>
            </div>
        </div>
    </div>
</nav>

<div class="container-fluid px-4">
    <h2 class="mb-4">Recherche & Analyse de Logs</h2>
    
    <div class="row g-4">
        <!-- Sidebar Filters -->
        <div class="col-md-3">
            <div class="glass-card p-4">
                <h5>Filtres de recherche</h5>
                <form action="${pageContext.request.contextPath}/search" method="GET" class="mt-3">
                    <div class="mb-3">
                        <label for="keyword" class="form-label text-muted">Mot-clé</label>
                        <input type="text" class="form-control" id="keyword" name="keyword" value="${param.keyword}">
                    </div>
                    <div class="mb-3">
                        <label for="level" class="form-label text-muted">Niveau de Log</label>
                        <select class="form-select" id="level" name="level">
                            <option value="">Tous</option>
                            <option value="INFO" ${param.level == 'INFO' ? 'selected' : ''}>INFO</option>
                            <option value="WARN" ${param.level == 'WARN' ? 'selected' : ''}>WARN</option>
                            <option value="ERROR" ${param.level == 'ERROR' ? 'selected' : ''}>ERROR</option>
                            <option value="FATAL" ${param.level == 'FATAL' ? 'selected' : ''}>FATAL</option>
                        </select>
                    </div>
                    <div class="mb-3">
                        <label for="startDate" class="form-label text-muted">Date début</label>
                        <input type="datetime-local" class="form-control" id="startDate" name="startDate" value="${param.startDate}">
                    </div>
                    <div class="mb-3">
                        <label for="endDate" class="form-label text-muted">Date fin</label>
                        <input type="datetime-local" class="form-control" id="endDate" name="endDate" value="${param.endDate}">
                    </div>
                    <button type="submit" class="btn btn-primary w-100 glow-btn mt-3">Rechercher</button>
                </form>
            </div>
        </div>

        <!-- Main Search Results -->
        <div class="col-md-9">
            <div class="glass-card p-4">
                <div class="d-flex justify-content-between align-items-center mb-3">
                    <h5>Résultats de la recherche (25 lignes par page)</h5>
                    <div>
                        <button class="btn btn-sm btn-outline-info me-2">Sauvegarder Filtres</button>
                        <a href="${pageContext.request.contextPath}/reports?action=export&format=csv" class="btn btn-sm btn-outline-success">Exporter en CSV</a>
                    </div>
                </div>

                <div class="table-responsive">
                    <table class="table table-custom table-hover">
                        <thead>
                            <tr>
                                <th>Timestamp</th>
                                <th>Niveau</th>
                                <th>Source</th>
                                <th>Message</th>
                            </tr>
                        </thead>
                        <tbody>
                            <% 
                            java.util.List<model.LogEntry> entries = 
                                (java.util.List<model.LogEntry>) request.getAttribute("entries");
                            if (entries == null || entries.isEmpty()) {
                            %>
                            <tr>
                                <td colspan="4" class="text-center text-muted py-4">
                                    Aucun résultat correspondant aux critères de recherche.
                                </td>
                            </tr>
                            <% } else {
                                for (model.LogEntry entry : entries) {
                                    String badgeClass = "bg-info";
                                    if ("WARN".equalsIgnoreCase(entry.getLevel())) {
                                        badgeClass = "bg-warning";
                                    } else if ("ERROR".equalsIgnoreCase(entry.getLevel())) {
                                        badgeClass = "bg-danger";
                                    } else if ("FATAL".equalsIgnoreCase(entry.getLevel())) {
                                        badgeClass = "bg-danger animate-pulse";
                                    }
                            %>
                            <tr>
                                <td><%= entry.getTimestamp() %></td>
                                <td><span class="badge <%= badgeClass %>"><%= entry.getLevel() %></span></td>
                                <td><code><%= entry.getSourceHost() %></code></td>
                                <td><%= entry.getMessage() %></td>
                            </tr>
                            <% } } %>
                        </tbody>
                    </table>
                </div>

                <%
                int currentPage = request.getAttribute("currentPage") != null ? (int) request.getAttribute("currentPage") : 1;
                int totalPages = request.getAttribute("totalPages") != null ? (int) request.getAttribute("totalPages") : 1;
                int totalCount = request.getAttribute("totalCount") != null ? (int) request.getAttribute("totalCount") : 0;
                
                String kw = request.getParameter("keyword") != null ? request.getParameter("keyword") : "";
                String lvl = request.getParameter("level") != null ? request.getParameter("level") : "";
                String sd = request.getParameter("startDate") != null ? request.getParameter("startDate") : "";
                String ed = request.getParameter("endDate") != null ? request.getParameter("endDate") : "";
                
                String baseQuery = String.format("keyword=%s&level=%s&startDate=%s&endDate=%s", 
                    java.net.URLEncoder.encode(kw, "UTF-8"),
                    java.net.URLEncoder.encode(lvl, "UTF-8"),
                    java.net.URLEncoder.encode(sd, "UTF-8"),
                    java.net.URLEncoder.encode(ed, "UTF-8")
                );
                %>
                <!-- Pagination -->
                <div class="d-flex justify-content-between align-items-center mt-4">
                    <span class="text-muted">Total : <%= totalCount %> résultats</span>
                    <nav>
                        <ul class="pagination mb-0">
                            <li class="page-item <%= currentPage <= 1 ? "disabled" : "" %>">
                                <a class="page-link bg-secondary text-white border-dark" href="?page=<%= currentPage - 1 %>&<%= baseQuery %>">Précédent</a>
                            </li>
                            <li class="page-item active">
                                <a class="page-link bg-primary text-white border-dark" href="#"><%= currentPage %> / <%= totalPages %></a>
                            </li>
                            <li class="page-item <%= currentPage >= totalPages ? "disabled" : "" %>">
                                <a class="page-link bg-secondary text-white border-dark" href="?page=<%= currentPage + 1 %>&<%= baseQuery %>">Suivant</a>
                            </li>
                        </ul>
                    </nav>
                </div>
            </div>
        </div>
    </div>
</div>

<script src="${pageContext.request.contextPath}/js/custom.js"></script>
</body>
</html>
