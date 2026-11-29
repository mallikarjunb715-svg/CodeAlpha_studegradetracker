import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.*;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * ==============================================================================
 * STUDENT GRADE TRACKER - STANDALONE ZERO-CONFIG SERVER
 * ==============================================================================
 * Provides immediate execution out-of-the-box on port 8080 without requiring
 * external Maven or MySQL installations, while serving the exact same REST API
 * contract consumed by the modern web frontend.
 */
public class Server {

    private static final int PORT = 8080;

    // In-memory data store
    static class StudentData {
        long id;
        String studentId;
        String name;
        String email;
        String department;
        int semester;
        String phone;
        Map<Long, Double> marks = new LinkedHashMap<>(); // subjectId -> mark
    }

    static class SubjectData {
        long id;
        String subjectName;
        String subjectCode;

        SubjectData(long id, String name, String code) {
            this.id = id;
            this.subjectName = name;
            this.subjectCode = code;
        }
    }

    private static final Map<Long, StudentData> students = new ConcurrentHashMap<>();
    private static final Map<Long, SubjectData> subjects = new LinkedHashMap<>();
    private static final AtomicLong studentIdSequence = new AtomicLong(1);

    public static void main(String[] args) throws IOException {
        initSampleData();

        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);

        // API Contexts
        server.createContext("/api/students", new StudentsHandler());
        server.createContext("/api/subjects", new SubjectsHandler());
        server.createContext("/api/marks", new MarksHandler());
        server.createContext("/api/analytics", new AnalyticsHandler());

        // Static Frontend Files Context
        server.createContext("/", new StaticFileHandler());

        server.setExecutor(null); // default multithreaded executor
        server.start();

