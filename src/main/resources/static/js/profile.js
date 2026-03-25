let currentUser = null;

function tr(key) {
  return window.appI18n ? window.appI18n.t(key) : key;
}

function showMessage(elementId, message, isError = false) {
  const el = document.getElementById(elementId);
  el.classList.remove("hidden");
  el.textContent = message;
  el.style.background = isError ? "#fef2f2" : "#eff6ff";
  el.style.color = isError ? "#b91c1c" : "#1e40af";
  el.style.border = isError ? "1px solid #fecaca" : "1px solid #bfdbfe";
}

function clearMessage(elementId) {
  const el = document.getElementById(elementId);
  el.classList.add("hidden");
  el.textContent = "";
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
    return null;
  }

  currentUser = await res.json();

  document.getElementById("profileInfo").innerHTML = `
    <strong>${tr("user_name")}:</strong> ${currentUser.fullName}<br/>
    <strong>${tr("user_email")}:</strong> ${currentUser.email}<br/>
    <strong>${tr("user_role")}:</strong> ${currentUser.role}
  `;

  document.getElementById("fullName").value = currentUser.fullName || "";

  if (currentUser.role === "ADMIN") {
    document.getElementById("adminNavLink").classList.remove("hidden");
  }

  return currentUser;
}

async function saveProfile() {
  clearMessage("profileUpdateMsg");

  const fullName = document.getElementById("fullName").value.trim();

  if (!fullName) {
    showMessage("profileUpdateMsg", "Full name cannot be empty.", true);
    return;
  }

  const res = await fetch("/api/profile/full-name", {
    method: "PUT",
    headers: {
      "Content-Type": "application/json"
    },
    body: JSON.stringify({
      fullName: fullName
    })
  });

  const text = await safeText(res);

  if (!res.ok) {
    showMessage("profileUpdateMsg", "Could not update profile: " + text, true);
    return;
  }

  showMessage("profileUpdateMsg", text || "Profile updated successfully.");
  await loadMe();
}

async function changePassword() {
  clearMessage("passwordMsg");

  const currentPassword = document.getElementById("currentPassword").value;
  const newPassword = document.getElementById("newPassword").value;

  if (!currentPassword || !newPassword) {
    showMessage("passwordMsg", "Please fill in both password fields.", true);
    return;
  }

  const res = await fetch("/api/profile/change-password", {
    method: "PUT",
    headers: {
      "Content-Type": "application/json"
    },
    body: JSON.stringify({
      currentPassword: currentPassword,
      newPassword: newPassword
    })
  });

  const text = await safeText(res);

  if (!res.ok) {
    showMessage("passwordMsg", "Could not change password: " + text, true);
    return;
  }

  document.getElementById("currentPassword").value = "";
  document.getElementById("newPassword").value = "";

  showMessage("passwordMsg", text || "Password changed successfully.");
}

function togglePassword(inputId) {
  const input = document.getElementById(inputId);
  if (!input) return;

  input.type = input.type === "password" ? "text" : "password";
}

document.getElementById("saveProfileBtn").addEventListener("click", saveProfile);
document.getElementById("changePasswordBtn").addEventListener("click", changePassword);

document.getElementById("toggleCurrentPasswordBtn").addEventListener("click", () => {
  togglePassword("currentPassword");
});

document.getElementById("toggleNewPasswordBtn").addEventListener("click", () => {
  togglePassword("newPassword");
});

window.addEventListener("app-language-changed", async () => {
  await loadMe();
});

async function init() {
  await loadMe();
}

init();
