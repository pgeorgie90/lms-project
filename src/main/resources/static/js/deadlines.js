let currentUser = null;

async function loadMe() {
  const res = await fetch("/api/auth/me");
  if (!res.ok) {
    location.href = "/login.html";
    return null;
  }

  currentUser = await res.json();

  document.getElementById("me").innerText =
    "Logged in as: " + currentUser.fullName + " (" + currentUser.email + ") role=" + currentUser.role;

  return currentUser;
}

async function loadDeadlines() {
  const res = await fetch("/api/deadlines/me");
  const container = document.getElementById("deadlinesTable");

  if (!res.ok) {
    container.innerHTML = "<p>Could not load deadlines.</p>";
    return;
  }

  const data = await res.json();

  if (data.length === 0) {
    container.innerHTML = "<p>No deadlines found.</p>";
    return;
  }

  let html = "<table><thead><tr>";
  html += "<th>Course</th>";
  html += "<th>Assignment</th>";
  html += "<th>Due Date</th>";
  html += "<th>Status</th>";
  html += "<th>Days Left</th>";
  html += "</tr></thead><tbody>";

  for (const row of data) {
    html += "<tr>";
    html += `<td>${row.courseTitle}</td>`;
    html += `<td>${row.assignmentTitle}</td>`;
    html += `<td>${row.dueDate ?? "-"}</td>`;
    html += `<td>${row.status}</td>`;
    html += `<td>${row.daysLeft}</td>`;
    html += "</tr>";
  }

  html += "</tbody></table>";
  container.innerHTML = html;
}

window.addEventListener("app-language-changed", () => {
  loadDeadlines();
});

async function init() {
  await loadMe();
  await loadDeadlines();
}

init();
