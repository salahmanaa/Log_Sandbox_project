// Chart.js 4.4 Library CDN Import or reference
console.log("Chart.js custom wrapper loaded");

// Dynamic script injector to load Chart.js if not already present
if (typeof Chart === 'undefined') {
    const script = document.createElement('script');
    script.src = 'https://cdn.jsdelivr.net/npm/chart.js';
    script.async = true;
    document.head.appendChild(script);
}
