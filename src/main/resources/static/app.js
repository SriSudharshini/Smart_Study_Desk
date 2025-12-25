const API_BASE = 'http://localhost:8080/api';
let token = localStorage.getItem('token');
let currentUser = JSON.parse(localStorage.getItem('user') || '{}');

// Initialize
document.addEventListener('DOMContentLoaded', () => {
    if (token) {
        showApp();
    } else {
        showAuth();
    }
});

// Auth Functions
function showLogin() {
    document.getElementById('login-form').style.display = 'block';
    document.getElementById('register-form').style.display = 'none';
    document.querySelectorAll('.tab-btn')[0].classList.add('active');
    document.querySelectorAll('.tab-btn')[1].classList.remove('active');
}

function showRegister() {
    document.getElementById('login-form').style.display = 'none';
    document.getElementById('register-form').style.display = 'block';
    document.querySelectorAll('.tab-btn')[0].classList.remove('active');
    document.querySelectorAll('.tab-btn')[1].classList.add('active');
}

async function register() {
    const username = document.getElementById('register-username').value;
    const email = document.getElementById('register-email').value;
    const password = document.getElementById('register-password').value;
    const fullName = document.getElementById('register-fullname').value;

    try {
        const response = await fetch(`${API_BASE}/auth/register`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ username, email, password, fullName })
        });

        if (response.ok) {
            alert('Registration successful! Please login.');
            showLogin();
        } else {
            const error = await response.json();
            document.getElementById('register-error').textContent = error.message || 'Registration failed';
        }
    } catch (error) {
        document.getElementById('register-error').textContent = 'Network error';
    }
}

async function login() {
    const username = document.getElementById('login-username').value;
    const password = document.getElementById('login-password').value;

    try {
        const response = await fetch(`${API_BASE}/auth/login`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ username, password })
        });

        if (response.ok) {
            const data = await response.json();
            token = data.token;
            currentUser = { id: data.id, username: data.username, email: data.email };
            localStorage.setItem('token', token);
            localStorage.setItem('user', JSON.stringify(currentUser));
            showApp();
        } else {
            document.getElementById('login-error').textContent = 'Invalid username or password';
        }
    } catch (error) {
        document.getElementById('login-error').textContent = 'Network error';
    }
}

function logout() {
    token = null;
    currentUser = {};
    localStorage.removeItem('token');
    localStorage.removeItem('user');
    showAuth();
}

function showAuth() {
    document.getElementById('auth-section').style.display = 'flex';
    document.getElementById('app-section').style.display = 'none';
}

function showApp() {
    document.getElementById('auth-section').style.display = 'none';
    document.getElementById('app-section').style.display = 'block';
    document.getElementById('user-name').textContent = currentUser.username;
    loadDashboard();
    loadNotes();
}

// API Helper
async function apiCall(endpoint, method = 'GET', body = null) {
    const options = {
        method,
        headers: {
            'Authorization': `Bearer ${token}`,
            'Content-Type': 'application/json'
        }
    };
    if (body) options.body = JSON.stringify(body);

    const response = await fetch(`${API_BASE}${endpoint}`, options);
    if (!response.ok) throw new Error('API call failed');
    return response.json();
}

// Dashboard
async function loadDashboard() {
    try {
        const stats = await apiCall('/dashboard/stats');
        document.getElementById('total-notes').textContent = stats.totalNotes;
        document.getElementById('total-flashcards').textContent = stats.totalFlashcards;
        document.getElementById('mastered-flashcards').textContent = stats.masteredFlashcards;
        document.getElementById('total-topics').textContent = stats.totalTopics;
    } catch (error) {
        console.error('Failed to load dashboard', error);
    }
}

// Section Navigation
function showSection(section) {
    document.querySelectorAll('.content-section').forEach(s => s.style.display = 'none');
    document.querySelectorAll('.nav-btn').forEach(b => b.classList.remove('active'));

    document.getElementById(`${section}-section`).style.display = 'block';
    event.target.classList.add('active');

    if (section === 'notes') loadNotes();
    if (section === 'flashcards') loadFlashcards();
    if (section === 'topics') loadTopics();
}

// Notes Functions
function showNoteForm() {
    document.getElementById('note-form').style.display = 'block';
}

function hideNoteForm() {
    document.getElementById('note-form').style.display = 'none';
    clearNoteForm();
}

