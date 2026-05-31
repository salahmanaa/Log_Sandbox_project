<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>LogSandbox - Connexion</title>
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
            background: radial-gradient(circle at 10% 20%, rgb(15, 23, 42) 0%, rgb(9, 13, 26) 90%);
        }
        .login-container {
            width: 100%;
            max-width: 440px;
            padding: 2.5rem;
        }
        .glass-card {
            background: rgba(30,41,59,0.8);
            border: 1px solid rgba(255,255,255,0.1);
            border-radius: 12px;
        }
        .app-logo {
            font-size: 2rem;
            font-weight: 700;
            background: linear-gradient(to right, #3b82f6, #8b5cf6);
            -webkit-background-clip: text;
            -webkit-text-fill-color: transparent;
            text-align: center;
            margin-bottom: 2rem;
        }
    </style>
</head>
<body>

<div class="login-container glass-card">
    <div class="app-logo">LogSandbox</div>
    <h3 class="text-center mb-4">Se connecter</h3>
    
    <% if (request.getAttribute("errorMessage") != null) { %>
        <div class="alert alert-danger" role="alert">
            <%= request.getAttribute("errorMessage") %>
        </div>
    <% } %>

    <p class="text-muted text-center small mb-3">Demo : admin / admin123 ou analyst / analyst123</p>

    <form action="${pageContext.request.contextPath}/login" method="POST">
        <div class="mb-3">
            <label for="username" class="form-label text-muted">Nom d'utilisateur</label>
            <input type="text" class="form-control bg-dark border-secondary text-white" id="username" name="username" required>
        </div>
        <div class="mb-4">
            <label for="password" class="form-label text-muted">Mot de passe</label>
            <input type="password" class="form-control bg-dark border-secondary text-white" id="password" name="password" required>
        </div>
        <button type="submit" class="btn btn-primary w-100 glow-btn py-2">Connexion</button>
    </form>
</div>

</body>
</html>
