document.getElementById("btn").addEventListener("click", async () => {
  const body = {
    fullName: document.getElementById("fullName").value,
    email: document.getElementById("email").value,
    password: document.getElementById("password").value,
    role: document.getElementById("role").value
  };

  const res = await fetch("/api/auth/register", {
    method: "POST",
    headers: {"Content-Type": "application/json"},
    body: JSON.stringify(body)
  });

  const msg = document.getElementById("msg");
  msg.classList.remove("hidden");

  if (res.ok) {
    msg.textContent = "✅ Registered successfully! Now login.";
  } else {
    msg.textContent = "❌ Error: " + await res.text();
  }
});
