<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>LogSandbox - Administration</title>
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
                <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/reports">Rapports</a></li>
                <li class="nav-item"><a class="nav-link active" href="${pageContext.request.contextPath}/admin">Admin</a></li>
            </ul>
            <div class="d-flex align-items-center">
                <span class="me-3 text-muted">Session active</span>
                <a href="${pageContext.request.contextPath}/logout" class="btn btn-outline-danger btn-sm glow-btn">Déconnexion</a>
            </div>
        </div>
    </div>
</nav>

<div class="container-fluid px-4">
    <h2 class="mb-4">Espace Administration</h2>

    <div class="row g-4">
        <!-- User CRUD Management -->
        <div class="col-md-4">
            <div class="glass-card p-4">
                <h5>Gestion des Utilisateurs</h5>
                <form action="${pageContext.request.contextPath}/admin" method="POST" class="mt-3">
                    <input type="hidden" name="action" value="createUser">
                    <div class="mb-3">
                        <label for="newUsername" class="form-label text-muted">Nom d'utilisateur</label>
                        <input type="text" class="form-control" id="newUsername" name="username" required>
                    </div>
                    <div class="mb-3">
                        <label for="newEmail" class="form-label text-muted">Email</label>
                        <input type="email" class="form-control" id="newEmail" name="email" required>
                    </div>
                    <div class="mb-3">
                        <label for="newRole" class="form-label text-muted">Rôle</label>
                        <select class="form-select" id="newRole" name="role">
                            <option value="VIEWER">Viewer</option>
                            <option value="ANALYST">Analyste</option>
                            <option value="ADMIN">Administrateur</option>
                        </select>
                    </div>
                    <button type="submit" class="btn btn-primary w-100 glow-btn">Créer l'utilisateur</button>
                </form>
            </div>
        </div>

        <!-- Log Sources Regex Management -->
        <div class="col-md-4">
            <div class="glass-card p-4">
                <h5>Parseurs de Logs & Regex</h5>
                <form action="${pageContext.request.contextPath}/admin" method="POST" class="mt-3">
                    <input type="hidden" name="action" value="createParser">
                    <div class="mb-3">
                        <label for="parserName" class="form-label text-muted">Nom du parseur</label>
                        <input type="text" class="form-control" id="parserName" name="parserName" placeholder="Ex: Apache Access" required>
                    </div>
                    <div class="mb-3">
                        <label for="regexPattern" class="form-label text-muted">Regex Pattern</label>
                        <textarea class="form-control" id="regexPattern" name="regexPattern" rows="4" placeholder="^(?<timestamp>\S+) \[(?<level>\S+)\] (?<message>.*)$" required></textarea>
                    </div>
                    <button type="submit" class="btn btn-info w-100 text-white">Ajouter la source</button>
                </form>
            </div>
        </div>

        <!-- Audit Log Display -->
        <div class="col-md-4">
            <div class="glass-card p-4">
                <h5>Logs d'activité plateforme</h5>
                <p class="text-muted small">Consultation de la table d'audit de sécurité <code>audit_log</code>.</p>
                <div class="table-responsive" style="max-height: 250px; overflow-y: auto;">
                    <table class="table table-custom table-hover table-sm">
                        <thead>
                            <tr>
                                <th>Date</th>
                                <th>User</th>
                                <th>Action</th>
                            </tr>
                        </thead>
                        <tbody>
                            <% 
                            java.util.List<java.util.Map<String, Object>> audits = 
                                (java.util.List<java.util.Map<String, Object>>) request.getAttribute("audits");
                            if (audits == null || audits.isEmpty()) {
                            %>
                            <tr>
                                <td colspan="3" class="text-center text-muted">Aucun log d'audit disponible.</td>
                            </tr>
                            <% } else { 
                                for (java.util.Map<String, Object> log : audits) {
                            %>
                            <tr>
                                <td><%= log.get("timestamp") %></td>
                                <td><code><%= log.get("username") %></code></td>
                                <td><span class="small text-muted"><%= log.get("action") %></span></td>
                            </tr>
                            <% } } %>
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
