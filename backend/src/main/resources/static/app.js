const accountEl = document.getElementById("account");
const user = readUser();
const jsonHeaders = { "Content-Type": "application/json" };
const sections = ["catalog", "detail", "cart", "my-orders", "orders", "inventory"];

let catalog = [];
let currentSection = "catalog";
let activeBook = null;
let inventoryAuthors = [];
let inventoryPublishers = [];
let inventoryCustomers = [];

showAccount(user);
bindEvents();
renderNav();
loadBooks();

function readUser() {
    const saved = sessionStorage.getItem("user");
    if (!saved) {
        return null;
    }
    try {
        return JSON.parse(saved);
    } catch {
        return null;
    }
}

function readCart() {
    try {
        const saved = JSON.parse(sessionStorage.getItem("cart") || "[]");
        return Array.isArray(saved) ? saved : [];
    } catch {
        return [];
    }
}

function saveCart(items) {
    sessionStorage.setItem("cart", JSON.stringify(items));
}

function showAccount(account) {
    if (!account) {
        return;
    }

    accountEl.textContent = "";

    const name = document.createElement("span");
    name.textContent = account.firstName + " " + account.lastName;

    const role = document.createElement("span");
    role.className = "role";
    role.textContent = account.isStaff ? "Staff" : "Customer";

    const logout = document.createElement("button");
    logout.type = "button";
    logout.textContent = "Log out";
    logout.addEventListener("click", () => {
        sessionStorage.removeItem("user");
        window.location.href = "/";
    });

    accountEl.append(name, role, logout);
}

function renderNav() {
    const nav = document.getElementById("nav");
    nav.textContent = "";
    const links = [{ id: "catalog", label: "Catalog" }];
    if (!user || !user.isStaff) {
        const count = readCart().reduce((sum, line) => sum + line.quantity, 0);
        links.push({ id: "cart", label: count > 0 ? "Cart (" + count + ")" : "Cart" });
    }
    if (user && !user.isStaff) {
        links.push({ id: "my-orders", label: "My orders" });
    }
    if (user && user.isStaff) {
        links.push({ id: "orders", label: "All orders" });
        links.push({ id: "inventory", label: "Inventory" });
    }

    const currentNav = currentSection === "detail" ? "catalog" : currentSection;
    for (const link of links) {
        const button = document.createElement("button");
        button.type = "button";
        button.textContent = link.label;
        if (link.id === currentNav) {
            button.setAttribute("aria-current", "page");
        }
        button.addEventListener("click", () => showSection(link.id));
        nav.append(button);
    }
}

function showSection(name) {
    currentSection = name;
    for (const id of sections) {
        document.getElementById(id).hidden = id !== name;
    }
    renderNav();
    if (name === "catalog") {
        renderCatalog();
    } else if (name === "cart") {
        renderCart();
    } else if (name === "my-orders") {
        loadMyOrders();
    } else if (name === "orders") {
        loadOrders();
    } else if (name === "inventory") {
        loadBooks().then(() => {
            if (currentSection === "inventory") {
                loadInventory();
            }
        });
    }
}

async function api(url, options) {
    const response = await fetch(url, options);
    const text = await response.text();
    let body = null;
    if (text) {
        try {
            body = JSON.parse(text);
        } catch {
            body = null;
        }
    }
    if (!response.ok) {
        throw new Error((body && body.message) || "Request failed (" + response.status + ").");
    }
    return body;
}

function setNotice(id, message, isError) {
    const el = document.getElementById(id);
    el.textContent = message || "";
    el.classList.toggle("error", Boolean(isError));
}

function money(value) {
    const number = Number(value);
    return Number.isFinite(number) ? "$" + number.toFixed(2) : "";
}

function authorName(author) {
    const pen = author.PenName && String(author.PenName).trim();
    if (pen) {
        return pen;
    }
    return [author.FirstName, author.LastName].filter(Boolean).join(" ");
}

function bookTitle(bookID) {
    const book = catalog.find((item) => item.BookID === bookID);
    return book && book.title ? book.title : "Book " + bookID;
}

function stockOf(bookID) {
    const book = catalog.find((item) => item.BookID === bookID);
    return book ? book.quantity : Number.MAX_SAFE_INTEGER;
}

