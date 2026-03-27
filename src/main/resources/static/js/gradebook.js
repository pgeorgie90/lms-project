let currentUser = null;

async function loadMe() {
  const res = await fetch("/api/auth/me");
  if (!res.ok) {
    location.href = "/login.html";
    return null;
  }

  currentUser = await res.json();

  document.getElementById("me").innerHTML =
    "<strong>Name:</strong> " + currentUser.fullName + "<br/>" +
    "<strong>Email:</strong> " + currentUser.email + "<br/>" +
    "<strong>Role:</strong> " + currentUser.role;

  return currentUser;
}

async function loadInstructorCourses() {
  const res = await fetch("/api/enrollments/my-courses");
  if (!res.ok) {
    return;
  }

  const courses = await res.json();
  const select = document.getElementById("courseSelect");
  select.innerHTML = "";

  for (const c of courses) {
    select.innerHTML += `<option value="${c.id}">${c.title}</option>`;
  }
}

async function loadCourseGradebook() {
  const courseId = document.getElementById("courseSelect").value;
  if (!courseId) return;

  const res = await fetch("/api/gradebook/course/" + courseId);
  const container = document.getElementById("instructorGradebookTable");

  if (!res.ok) {
    container.innerHTML = "<p>Could not load gradebook.</p>";
    return;
  }

  const data = await res.json();
  document.getElementById("courseGradebookTitle").innerText = "Course Gradebook - " + data.courseTitle;

  let html = "<table><thead><tr>";
  html += "<th>Student</th>";

  for (const title of data.assignmentTitles) {
    html += `<th>Assignment: ${title}</th>`;
  }

  for (const title of data.quizTitles) {
    html += `<th>Quiz: ${title}</th>`;
  }

  html += "<th>Average Assignments</th>";
  html += "<th>Average Quizzes</th>";
  html += "</tr></thead><tbody>";

  for (const student of data.students) {
    html += "<tr>";
    html += `<td>${student.studentFullName}<br/><small>${student.studentEmail}</small></td>`;

    for (const title of data.assignmentTitles) {
      html += `<td>${student.assignmentGrades[title] ?? "-"}</td>`;
    }

    for (const title of data.quizTitles) {
      html += `<td>${student.quizScores[title] ?? "-"}</td>`;
    }

    html += `<td>${student.averageAssignments != null ? student.averageAssignments + "/100" : "-"}</td>`;
    html += `<td>${student.averageQuizzes != null ? student.averageQuizzes + "/100" : "-"}</td>`;
    html += "</tr>";
  }

  html += "</tbody></table>";
  container.innerHTML = html;
}

async function exportCoursePdf() {
  const courseId = document.getElementById("courseSelect").value;
  if (!courseId) {
    alert("Please select a course first.");
    return;
  }

  window.open("/api/gradebook/course/" + courseId + "/export-pdf", "_blank");
}

async function loadStudentGrades() {
  const res = await fetch("/api/gradebook/me");
  const container = document.getElementById("studentGradesList");

  if (!res.ok) {
    container.innerHTML = "<p>Could not load your grades.</p>";
    return;
  }

  const data = await res.json();

  if (data.length === 0) {
    container.innerHTML = "<p>No grades available yet.</p>";
    return;
  }

  let html = "";

  for (const course of data) {
    html += `<div class="course-box">`;
    html += `<h3>${course.courseTitle}</h3>`;

    html += `<h4>Assignments</h4>`;
    html += `<ul>`;
    for (const key in course.assignmentGrades) {
      html += `<li>${key}: ${course.assignmentGrades[key]}</li>`;
    }
    html += `</ul>`;

    html += `<h4>Quizzes</h4>`;
    html += `<ul>`;
    for (const key in course.quizScores) {
      html += `<li>${key}: ${course.quizScores[key]}</li>`;
    }
    html += `</ul>`;

    html += `<p><strong>Average Assignments:</strong> ${course.averageAssignments != null ? course.averageAssignments + "/100" : "-"}</p>`;
    html += `<p><strong>Average Quizzes:</strong> ${course.averageQuizzes != null ? course.averageQuizzes + "/100" : "-"}</p>`;
    html += `</div>`;
  }

  container.innerHTML = html;
}

document.getElementById("loadCourseGradebookBtn").addEventListener("click", loadCourseGradebook);
document.getElementById("exportCoursePdfBtn").addEventListener("click", exportCoursePdf);

window.addEventListener("app-language-changed", () => {
  if (currentUser && currentUser.role === "INSTRUCTOR") {
    loadCourseGradebook();
  }
  if (currentUser && currentUser.role === "STUDENT") {
    loadStudentGrades();
  }
});

async function init() {
  await loadMe();

  if (currentUser.role === "INSTRUCTOR") {
    document.getElementById("instructorControls").style.display = "block";
    document.getElementById("instructorArea").style.display = "block";
    await loadInstructorCourses();
  } else if (currentUser.role === "STUDENT") {
    document.getElementById("studentArea").style.display = "block";
    await loadStudentGrades();
  } else {
    document.getElementById("studentArea").style.display = "block";
    document.getElementById("studentGradesList").innerHTML =
      "<p>Gradebook is mainly available for instructors and students.</p>";
  }
}

init();
