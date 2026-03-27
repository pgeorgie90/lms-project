let currentUser = null;

function showMessage(message, isError = false) {
  const el = document.getElementById("sendMessageBox");
  el.classList.remove("hidden");
  el.textContent = message;
  el.style.background = isError ? "#fef2f2" : "#eff6ff";
  el.style.color = isError ? "#b91c1c" : "#1e40af";
  el.style.border = isError ? "1px solid #fecaca" : "1px solid #bfdbfe";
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

  document.getElementById("me").innerHTML =
    "<strong>Name:</strong> " + currentUser.fullName + "<br/>" +
    "<strong>Email:</strong> " + currentUser.email + "<br/>" +
    "<strong>Role:</strong> " + currentUser.role;

  return currentUser;
}

async function loadUnreadCount() {
  const res = await fetch("/api/messages/unread-count");
  if (!res.ok) return;

  const count = await res.text();
  document.getElementById("unreadCount").innerText = count;
}

async function sendMessage() {
  const recipientEmailsRaw = document.getElementById("recipientEmails").value;
  const subject = document.getElementById("messageSubject").value;
  const body = document.getElementById("messageBody").value;

  const recipientEmails = recipientEmailsRaw
    .split(",")
    .map(x => x.trim())
    .filter(x => x.length > 0);

  const res = await fetch("/api/messages/send", {
    method: "POST",
    headers: {
      "Content-Type": "application/json"
    },
    body: JSON.stringify({
      recipientEmails,
      subject,
      body
    })
  });

  const text = await safeText(res);

  if (!res.ok) {
    showMessage("Could not send message: " + text, true);
    return;
  }

  document.getElementById("recipientEmails").value = "";
  document.getElementById("messageSubject").value = "";
  document.getElementById("messageBody").value = "";

  showMessage("Message sent successfully.");
  await loadSent();
}

async function loadInbox() {
  const res = await fetch("/api/messages/inbox");
  const container = document.getElementById("inboxList");

  if (!res.ok) {
    const text = await safeText(res);
    container.innerHTML = "<p>Could not load inbox: " + text + "</p>";
    return;
  }

  const messages = await res.json();

  if (!messages || messages.length === 0) {
    container.innerHTML = "<p>No inbox messages.</p>";
    return;
  }

  let html = "";

  for (const message of messages) {
    html += `
      <div class="course-box">
        <h3>${message.subject}</h3>
        <p><strong>From:</strong> ${message.senderEmail}</p>
        <p>${message.body}</p>
        <p class="small-text">Created at: ${message.createdAt}</p>
        <p class="small-text">Read: ${message.readFlag ? "Yes" : "No"}</p>
        ${!message.readFlag ? `<button onclick="markAsRead(${message.id})">Mark as Read</button>` : ""}
      </div>
    `;
  }

  container.innerHTML = html;
}

async function loadSent() {
  const res = await fetch("/api/messages/sent");
  const container = document.getElementById("sentList");

  if (!res.ok) {
    const text = await safeText(res);
    container.innerHTML = "<p>Could not load sent messages: " + text + "</p>";
    return;
  }

  const messages = await res.json();

  if (!messages || messages.length === 0) {
    container.innerHTML = "<p>No sent messages.</p>";
    return;
  }

  let html = "";

  for (const message of messages) {
    html += `
      <div class="course-box">
        <h3>${message.subject}</h3>
        <p><strong>To:</strong> ${message.recipientEmail}</p>
        <p>${message.body}</p>
        <p class="small-text">Created at: ${message.createdAt}</p>
      </div>
    `;
  }

  container.innerHTML = html;
}

async function markAsRead(messageId) {
  const res = await fetch("/api/messages/" + messageId + "/read", {
    method: "PUT"
  });

  const text = await safeText(res);

  if (!res.ok) {
    alert("Could not mark message as read: " + text);
    return;
  }

  await loadInbox();
  await loadUnreadCount();
}

document.getElementById("sendMessageBtn").addEventListener("click", sendMessage);

async function init() {
  await loadMe();
  await loadUnreadCount();
  await loadInbox();
  await loadSent();
}

init();
