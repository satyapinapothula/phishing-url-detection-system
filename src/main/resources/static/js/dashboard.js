// Phase 15: Dashboard statistics.
// Fetches aggregate stats from GET /api/dashboard/stats, computed
// server-side (DashboardController -> DashboardService ->
// PredictionHistoryRepository -> MySQL). No client-side aggregation.

const statsLoading = document.getElementById('stats-loading');
const statsError = document.getElementById('stats-error');
const statsGrid = document.getElementById('stats-grid');

const statTotal = document.getElementById('stat-total');
const statSafe = document.getElementById('stat-safe');
const statPhishing = document.getElementById('stat-phishing');
const statPercentage = document.getElementById('stat-percentage');

loadStats();

async function loadStats() {
    try {
        const response = await fetch('/api/dashboard/stats');
        const data = await response.json();

        if (!response.ok) {
            showError('Could not load dashboard statistics.');
            return;
        }

        renderStats(data);
    } catch (err) {
        showError('Could not reach the server. Please try again.');
    } finally {
        statsLoading.hidden = true;
    }
}

function renderStats(data) {
    statTotal.textContent = data.totalScans;
    statSafe.textContent = data.safeCount;
    statPhishing.textContent = data.phishingCount;
    statPercentage.textContent = `${data.phishingPercentage.toFixed(1)}%`;

    statsGrid.hidden = false;
    statsError.hidden = true;
}

function showError(message) {
    statsError.textContent = message;
    statsError.hidden = false;
    statsGrid.hidden = true;
}