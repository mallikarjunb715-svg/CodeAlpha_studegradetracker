/**
 * ==============================================================================
 * STUDENT GRADE TRACKER - CORE APP JAVASCRIPT & API CLIENT
 * ==============================================================================
 */

const API_BASE_URL = 'http://localhost:8080/api';

// In-browser mock database when backend is not yet running
const MOCK_SUBJECTS = [
  { id: 1, subjectName: "Java Programming", subjectCode: "CS301" },
  { id: 2, subjectName: "Python for Data Science", subjectCode: "CS302" },
  { id: 3, subjectName: "Database Management Systems", subjectCode: "CS303" },
  { id: 4, subjectName: "Discrete Mathematics", subjectCode: "MA301" },
  { id: 5, subjectName: "Computer Networks", subjectCode: "CS304" }
];

let MOCK_STUDENTS = [
  {
    id: 1, studentId: "STU101", name: "Rahul Sharma", email: "rahul.sharma@college.edu",
    department: "Computer Science", semester: 5, phone: "+91 9876543210",
    totalMarks: 440.0, maxMarks: 500.0, averagePercentage: 88.0, grade: "A", status: "PASS", totalSubjects: 5,
    marks: [
      { subjectId: 1, subjectName: "Java Programming", subjectCode: "CS301", marksObtained: 95.0, maximumMarks: 100.0, percentage: 95.0, grade: "A+" },
      { subjectId: 2, subjectName: "Python for Data Science", subjectCode: "CS302", marksObtained: 85.0, maximumMarks: 100.0, percentage: 85.0, grade: "A" },
      { subjectId: 3, subjectName: "Database Management Systems", subjectCode: "CS303", marksObtained: 90.0, maximumMarks: 100.0, percentage: 90.0, grade: "A+" },
      { subjectId: 4, subjectName: "Discrete Mathematics", subjectCode: "MA301", marksObtained: 80.0, maximumMarks: 100.0, percentage: 80.0, grade: "A" },
      { subjectId: 5, subjectName: "Computer Networks", subjectCode: "CS304", marksObtained: 90.0, maximumMarks: 100.0, percentage: 90.0, grade: "A+" }
    ]
  },
  {
    id: 2, studentId: "STU102", name: "Priya Patel", email: "priya.patel@college.edu",
    department: "Information Science", semester: 5, phone: "+91 9876543211",
    totalMarks: 475.0, maxMarks: 500.0, averagePercentage: 95.0, grade: "A+", status: "PASS", totalSubjects: 5,
    marks: [
      { subjectId: 1, subjectName: "Java Programming", subjectCode: "CS301", marksObtained: 98.0, maximumMarks: 100.0, percentage: 98.0, grade: "A+" },
      { subjectId: 2, subjectName: "Python for Data Science", subjectCode: "CS302", marksObtained: 96.0, maximumMarks: 100.0, percentage: 96.0, grade: "A+" },
      { subjectId: 3, subjectName: "Database Management Systems", subjectCode: "CS303", marksObtained: 94.0, maximumMarks: 100.0, percentage: 94.0, grade: "A+" },
      { subjectId: 4, subjectName: "Discrete Mathematics", subjectCode: "MA301", marksObtained: 95.0, maximumMarks: 100.0, percentage: 95.0, grade: "A+" },
      { subjectId: 5, subjectName: "Computer Networks", subjectCode: "CS304", marksObtained: 92.0, maximumMarks: 100.0, percentage: 92.0, grade: "A+" }
    ]
  },
  {
    id: 3, studentId: "STU103", name: "Amit Verma", email: "amit.verma@college.edu",
    department: "Electronics & Comm.", semester: 3, phone: "+91 9876543212",
    totalMarks: 370.0, maxMarks: 500.0, averagePercentage: 74.0, grade: "B", status: "PASS", totalSubjects: 5,
    marks: [
      { subjectId: 1, subjectName: "Java Programming", subjectCode: "CS301", marksObtained: 74.0, maximumMarks: 100.0, percentage: 74.0, grade: "B" },
      { subjectId: 2, subjectName: "Python for Data Science", subjectCode: "CS302", marksObtained: 78.0, maximumMarks: 100.0, percentage: 78.0, grade: "B" },
      { subjectId: 3, subjectName: "Database Management Systems", subjectCode: "CS303", marksObtained: 70.0, maximumMarks: 100.0, percentage: 70.0, grade: "B" },
      { subjectId: 4, subjectName: "Discrete Mathematics", subjectCode: "MA301", marksObtained: 72.0, maximumMarks: 100.0, percentage: 72.0, grade: "B" },
      { subjectId: 5, subjectName: "Computer Networks", subjectCode: "CS304", marksObtained: 76.0, maximumMarks: 100.0, percentage: 76.0, grade: "B" }
    ]
  },
  {
    id: 4, studentId: "STU104", name: "Sneha Kulkarni", email: "sneha.k@college.edu",
    department: "AI & Data Science", semester: 5, phone: "+91 9876543213",
    totalMarks: 277.0, maxMarks: 500.0, averagePercentage: 55.4, grade: "D", status: "PASS", totalSubjects: 5,
    marks: [
      { subjectId: 1, subjectName: "Java Programming", subjectCode: "CS301", marksObtained: 54.0, maximumMarks: 100.0, percentage: 54.0, grade: "D" },
      { subjectId: 2, subjectName: "Python for Data Science", subjectCode: "CS302", marksObtained: 58.0, maximumMarks: 100.0, percentage: 58.0, grade: "D" },
      { subjectId: 3, subjectName: "Database Management Systems", subjectCode: "CS303", marksObtained: 52.0, maximumMarks: 100.0, percentage: 52.0, grade: "D" },
      { subjectId: 4, subjectName: "Discrete Mathematics", subjectCode: "MA301", marksObtained: 55.0, maximumMarks: 100.0, percentage: 55.0, grade: "D" },
      { subjectId: 5, subjectName: "Computer Networks", subjectCode: "CS304", marksObtained: 58.0, maximumMarks: 100.0, percentage: 58.0, grade: "D" }
    ]
  },
  {
    id: 5, studentId: "STU105", name: "Vikram Singh", email: "vikram.s@college.edu",
    department: "Mechanical Engg", semester: 7, phone: "+91 9876543214",
    totalMarks: 211.0, maxMarks: 500.0, averagePercentage: 42.2, grade: "F", status: "FAIL", totalSubjects: 5,
    marks: [
      { subjectId: 1, subjectName: "Java Programming", subjectCode: "CS301", marksObtained: 42.0, maximumMarks: 100.0, percentage: 42.0, grade: "F" },
      { subjectId: 2, subjectName: "Python for Data Science", subjectCode: "CS302", marksObtained: 45.0, maximumMarks: 100.0, percentage: 45.0, grade: "F" },
      { subjectId: 3, subjectName: "Database Management Systems", subjectCode: "CS303", marksObtained: 38.0, maximumMarks: 100.0, percentage: 38.0, grade: "F" },
      { subjectId: 4, subjectName: "Discrete Mathematics", subjectCode: "MA301", marksObtained: 40.0, maximumMarks: 100.0, percentage: 40.0, grade: "F" },
      { subjectId: 5, subjectName: "Computer Networks", subjectCode: "CS304", marksObtained: 46.0, maximumMarks: 100.0, percentage: 46.0, grade: "F" }
    ]
  }
];

