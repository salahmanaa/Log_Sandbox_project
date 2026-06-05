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
                <li class="nav-item"><a class="nav-link active" href="${pageContext.request.contextPath}/upload">Upload</a></li>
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
    <div class="max-width-md mx-auto mt-5">
        <div class="glass-card p-5">
            <h2 class="mb-4">Ingestion de nouveaux fichiers logs</h2>
            <p class="text-muted">Formats supportés : <code>.log</code>, <code>.txt</code>, <code>.csv</code>, <code>.json</code>. Taille maximale : 100 Mo.</p>
            
            <% if (request.getAttribute("errorMessage") != null) { %>
                <div class="alert alert-danger" role="alert">
                    <%= request.getAttribute("errorMessage") %>
                </div>
            <% } %>

            <form action="${pageContext.request.contextPath}/upload" method="POST" enctype="multipart/form-data" class="mt-4">
                <div class="mb-4">
                    <label for="formatSelect" class="form-label text-muted">Format du Log</label>
                    <select class="form-select" id="formatSelect" name="format">
                        <option value="apache">Apache Access Log</option>
                        <option value="nginx">Nginx Access Log</option>
                        <option value="log4j">Log4j / Application Log</option>
                        <option value="custom">Regex Personnalisée (Configurée en Admin)</option>
                    </select>
                </div>
                
                <div class="mb-4">
                    <label for="logFile" class="form-label text-muted">Fichier Log</label>
                    <input type="file" class="form-control" id="logFile" name="logFile" accept=".log,.txt,.csv,.json" required>
                </div>
                
                <button type="submit" class="btn btn-primary glow-btn w-100 py-3 mt-2">Démarrer le parsing & l'ingestion</button>
            </form>
        </div>
    </div>
</div>

<script src="${pageContext.request.contextPath}/js/custom.js"></script>
</body>
</html>
