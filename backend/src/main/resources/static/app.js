const statusEl = document.getElementById("status");
const listEl = document.getElementById("book-list");

async function loadBooks() {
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

loadBooks();
