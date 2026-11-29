/**
 * ==============================================================================
 * STUDENT DIRECTORY & CRUD LOGIC (students.js)
 * ==============================================================================
 */

let allStudentsCache = [];
let profileChartInstance = null;

document.addEventListener('DOMContentLoaded', () => {
  if (window.lucide) lucide.createIcons();
  loadStudents();

  // Check if URL has ?action=new to open modal automatically
  const params = new URLSearchParams(window.location.search);
  if (params.get('action') === 'new') {
    openAddStudentModal();
  }
});

/**
 * Fetch all students from backend
 */
async function loadStudents() {
  const tbody = document.querySelector('#studentsTable tbody');
  try {
    const students = await apiGet('/students');
    allStudentsCache = students;
    renderStudentsTable(allStudentsCache);
  } catch (err) {
    console.error('Error fetching students:', err);
    tbody.innerHTML = `<tr><td colspan="10" style="text-align: center; color: var(--danger); padding: 24px;">Failed to load students from backend server.</td></tr>`;
  }
}

/**
 * Filter, search, and sort students
 */
function handleFilterChange() {
  const search = document.getElementById('searchInput').value.toLowerCase().trim();
  const dept = document.getElementById('departmentFilter').value;
  const sem = document.getElementById('semesterFilter').value;
  const grade = document.getElementById('gradeFilter').value;
  const sortBy = document.getElementById('sortBy').value;

  let filtered = allStudentsCache.filter(s => {
    const matchSearch = !search ||
      s.name.toLowerCase().includes(search) ||
      s.studentId.toLowerCase().includes(search) ||
      s.department.toLowerCase().includes(search);

    const matchDept = !dept || s.department === dept;
    const matchSem = !sem || s.semester.toString() === sem;
    const matchGrade = !grade || s.grade === grade;

    return matchSearch && matchDept && matchSem && matchGrade;
  });

  // Sorting
  if (sortBy === 'avg_desc') {
    filtered.sort((a, b) => (b.averagePercentage || 0) - (a.averagePercentage || 0));
  } else if (sortBy === 'avg_asc') {
    filtered.sort((a, b) => (a.averagePercentage || 0) - (b.averagePercentage || 0));
  } else if (sortBy === 'name_asc') {
    filtered.sort((a, b) => a.name.localeCompare(b.name));
  } else if (sortBy === 'id_asc') {
    filtered.sort((a, b) => a.studentId.localeCompare(b.studentId));
  }

  renderStudentsTable(filtered);
}

/**
 * Render the table rows
 */
function renderStudentsTable(students) {
  const tbody = document.querySelector('#studentsTable tbody');
  const countLabel = document.getElementById('tableRecordCount');

  if (countLabel) {
    countLabel.textContent = `Showing ${students.length} of ${allStudentsCache.length} enrolled students`;
  }

  if (!students || students.length === 0) {
    tbody.innerHTML = `<tr><td colspan="10" style="text-align: center; padding: 28px; color: var(--text-muted);">No matching student records found.</td></tr>`;
    return;
  }

  tbody.innerHTML = students.map(s => `
    <tr>
      <td><strong><code>${s.studentId}</code></strong></td>
      <td><strong>${s.name}</strong><br><span style="font-size: 0.78rem; color: var(--text-muted);">${s.email}</span></td>
      <td>${s.department}</td>
      <td>Sem ${s.semester}</td>
      <td style="font-size: 0.84rem; color: var(--text-muted);">${s.phone}</td>
      <td>${s.totalMarks != null ? s.totalMarks : '-'} / ${s.maxMarks != null ? s.maxMarks : '-'}</td>
      <td><strong>${s.averagePercentage != null ? s.averagePercentage.toFixed(1) + '%' : '-'}</strong></td>
      <td><span class="grade-pill grade-${s.grade.replace('+', '-plus')}">${s.grade}</span></td>
      <td><span class="badge badge-${s.status.toLowerCase()}">${s.status}</span></td>
      <td style="text-align: right;">
        <div class="table-actions" style="justify-content: flex-end;">
          <button class="icon-btn" title="View Detailed Report" onclick="viewStudentProfile(${s.id})">
            <i data-lucide="eye"></i>
          </button>
          <button class="icon-btn" title="Edit Student" onclick="openEditStudentModal(${s.id})">
            <i data-lucide="edit-2"></i>
          </button>
          <button class="icon-btn danger" title="Delete Student" onclick="deleteStudent(${s.id}, '${s.name}')">
            <i data-lucide="trash-2"></i>
          </button>
        </div>
      </td>
    </tr>
  `).join('');

  if (window.lucide) lucide.createIcons({ root: tbody });
}

/**
 * Modal Handling: Open Add Student
 */
function openAddStudentModal() {
  document.getElementById('modalTitle').textContent = 'Register New Student';
  document.getElementById('editStudentDbId').value = '';
  document.getElementById('studentForm').reset();
  document.getElementById('studentModal').classList.add('active');
}

