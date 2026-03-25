let currentUser = null;

function tr(key) {
  return window.appI18n ? window.appI18n.t(key) : key;
}

function showAdminMessage(message, isError = false) {
  const box = document.getElementById("adminMessageBox");
  box.classList.remove("hidden");
  box.textContent = message;
  box.style.background = isError ? "#fef2f2" : "#eff6ff";
  box.style.color = isError ? "#b91c1c" : "#1e40af";
  box.style.border = isError ? "1px solid #fecaca" : "1px solid #bfdbfe";
}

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
    return;
  }

  const me = await res.json();
  currentUser = me;

  if (me.role !== "ADMIN") {
    alert("Access denied. Only admin can open this page.");
    location.href = "/dashboard.html";
    return;
  }

  document.getElementById("adminInfo").innerHTML = `
    <strong>${tr("user_name")}:</strong> ${me.fullName}<br/>
    <strong>${tr("user_email")}:</strong> ${me.email}<br/>
    <strong>${tr("user_role")}:</strong> ${me.role}
  `;
}

async function loadUsers() {
  const res = await fetch("/api/admin/users");
  const container = document.getElementById("usersList");

  if (!res.ok) {
    const text = await safeText(res);
    container.innerHTML = "<p>Could not load users: " + text + "</p>";
    return;
  }

  const users = await res.json();

  if (!users || users.length === 0) {
    container.innerHTML = "<p>No users found.</p>";
    return;
  }

  let html = "";

  for (const user of users) {
    const canDelete = user.role !== "ADMIN" && currentUser && currentUser.id !== user.id;

    html += `
      <div class="course-box">
        <h3>${user.fullName}</h3>
        <p><strong>${tr("user_email")}:</strong> ${user.email}</p>
        <p class="small-text"><strong>${tr("user_role")}:</strong> ${user.role}</p>

        <label>Change role</label><br/>
        <select id="role_${user.id}">
          <option value="STUDENT" ${user.role === "STUDENT" ? "selected" : ""}>STUDENT</option>
          <option value="INSTRUCTOR" ${user.role === "INSTRUCTOR" ? "selected" : ""}>INSTRUCTOR</option>
          <option value="ADMIN" ${user.role === "ADMIN" ? "selected" : ""}>ADMIN</option>
        </select><br/><br/>

        <div class="actions-row">
          <button type="button" data-action="save-role" data-user-id="${user.id}">
            ${tr("button_save_role")}
          </button>
          ${
            canDelete
              ? `
                <button
                  type="button"
                  class="danger"
                  data-action="delete-user"
                  data-user-id="${user.id}"
                  data-user-name="${escapeHtml(user.fullName)}"
                  data-user-role="${escapeHtml(user.role)}">
                  ${tr("button_delete_user")}
                </button>
              `
              : ""
          }
        </div>
      </div>
    `;
  }

  container.innerHTML = html;
  attachUserActionListeners();
}

function attachUserActionListeners() {
  document.querySelectorAll('[data-action="save-role"]').forEach(button => {
    button.addEventListener("click", async () => {
      const userId = button.getAttribute("data-user-id");
      await updateUserRole(userId);
    });
  });

  document.querySelectorAll('[data-action="delete-user"]').forEach(button => {
    button.addEventListener("click", async () => {
      const userId = button.getAttribute("data-user-id");
      const fullName = button.getAttribute("data-user-name");
      const role = button.getAttribute("data-user-role");
      await deleteUser(userId, fullName, role);
    });
  });
}

function escapeHtml(value) {
  if (value == null) return "";
  return String(value)
    .replaceAll("&", "&amp;")
    .replaceAll('"', "&quot;")
    .replaceAll("<", "&lt;")
    .replaceAll(">", "&gt;");
}

async function updateUserRole(userId) {
  const roleSelect = document.getElementById("role_" + userId);
  if (!roleSelect) {
    showAdminMessage("Role selector not found.", true);
    return;
  }

  const role = roleSelect.value;

  const res = await fetch("/api/admin/users/" + userId + "/role", {
    method: "PUT",
    headers: {
      "Content-Type": "application/json"
    },
    body: JSON.stringify({ role })
  });

  const text = await safeText(res);

  if (!res.ok) {
    showAdminMessage("Could not update role: " + text, true);
    return;
  }

  showAdminMessage("Role updated successfully.");
  await loadUsers();
}

async function deleteUser(userId, fullName, role) {
  const ok = confirm(
    "Are you sure you want to delete user '" + fullName + "' with role '" + role + "'?"
  );

  if (!ok) return;

  showAdminMessage("Deleting user...");

  const res = await fetch("/api/admin/users/" + userId, {
    method: "DELETE"
  });

  const text = await safeText(res);

  if (!res.ok) {
    showAdminMessage("Could not delete user: " + text, true);
    return;
  }

  showAdminMessage(text || "User deleted successfully.");
  await loadUsers();
  await loadCourses();
}

async function loadCourses() {
  const res = await fetch("/api/admin/courses");
  const container = document.getElementById("coursesList");

  if (!res.ok) {
    const text = await safeText(res);
    container.innerHTML = "<p>Could not load courses: " + text + "</p>";
    return;
  }

  const courses = await res.json();

  if (!courses || courses.length === 0) {
    container.innerHTML = "<p>No courses found.</p>";
    return;
  }

  let html = "";

  for (const course of courses) {
    html += `
      <div class="course-box">
        <h3>${course.title}</h3>
        <p>${course.description ?? ""}</p>
        <p class="small-text">Created by: ${course.createdByEmail}</p>
        <p><a href="/course-details.html?courseId=${course.id}">Open Course</a></p>
      </div>
    `;
  }

  container.innerHTML = html;
}

window.addEventListener("app-language-changed", async () => {
  await loadMe();
  await loadUsers();
  await loadCourses();
});

async function init() {
  await loadMe();
  await loadUsers();
  await loadCourses();
}

init();