function clearNoteForm() {
    document.getElementById('note-title').value = '';
    document.getElementById('note-subject').value = '';
    document.getElementById('note-content').value = '';
    document.getElementById('note-tags').value = '';
    document.getElementById('note-favorite').checked = false;
}

async function saveNote() {
    const note = {
        title: document.getElementById('note-title').value,
        subject: document.getElementById('note-subject').value,
        content: document.getElementById('note-content').value,
        tags: document.getElementById('note-tags').value,
        isFavorite: document.getElementById('note-favorite').checked
    };

    try {
        await apiCall('/notes', 'POST', note);
        hideNoteForm();
        loadNotes();
        loadDashboard();
    } catch (error) {
        alert('Failed to save note');
    }
}

async function loadNotes() {
    try {
        const notes = await apiCall('/notes');
        const listEl = document.getElementById('notes-list');

        if (notes.length === 0) {
            listEl.innerHTML = '<p style="text-align:center;color:#999;padding:40px;">No notes yet. Create your first note!</p>';
            return;
        }

        listEl.innerHTML = notes.map(note => `
            <div class="item-card">
                <h3>${note.title} ${note.isFavorite ? '⭐' : ''}</h3>
                <p>${note.content || 'No content'}</p>
                <div class="item-meta">
                    ${note.subject ? `<span class="badge badge-subject">${note.subject}</span>` : ''}
                    ${note.tags ? `<span class="badge">${note.tags}</span>` : ''}
                </div>
                <div class="item-actions">
                    <button class="btn-review" onclick="generateFlashcards(${note.id})">Generate Flashcards</button>
                    <button class="btn-delete" onclick="deleteNote(${note.id})">Delete</button>
                </div>
            </div>
        `).join('');
    } catch (error) {
        console.error('Failed to load notes', error);
    }
}

async function deleteNote(id) {
    if (!confirm('Delete this note?')) return;

    try {
        await apiCall(`/notes/${id}`, 'DELETE');
        loadNotes();
        loadDashboard();
    } catch (error) {
        alert('Failed to delete note');
    }
}

async function generateFlashcards(noteId) {
    try {
        await apiCall(`/flashcards/generate/${noteId}`, 'POST');
        alert('Flashcards generated successfully!');
        loadDashboard();
    } catch (error) {
        alert('Failed to generate flashcards');
    }
}

// Flashcards Functions
function showFlashcardForm() {
    document.getElementById('flashcard-form').style.display = 'block';
}

function hideFlashcardForm() {
    document.getElementById('flashcard-form').style.display = 'none';
    clearFlashcardForm();
}

function clearFlashcardForm() {
    document.getElementById('flashcard-question').value = '';
    document.getElementById('flashcard-answer').value = '';
    document.getElementById('flashcard-subject').value = '';
    document.getElementById('flashcard-tags').value = '';
}

async function saveFlashcard() {
    const flashcard = {
        question: document.getElementById('flashcard-question').value,
        answer: document.getElementById('flashcard-answer').value,
        subject: document.getElementById('flashcard-subject').value,
        tags: document.getElementById('flashcard-tags').value,
        status: 'NEEDS_REVIEW'
    };

    try {
        await apiCall('/flashcards', 'POST', flashcard);
        hideFlashcardForm();
        loadFlashcards();
        loadDashboard();
    } catch (error) {
        alert('Failed to save flashcard');
    }
}

async function loadFlashcards() {
    try {
        const flashcards = await apiCall('/flashcards');
        const listEl = document.getElementById('flashcards-list');

        if (flashcards.length === 0) {
            listEl.innerHTML = '<p style="text-align:center;color:#999;padding:40px;">No flashcards yet. Create one or generate from notes!</p>';
            return;
        }

        listEl.innerHTML = flashcards.map(f => `
            <div class="item-card">
                <h3>Q: ${f.question}</h3>
                <p><strong>A:</strong> ${f.answer}</p>
                <div class="item-meta">
                    ${f.subject ? `<span class="badge badge-subject">${f.subject}</span>` : ''}
                    <span class="badge ${f.status === 'MASTERED' ? 'badge-mastered' : 'badge-status'}">${f.status}</span>
                    <span class="badge">Reviews: ${f.reviewCount}</span>
                </div>
                <div class="item-actions">
                    <button class="btn-review" onclick="reviewFlashcard(${f.id})">Review</button>
                    <button class="btn-complete" onclick="markMastered(${f.id})">Mark Mastered</button>
                    <button class="btn-delete" onclick="deleteFlashcard(${f.id})">Delete</button>
                </div>
            </div>
        `).join('');
    } catch (error) {
        console.error('Failed to load flashcards', error);
    }
}

