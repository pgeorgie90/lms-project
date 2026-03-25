const params = new URLSearchParams(window.location.search);
const courseId = params.get("courseId");

let currentUser = null;
let currentCourse = null;

let announcementsData = [];
let lessonsData = [];
let assignmentsData = [];

let editingLessonId = null;
let editingAnnouncementId = null;
let editingAssignmentId = null;

function tr(key) {
  return window.appI18n ? window.appI18n.t(key) : key;
}

async function safeText(res) {
  try {
    return await res.text();
  } catch (e) {
    return "";
  }
}

async function safeJsonOrNull(res) {
  const text = await safeText(res);
  if (!text || text.trim() === "") {
    return null;
  }

  try {
    return JSON.parse(text);
  } catch (e) {
    return null;
  }
}

function isPastDueDate(dueDateString) {
  if (!dueDateString) return false;

  const today = new Date();
  const todayOnly = new Date(today.getFullYear(), today.getMonth(), today.getDate());

  const due = new Date(dueDateString + "T00:00:00");
  return due < todayOnly;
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

async function loadCourse() {
  const res = await fetch("/api/courses/" + courseId);
  if (!res.ok) {
    document.getElementById("courseInfo").innerHTML = "<p>Course not found.</p>";
    return;
  }

  currentCourse = await res.json();

  const ownerActions = isOwnerInstructor()
    ? `
      <div class="actions-row" style="margin-top:12px;">
        <button class="danger" onclick="deleteCourse()">${tr("button_delete_course")}</button>
      </div>
    `
    : "";

  document.getElementById("courseInfo").innerHTML = `
    <h2>${currentCourse.title}</h2>
    <p>${currentCourse.description ?? ""}</p>
    <p class="small-text">Created by: ${currentCourse.createdByEmail}</p>
    ${ownerActions}
  `;
}

function isOwnerInstructor() {
  return (
    currentUser &&
    currentUser.role === "INSTRUCTOR" &&
    currentCourse &&
    currentCourse.createdByEmail === currentUser.email
  );
}

function updateCreateSectionsVisibility() {
  const announcementSection = document.getElementById("announcementCreateSection");
  const lessonSection = document.getElementById("lessonCreateSection");
  const assignmentSection = document.getElementById("assignmentCreateSection");
  const quizSection = document.getElementById("quizCreateSection");

  if (isOwnerInstructor()) {
    announcementSection.style.display = "block";
    lessonSection.style.display = "block";
    assignmentSection.style.display = "block";
    quizSection.style.display = "block";
  } else {
    announcementSection.style.display = "none";
    lessonSection.style.display = "none";
    assignmentSection.style.display = "none";
    quizSection.style.display = "none";
  }
}

/* -------------------- ANNOUNCEMENTS -------------------- */

async function loadAnnouncements() {
  const container = document.getElementById("announcementsList");
  container.innerHTML = "<p>Loading announcements...</p>";

  try {
    const res = await fetch("/api/announcements/course/" + courseId);

    if (!res.ok) {
      const text = await safeText(res);
      container.innerHTML = "<p>Could not load announcements: " + text + "</p>";
      return;
    }

    announcementsData = await res.json();

    if (!announcementsData || announcementsData.length === 0) {
      container.innerHTML = "<p>No announcements yet.</p>";
      return;
    }

    let html = "";

    for (const a of announcementsData) {
      html += `
        <div class="course-box">
          <h3>${a.title}</h3>
          <p>${a.content}</p>
          <p class="small-text">Created by: ${a.createdByEmail}</p>
          <p class="small-text">Created at: ${a.createdAt}</p>
          ${
            isOwnerInstructor()
              ? `
                <div class="actions-row">
                  <button onclick="openAnnouncementEditModal(${a.id})">${tr("button_edit_announcement")}</button>
                  <button class="danger" onclick="deleteAnnouncement(${a.id})">${tr("button_delete_announcement")}</button>
                </div>
              `
              : ""
          }
        </div>
      `;
    }

    container.innerHTML = html;
  } catch (e) {
    container.innerHTML = "<p>Could not load announcements.</p>";
  }
}

async function createAnnouncement() {
  const title = document.getElementById("announcementTitle").value;
  const content = document.getElementById("announcementContent").value;

  const res = await fetch("/api/announcements/course/" + courseId, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ title, content })
  });

  const text = await safeText(res);

  if (!res.ok) {
    alert("Error creating announcement: " + text);
    return;
  }

  document.getElementById("announcementTitle").value = "";
  document.getElementById("announcementContent").value = "";
  await loadAnnouncements();
}

