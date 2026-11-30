
let allShipments = [];

// Get a fresh CSRF token from the backend
async function getCsrfToken() {
    const response = await fetch("/api/auth/csrf");

    if (!response.ok) {
        throw new Error("Unable to retrieve security token.");
    }

    const data = await response.json();
    return data.token;
}

async function loadShipments() {
    const message = document.getElementById("message");
    const table = document.getElementById("shipmentTable");

    message.textContent = "";
    table.innerHTML = '<tr><td colspan="6">Loading shipments...</td></tr>';

    try {
        const response = await fetch("/api/shipments");

        if (!response.ok) {
            throw new Error("Unable to load shipments.");
        }

        allShipments = await response.json();

        updateStatistics();
        displayShipments();

    } catch (error) {
        table.innerHTML = "";
        message.textContent = error.message;
    }
}

function updateStatistics() {
    document.getElementById("totalShipments").textContent =
        allShipments.length;

    document.getElementById("bookedShipments").textContent =
        allShipments.filter(s => s.status === "BOOKED").length;

    document.getElementById("transitShipments").textContent =
        allShipments.filter(s => s.status === "IN_TRANSIT").length;

    document.getElementById("deliveredShipments").textContent =
        allShipments.filter(s => s.status === "DELIVERED").length;
}

function displayShipments() {
    const table = document.getElementById("shipmentTable");

    const search = document.getElementById("searchInput")
        .value.toLowerCase();

    const status = document.getElementById("statusFilter").value;

    const filtered = allShipments.filter(shipment => {
        const matchesSearch =
            String(shipment.trackingNumber).toLowerCase().includes(search) ||
            String(shipment.receiverName).toLowerCase().includes(search);

        const matchesStatus =
            status === "ALL" || shipment.status === status;

        return matchesSearch && matchesStatus;
    });

    if (filtered.length === 0) {
        table.innerHTML =
            '<tr><td colspan="6">No shipments found.</td></tr>';
        return;
    }

    table.innerHTML = filtered.map(shipment => `
        <tr>
            <td>${escapeHtml(shipment.trackingNumber)}</td>
            <td>${escapeHtml(shipment.receiverName)}</td>
            <td>${escapeHtml(shipment.destination)}</td>

            <td>
                <span class="status">
                    ${escapeHtml(shipment.status.replaceAll("_", " "))}
                </span>
            </td>

            <td>
                ${shipment.createdAt
        ? new Date(shipment.createdAt).toLocaleString()
        : "-"}
            </td>

            <td>
                <select id="status-${escapeHtml(shipment.trackingNumber)}">
                    <option value="BOOKED" ${shipment.status === "BOOKED" ? "selected" : ""}>Booked</option>
                    <option value="PICKED_UP" ${shipment.status === "PICKED_UP" ? "selected" : ""}>Picked Up</option>
                    <option value="IN_TRANSIT" ${shipment.status === "IN_TRANSIT" ? "selected" : ""}>In Transit</option>
                    <option value="OUT_FOR_DELIVERY" ${shipment.status === "OUT_FOR_DELIVERY" ? "selected" : ""}>Out for Delivery</option>
                    <option value="DELIVERED" ${shipment.status === "DELIVERED" ? "selected" : ""}>Delivered</option>
                </select>

                <button class="update-btn"
                    data-tracking="${escapeHtml(shipment.trackingNumber)}">
                    Update
                </button>

                <br>

                <a class="action-link"
                   href="index.html?tracking=${encodeURIComponent(shipment.trackingNumber)}">
                   Track
                </a>
            </td>
        </tr>
    `).join("");

    document.querySelectorAll(".update-btn").forEach(button => {
        button.addEventListener("click", () => {
            updateShipmentStatus(button.dataset.tracking);
        });
    });
}

async function updateShipmentStatus(trackingNumber) {
    const select = document.getElementById(`status-${trackingNumber}`);
    const newStatus = select.value;
    const message = document.getElementById("message");

    try {
        // Retrieve CSRF token before modifying shipment data
        const csrfToken = await getCsrfToken();

        const response = await fetch(
            `/api/shipments/${encodeURIComponent(trackingNumber)}/status?status=${encodeURIComponent(newStatus)}`,
            {
                method: "PATCH",
                headers: {
                    "X-XSRF-TOKEN": csrfToken
                }
            }
        );

        if (!response.ok) {
            const errorText = await response.text();
            throw new Error(errorText || "Status update failed.");
        }

        await loadShipments();
        message.textContent = "Shipment status updated successfully!";


    } catch (error) {
        message.textContent = error.message;
    }
}

function escapeHtml(value) {
    return String(value ?? "").replace(/[&<>"']/g, char => ({
        "&": "&amp;",
        "<": "&lt;",
        ">": "&gt;",
        '"': "&quot;",
        "'": "&#39;"
    })[char]);
}

document.getElementById("searchInput")
    .addEventListener("input", displayShipments);

document.getElementById("statusFilter")
    .addEventListener("change", displayShipments);

loadShipments();
