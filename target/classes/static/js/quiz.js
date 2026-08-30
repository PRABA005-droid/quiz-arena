/* ============================================================
   QUIZ GAME ENGINE
   Handles: loading questions, the single source-of-truth timer,
   answer submission, next-question transitions and results
   hand-off. Designed to avoid the classic bugs:
     - only ONE setInterval ever runs (timerHandle is cleared
       before every new one starts)
     - only the selected option is highlighted immediately;
       correct/wrong colors are applied only after submission
     - all four options are disabled the instant one is picked
     - "next question" fully resets state before loading
   ============================================================ */

const session = QuizSession.get();
if (!session.playerName || !session.mode) {
  window.location.href = 'player.html';
}

// ---------- DOM references ----------
const loadingScreen = document.getElementById('loadingScreen');
const errorContainer = document.getElementById('errorContainer');
const quizStage = document.getElementById('quizStage');
const emptyScreen = document.getElementById('emptyScreen');

const questionCounter = document.getElementById('questionCounter');
const progressFill = document.getElementById('progressFill');
const scoreValue = document.getElementById('scoreValue');
const streakValue = document.getElementById('streakValue');
const streakBadge = document.getElementById('streakBadge');

const timerText = document.getElementById('timerText');
const timerProgress = document.getElementById('timerProgress');

const qCategory = document.getElementById('qCategory');
const qDifficulty = document.getElementById('qDifficulty');
const questionText = document.getElementById('questionText');
const questionCard = document.getElementById('questionCard');
const optionButtons = Array.from(document.querySelectorAll('.option-btn'));

const feedbackPanel = document.getElementById('feedbackPanel');
const feedbackText = document.getElementById('feedbackText');
const nextBtn = document.getElementById('nextBtn');

// ---------- Game state ----------
const TIMER_RING_CIRCUMFERENCE = 251.2;

let questions = [];
let currentIndex = 0;
let resultId = null;
let playerId = null;
let timePerQuestion = session.timePerQuestion || 15;
let timerHandle = null;   // the ONE interval reference — always clear before reassigning
let timeRemaining = timePerQuestion;
let questionStartedAt = 0;
let answered = false;
let gameStartedAt = 0;
let currentStreak = 0;

// ---------- Boot sequence ----------
async function initGame() {
  loadingScreen.classList.add('active');
  try {
    playerId = session.playerId;
    if (!playerId) {
      const player = await QuizAPI.createPlayer(session.playerName, session.playerEmail || null);
      playerId = player.id;
      QuizSession.set({ playerId });
    }

    questions = await QuizAPI.getQuestions(session.category, session.difficulty, session.totalQuestions || 10);

    if (!questions || questions.length === 0) {
      loadingScreen.classList.remove('active');
      emptyScreen.style.display = 'flex';
      return;
    }

    const result = await QuizAPI.startResult(playerId, questions.length, session.category, session.difficulty);
    resultId = result.id;
    QuizSession.set({ resultId });

    gameStartedAt = Date.now();
    loadingScreen.classList.remove('active');
    quizStage.style.display = 'flex';
    loadQuestion(0);
  } catch (err) {
    loadingScreen.classList.remove('active');
    showConnectionError(errorContainer, initGame);
  }
}

// ---------- Question rendering ----------
function loadQuestion(index) {
  // 1. Fully reset per-question state before anything else
  clearActiveTimer();
  answered = false;
  timeRemaining = timePerQuestion;
  currentIndex = index;

  const q = questions[index];

  questionCounter.textContent = `QUESTION ${index + 1} / ${questions.length}`;
  progressFill.style.width = `${Math.round(((index) / questions.length) * 100)}%`;

  qCategory.textContent = q.category || session.category || 'General';
  qDifficulty.textContent = q.difficulty || session.difficulty || '—';
  questionText.textContent = q.questionText;

  const optionMap = { A: q.optionA, B: q.optionB, C: q.optionC, D: q.optionD };
  optionButtons.forEach(btn => {
    const key = btn.dataset.key;
    btn.querySelector('.option-text').textContent = optionMap[key] || '';
    btn.className = 'option-btn'; // reset all visual state classes
    btn.disabled = false;
  });

  feedbackPanel.classList.remove('show');
  feedbackText.textContent = '';
  nextBtn.disabled = true;
  nextBtn.textContent = index === questions.length - 1 ? 'FINISH →' : 'NEXT QUESTION →';

  questionCard.classList.remove('fade-in');
  void questionCard.offsetWidth; // restart animation
  questionCard.classList.add('fade-in');

  questionStartedAt = Date.now();
  startTimer();
}

