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

  const me = await res.json();
  currentUser = me;

  document.getElementById("me").innerText =
    "Logged in as: " + me.fullName + " (" + me.email + ") role=" + me.role;

  return me;
}

async function loadMyCourses() {
  const res = await fetch("/api/enrollments/my-courses");
  if (!res.ok) {
    document.getElementById("myCoursesList").innerText = "Could not load my courses.";
    return;
  }

  const courses = await res.json();
  const container = document.getElementById("myCoursesList");

  if (courses.length === 0) {
    container.innerHTML = "<p>No courses found.</p>";
    return;
  }

  let html = "";
  for (const c of courses) {
    html += `
      <div class="course-box">
        <h3><a href="/course-details.html?courseId=${c.id}">${c.title}</a></h3>
        <p>${c.description ?? ""}</p>
        <p class="small-text">Created by: ${c.createdByEmail}</p>
        <p class="small-text">Created at: ${c.createdAt ?? ""}</p>
        ${
          currentUser && currentUser.role === "STUDENT"
            ? `<div class="actions-row"><button class="danger" onclick="unenroll(${c.id})">${tr("button_unenroll")}</button></div>`
            : ""
        }
      </div>
    `;
  }

  container.innerHTML = html;
}

async function unenroll(courseId) {
  const ok = confirm("Are you sure you want to unenroll from this course?");
  if (!ok) return;

  const res = await fetch("/api/enrollments/" + courseId, {
    method: "DELETE"
  });

  const text = await res.text();

  if (!res.ok) {
    alert("Could not unenroll: " + text);
    return;
  }

  alert(text || "Unenrolled successfully");
  await loadMyCourses();
}

window.addEventListener("app-language-changed", () => {
  loadMyCourses();
});

async function init() {
  await loadMe();
  await loadMyCourses();
}

init();