        System.out.println("==================================================================");
        System.out.println("   STUDENT GRADE TRACKER - SERVER STARTED SUCCESSFULLY            ");
        System.out.println("==================================================================");
        System.out.println("   Web Dashboard URL : http://localhost:8080/index.html           ");
        System.out.println("   REST API Base URL : http://localhost:8080/api/students         ");
        System.out.println("   Analytics Endpoint: http://localhost:8080/api/analytics        ");
        System.out.println("==================================================================");
        System.out.println("   Ready! You can also double click open-frontend.bat to view     ");
        System.out.println("   Press Ctrl + C in this terminal to stop the server.            ");
        System.out.println("==================================================================");
    }

    // =========================================================================
    // SEED SAMPLE DATA
    // =========================================================================

    private static void initSampleData() {
        // Subjects
        subjects.put(1L, new SubjectData(1L, "Java Programming", "CS301"));
        subjects.put(2L, new SubjectData(2L, "Python for Data Science", "CS302"));
        subjects.put(3L, new SubjectData(3L, "Database Management Systems", "CS303"));
        subjects.put(4L, new SubjectData(4L, "Discrete Mathematics", "MA301"));
        subjects.put(5L, new SubjectData(5L, "Computer Networks", "CS304"));

        // Student 1: Rahul Sharma (A Grade - 88.0%)
        StudentData s1 = new StudentData();
        s1.id = studentIdSequence.getAndIncrement();
        s1.studentId = "STU101";
        s1.name = "Rahul Sharma";
        s1.email = "rahul.sharma@college.edu";
        s1.department = "Computer Science";
        s1.semester = 5;
        s1.phone = "+91 9876543210";
        s1.marks.put(1L, 95.0);
        s1.marks.put(2L, 85.0);
        s1.marks.put(3L, 90.0);
        s1.marks.put(4L, 80.0);
        s1.marks.put(5L, 90.0);
        students.put(s1.id, s1);

        // Student 2: Priya Patel (A+ Grade - 95.0% - Class Topper)
        StudentData s2 = new StudentData();
        s2.id = studentIdSequence.getAndIncrement();
        s2.studentId = "STU102";
        s2.name = "Priya Patel";
        s2.email = "priya.patel@college.edu";
        s2.department = "Information Science";
        s2.semester = 5;
        s2.phone = "+91 9876543211";
        s2.marks.put(1L, 98.0);
        s2.marks.put(2L, 96.0);
        s2.marks.put(3L, 94.0);
        s2.marks.put(4L, 95.0);
        s2.marks.put(5L, 92.0);
        students.put(s2.id, s2);

        // Student 3: Amit Verma (B Grade - 74.0%)
        StudentData s3 = new StudentData();
        s3.id = studentIdSequence.getAndIncrement();
        s3.studentId = "STU103";
        s3.name = "Amit Verma";
        s3.email = "amit.verma@college.edu";
        s3.department = "Electronics & Comm.";
        s3.semester = 3;
        s3.phone = "+91 9876543212";
        s3.marks.put(1L, 74.0);
        s3.marks.put(2L, 78.0);
        s3.marks.put(3L, 70.0);
        s3.marks.put(4L, 72.0);
        s3.marks.put(5L, 76.0);
        students.put(s3.id, s3);

        // Student 4: Sneha Kulkarni (D Grade - 55.4%)
        StudentData s4 = new StudentData();
        s4.id = studentIdSequence.getAndIncrement();
        s4.studentId = "STU104";
        s4.name = "Sneha Kulkarni";
        s4.email = "sneha.k@college.edu";
        s4.department = "AI & Data Science";
        s4.semester = 5;
        s4.phone = "+91 9876543213";
        s4.marks.put(1L, 54.0);
        s4.marks.put(2L, 58.0);
        s4.marks.put(3L, 52.0);
        s4.marks.put(4L, 55.0);
        s4.marks.put(5L, 58.0);
        students.put(s4.id, s4);

        // Student 5: Vikram Singh (F Grade - 42.2% - Backlog)
        StudentData s5 = new StudentData();
        s5.id = studentIdSequence.getAndIncrement();
        s5.studentId = "STU105";
        s5.name = "Vikram Singh";
        s5.email = "vikram.s@college.edu";
        s5.department = "Mechanical Engg";
        s5.semester = 7;
        s5.phone = "+91 9876543214";
        s5.marks.put(1L, 42.0);
        s5.marks.put(2L, 45.0);
        s5.marks.put(3L, 38.0);
        s5.marks.put(4L, 40.0);
        s5.marks.put(5L, 46.0);
        students.put(s5.id, s5);
    }

    // =========================================================================
    // HTTP HANDLERS
    // =========================================================================

    /**
     * /api/students handler (GET all/search, POST create, GET/PUT/DELETE by ID)
     */
    static class StudentsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange ex) throws IOException {
            addCorsHeaders(ex);
            String method = ex.getRequestMethod().toUpperCase();
            if (method.equals("OPTIONS")) {
                ex.sendResponseHeaders(204, -1);
                return;
            }

            String path = ex.getRequestURI().getPath();
            String query = ex.getRequestURI().getQuery();

            try {
                if (path.equals("/api/students") || path.equals("/api/students/")) {
                    if (method.equals("GET")) {
                        String searchQuery = extractQueryParam(query, "search");
                        List<Map<String, Object>> list = new ArrayList<>();
                        for (StudentData s : students.values()) {
                            if (searchQuery == null || searchQuery.isEmpty() ||
                                s.name.toLowerCase().contains(searchQuery.toLowerCase()) ||
                                s.studentId.toLowerCase().contains(searchQuery.toLowerCase()) ||
                                s.department.toLowerCase().contains(searchQuery.toLowerCase())) {
                                list.add(buildStudentJson(s));
                            }
                        }
                        sendJsonResponse(ex, 200, toJsonArray(list));
                    } else if (method.equals("POST")) {
                        String body = readRequestBody(ex);
                        Map<String, String> map = parseJsonMap(body);

                        String sId = map.getOrDefault("studentId", "").trim();
                        // Check uniqueness
                        for (StudentData existing : students.values()) {
                            if (existing.studentId.equalsIgnoreCase(sId)) {
                                sendJsonResponse(ex, 409, "{\"error\":\"Student ID already exists\"}");
                                return;
                            }
                        }

                        StudentData ns = new StudentData();
                        ns.id = studentIdSequence.getAndIncrement();
                        ns.studentId = sId;
                        ns.name = map.getOrDefault("name", "").trim();
                        ns.email = map.getOrDefault("email", "").trim();
                        ns.department = map.getOrDefault("department", "").trim();
                        ns.semester = Integer.parseInt(map.getOrDefault("semester", "1"));
                        ns.phone = map.getOrDefault("phone", "").trim();

                        students.put(ns.id, ns);
                        sendJsonResponse(ex, 201, toJsonObject(buildStudentJson(ns)));
                    }
                } else if (path.startsWith("/api/students/")) {
                    String idStr = path.substring("/api/students/".length());
                    if (idStr.startsWith("code/")) {
                        String code = idStr.substring(5);
                        StudentData found = null;
                        for (StudentData s : students.values()) {
                            if (s.studentId.equalsIgnoreCase(code)) { found = s; break; }
                        }
                        if (found != null) {
                            sendJsonResponse(ex, 200, toJsonObject(buildStudentJson(found)));
                        } else {
                            sendJsonResponse(ex, 404, "{\"error\":\"Student not found\"}");
                        }
                        return;
                    }

                    long id = Long.parseLong(idStr);
                    StudentData s = students.get(id);

                    if (s == null) {
                        sendJsonResponse(ex, 404, "{\"error\":\"Student not found\"}");
                        return;
                    }

                    if (method.equals("GET")) {
                        sendJsonResponse(ex, 200, toJsonObject(buildStudentJson(s)));
                    } else if (method.equals("PUT")) {
                        String body = readRequestBody(ex);
                        Map<String, String> map = parseJsonMap(body);
                        s.studentId = map.getOrDefault("studentId", s.studentId).trim();
                        s.name = map.getOrDefault("name", s.name).trim();
                        s.email = map.getOrDefault("email", s.email).trim();
                        s.department = map.getOrDefault("department", s.department).trim();
                        s.semester = Integer.parseInt(map.getOrDefault("semester", String.valueOf(s.semester)));
                        s.phone = map.getOrDefault("phone", s.phone).trim();

                        sendJsonResponse(ex, 200, toJsonObject(buildStudentJson(s)));
                    } else if (method.equals("DELETE")) {
                        students.remove(id);
                        sendJsonResponse(ex, 200, "{\"message\":\"Student deleted successfully\"}");
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
                sendJsonResponse(ex, 500, "{\"error\":\"" + e.getMessage() + "\"}");
            }
        }
    }

    /**
     * /api/subjects handler
     */
    static class SubjectsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange ex) throws IOException {
            addCorsHeaders(ex);
            if (ex.getRequestMethod().equalsIgnoreCase("OPTIONS")) {
                ex.sendResponseHeaders(204, -1);
                return;
            }

            List<Map<String, Object>> list = new ArrayList<>();
            for (SubjectData sub : subjects.values()) {
                Map<String, Object> map = new LinkedHashMap<>();
                map.put("id", sub.id);
                map.put("subjectName", sub.subjectName);
                map.put("subjectCode", sub.subjectCode);
                list.add(map);
            }
            sendJsonResponse(ex, 200, toJsonArray(list));
        }
    }

    /**
     * /api/marks handler
     */
    static class MarksHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange ex) throws IOException {
            addCorsHeaders(ex);
            String method = ex.getRequestMethod().toUpperCase();
            if (method.equals("OPTIONS")) {
                ex.sendResponseHeaders(204, -1);
                return;
            }

            String path = ex.getRequestURI().getPath();

            if (method.equals("GET") && path.startsWith("/api/marks/")) {
                long studentId = Long.parseLong(path.substring("/api/marks/".length()));
                StudentData s = students.get(studentId);
                if (s == null) {
                    sendJsonResponse(ex, 404, "{\"error\":\"Student not found\"}");
                    return;
                }
                List<Map<String, Object>> list = buildMarksList(s);
                sendJsonResponse(ex, 200, toJsonArray(list));
            } else if (method.equals("POST")) {
                String body = readRequestBody(ex);
                // Simple parsing for marks payload
                long studentId = parseStudentIdFromBody(body);
                StudentData s = students.get(studentId);
                if (s == null) {
                    sendJsonResponse(ex, 404, "{\"error\":\"Student not found\"}");
                    return;
                }

                // Extract subject marks entries
                parseAndApplyMarks(body, s);
                sendJsonResponse(ex, 200, toJsonArray(buildMarksList(s)));
            }
        }
    }

    /**
     * /api/analytics and /api/analytics/comparison handler
     */
    static class AnalyticsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange ex) throws IOException {
            addCorsHeaders(ex);
            if (ex.getRequestMethod().equalsIgnoreCase("OPTIONS")) {
                ex.sendResponseHeaders(204, -1);
                return;
            }

            String path = ex.getRequestURI().getPath();
            String query = ex.getRequestURI().getQuery();

            if (path.equals("/api/analytics/comparison")) {
                String idsStr = extractQueryParam(query, "studentIds");
                List<Long> ids = new ArrayList<>();
                if (idsStr != null && !idsStr.isEmpty()) {
                    for (String part : idsStr.split(",")) {
                        try { ids.add(Long.parseLong(part.trim())); } catch (Exception ignored) {}
                    }
                }

                List<Map<String, Object>> studentList = new ArrayList<>();
                StudentData topper = null;
                double topperAvg = -1.0;

                for (Long id : ids) {
                    StudentData s = students.get(id);
                    if (s != null) {
                        Map<String, Object> sJson = buildStudentJson(s);
                        studentList.add(sJson);
                        double avg = (double) sJson.get("averagePercentage");
                        if (avg > topperAvg) {
                            topperAvg = avg;
                            topper = s;
                        }
                    }
                }

                List<String> subNames = new ArrayList<>();
                for (SubjectData sub : subjects.values()) subNames.add(sub.subjectName);

                Map<String, List<Double>> matrix = new LinkedHashMap<>();
                for (SubjectData sub : subjects.values()) {
                    List<Double> marksList = new ArrayList<>();
                    for (Long id : ids) {
                        StudentData s = students.get(id);
                        marksList.add(s != null ? s.marks.getOrDefault(sub.id, 0.0) : 0.0);
                    }
                    matrix.put(sub.subjectName, marksList);
                }

                Map<String, Object> resp = new LinkedHashMap<>();
                resp.put("students", studentList);
                resp.put("subjects", subNames);
                resp.put("topperStudentId", topper != null ? topper.id : 0);
                resp.put("topperName", topper != null ? topper.name : "");
                resp.put("topperAverage", topperAvg >= 0 ? topperAvg : 0.0);
                resp.put("subjectComparisonMatrix", matrix);

                sendJsonResponse(ex, 200, toJsonObject(resp));
            } else {
                // Dashboard summary
                int totalStudents = students.size();
                double totalAvgSum = 0.0;
                double maxScore = -1.0;
                double minScore = 101.0;
                long passCount = 0;
                long failCount = 0;
                StudentData topStudent = null;
                StudentData bottomStudent = null;

                Map<String, Long> gradeDist = new LinkedHashMap<>();
                gradeDist.put("A+", 0L);
                gradeDist.put("A", 0L);
                gradeDist.put("B", 0L);
                gradeDist.put("C", 0L);
                gradeDist.put("D", 0L);
                gradeDist.put("F", 0L);

                for (StudentData s : students.values()) {
                    Map<String, Object> sDto = buildStudentJson(s);
                    double avg = (double) sDto.get("averagePercentage");
                    totalAvgSum += avg;

                    if (avg > maxScore) { maxScore = avg; topStudent = s; }
                    if (avg < minScore && !s.marks.isEmpty()) { minScore = avg; bottomStudent = s; }

                    if ("PASS".equals(sDto.get("status"))) passCount++;
                    else failCount++;

                    String g = (String) sDto.get("grade");
                    if (gradeDist.containsKey(g)) gradeDist.put(g, gradeDist.get(g) + 1);
                }

                double classAvg = totalStudents > 0 ? totalAvgSum / totalStudents : 0.0;
                double passPct = totalStudents > 0 ? ((double) passCount / totalStudents) * 100.0 : 0.0;
                double failPct = totalStudents > 0 ? ((double) failCount / totalStudents) * 100.0 : 0.0;

                // Subject analytics
                List<Map<String, Object>> subAnalytics = new ArrayList<>();
                for (SubjectData sub : subjects.values()) {
                    Map<String, Object> subMap = new LinkedHashMap<>();
                    subMap.put("subjectId", sub.id);
                    subMap.put("subjectName", sub.subjectName);
                    subMap.put("subjectCode", sub.subjectCode);

                    double sum = 0.0;
                    double hMark = -1.0;
                    double lMark = 101.0;
                    String hScorer = "N/A";
                    String lScorer = "N/A";
                    int count = 0;

                    for (StudentData s : students.values()) {
                        Double m = s.marks.get(sub.id);
                        if (m != null) {
                            sum += m;
                            count++;
                            if (m > hMark) { hMark = m; hScorer = s.name; }
                            if (m < lMark) { lMark = m; lScorer = s.name; }
                        }
                    }

                    subMap.put("subjectAverage", count > 0 ? Math.round((sum / count) * 10.0) / 10.0 : 0.0);
                    subMap.put("highestMark", hMark >= 0 ? hMark : 0.0);
                    subMap.put("highestScorerName", hScorer);
                    subMap.put("lowestMark", lMark <= 100 ? lMark : 0.0);
                    subMap.put("lowestScorerName", lScorer);
                    subAnalytics.add(subMap);
                }

                Map<String, Object> analytics = new LinkedHashMap<>();
                analytics.put("totalStudents", (long) totalStudents);
                analytics.put("classAverage", Math.round(classAvg * 100.0) / 100.0);
                analytics.put("highestScore", maxScore >= 0 ? Math.round(maxScore * 10.0) / 10.0 : 0.0);
                analytics.put("lowestScore", minScore <= 100 ? Math.round(minScore * 10.0) / 10.0 : 0.0);
                analytics.put("passPercentage", Math.round(passPct * 10.0) / 10.0);
                analytics.put("failPercentage", Math.round(failPct * 10.0) / 10.0);
                analytics.put("passedStudents", passCount);
                analytics.put("failedStudents", failCount);

                if (topStudent != null) {
                    Map<String, Object> topMap = new LinkedHashMap<>();
                    topMap.put("id", topStudent.id);
                    topMap.put("studentId", topStudent.studentId);
                    topMap.put("name", topStudent.name);
                    topMap.put("department", topStudent.department);
                    topMap.put("averagePercentage", Math.round(maxScore * 10.0) / 10.0);
                    topMap.put("grade", computeGrade(maxScore));
                    analytics.put("topPerformer", topMap);
                }

                if (bottomStudent != null) {
                    Map<String, Object> lowMap = new LinkedHashMap<>();
                    lowMap.put("id", bottomStudent.id);
                    lowMap.put("studentId", bottomStudent.studentId);
                    lowMap.put("name", bottomStudent.name);
                    lowMap.put("department", bottomStudent.department);
                    lowMap.put("averagePercentage", Math.round(minScore * 10.0) / 10.0);
                    lowMap.put("grade", computeGrade(minScore));
                    analytics.put("lowestPerformer", lowMap);
                }

                analytics.put("gradeDistribution", gradeDist);
                analytics.put("subjectAnalytics", subAnalytics);

                sendJsonResponse(ex, 200, toJsonObject(analytics));
            }
        }
    }

    /**
     * Static file handler serving frontend files
     */
    static class StaticFileHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange ex) throws IOException {
            String path = ex.getRequestURI().getPath();
            if (path.equals("/") || path.isEmpty()) {
                path = "/index.html";
            }

            File file = new File("frontend" + path);
            if (!file.exists() || file.isDirectory()) {
                file = new File("student-grade-tracker/frontend" + path);
            }

            if (!file.exists() || file.isDirectory()) {
                String notFound = "<h1>404 Not Found</h1>";
                ex.sendResponseHeaders(404, notFound.length());
                OutputStream os = ex.getResponseBody();
                os.write(notFound.getBytes());
                os.close();
                return;
            }

            String contentType = "text/plain";
            if (path.endsWith(".html")) contentType = "text/html";
            else if (path.endsWith(".css")) contentType = "text/css";
            else if (path.endsWith(".js")) contentType = "application/javascript";
            else if (path.endsWith(".png")) contentType = "image/png";
            else if (path.endsWith(".svg")) contentType = "image/svg+xml";

            ex.getResponseHeaders().set("Content-Type", contentType);
            byte[] bytes = Files.readAllBytes(file.toPath());
            ex.sendResponseHeaders(200, bytes.length);
            OutputStream os = ex.getResponseBody();
            os.write(bytes);
            os.close();
        }
    }

    // =========================================================================
    // CALCULATION & JSON HELPERS
    // =========================================================================

    private static Map<String, Object> buildStudentJson(StudentData s) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", s.id);
        m.put("studentId", s.studentId);
        m.put("name", s.name);
        m.put("email", s.email);
        m.put("department", s.department);
        m.put("semester", s.semester);
        m.put("phone", s.phone);

        double total = 0.0;
        double max = s.marks.size() * 100.0;
        boolean hasBacklog = false;

        List<Map<String, Object>> markList = new ArrayList<>();
        for (Map.Entry<Long, Double> entry : s.marks.entrySet()) {
            SubjectData sub = subjects.get(entry.getKey());
            if (sub != null) {
                Map<String, Object> mDto = new LinkedHashMap<>();
                mDto.put("id", entry.getKey());
                mDto.put("studentId", s.id);
                mDto.put("subjectId", sub.id);
                mDto.put("subjectName", sub.subjectName);
                mDto.put("subjectCode", sub.subjectCode);
                mDto.put("marksObtained", entry.getValue());
                mDto.put("maximumMarks", 100.0);
                mDto.put("percentage", entry.getValue());
                mDto.put("grade", computeGrade(entry.getValue()));
                markList.add(mDto);

                total += entry.getValue();
                if (entry.getValue() < 40.0) hasBacklog = true;
            }
        }

        m.put("totalMarks", Math.round(total * 10.0) / 10.0);
        m.put("maxMarks", max);
        m.put("totalSubjects", s.marks.size());

        if (!s.marks.isEmpty()) {
            double avg = (total / max) * 100.0;
            m.put("averagePercentage", Math.round(avg * 100.0) / 100.0);
            m.put("grade", computeGrade(avg));
            m.put("status", (avg >= 50.0 && !hasBacklog) ? "PASS" : "FAIL");
        } else {
            m.put("averagePercentage", 0.0);
            m.put("grade", "N/A");
            m.put("status", "PENDING");
        }

        m.put("marks", markList);
        return m;
    }

    private static List<Map<String, Object>> buildMarksList(StudentData s) {
        List<Map<String, Object>> list = new ArrayList<>();
        for (Map.Entry<Long, Double> entry : s.marks.entrySet()) {
            SubjectData sub = subjects.get(entry.getKey());
            if (sub != null) {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("id", entry.getKey());
                m.put("studentId", s.id);
                m.put("studentName", s.name);
                m.put("subjectId", sub.id);
                m.put("subjectName", sub.subjectName);
                m.put("subjectCode", sub.subjectCode);
                m.put("marksObtained", entry.getValue());
                m.put("maximumMarks", 100.0);
                m.put("percentage", entry.getValue());
                m.put("grade", computeGrade(entry.getValue()));
                list.add(m);
            }
        }
        return list;
    }

    private static String computeGrade(double pct) {
        if (pct >= 90.0) return "A+";
        if (pct >= 80.0) return "A";
        if (pct >= 70.0) return "B";
        if (pct >= 60.0) return "C";
        if (pct >= 50.0) return "D";
        return "F";
    }

    private static void addCorsHeaders(HttpExchange ex) {
        ex.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        ex.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        ex.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type, Authorization");
    }

    private static void sendJsonResponse(HttpExchange ex, int code, String json) throws IOException {
        ex.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        ex.sendResponseHeaders(code, bytes.length);
        OutputStream os = ex.getResponseBody();
        os.write(bytes);
        os.close();
    }

    private static String readRequestBody(HttpExchange ex) throws IOException {
        InputStream is = ex.getRequestBody();
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        byte[] buf = new byte[1024];
        int len;
        while ((len = is.read(buf)) != -1) {
            bos.write(buf, 0, len);
        }
        return bos.toString(StandardCharsets.UTF_8);
    }

    private static String extractQueryParam(String query, String name) {
        if (query == null) return null;
        for (String pair : query.split("&")) {
            String[] parts = pair.split("=");
            if (parts.length == 2 && parts[0].equals(name)) {
                return URLDecoder.decode(parts[1], StandardCharsets.UTF_8);
            }
        }
        return null;
    }

    private static Map<String, String> parseJsonMap(String json) {
        Map<String, String> map = new HashMap<>();
        json = json.trim();
        if (json.startsWith("{")) json = json.substring(1);
        if (json.endsWith("}")) json = json.substring(0, json.length() - 1);

        String[] pairs = json.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)");
        for (String pair : pairs) {
            String[] kv = pair.split(":(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)");
            if (kv.length == 2) {
                String key = kv[0].trim().replaceAll("^\"|\"$", "");
                String val = kv[1].trim().replaceAll("^\"|\"$", "");
                map.put(key, val);
            }
        }
        return map;
    }

    private static long parseStudentIdFromBody(String body) {
        try {
            int idx = body.indexOf("\"studentId\"");
            if (idx != -1) {
                int col = body.indexOf(":", idx);
                int end = body.indexOf(",", col);
                if (end == -1) end = body.indexOf("}", col);
                String sub = body.substring(col + 1, end).trim().replaceAll("[^0-9]", "");
                return Long.parseLong(sub);
            }
        } catch (Exception ignored) {}
        return 1L;
    }

    private static void parseAndApplyMarks(String body, StudentData s) {
        try {
            int startArr = body.indexOf("[");
            int endArr = body.lastIndexOf("]");
            if (startArr != -1 && endArr != -1) {
                String inner = body.substring(startArr + 1, endArr);
                String[] entries = inner.split("\\},\\s*\\{");
                for (String e : entries) {
                    e = e.replace("{", "").replace("}", "");
                    long subId = 0;
                    double mark = 0.0;
                    for (String part : e.split(",")) {
                        String[] kv = part.split(":");
                        if (kv.length == 2) {
                            String k = kv[0].trim().replace("\"", "");
                            String v = kv[1].trim().replace("\"", "");
                            if (k.equals("subjectId")) subId = Long.parseLong(v);
                            if (k.equals("marksObtained")) mark = Double.parseDouble(v);
                        }
                    }
                    if (subId > 0) {
                        s.marks.put(subId, mark);
                    }
                }
            }
        } catch (Exception ignored) {}
    }

    private static String toJsonArray(List<?> list) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < list.size(); i++) {
            Object obj = list.get(i);
            if (obj instanceof Map) {
                sb.append(toJsonObject((Map<?, ?>) obj));
            } else if (obj instanceof String) {
                sb.append("\"").append(escapeJson((String) obj)).append("\"");
            } else {
                sb.append(obj);
            }
            if (i < list.size() - 1) sb.append(",");
        }
        sb.append("]");
        return sb.toString();
    }

    private static String toJsonObject(Map<?, ?> map) {
        StringBuilder sb = new StringBuilder("{");
        int count = 0;
        for (Map.Entry<?, ?> entry : map.entrySet()) {
            if (count > 0) sb.append(",");
            sb.append("\"").append(entry.getKey()).append("\":");
            Object val = entry.getValue();
            if (val == null) {
                sb.append("null");
            } else if (val instanceof String) {
                sb.append("\"").append(escapeJson((String) val)).append("\"");
            } else if (val instanceof Number || val instanceof Boolean) {
                sb.append(val);
            } else if (val instanceof List) {
                sb.append(toJsonArray((List<?>) val));
            } else if (val instanceof Map) {
                sb.append(toJsonObject((Map<?, ?>) val));
            } else {
                sb.append("\"").append(escapeJson(val.toString())).append("\"");
            }
            count++;
        }
        sb.append("}");
        return sb.toString();
    }

    private static String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\b", "\\b")
                .replace("\f", "\\f")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }
}
