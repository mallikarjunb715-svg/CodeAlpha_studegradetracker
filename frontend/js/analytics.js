/**
 * ==============================================================================
 * PERFORMANCE ANALYTICS & INSIGHTS LOGIC (analytics.js)
 * ==============================================================================
 */

document.addEventListener('DOMContentLoaded', () => {
  if (window.lucide) lucide.createIcons();
  loadAnalyticsPage();
});

async function loadAnalyticsPage() {
  try {
    const data = await apiGet('/analytics');

    // Populate Topper & Lowest Scorer
    if (data.topPerformer) {
      document.getElementById('topperName').textContent = data.topPerformer.name;
      document.getElementById('topperDetails').textContent = `${data.topPerformer.studentId} • ${data.topPerformer.department} • Grade: ${data.topPerformer.grade}`;
      document.getElementById('topperScore').textContent = `${data.topPerformer.averagePercentage.toFixed(1)}%`;
    }

    if (data.lowestPerformer) {
      document.getElementById('lowestName').textContent = data.lowestPerformer.name;
      document.getElementById('lowestDetails').textContent = `${data.lowestPerformer.studentId} • ${data.lowestPerformer.department} • Grade: ${data.lowestPerformer.grade}`;
      document.getElementById('lowestScore').textContent = `${data.lowestPerformer.averagePercentage.toFixed(1)}%`;
    }

    // Render Grade Frequency Bar Chart
    if (data.gradeDistribution) {
      const grades = Object.keys(data.gradeDistribution);
      const counts = Object.values(data.gradeDistribution);

      new Chart(document.getElementById('gradeBarChart'), {
        type: 'bar',
        data: {
          labels: grades,
          datasets: [{
            label: 'Student Count',
            data: counts,
            backgroundColor: [
              '#10b981', // A+ Emerald
              '#3b82f6', // A Blue
              '#0ea5e9', // B Sky
              '#f59e0b', // C Amber
              '#f97316', // D Orange
              '#ef4444'  // F Red
            ],
            borderRadius: 8
          }]
        },
        options: {
          responsive: true,
          plugins: { legend: { display: false } },
          scales: {
            y: {
              beginAtZero: true,
              ticks: { precision: 0 }
            }
          }
        }
      });
    }

    // Render Pass vs Fail Donut Chart
    new Chart(document.getElementById('passFailChart'), {
      type: 'doughnut',
      data: {
        labels: [
          `Passed (${data.passPercentage}%)`,
          `Failed (${data.failPercentage}%)`
        ],
        datasets: [{
          data: [data.passedStudents, data.failedStudents],
          backgroundColor: ['#10b981', '#ef4444'],
          hoverOffset: 6
        }]
      },
      options: {
        responsive: true,
        plugins: {
          legend: { position: 'bottom' }
        }
      }
    });

    // Populate Subject-Wise Detailed Table
    renderSubjectAnalyticsTable(data.subjectAnalytics);

  } catch (err) {
    console.error('Error loading analytics:', err);
    showToast('Failed to load performance analytics from backend.', 'error');
  }
}

function renderSubjectAnalyticsTable(subjects) {
  const tbody = document.querySelector('#subjectAnalyticsTable tbody');
  if (!subjects || subjects.length === 0) {
    tbody.innerHTML = `<tr><td colspan="7" style="text-align: center; padding: 24px;">No subject data found.</td></tr>`;
    return;
  }

  tbody.innerHTML = subjects.map(sub => `
    <tr>
      <td><strong>${sub.subjectName}</strong></td>
      <td><code>${sub.subjectCode}</code></td>
      <td><strong>${sub.subjectAverage != null ? sub.subjectAverage.toFixed(1) + '%' : '-'}</strong></td>
      <td style="color: var(--success-text); font-weight: 600;">${sub.highestMark != null ? sub.highestMark : '-'} / 100</td>
      <td><strong>${sub.highestScorerName || 'N/A'}</strong></td>
      <td style="color: var(--danger-text); font-weight: 600;">${sub.lowestMark != null ? sub.lowestMark : '-'} / 100</td>
      <td><strong>${sub.lowestScorerName || 'N/A'}</strong></td>
    </tr>
  `).join('');
}