let isMockMode = false;

/**
 * Perform a GET request to the backend REST API with mock fallback
 */
async function apiGet(endpoint) {
  try {
    const controller = new AbortController();
    const timeoutId = setTimeout(() => controller.abort(), 1500);

    const res = await fetch(`${API_BASE_URL}${endpoint}`, { signal: controller.signal });
    clearTimeout(timeoutId);

    if (!res.ok) {
      throw new Error(`HTTP ${res.status}: ${res.statusText}`);
    }
    isMockMode = false;
    updateBackendStatus(true);
    return await res.json();
  } catch (err) {
    isMockMode = true;
    updateBackendStatus(false);
    return getMockData(endpoint);
  }
}

/**
 * Mock data resolver
 */
function getMockData(endpoint) {
  if (endpoint.startsWith('/students')) {
    if (endpoint === '/students' || endpoint.startsWith('/students?')) {
      return MOCK_STUDENTS;
    }
    const id = parseInt(endpoint.split('/').pop(), 10);
    const s = MOCK_STUDENTS.find(item => item.id === id);
    if (s) return s;
    return MOCK_STUDENTS[0];
  }

  if (endpoint === '/subjects') {
    return MOCK_SUBJECTS;
  }

  if (endpoint.startsWith('/marks/')) {
    const studentId = parseInt(endpoint.split('/').pop(), 10);
    const s = MOCK_STUDENTS.find(item => item.id === studentId);
    return s ? s.marks : [];
  }

  if (endpoint === '/analytics') {
    return calculateMockAnalytics();
  }

  if (endpoint.startsWith('/analytics/comparison')) {
    const params = new URLSearchParams(endpoint.split('?')[1] || '');
    const ids = (params.get('studentIds') || '1,2,3').split(',').map(Number);
    return calculateMockComparison(ids);
  }

  return [];
}

