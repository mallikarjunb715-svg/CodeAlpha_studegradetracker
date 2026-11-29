/**
 * ==============================================================================
 * STUDENT PERFORMANCE COMPARISON LOGIC (comparison.js)
 * ==============================================================================
 */

let allStudentsCache = [];
let comparisonChartInstance = null;

// Modern palette for distinct student comparison bars
const CHART_COLORS = [
  '#2563eb', // Blue
  '#10b981', // Emerald
  '#f59e0b', // Amber
  '#9333ea', // Purple
  '#ef4444', // Red
  '#06b6d4'  // Cyan
];

document.addEventListener('DOMContentLoaded', () => {
  if (window.lucide) lucide.createIcons();
  initComparisonPage();
});

async function initComparisonPage() {
  try {
    const students = await apiGet('/students');
    allStudentsCache = students;
    renderStudentCheckboxes(students);

    // Auto-select first 2 or 3 students for instant demonstration
    if (students.length >= 2) {
      const checkboxes = document.querySelectorAll('.student-compare-checkbox');
      if (checkboxes[0]) checkboxes[0].checked = true;
      if (checkboxes[1]) checkboxes[1].checked = true;
      if (checkboxes[2]) checkboxes[2].checked = true;
      compareSelectedStudents();
    }
  } catch (err) {
    console.error('Error initializing comparison:', err);
    showToast('Failed to load students for comparison.', 'error');
  }
}

/**
 * Render candidate checkboxes in selection tray
 */
function renderStudentCheckboxes(students) {
  const container = document.getElementById('studentCheckboxList');
  if (!students || students.length === 0) {
    container.innerHTML = '<p style="color: var(--text-muted);">No student records available for comparison.</p>';
    return;
  }

  container.innerHTML = students.map((s, idx) => `
    <label style="display: flex; align-items: center; gap: 10px; background: var(--bg-hover); padding: 10px 14px; border-radius: var(--radius-sm); border: 1px solid var(--border-color); cursor: pointer; transition: var(--transition);">
      <input type="checkbox" class="student-compare-checkbox" value="${s.id}" style="width: 16px; height: 16px; accent-color: var(--primary);">
      <div>
        <div style="font-weight: 600; font-size: 0.88rem;">${s.name}</div>
        <div style="font-size: 0.75rem; color: var(--text-muted);">${s.studentId} • ${s.department}</div>
      </div>
    </label>
  `).join('');
}

function clearSelectedComparison() {
  const checkboxes = document.querySelectorAll('.student-compare-checkbox');
  checkboxes.forEach(c => c.checked = false);
  document.getElementById('comparisonTopperBanner').style.display = 'none';
  document.getElementById('comparisonChartCard').style.display = 'none';
  document.getElementById('comparisonCardsGrid').innerHTML = '';
  if (comparisonChartInstance) comparisonChartInstance.destroy();
}

/**
 * Perform comparison across selected students
 */
async function compareSelectedStudents() {
  const selectedCheckboxes = document.querySelectorAll('.student-compare-checkbox:checked');
  const selectedIds = Array.from(selectedCheckboxes).map(c => c.value);

  if (selectedIds.length < 2) {
    showToast('Please select at least 2 students to perform a comparison.', 'error');
    return;
  }

  try {
    const data = await apiGet(`/analytics/comparison?studentIds=${selectedIds.join(',')}`);

    // 1. Highlight Top Performer Banner
    const topperBanner = document.getElementById('comparisonTopperBanner');
    if (data.topperName) {
      topperBanner.style.display = 'block';
      document.getElementById('topperBannerName').textContent = data.topperName;
      document.getElementById('topperBannerDetails').textContent = `Ranked #1 among ${data.students.length} compared candidates`;
      document.getElementById('topperBannerAvg').textContent = `${data.topperAverage.toFixed(1)}%`;
      if (window.lucide) lucide.createIcons();
    } else {
      topperBanner.style.display = 'none';
    }

    // 2. Render Chart.js Multi-Bar Comparison Chart
    renderComparisonChart(data);

    // 3. Render Side-by-Side Candidate Cards
    renderComparisonCards(data.students, data.topperStudentId);

  } catch (err) {
    console.error('Error during comparison:', err);
    showToast('Failed to retrieve comparison analytics.', 'error');
  }
}