function openAnnouncementEditModal(announcementId) {
  const announcement = announcementsData.find(a => a.id === announcementId);
  if (!announcement) {
    alert("Announcement not found.");
    return;
  }

  editingAnnouncementId = announcementId;

  document.getElementById("editAnnouncementTitle").value = announcement.title ?? "";
  document.getElementById("editAnnouncementContent").value = announcement.content ?? "";

  document.getElementById("announcementEditModal").style.display = "flex";
}

function closeAnnouncementEditModal() {
  editingAnnouncementId = null;
  document.getElementById("announcementEditModal").style.display = "none";
}

async function saveAnnouncementEdit() {
  if (!editingAnnouncementId) return;

  const title = document.getElementById("editAnnouncementTitle").value;
  const content = document.getElementById("editAnnouncementContent").value;

  const res = await fetch("/api/announcements/" + editingAnnouncementId, {
    method: "PUT",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ title, content })
  });

  const text = await safeText(res);

  if (!res.ok) {
    alert("Error updating announcement: " + text);
    return;
  }

  closeAnnouncementEditModal();
  await loadAnnouncements();
}

async function deleteAnnouncement(announcementId) {
  const ok = confirm("Are you sure you want to delete this announcement?");
  if (!ok) return;

  const res = await fetch("/api/announcements/" + announcementId, {
    method: "DELETE"
  });

  const text = await safeText(res);

  if (!res.ok) {
    alert("Error deleting announcement: " + text);
    return;
  }

  await loadAnnouncements();
}

/* -------------------- LESSONS -------------------- */

async function loadLessons() {
  const list = document.getElementById("lessonsList");
  list.innerHTML = "<p>Loading lessons...</p>";

  try {
    const res = await fetch("/api/lessons/course/" + courseId);

    if (!res.ok) {
      const text = await safeText(res);
      list.innerHTML = "<p>Could not load lessons: " + text + "</p>";
      return;
    }

    lessonsData = await res.json();

    if (!lessonsData || lessonsData.length === 0) {
      list.innerHTML = "<p>No lessons yet.</p>";
      return;
    }

    let html = "";
    for (const l of lessonsData) {
      html += `
        <div class="lesson-box">
          <h3>${l.title}</h3>
          <p>${l.content ?? ""}</p>
          ${
            l.originalFileName
              ? `<div class="actions-row"><a href="/api/lessons/${l.id}/download">${tr("button_download_lesson_file")}: ${l.originalFileName}</a></div>`
              : `<div class="small-text">${tr("text_no_file")}</div>`
          }
          ${
            isOwnerInstructor()
              ? `
                <div class="actions-row">
                  <button onclick="openLessonEditModal(${l.id})">${tr("button_edit_lesson")}</button>
                  <button class="danger" onclick="deleteLesson(${l.id})">${tr("button_delete_lesson")}</button>
                </div>
              `
              : ""
          }
        </div>
      `;
    }

    list.innerHTML = html;
  } catch (e) {
    list.innerHTML = "<p>Could not load lessons.</p>";
  }
}

async function createLesson() {
  const title = document.getElementById("lessonTitle").value;
  const content = document.getElementById("lessonContent").value;
  const fileInput = document.getElementById("lessonFile");

  const formData = new FormData();
  formData.append("title", title);
  formData.append("content", content);

  if (fileInput.files.length > 0) {
    formData.append("file", fileInput.files[0]);
  }

  const res = await fetch("/api/lessons/course/" + courseId, {
    method: "POST",
    body: formData
  });

  const text = await safeText(res);

  if (!res.ok) {
    alert("Error creating lesson: " + text);
    return;
  }

  document.getElementById("lessonTitle").value = "";
  document.getElementById("lessonContent").value = "";
  document.getElementById("lessonFile").value = "";

  await loadLessons();
}

