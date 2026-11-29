-- ==============================================================================
-- SAMPLE DATA FOR STUDENT GRADE TRACKER
-- ==============================================================================

-- 1. Insert Core Academic Subjects
INSERT INTO subjects (id, subject_name, subject_code) VALUES
(1, 'Java Programming', 'CS301'),
(2, 'Python for Data Science', 'CS302'),
(3, 'Database Management Systems', 'CS303'),
(4, 'Discrete Mathematics', 'MA301'),
(5, 'Computer Networks', 'CS304')
ON DUPLICATE KEY UPDATE subject_name=VALUES(subject_name);

-- 2. Insert 5 Sample Students across various departments & semesters
INSERT INTO students (id, student_id, name, email, department, semester, phone) VALUES
(1, 'STU101', 'Rahul Sharma', 'rahul.sharma@college.edu', 'Computer Science', 5, '+91 9876543210'),
(2, 'STU102', 'Priya Patel', 'priya.patel@college.edu', 'Information Science', 5, '+91 9876543211'),
(3, 'STU103', 'Amit Verma', 'amit.verma@college.edu', 'Electronics & Comm.', 3, '+91 9876543212'),
(4, 'STU104', 'Sneha Kulkarni', 'sneha.k@college.edu', 'AI & Data Science', 5, '+91 9876543213'),
(5, 'STU105', 'Vikram Singh', 'vikram.s@college.edu', 'Mechanical Engg', 7, '+91 9876543214')
ON DUPLICATE KEY UPDATE name=VALUES(name);

-- 3. Insert Academic Marks
-- Student 1: Rahul Sharma (Grade: A - High Performer, Avg: 88.0%)
INSERT INTO marks (student_id, subject_id, marks_obtained, maximum_marks) VALUES
(1, 1, 95.0, 100.0),
(1, 2, 85.0, 100.0),
(1, 3, 90.0, 100.0),
(1, 4, 80.0, 100.0),
(1, 5, 90.0, 100.0);

-- Student 2: Priya Patel (Grade: A+ - Class Topper, Avg: 95.0%)
INSERT INTO marks (student_id, subject_id, marks_obtained, maximum_marks) VALUES
(2, 1, 98.0, 100.0),
(2, 2, 96.0, 100.0),
(2, 3, 94.0, 100.0),
(2, 4, 95.0, 100.0),
(2, 5, 92.0, 100.0);

-- Student 3: Amit Verma (Grade: B - Consistent, Avg: 74.0%)
INSERT INTO marks (student_id, subject_id, marks_obtained, maximum_marks) VALUES
(3, 1, 74.0, 100.0),
(3, 2, 78.0, 100.0),
(3, 3, 70.0, 100.0),
(3, 4, 72.0, 100.0),
(3, 5, 76.0, 100.0);

-- Student 4: Sneha Kulkarni (Grade: D - Needs Improvement, Avg: 55.4%)
INSERT INTO marks (student_id, subject_id, marks_obtained, maximum_marks) VALUES
(4, 1, 54.0, 100.0),
(4, 2, 58.0, 100.0),
(4, 3, 52.0, 100.0),
(4, 4, 55.0, 100.0),
(4, 5, 58.0, 100.0);

-- Student 5: Vikram Singh (Grade: F - Backlog, Avg: 42.2%)
INSERT INTO marks (student_id, subject_id, marks_obtained, maximum_marks) VALUES
(5, 1, 42.0, 100.0),
(5, 2, 45.0, 100.0),
(5, 3, 38.0, 100.0),
(5, 4, 40.0, 100.0),
(5, 5, 46.0, 100.0);