function calculateMockAnalytics() {
  const total = MOCK_STUDENTS.length;
  let totalAvg = 0;
  let passed = 0;
  let failed = 0;
  let max = -1, min = 101;
  let top = null, low = null;
  const gradeDist = { "A+": 0, "A": 0, "B": 0, "C": 0, "D": 0, "F": 0 };

  MOCK_STUDENTS.forEach(s => {
    totalAvg += s.averagePercentage;
    if (s.averagePercentage > max) { max = s.averagePercentage; top = s; }
    if (s.averagePercentage < min) { min = s.averagePercentage; low = s; }
    if (s.status === 'PASS') passed++; else failed++;
    if (gradeDist[s.grade] !== undefined) gradeDist[s.grade]++;
  });

  const subAnalytics = MOCK_SUBJECTS.map(sub => {
    let sum = 0, hMark = -1, lMark = 101, hName = '', lName = '';
    MOCK_STUDENTS.forEach(s => {
      const m = s.marks.find(x => x.subjectId === sub.id);
      if (m) {
        sum += m.marksObtained;
        if (m.marksObtained > hMark) { hMark = m.marksObtained; hName = s.name; }
        if (m.marksObtained < lMark) { lMark = m.marksObtained; lName = s.name; }
      }
    });
    return {
      subjectId: sub.id, subjectName: sub.subjectName, subjectCode: sub.subjectCode,
      subjectAverage: Math.round((sum / total) * 10.0) / 10.0,
      highestMark: hMark, highestScorerName: hName,
      lowestMark: lMark, lowestScorerName: lName
    };
  });

  return {
    totalStudents: total,
    classAverage: Math.round((totalAvg / total) * 100.0) / 100.0,
    highestScore: max, lowestScore: min,
    passPercentage: Math.round((passed / total) * 1000.0) / 10.0,
    failPercentage: Math.round((failed / total) * 1000.0) / 10.0,
    passedStudents: passed, failedStudents: failed,
    topPerformer: top ? { id: top.id, studentId: top.studentId, name: top.name, department: top.department, averagePercentage: top.averagePercentage, grade: top.grade } : null,
    lowestPerformer: low ? { id: low.id, studentId: low.studentId, name: low.name, department: low.department, averagePercentage: low.averagePercentage, grade: low.grade } : null,
    gradeDistribution: gradeDist,
    subjectAnalytics: subAnalytics
  };
}

function calculateMockComparison(ids) {
  const chosen = MOCK_STUDENTS.filter(s => ids.includes(s.id));
  const subNames = MOCK_SUBJECTS.map(s => s.subjectName);
  const matrix = {};

  subNames.forEach((sName, sIdx) => {
    matrix[sName] = chosen.map(st => {
      const m = st.marks.find(x => x.subjectName === sName);
      return m ? m.marksObtained : 0;
    });
  });

  let topper = chosen[0];
  chosen.forEach(s => {
    if (s.averagePercentage > (topper ? topper.averagePercentage : 0)) topper = s;
  });

  return {
    students: chosen,
    subjects: subNames,
    topperStudentId: topper ? topper.id : null,
    topperName: topper ? topper.name : "",
    topperAverage: topper ? topper.averagePercentage : 0,
    subjectComparisonMatrix: matrix
  };
}

/**
 * Perform a POST request
 */