async function loadBooks() {
    if (catalog.length === 0) {
        setNotice("status", "Loading books…");
    }
    try {
        const [books, publishers] = await Promise.all([
            api("/api/books"),
            api("/api/publishers")
        ]);
        const publisherNames = new Map((publishers || []).map((publisher) => [publisher.PublisherID, publisher.PublisherName]));
        catalog = await Promise.all((books || []).map(async (book) => {
            const authors = await api("/api/books/" + book.BookID + "/authors");
            return Object.assign({}, book, {
                authors: authors || [],
                publisherName: publisherNames.get(book.PublisherID) || ""
            });
        }));
        if (currentSection === "catalog") {
            renderCatalog();
        }
    } catch (error) {
        setNotice("status", error.message, true);
    }
}

function matches(book, query) {
    const q = query.trim().toLowerCase();
    if (!q) {
        return true;
    }
    const authors = (book.authors || []).map(authorName).join(" ").toLowerCase();
    return (book.title || "").toLowerCase().includes(q)
        || (book.genre || "").toLowerCase().includes(q)
        || (book.publisherName || "").toLowerCase().includes(q)
        || authors.includes(q);
}

function renderCatalog() {
    const query = document.getElementById("search").value;
    const list = document.getElementById("book-list");
    list.textContent = "";
    const shown = catalog.filter((book) => matches(book, query));
    if (catalog.length === 0) {
        setNotice("status", "No books yet.");
        return;
    }
    if (shown.length === 0) {
        setNotice("status", "No books match.");
        return;
    }
    setNotice("status", "");
    for (const book of shown) {
        list.append(renderBookCard(book));
    }
}

function renderBookCard(book) {
    const item = document.createElement("li");
    const title = document.createElement("button");
    title.type = "button";
    title.className = "book-title";
    title.textContent = book.title || "Untitled";
    title.addEventListener("click", () => openBook(book));

    const meta = document.createElement("p");
    meta.className = "meta";
    const names = (book.authors || []).map(authorName).filter(Boolean).join(", ") || "Unknown author";
    const bits = [names];
    if (book.genre) {
        bits.push(book.genre);
    }
    bits.push(book.quantity + " in stock");
    if (book.BookStatus) {
        bits.push(book.BookStatus);
    }
    meta.textContent = bits.join(" · ");

    const price = document.createElement("p");
    price.textContent = money(book.price);

    item.append(title, meta, price);
    if (!user || !user.isStaff) {
        const actions = document.createElement("p");
        actions.className = "actions";
        const add = document.createElement("button");
        add.type = "button";
        add.textContent = "Add to cart";
        add.addEventListener("click", () => addToCart(book));
        actions.append(add);
        item.append(actions);
    }
    return item;
}

function addToCart(book) {
    const cart = readCart();
    const line = cart.find((item) => item.bookID === book.BookID);
    const next = (line ? line.quantity : 0) + 1;
    const noticeId = currentSection === "detail" ? "detail-status" : "status";
    if (next > book.quantity) {
        setNotice(noticeId, "Not enough copies in stock.", true);
        return;
    }
    if (line) {
        line.quantity = next;
    } else {
        cart.push({ bookID: book.BookID, title: book.title || "Untitled", quantity: 1 });
    }
    saveCart(cart);
    renderNav();
    setNotice(noticeId, "Added " + (book.title || "book") + " to cart.");
}

