<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>LogSandbox - Tableau de bord</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/bootstrap.min.css">
    <link href="https://fonts.googleapis.com/css2?family=Outfit:wght@300;400;600;700&display=swap" rel="stylesheet">
    <style>
        body { font-family: 'Outfit', sans-serif; }
        .nav-link.active { color: #3b82f6 !important; border-bottom: 2px solid #3b82f6; }
        .glass-card { background: rgba(30,41,59,0.8); border: 1px solid rgba(255,255,255,0.1); border-radius: 12px; }
    </style>
</head>
<body class="bg-dark text-white" data-context-path="${pageContext.request.contextPath}">

<nav class="navbar navbar-expand-lg navbar-dark bg-secondary border-bottom border-secondary mb-4">
    <div class="container-fluid">
        <a class="navbar-brand fw-bold text-primary" href="${pageContext.request.contextPath}/dashboard">LogSandbox</a>
        <div class="collapse navbar-collapse">
            <ul class="navbar-nav me-auto mb-2 mb-lg-0">
                <li class="nav-item"><a class="nav-link active" href="${pageContext.request.contextPath}/dashboard">Dashboard</a></li>
                <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/upload">Upload</a></li>
                <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/search">Recherche</a></li>
                <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/reports">Rapports</a></li>
                <c:if test="${currentUser.role == 'ADMIN'}">
                    <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/admin">Admin</a></li>
                </c:if>
            </ul>
            <div class="d-flex align-items-center">
                <span class="me-3 text-muted">${currentUser.username} (${currentUser.role})</span>
                <a href="${pageContext.request.contextPath}/logout" class="btn btn-outline-danger btn-sm">Déconnexion</a>
            </div>
        </div>
    </div>
</nav>

<div class="container">
    <c:if test="${param.uploadSuccess == 'true'}">
        <div class="alert alert-success">${param.count} lignes de log importées avec succès.</div>
    </c:if>

    <div class="d-flex justify-content-between align-items-center mb-4">
        <h2>Tableau de bord d'analyse</h2>
        <span class="badge bg-danger">Erreurs: ${stats.totalErrors}</span>
    </div>

    <div class="row g-4 mb-4">
        <div class="col-md-3">
            <div class="glass-card p-4 text-center">
                <h6 class="text-muted">Total Logs</h6>
                <h2 class="fw-bold">${stats.totalLogs}</h2>
            </div>
        </div>
        <div class="col-md-3">
            <div class="glass-card p-4 text-center">
                <h6 class="text-muted text-danger">Erreurs + Fatal</h6>
                <h2 class="fw-bold text-danger">${stats.totalErrors}</h2>
            </div>
        </div>
        <div class="col-md-3">
            <div class="glass-card p-4 text-center">
                <h6 class="text-muted text-warning">Warnings</h6>
                <h2 class="fw-bold text-warning">${stats.totalWarnings}</h2>
            </div>
        </div>
        <div class="col-md-3">
            <div class="glass-card p-4 text-center">
                <h6 class="text-muted">Fichiers traités</h6>
                <h2 class="fw-bold">${stats.fileCount}</h2>
            </div>
        </div>
    </div>

    <div class="row g-4 mb-4">
        <div class="col-md-6">
            <div class="glass-card p-4">
                <h5>Distribution des niveaux</h5>
                <canvas id="levelChart" height="200"></canvas>
            </div>
        </div>
        <div class="col-md-6">
            <div class="glass-card p-4">
                <h5>Répartition erreurs / warnings / info</h5>
                <canvas id="errorTrendChart" height="200"></canvas>
            </div>
        </div>
    </div>

    <div class="glass-card p-4 mb-5">
        <h5>Top 10 des erreurs les plus fréquentes</h5>
        <div class="table-responsive mt-3">
            <table class="table table-dark table-hover table-striped">
                <thead>
                    <tr>
                        <th>Erreur</th>
                        <th>Source</th>
                        <th>Fréquence</th>
                        <th>Dernière occurrence</th>
                    </tr>
                </thead>
                <tbody>
                    <c:choose>
                        <c:when test="${empty stats.topErrors}">
                            <tr>
                                <td colspan="4" class="text-center text-muted">Aucune donnée. Uploadez un fichier log pour commencer.</td>
                            </tr>
                        </c:when>
                        <c:otherwise>
                            <c:forEach var="err" items="${stats.topErrors}">
                                <tr>
                                    <td>${err.message}</td>
                                    <td>${err.source}</td>
                                    <td>${err.count}</td>
                                    <td>${err.lastOccurrence}</td>
                                </tr>
                            </c:forEach>
                        </c:otherwise>
                    </c:choose>
                </tbody>
            </table>
        </div>
    </div>
</div>

<script src="${pageContext.request.contextPath}/js/chart.js"></script>
<script src="${pageContext.request.contextPath}/js/custom.js"></script>
<script>
    window.addEventListener('load', () => {
        if (typeof Chart === 'undefined') return;

        new Chart(document.getElementById('levelChart'), {
            type: 'doughnut',
            data: {
                labels: ['INFO', 'WARN', 'ERROR', 'FATAL'],
                datasets: [{
                    data: [
                        ${stats.infoCount},
                        ${stats.warnCount},
                        ${stats.errorCount},
                        ${stats.fatalCount}
                    ],
                    backgroundColor: ['#10b981', '#f59e0b', '#ef4444', '#b91c1c']
                }]
            },
            options: { responsive: true, plugins: { legend: { position: 'bottom' } } }
        });

        new Chart(document.getElementById('errorTrendChart'), {
            type: 'bar',
            data: {
                labels: ['INFO', 'WARN', 'ERROR', 'FATAL'],
                datasets: [{
                    label: 'Nombre de logs',
                    data: [
                        ${stats.infoCount},
                        ${stats.warnCount},
                        ${stats.errorCount},
                        ${stats.fatalCount}
                    ],
                    backgroundColor: ['#10b981', '#f59e0b', '#ef4444', '#b91c1c']
                }]
            },
            options: { responsive: true, plugins: { legend: { display: false } } }
        });
    });
</script>
</body>
</html>