async function reviewFlashcard(id) {
    try {
        await apiCall(`/flashcards/${id}/review`, 'POST');
        loadFlashcards();
    } catch (error) {
        alert('Failed to review flashcard');
    }
}

async function markMastered(id) {
    try {
        const flashcard = await apiCall(`/flashcards/${id}`);
        flashcard.status = 'MASTERED';
        await apiCall(`/flashcards/${id}`, 'PUT', flashcard);
        loadFlashcards();
        loadDashboard();
    } catch (error) {
        alert('Failed to update flashcard');
    }
}

async function deleteFlashcard(id) {
    if (!confirm('Delete this flashcard?')) return;

    try {
        await apiCall(`/flashcards/${id}`, 'DELETE');
        loadFlashcards();
        loadDashboard();
    } catch (error) {
        alert('Failed to delete flashcard');
    }
}

// Topics Functions
function showTopicForm() {
    document.getElementById('topic-form').style.display = 'block';
}

function hideTopicForm() {
    document.getElementById('topic-form').style.display = 'none';
    clearTopicForm();
}

function clearTopicForm() {
    document.getElementById('topic-name').value = '';
    document.getElementById('topic-subject').value = '';
    document.getElementById('topic-description').value = '';
    document.getElementById('topic-completion').value = 0;
    document.getElementById('topic-completion-display').textContent = 0;
    document.getElementById('topic-target-date').value = '';
}

function updateCompletionDisplay(value) {
    document.getElementById('topic-completion-display').textContent = value;
}

async function saveTopic() {
    const topic = {
        name: document.getElementById('topic-name').value,
        subject: document.getElementById('topic-subject').value,
        description: document.getElementById('topic-description').value,
        completionPercentage: parseInt(document.getElementById('topic-completion').value),
        targetDate: document.getElementById('topic-target-date').value || null,
        isCompleted: false
    };

    try {
        await apiCall('/topics', 'POST', topic);
        hideTopicForm();
        loadTopics();
        loadDashboard();
    } catch (error) {
        alert('Failed to save topic');
    }
}

async function loadTopics() {
    try {
        const topics = await apiCall('/topics');
        const listEl = document.getElementById('topics-list');

        if (topics.length === 0) {
            listEl.innerHTML = '<p style="text-align:center;color:#999;padding:40px;">No study topics yet. Create your first topic!</p>';
            return;
        }

        listEl.innerHTML = topics.map(t => `
            <div class="item-card">
                <h3>${t.name} ${t.isCompleted ? '✓' : ''}</h3>
                <p>${t.description || 'No description'}</p>
                <div class="item-meta">
                    <span class="badge badge-subject">${t.subject}</span>
                    ${t.targetDate ? `<span class="badge">Due: ${t.targetDate}</span>` : ''}
                </div>
                <div class="progress-bar">
                    <div class="progress-fill" style="width: ${t.completionPercentage}%"></div>
                </div>
                <p style="margin-top:5px;color:#666;">Progress: ${t.completionPercentage}%</p>
                <div class="item-actions">
                    ${!t.isCompleted ? `<button class="btn-complete" onclick="completeTopic(${t.id})">Mark Complete</button>` : ''}
                    <button class="btn-delete" onclick="deleteTopic(${t.id})">Delete</button>
                </div>
            </div>
        `).join('');
    } catch (error) {
        console.error('Failed to load topics', error);
    }
}

async function completeTopic(id) {
    try {
        await apiCall(`/topics/${id}/complete`, 'POST');
        loadTopics();
        loadDashboard();
    } catch (error) {
        alert('Failed to complete topic');
    }
}

async function deleteTopic(id) {
    if (!confirm('Delete this topic?')) return;

    try {
        await apiCall(`/topics/${id}`, 'DELETE');
        loadTopics();
        loadDashboard();
    } catch (error) {
        alert('Failed to delete topic');
    }
}