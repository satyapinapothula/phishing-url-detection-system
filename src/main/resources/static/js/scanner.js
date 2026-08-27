// Phase 13: Scanner page logic.
// Talks to POST /api/scan. The explanation list below is a TEMPORARY,
// simplified client-side rendering derived from the returned feature
// values. It will be replaced by the backend ExplanationService's real
// explanation output in Phase 16.

const form = document.getElementById('scan-form');
const urlInput = document.getElementById('url-input');
const analyzeButton = document.getElementById('analyze-button');
const loadingIndicator = document.getElementById('loading-indicator');
const errorMessage = document.getElementById('error-message');
const resultPanel = document.getElementById('result-panel');

const verdictValue = document.getElementById('verdict-value');
const confidenceValue = document.getElementById('confidence-value');
const scannedUrlValue = document.getElementById('scanned-url-value');
const explanationList = document.getElementById('explanation-list');
const featuresGrid = document.getElementById('features-grid');

const FEATURE_LABELS = {
    urlLength: 'URL Length',
    domainLength: 'Domain Length',
    pathLength: 'Path Length',
    dotCount: 'Dot Count',
    hyphenCount: 'Hyphen Count',
    digitCount: 'Digit Count',
    specialCharCount: 'Special Chars',
    subdomainCount: 'Subdomains',
    httpsPresent: 'HTTPS Present',
    ipAddressUsed: 'IP Address Used',
    atSymbolPresent: '@ Symbol Present',
    suspiciousKeywordCount: 'Suspicious Keywords',
    urlShortenerUsed: 'URL Shortener',
    queryParamCount: 'Query Parameters',
    suspiciousDomainPattern: 'Suspicious Domain Pattern'
};

form.addEventListener('submit', async (event) => {
    event.preventDefault();

    const url = urlInput.value.trim();

    const validationError = getUrlValidationError(url);
    if (validationError) {
        showError(validationError);
        return;
    }

    beginLoading();

    try {
        const response = await fetch('/api/scan', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ url })
        });

        const data = await response.json();

        if (!response.ok) {
            showError(data.error || 'Something went wrong while analyzing this URL.');
            return;
        }

        showResult(data);
    } catch (err) {
        showError('Could not reach the server. Please try again.');
    } finally {
        endLoading();
    }
});

function beginLoading() {
    analyzeButton.disabled = true;
    loadingIndicator.hidden = false;
    errorMessage.hidden = true;
    resultPanel.hidden = true;
}

function endLoading() {
    analyzeButton.disabled = false;
    loadingIndicator.hidden = true;
}

function showError(message) {
    errorMessage.textContent = message;
    errorMessage.hidden = false;
    resultPanel.hidden = true;
}

// Lightweight client-side pre-check only. The backend (ScanController,
// Phase 4) remains the authoritative URL validator - this just avoids an
// unnecessary network round-trip for obviously invalid input.
function getUrlValidationError(url) {
    if (!url) {
        return 'Please enter a URL to analyze.';
    }
    if (!url.startsWith('http://') && !url.startsWith('https://')) {
        return 'URL must start with http:// or https://';
    }
    return null;
}

function showResult(data) {
    verdictValue.textContent = data.prediction;
    verdictValue.classList.remove('safe', 'phishing');
    verdictValue.classList.add(data.prediction === 'PHISHING' ? 'phishing' : 'safe');

    confidenceValue.textContent = `${data.confidence.toFixed(1)}%`;
    scannedUrlValue.textContent = data.url;

    renderFeatures(data.features);
	renderExplanation(data.explanation);

    resultPanel.hidden = false;
}

function renderFeatures(features) {
    featuresGrid.innerHTML = '';

    Object.entries(features).forEach(([key, value]) => {
        const label = FEATURE_LABELS[key] || key;
        const displayValue = typeof value === 'boolean' ? (value ? 'Yes' : 'No') : value;

        const item = document.createElement('div');
        item.className = 'feature-item';
        item.innerHTML = `
            <span class="feature-name">${label}</span>
            <span class="feature-value">${displayValue}</span>
        `;
        featuresGrid.appendChild(item);
    });
}

// Explanation now comes entirely from the backend ExplanationService
// (Phase 16) via data.explanation - this just renders whatever the API
// returns, with no rule logic living in the client anymore.
function renderExplanation(explanation) {
    explanationList.innerHTML = '';
    explanation.forEach((point) => {
        const li = document.createElement('li');
        li.textContent = point;
        explanationList.appendChild(li);
    });
}