<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>LogSandbox - Rapport Partagé</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/bootstrap.min.css">
    <link href="https://fonts.googleapis.com/css2?family=Outfit:wght@300;400;600;700&display=swap" rel="stylesheet">
    <style>
        body { font-family: 'Outfit', sans-serif; }
        .table-custom td { color: var(--text-main) !important; }
        .shared-header {
            background: linear-gradient(135deg, rgba(30, 41, 59, 0.8), rgba(15, 23, 42, 0.9));
            border-bottom: 1px solid var(--border-color);
            padding: 20px 0;
            margin-bottom: 30px;
        }
    </style>
</head>
<body>

<%
    model.Report report = (model.Report) request.getAttribute("report");
    java.util.List<model.LogEntry> entries = (java.util.List<model.LogEntry>) request.getAttribute("entries");
%>

<!-- Header -->
<header class="shared-header text-center">
    <div class="container">
        <h1 class="fw-bold text-white mb-1"><%= report != null ? report.getName() : "Rapport Partagé" %></h1>
        <p class="text-muted mb-0 small">
            Généré à partir de filtres d'analyse. Créé le : <%= report != null ? report.getCreatedAt() : "" %>
        </p>
    </div>
</header>

<div class="container-fluid px-5">
    <div class="row">
        <div class="col-12">
            <div class="glass-card p-4">
                <div class="d-flex justify-content-between align-items-center mb-3">
                    <h5 class="mb-0">Derniers logs correspondants (limité à 100)</h5>
                    <span class="badge bg-secondary">Total : <%= entries != null ? entries.size() : 0 %> entrées</span>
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
                            if (entries == null || entries.isEmpty()) {
                            %>
                            <tr>
                                <td colspan="4" class="text-center text-muted py-4">
                                    Aucun résultat correspondant aux critères de ce rapport.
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
            </div>
        </div>
    </div>
    
    <footer class="text-center my-5 text-muted small">
        <p>Propulsé par <strong>LogSandbox</strong> - Surveillance de logs système en temps réel.</p>
    </footer>
</div>

</body>
</html>