function openLessonEditModal(lessonId) {
  const lesson = lessonsData.find(l => l.id === lessonId);
  if (!lesson) {
    alert("Lesson not found.");
    return;
  }

  editingLessonId = lessonId;

  document.getElementById("editLessonTitle").value = lesson.title ?? "";
  document.getElementById("editLessonContent").value = lesson.content ?? "";
  document.getElementById("editLessonFile").value = "";
  document.getElementById("removeLessonFileCheckbox").checked = false;

  const fileArea = document.getElementById("currentLessonFileArea");
  if (lesson.originalFileName) {
    fileArea.innerHTML = `
      <strong>${tr("modal_current_file")}:</strong>
      <a href="/api/lessons/${lesson.id}/download">${lesson.originalFileName}</a>
    `;
  } else {
    fileArea.innerHTML = `
      <strong>${tr("modal_current_file")}:</strong> ${tr("text_no_file")}
    `;
  }

  document.getElementById("lessonEditModal").style.display = "flex";
}

function closeLessonEditModal() {
  editingLessonId = null;
  document.getElementById("lessonEditModal").style.display = "none";
}

async function saveLessonEdit() {
  if (!editingLessonId) return;

  const formData = new FormData();
  formData.append("title", document.getElementById("editLessonTitle").value);
  formData.append("content", document.getElementById("editLessonContent").value);
  formData.append("removeFile", document.getElementById("removeLessonFileCheckbox").checked);

  const fileInput = document.getElementById("editLessonFile");
  if (fileInput.files.length > 0) {
    formData.append("file", fileInput.files[0]);
  }

  const res = await fetch("/api/lessons/" + editingLessonId, {
    method: "PUT",
    body: formData
  });

  const text = await safeText(res);

  if (!res.ok) {
    alert("Error updating lesson: " + text);
    return;
  }

  closeLessonEditModal();
  await loadLessons();
}

async function deleteLesson(lessonId) {
  const ok = confirm("Are you sure you want to delete this lesson?");
  if (!ok) return;

  const res = await fetch("/api/lessons/" + lessonId, {
    method: "DELETE"
  });

  const text = await safeText(res);

  if (!res.ok) {
    alert("Error deleting lesson: " + text);
    return;
  }

  await loadLessons();
}

/* -------------------- ASSIGNMENTS -------------------- */

