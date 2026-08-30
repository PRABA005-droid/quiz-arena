/* ============================================================
   LEADERBOARD PAGE LOGIC
   ============================================================ */

const session = QuizSession.get();
const loadingScreen = document.getElementById('loadingScreen');
const errorContainer = document.getElementById('errorContainer');
const table = document.getElementById('leaderboardTable');
const rowsContainer = document.getElementById('lbRows');
const emptyLb = document.getElementById('emptyLb');
const filterButtons = document.querySelectorAll('.filter-btn');

let currentRange = 'all';

function rankClass(rank) {
  if (rank === 1) return 'rank-1';
  if (rank === 2) return 'rank-2';
  if (rank === 3) return 'rank-3';
  return '';
}

function formatDate(iso) {
  const d = new Date(iso);
  return d.toLocaleDateString(undefined, { day: '2-digit', month: 'short', year: 'numeric' });
}

async function loadLeaderboard(range) {
  loadingScreen.classList.add('active');
  table.style.display = 'none';
  emptyLb.style.display = 'none';
  errorContainer.innerHTML = '';

  try {
    const results = await QuizAPI.getLeaderboard(range, 50);
    loadingScreen.classList.remove('active');

    if (!results || results.length === 0) {
      emptyLb.style.display = 'flex';
      return;
    }

    rowsContainer.innerHTML = results.map((r, i) => {
      const rank = i + 1;
      const isCurrent = session.playerId && r.playerId === session.playerId;
      return `
        <div class="lb-row ${isCurrent ? 'current-player' : ''}">
          <span class="lb-rank ${rankClass(rank)}">${rank}</span>
          <span>${escapeHtml(r.playerName)}</span>
          <span class="lb-score">${r.score}</span>
          <span>${r.accuracy}%</span>
          <span>${formatDate(r.createdAt)}</span>
        </div>
      `;
    }).join('');

    table.style.display = 'block';
  } catch (err) {
    loadingScreen.classList.remove('active');
    showConnectionError(errorContainer, () => loadLeaderboard(currentRange));
  }
}

function escapeHtml(str) {
  const div = document.createElement('div');
  div.textContent = str;
  return div.innerHTML;
}

filterButtons.forEach(btn => {
  btn.addEventListener('click', () => {
    filterButtons.forEach(b => b.classList.remove('active'));
    btn.classList.add('active');
    currentRange = btn.dataset.range;
    loadLeaderboard(currentRange);
  });
});

loadLeaderboard(currentRange);