async function openBook(book) {
    activeBook = book;
    const bookID = book.BookID;
    showSection("detail");
    document.getElementById("detail-title").textContent = book.title || "Untitled";
    setNotice("detail-status", "");
    setNotice("review-status", "Loading reviews…");
    const body = document.getElementById("detail-body");
    body.textContent = "";

    const names = (book.authors || []).map(authorName).filter(Boolean).join(", ") || "Unknown author";
    appendLine(body, names);
    appendLine(body, [book.genre, money(book.price)].filter(Boolean).join(" · "));
    appendLine(body, "ISBN " + (book.ISBN || "unknown"));
    appendLine(body, book.quantity + " in stock · " + (book.BookStatus || ""));

    const publisherLine = document.createElement("p");
    publisherLine.textContent = "Loading publisher…";
    body.append(publisherLine);

    if (!user || !user.isStaff) {
        const actions = document.createElement("p");
        actions.className = "actions";
        const add = document.createElement("button");
        add.type = "button";
        add.textContent = "Add to cart";
        add.addEventListener("click", () => addToCart(book));
        actions.append(add);
        body.append(actions);
    }

    const isCustomer = user && !user.isStaff;
    document.getElementById("review-form").hidden = !isCustomer;
    document.getElementById("review-login").hidden = Boolean(user);

    try {
        const publisher = await api("/api/publishers/" + book.PublisherID);
        if (!activeBook || activeBook.BookID !== bookID) {
            return;
        }
        publisherLine.textContent = publisher.PublisherName
            + (publisher.PublisherLanguage ? " · " + publisher.PublisherLanguage : "");
    } catch (error) {
        if (activeBook && activeBook.BookID === bookID) {
            publisherLine.textContent = error.message;
        }
    }

    try {
        const reviews = await api("/api/reviews/book/" + book.BookID);
        if (!activeBook || activeBook.BookID !== bookID) {
            return;
        }
        renderReviews(reviews || []);
    } catch (error) {
        if (activeBook && activeBook.BookID === bookID) {
            setNotice("review-status", error.message, true);
        }
    }
}

function appendLine(parent, text) {
    const p = document.createElement("p");
    p.textContent = text;
    parent.append(p);
}

function renderReviews(reviews) {
    const list = document.getElementById("review-list");
    list.textContent = "";
    if (reviews.length === 0) {
        setNotice("review-status", "No reviews yet.");
        return;
    }
    setNotice("review-status", "");
    for (const review of reviews) {
        const item = document.createElement("li");
        const rating = document.createElement("p");
        rating.textContent = review.Rating + "/5";
        const message = document.createElement("p");
        message.textContent = review.ReviewMessage || "";
        item.append(rating, message);
        list.append(item);
    }
}

function renderCart(statusMessage) {
    const cart = readCart();
    const list = document.getElementById("cart-list");
    const form = document.getElementById("checkout-form");
    const loginNote = document.getElementById("checkout-login");
    list.textContent = "";

    if (cart.length === 0) {
        setNotice("cart-status", statusMessage || "Your cart is empty.");
        form.hidden = true;
        loginNote.hidden = true;
        return;
    }

    setNotice("cart-status", "");
    for (const line of cart) {
        list.append(renderCartLine(line));
    }

    const isCustomer = user && !user.isStaff;
    form.hidden = !isCustomer;
    loginNote.hidden = isCustomer;
}

function renderCartLine(line) {
    const item = document.createElement("li");
    const title = document.createElement("p");
    title.textContent = line.title;

    const actions = document.createElement("p");
    actions.className = "actions";
    const input = document.createElement("input");
    input.type = "number";
    input.min = "1";
    input.step = "1";
    input.value = String(line.quantity);
    input.setAttribute("aria-label", "Quantity for " + line.title);
    input.addEventListener("change", () => {
        const qty = Number(input.value);
        const stock = stockOf(line.bookID);
        if (!Number.isInteger(qty) || qty < 1) {
            saveCart(readCart().filter((entry) => entry.bookID !== line.bookID));
        } else if (qty > stock) {
            updateCartQty(line.bookID, stock);
            renderCart();
            setNotice("cart-status", "Only " + stock + " in stock.", true);
            renderNav();
            return;
        } else {
            updateCartQty(line.bookID, qty);
        }
        renderNav();
        renderCart();
    });

    const remove = document.createElement("button");
    remove.type = "button";
    remove.textContent = "Remove";
    remove.addEventListener("click", () => {
        saveCart(readCart().filter((entry) => entry.bookID !== line.bookID));
        renderNav();
        renderCart();
    });

    actions.append(input, remove);
    item.append(title, actions);
    return item;
}

function updateCartQty(bookID, quantity) {
    const cart = readCart();
    const line = cart.find((entry) => entry.bookID === bookID);
    if (line) {
        line.quantity = quantity;
        saveCart(cart);
    }
}

async function loadMyOrders() {
    if (!user) {
        return;
    }
    setNotice("my-order-status", "Loading orders…");
    try {
        const orders = await api("/api/orders/user/" + user.userID) || [];
        await renderOrderList(document.getElementById("my-order-list"), "my-order-status", orders, false);
    } catch (error) {
        setNotice("my-order-status", error.message, true);
    }
}

