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
                <li class="nav-item"><a class="nav-link active" href="${pageContext.request.contextPath}/search">Recherche</a></li>
                <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/reports">Rapports</a></li>
                <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/admin">Admin</a></li>
            </ul>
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
                        <input type="text" class="form-control bg-dark border-secondary text-white" id="keyword" name="keyword" value="${param.keyword}">
                    </div>
                    <div class="mb-3">
                        <label for="level" class="form-label text-muted">Niveau de Log</label>
                        <select class="form-select bg-dark border-secondary text-white" id="level" name="level">
                            <option value="">Tous</option>
                            <option value="INFO" ${param.level == 'INFO' ? 'selected' : ''}>INFO</option>
                            <option value="WARN" ${param.level == 'WARN' ? 'selected' : ''}>WARN</option>
                            <option value="ERROR" ${param.level == 'ERROR' ? 'selected' : ''}>ERROR</option>
                            <option value="FATAL" ${param.level == 'FATAL' ? 'selected' : ''}>FATAL</option>
                        </select>
                    </div>
                    <div class="mb-3">
                        <label for="startDate" class="form-label text-muted">Date début</label>
                        <input type="datetime-local" class="form-control bg-dark border-secondary text-white" id="startDate" name="startDate" value="${param.startDate}">
                    </div>
                    <div class="mb-3">
                        <label for="endDate" class="form-label text-muted">Date fin</label>
                        <input type="datetime-local" class="form-control bg-dark border-secondary text-white" id="endDate" name="endDate" value="${param.endDate}">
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
                    <table class="table table-dark table-hover table-striped">
                        <thead>
                            <tr>
                                <th>Timestamp</th>
                                <th>Niveau</th>
                                <th>Source</th>
                                <th>Message</th>
                            </tr>
                        </thead>
                        <tbody>
                            <tr>
                                <td colspan="4" class="text-center text-muted py-4">
                                    Aucun résultat correspondant aux critères de recherche.
                                </td>
                            </tr>
                        </tbody>
                    </table>
                </div>

                <!-- Pagination stub -->
                <nav class="mt-4">
                    <ul class="pagination justify-content-center">
                        <li class="page-item disabled"><a class="page-link bg-secondary text-white border-dark" href="#">Précédent</a></li>
                        <li class="page-item active"><a class="page-link bg-primary text-white border-dark" href="#">1</a></li>
                        <li class="page-item disabled"><a class="page-link bg-secondary text-white border-dark" href="#">Suivant</a></li>
                    </ul>
                </nav>
            </div>
        </div>
    </div>
</div>

<script src="${pageContext.request.contextPath}/js/custom.js"></script>
</body>
</html>
