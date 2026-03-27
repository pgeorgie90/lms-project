function showMessage(message, isError = false) {
  const el = document.getElementById("supportMsg");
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

async function sendSupport() {
  const subject = document.getElementById("supportSubject").value;
  const body = document.getElementById("supportBody").value;

  const res = await fetch("/api/messages/support", {
    method: "POST",
    headers: {
      "Content-Type": "application/json"
    },
    body: JSON.stringify({
      subject,
      body
    })
  });

  const text = await safeText(res);

  if (!res.ok) {
    showMessage("Could not send support request: " + text, true);
    return;
  }

  document.getElementById("supportSubject").value = "";
  document.getElementById("supportBody").value = "";
  showMessage("Support request sent successfully.");
}

document.getElementById("sendSupportBtn").addEventListener("click", sendSupport);
