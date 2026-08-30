/* ============================================================
   PLAYER SETUP PAGE LOGIC
   ============================================================ */

const nameInput = document.getElementById('playerName');
const emailInput = document.getElementById('playerEmail');
const categorySelect = document.getElementById('category');
const difficultySelect = document.getElementById('difficulty');
const nameField = document.getElementById('nameField');
const form = document.getElementById('playerForm');
const continueBtn = document.getElementById('continueBtn');
const loadingScreen = document.getElementById('loadingScreen');
const errorContainer = document.getElementById('errorContainer');
const formCard = document.getElementById('formCard');

// Restore any previously chosen values for this session
const existing = QuizSession.get();
if (existing.playerName) nameInput.value = existing.playerName;
if (existing.playerEmail) emailInput.value = existing.playerEmail;

async function loadCategories() {
  loadingScreen.classList.add('active');
  formCard.style.display = 'none';
  try {
    const data = await QuizAPI.getCategories();
    (data.categories || []).forEach(cat => {
      const opt = document.createElement('option');
      opt.value = cat;
      opt.textContent = cat;
      categorySelect.appendChild(opt);
    });
    if (existing.category) categorySelect.value = existing.category;
    if (existing.difficulty) difficultySelect.value = existing.difficulty;
  } catch (err) {
    showConnectionError(errorContainer, loadCategories);
    loadingScreen.classList.remove('active');
    return;
  }
  loadingScreen.classList.remove('active');
  formCard.style.display = 'block';
}

loadCategories();

form.addEventListener('submit', (e) => {
  e.preventDefault();
  const name = nameInput.value.trim();

  if (!name) {
    nameField.classList.add('has-error');
    nameInput.focus();
    return;
  }
  nameField.classList.remove('has-error');

  QuizSession.set({
    playerName: name,
    playerEmail: emailInput.value.trim(),
    category: categorySelect.value,
    difficulty: difficultySelect.value
  });

  window.location.href = 'mode.html';
});

nameInput.addEventListener('input', () => {
  if (nameInput.value.trim()) nameField.classList.remove('has-error');
});
