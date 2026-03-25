const params = new URLSearchParams(window.location.search);
const quizId = params.get("quizId");

let currentUser = null;
let currentQuiz = null;

async function loadMe() {
  const res = await fetch("/api/auth/me");
  if (!res.ok) {
    location.href = "/login.html";
    return null;
  }

  currentUser = await res.json();
  return currentUser;
}

function isInstructor() {
  return currentUser && currentUser.role === "INSTRUCTOR";
}

function isStudent() {
  return currentUser && currentUser.role === "STUDENT";
}

async function loadQuiz() {
  const res = await fetch("/api/quizzes/" + quizId);
  if (!res.ok) {
    document.getElementById("quizInfo").innerText = "Could not load quiz.";
    return;
  }

  currentQuiz = await res.json();

  document.getElementById("quizInfo").innerHTML = `
    <h2>${currentQuiz.title}</h2>
  `;

  if (!isInstructor()) {
    document.getElementById("questionCreateSection").style.display = "none";
    document.getElementById("attemptsSection").style.display = "none";
  }

  renderQuestions(currentQuiz.questions);
}

function renderQuestions(questions) {
  const container = document.getElementById("questionsList");

  if (!questions || questions.length === 0) {
    container.innerHTML = "<p>No questions yet.</p>";
    return;
  }

  let html = "";

  for (const q of questions) {
    html += `
      <div style="border:1px solid #ccc; padding:12px; margin-bottom:12px; background:white;">
        <h3>${q.questionText}</h3>
    `;

    if (isInstructor()) {
      for (const opt of q.options) {
        html += `
          <div>
            ${opt.optionText}
            ${opt.correctOption ? "✅" : ""}
          </div>
        `;
      }
    }

    if (isStudent()) {
      for (const opt of q.options) {
        html += `
          <div>
            <label>
              <input type="radio" name="question_${q.id}" value="${opt.id}" />
              ${opt.optionText}
            </label>
          </div>
        `;
      }
    }

    html += `</div>`;
  }

  if (isStudent()) {
    html += `<button onclick="submitQuiz()">Submit Quiz</button>`;
  }

  container.innerHTML = html;
}

async function createQuestion() {
  const body = {
    questionText: document.getElementById("questionText").value,
    option1: document.getElementById("option1").value,
    option2: document.getElementById("option2").value,
    option3: document.getElementById("option3").value,
    option4: document.getElementById("option4").value,
    correctOptionIndex: Number(document.getElementById("correctOptionIndex").value)
  };

  const res = await fetch("/api/quizzes/" + quizId + "/questions", {
    method: "POST",
    headers: {
      "Content-Type": "application/json"
    },
    body: JSON.stringify(body)
  });

  if (!res.ok) {
    const text = await res.text();
    alert("Error creating question: " + text);
    return;
  }

  document.getElementById("questionText").value = "";
  document.getElementById("option1").value = "";
  document.getElementById("option2").value = "";
  document.getElementById("option3").value = "";
  document.getElementById("option4").value = "";
  document.getElementById("correctOptionIndex").value = "";

  await loadQuiz();
}

async function submitQuiz() {
  const answers = [];

  for (const q of currentQuiz.questions) {
    const selected = document.querySelector(`input[name="question_${q.id}"]:checked`);
    if (selected) {
      answers.push({
        questionId: q.id,
        selectedOptionId: Number(selected.value)
      });
    }
  }

  const res = await fetch("/api/quizzes/" + quizId + "/submit", {
    method: "POST",
    headers: {
      "Content-Type": "application/json"
    },
    body: JSON.stringify({ answers: answers })
  });

  if (!res.ok) {
    const text = await res.text();
    alert("Quiz submission failed: " + text);
    return;
  }

  const result = await res.json();
  alert("Quiz submitted! Score: " + result.score + "/" + result.totalQuestions);
}

async function loadAttempts() {
  const res = await fetch("/api/quizzes/" + quizId + "/attempts");
  const container = document.getElementById("attemptsList");

  if (!res.ok) {
    container.innerHTML = "<p>Could not load attempts.</p>";
    return;
  }

  const attempts = await res.json();

  if (attempts.length === 0) {
    container.innerHTML = "<p>No attempts yet.</p>";
    return;
  }

  let html = "";
  for (const a of attempts) {
    html += `
      <div style="border:1px solid #ddd; padding:10px; margin-bottom:8px; background:#fafafa;">
        <strong>${a.studentEmail}</strong><br/>
        <small>Submitted at: ${a.submittedAt}</small><br/>
        <small>Score: ${a.score}/${a.totalQuestions}</small>
      </div>
    `;
  }

  container.innerHTML = html;
}

document.getElementById("createQuestionBtn").addEventListener("click", createQuestion);
document.getElementById("loadAttemptsBtn").addEventListener("click", loadAttempts);

async function init() {
  await loadMe();
  await loadQuiz();
}

init();
