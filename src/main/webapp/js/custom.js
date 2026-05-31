// Custom interactions for LogSandbox MVP
document.addEventListener("DOMContentLoaded", () => {
    const contextPath = document.body.dataset.contextPath || "";
    if (window.location.pathname.includes("dashboard") && contextPath) {
        setInterval(() => fetchStats(contextPath), 30000);
    }
});

function fetchStats(contextPath) {
    fetch(contextPath + "/api/stats")
        .then(response => response.json())
        .then(data => console.log("Stats refreshed:", data))
        .catch(err => console.error("Error fetching stats:", err));
}
