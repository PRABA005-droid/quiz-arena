/* ============================================================
   QUIZ ARENA — API CLIENT
   Central place for every backend call. Every function returns
   a Promise and throws on non-2xx responses so callers can
   catch() and show the "CONNECTION LOST" screen.
   ============================================================ */

const API_BASE = '/api';

async function apiRequest(path, options = {}) {
  let response;
  try {
    response = await fetch(API_BASE + path, {
      headers: { 'Content-Type': 'application/json' },
      ...options
    });
  } catch (networkError) {
    const err = new Error('NETWORK_ERROR');
    err.isNetworkError = true;
    throw err;
  }

  if (!response.ok) {
    let message = `Request failed (${response.status})`;
    try {
      const body = await response.json();
      if (body && body.message) message = body.message;
    } catch (_) { /* ignore parse errors */ }
    const err = new Error(message);
    err.status = response.status;
    throw err;
  }

  if (response.status === 204) return null;
  return response.json();
}

const QuizAPI = {
  health() {
    return apiRequest('/health');
  },

  getCategories() {
    return apiRequest('/questions/categories');
  },

  getQuestions(category, difficulty, limit) {
    const params = new URLSearchParams();
    if (category && category !== 'All') params.set('category', category);
    if (difficulty && difficulty !== 'All') params.set('difficulty', difficulty);
    params.set('limit', limit || 10);
    return apiRequest(`/questions?${params.toString()}`);
  },

  createPlayer(name, email) {
    return apiRequest('/players', {
      method: 'POST',
      body: JSON.stringify({ name, email })
    });
  },

  startResult(playerId, totalQuestions, category, difficulty) {
    return apiRequest('/results', {
      method: 'POST',
      body: JSON.stringify({ playerId, totalQuestions, category, difficulty })
    });
  },

  submitAnswer(resultId, questionId, selectedAnswer, responseTime) {
    return apiRequest(`/results/${resultId}/answers`, {
      method: 'POST',
      body: JSON.stringify({ questionId, selectedAnswer, responseTime })
    });
  },

  finishResult(resultId, timeTaken) {
    return apiRequest(`/results/${resultId}/finish`, {
      method: 'PUT',
      body: JSON.stringify({ timeTaken })
    });
  },

  getResult(resultId) {
    return apiRequest(`/results/${resultId}`);
  },

  getLeaderboard(range = 'all', limit = 50) {
    return apiRequest(`/leaderboard?range=${range}&limit=${limit}`);
  },

  getPlayerHistory(playerId) {
    return apiRequest(`/players/${playerId}/history`);
  }
};
