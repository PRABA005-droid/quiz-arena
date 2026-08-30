/* ============================================================
   QUIZ ARENA — SHARED HELPERS
   Session-state helpers, toast, and generic error UI wiring
   used across every page.
   ============================================================ */

const QuizSession = {
  KEY: 'quizArenaSession',

  get() {
    try {
      return JSON.parse(sessionStorage.getItem(this.KEY)) || {};
    } catch (_) {
      return {};
    }
  },

  set(patch) {
    const current = this.get();
    const merged = { ...current, ...patch };
    sessionStorage.setItem(this.KEY, JSON.stringify(merged));
    return merged;
  },

  clearGame() {
    const current = this.get();
    // keep player identity, drop the in-progress game state
    const { playerId, playerName } = current;
    sessionStorage.setItem(this.KEY, JSON.stringify({ playerId, playerName }));
  }
};

function showToast(message, duration = 2600) {
  let toast = document.querySelector('.toast');
  if (!toast) {
    toast = document.createElement('div');
    toast.className = 'toast';
    document.body.appendChild(toast);
  }
  toast.textContent = message;
  toast.classList.add('show');
  clearTimeout(toast._timer);
  toast._timer = setTimeout(() => toast.classList.remove('show'), duration);
}

function mountBackgroundFx() {
  if (document.querySelector('.bg-fx')) return;
  const fx = document.createElement('div');
  fx.className = 'bg-fx';
  fx.innerHTML = '<span></span><span></span><span></span>';
  document.body.prepend(fx);
}

/** Shows a friendly "connection lost" state instead of a blank page. */
function showConnectionError(container, retryFn) {
  container.innerHTML = `
    <div class="error-screen active fade-in">
      <div class="error-icon">📡</div>
      <h2>CONNECTION LOST</h2>
      <p>Unable to reach the Quiz Arena server. Check that the backend is running and try again.</p>
      <button class="btn btn-primary" id="retryBtn">RETRY</button>
    </div>
  `;
  container.querySelector('#retryBtn').addEventListener('click', retryFn);
}

function formatTime(totalSeconds) {
  const m = Math.floor(totalSeconds / 60).toString().padStart(2, '0');
  const s = Math.floor(totalSeconds % 60).toString().padStart(2, '0');
  return `${m}:${s}`;
}

document.addEventListener('DOMContentLoaded', mountBackgroundFx);
