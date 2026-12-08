const API = "/students";

const form = document.getElementById("studentForm");
const idInput = document.getElementById("studentId");
const nameInput = document.getElementById("studentName");
const courseInput = document.getElementById("course");
const marksInput = document.getElementById("marks");
const table = document.getElementById("studentTable");
const search = document.getElementById("search");
const submitBtn = document.getElementById("submitBtn");
const cancelBtn = document.getElementById("cancelBtn");

let students = [];
let editingId = null;

// Display success or error messages
function showMessage(message, success = true) {
    const element = document.getElementById("message");
    element.textContent = message;
    element.className = success ? "success" : "error";
}

// Common API request function
async function request(url, options = {}) {
    const response = await fetch(url, options);
    const data = await response.json();

    if (!response.ok) {
        throw new Error(data.message || "Request failed");
    }

    return data;
}

// GET: Load all students
async function loadStudents() {
    try {
        students = await request(API);
        filterStudents();
        updateDashboard();
    } catch (error) {
        showMessage(error.message, false);
    }
}

// Display student records
function displayStudents(records) {
    table.replaceChildren();

    if (records.length === 0) {
        const row = table.insertRow();
        const cell = row.insertCell();
        cell.colSpan = 6;
        cell.textContent = "No student records found";
        return;
    }

    records.forEach(student => {
        const row = table.insertRow();

        [
            student.id,
            student.name,
            student.course,
            student.marks,
            student.grade
        ].forEach(value => {
            row.insertCell().textContent = value;
        });

        const actions = row.insertCell();

        const editBtn = document.createElement("button");
        editBtn.textContent = "Edit";
        editBtn.className = "edit-btn";
        editBtn.onclick = () => editStudent(student.id);

        const deleteBtn = document.createElement("button");
        deleteBtn.textContent = "Delete";
        deleteBtn.className = "delete-btn";
        deleteBtn.onclick = () => deleteStudent(student.id);

        actions.append(editBtn, deleteBtn);
    });
}

// POST or PUT: Add or update student
form.addEventListener("submit", async function(event) {
    event.preventDefault();

    const data = new URLSearchParams({
        id: idInput.value,
        name: nameInput.value.trim(),
        course: courseInput.value.trim(),
        marks: marksInput.value
    });

    const isEditing = editingId !== null;

    try {
        const result = await request(
            isEditing ? `${API}/${editingId}` : API,
            {
                method: isEditing ? "PUT" : "POST",
                headers: {
                    "Content-Type": "application/x-www-form-urlencoded"
                },
                body: data
            }
        );

        showMessage(result.message);
        resetForm();
        await loadStudents();

    } catch (error) {
        showMessage(error.message, false);
    }
});

// GET: Search student by ID for editing
async function editStudent(id) {
    try {
        const student = await request(`${API}/${id}`);

        editingId = student.id;

        idInput.value = student.id;
        nameInput.value = student.name;
        courseInput.value = student.course;
        marksInput.value = student.marks;

        idInput.readOnly = true;
        submitBtn.textContent = "Update Student";
        cancelBtn.hidden = false;

        document.getElementById("formTitle").textContent =
            "Update Student";

        window.scrollTo({ top: 0, behavior: "smooth" });

    } catch (error) {
        showMessage(error.message, false);
    }
}

// DELETE: Delete student
async function deleteStudent(id) {
    if (!confirm("Are you sure you want to delete this student?")) {
        return;
    }

    try {
        const result = await request(`${API}/${id}`, {
            method: "DELETE"
        });

        if (editingId === id) {
            resetForm();
        }

        showMessage(result.message);
        await loadStudents();

    } catch (error) {
        showMessage(error.message, false);
    }
}

// Search students
function filterStudents() {
    const keyword = search.value.toLowerCase().trim();

    const filtered = students.filter(student =>
        String(student.id).includes(keyword) ||
        student.name.toLowerCase().includes(keyword) ||
        student.course.toLowerCase().includes(keyword)
    );

    displayStudents(filtered);
}

search.addEventListener("input", filterStudents);

// Update dashboard statistics
function updateDashboard() {
    document.getElementById("totalStudents").textContent =
        students.length;

    document.getElementById("passedStudents").textContent =
        students.filter(student => student.marks >= 40).length;

    document.getElementById("failedStudents").textContent =
        students.filter(student => student.marks < 40).length;
}

// Reset student form
function resetForm() {
    form.reset();
    editingId = null;
    idInput.readOnly = false;
    submitBtn.textContent = "Add Student";
    cancelBtn.hidden = true;

    document.getElementById("formTitle").textContent =
        "Add Student";
}

cancelBtn.addEventListener("click", resetForm);

// Load students when page opens
loadStudents();