async function loadAssignments() {
  const list = document.getElementById("assignmentsList");
  list.innerHTML = "<p>Loading assignments...</p>";

  try {
    const res = await fetch("/api/assignments/course/" + courseId);

    if (!res.ok) {
      const text = await safeText(res);
      list.innerHTML = "<p>Could not load assignments: " + text + "</p>";
      return;
    }

    assignmentsData = await res.json();

    if (!assignmentsData || assignmentsData.length === 0) {
      list.innerHTML = "<p>No assignments yet.</p>";
      return;
    }

    let html = "";

    for (const a of assignmentsData) {
      let studentSubmissionHtml = "";
      const isClosed = isPastDueDate(a.dueDate);

      if (currentUser && currentUser.role === "STUDENT") {
        try {
          const mySubmissionRes = await fetch("/api/assignments/" + a.id + "/my-submission");

          if (mySubmissionRes.ok) {
            const mySubmission = await safeJsonOrNull(mySubmissionRes);

            if (mySubmission) {
              studentSubmissionHtml = `
                <div class="submission-box" style="margin-top:12px;">
                  <strong>Your latest submission</strong>
                  <p>${mySubmission.submissionText ?? ""}</p>
                  <small>Submitted at: ${mySubmission.submittedAt}</small><br/>
                  <small>Grade: ${mySubmission.grade !== null && mySubmission.grade !== undefined ? mySubmission.grade : "Not graded yet"}</small><br/>
                  <small>Feedback: ${mySubmission.feedback ? mySubmission.feedback : "No feedback yet"}</small><br/>
                  ${
                    mySubmission.originalFileName
                      ? `<div class="actions-row"><a href="/api/assignments/submissions/${mySubmission.id}/download">Download My File: ${mySubmission.originalFileName}</a></div>`
                      : ""
                  }
                </div>
              `;

              if (!isClosed) {
                studentSubmissionHtml += `
                  <div style="margin-top:12px;">
                    <label>Update submission text</label><br/>
                    <textarea id="submissionText_${a.id}" rows="4" cols="60" placeholder="Write your submission here...">${mySubmission.submissionText ?? ""}</textarea><br/><br/>

                    <label>Replace file</label><br/>
                    <input id="submissionFile_${a.id}" type="file" /><br/><br/>

                    <button onclick="submitAssignment(${a.id})">${tr("button_submit_assignment")}</button>
                  </div>
                `;
              } else {
                studentSubmissionHtml += `
                  <div style="margin-top:12px;" class="small-text">
                    Deadline has passed. Resubmission is closed.
                  </div>
                `;
              }
            } else {
              if (!isClosed) {
                studentSubmissionHtml = `
                  <div style="margin-top:12px;">
                    <label>Submission text</label><br/>
                    <textarea id="submissionText_${a.id}" rows="4" cols="60" placeholder="Write your submission here..."></textarea><br/><br/>

                    <label>Upload file</label><br/>
                    <input id="submissionFile_${a.id}" type="file" /><br/><br/>

                    <button onclick="submitAssignment(${a.id})">${tr("button_submit_assignment")}</button>
                  </div>
                `;
              } else {
                studentSubmissionHtml = `
                  <div style="margin-top:12px;" class="small-text">
                    Deadline has passed. Submission is closed.
                  </div>
                `;
              }
            }
          } else {
            if (!isClosed) {
              studentSubmissionHtml = `
                <div style="margin-top:12px;">
                  <label>Submission text</label><br/>
                  <textarea id="submissionText_${a.id}" rows="4" cols="60" placeholder="Write your submission here..."></textarea><br/><br/>

                  <label>Upload file</label><br/>
                  <input id="submissionFile_${a.id}" type="file" /><br/><br/>

                  <button onclick="submitAssignment(${a.id})">${tr("button_submit_assignment")}</button>
                </div>
              `;
            } else {
              studentSubmissionHtml = `
                <div style="margin-top:12px;" class="small-text">
                  Deadline has passed. Submission is closed.
                </div>
              `;
            }
          }
        } catch (e) {
          if (!isClosed) {
            studentSubmissionHtml = `
              <div style="margin-top:12px;">
                <label>Submission text</label><br/>
                <textarea id="submissionText_${a.id}" rows="4" cols="60" placeholder="Write your submission here..."></textarea><br/><br/>

                <label>Upload file</label><br/>
                <input id="submissionFile_${a.id}" type="file" /><br/><br/>

                <button onclick="submitAssignment(${a.id})">${tr("button_submit_assignment")}</button>
              </div>
            `;
          } else {
            studentSubmissionHtml = `
              <div style="margin-top:12px;" class="small-text">
                Deadline has passed. Submission is closed.
              </div>
            `;
          }
        }
      }

      html += `
        <div class="assignment-box">
          <h3>${a.title}</h3>
          <p>${a.description ?? ""}</p>
          <small>Due date: ${a.dueDate}</small>
          ${studentSubmissionHtml}
          ${
            isOwnerInstructor()
              ? `
                <div class="actions-row">
                  <button onclick="openAssignmentEditModal(${a.id})">${tr("button_edit_assignment")}</button>
                  <button class="danger" onclick="deleteAssignment(${a.id})">${tr("button_delete_assignment")}</button>
                  <button onclick="loadSubmissions(${a.id})">${tr("button_view_submissions")}</button>
                </div>
                <div id="submissions_${a.id}" style="margin-top:10px;"></div>
              `
              : ""
          }
        </div>
      `;
    }

    list.innerHTML = html;
  } catch (e) {
    list.innerHTML = "<p>Could not load assignments.</p>";
  }
}