/**
 * Multi-Bar Subject Comparison Chart
 */
function renderComparisonChart(data) {
  const chartCard = document.getElementById('comparisonChartCard');
  chartCard.style.display = 'block';

  if (comparisonChartInstance) {
    comparisonChartInstance.destroy();
  }

  // Datasets: 1 per student
  const datasets = data.students.map((student, idx) => {
    // Array of marks for each subject in order
    const marksData = data.subjects.map(subName => {
      const list = data.subjectComparisonMatrix[subName];
      return list ? list[idx] : 0.0;
    });

    return {
      label: `${student.name} (${student.averagePercentage.toFixed(1)}%)`,
      data: marksData,
      backgroundColor: CHART_COLORS[idx % CHART_COLORS.length],
      borderRadius: 6
    };
  });

  const ctx = document.getElementById('comparisonBarChart').getContext('2d');
  comparisonChartInstance = new Chart(ctx, {
    type: 'bar',
    data: {
      labels: data.subjects,
      datasets: datasets
    },
    options: {
      responsive: true,
      plugins: {
        legend: { position: 'bottom' }
      },
      scales: {
        y: {
          min: 0,
          max: 100,
          title: { display: true, text: 'Marks (out of 100)' }
        }
      }
    }
  });
}

/**
 * Side-by-side Candidate Comparison Cards
 */
function renderComparisonCards(students, topperId) {
  const container = document.getElementById('comparisonCardsGrid');

  container.innerHTML = students.map((s, idx) => {
    const isTopper = s.id === topperId;
    return `
      <div class="card" style="margin-bottom: 0; border: 2px solid ${isTopper ? 'var(--primary)' : 'var(--border-color)'}; position: relative;">
        ${isTopper ? '<span class="badge badge-pass" style="position: absolute; top: 16px; right: 16px;"><i data-lucide="crown" style="width: 12px; height: 12px; margin-right: 4px;"></i> TOP PERFORMER</span>' : ''}
        <div class="card-body">
          <div style="font-size: 0.8rem; color: var(--text-muted); font-weight: 600;"><code>${s.studentId}</code></div>
          <h3 style="font-size: 1.2rem; font-weight: 700; margin-top: 4px;">${s.name}</h3>
          <p style="font-size: 0.82rem; color: var(--text-muted); margin-bottom: 16px;">${s.department} • Semester ${s.semester}</p>

          <div style="background: var(--bg-hover); padding: 14px; border-radius: var(--radius-sm); margin-bottom: 16px;">
            <div style="display: flex; justify-content: space-between; margin-bottom: 8px;">
              <span style="font-size: 0.82rem; color: var(--text-muted);">Total Marks:</span>
              <strong>${s.totalMarks != null ? s.totalMarks : '-'} / ${s.maxMarks != null ? s.maxMarks : '-'}</strong>
            </div>
            <div style="display: flex; justify-content: space-between; margin-bottom: 8px;">
              <span style="font-size: 0.82rem; color: var(--text-muted);">Average:</span>
              <strong style="font-size: 1.15rem; color: var(--primary);">${s.averagePercentage != null ? s.averagePercentage.toFixed(1) + '%' : '-'}</strong>
            </div>
            <div style="display: flex; justify-content: space-between; align-items: center;">
              <span style="font-size: 0.82rem; color: var(--text-muted);">Grade & Status:</span>
              <div style="display: flex; align-items: center; gap: 6px;">
                <span class="grade-pill grade-${s.grade.replace('+', '-plus')}">${s.grade}</span>
                <span class="badge badge-${s.status.toLowerCase()}">${s.status}</span>
              </div>
            </div>
          </div>

          <h4 style="font-size: 0.85rem; font-weight: 600; margin-bottom: 8px;">Subject Breakdown:</h4>
          <ul style="list-style: none; font-size: 0.82rem; display: flex; flex-direction: column; gap: 6px;">
            ${(s.marks || []).map(m => `
              <li style="display: flex; justify-content: space-between; padding-bottom: 4px; border-bottom: 1px dotted var(--border-color);">
                <span>${m.subjectName}</span>
                <strong>${m.marksObtained} / 100</strong>
              </li>
            `).join('')}
          </ul>
        </div>
      </div>
    `;
  }).join('');

  if (window.lucide) lucide.createIcons();
}