// ---------- Timer (single controller) ----------
function clearActiveTimer() {
  if (timerHandle !== null) {
    clearInterval(timerHandle);
    timerHandle = null;
  }
}

function startTimer() {
  clearActiveTimer(); // guarantee only one interval ever runs
  updateTimerDisplay();
  timerHandle = setInterval(() => {
    timeRemaining -= 1;
    updateTimerDisplay();
    if (timeRemaining <= 0) {
      clearActiveTimer();
      handleAnswer(null); // time's up — counts as unanswered/incorrect
    }
  }, 1000);
}

function updateTimerDisplay() {
  const safeTime = Math.max(timeRemaining, 0);
  timerText.textContent = safeTime;
  const fraction = safeTime / timePerQuestion;
  timerProgress.style.strokeDashoffset = TIMER_RING_CIRCUMFERENCE * (1 - fraction);
  timerProgress.classList.toggle('warning', safeTime <= 5);
}

// ---------- Answer handling ----------
optionButtons.forEach(btn => {
  btn.addEventListener('click', () => {
    if (answered) return; // prevent double submission
    handleAnswer(btn.dataset.key);
  });
});

async function handleAnswer(selectedKey) {
  if (answered) return;
  answered = true;
  clearActiveTimer();

  // Disable all options immediately and highlight only the selection
  optionButtons.forEach(btn => {
    btn.disabled = true;
    if (btn.dataset.key === selectedKey) btn.classList.add('selected');
  });

  const responseTime = Math.min(timePerQuestion, Math.round((Date.now() - questionStartedAt) / 1000));
  const q = questions[currentIndex];

  try {
    const result = await QuizAPI.submitAnswer(resultId, q.id, selectedKey, responseTime);
    applyAnswerFeedback(selectedKey, result);
  } catch (err) {
    // Backend unreachable mid-quiz — still let the player continue visually,
    // but surface a toast so they know the answer may not have been saved.
    showToast('Could not reach the server to save that answer.');
    optionButtons.forEach(btn => btn.disabled = false);
    answered = false;
    startTimer();
  }
}

function applyAnswerFeedback(selectedKey, result) {
  optionButtons.forEach(btn => {
    const key = btn.dataset.key;
    if (key === result.correctAnswer) {
      btn.classList.add('correct');
    } else if (key === selectedKey && !result.correct) {
      btn.classList.add('incorrect');
    }
  });

  if (!result.correct) {
    questionCard.classList.add('shake');
    setTimeout(() => questionCard.classList.remove('shake'), 400);
  }

  scoreValue.textContent = result.totalScore;
  currentStreak = result.streak;
  streakValue.textContent = currentStreak;
  streakBadge.style.display = currentStreak > 0 ? 'inline-flex' : 'none';

  feedbackText.textContent = result.correct
    ? `✅ Correct! +${result.pointsEarned} points. ${result.explanation || ''}`
    : `❌ Incorrect. The correct answer was ${result.correctAnswer}. ${result.explanation || ''}`;
  feedbackPanel.classList.add('show');

  nextBtn.disabled = false;
}

nextBtn.addEventListener('click', () => {
  if (currentIndex < questions.length - 1) {
    loadQuestion(currentIndex + 1);
  } else {
    finishGame();
  }
});

// ---------- Finish ----------
async function finishGame() {
  clearActiveTimer();
  progressFill.style.width = '100%';
  loadingScreen.classList.add('active');
  quizStage.style.display = 'none';

  const timeTaken = Math.round((Date.now() - gameStartedAt) / 1000);

  try {
    await QuizAPI.finishResult(resultId, timeTaken);
    QuizSession.set({ finalTimeTaken: timeTaken });
    window.location.href = 'results.html';
  } catch (err) {
    loadingScreen.classList.remove('active');
    showConnectionError(errorContainer, finishGame);
  }
}

initGame();
