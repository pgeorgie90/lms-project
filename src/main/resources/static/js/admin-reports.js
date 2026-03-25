async function loadStats() {
  const res = await fetch("/api/admin/stats");
  if (!res.ok) {
    document.body.innerHTML += "<p>Could not load admin statistics.</p>";
    return;
  }

  const data = await res.json();

  document.getElementById("totalUsers").innerText = data.totalUsers;
  document.getElementById("totalStudents").innerText = data.totalStudents;
  document.getElementById("totalInstructors").innerText = data.totalInstructors;
  document.getElementById("totalAdmins").innerText = data.totalAdmins;
  document.getElementById("totalCourses").innerText = data.totalCourses;
  document.getElementById("totalLessons").innerText = data.totalLessons;
  document.getElementById("totalAssignments").innerText = data.totalAssignments;
  document.getElementById("totalQuizzes").innerText = data.totalQuizzes;
  document.getElementById("totalEnrollments").innerText = data.totalEnrollments;
  document.getElementById("totalSubmissions").innerText = data.totalSubmissions;

  document.getElementById("avgSubmissionGrade").innerText = data.averageSubmissionGrade ?? "-";
  document.getElementById("avgQuizPercent").innerText = data.averageQuizPercent ?? "-";

  renderSimpleTable("topInstructors", "Instructor", data.topInstructorsByCourses);
  renderSimpleTable("topCourses", "Course", data.topCoursesByEnrollments);
}

function renderSimpleTable(containerId, firstColumnTitle, rows) {
  const container = document.getElementById(containerId);

  if (!rows || rows.length === 0) {
    container.innerHTML = "<p>No data available.</p>";
    return;
  }

  let html = "<table><thead><tr>";
  html += `<th>${firstColumnTitle}</th>`;
  html += "<th>Value</th>";
  html += "</tr></thead><tbody>";

  for (const row of rows) {
    html += "<tr>";
    html += `<td>${row.label}</td>`;
    html += `<td>${row.value}</td>`;
    html += "</tr>";
  }

  html += "</tbody></table>";
  container.innerHTML = html;
}

loadStats();
