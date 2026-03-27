const params = new URLSearchParams(window.location.search);
const quizId = params.get("quizId");

let currentUser = null;
let quizData = null;
let editingQuestionId = null;

async function safeText(res) {
  try {
    return await res.text();
  } catch (e) {
    return "";
  }
}

async function loadMe() {
  const res = await fetch("/api/auth/me");
  if (!res.ok) {
    location.href = "/login.html";
    return null;
  }

  currentUser = await res.json();
  return currentUser;
}

async function loadQuiz() {
  const res = await fetch("/api/quizzes/" + quizId);
  const container = document.getElementById("questionsList");
  const header = document.getElementById("quizHeader");

  if (!res.ok) {
    const text = await safeText(res);
    header.innerHTML = "<p>Could not load quiz: " + text + "</p>";
    container.innerHTML = "";
    return;
  }

  quizData = await res.json();

  header.innerHTML = `<h2>${quizData.title}</h2>`;
  document.getElementById("editQuizTitle").value = quizData.title;

  let html = "";

  if (!quizData.questions || quizData.questions.length === 0) {
    container.innerHTML = "<p>No questions yet.</p>";
    return;
  }

  for (const question of quizData.questions) {
    html += `<div class="course-box">`;
    html += `<h3>${question.questionText}</h3>`;
    html += `<ul>`;

    let optionIndex = 1;
    for (const option of question.options) {
      html += `<li>${optionIndex}. ${option.optionText}`;
      if (option.correctOption === true) {
        html += ` <strong>(Correct)</strong>`;
      }
      html += `</li>`;
      optionIndex++;
    }

    html += `</ul>`;

    if (currentUser.role === "INSTRUCTOR") {
      html += `
        <div class="actions-row">
          <button onclick="openQuestionEditModal(${question.id})">Edit Question</button>
          <button class="danger" onclick="deleteQuestion(${question.id})">Delete Question</button>
        </div>
      `;
    } else if (currentUser.role === "STUDENT") {
      for (const option of question.options) {
        html += `
          <label>
            <input type="radio" name="question_${question.id}" value="${option.id}" />
            ${option.optionText}
          </label><br/>
        `;
      }
    }

    html += `</div>`;
  }

  container.innerHTML = html;

  if (currentUser.role === "INSTRUCTOR") {
    document.getElementById("quizEditSection").style.display = "block";
    document.getElementById("questionCreateSection").style.display = "block";
    document.getElementById("attemptsSection").style.display = "block";
  }

  if (currentUser.role === "STUDENT") {
    document.getElementById("studentSubmitSection").style.display = "block";
  }
}

async function saveQuizTitle() {
  const title = document.getElementById("editQuizTitle").value;

  const res = await fetch("/api/quizzes/" + quizId, {
    method: "PUT",
    headers: {
      "Content-Type": "application/json"
    },
    body: JSON.stringify({ title })
  });

  const text = await safeText(res);

  if (!res.ok) {
    alert("Could not update quiz: " + text);
    return;
  }

  await loadQuiz();
}

async function deleteQuiz() {
  const ok = confirm("Are you sure you want to delete this entire quiz?");
  if (!ok) return;

  const res = await fetch("/api/quizzes/" + quizId, {
    method: "DELETE"
  });

  const text = await safeText(res);

  if (!res.ok) {
    alert("Could not delete quiz: " + text);
    return;
  }

  alert("Quiz deleted successfully.");
  history.back();
}