async function loadOrders() {
    setNotice("order-status", "Loading orders…");
    try {
        const orders = await api("/api/orders") || [];
        await renderOrderList(document.getElementById("order-list"), "order-status", orders, true);
    } catch (error) {
        setNotice("order-status", error.message, true);
    }
}

async function renderOrderList(list, statusId, orders, allowActions) {
    list.textContent = "";
    if (orders.length === 0) {
        setNotice(statusId, "No orders yet.");
        return;
    }
    const detailed = await Promise.all(orders.map(async (order) => {
        const items = await api("/api/orders/" + order.orderID + "/items");
        return { order, items: items || [] };
    }));
    setNotice(statusId, "");
    for (const entry of detailed) {
        list.append(renderOrder(entry.order, entry.items, allowActions));
    }
}

function renderOrder(order, items, allowActions) {
    const item = document.createElement("li");

    const title = document.createElement("p");
    title.textContent = "Order " + order.orderID + " · " + order.orderStatus;

    const detail = document.createElement("p");
    const total = money(order.totalCost);
    const who = allowActions ? "Customer " + order.userID : "Placed " + formatDate(order.orderDate);
    detail.textContent = who + (total ? " · " + total : "");

    const address = document.createElement("p");
    address.textContent = order.shippingAddress || "";

    item.append(title, detail, address);

    if (items.length > 0) {
        const lines = document.createElement("ul");
        lines.className = "lines";
        for (const line of items) {
            const row = document.createElement("li");
            const bookID = line.bookID ?? line.BookID;
            row.textContent = line.quantity + " × " + bookTitle(bookID);
            lines.append(row);
        }
        item.append(lines);
    }

    if (allowActions && order.orderStatus === "Pending") {
        const actions = document.createElement("p");
        actions.className = "actions";
        actions.append(
            statusButton("Mark shipped", order.orderID, "Shipped"),
            statusButton("Cancel", order.orderID, "Canceled")
        );
        item.append(actions);
    }

    return item;
}

function formatDate(value) {
    if (!value) {
        return "";
    }
    return String(value).replace("T", " ");
}

function statusButton(label, orderID, status) {
    const button = document.createElement("button");
    button.type = "button";
    button.textContent = label;
    button.addEventListener("click", () => updateStatus(orderID, status));
    return button;
}

async function updateStatus(orderID, status) {
    try {
        await api("/api/orders/" + orderID + "/status", {
            method: "PUT",
            headers: jsonHeaders,
            body: JSON.stringify({ status })
        });
        setNotice("order-status", "");
        loadOrders();
        loadBooks();
    } catch (error) {
        setNotice("order-status", error.message, true);
    }
}

async function loadInventory() {
    try {
        const [authors, publishers, customers] = await Promise.all([
            api("/api/authors"),
            api("/api/publishers"),
            api("/api/users")
        ]);
        inventoryAuthors = authors || [];
        inventoryPublishers = publishers || [];
        inventoryCustomers = customers || [];
        fillPublisherSelect();
        renderInventoryBooks();
        renderInventoryAuthors();
        renderInventoryPublishers();
        renderInventoryCustomers();
        if (document.getElementById("book-form").dataset.bookID) {
            loadBookLinks(Number(document.getElementById("book-form").dataset.bookID));
        }
    } catch (error) {
        setNotice("book-form-status", error.message, true);
    }
}

function fillPublisherSelect() {
    const select = document.getElementById("book-publisher");
    const current = select.value;
    select.textContent = "";
    for (const publisher of inventoryPublishers) {
        const option = document.createElement("option");
        option.value = String(publisher.PublisherID);
        option.textContent = publisher.PublisherName;
        select.append(option);
    }
    if ([...select.options].some((option) => option.value === current)) {
        select.value = current;
    }
    select.required = inventoryPublishers.length > 0;
}

