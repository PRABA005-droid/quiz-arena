const session = QuizSession.get();

const params = new URLSearchParams(window.location.search);
const fromHome = params.get('from') === 'home';

if (!fromHome && (!session.playerName || !session.mode)) {
  window.location.href = 'player.html';
}

const readyBtn = document.getElementById('readyBtn');

if (fromHome) {
  readyBtn.textContent = '← BACK TO HOME';

  readyBtn.addEventListener('click', () => {
    window.location.href = 'index.html';
  });
} else {
  readyBtn.addEventListener('click', () => {
    window.location.href = 'quiz.html';
  });
}