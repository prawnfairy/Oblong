const loginForm = document.getElementById("loginForm");
const registerForm = document.getElementById("registerForm");

if (loginForm) {
  loginForm.addEventListener("submit", async (e) => {
    e.preventDefault();
    const errorText = document.getElementById("errorText");
    errorText.textContent = "";

    const email = document.getElementById("email").value.trim();
    const password = document.getElementById("password").value;

    try {
      const data = await apiRequest("/auth/login", {
        method: "POST",
        body: { email, password },
      });
      setSession(data.token, data.name, data.email);
      window.location.href = "dashboard.html";
    } catch (err) {
      errorText.textContent = err.message;
    }
  });
}

if (registerForm) {
  registerForm.addEventListener("submit", async (e) => {
    e.preventDefault();
    const errorText = document.getElementById("errorText");
    errorText.textContent = "";

    const name = document.getElementById("name").value.trim();
    const email = document.getElementById("email").value.trim();
    const password = document.getElementById("password").value;

    try {
      const data = await apiRequest("/auth/register", {
        method: "POST",
        body: { name, email, password },
      });
      setSession(data.token, data.name, data.email);
      window.location.href = "dashboard.html";
    } catch (err) {
      errorText.textContent = err.message;
    }
  });
}