function renderInventoryBooks() {
    const list = document.getElementById("inventory-books");
    list.textContent = "";
    for (const book of catalog) {
        const item = document.createElement("li");
        const title = document.createElement("p");
        title.textContent = (book.title || "Untitled") + " · " + money(book.price) + " · " + book.quantity + " in stock";

        const actions = document.createElement("p");
        actions.className = "actions";
        const edit = document.createElement("button");
        edit.type = "button";
        edit.textContent = "Edit";
        edit.addEventListener("click", () => startEditBook(book));

        const remove = document.createElement("button");
        remove.type = "button";
        remove.textContent = "Delete";
        remove.addEventListener("click", () => deleteBook(book.BookID));

        const change = document.createElement("input");
        change.type = "number";
        change.step = "1";
        change.value = "1";
        change.setAttribute("aria-label", "Stock change for " + (book.title || "book"));

        const adjust = document.createElement("button");
        adjust.type = "button";
        adjust.textContent = "Adjust stock";
        adjust.addEventListener("click", () => adjustQuantity(book.BookID, Number(change.value)));

        actions.append(edit, remove, change, adjust);
        item.append(title, actions);
        list.append(item);
    }
}

function renderInventoryAuthors() {
    const list = document.getElementById("inventory-authors");
    list.textContent = "";
    for (const author of inventoryAuthors) {
        const item = document.createElement("li");
        const name = document.createElement("p");
        name.textContent = author.FirstName + " " + author.LastName
            + (author.PenName ? " · " + author.PenName : "");
        const actions = document.createElement("p");
        actions.className = "actions";
        const edit = document.createElement("button");
        edit.type = "button";
        edit.textContent = "Edit";
        edit.addEventListener("click", () => startEditAuthor(author));
        const remove = document.createElement("button");
        remove.type = "button";
        remove.textContent = "Delete";
        remove.addEventListener("click", () => deleteAuthor(author.AuthorID));
        actions.append(edit, remove);
        item.append(name, actions);
        list.append(item);
    }
}

function renderInventoryPublishers() {
    const list = document.getElementById("inventory-publishers");
    list.textContent = "";
    for (const publisher of inventoryPublishers) {
        const item = document.createElement("li");
        const name = document.createElement("p");
        name.textContent = publisher.PublisherName + " · " + (publisher.PublisherLanguage || "");
        const actions = document.createElement("p");
        actions.className = "actions";
        const edit = document.createElement("button");
        edit.type = "button";
        edit.textContent = "Edit";
        edit.addEventListener("click", () => startEditPublisher(publisher));
        const remove = document.createElement("button");
        remove.type = "button";
        remove.textContent = "Delete";
        remove.addEventListener("click", () => deletePublisher(publisher.PublisherID));
        actions.append(edit, remove);
        item.append(name, actions);
        list.append(item);
    }
}

function isStaffAccount(account) {
    return Boolean(account.staff ?? account.isStaff);
}

function renderInventoryCustomers() {
    const list = document.getElementById("inventory-customers");
    list.textContent = "";
    for (const customer of inventoryCustomers) {
        const item = document.createElement("li");
        const name = document.createElement("p");
        name.textContent = customer.firstName + " " + customer.lastName
            + " · " + customer.email
            + " · " + (isStaffAccount(customer) ? "Staff" : "Customer");
        const actions = document.createElement("p");
        actions.className = "actions";
        const edit = document.createElement("button");
        edit.type = "button";
        edit.textContent = "Edit";
        edit.addEventListener("click", () => startEditCustomer(customer));
        actions.append(edit);
        item.append(name, actions);
        list.append(item);
    }
}

function startEditCustomer(customer) {
    const form = document.getElementById("customer-form");
    form.hidden = false;
    form.dataset.userID = String(customer.userID);
    form.elements.firstName.value = customer.firstName || "";
    form.elements.lastName.value = customer.lastName || "";
    form.elements.email.value = customer.email || "";
    form.elements.password.value = "";
    form.elements.staff.checked = isStaffAccount(customer);
    setNotice("customer-form-status", "");
    form.scrollIntoView({ block: "nearest" });
}

function resetCustomerForm() {
    const form = document.getElementById("customer-form");
    form.reset();
    delete form.dataset.userID;
    form.hidden = true;
}

function startEditBook(book) {
    const form = document.getElementById("book-form");
    form.dataset.bookID = String(book.BookID);
    form.elements.title.value = book.title || "";
    form.elements.price.value = book.price;
    form.elements.genre.value = book.genre || "";
    form.elements.quantity.value = book.quantity;
    form.elements.isbn.value = book.ISBN || "";
    ensureOption(form.elements.bookStatus, book.BookStatus || "Available");
    ensureOption(form.elements.publisherID, String(book.PublisherID));
    document.getElementById("book-submit").textContent = "Save book";
    document.getElementById("book-cancel").hidden = false;
    document.getElementById("book-links").hidden = false;
    setNotice("book-form-status", "");
    loadBookLinks(book.BookID);
    form.scrollIntoView({ block: "nearest" });
}

