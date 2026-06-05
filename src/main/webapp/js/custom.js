// Custom interactions and AJAX auto-updates for LogSandbox
document.addEventListener("DOMContentLoaded", () => {
    console.log("LogSandbox custom JS initialized.");
    
    // Auto-refresh logic (every 30 seconds) for dashboard
    if (window.location.pathname.includes("dashboard")) {
        setInterval(() => {
            console.log("Refreshing dashboard statistics via AJAX...");
            fetchStats();
        }, 30000);
    }
});

function fetchStats() {
    fetch('/api/stats')
        .then(response => response.json())
        .then(data => {
            console.log("Received updated statistics:", data);
            // TODO: Update Chart.js instances and DOM elements with fresh statistics
        })
        .catch(err => console.error("Error fetching stats:", err));
}
