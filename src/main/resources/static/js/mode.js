/* ============================================================
   GAME MODE PAGE LOGIC
   ============================================================ */

const session = QuizSession.get();
if (!session.playerName) {
  window.location.href = 'player.html';
}

const modeCards = document.querySelectorAll('.mode-card');
const continueBtn = document.getElementById('continueBtn');
let selectedMode = null;

modeCards.forEach(card => {
  card.addEventListener('click', () => {
    modeCards.forEach(c => c.classList.remove('selected'));
    card.classList.add('selected');
    selectedMode = {
      mode: card.dataset.mode,
      questions: parseInt(card.dataset.questions, 10),
      timePerQuestion: parseInt(card.dataset.time, 10)
    };
    continueBtn.disabled = false;
  });
});

// restore prior selection if the player is going back and forth
if (session.mode) {
  const match = document.querySelector(`.mode-card[data-mode="${session.mode}"]`);
  if (match) {
    match.classList.add('selected');
    selectedMode = {
      mode: session.mode,
      questions: session.totalQuestions,
      timePerQuestion: session.timePerQuestion
    };
    continueBtn.disabled = false;
  }
}

continueBtn.addEventListener('click', () => {
  if (!selectedMode) return;
  QuizSession.set({
    mode: selectedMode.mode,
    totalQuestions: selectedMode.questions,
    timePerQuestion: selectedMode.timePerQuestion
  });
  window.location.href = 'rules.html';
});