async function addQuestion() {
  const questionText = document.getElementById("questionText").value;
  const option1 = document.getElementById("option1").value;
  const option2 = document.getElementById("option2").value;
  const option3 = document.getElementById("option3").value;
  const option4 = document.getElementById("option4").value;
  const correctOptionIndex = Number(document.getElementById("correctOptionIndex").value);

  const res = await fetch("/api/quizzes/" + quizId + "/questions", {
    method: "POST",
    headers: {
      "Content-Type": "application/json"
    },
    body: JSON.stringify({
      questionText,
      option1,
      option2,
      option3,
      option4,
      correctOptionIndex
    })
  });

  const text = await safeText(res);

  if (!res.ok) {
    alert("Could not add question: " + text);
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

function openQuestionEditModal(questionId) {
  const question = quizData.questions.find(q => q.id === questionId);
  if (!question) {
    alert("Question not found.");
    return;
  }

  editingQuestionId = questionId;

  document.getElementById("editQuestionText").value = question.questionText;
  document.getElementById("editOption1").value = question.options[0]?.optionText || "";
  document.getElementById("editOption2").value = question.options[1]?.optionText || "";
  document.getElementById("editOption3").value = question.options[2]?.optionText || "";
  document.getElementById("editOption4").value = question.options[3]?.optionText || "";

  let correctIndex = 1;
  for (let i = 0; i < question.options.length; i++) {
    if (question.options[i].correctOption === true) {
      correctIndex = i + 1;
      break;
    }
  }

  document.getElementById("editCorrectOptionIndex").value = correctIndex;
  document.getElementById("editQuestionModal").style.display = "flex";
}

function closeQuestionEditModal() {
  editingQuestionId = null;
  document.getElementById("editQuestionModal").style.display = "none";
}

async function saveQuestionEdit() {
  if (!editingQuestionId) return;

  const questionText = document.getElementById("editQuestionText").value;
  const option1 = document.getElementById("editOption1").value;
  const option2 = document.getElementById("editOption2").value;
  const option3 = document.getElementById("editOption3").value;
  const option4 = document.getElementById("editOption4").value;
  const correctOptionIndex = Number(document.getElementById("editCorrectOptionIndex").value);

  const res = await fetch("/api/quizzes/questions/" + editingQuestionId, {
    method: "PUT",
    headers: {
      "Content-Type": "application/json"
    },
    body: JSON.stringify({
      questionText,
      option1,
      option2,
      option3,
      option4,
      correctOptionIndex
    })
  });

  const text = await safeText(res);

  if (!res.ok) {
    alert("Could not update question: " + text);
    return;
  }

  closeQuestionEditModal();
  await loadQuiz();
}

async function deleteQuestion(questionId) {
  const ok = confirm("Are you sure you want to delete this question?");
  if (!ok) return;

  const res = await fetch("/api/quizzes/questions/" + questionId, {
    method: "DELETE"
  });

  const text = await safeText(res);

  if (!res.ok) {
    alert("Could not delete question: " + text);
    return;
  }

  await loadQuiz();
}

async function submitQuiz() {
  if (!quizData || !quizData.questions) return;

  const answers = [];

  for (const question of quizData.questions) {
    const checked = document.querySelector(`input[name="question_${question.id}"]:checked`);
    if (checked) {
      answers.push({
        questionId: question.id,
        selectedOptionId: Number(checked.value)
      });
    }
  }

  const res = await fetch("/api/quizzes/" + quizId + "/submit", {
    method: "POST",
    headers: {
      "Content-Type": "application/json"
    },
    body: JSON.stringify({ answers })
  });

  const text = await safeText(res);

  if (!res.ok) {
    alert("Could not submit quiz: " + text);
    return;
  }

  const data = JSON.parse(text);
  alert("Quiz submitted. Score: " + data.score + "/" + data.totalQuestions);
}

async function loadAttempts() {
  const res = await fetch("/api/quizzes/" + quizId + "/attempts");
  const container = document.getElementById("attemptsList");

  if (!res.ok) {
    const text = await safeText(res);
    container.innerHTML = "<p>Could not load attempts: " + text + "</p>";
    return;
  }

  const attempts = await res.json();

  if (!attempts || attempts.length === 0) {
    container.innerHTML = "<p>No attempts yet.</p>";
    return;
  }

  let html = "";
  for (const a of attempts) {
    const percent = a.totalQuestions > 0
      ? Math.round((a.score * 10000.0 / a.totalQuestions)) / 100
      : 0;

    html += `
      <div class="course-box">
        <p><strong>Student:</strong> ${a.studentEmail}</p>
        <p><strong>Score:</strong> ${percent}/100</p>
        <p><strong>Submitted at:</strong> ${a.submittedAt}</p>
      </div>
    `;
  }

  container.innerHTML = html;
}

document.getElementById("saveQuizTitleBtn").addEventListener("click", saveQuizTitle);
document.getElementById("deleteQuizBtn").addEventListener("click", deleteQuiz);
document.getElementById("addQuestionBtn").addEventListener("click", addQuestion);
document.getElementById("submitQuizBtn").addEventListener("click", submitQuiz);
document.getElementById("loadAttemptsBtn").addEventListener("click", loadAttempts);
document.getElementById("saveQuestionEditBtn").addEventListener("click", saveQuestionEdit);
document.getElementById("closeQuestionEditBtn").addEventListener("click", closeQuestionEditModal);

async function init() {
  await loadMe();
  await loadQuiz();
}

init();
