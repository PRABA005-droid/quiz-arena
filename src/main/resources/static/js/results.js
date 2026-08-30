/* ============================================================
   RESULTS PAGE LOGIC
   ============================================================ */

const session = QuizSession.get();
const loadingScreen = document.getElementById('loadingScreen');
const errorContainer = document.getElementById('errorContainer');
const resultsCard = document.getElementById('resultsCard');

function verdictFor(accuracy) {
  if (accuracy >= 90) return '🏆 LEGENDARY!';
  if (accuracy >= 70) return '🎉 GREAT JOB!';
  if (accuracy >= 50) return '👍 NICE EFFORT!';
  return '💪 KEEP PRACTICING!';
}

function animateNumber(el, target, duration = 900) {
  const start = 0;
  const startTime = performance.now();
  function tick(now) {
    const progress = Math.min((now - startTime) / duration, 1);
    const value = Math.round(start + (target - start) * progress);
    el.textContent = value;
    if (progress < 1) requestAnimationFrame(tick);
  }
  requestAnimationFrame(tick);
}

async function loadResults() {
  if (!session.resultId) {
    window.location.href = 'index.html';
    return;
  }
  loadingScreen.classList.add('active');
  try {
    const result = await QuizAPI.getResult(session.resultId);

    loadingScreen.classList.remove('active');
    resultsCard.style.display = 'block';

    animateNumber(document.getElementById('scoreNumber'), result.score);
    document.getElementById('resultsVerdict').textContent = verdictFor(result.accuracy);
    document.getElementById('statCorrect').textContent = result.correctAnswers;
    document.getElementById('statWrong').textContent = result.wrongAnswers;
    document.getElementById('statAccuracy').textContent = `${result.accuracy}%`;
    document.getElementById('statStreak').textContent = result.bestStreak;
    document.getElementById('statTime').textContent = formatTime(result.timeTaken);

    // Game finished — clear the in-progress game state but keep player identity
    QuizSession.clearGame();
  } catch (err) {
    loadingScreen.classList.remove('active');
    showConnectionError(errorContainer, loadResults);
  }
}

loadResults();
