
// ==========================================
// TrackEase - Delivery Personnel Dashboard
// ==========================================

const API_BASE = "/api/shipments";

let assignedShipments = [];
let gpsWatchId = null;
let selectedGpsShipment = "";

// ==========================================
// CSRF SECURITY
// ==========================================

async function getCsrfToken() {
    const response = await fetch("/api/auth/csrf");

    if (!response.ok) {
        throw new Error("Unable to retrieve security token.");
    }

    const data = await response.json();

    return data.token;
}

// DOM elements
const shipmentContainer = document.getElementById("shipmentContainer");
const totalShipmentsElement = document.getElementById("totalShipments");
const pendingShipmentsElement = document.getElementById("pendingShipments");
const outForDeliveryElement = document.getElementById("outForDelivery");
const deliveredShipmentsElement = document.getElementById("deliveredShipments");

const searchInput = document.getElementById("searchInput");
const refreshButton = document.getElementById("refreshButton");

const gpsShipmentSelect = document.getElementById("gpsShipment");
const startGpsButton = document.getElementById("startGpsButton");
const stopGpsButton = document.getElementById("stopGpsButton");
const gpsMessage = document.getElementById("gpsMessage");
const gpsCoordinates = document.getElementById("gpsCoordinates");


// ==========================================
// INITIALIZE DASHBOARD
// ==========================================

document.addEventListener("DOMContentLoaded", () => {

    refreshButton.addEventListener("click", loadAssignedShipments);
    searchInput.addEventListener("input", renderShipments);

    startGpsButton.addEventListener("click", startGpsSharing);
    stopGpsButton.addEventListener("click", stopGpsSharing);

    loadAssignedShipments();

    // Refresh dashboard every 15 seconds
    setInterval(loadAssignedShipments, 15000);
});


// ==========================================
// LOAD ASSIGNED SHIPMENTS
// ==========================================

async function loadAssignedShipments() {
    try {
        shipmentContainer.textContent = "Loading assigned shipments...";

        const response = await fetch(
            `${API_BASE}/assigned`
        );

        if (!response.ok) {
            throw new Error(`Server returned HTTP ${response.status}`);
        }

        assignedShipments = await response.json();
        const deliveryId = assignedShipments.length > 0
            ? assignedShipments[0].deliveryPersonId
            : "No assignments";

        document.getElementById("deliveryPersonName").textContent =
            deliveryId;

        document.getElementById("deliveryId").textContent =
            deliveryId;

        updateStatistics();
        updateGpsShipmentOptions();
        renderShipments();

    } catch (error) {
        console.error("Unable to load shipments:", error);

        shipmentContainer.textContent =
            "Unable to load shipments. Check whether the Spring Boot server is running.";
    }
}


// ==========================================
// UPDATE DASHBOARD STATISTICS
// ==========================================

function updateStatistics() {
    const total = assignedShipments.length;

    const delivered = assignedShipments.filter(
        shipment => shipment.status === "DELIVERED"
    ).length;

    const outForDelivery = assignedShipments.filter(
        shipment => shipment.status === "OUT_FOR_DELIVERY"
    ).length;

    const pending = assignedShipments.filter(
        shipment =>
            ["BOOKED", "PICKED_UP", "IN_TRANSIT"].includes(shipment.status)
    ).length;

    totalShipmentsElement.textContent = total;
    pendingShipmentsElement.textContent = pending;
    outForDeliveryElement.textContent = outForDelivery;
    deliveredShipmentsElement.textContent = delivered;
}


// ==========================================
// RENDER SHIPMENT CARDS
// ==========================================

function renderShipments() {
    const searchTerm = searchInput.value.trim().toLowerCase();

    const filteredShipments = assignedShipments.filter(shipment =>
        shipment.trackingNumber.toLowerCase().includes(searchTerm)
    );

    shipmentContainer.replaceChildren();

    if (filteredShipments.length === 0) {
        const emptyMessage = document.createElement("div");
        emptyMessage.className = "loading";
        emptyMessage.textContent = searchTerm
            ? "No matching shipments found."
            : "No shipments are currently assigned to you.";

        shipmentContainer.appendChild(emptyMessage);
        return;
    }

    filteredShipments.forEach(shipment => {
        shipmentContainer.appendChild(createShipmentCard(shipment));
    });
}


