<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>LogSandbox - Recherche</title>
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
                <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/upload">Upload</a></li>
                <li class="nav-item"><a class="nav-link active" href="${pageContext.request.contextPath}/search">Recherche</a></li>
                <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/reports">Rapports</a></li>
            </ul>
        </div>
    </div>
</nav>

<div class="container-fluid px-4">
    <h2 class="mb-4">Recherche & Analyse de Logs</h2>

    <div class="row g-4">
        <div class="col-md-3">
            <div class="glass-card p-4">
                <h5>Filtres</h5>
                <form action="${pageContext.request.contextPath}/search" method="GET" class="mt-3">
                    <div class="mb-3">
                        <label for="keyword" class="form-label text-muted">Mot-clé</label>
                        <input type="text" class="form-control bg-dark border-secondary text-white" id="keyword" name="keyword" value="${param.keyword}">
                    </div>
                    <div class="mb-3">
                        <label for="level" class="form-label text-muted">Niveau</label>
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
                    <button type="submit" class="btn btn-primary w-100 mt-3">Rechercher</button>
                </form>
            </div>
        </div>

        <div class="col-md-9">
            <div class="glass-card p-4">
                <div class="d-flex justify-content-between align-items-center mb-3">
                    <h5>Résultats (${totalCount} lignes)</h5>
                    <a href="${pageContext.request.contextPath}/reports?action=export&format=csv&keyword=${param.keyword}&level=${param.level}&startDate=${param.startDate}&endDate=${param.endDate}"
                       class="btn btn-sm btn-outline-success">Exporter CSV</a>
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
                            <c:choose>
                                <c:when test="${empty entries}">
                                    <tr>
                                        <td colspan="4" class="text-center text-muted py-4">Aucun résultat.</td>
                                    </tr>
                                </c:when>
                                <c:otherwise>
                                    <c:forEach var="entry" items="${entries}">
                                        <tr>
                                            <td>${entry.timestamp}</td>
                                            <td>
                                                <span class="badge ${entry.level == 'ERROR' || entry.level == 'FATAL' ? 'bg-danger' : entry.level == 'WARN' ? 'bg-warning text-dark' : 'bg-success'}">${entry.level}</span>
                                            </td>
                                            <td>${entry.source}</td>
                                            <td>${entry.message}</td>
                                        </tr>
                                    </c:forEach>
                                </c:otherwise>
                            </c:choose>
                        </tbody>
                    </table>
                </div>

                <c:if test="${totalPages > 1}">
                    <nav class="mt-4">
                        <ul class="pagination justify-content-center">
                            <li class="page-item ${currentPage == 0 ? 'disabled' : ''}">
                                <a class="page-link bg-secondary text-white border-dark"
                                   href="?keyword=${param.keyword}&level=${param.level}&startDate=${param.startDate}&endDate=${param.endDate}&page=${currentPage - 1}">Précédent</a>
                            </li>
                            <li class="page-item active">
                                <span class="page-link bg-primary text-white border-dark">${currentPage + 1} / ${totalPages}</span>
                            </li>
                            <li class="page-item ${currentPage + 1 >= totalPages ? 'disabled' : ''}">
                                <a class="page-link bg-secondary text-white border-dark"
                                   href="?keyword=${param.keyword}&level=${param.level}&startDate=${param.startDate}&endDate=${param.endDate}&page=${currentPage + 1}">Suivant</a>
                            </li>
                        </ul>
                    </nav>
                </c:if>
            </div>
        </div>
    </div>
</div>

<script src="${pageContext.request.contextPath}/js/custom.js"></script>
</body>
</html>
