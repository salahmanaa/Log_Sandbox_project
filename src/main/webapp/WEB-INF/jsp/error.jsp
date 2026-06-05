<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true"%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>LogSandbox - Erreur</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/bootstrap.min.css">
    <link href="https://fonts.googleapis.com/css2?family=Outfit:wght@300;400;600;700&display=swap" rel="stylesheet">
    <style>
        body {
            font-family: 'Outfit', sans-serif;
            display: flex;
            align-items: center;
            justify-content: center;
            height: 100vh;
            margin: 0;
            background: #0f172a;
        }
        .error-card {
            max-width: 500px;
            text-align: center;
            padding: 3rem;
        }
    </style>
</head>
<body class="text-white">

<div class="error-card glass-card">
    <h1 class="display-1 text-danger fw-bold">Erreur</h1>
    <h3 class="my-3">Quelque chose s'est mal passé</h3>
    <p class="text-muted">
        <% 
            if (request.getAttribute("jakarta.servlet.error.message") != null) {
                out.print(request.getAttribute("jakarta.servlet.error.message"));
            } else {
                out.print("La page demandée est introuvable ou vous n'avez pas l'autorisation d'y accéder.");
            }
        %>
    </p>
    <a href="${pageContext.request.contextPath}/dashboard" class="btn btn-primary glow-btn mt-3">Retour au tableau de bord</a>
</div>

</body>
</html>
