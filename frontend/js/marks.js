/**
 * ==============================================================================
 * MARKS MANAGEMENT & LIVE CALCULATION LOGIC (marks.js)
 * ==============================================================================
 */

let allSubjectsCache = [];
let allStudentsCache = [];
let selectedStudentObj = null;

document.addEventListener('DOMContentLoaded', () => {
  if (window.lucide) lucide.createIcons();
  initMarksPage();
});

async function initMarksPage() {
  try {
    const [students, subjects] = await Promise.all([
      apiGet('/students'),
      apiGet('/subjects')
    ]);

    allStudentsCache = students;
    allSubjectsCache = subjects;

    populateStudentDropdown(students);
    renderAllMarksTable(students);

    // If URL has ?studentId=X, auto-select that student
    const params = new URLSearchParams(window.location.search);
    const sid = params.get('studentId');
    if (sid) {
      const select = document.getElementById('studentSelect');
      select.value = sid;
      handleStudentSelectionChange();
    }
  } catch (err) {
    console.error('Error initializing marks page:', err);
    showToast('Failed to load students and subjects list.', 'error');
  }
}

function populateStudentDropdown(students) {
  const select = document.getElementById('studentSelect');
  select.innerHTML = '<option value="">-- Choose a student from directory --</option>' +
    students.map(s => `<option value="${s.id}">${s.studentId} - ${s.name} (${s.department}, Sem ${s.semester})</option>`).join('');
}

/**
 * Handle student change in dropdown
 */
async function handleStudentSelectionChange() {
  const studentId = document.getElementById('studentSelect').value;
  const container = document.getElementById('subjectsContainer');
  const saveBtn = document.getElementById('saveMarksBtn');

  if (!studentId) {
    selectedStudentObj = null;
    container.innerHTML = '<p style="color: var(--text-muted); font-size: 0.9rem;">Please select a student to load subjects and record marks.</p>';
    saveBtn.disabled = true;
    resetPreviewCard();
    return;
  }

  selectedStudentObj = allStudentsCache.find(s => s.id === parseInt(studentId, 10));
  saveBtn.disabled = false;

  // Update preview candidate info
  document.getElementById('previewStudentName').textContent = selectedStudentObj.name;
  document.getElementById('previewStudentDept').textContent = `${selectedStudentObj.studentId} • ${selectedStudentObj.department} • Semester ${selectedStudentObj.semester}`;

  try {
    // Fetch current marks for this student
    const existingMarks = await apiGet(`/marks/${studentId}`);

    // Map existing marks by subjectId
    const markMap = {};
    existingMarks.forEach(m => {
      markMap[m.subjectId] = m.marksObtained;
    });

    // Render input fields for all subjects
    container.innerHTML = allSubjectsCache.map(sub => {
      const currentVal = markMap[sub.id] !== undefined ? markMap[sub.id] : '';
      return `
        <div class="form-group" style="background: var(--bg-hover); padding: 12px 16px; border-radius: var(--radius-sm); margin-bottom: 12px;">
          <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 6px;">
            <label style="margin: 0; font-weight: 600;">${sub.subjectName} <code style="font-size: 0.78rem;">(${sub.subjectCode})</code></label>
            <span style="font-size: 0.78rem; color: var(--text-muted);">Max: 100</span>
          </div>
          <input type="number" step="0.5" min="0" max="100" class="form-input subject-mark-input"
                 data-subject-id="${sub.id}"
                 value="${currentVal}"
                 placeholder="Enter mark (0-100)"
                 oninput="calculateLivePreview()" required>
        </div>
      `;
    }).join('');

    calculateLivePreview();

  } catch (err) {
    console.error('Error fetching student marks:', err);
    showToast('Failed to load marks for selected student.', 'error');
  }
}

/**
 * Calculates live preview metrics as user types marks
 */
