const express = require('express');
const cors = require('cors');
const initSqlJs = require('sql.js');
const fs = require('fs');
const path = require('path');

const app = express();
const PORT = 3000;
const DB_PATH = path.join(__dirname, 'illness_management.db');

// Middleware
app.use(cors());
// Increase JSON body limit to 50MB to handle Base64 images
app.use(express.json({ limit: '50mb' }));
app.use(express.urlencoded({ limit: '50mb', extended: true }));

// Serve static files from frontend folder
app.use(express.static(path.join(__dirname, '../frontend')));

let db;

// Initialize SQLite database
async function initDatabase() {
    const SQL = await initSqlJs();
    
    // Load existing database or create new one
    if (fs.existsSync(DB_PATH)) {
        const buffer = fs.readFileSync(DB_PATH);
        db = new SQL.Database(buffer);
        console.log('Database loaded from file');
    } else {
        db = new SQL.Database();
        console.log('New database created');
    }
    
    // Create tables if they don't exist
    db.run(`
        CREATE TABLE IF NOT EXISTS illness_details (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            name TEXT NOT NULL,
            severity INTEGER DEFAULT 1,
            diagnosis_date TEXT,
            image_uri TEXT,
            category TEXT,
            is_chronic INTEGER DEFAULT 0,
            created_at TEXT DEFAULT CURRENT_TIMESTAMP
        )
    `);
    
    db.run(`
        CREATE TABLE IF NOT EXISTS illness_symptoms (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            illness_id INTEGER NOT NULL,
            symptom_name TEXT NOT NULL,
            intensity TEXT,
            duration INTEGER DEFAULT 0,
            FOREIGN KEY (illness_id) REFERENCES illness_details(id) ON DELETE CASCADE
        )
    `);
    
    saveDatabase();
    console.log('Tables created/verified');
}

// Save database to file
function saveDatabase() {
    const data = db.export();
    const buffer = Buffer.from(data);
    fs.writeFileSync(DB_PATH, buffer);
}

// ==================== ILLNESS ENDPOINTS ====================

// GET all illnesses (JsonArray for Volley)
app.get('/api/illnesses', (req, res) => {
    try {
        const illnesses = db.exec(`
            SELECT i.*, 
                   (SELECT COUNT(*) FROM illness_symptoms WHERE illness_id = i.id) as symptom_count
            FROM illness_details i
            ORDER BY i.id DESC
        `);
        
        if (illnesses.length === 0) {
            return res.json([]);
        }
        
        const columns = illnesses[0].columns;
        const rows = illnesses[0].values.map(row => {
            const obj = {};
            columns.forEach((col, idx) => {
                obj[col] = row[idx];
            });
            return obj;
        });
        
        res.json(rows);
    } catch (error) {
        res.status(500).json({ error: error.message });
    }
});

// GET single illness by ID (JsonObject for Volley)
app.get('/api/illnesses/:id', (req, res) => {
    try {
        const { id } = req.params;
        const result = db.exec(`SELECT * FROM illness_details WHERE id = ${id}`);
        
        if (result.length === 0 || result[0].values.length === 0) {
            return res.status(404).json({ error: 'Illness not found' });
        }
        
        const columns = result[0].columns;
        const row = result[0].values[0];
        const illness = {};
        columns.forEach((col, idx) => {
            illness[col] = row[idx];
        });
        
        // Get symptoms for this illness
        const symptomsResult = db.exec(`SELECT * FROM illness_symptoms WHERE illness_id = ${id}`);
        if (symptomsResult.length > 0) {
            const sympCols = symptomsResult[0].columns;
            illness.symptoms = symptomsResult[0].values.map(sympRow => {
                const symp = {};
                sympCols.forEach((col, idx) => {
                    symp[col] = sympRow[idx];
                });
                return symp;
            });
        } else {
            illness.symptoms = [];
        }
        
        res.json(illness);
    } catch (error) {
        res.status(500).json({ error: error.message });
    }
});

// POST create new illness (JsonObject response for Volley)
app.post('/api/illnesses', (req, res) => {
    try {
        const { name, severity, diagnosis_date, image_uri, category, is_chronic, symptoms } = req.body;
        
        if (!name) {
            return res.status(400).json({ error: 'Name is required' });
        }
        
        // Insert illness
        db.run(`
            INSERT INTO illness_details (name, severity, diagnosis_date, image_uri, category, is_chronic)
            VALUES (?, ?, ?, ?, ?, ?)
        `, [name, severity || 1, diagnosis_date || null, image_uri || null, category || null, is_chronic ? 1 : 0]);
        
        // Get the inserted ID
        const idResult = db.exec('SELECT last_insert_rowid() as id');
        const illnessId = idResult[0].values[0][0];
        
        // Insert symptoms if provided
        if (symptoms && Array.isArray(symptoms)) {
            symptoms.forEach(symptom => {
                if (symptom.symptom_name) {
                    db.run(`
                        INSERT INTO illness_symptoms (illness_id, symptom_name, intensity, duration)
                        VALUES (?, ?, ?, ?)
                    `, [illnessId, symptom.symptom_name, symptom.intensity || null, symptom.duration || 0]);
                }
            });
        }
        
        saveDatabase();
        
        res.status(201).json({
            success: true,
            message: 'Illness created successfully',
            id: illnessId,
            name: name
        });
    } catch (error) {
        res.status(500).json({ error: error.message });
    }
});

