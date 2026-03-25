let currentUser = null;

async function loadMe() {
  const res = await fetch("/api/auth/me");

  if (!res.ok) {
    location.href = "/login.html";
    return;
  }

  const me = await res.json();
  currentUser = me;

  document.getElementById("activityInfo").innerText =
    "Logged in as: " + me.fullName + " (" + me.email + ") role=" + me.role;

  if (me.role === "ADMIN") {
    document.getElementById("adminNavLink").classList.remove("hidden");
    document.getElementById("adminActivityActions").classList.remove("hidden");
  }
}

async function loadMyActivity() {
  document.getElementById("feedTitle").innerText = "My Recent Activity";

  const res = await fetch("/api/activity/me");
  const container = document.getElementById("activityList");

  if (!res.ok) {
    container.innerHTML = "<p>Could not load activity.</p>";
    return;
  }

  const logs = await res.json();
  renderLogs(logs);
}

async function loadAllActivity() {
  document.getElementById("feedTitle").innerText = "All Recent Activity";

  const res = await fetch("/api/activity/all");
  const container = document.getElementById("activityList");

  if (!res.ok) {
    const text = await res.text();
    container.innerHTML = "<p>Could not load all activity: " + text + "</p>";
    return;
  }

  const logs = await res.json();
  renderLogs(logs);
}

function renderLogs(logs) {
  const container = document.getElementById("activityList");

  if (!logs || logs.length === 0) {
    container.innerHTML = "<p>No activity found.</p>";
    return;
  }

  let html = "";

  for (const log of logs) {
    html += `
      <div class="course-box">
        <h3>${log.activityType}</h3>
        <p>${log.message}</p>
        <p class="small-text">Actor: ${log.actorEmail} (${log.actorRole})</p>
        <p class="small-text">Course: ${log.courseTitle ?? "-"}</p>
        <p class="small-text">Created at: ${log.createdAt}</p>
      </div>
    `;
  }

  container.innerHTML = html;
}

document.getElementById("myActivityBtn").addEventListener("click", loadMyActivity);
document.getElementById("allActivityBtn").addEventListener("click", loadAllActivity);

async function init() {
  await loadMe();
  await loadMyActivity();
}

init();
