const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080';

async function request(path, options = {}) {
  const url = `${API_BASE_URL}${path}`;
  let response;
  try {
    response = await fetch(url, {
      headers: {
        'Content-Type': 'application/json',
        ...(options.headers || {})
      },
      ...options
    });
  } catch {
    const err = new Error('Unable to reach API Gateway at ' + API_BASE_URL + '. Ensure backend services are running.');
    err.status = 0;
    err.fieldErrors = {};
    throw err;
  }

  const text = await response.text();
  let data = null;
  if (text) {
    try {
      data = JSON.parse(text);
    } catch {
      data = { message: text };
    }
  }

  if (!response.ok) {
    const err = new Error(data?.message || `Request failed with status ${response.status}`);
    err.status = response.status;
    err.fieldErrors = data?.fieldErrors || {};
    err.path = data?.path || path;
    throw err;
  }

  return data;
}

export const api = {
  getGatewayHealth: () => request('/api/gateway/health'),
  getScoringRules: () => request('/api/credit-ratings/rules'),
  getExistingScores: () => request('/api/credit-ratings/existing-scores'),
  getDecisionMatrix: () => request('/api/decisions/matrix'),

  submitApplication: (payload) =>
    request('/api/applications', {
      method: 'POST',
      body: JSON.stringify(payload)
    }),

  getApplications: (status) =>
    request(status ? `/api/applications?status=${encodeURIComponent(status)}` : '/api/applications'),

  getApplicationSummary: () => request('/api/applications/summary'),

  getApplicationById: (id) => request(`/api/applications/${id}`),

  getApplicationAudit: (id) => request(`/api/applications/${id}/audit`),

  updateDecision: (id, payload) =>
    request(`/api/applications/${id}/decision`, {
      method: 'PATCH',
      body: JSON.stringify(payload)
    }),

  issueDemoCard: (id) => request(`/api/applications/${id}/card/issue`, { method: 'POST' }),
  dispatchDemoCard: (id) => request(`/api/applications/${id}/card/dispatch`, { method: 'POST' }),
  activateDemoCard: (id) => request(`/api/applications/${id}/card/activate`, { method: 'POST' }),
  initiatePinChange: (id) => request(`/api/applications/${id}/card/pin-change/initiate`, { method: 'POST' }),
  completePinChange: (id) => request(`/api/applications/${id}/card/pin-change/complete`, { method: 'POST' })
};