async function createAssignment() {
  const title = document.getElementById("assignmentTitle").value;
  const description = document.getElementById("assignmentDescription").value;
  const dueDate = document.getElementById("assignmentDueDate").value;

  const res = await fetch("/api/assignments/course/" + courseId, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({
      title,
      description,
      dueDate
    })
  });

  const text = await safeText(res);

  if (!res.ok) {
    alert("Error creating assignment: " + text);
    return;
  }

  document.getElementById("assignmentTitle").value = "";
  document.getElementById("assignmentDescription").value = "";
  document.getElementById("assignmentDueDate").value = "";

  await loadAssignments();
}

function openAssignmentEditModal(assignmentId) {
  const assignment = assignmentsData.find(a => a.id === assignmentId);
  if (!assignment) {
    alert("Assignment not found.");
    return;
  }

  editingAssignmentId = assignmentId;

  document.getElementById("editAssignmentTitle").value = assignment.title ?? "";
  document.getElementById("editAssignmentDescription").value = assignment.description ?? "";
  document.getElementById("editAssignmentDueDate").value = assignment.dueDate ?? "";

  document.getElementById("assignmentEditModal").style.display = "flex";
}

function closeAssignmentEditModal() {
  editingAssignmentId = null;
  document.getElementById("assignmentEditModal").style.display = "none";
}

async function saveAssignmentEdit() {
  if (!editingAssignmentId) return;

  const title = document.getElementById("editAssignmentTitle").value;
  const description = document.getElementById("editAssignmentDescription").value;
  const dueDate = document.getElementById("editAssignmentDueDate").value;

  const res = await fetch("/api/assignments/" + editingAssignmentId, {
    method: "PUT",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({
      title,
      description,
      dueDate
    })
  });

  const text = await safeText(res);

  if (!res.ok) {
    alert("Error updating assignment: " + text);
    return;
  }

  closeAssignmentEditModal();
  await loadAssignments();
}

async function deleteAssignment(assignmentId) {
  const ok = confirm("Are you sure you want to delete this assignment?");
  if (!ok) return;

  const res = await fetch("/api/assignments/" + assignmentId, {
    method: "DELETE"
  });

  const text = await safeText(res);

  if (!res.ok) {
    alert("Error deleting assignment: " + text);
    return;
  }

  await loadAssignments();
}

async function submitAssignment(assignmentId) {
  const textArea = document.getElementById("submissionText_" + assignmentId);
  const fileInput = document.getElementById("submissionFile_" + assignmentId);

  const formData = new FormData();
  formData.append("submissionText", (textArea && textArea.value) ? textArea.value : "");

  if (fileInput && fileInput.files.length > 0) {
    formData.append("file", fileInput.files[0]);
  }

  const res = await fetch("/api/assignments/" + assignmentId + "/submit", {
    method: "POST",
    body: formData
  });

  const text = await safeText(res);

  if (!res.ok) {
    alert("Submission failed: " + text);
    return;
  }

  alert("Assignment submitted successfully!");
  await loadAssignments();
}

async function loadSubmissions(assignmentId) {
  const container = document.getElementById("submissions_" + assignmentId);

  const res = await fetch("/api/assignments/" + assignmentId + "/submissions");

  if (!res.ok) {
    container.innerHTML = "<p>Could not load submissions.</p>";
    return;
  }

  const submissions = await res.json();

  if (!submissions || submissions.length === 0) {
    container.innerHTML = "<p>No submissions yet.</p>";
    return;
  }

  let html = "";
  for (const s of submissions) {
    html += `
      <div class="submission-box">
        <strong>${s.studentEmail}</strong><br/>
        <small>Submitted at: ${s.submittedAt}</small>
        <p>${s.submissionText ?? ""}</p>
        ${
          s.originalFileName
            ? `<div class="actions-row"><a href="/api/assignments/submissions/${s.id}/download">Download File: ${s.originalFileName}</a></div>`
            : ""
        }
        <label>Grade (0-100)</label><br/>
        <input id="grade_${s.id}" type="number" min="0" max="100" value="${s.grade !== null && s.grade !== undefined ? s.grade : ""}" /><br/><br/>
        <label>Feedback</label><br/>
        <textarea id="feedback_${s.id}" rows="3" cols="50">${s.feedback ? s.feedback : ""}</textarea><br/><br/>
        <button onclick="gradeSubmission(${s.id})">Save Grade</button>
      </div>
    `;
  }

  container.innerHTML = html;
}

