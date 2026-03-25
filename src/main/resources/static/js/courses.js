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

  if (me.role !== "INSTRUCTOR") {
    document.getElementById("createSection").style.display = "none";
  }

  return me;
}

function buildCoursesUrl() {
  const title = document.getElementById("searchTitle").value.trim();
  const createdBy = document.getElementById("searchCreator").value.trim();
  const sort = document.getElementById("sortSelect").value;

  const params = new URLSearchParams();

  if (title) params.append("title", title);
  if (createdBy) params.append("createdBy", createdBy);
  if (sort) params.append("sort", sort);

  const queryString = params.toString();
  return queryString ? "/api/courses?" + queryString : "/api/courses";
}

async function loadCourses() {
  const url = buildCoursesUrl();
  const res = await fetch(url);

  if (!res.ok) {
    const text = await res.text();
    document.getElementById("coursesList").innerText = "Could not load courses: " + text;
    return;
  }

  const courses = await res.json();
  const list = document.getElementById("coursesList");

  if (courses.length === 0) {
    list.innerHTML = "<p>No courses found.</p>";
    return;
  }

  let html = "";

  for (const c of courses) {
    html += `
      <div class="course-box">
        <h3>
          <a href="/course-details.html?courseId=${c.id}">${c.title}</a>
        </h3>
        <p>${c.description ?? ""}</p>
        <p class="small-text">Created by: ${c.createdByEmail}</p>
        <p class="small-text">Created at: ${c.createdAt ?? ""}</p>
        ${
          currentUser && currentUser.role === "STUDENT"
            ? `<div class="actions-row"><button onclick="enrollInCourse(${c.id})">Enroll</button></div>`
            : ""
        }
      </div>
    `;
  }

  list.innerHTML = html;
}

async function createCourse() {
  const title = document.getElementById("title").value;
  const description = document.getElementById("description").value;

  const res = await fetch("/api/courses", {
    method: "POST",
    headers: {
      "Content-Type": "application/json"
    },
    body: JSON.stringify({
      title: title,
      description: description
    })
  });

  const text = await res.text();

  if (!res.ok) {
    alert("Error creating course: " + text);
    return;
  }

  document.getElementById("title").value = "";
  document.getElementById("description").value = "";

  await loadCourses();
}

async function enrollInCourse(courseId) {
  const res = await fetch("/api/enrollments/" + courseId, {
    method: "POST"
  });

  const text = await res.text();

  if (!res.ok) {
    alert("Enrollment failed: " + text);
    return;
  }

  alert("Enrollment successful!");
}

function clearFilters() {
  document.getElementById("searchTitle").value = "";
  document.getElementById("searchCreator").value = "";
  document.getElementById("sortSelect").value = "newest";
  loadCourses();
}

document.getElementById("createBtn").addEventListener("click", createCourse);
document.getElementById("searchBtn").addEventListener("click", loadCourses);
document.getElementById("clearBtn").addEventListener("click", clearFilters);

window.addEventListener("app-language-changed", () => {
  loadCourses();
});

async function init() {
  await loadMe();
  await loadCourses();
}

init();
