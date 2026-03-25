async function ping(){

let res = await fetch("/api/ping");

let text = await res.text();

document.getElementById("status").innerText =
"Backend says: " + text + " - " + new Date().toLocaleTimeString();

}