async function apiPost(endpoint, data) {
  if (isMockMode) {
    if (endpoint === '/students') {
      const newId = MOCK_STUDENTS.length + 1;
      const newStudent = {
        id: newId,
        studentId: data.studentId,
        name: data.name,
        email: data.email,
        department: data.department,
        semester: data.semester,
        phone: data.phone,
        totalMarks: 0,
        maxMarks: 0,
        averagePercentage: 0,
        grade: "N/A",
        status: "PENDING",
        totalSubjects: 0,
        marks: []
      };
      MOCK_STUDENTS.push(newStudent);
      return newStudent;
    }
    if (endpoint === '/marks') {
      const student = MOCK_STUDENTS.find(s => s.id === data.studentId);
      if (student) {
        student.marks = data.subjectMarks.map(sm => {
          const sub = MOCK_SUBJECTS.find(x => x.id === sm.subjectId) || { subjectName: "Subject", subjectCode: "CS00" };
          return {
            subjectId: sm.subjectId,
            subjectName: sub.subjectName,
            subjectCode: sub.subjectCode,
            marksObtained: sm.marksObtained,
            maximumMarks: 100.0,
            percentage: sm.marksObtained,
            grade: computeGradeFromPercentage(sm.marksObtained)
          };
        });
        const total = student.marks.reduce((acc, m) => acc + m.marksObtained, 0);
        student.totalMarks = total;
        student.maxMarks = student.marks.length * 100.0;
        student.averagePercentage = student.maxMarks > 0 ? (total / student.maxMarks) * 100.0 : 0;
        student.grade = computeGradeFromPercentage(student.averagePercentage);
        student.status = student.averagePercentage >= 50.0 ? "PASS" : "FAIL";
        student.totalSubjects = student.marks.length;
      }
      return student ? student.marks : [];
    }
  }

  const res = await fetch(`${API_BASE_URL}${endpoint}`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(data)
  });
  if (!res.ok) {
    const errData = await res.json().catch(() => ({}));
    throw new Error(errData.message || `HTTP ${res.status}: ${res.statusText}`);
  }
  return await res.json();
}

/**
 * Perform a PUT request
 */
async function apiPut(endpoint, data) {
  if (isMockMode && endpoint.startsWith('/students/')) {
    const id = parseInt(endpoint.split('/').pop(), 10);
    const s = MOCK_STUDENTS.find(x => x.id === id);
    if (s) Object.assign(s, data);
    return s;
  }

  const res = await fetch(`${API_BASE_URL}${endpoint}`, {
    method: 'PUT',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(data)
  });
  if (!res.ok) {
    const errData = await res.json().catch(() => ({}));
    throw new Error(errData.message || `HTTP ${res.status}: ${res.statusText}`);
  }
  return await res.json();
}

/**
 * Perform a DELETE request
 */
async function apiDelete(endpoint) {
  if (isMockMode && endpoint.startsWith('/students/')) {
    const id = parseInt(endpoint.split('/').pop(), 10);
    MOCK_STUDENTS = MOCK_STUDENTS.filter(x => x.id !== id);
    return { message: "Deleted" };
  }

  const res = await fetch(`${API_BASE_URL}${endpoint}`, {
    method: 'DELETE'
  });
  if (!res.ok) {
    const errData = await res.json().catch(() => ({}));
    throw new Error(errData.message || `HTTP ${res.status}: ${res.statusText}`);
  }
  return await res.json();
}

/**
 * Updates the visual status badge in the sidebar
 */
function updateBackendStatus(connected) {
  const statusEl = document.getElementById('backendStatus');
  if (!statusEl) return;
  const pulse = statusEl.previousElementSibling;

  if (connected) {
    statusEl.textContent = 'API: Live (Port 8080)';
    if (pulse) pulse.style.backgroundColor = 'var(--success)';
  } else {
    statusEl.textContent = 'Demo Mode (Backend Offline)';
    if (pulse) pulse.style.backgroundColor = 'var(--warning)';
  }
}

/**
 * Shows an attractive floating toast notification
 */
function showToast(message, type = 'info') {
  const container = document.getElementById('toastContainer');
  if (!container) return;

  const toast = document.createElement('div');
  toast.className = `toast ${type}`;

  const iconName = type === 'success' ? 'check-circle' : (type === 'error' ? 'alert-triangle' : 'info');

  toast.innerHTML = `
    <i data-lucide="${iconName}"></i>
    <div>
      <div style="font-weight: 600; font-size: 0.85rem;">${type.toUpperCase()}</div>
      <div style="font-size: 0.82rem; color: var(--text-muted);">${message}</div>
    </div>
  `;

  container.appendChild(toast);
  if (window.lucide) lucide.createIcons({ root: toast });

  setTimeout(() => {
    toast.style.opacity = '0';
    toast.style.transform = 'translateX(100%)';
    toast.style.transition = 'all 0.3s ease';
    setTimeout(() => toast.remove(), 300);
  }, 4000);
}

/**
 * Global grade calculator matching specifications
 */
function computeGradeFromPercentage(pct) {
  if (pct >= 90.0) return 'A+';
  if (pct >= 80.0) return 'A';
  if (pct >= 70.0) return 'B';
  if (pct >= 60.0) return 'C';
  if (pct >= 50.0) return 'D';
  return 'F';
}
