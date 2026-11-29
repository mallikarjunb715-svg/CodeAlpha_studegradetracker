package com.grade.tracker.config;

import com.grade.tracker.entity.Mark;
import com.grade.tracker.entity.Student;
import com.grade.tracker.entity.Subject;
import com.grade.tracker.repository.MarkRepository;
import com.grade.tracker.repository.StudentRepository;
import com.grade.tracker.repository.SubjectRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private SubjectRepository subjectRepository;

    @Autowired
    private MarkRepository markRepository;

    @Override
    public void run(String... args) throws Exception {
        // If subjects do not exist, populate them
        if (subjectRepository.count() == 0) {
            Subject s1 = subjectRepository.save(new Subject("Java Programming", "CS301"));
            Subject s2 = subjectRepository.save(new Subject("Python for Data Science", "CS302"));
            Subject s3 = subjectRepository.save(new Subject("Database Management Systems", "CS303"));
            Subject s4 = subjectRepository.save(new Subject("Discrete Mathematics", "MA301"));
            Subject s5 = subjectRepository.save(new Subject("Computer Networks", "CS304"));

            // If students do not exist, populate 5 sample students
            if (studentRepository.count() == 0) {
                // Student 1: Rahul Sharma (A Grade - High Performer)
                Student st1 = studentRepository.save(new Student("STU101", "Rahul Sharma", "rahul.sharma@college.edu", "Computer Science", 5, "+91 9876543210"));
                markRepository.save(new Mark(st1, s1, 95.0, 100.0));
                markRepository.save(new Mark(st1, s2, 85.0, 100.0));
                markRepository.save(new Mark(st1, s3, 90.0, 100.0));
                markRepository.save(new Mark(st1, s4, 80.0, 100.0));
                markRepository.save(new Mark(st1, s5, 90.0, 100.0));

                // Student 2: Priya Patel (A+ Grade - Class Topper)
                Student st2 = studentRepository.save(new Student("STU102", "Priya Patel", "priya.patel@college.edu", "Information Science", 5, "+91 9876543211"));
                markRepository.save(new Mark(st2, s1, 98.0, 100.0));
                markRepository.save(new Mark(st2, s2, 96.0, 100.0));
                markRepository.save(new Mark(st2, s3, 94.0, 100.0));
                markRepository.save(new Mark(st2, s4, 95.0, 100.0));
                markRepository.save(new Mark(st2, s5, 92.0, 100.0));

                // Student 3: Amit Verma (B Grade - Consistent)
                Student st3 = studentRepository.save(new Student("STU103", "Amit Verma", "amit.verma@college.edu", "Electronics & Comm.", 3, "+91 9876543212"));
                markRepository.save(new Mark(st3, s1, 74.0, 100.0));
                markRepository.save(new Mark(st3, s2, 78.0, 100.0));
                markRepository.save(new Mark(st3, s3, 70.0, 100.0));
                markRepository.save(new Mark(st3, s4, 72.0, 100.0));
                markRepository.save(new Mark(st3, s5, 76.0, 100.0));

                // Student 4: Sneha Kulkarni (D Grade - Needs Improvement)
                Student st4 = studentRepository.save(new Student("STU104", "Sneha Kulkarni", "sneha.k@college.edu", "AI & Data Science", 5, "+91 9876543213"));
                markRepository.save(new Mark(st4, s1, 54.0, 100.0));
                markRepository.save(new Mark(st4, s2, 58.0, 100.0));
                markRepository.save(new Mark(st4, s3, 52.0, 100.0));
                markRepository.save(new Mark(st4, s4, 55.0, 100.0));
                markRepository.save(new Mark(st4, s5, 58.0, 100.0));

                // Student 5: Vikram Singh (F Grade - Backlog)
                Student st5 = studentRepository.save(new Student("STU105", "Vikram Singh", "vikram.s@college.edu", "Mechanical Engg", 7, "+91 9876543214"));
                markRepository.save(new Mark(st5, s1, 42.0, 100.0));
                markRepository.save(new Mark(st5, s2, 45.0, 100.0));
                markRepository.save(new Mark(st5, s3, 38.0, 100.0));
                markRepository.save(new Mark(st5, s4, 40.0, 100.0));
                markRepository.save(new Mark(st5, s5, 46.0, 100.0));

                System.out.println(">>> [STUDENT GRADE TRACKER] Sample data initialized successfully! <<<");
            }
        }
    }
}
