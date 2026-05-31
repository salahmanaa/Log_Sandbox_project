<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>LogSandbox - Administration</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/bootstrap.min.css">
    <style>
        body { font-family: 'Outfit', sans-serif; }
        .glass-card { background: rgba(30,41,59,0.8); border: 1px solid rgba(255,255,255,0.1); border-radius: 12px; }
    </style>
</head>
<body class="bg-dark text-white">

<nav class="navbar navbar-expand-lg navbar-dark bg-secondary border-bottom border-secondary mb-4">
    <div class="container-fluid">
        <a class="navbar-brand fw-bold text-primary" href="${pageContext.request.contextPath}/dashboard">LogSandbox</a>
        <ul class="navbar-nav">
            <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/dashboard">Dashboard</a></li>
            <li class="nav-item"><a class="nav-link active" href="${pageContext.request.contextPath}/admin">Admin</a></li>
        </ul>
    </div>
</nav>

<div class="container-fluid px-4">
    <h2 class="mb-4">Administration</h2>

    <c:if test="${not empty successMessage}">
        <div class="alert alert-success">${successMessage}</div>
    </c:if>
    <c:if test="${not empty errorMessage}">
        <div class="alert alert-danger">${errorMessage}</div>
    </c:if>

    <div class="row g-4">
        <div class="col-md-4">
            <div class="glass-card p-4">
                <h5>Créer un utilisateur</h5>
                <form action="${pageContext.request.contextPath}/admin" method="POST" class="mt-3">
                    <input type="hidden" name="action" value="createUser">
                    <div class="mb-3">
                        <label class="form-label text-muted">Nom d'utilisateur</label>
                        <input type="text" class="form-control bg-dark border-secondary text-white" name="username" required>
                    </div>
                    <div class="mb-3">
                        <label class="form-label text-muted">Rôle</label>
                        <select class="form-select bg-dark border-secondary text-white" name="role">
                            <option value="VIEWER">Viewer</option>
                            <option value="ANALYST">Analyste</option>
                            <option value="ADMIN">Admin</option>
                        </select>
                    </div>
                    <button type="submit" class="btn btn-primary w-100">Créer</button>
                </form>
            </div>
        </div>

        <div class="col-md-8">
            <div class="glass-card p-4">
                <h5>Utilisateurs</h5>
                <table class="table table-dark table-striped mt-3">
                    <thead>
                        <tr><th>ID</th><th>Username</th><th>Rôle</th></tr>
                    </thead>
                    <tbody>
                        <c:forEach var="u" items="${users}">
                            <tr>
                                <td>${u.id}</td>
                                <td>${u.username}</td>
                                <td>${u.role}</td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>
        </div>
    </div>
</div>
</body>
</html>
