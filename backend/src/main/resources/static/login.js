const loginForm = document.getElementById("login-form");
const registerForm = document.getElementById("register-form");
const messageEl = document.getElementById("message");
const titleEl = document.getElementById("form-title");

document.getElementById("show-register").addEventListener("click", () => {
    loginForm.hidden = true;
    registerForm.hidden = false;
    titleEl.textContent = "Create an account";
    messageEl.textContent = "";
});

document.getElementById("show-login").addEventListener("click", () => {
    registerForm.hidden = true;
    loginForm.hidden = false;
    titleEl.textContent = "Log in";
    messageEl.textContent = "";
});

loginForm.addEventListener("submit", (event) => {
    event.preventDefault();
    const data = new FormData(loginForm);
    submit("/api/users/login", {
        email: data.get("email"),
        password: data.get("password")
    });
});

registerForm.addEventListener("submit", (event) => {
    event.preventDefault();
    const data = new FormData(registerForm);
    submit("/api/users/register", {
        firstName: data.get("firstName"),
        lastName: data.get("lastName"),
        email: data.get("email"),
        password: data.get("password")
    });
});

async function submit(url, body) {
    messageEl.textContent = "";
    messageEl.className = "";

    try {
        const response = await fetch(url, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(body)
        });

        if (!response.ok) {
            messageEl.textContent = await errorMessage(response);
            messageEl.className = "error";
            return;
        }

        saveUser(await response.json());
        window.location.href = "/";
    } catch {
        messageEl.textContent = "Could not reach the server.";
        messageEl.className = "error";
    }
}

function saveUser(user) {
    sessionStorage.setItem("user", JSON.stringify({
        userID: user.userID,
        firstName: user.firstName,
        lastName: user.lastName,
        email: user.email,
        isStaff: user.staff ?? user.isStaff
    }));
}

async function errorMessage(response) {
    try {
        const body = await response.json();
        if (body.message) {
            return body.message;
        }
    } catch {
        // The response was not JSON.
    }
    return "Something went wrong.";
}
