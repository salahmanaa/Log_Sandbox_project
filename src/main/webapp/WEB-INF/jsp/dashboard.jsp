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
        .table-custom td { color: var(--text-main) !important; }
        .nav-link.active {
            color: #3b82f6 !important;
            border-bottom: 2px solid #3b82f6;
        }
    </style>
</head>
<body>

<!-- Navbar -->
<nav class="navbar navbar-expand-lg navbar-dark navbar-custom mb-4">
    <div class="container-fluid">
        <a class="navbar-brand fw-bold" href="${pageContext.request.contextPath}/dashboard">LogSandbox</a>
        <div class="collapse navbar-collapse">
            <ul class="navbar-nav me-auto mb-2 mb-lg-0">
                <li class="nav-item"><a class="nav-link active" href="${pageContext.request.contextPath}/dashboard">Dashboard</a></li>
                <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/upload">Upload</a></li>
                <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/search">Recherche</a></li>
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

<div class="container">
    <div class="d-flex justify-content-between align-items-center mb-4">
        <h2>Tableau de bord d'analyse</h2>
        <span class="badge bg-danger animate-pulse">Alertes actives: 0</span>
    </div>

    <!-- Stats row -->
    <div class="row g-4 mb-4">
        <div class="col-md-3">
            <div class="glass-card p-4 text-center">
                <h6 class="text-white opacity-75">Total Logs Ingestis</h6>
                <h2 class="fw-bold"><%= request.getAttribute("total_logs") != null ? request.getAttribute("total_logs") : 0 %></h2>
            </div>
        </div>
        <div class="col-md-3">
            <div class="glass-card p-4 text-center">
                <h6 class="text-white opacity-75">Total Erreurs</h6>
                <h2 class="fw-bold text-danger"><%= request.getAttribute("total_errors") != null ? request.getAttribute("total_errors") : 0 %></h2>
            </div>
        </div>
        <div class="col-md-3">
            <div class="glass-card p-4 text-center">
                <h6 class="text-white opacity-75">Total Alertes</h6>
                <h2 class="fw-bold text-warning"><%= request.getAttribute("total_alerts") != null ? request.getAttribute("total_alerts") : 0 %></h2>
            </div>
        </div>
        <div class="col-md-3">
            <div class="glass-card p-4 text-center">
                <h6 class="text-white opacity-75">Fichiers Log Traités</h6>
                <h2 class="fw-bold"><%= request.getAttribute("total_files") != null ? request.getAttribute("total_files") : 0 %></h2>
            </div>
        </div>
    </div>

    <!-- Charts row -->
    <div class="row g-4 mb-4">
        <div class="col-md-6">
            <div class="glass-card p-4">
                <h5>Distribution des Niveaux de Log</h5>
                <canvas id="levelChart" height="200"
                    data-info="<%= request.getAttribute("level_info") != null ? request.getAttribute("level_info") : 0 %>"
                    data-warn="<%= request.getAttribute("level_warn") != null ? request.getAttribute("level_warn") : 0 %>"
                    data-error="<%= request.getAttribute("level_error") != null ? request.getAttribute("level_error") : 0 %>"
                    data-fatal="<%= request.getAttribute("level_fatal") != null ? request.getAttribute("level_fatal") : 0 %>"></canvas>
            </div>
        </div>
        <div class="col-md-6">
            <div class="glass-card p-4">
                <h5>Nombre d'Erreurs par Jour</h5>
                <canvas id="errorTrendChart" height="200"
                    data-trend-1="<%= request.getAttribute("trend_1") != null ? request.getAttribute("trend_1") : 0 %>"
                    data-trend-2="<%= request.getAttribute("trend_2") != null ? request.getAttribute("trend_2") : 0 %>"
                    data-trend-3="<%= request.getAttribute("trend_3") != null ? request.getAttribute("trend_3") : 0 %>"
                    data-trend-4="<%= request.getAttribute("trend_4") != null ? request.getAttribute("trend_4") : 0 %>"
                    data-trend-5="<%= request.getAttribute("trend_5") != null ? request.getAttribute("trend_5") : 0 %>"
                    data-trend-6="<%= request.getAttribute("trend_6") != null ? request.getAttribute("trend_6") : 0 %>"
                    data-trend-7="<%= request.getAttribute("trend_7") != null ? request.getAttribute("trend_7") : 0 %>"></canvas>
            </div>
        </div>
    </div>

    <!-- Top 10 errors table -->
    <div class="glass-card p-4 mb-5">
        <h5>Top 10 des Erreurs les plus fréquentes</h5>
        <div class="table-responsive mt-3">
            <table class="table table-custom table-hover">
                <thead>
                    <tr>
                        <th>Erreur</th>
                        <th>Hôte</th>
                        <th>Fréquence</th>
                        <th>Dernière Occurence</th>
                    </tr>
                </thead>
                <tbody>
                    <% 
                    java.util.List<java.util.Map<String, Object>> topErrors = 
                        (java.util.List<java.util.Map<String, Object>>) request.getAttribute("top_errors");
                    if (topErrors == null || topErrors.isEmpty()) {
                    %>
                    <tr>
                        <td colspan="4" class="text-center text-muted">Aucune donnée de log disponible pour le moment. Veuillez faire un upload.</td>
                    </tr>
                    <% } else { 
                        for (java.util.Map<String, Object> err : topErrors) {
                    %>
                    <tr>
                        <td><span class="text-danger fw-bold"><%= err.get("message") %></span></td>
                        <td><%= err.get("host") %></td>
                        <td><span class="badge bg-danger"><%= err.get("count") %></span></td>
                        <td><%= err.get("last_occurrence") %></td>
                    </tr>
                    <% } } %>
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
            // Apply Chart.js global dark theme defaults
            Chart.defaults.color = '#94a3b8';
            Chart.defaults.borderColor = 'rgba(255, 255, 255, 0.08)';
            Chart.defaults.plugins.legend.labels.color = '#f8fafc';
            Chart.defaults.plugins.legend.labels.font = {
                family: 'Outfit, Inter, system-ui, sans-serif',
                size: 12
            };

            const levelEl = document.getElementById('levelChart');
            new Chart(levelEl, {
                type: 'doughnut',
                data: {
                    labels: ['INFO', 'WARN', 'ERROR', 'FATAL'],
                    datasets: [{
                        data: [
                            parseInt(levelEl.dataset.info || 0),
                            parseInt(levelEl.dataset.warn || 0),
                            parseInt(levelEl.dataset.error || 0),
                            parseInt(levelEl.dataset.fatal || 0)
                        ],
                        backgroundColor: ['#10b981', '#f59e0b', '#ef4444', '#b91c1c'],
                        borderWidth: 1,
                        borderColor: '#1e293b'
                    }]
                },
                options: { 
                    responsive: true, 
                    plugins: { 
                        legend: { 
                            position: 'bottom' 
                        } 
                    } 
                }
            });

            const trendEl = document.getElementById('errorTrendChart');
            new Chart(trendEl, {
                type: 'line',
                data: {
                    labels: ['Lundi', 'Mardi', 'Mercredi', 'Jeudi', 'Vendredi', 'Samedi', 'Dimanche'],
                    datasets: [{
                        label: 'Erreurs',
                        data: [
                            parseInt(trendEl.dataset.trend1 || 0),
                            parseInt(trendEl.dataset.trend2 || 0),
                            parseInt(trendEl.dataset.trend3 || 0),
                            parseInt(trendEl.dataset.trend4 || 0),
                            parseInt(trendEl.dataset.trend5 || 0),
                            parseInt(trendEl.dataset.trend6 || 0),
                            parseInt(trendEl.dataset.trend7 || 0)
                        ],
                        borderColor: '#3b82f6',
                        backgroundColor: 'rgba(59, 130, 246, 0.1)',
                        fill: true,
                        tension: 0.3,
                        pointBackgroundColor: '#3b82f6',
                        pointHoverRadius: 6
                    }]
                },
                options: { 
                    responsive: true,
                    scales: {
                        x: {
                            grid: {
                                display: false
                            },
                            ticks: {
                                color: '#94a3b8'
                            }
                        },
                        y: {
                            grid: {
                                color: 'rgba(255, 255, 255, 0.08)'
                            },
                            ticks: {
                                color: '#94a3b8',
                                stepSize: 1
                            }
                        }
                    }
                }
            });
        }
    });
</script>
</body>
</html>
