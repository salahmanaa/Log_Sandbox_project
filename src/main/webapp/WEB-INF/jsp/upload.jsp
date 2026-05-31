<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>LogSandbox - Upload</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/bootstrap.min.css">
    <link href="https://fonts.googleapis.com/css2?family=Outfit:wght@300;400;600;700&display=swap" rel="stylesheet">
    <style>
        body { font-family: 'Outfit', sans-serif; }
        .glass-card { background: rgba(30,41,59,0.8); border: 1px solid rgba(255,255,255,0.1); border-radius: 12px; }
    </style>
</head>
<body class="bg-dark text-white">

<nav class="navbar navbar-expand-lg navbar-dark bg-secondary border-bottom border-secondary mb-4">
    <div class="container-fluid">
        <a class="navbar-brand fw-bold text-primary" href="${pageContext.request.contextPath}/dashboard">LogSandbox</a>
        <div class="collapse navbar-collapse">
            <ul class="navbar-nav me-auto mb-2 mb-lg-0">
                <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/dashboard">Dashboard</a></li>
                <li class="nav-item"><a class="nav-link active" href="${pageContext.request.contextPath}/upload">Upload</a></li>
                <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/search">Recherche</a></li>
                <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/reports">Rapports</a></li>
            </ul>
        </div>
    </div>
</nav>

<div class="container">
    <div class="max-width-md mx-auto mt-5">
        <div class="glass-card p-5">
            <h2 class="mb-4">Ingestion de fichiers logs</h2>
            <p class="text-muted">Formats : Log4j, Apache/Nginx, ou détection automatique. Max 100 Mo.</p>

            <% if (request.getAttribute("errorMessage") != null) { %>
                <div class="alert alert-danger"><%= request.getAttribute("errorMessage") %></div>
            <% } %>

            <form action="${pageContext.request.contextPath}/upload" method="POST" enctype="multipart/form-data" class="mt-4">
                <div class="mb-4">
                    <label for="formatSelect" class="form-label">Format du log</label>
                    <select class="form-select bg-dark border-secondary text-white" id="formatSelect" name="format">
                        <option value="log4j">Log4j / Application Log</option>
                        <option value="apache">Apache Access Log</option>
                        <option value="nginx">Nginx Access Log</option>
                    </select>
                </div>
                <div class="mb-4">
                    <label for="logFile" class="form-label">Fichier log (.log, .txt)</label>
                    <input type="file" class="form-control bg-dark border-secondary text-white" id="logFile" name="logFile" accept=".log,.txt" required>
                </div>
                <button type="submit" class="btn btn-primary w-100 py-3">Parser et ingérer</button>
            </form>
        </div>
    </div>
</div>

<script src="${pageContext.request.contextPath}/js/custom.js"></script>
</body>
</html>
