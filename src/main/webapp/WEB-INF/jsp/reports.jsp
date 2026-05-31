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
    </style>
</head>
<body class="bg-dark text-white">

<!-- Navbar -->
<nav class="navbar navbar-expand-lg navbar-dark bg-secondary border-bottom border-secondary mb-4">
    <div class="container-fluid">
        <a class="navbar-brand fw-bold text-primary" href="${pageContext.request.contextPath}/dashboard">LogSandbox</a>
        <div class="collapse navbar-collapse">
            <ul class="navbar-nav me-auto mb-2 mb-lg-0">
                <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/dashboard">Dashboard</a></li>
                <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/upload">Upload</a></li>
                <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/search">Recherche</a></li>
                <li class="nav-item"><a class="nav-link active" href="${pageContext.request.contextPath}/reports">Rapports</a></li>
                <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/admin">Admin</a></li>
            </ul>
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
                        <input type="text" class="form-control bg-dark border-secondary text-white" id="reportName" name="reportName" required>
                    </div>
                    <div class="mb-3">
                        <label for="frequency" class="form-label text-muted">Périodicité</label>
                        <select class="form-select bg-dark border-secondary text-white" id="frequency" name="frequency">
                            <option value="daily">Quotidien (chaque nuit à 00:00)</option>
                            <option value="weekly">Hebdomadaire (chaque dimanche)</option>
                            <option value="monthly">Mensuel</option>
                        </select>
                    </div>
                    <div class="mb-3">
                        <label for="filtersJson" class="form-label text-muted">Filtres appliqués (JSON)</label>
                        <textarea class="form-control bg-dark border-secondary text-white" id="filtersJson" name="filtersJson" rows="2">{}</textarea>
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
                    <table class="table table-dark table-hover table-striped">
                        <thead>
                            <tr>
                                <th>Rapport</th>
                                <th>Lien de partage</th>
                                <th>Actions</th>
                            </tr>
                        </thead>
                        <tbody>
                            <tr>
                                <td colspan="3" class="text-center text-muted">Aucun lien de partage créé.</td>
                            </tr>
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
