// Lightweight Node.js / Express Server connecting to MongoDB Atlas
// Run locally:
//   npm install express mongodb cors
//   node server.js

const express = require('express');
const { MongoClient } = require('mongodb');

const app = express();
app.use(express.json());

// Replace with your MongoDB Atlas Connection String from Atlas -> Connect -> Drivers
// e.g., "mongodb+srv://username:password@cluster0.xxxxx.mongodb.net/?retryWrites=true&w=majority"
const MONGODB_URI = process.env.MONGODB_URI || "mongodb+srv://shawnsvkim_db_user:p5BEHscNjSx9zXFI@cluster0.lcarskz.mongodb.net/";
const PORT = process.env.PORT || 3000;

let tasksCollection;

MongoClient.connect(MONGODB_URI)
  .then(client => {
    console.log('Connected to MongoDB Atlas');
    const db = client.db('tasks_db');
    tasksCollection = db.collection('tasks');

    app.listen(PORT, () => console.log(`Server running on port ${PORT}`));
  })
  .catch(err => console.error('MongoDB Connection Error:', err));

// GET all tasks
app.get('/api/tasks', async (req, res) => {
  try {
    const tasks = await tasksCollection.find({}).sort({ taskId: -1 }).toArray();
    res.json(tasks);
  } catch (err) {
    res.status(500).json({ error: err.message });
  }
});

// GET single task by taskId
app.get('/api/tasks/:id', async (req, res) => {
  try {
    const task = await tasksCollection.findOne({ taskId: Number(req.params.id) });
    if (!task) return res.status(404).json({ error: 'Task not found' });
    res.json(task);
  } catch (err) {
    res.status(500).json({ error: err.message });
  }
});

// POST insert task
app.post('/api/tasks', async (req, res) => {
  try {
    const task = req.body;
    await tasksCollection.insertOne(task);
    res.status(201).json(task);
  } catch (err) {
    res.status(500).json({ error: err.message });
  }
});

// PUT update task
app.put('/api/tasks/:id', async (req, res) => {
  try {
    const taskId = Number(req.params.id);
    const { taskName, taskDone } = req.body;
    await tasksCollection.updateOne(
      { taskId },
      { $set: { taskName, taskDone } }
    );
    res.json({ message: 'Task updated successfully' });
  } catch (err) {
    res.status(500).json({ error: err.message });
  }
});

// DELETE task
app.delete('/api/tasks/:id', async (req, res) => {
  try {
    const taskId = Number(req.params.id);
    await tasksCollection.deleteOne({ taskId });
    res.json({ message: 'Task deleted successfully' });
  } catch (err) {
    res.status(500).json({ error: err.message });
  }
});
