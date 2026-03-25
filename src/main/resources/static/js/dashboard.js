let currentUser = null;

function tr(key) {
  return window.appI18n ? window.appI18n.t(key) : key;
}

async function loadMe() {
  const res = await fetch("/api/auth/me");

  if (!res.ok) {
    location.href = "/login.html";
    return null;
  }

  currentUser = await res.json();

  document.getElementById("who").innerHTML = `
    <strong>${tr("user_name")}:</strong> ${currentUser.fullName}<br/>
    <strong>${tr("user_email")}:</strong> ${currentUser.email}<br/>
    <strong>${tr("user_role")}:</strong> ${currentUser.role}
  `;

  if (currentUser.role === "ADMIN") {
    document.getElementById("adminNavLink").classList.remove("hidden");
    document.getElementById("adminQuickLink").classList.remove("hidden");
  }

  return currentUser;
}

async function loadStats() {
  try {
    const coursesRes = await fetch("/api/courses");
    const courses = coursesRes.ok ? await coursesRes.json() : [];
    document.getElementById("statCourses").innerText = courses.length;

    let lessonsCount = 0;
    let assignmentsCount = 0;
    let quizzesCount = 0;

    for (const course of courses) {
      try {
        const lessonsRes = await fetch("/api/lessons/course/" + course.id);
        if (lessonsRes.ok) {
          const lessons = await lessonsRes.json();
          lessonsCount += lessons.length;
        }
      } catch (e) {}

      try {
        const assignmentsRes = await fetch("/api/assignments/course/" + course.id);
        if (assignmentsRes.ok) {
          const assignments = await assignmentsRes.json();
          assignmentsCount += assignments.length;
        }
      } catch (e) {}

      try {
        const quizzesRes = await fetch("/api/quizzes/course/" + course.id);
        if (quizzesRes.ok) {
          const quizzes = await quizzesRes.json();
          quizzesCount += quizzes.length;
        }
      } catch (e) {}
    }

    document.getElementById("statLessons").innerText = lessonsCount;
    document.getElementById("statAssignments").innerText = assignmentsCount;
    document.getElementById("statQuizzes").innerText = quizzesCount;
    document.getElementById("statsRoleText").innerText = currentUser
      ? `Current role: ${currentUser.role}`
      : "";
  } catch (e) {
    document.getElementById("statsRoleText").innerText = tr("system_error");
  }
}

async function logout() {
  await fetch("/api/auth/logout", { method: "POST" });
  location.href = "/login.html?logout=true";
}

document.getElementById("logoutBtn").addEventListener("click", logout);

window.addEventListener("app-language-changed", async () => {
  await loadMe();
});

async function init() {
  await loadMe();
  await loadStats();
}

init();
