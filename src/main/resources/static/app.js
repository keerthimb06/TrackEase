let map, marker, activeTracking;
const form = document.getElementById('trackForm');
const message = document.getElementById('message');
const result = document.getElementById('result');

function initMap() {
  if (map) return;
  map = L.map('map').setView([20.5937, 78.9629], 4);
  L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
    attribution: '&copy; OpenStreetMap contributors'
  }).addTo(map);
}

async function refreshShipment() {
  if (!activeTracking) return;
  try {
    const response = await fetch(`/api/shipments/${encodeURIComponent(activeTracking)}`);
    if (!response.ok) throw new Error('Shipment not found');
    const shipment = await response.json();
    document.getElementById('status').textContent = shipment.status.replaceAll('_', ' ').toLowerCase();
    document.getElementById('destination').textContent = `Destination: ${shipment.destination}`;
    document.getElementById('trackingLabel').textContent = shipment.trackingNumber;
    if (shipment.latitude != null && shipment.longitude != null) {
      const point = [shipment.latitude, shipment.longitude];
      if (!marker) marker = L.marker(point).addTo(map);
      marker.setLatLng(point);
      map.setView(point, 14);
      document.getElementById('mapHint').textContent = 'Latest courier GPS position';
      document.getElementById('updatedAt').textContent =
        shipment.lastLocationAt ? `Last location update: ${new Date(shipment.lastLocationAt).toLocaleString()}` : '';
    } else {
      document.getElementById('mapHint').textContent = 'Waiting for the courier’s first GPS update…';
      document.getElementById('updatedAt').textContent = 'No GPS location has been shared yet.';
    }
  } catch (error) {
    message.textContent = error.message;
    result.classList.add('hidden');
  }
}

form.addEventListener('submit', async (event) => {
  event.preventDefault();
  activeTracking = document.getElementById('trackingInput').value.trim();
  if (!activeTracking) return;
  initMap();
  if (marker) { map.removeLayer(marker); marker = null; }
  result.classList.remove('hidden');
  message.textContent = 'Looking up your shipment…';
  await refreshShipment();
  message.textContent = 'Tracking updates refresh automatically every 5 seconds.';
});
setInterval(refreshShipment, 5000);
