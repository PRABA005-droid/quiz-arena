/* ============================================================
   PLAYER HISTORY PAGE LOGIC
   ============================================================ */

const session = QuizSession.get();
const loadingScreen = document.getElementById('loadingScreen');
const errorContainer = document.getElementById('errorContainer');
const historyList = document.getElementById('historyList');
const emptyHistory = document.getElementById('emptyHistory');
const noPlayerScreen = document.getElementById('noPlayerScreen');
const playerLabel = document.getElementById('playerLabel');

function formatDate(iso) {
  const d = new Date(iso);
  return d.toLocaleDateString(undefined, { day: '2-digit', month: 'short', year: 'numeric' });
}

async function loadHistory() {
  if (!session.playerId) {
    loadingScreen.classList.remove('active');
    noPlayerScreen.style.display = 'flex';
    return;
  }

  playerLabel.textContent = `Showing attempts for ${session.playerName || 'you'}`;
  loadingScreen.classList.add('active');

  try {
    const results = await QuizAPI.getPlayerHistory(session.playerId);
    loadingScreen.classList.remove('active');

    if (!results || results.length === 0) {
      emptyHistory.style.display = 'flex';
      return;
    }

    historyList.innerHTML = results.map(r => `
      <div class="history-item" data-id="${r.id}">
        <div class="history-top">
          <span class="history-title">${r.category || 'Mixed'} — ${r.difficulty || 'Mixed'}</span>
          <span class="history-score">${r.score} pts</span>
        </div>
        <div class="history-meta">
          <span>Accuracy: ${r.accuracy}%</span>
          <span>Date: ${formatDate(r.createdAt)}</span>
        </div>
        <div class="history-details">
          <div class="detail-grid">
            <span>Correct: <b>${r.correctAnswers}</b></span>
            <span>Wrong: <b>${r.wrongAnswers}</b></span>
            <span>Unanswered: <b>${r.unanswered}</b></span>
            <span>Best Streak: <b>${r.bestStreak}</b></span>
            <span>Total Questions: <b>${r.totalQuestions}</b></span>
            <span>Time Taken: <b>${formatTime(r.timeTaken)}</b></span>
          </div>
        </div>
      </div>
    `).join('');

    historyList.style.display = 'flex';

    historyList.querySelectorAll('.history-item').forEach(item => {
      item.addEventListener('click', () => item.classList.toggle('expanded'));
    });
  } catch (err) {
    loadingScreen.classList.remove('active');
    showConnectionError(errorContainer, loadHistory);
  }
}

loadHistory();
