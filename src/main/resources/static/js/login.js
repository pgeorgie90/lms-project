const p = new URLSearchParams(location.search);
const msg = document.getElementById("msg");
if(p.get("error") === "true") msg.textContent = "❌ Wrong credentials";
if(p.get("logout") === "true") msg.textContent = "✅ Logged out";