const express = require('express');
const cors = require('cors');

const app = express();
const PORT = process.env.PORT || 3000;

// Enable CORS so Android apps can connect without blocks
app.use(cors());
// Parse JSON payloads
app.use(express.json({ limit: '10mb' }));

// In-memory store for game rooms
const rooms = new Map();

// Helper to log with timestamps
function log(msg) {
  console.log(`[${new Date().toISOString()}] ${msg}`);
}

// Global middleware for logging requests
app.use((req, res, next) => {
  log(`${req.method} ${req.url} - IP: ${req.ip}`);
  next();
});

// Root check endpoint
app.get('/', (req, res) => {
  res.json({
    status: "active",
    message: "Welcome to the Ink & Fate multiplayer synchronization scroll.",
    activeRoomsCount: rooms.size
  });
});

// GET: Retrieve a game room state
app.get('/room/:roomCode', (req, res) => {
  const roomCode = req.params.roomCode.trim().toUpperCase();
  log(`Fetching room: ${roomCode}`);

  if (rooms.has(roomCode)) {
    res.json(rooms.get(roomCode));
  } else {
    log(`Room not found: ${roomCode}`);
    res.status(404).json({ error: `Room ${roomCode} not found.` });
  }
});

// PUT: Save or update a game room state
app.put('/room/:roomCode', (req, res) => {
  const roomCode = req.params.roomCode.trim().toUpperCase();
  const roomState = req.body;

  log(`Saving room: ${roomCode} with ${roomState.players ? roomState.players.length : 0} players`);

  // Simple validation to ensure we received proper JSON representation
  if (!roomState || typeof roomState !== 'object') {
    return res.status(400).json({ error: "Invalid room state body" });
  }

  rooms.set(roomCode, roomState);
  res.json({ success: true, roomCode });
});

// DELETE: Delete/reset a room
app.delete('/room/:roomCode', (req, res) => {
  const roomCode = req.params.roomCode.trim().toUpperCase();
  log(`Deleting room: ${roomCode}`);

  if (rooms.has(roomCode)) {
    rooms.delete(roomCode);
    res.json({ success: true, message: `Room ${roomCode} deleted.` });
  } else {
    res.status(404).json({ error: `Room ${roomCode} not found.` });
  }
});

// Start the Express server
app.listen(PORT, '0.0.0.0', () => {
  console.log(`=============================================`);
  console.log(` Ink & Fate Multiplayer Server Started       `);
  console.log(` Port: ${PORT}                               `);
  console.log(` Access URL: http://0.0.0.0:${PORT}          `);
  console.log(`=============================================`);
});