async function gradeSubmission(submissionId) {
  const grade = document.getElementById("grade_" + submissionId).value;
  const feedback = document.getElementById("feedback_" + submissionId).value;

  const res = await fetch("/api/assignments/submissions/" + submissionId + "/grade", {
    method: "PUT",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({
      grade: Number(grade),
      feedback
    })
  });

  const text = await safeText(res);

  if (!res.ok) {
    alert("Grading failed: " + text);
    return;
  }

  alert("Grade saved successfully!");
}

/* -------------------- QUIZZES -------------------- */

async function loadQuizzes() {
  const list = document.getElementById("quizzesList");
  list.innerHTML = "<p>Loading quizzes...</p>";

  try {
    const res = await fetch("/api/quizzes/course/" + courseId);

    if (!res.ok) {
      const text = await safeText(res);
      list.innerHTML = "<p>Could not load quizzes: " + text + "</p>";
      return;
    }

    const quizzes = await res.json();

    if (!quizzes || quizzes.length === 0) {
      list.innerHTML = "<p>No quizzes yet.</p>";
      return;
    }

    let html = "";
    for (const q of quizzes) {
      html += `
        <div class="quiz-box">
          <h3><a href="/quiz-details.html?quizId=${q.id}">${q.title}</a></h3>
        </div>
      `;
    }

    list.innerHTML = html;
  } catch (e) {
    list.innerHTML = "<p>Could not load quizzes.</p>";
  }
}

async function createQuiz() {
  const title = document.getElementById("quizTitle").value;

  const res = await fetch("/api/quizzes/course/" + courseId, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ title })
  });

  const text = await safeText(res);

  if (!res.ok) {
    alert("Error creating quiz: " + text);
    return;
  }

  document.getElementById("quizTitle").value = "";
  await loadQuizzes();
}

async function deleteCourse() {
  const ok = confirm("Are you sure you want to delete this entire course?");
  if (!ok) return;

  const res = await fetch("/api/courses/" + courseId, {
    method: "DELETE"
  });

  const text = await safeText(res);

  if (!res.ok) {
    alert("Error deleting course: " + text);
    return;
  }

  alert(text || "Course deleted successfully");
  location.href = "/courses.html";
}

async function rerenderAllDynamicSections() {
  await loadCourse();
  updateCreateSectionsVisibility();

  await loadAnnouncements();
  await loadLessons();
  await loadAssignments();
  await loadQuizzes();
}

/* -------------------- EVENT LISTENERS -------------------- */

document.getElementById("createAnnouncementBtn").addEventListener("click", createAnnouncement);
document.getElementById("createLessonBtn").addEventListener("click", createLesson);
document.getElementById("createAssignmentBtn").addEventListener("click", createAssignment);
document.getElementById("createQuizBtn").addEventListener("click", createQuiz);

document.getElementById("saveLessonEditBtn").addEventListener("click", saveLessonEdit);
document.getElementById("closeLessonEditBtn").addEventListener("click", closeLessonEditModal);

document.getElementById("saveAnnouncementEditBtn").addEventListener("click", saveAnnouncementEdit);
document.getElementById("closeAnnouncementEditBtn").addEventListener("click", closeAnnouncementEditModal);

document.getElementById("saveAssignmentEditBtn").addEventListener("click", saveAssignmentEdit);
document.getElementById("closeAssignmentEditBtn").addEventListener("click", closeAssignmentEditModal);

window.addEventListener("app-language-changed", async () => {
  await rerenderAllDynamicSections();
});

async function init() {
  await loadMe();
  await rerenderAllDynamicSections();
}

init();