function createShipmentCard(shipment) {
    const card = document.createElement("div");
    card.className = "shipment-card";

    const header = document.createElement("div");
    header.className = "shipment-card-header";

    const tracking = document.createElement("h3");
    tracking.textContent = shipment.trackingNumber;

    const status = document.createElement("span");
    status.className = `status-badge ${shipment.status.toLowerCase().replaceAll("_", "-")}`;
    status.textContent = shipment.status.replaceAll("_", " ");

    header.append(tracking, status);

    const details = document.createElement("div");
    details.className = "shipment-details";

    addDetail(details, "Sender", shipment.senderName);
    addDetail(details, "Receiver", shipment.receiverName);
    addDetail(details, "Destination", shipment.destination);
    addDetail(details, "Delivery Person", shipment.deliveryPersonId);

    const progressContainer = document.createElement("div");
    progressContainer.className = "progress-container";

    const progressLabel = document.createElement("p");
    progressLabel.textContent = "Delivery Progress";

    const progressBar = document.createElement("div");
    progressBar.className = "progress-bar";

    const progressFill = document.createElement("div");
    progressFill.className = "progress-fill";
    progressFill.style.width = `${getProgress(shipment.status)}%`;

    progressBar.appendChild(progressFill);
    progressContainer.append(progressLabel, progressBar);

    const controls = document.createElement("div");
    controls.className = "shipment-controls";

    const statusSelect = document.createElement("select");
    statusSelect.className = "status-select";

    const allowedStatuses = [
        "BOOKED",
        "PICKED_UP",
        "IN_TRANSIT",
        "OUT_FOR_DELIVERY",
        "DELIVERED"
    ];

    allowedStatuses.forEach(value => {
        const option = document.createElement("option");
        option.value = value;
        option.textContent = value.replaceAll("_", " ");
        option.selected = value === shipment.status;
        statusSelect.appendChild(option);
    });

    const updateButton = document.createElement("button");
    updateButton.type = "button";
    updateButton.textContent = "Update Status";
    updateButton.className = "update-status-button";

    updateButton.addEventListener("click", async () => {
        await updateShipmentStatus(
            shipment.trackingNumber,
            statusSelect.value,
            updateButton
        );
    });

    controls.append(statusSelect, updateButton);

    card.append(header, details, progressContainer, controls);

    return card;
}


// ==========================================
// ADD SHIPMENT DETAIL SAFELY
// ==========================================

function addDetail(container, label, value) {
    const detail = document.createElement("p");

    const strong = document.createElement("strong");
    strong.textContent = `${label}: `;

    const span = document.createElement("span");
    span.textContent = value ?? "Not available";

    detail.append(strong, span);
    container.appendChild(detail);
}


// ==========================================
// DELIVERY PROGRESS
// ==========================================

function getProgress(status) {
    const progress = {
        BOOKED: 10,
        PICKED_UP: 25,
        IN_TRANSIT: 50,
        OUT_FOR_DELIVERY: 80,
        DELIVERED: 100
    };

    return progress[status] ?? 0;
}


// ==========================================
// UPDATE SHIPMENT STATUS
// ==========================================


async function updateShipmentStatus(trackingNumber, newStatus, button) {
    try {
        button.disabled = true;
        button.textContent = "Updating...";

        const csrfToken = await getCsrfToken();

        const response = await fetch(
            `${API_BASE}/${encodeURIComponent(trackingNumber)}/status?status=${encodeURIComponent(newStatus)}`,
            {
                method: "PATCH",
                headers: {
                    "X-XSRF-TOKEN": csrfToken
                }
            }
        );

        if (!response.ok) {
            throw new Error(`Status update failed: HTTP ${response.status}`);
        }

        alert("Shipment status updated successfully!");

        await loadAssignedShipments();

    } catch (error) {
        console.error("Status update error:", error);
        alert("Unable to update shipment status. Please try again.");
    } finally {
        button.disabled = false;
        button.textContent = "Update Status";
    }
}