function ensureOption(select, value) {
    if (value == null || value === "") {
        return;
    }
    if (![...select.options].some((option) => option.value === String(value))) {
        const option = document.createElement("option");
        option.value = String(value);
        option.textContent = String(value);
        select.append(option);
    }
    select.value = String(value);
}

function resetBookForm() {
    const form = document.getElementById("book-form");
    form.reset();
    delete form.dataset.bookID;
    document.getElementById("book-submit").textContent = "Add book";
    document.getElementById("book-cancel").hidden = true;
    document.getElementById("book-links").hidden = true;
    document.getElementById("link-list").textContent = "";
}

async function loadBookLinks(bookID) {
    const authors = await api("/api/books/" + bookID + "/authors") || [];
    const list = document.getElementById("link-list");
    list.textContent = "";
    const linked = new Set(authors.map((author) => author.AuthorID));
    for (const author of authors) {
        const item = document.createElement("li");
        const name = document.createElement("span");
        name.textContent = authorName(author);
        const button = document.createElement("button");
        button.type = "button";
        button.textContent = "Unlink";
        button.addEventListener("click", () => unlinkAuthor(bookID, author.AuthorID));
        const actions = document.createElement("p");
        actions.className = "actions";
        actions.append(button);
        item.append(name, actions);
        list.append(item);
    }

    const select = document.getElementById("link-author");
    select.textContent = "";
    for (const author of inventoryAuthors) {
        if (linked.has(author.AuthorID)) {
            continue;
        }
        const option = document.createElement("option");
        option.value = String(author.AuthorID);
        option.textContent = authorName(author);
        select.append(option);
    }
}

function startEditAuthor(author) {
    const form = document.getElementById("author-form");
    form.dataset.authorID = String(author.AuthorID);
    form.elements.firstName.value = author.FirstName || "";
    form.elements.lastName.value = author.LastName || "";
    form.elements.penName.value = author.PenName || "";
    document.getElementById("author-submit").textContent = "Save author";
    document.getElementById("author-cancel").hidden = false;
}

function resetAuthorForm() {
    const form = document.getElementById("author-form");
    form.reset();
    delete form.dataset.authorID;
    document.getElementById("author-submit").textContent = "Add author";
    document.getElementById("author-cancel").hidden = true;
}

function startEditPublisher(publisher) {
    const form = document.getElementById("publisher-form");
    form.dataset.publisherID = String(publisher.PublisherID);
    form.elements.publisherName.value = publisher.PublisherName || "";
    form.elements.publisherLanguage.value = publisher.PublisherLanguage || "";
    document.getElementById("publisher-submit").textContent = "Save publisher";
    document.getElementById("publisher-cancel").hidden = false;
}

function resetPublisherForm() {
    const form = document.getElementById("publisher-form");
    form.reset();
    delete form.dataset.publisherID;
    document.getElementById("publisher-submit").textContent = "Add publisher";
    document.getElementById("publisher-cancel").hidden = true;
}

async function refreshInventory() {
    await loadBooks();
    if (currentSection === "inventory") {
        await loadInventory();
    }
}

async function deleteBook(bookID) {
    try {
        await api("/api/books/" + bookID, { method: "DELETE" });
        if (document.getElementById("book-form").dataset.bookID === String(bookID)) {
            resetBookForm();
        }
        setNotice("book-form-status", "Book deleted.");
        await refreshInventory();
    } catch (error) {
        setNotice("book-form-status", error.message, true);
    }
}

async function adjustQuantity(bookID, change) {
    if (!Number.isInteger(change) || change === 0) {
        setNotice("book-form-status", "Enter a non-zero whole number.", true);
        return;
    }
    try {
        await api("/api/books/" + bookID + "/quantity", {
            method: "PATCH",
            headers: jsonHeaders,
            body: JSON.stringify({ change })
        });
        setNotice("book-form-status", "Stock updated.");
        await refreshInventory();
    } catch (error) {
        setNotice("book-form-status", error.message, true);
    }
}