/**
 * Modal Handling: Open Edit Student
 */
function openEditStudentModal(id) {
  const student = allStudentsCache.find(s => s.id === id);
  if (!student) return;

  document.getElementById('modalTitle').textContent = 'Edit Student Details';
  document.getElementById('editStudentDbId').value = student.id;
  document.getElementById('studentIdInput').value = student.studentId;
  document.getElementById('nameInput').value = student.name;
  document.getElementById('emailInput').value = student.email;
  document.getElementById('departmentInput').value = student.department;
  document.getElementById('semesterInput').value = student.semester;
  document.getElementById('phoneInput').value = student.phone;

  document.getElementById('studentModal').classList.add('active');
}

function closeStudentModal() {
  document.getElementById('studentModal').classList.remove('active');
}

/**
 * Save / Update student form submission
 */
async function handleSaveStudent(event) {
  event.preventDefault();
  const dbId = document.getElementById('editStudentDbId').value;
  const isEdit = !!dbId;

  const payload = {
    studentId: document.getElementById('studentIdInput').value.trim(),
    name: document.getElementById('nameInput').value.trim(),
    email: document.getElementById('emailInput').value.trim(),
    department: document.getElementById('departmentInput').value,
    semester: parseInt(document.getElementById('semesterInput').value, 10),
    phone: document.getElementById('phoneInput').value.trim()
  };

  try {
    if (isEdit) {
      await apiPut(`/students/${dbId}`, payload);
      showToast(`Student '${payload.name}' updated successfully!`, 'success');
    } else {
      await apiPost('/students', payload);
      showToast(`Student '${payload.name}' registered successfully!`, 'success');
    }
    closeStudentModal();
    loadStudents();
  } catch (err) {
    showToast(err.message, 'error');
  }
}

/**
 * Delete a student with confirmation
 */
async function deleteStudent(id, name) {
  if (!confirm(`Are you sure you want to permanently delete student '${name}' (ID: ${id})?\nAll recorded marks for this student will also be removed.`)) {
    return;
  }

  try {
    await apiDelete(`/students/${id}`);
    showToast(`Student '${name}' deleted successfully.`, 'success');
    loadStudents();
  } catch (err) {
    showToast(err.message, 'error');
  }
}

/**
 * View Detailed Profile Modal
 */
async function viewStudentProfile(id) {
  try {
    const student = await apiGet(`/students/${id}`);
    if (!student) return;

    document.getElementById('profileName').textContent = student.name;
    document.getElementById('profileSub').textContent = `${student.studentId} • ${student.department} • Semester ${student.semester} • ${student.email}`;
    document.getElementById('profileTotal').textContent = `${student.totalMarks != null ? student.totalMarks : 0} / ${student.maxMarks != null ? student.maxMarks : 0}`;
    document.getElementById('profileAverage').textContent = `${student.averagePercentage != null ? student.averagePercentage.toFixed(1) : 0}%`;
    document.getElementById('profileGrade').textContent = student.grade || 'N/A';
    document.getElementById('profileStatus').textContent = student.status || 'PENDING';

    const tbody = document.querySelector('#profileMarksTable tbody');
    if (!student.marks || student.marks.length === 0) {
      tbody.innerHTML = `<tr><td colspan="4" style="text-align: center; color: var(--text-muted);">No marks recorded for this student yet.</td></tr>`;
    } else {
      tbody.innerHTML = student.marks.map(m => `
        <tr>
          <td><strong>${m.subjectName}</strong></td>
          <td><code>${m.subjectCode}</code></td>
          <td>${m.marksObtained} / ${m.maximumMarks}</td>
          <td><span class="grade-pill grade-${m.grade.replace('+', '-plus')}">${m.grade}</span></td>
        </tr>
      `).join('');
    }

    // Chart.js Bar/Radar Chart for this student
    if (student.marks && student.marks.length > 0) {
      const labels = student.marks.map(m => m.subjectName);
      const data = student.marks.map(m => m.marksObtained);

      if (profileChartInstance) {
        profileChartInstance.destroy();
      }

      const ctx = document.getElementById('profileChart').getContext('2d');
      profileChartInstance = new Chart(ctx, {
        type: 'bar',
        data: {
          labels: labels,
          datasets: [{
            label: 'Score Obtained',
            data: data,
            backgroundColor: '#2563eb',
            borderRadius: 6
          }]
        },
        options: {
          responsive: true,
          scales: { y: { min: 0, max: 100 } },
          plugins: { legend: { display: false } }
        }
      });
    }

    document.getElementById('profileModal').classList.add('active');
    if (window.lucide) lucide.createIcons();
  } catch (err) {
    showToast(err.message, 'error');
  }
}

function closeProfileModal() {
  document.getElementById('profileModal').classList.remove('active');
}
