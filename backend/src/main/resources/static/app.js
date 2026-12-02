const accountEl = document.getElementById("account");
const user = readUser();

showAccount(user);

if (user && user.isStaff) {
    document.getElementById("catalog").hidden = true;
    document.getElementById("orders").hidden = false;
    loadOrders();
} else {
    loadBooks();
}

function readUser() {
    const saved = sessionStorage.getItem("user");
    if (!saved) {
        return null;
    }
    return JSON.parse(saved);
}

async function loadBooks() {
    const statusEl = document.getElementById("status");
    const listEl = document.getElementById("book-list");

    try {
        const response = await fetch("/api/books");
        if (!response.ok) {
            throw new Error("Could not load books (" + response.status + ").");
        }

        const books = await response.json();
        if (!Array.isArray(books) || books.length === 0) {
            statusEl.textContent = "No books yet.";
            return;
        }

        statusEl.textContent = "";
        for (const book of books) {
            const item = document.createElement("li");
            const title = book.title || book.Title || "Untitled";
            const price = book.price ?? book.Price;
            item.textContent = price == null
                ? title
                : title + " — $" + Number(price).toFixed(2);
            listEl.appendChild(item);
        }
    } catch (error) {
        statusEl.textContent = error.message || "Could not load books.";
    }
}

async function loadOrders() {
    const statusEl = document.getElementById("order-status");
    const listEl = document.getElementById("order-list");

    try {
        const response = await fetch("/api/orders");
        if (!response.ok) {
            throw new Error("Could not load orders (" + response.status + ").");
        }

        const orders = await response.json();
        listEl.textContent = "";
        if (!Array.isArray(orders) || orders.length === 0) {
            statusEl.textContent = "No orders yet.";
            return;
        }

        statusEl.textContent = "";
        for (const order of orders) {
            listEl.appendChild(renderOrder(order));
        }
    } catch (error) {
        statusEl.textContent = error.message || "Could not load orders.";
    }
}

function renderOrder(order) {
    const item = document.createElement("li");

    const title = document.createElement("p");
    title.textContent = "Order " + order.orderID + " · " + order.orderStatus;

    const detail = document.createElement("p");
    const total = Number(order.totalCost);
    detail.textContent = "Customer " + order.userID
        + (Number.isFinite(total) ? " · $" + total.toFixed(2) : "");

    const address = document.createElement("p");
    address.textContent = order.shippingAddress || "";

    item.append(title, detail, address);

    if (order.orderStatus === "Pending") {
        const actions = document.createElement("p");
        actions.append(
            statusButton("Mark shipped", order.orderID, "Shipped"),
            statusButton("Cancel", order.orderID, "Canceled")
        );
        item.append(actions);
    }

    return item;
}

function statusButton(label, orderID, status) {
    const button = document.createElement("button");
    button.type = "button";
    button.textContent = label;
    button.addEventListener("click", () => updateStatus(orderID, status));
    return button;
}

async function updateStatus(orderID, status) {
    const statusEl = document.getElementById("order-status");
    const response = await fetch("/api/orders/" + orderID + "/status", {
        method: "PUT",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ status })
    });

    if (!response.ok) {
        statusEl.textContent = await errorMessage(response);
        statusEl.className = "error";
        return;
    }

    statusEl.className = "";
    loadOrders();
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
    return "Could not update the order.";
}

function showAccount(user) {
    if (!user) {
        return;
    }

    accountEl.textContent = "";

    const name = document.createElement("span");
    name.textContent = user.firstName + " " + user.lastName;

    const role = document.createElement("span");
    role.className = "role";
    role.textContent = user.isStaff ? "Staff" : "Customer";

    const logout = document.createElement("button");
    logout.type = "button";
    logout.textContent = "Log out";
    logout.addEventListener("click", () => {
        sessionStorage.removeItem("user");
        window.location.href = "/";
    });

    accountEl.append(name, role, logout);
}