function calculateLivePreview() {
  const inputs = document.querySelectorAll('.subject-mark-input');
  if (inputs.length === 0) return;

  let totalObtained = 0.0;
  let totalMax = inputs.length * 100.0;
  let validCount = 0;
  let hasBacklog = false;

  inputs.forEach(inp => {
    const val = parseFloat(inp.value);
    if (!isNaN(val) && val >= 0 && val <= 100) {
      totalObtained += val;
      validCount++;
      if (val < 40.0) {
        hasBacklog = true;
      }
    }
  });

  if (validCount === 0) {
    resetPreviewCard();
    return;
  }

  const avg = (totalObtained / totalMax) * 100.0;
  const grade = computeGradeFromPercentage(avg);
  const isPass = avg >= 50.0 && !hasBacklog;

  document.getElementById('previewTotal').textContent = `${totalObtained.toFixed(1)} / ${totalMax.toFixed(0)}`;
  document.getElementById('previewAverage').textContent = `${avg.toFixed(2)}%`;

  const gradePill = document.getElementById('previewGrade');
  gradePill.textContent = grade;
  gradePill.className = `grade-pill grade-${grade.replace('+', '-plus')}`;

  const statusBadge = document.getElementById('previewStatus');
  statusBadge.textContent = isPass ? 'PASS' : 'FAIL';
  statusBadge.className = `badge badge-${isPass ? 'pass' : 'fail'}`;
}

function resetPreviewCard() {
  document.getElementById('previewStudentName').textContent = 'No Student Selected';
  document.getElementById('previewStudentDept').textContent = '-';
  document.getElementById('previewTotal').textContent = '- / -';
  document.getElementById('previewAverage').textContent = '-%';
  document.getElementById('previewGrade').textContent = '-';
  document.getElementById('previewGrade').className = 'grade-pill grade-A';
  document.getElementById('previewStatus').textContent = 'PENDING';
  document.getElementById('previewStatus').className = 'badge badge-pending';
}

function resetMarksForm() {
  document.getElementById('marksForm').reset();
  handleStudentSelectionChange();
}

/**
 * Handle save/update marks form submit
 */
async function handleSaveMarks(event) {
  event.preventDefault();
  const studentId = document.getElementById('studentSelect').value;
  if (!studentId) return;

  const inputs = document.querySelectorAll('.subject-mark-input');
  const subjectMarks = [];

  for (const inp of inputs) {
    const val = parseFloat(inp.value);
    if (isNaN(val) || val < 0.0 || val > 100.0) {
      showToast('Please ensure all marks are valid numbers between 0.0 and 100.0.', 'error');
      inp.focus();
      return;
    }

    subjectMarks.push({
      subjectId: parseInt(inp.getAttribute('data-subject-id'), 10),
      marksObtained: val,
      maximumMarks: 100.0
    });
  }

  const payload = {
    studentId: parseInt(studentId, 10),
    subjectMarks: subjectMarks
  };

  try {
    await apiPost('/marks', payload);
    showToast(`Marks for '${selectedStudentObj.name}' saved and computed successfully!`, 'success');

    // Refresh student list and marks directory
    const updatedStudents = await apiGet('/students');
    allStudentsCache = updatedStudents;
    renderAllMarksTable(allStudentsCache);

  } catch (err) {
    showToast(err.message, 'error');
  }
}

/**
 * Render class marks summary table
 */
function renderAllMarksTable(students) {
  const tbody = document.querySelector('#allMarksTable tbody');
  if (!students || students.length === 0) {
    tbody.innerHTML = `<tr><td colspan="8" style="text-align: center; padding: 24px;">No student records found.</td></tr>`;
    return;
  }

  tbody.innerHTML = students.map(s => `
    <tr>
      <td><code>${s.studentId}</code></td>
      <td><strong>${s.name}</strong></td>
      <td>${s.department}</td>
      <td>${s.totalMarks != null ? s.totalMarks : '-'} / ${s.maxMarks != null ? s.maxMarks : '-'}</td>
      <td><strong>${s.averagePercentage != null ? s.averagePercentage.toFixed(1) + '%' : '-'}</strong></td>
      <td><span class="grade-pill grade-${s.grade.replace('+', '-plus')}">${s.grade}</span></td>
      <td><span class="badge badge-${s.status.toLowerCase()}">${s.status}</span></td>
      <td>
        <button class="btn btn-outline btn-sm" onclick="selectStudentForEdit(${s.id})">
          <i data-lucide="edit"></i> Edit Marks
        </button>
      </td>
    </tr>
  `).join('');

  if (window.lucide) lucide.createIcons({ root: tbody });
}

function selectStudentForEdit(id) {
  const select = document.getElementById('studentSelect');
  select.value = id;
  handleStudentSelectionChange();
  window.scrollTo({ top: 0, behavior: 'smooth' });
}