// ==========================================
// UPDATE GPS SHIPMENT DROPDOWN
// ==========================================

function updateGpsShipmentOptions() {
    const previousSelection = gpsShipmentSelect.value;

    gpsShipmentSelect.replaceChildren();

    const defaultOption = document.createElement("option");
    defaultOption.value = "";
    defaultOption.textContent = "Select shipment";
    gpsShipmentSelect.appendChild(defaultOption);

    assignedShipments.forEach(shipment => {
        const option = document.createElement("option");
        option.value = shipment.trackingNumber;
        option.textContent = shipment.trackingNumber;
        gpsShipmentSelect.appendChild(option);
    });

    const selectionStillExists = assignedShipments.some(
        shipment => shipment.trackingNumber === previousSelection
    );

    if (selectionStillExists) {
        gpsShipmentSelect.value = previousSelection;
    }
}


// ==========================================
// START GPS SHARING
// ==========================================

function startGpsSharing() {
    if (gpsWatchId !== null) {
        gpsMessage.textContent = "GPS sharing is already active.";
        return;
    }

    const trackingNumber = gpsShipmentSelect.value;

    if (!trackingNumber) {
        gpsMessage.textContent = "Please select a shipment first.";
        return;
    }

    if (!navigator.geolocation) {
        gpsMessage.textContent =
            "Your browser does not support GPS location access.";
        return;
    }

    selectedGpsShipment = trackingNumber;

    gpsMessage.textContent = "Requesting GPS permission...";

    gpsWatchId = navigator.geolocation.watchPosition(
        async position => {
            const latitude = position.coords.latitude;
            const longitude = position.coords.longitude;

            gpsCoordinates.textContent =
                `Latitude: ${latitude.toFixed(6)} | Longitude: ${longitude.toFixed(6)}`;

            await sendGpsLocation(
                selectedGpsShipment,
                latitude,
                longitude
            );
        },

        error => {
            console.error("GPS error:", error);

            const messages = {
                1: "Location permission denied. Please allow location access.",
                2: "Your current location is unavailable.",
                3: "GPS request timed out. Please try again."
            };

            gpsMessage.textContent =
                messages[error.code] || "Unable to access GPS location.";

            stopGpsSharing();
        },

        {
            enableHighAccuracy: true,
            maximumAge: 5000,
            timeout: 15000
        }
    );

    startGpsButton.disabled = true;
    stopGpsButton.disabled = false;
    gpsShipmentSelect.disabled = true;

    gpsMessage.textContent =
        `GPS sharing started for ${trackingNumber}.`;
}


// ==========================================
// SEND GPS LOCATION TO BACKEND
// ==========================================


async function sendGpsLocation(trackingNumber, latitude, longitude) {
    try {
        const csrfToken = await getCsrfToken();

        const response = await fetch(
            `${API_BASE}/${encodeURIComponent(trackingNumber)}/location`,
            {
                method: "POST",
                headers: {
                    "Content-Type": "application/json",
                    "X-XSRF-TOKEN": csrfToken
                },
                body: JSON.stringify({
                    latitude: latitude,
                    longitude: longitude
                })
            }
        );

        if (!response.ok) {
            throw new Error(`GPS update failed: HTTP ${response.status}`);
        }

        gpsMessage.textContent =
            `Location successfully shared for ${trackingNumber}.`;

    } catch (error) {
        console.error("Unable to send GPS location:", error);

        gpsMessage.textContent =
            "GPS was received by the browser but could not be sent to the server.";
    }
}



// ==========================================
// STOP GPS SHARING
// ==========================================

function stopGpsSharing() {
    if (gpsWatchId !== null) {
        navigator.geolocation.clearWatch(gpsWatchId);
        gpsWatchId = null;
    }

    startGpsButton.disabled = false;
    stopGpsButton.disabled = true;
    gpsShipmentSelect.disabled = false;

    gpsMessage.textContent = "GPS sharing is currently inactive.";

    selectedGpsShipment = "";
}