// PUT update illness
app.put('/api/illnesses/:id', (req, res) => {
    try {
        const { id } = req.params;
        const { name, severity, diagnosis_date, image_uri, category, is_chronic } = req.body;
        
        // Log for debugging
        console.log(`PUT /api/illnesses/${id} - Updating illness`);
        
        // Handle null/undefined values properly
        const updateValues = [
            name || null,
            severity || 1,
            diagnosis_date || null,
            image_uri || null,
            category || null,
            is_chronic ? 1 : 0,
            id
        ];
        
        db.run(`
            UPDATE illness_details 
            SET name = ?, severity = ?, diagnosis_date = ?, image_uri = ?, category = ?, is_chronic = ?
            WHERE id = ?
        `, updateValues);
        
        saveDatabase();
        
        console.log(`PUT /api/illnesses/${id} - Success`);
        
        res.json({
            success: true,
            message: 'Illness updated successfully',
            id: parseInt(id)
        });
    } catch (error) {
        console.error(`PUT /api/illnesses/${req.params.id} - Error:`, error.message);
        res.status(500).json({ error: error.message });
    }
});

// DELETE illness
app.delete('/api/illnesses/:id', (req, res) => {
    try {
        const { id } = req.params;
        
        // Delete symptoms first
        db.run(`DELETE FROM illness_symptoms WHERE illness_id = ?`, [id]);
        // Delete illness
        db.run(`DELETE FROM illness_details WHERE id = ?`, [id]);
        
        saveDatabase();
        
        res.json({
            success: true,
            message: 'Illness deleted successfully'
        });
    } catch (error) {
        res.status(500).json({ error: error.message });
    }
});

// ==================== SYMPTOM ENDPOINTS ====================

// GET symptoms for an illness
app.get('/api/symptoms/:illnessId', (req, res) => {
    try {
        const { illnessId } = req.params;
        const result = db.exec(`SELECT * FROM illness_symptoms WHERE illness_id = ${illnessId}`);
        
        if (result.length === 0) {
            return res.json([]);
        }
        
        const columns = result[0].columns;
        const rows = result[0].values.map(row => {
            const obj = {};
            columns.forEach((col, idx) => {
                obj[col] = row[idx];
            });
            return obj;
        });
        
        res.json(rows);
    } catch (error) {
        res.status(500).json({ error: error.message });
    }
});

// POST create symptom
app.post('/api/symptoms', (req, res) => {
    try {
        const { illness_id, symptom_name, intensity, duration } = req.body;
        
        if (!illness_id || !symptom_name) {
            return res.status(400).json({ error: 'illness_id and symptom_name are required' });
        }
        
        db.run(`
            INSERT INTO illness_symptoms (illness_id, symptom_name, intensity, duration)
            VALUES (?, ?, ?, ?)
        `, [illness_id, symptom_name, intensity || null, duration || 0]);
        
        const idResult = db.exec('SELECT last_insert_rowid() as id');
        const symptomId = idResult[0].values[0][0];
        
        saveDatabase();
        
        res.status(201).json({
            success: true,
            message: 'Symptom created successfully',
            id: symptomId
        });
    } catch (error) {
        res.status(500).json({ error: error.message });
    }
});

// DELETE symptom
app.delete('/api/symptoms/:id', (req, res) => {
    try {
        const { id } = req.params;
        db.run(`DELETE FROM illness_symptoms WHERE id = ?`, [id]);
        saveDatabase();
        
        res.json({
            success: true,
            message: 'Symptom deleted successfully'
        });
    } catch (error) {
        res.status(500).json({ error: error.message });
    }
});

// ==================== TABLE INFO ENDPOINTS ====================

// GET database tables list (for assignment requirement)
app.get('/api/tables', (req, res) => {
    try {
        const result = db.exec(`SELECT name FROM sqlite_master WHERE type='table' AND name NOT LIKE 'sqlite_%'`);
        
        if (result.length === 0) {
            return res.json([]);
        }
        
        const tables = result[0].values.map(row => row[0]);
        res.json(tables);
    } catch (error) {
        res.status(500).json({ error: error.message });
    }
});

// Root route - serves frontend
app.get('/', (req, res) => {
    res.sendFile(path.join(__dirname, '../frontend/index.html'));
});

// Health check
app.get('/api/health', (req, res) => {
    res.json({ status: 'OK', message: 'Illness Management API is running' });
});

// Initialize database and start server
initDatabase().then(() => {
    app.listen(PORT, '0.0.0.0', () => {
        console.log(`\n========================================`);
        console.log(`  Illness Management API Server`);
        console.log(`========================================`);
        console.log(`  Local:    http://localhost:${PORT}`);
        console.log(`  Network:  http://0.0.0.0:${PORT}`);
        console.log(`========================================`);
        console.log(`\nFor Android tethering, use your PC's IP:`);
        console.log(`  http://YOUR_PC_IP:${PORT}/api/illnesses`);
        console.log(`\n`);
    });
}).catch(err => {
    console.error('Failed to initialize database:', err);
    process.exit(1);
});
