<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>LogSandbox - Rapports</title>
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
                <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/search">Recherche</a></li>
                <li class="nav-item"><a class="nav-link active" href="${pageContext.request.contextPath}/reports">Rapports</a></li>
                <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/admin">Admin</a></li>
            </ul>
            <div class="d-flex align-items-center">
                <span class="me-3 text-muted">Session active</span>
                <a href="${pageContext.request.contextPath}/logout" class="btn btn-outline-danger btn-sm glow-btn">Déconnexion</a>
            </div>
        </div>
    </div>
</nav>

<div class="container">
    <h2 class="mb-4">Gestion des Rapports & Exports</h2>

    <div class="row g-4">
        <!-- Report scheduling -->
        <div class="col-md-6">
            <div class="glass-card p-4">
                <h5>Planifier un rapport périodique</h5>
                <p class="text-muted small">Planifie la génération automatique avec Quartz scheduler.</p>
                
                <form action="${pageContext.request.contextPath}/reports" method="POST" class="mt-3">
                    <input type="hidden" name="action" value="schedule">
                    <div class="mb-3">
                        <label for="reportName" class="form-label text-muted">Nom du rapport</label>
                        <input type="text" class="form-control" id="reportName" name="reportName" required>
                    </div>
                    <div class="mb-3">
                        <label for="frequency" class="form-label text-muted">Périodicité</label>
                        <select class="form-select" id="frequency" name="frequency">
                            <option value="daily">Quotidien (chaque nuit à 00:00)</option>
                            <option value="weekly">Hebdomadaire (chaque dimanche)</option>
                            <option value="monthly">Mensuel</option>
                        </select>
                    </div>
                    <div class="mb-3">
                        <label for="filtersJson" class="form-label text-muted">Filtres appliqués (JSON)</label>
                        <textarea class="form-control" id="filtersJson" name="filtersJson" rows="2">{}</textarea>
                    </div>
                    <button type="submit" class="btn btn-primary glow-btn w-100">Planifier le rapport</button>
                </form>
            </div>
        </div>

        <!-- Shared Links & Exports -->
        <div class="col-md-6">
            <div class="glass-card p-4">
                <h5>Rapports partagés (Lecture seule)</h5>
                <p class="text-muted small">Générez un lien unique sécurisé pour un accès externe.</p>
                
                <div class="table-responsive mt-3">
                    <table class="table table-custom table-hover">
                        <thead>
                            <tr>
                                <th>Rapport</th>
                                <th>Lien de partage</th>
                                <th>Actions</th>
                            </tr>
                        </thead>
                        <tbody>
                            <%
                            java.util.List<model.Report> reportsList = (java.util.List<model.Report>) request.getAttribute("reports");
                            if (reportsList == null || reportsList.isEmpty()) {
                            %>
                            <tr>
                                <td colspan="3" class="text-center text-muted">Aucun lien de partage créé.</td>
                            </tr>
                            <%
                            } else {
                                for (model.Report rep : reportsList) {
                                    String baseUrl = request.getScheme() + "://" + request.getServerName() + ":" + request.getServerPort() + request.getContextPath();
                                    String shareUrl = baseUrl + "/share?token=" + rep.getShareToken();
                            %>
                            <tr>
                                <td>
                                    <strong><%= rep.getName() %></strong><br>
                                    <small class="text-muted">Filtres : <code><%= rep.getFiltersJson() %></code></small>
                                </td>
                                <td>
                                    <a href="<%= shareUrl %>" target="_blank" class="text-info text-decoration-none"><%= shareUrl %></a>
                                </td>
                                <td>
                                    <form action="<%= request.getContextPath() %>/reports" method="POST" style="display:inline;">
                                        <input type="hidden" name="action" value="delete">
                                        <input type="hidden" name="id" value="<%= rep.getId() %>">
                                        <button type="submit" class="btn btn-outline-danger btn-sm">Supprimer</button>
                                    </form>
                                </td>
                            </tr>
                            <%
                                }
                            }
                            %>
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
    </div>
</div>

<script src="${pageContext.request.contextPath}/js/custom.js"></script>
</body>
</html>