async function unlinkAuthor(bookID, authorID) {
    try {
        await api("/api/books/" + bookID + "/authors/" + authorID, { method: "DELETE" });
        await loadBookLinks(bookID);
        await loadBooks();
    } catch (error) {
        setNotice("book-form-status", error.message, true);
    }
}

async function deleteAuthor(authorID) {
    try {
        await api("/api/authors/" + authorID, { method: "DELETE" });
        if (document.getElementById("author-form").dataset.authorID === String(authorID)) {
            resetAuthorForm();
        }
        setNotice("author-form-status", "Author deleted.");
        await refreshInventory();
    } catch (error) {
        setNotice("author-form-status", error.message, true);
    }
}

async function deletePublisher(publisherID) {
    try {
        await api("/api/publishers/" + publisherID, { method: "DELETE" });
        if (document.getElementById("publisher-form").dataset.publisherID === String(publisherID)) {
            resetPublisherForm();
        }
        setNotice("publisher-form-status", "Publisher deleted.");
        await refreshInventory();
    } catch (error) {
        setNotice("publisher-form-status", error.message, true);
    }
}

function bindEvents() {
    document.getElementById("search").addEventListener("input", renderCatalog);
    document.getElementById("detail-back").addEventListener("click", () => showSection("catalog"));

    document.getElementById("review-form").addEventListener("submit", async (event) => {
        event.preventDefault();
        if (!user || !activeBook) {
            return;
        }
        const form = event.currentTarget;
        const data = new FormData(form);
        const button = form.querySelector("button[type=submit]");
        button.disabled = true;
        try {
            await api("/api/reviews", {
                method: "POST",
                headers: jsonHeaders,
                body: JSON.stringify({
                    userID: user.userID,
                    bookID: activeBook.BookID,
                    rating: Number(data.get("rating")),
                    reviewMessage: data.get("reviewMessage")
                })
            });
            form.reset();
            const reviews = await api("/api/reviews/book/" + activeBook.BookID);
            renderReviews(reviews || []);
            setNotice("review-status", "Review published.");
        } catch (error) {
            setNotice("review-status", error.message, true);
        } finally {
            button.disabled = false;
        }
    });

    document.getElementById("checkout-form").addEventListener("submit", async (event) => {
        event.preventDefault();
        if (!user || user.isStaff) {
            return;
        }
        const form = event.currentTarget;
        const cart = readCart();
        const data = new FormData(form);
        const button = form.querySelector("button[type=submit]");
        button.disabled = true;
        try {
            const order = await api("/api/orders", {
                method: "POST",
                headers: jsonHeaders,
                body: JSON.stringify({
                    userID: user.userID,
                    shippingAddress: data.get("shippingAddress"),
                    items: cart.map((line) => ({ bookID: line.bookID, quantity: line.quantity }))
                })
            });
            saveCart([]);
            form.reset();
            renderNav();
            const total = money(order.totalCost);
            renderCart("Order " + order.orderID + " placed." + (total ? " Total " + total + "." : ""));
            loadBooks();
        } catch (error) {
            setNotice("cart-status", error.message, true);
        } finally {
            button.disabled = false;
        }
    });

    document.getElementById("book-form").addEventListener("submit", async (event) => {
        event.preventDefault();
        const form = event.currentTarget;
        const data = new FormData(form);
        if (!data.get("publisherID")) {
            setNotice("book-form-status", "Add a publisher before adding a book.", true);
            return;
        }
        const body = {
            title: data.get("title"),
            price: Number(data.get("price")),
            genre: data.get("genre"),
            quantity: Number(data.get("quantity")),
            isbn: data.get("isbn"),
            bookStatus: data.get("bookStatus"),
            publisherID: Number(data.get("publisherID"))
        };
        const button = document.getElementById("book-submit");
        button.disabled = true;
        try {
            if (form.dataset.bookID) {
                await api("/api/books/" + form.dataset.bookID, {
                    method: "PUT",
                    headers: jsonHeaders,
                    body: JSON.stringify(body)
                });
                setNotice("book-form-status", "Book saved.");
            } else {
                await api("/api/books", {
                    method: "POST",
                    headers: jsonHeaders,
                    body: JSON.stringify(body)
                });
                setNotice("book-form-status", "Book added.");
                resetBookForm();
            }
            await refreshInventory();
        } catch (error) {
            setNotice("book-form-status", error.message, true);
        } finally {
            button.disabled = false;
        }
    });

    document.getElementById("book-cancel").addEventListener("click", () => {
        resetBookForm();
        setNotice("book-form-status", "");
    });

    document.getElementById("link-author-button").addEventListener("click", async () => {
        const bookID = document.getElementById("book-form").dataset.bookID;
        const authorID = Number(document.getElementById("link-author").value);
        if (!bookID || !authorID) {
            setNotice("book-form-status", "Choose an author to link.", true);
            return;
        }
        try {
            await api("/api/books/" + bookID + "/authors", {
                method: "POST",
                headers: jsonHeaders,
                body: JSON.stringify({ authorID })
            });
            await loadBookLinks(Number(bookID));
            await loadBooks();
            setNotice("book-form-status", "Author linked.");
        } catch (error) {
            setNotice("book-form-status", error.message, true);
        }
    });

    document.getElementById("author-form").addEventListener("submit", async (event) => {
        event.preventDefault();
        const form = event.currentTarget;
        const data = new FormData(form);
        const penName = String(data.get("penName") || "").trim();
        const body = {
            firstName: data.get("firstName"),
            lastName: data.get("lastName"),
            penName
        };
        const button = document.getElementById("author-submit");
        button.disabled = true;
        try {
            if (form.dataset.authorID) {
                await api("/api/authors/" + form.dataset.authorID, {
                    method: "PUT",
                    headers: jsonHeaders,
                    body: JSON.stringify(body)
                });
                setNotice("author-form-status", "Author saved.");
            } else {
                await api("/api/authors", {
                    method: "POST",
                    headers: jsonHeaders,
                    body: JSON.stringify(body)
                });
                setNotice("author-form-status", "Author added.");
            }
            resetAuthorForm();
            await refreshInventory();
        } catch (error) {
            setNotice("author-form-status", error.message, true);
        } finally {
            button.disabled = false;
        }
    });

    document.getElementById("author-cancel").addEventListener("click", () => {
        resetAuthorForm();
        setNotice("author-form-status", "");
    });

    document.getElementById("publisher-form").addEventListener("submit", async (event) => {
        event.preventDefault();
        const form = event.currentTarget;
        const data = new FormData(form);
        const body = {
            publisherName: data.get("publisherName"),
            publisherLanguage: data.get("publisherLanguage")
        };
        const button = document.getElementById("publisher-submit");
        button.disabled = true;
        try {
            if (form.dataset.publisherID) {
                await api("/api/publishers/" + form.dataset.publisherID, {
                    method: "PUT",
                    headers: jsonHeaders,
                    body: JSON.stringify(body)
                });
                setNotice("publisher-form-status", "Publisher saved.");
            } else {
                await api("/api/publishers", {
                    method: "POST",
                    headers: jsonHeaders,
                    body: JSON.stringify(body)
                });
                setNotice("publisher-form-status", "Publisher added.");
            }
            resetPublisherForm();
            await refreshInventory();
        } catch (error) {
            setNotice("publisher-form-status", error.message, true);
        } finally {
            button.disabled = false;
        }
    });

    document.getElementById("publisher-cancel").addEventListener("click", () => {
        resetPublisherForm();
        setNotice("publisher-form-status", "");
    });

    document.getElementById("customer-cancel").addEventListener("click", () => {
        resetCustomerForm();
        setNotice("customer-form-status", "");
    });

    document.getElementById("customer-form").addEventListener("submit", async (event) => {
        event.preventDefault();
        const form = event.currentTarget;
        const data = new FormData(form);
        const body = {
            firstName: data.get("firstName"),
            lastName: data.get("lastName"),
            email: data.get("email"),
            staff: form.elements.staff.checked
        };
        const password = String(data.get("password") || "").trim();
        if (password) {
            body.password = password;
        }
        const button = form.querySelector("button[type=submit]");
        button.disabled = true;
        try {
            await api("/api/users/" + form.dataset.userID, {
                method: "PUT",
                headers: jsonHeaders,
                body: JSON.stringify(body)
            });
            setNotice("customer-form-status", "Customer saved.");
            resetCustomerForm();
            await refreshInventory();
        } catch (error) {
            setNotice("customer-form-status", error.message, true);
        } finally {
            button.disabled = false;
        }
    });
}
