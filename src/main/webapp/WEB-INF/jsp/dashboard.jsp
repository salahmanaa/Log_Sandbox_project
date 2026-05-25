<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>LogSandbox - Tableau de bord</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/bootstrap.min.css">
    <link href="https://fonts.googleapis.com/css2?family=Outfit:wght@300;400;600;700&display=swap" rel="stylesheet">
    <style>
        body { font-family: 'Outfit', sans-serif; }
        .nav-link.active {
            color: #3b82f6 !important;
            border-bottom: 2px solid #3b82f6;
        }
    </style>
</head>
<body class="bg-dark text-white">

<!-- Navbar -->
<nav class="navbar navbar-expand-lg navbar-dark bg-secondary border-bottom border-secondary mb-4">
    <div class="container-fluid">
        <a class="navbar-brand fw-bold text-primary" href="${pageContext.request.contextPath}/dashboard">LogSandbox</a>
        <div class="collapse navbar-collapse">
            <ul class="navbar-nav me-auto mb-2 mb-lg-0">
                <li class="nav-item"><a class="nav-link active" href="${pageContext.request.contextPath}/dashboard">Dashboard</a></li>
                <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/upload">Upload</a></li>
                <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/search">Recherche</a></li>
                <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/reports">Rapports</a></li>
                <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/admin">Admin</a></li>
            </ul>
            <div class="d-flex align-items-center">
                <span class="me-3 text-muted">Analyste</span>
                <a href="${pageContext.request.contextPath}/logout" class="btn btn-outline-danger btn-sm">Déconnexion</a>
            </div>
        </div>
    </div>
</nav>

<div class="container">
    <div class="d-flex justify-content-between align-items-center mb-4">
        <h2>Tableau de bord d'analyse</h2>
        <span class="badge bg-danger animate-pulse">Alertes actives: 0</span>
    </div>

    <!-- Stats row -->
    <div class="row g-4 mb-4">
        <div class="col-md-3">
            <div class="glass-card p-4 text-center">
                <h6 class="text-muted">Total Logs Ingestis</h6>
                <h2 class="fw-bold">0</h2>
            </div>
        </div>
        <div class="col-md-3">
            <div class="glass-card p-4 text-center">
                <h6 class="text-muted text-danger">Total Erreurs</h6>
                <h2 class="fw-bold text-danger">0</h2>
            </div>
        </div>
        <div class="col-md-3">
            <div class="glass-card p-4 text-center">
                <h6 class="text-muted text-warning">Total Alertes</h6>
                <h2 class="fw-bold text-warning">0</h2>
            </div>
        </div>
        <div class="col-md-3">
            <div class="glass-card p-4 text-center">
                <h6 class="text-muted">Fichiers Log Traités</h6>
                <h2 class="fw-bold">0</h2>
            </div>
        </div>
    </div>

    <!-- Charts row -->
    <div class="row g-4 mb-4">
        <div class="col-md-6">
            <div class="glass-card p-4">
                <h5>Distribution des Niveaux de Log</h5>
                <canvas id="levelChart" height="200"></canvas>
            </div>
        </div>
        <div class="col-md-6">
            <div class="glass-card p-4">
                <h5>Nombre d'Erreurs par Jour</h5>
                <canvas id="errorTrendChart" height="200"></canvas>
            </div>
        </div>
    </div>

    <!-- Top 10 errors table -->
    <div class="glass-card p-4 mb-5">
        <h5>Top 10 des Erreurs les plus fréquentes</h5>
        <div class="table-responsive mt-3">
            <table class="table table-dark table-hover table-striped">
                <thead>
                    <tr>
                        <th>Erreur</th>
                        <th>Hôte</th>
                        <th>Fréquence</th>
                        <th>Dernière Occurence</th>
                    </tr>
                </thead>
                <tbody>
                    <tr>
                        <td colspan="4" class="text-center text-muted">Aucune donnée de log disponible pour le moment. Veuillez faire un upload.</td>
                    </tr>
                </tbody>
            </table>
        </div>
    </div>
</div>

<script src="${pageContext.request.contextPath}/js/chart.js"></script>
<script src="${pageContext.request.contextPath}/js/custom.js"></script>
<script>
    // Initialize empty charts as placeholders
    window.addEventListener('load', () => {
        if (typeof Chart !== 'undefined') {
            new Chart(document.getElementById('levelChart'), {
                type: 'doughnut',
                data: {
                    labels: ['INFO', 'WARN', 'ERROR', 'FATAL'],
                    datasets: [{
                        data: [0, 0, 0, 0],
                        backgroundColor: ['#10b981', '#f59e0b', '#ef4444', '#b91c1c']
                    }]
                },
                options: { responsive: true, plugins: { legend: { position: 'bottom' } } }
            });

            new Chart(document.getElementById('errorTrendChart'), {
                type: 'line',
                data: {
                    labels: ['Lundi', 'Mardi', 'Mercredi', 'Jeudi', 'Vendredi', 'Samedi', 'Dimanche'],
                    datasets: [{
                        label: 'Erreurs',
                        data: [0, 0, 0, 0, 0, 0, 0],
                        borderColor: '#ef4444',
                        backgroundColor: 'rgba(239, 68, 68, 0.1)',
                        fill: true
                    }]
                },
                options: { responsive: true }
            });
        }
    });
</script>
</body>
</html>
