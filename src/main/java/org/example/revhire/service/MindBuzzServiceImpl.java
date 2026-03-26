package org.example.revhire.service;
import jakarta.annotation.PostConstruct;
import jakarta.transaction.Transactional;
import org.example.revhire.dto.mindbuzz.*;
import org.example.revhire.model.User;
import org.example.revhire.model.mindbuzz.*;
import org.example.revhire.repository.UserRepository;
import org.example.revhire.repository.mindbuzz.*;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
@Service
public class MindBuzzServiceImpl implements MindBuzzService {
    private static final double PASS_PERCENT_THRESHOLD = 70.0;
    private static final int QUIZ_QUESTION_COUNT = 15;
    private static final int EXAM_QUESTION_COUNT = 20;
    private static final int THEORY_QUESTION_COUNT = 5;
    private static final int PSEUDO_CODE_COUNT = 15;
    private static final int LEVEL_UNLOCK_SCORE_THRESHOLD = 500;
    private final TechnologyRepository technologyRepository;
    private final QuizQuestionRepository quizQuestionRepository;
    private final QuizAttemptRepository quizAttemptRepository;
    private final CodingProblemRepository codingProblemRepository;
    private final CodingSubmissionRepository codingSubmissionRepository;
    private final ExamAttemptRepository examAttemptRepository;
    private final UserRankingRepository userRankingRepository;
    private final TechnologyScoreRepository technologyScoreRepository;
    private final UserRepository userRepository;
    private final UserLevelProgressRepository userLevelProgressRepository;
    public MindBuzzServiceImpl(TechnologyRepository technologyRepository,
            QuizQuestionRepository quizQuestionRepository,
            QuizAttemptRepository quizAttemptRepository,
            CodingProblemRepository codingProblemRepository,
            CodingSubmissionRepository codingSubmissionRepository,
            ExamAttemptRepository examAttemptRepository,
            UserRankingRepository userRankingRepository,
            TechnologyScoreRepository technologyScoreRepository,
            UserRepository userRepository,
            UserLevelProgressRepository userLevelProgressRepository) {
        this.technologyRepository = technologyRepository;
        this.quizQuestionRepository = quizQuestionRepository;
        this.quizAttemptRepository = quizAttemptRepository;
        this.codingProblemRepository = codingProblemRepository;
        this.codingSubmissionRepository = codingSubmissionRepository;
        this.examAttemptRepository = examAttemptRepository;
        this.userRankingRepository = userRankingRepository;
        this.technologyScoreRepository = technologyScoreRepository;
        this.userRepository = userRepository;
        this.userLevelProgressRepository = userLevelProgressRepository;
    }
    @PostConstruct
    public void init() {
        initializeTechnologies();
    }
    @Override
    public void initializeTechnologies() {
        String[] techs = { "Java", "SQL", "HTML", "CSS", "JavaScript", "Aptitude", "Verbal", "Reasoning" };
        for (String name : techs) {
            if (technologyRepository.findByName(name).isEmpty()) {
                Technology t = new Technology();
                t.setName(name);
                t.setDescription(name + " assessment and skills tracking.");
                technologyRepository.save(t);
            }
        }
        initializeSampleQuestions();
    }
    private void initializeSampleQuestions() {
        seedTechnologyQuestions("Java", javaSeeds());
        seedTechnologyQuestions("SQL", sqlSeeds());
        seedTechnologyQuestions("HTML", htmlSeeds());
        seedTechnologyQuestions("CSS", cssSeeds());
        seedTechnologyQuestions("JavaScript", javaScriptSeeds());
        seedTechnologyQuestions("Aptitude", aptitudeSeeds());
        seedTechnologyQuestions("Verbal", verbalSeeds());
        seedTechnologyQuestions("Reasoning", reasoningSeeds());
        initializeCodingProblems();
    }
    private void initializeCodingProblems() {
        seedTechnologyCoding("Java", javaCodingSeeds());
        seedTechnologyCoding("SQL", sqlCodingSeeds());
        seedTechnologyCoding("HTML", htmlCodingSeeds());
        seedTechnologyCoding("CSS", cssCodingSeeds());
        seedTechnologyCoding("JavaScript", jsCodingSeeds());
    }
    private void seedTechnologyQuestions(String techName, List<SeedQuestion> seeds) {
        technologyRepository.findByName(techName).ifPresent(tech -> {
            List<QuizQuestion> existing = quizQuestionRepository.findByTechnology(tech);
            Set<String> existingTexts = existing.stream()
                    .map(QuizQuestion::getQuestionText)
                    .collect(Collectors.toSet());
            Map<Integer, Long> countByLevel = existing.stream()
                    .collect(Collectors.groupingBy(QuizQuestion::getLevel, Collectors.counting()));
            int level1Count = countByLevel.getOrDefault(1, 0L).intValue();
            int level2Count = countByLevel.getOrDefault(2, 0L).intValue();
            int level3Count = countByLevel.getOrDefault(3, 0L).intValue();
            for (SeedQuestion seed : seeds) {
                if (seed.level == 1 && level1Count >= 40)
                    continue;
                if (seed.level == 2 && level2Count >= 40)
                    continue;
                if (seed.level == 3 && level3Count >= 40)
                    continue;
                if (existingTexts.contains(seed.text))
                    continue;
                saveQuizQuestion(tech, seed.text, seed.a, seed.b, seed.c, seed.d, seed.correct, seed.difficulty,
                        seed.level, seed.type);
                existingTexts.add(seed.text);
                if (seed.level == 1)
                    level1Count++;
                else if (seed.level == 2)
                    level2Count++;
                else if (seed.level == 3)
                    level3Count++;
            }
        });
    }
    private List<SeedQuestion> javaSeeds() {
        return List.of(
                new SeedQuestion("What is the size of int in Java?", "4 bytes", "2 bytes", "8 bytes", "1 byte", "A",
                        "Beginner", 1, "THEORY"),
                new SeedQuestion("Which keyword is used to create an object?", "new", "create", "make", "instance", "A",
                        "Beginner", 1, "THEORY"),
                new SeedQuestion("What is the default value of double?", "0.0d", "0.0", "0", "null", "A", "Beginner", 1, "THEORY"),
                new SeedQuestion("Which package contains the String class?", "java.lang", "java.util", "java.io",
                        "java.net", "A", "Beginner", 1, "THEORY"),
                new SeedQuestion("Which keyword is used to inherit a class?", "extends", "implements", "inherits",
                        "super", "A", "Beginner", 1, "THEORY"),
                new SeedQuestion("Which access modifier makes a member visible only within its class?", "private",
                        "protected", "public", "default", "A", "Beginner", 1, "THEORY"),
                new SeedQuestion("Which symbol ends a statement in Java?", ";", ":", ".", "#", "A", "Beginner", 1, "THEORY"),
                new SeedQuestion("Which keyword creates an object?", "new", "create", "make", "alloc", "A", "Beginner",
                        1, "THEORY"),
                new SeedQuestion("What is the correct file extension for Java source files?", ".java", ".class", ".jar",
                        ".jav", "A", "Beginner", 1, "THEORY"),
                new SeedQuestion("Which interface provides natural ordering for objects?", "Comparable", "Serializable",
                        "Cloneable", "Iterable", "A", "Intermediate", 2, "THEORY"),
                new SeedQuestion("Which collection does not allow duplicate elements?", "Set", "List", "Queue", "Map",
                        "A", "Intermediate", 2, "THEORY"),
                new SeedQuestion("What is the size of int in Java?", "32-bit", "16-bit", "64-bit", "Platform dependent",
                        "A", "Intermediate", 2, "THEORY"),
                new SeedQuestion("Which statement handles exceptions?", "try-catch", "throw", "throws", "assert", "A",
                        "Intermediate", 2, "THEORY"),
                new SeedQuestion("Which keyword prevents a class from being inherited?", "final", "const", "static",
                        "stop", "A", "Intermediate", 2, "THEORY"),
                new SeedQuestion("Which stream operation transforms elements?", "map", "filter", "reduce", "collect",
                        "A", "Intermediate", 2, "THEORY"),
                new SeedQuestion("Which class represents an immutable sequence of characters?", "String",
                        "StringBuilder", "StringBuffer", "CharArray", "A", "Intermediate", 2, "THEORY"),
                new SeedQuestion("Which annotation marks a method as overriding a superclass method?", "@Override",
                        "@Overload", "@Inherited", "@OverrideMethod", "A", "Intermediate", 2, "THEORY"),
                new SeedQuestion("Which method compares string content?", "equals()", "==", "compare()", "match()",
                        "A", "Intermediate", 2, "THEORY"),
                new SeedQuestion("What is the default value of an instance int field?", "0", "null", "undefined", "1",
                        "A", "Intermediate", 2, "THEORY"),
                new SeedQuestion("Which feature allows a method to accept a variable number of arguments?", "varargs",
                        "overloading", "inheritance", "boxing", "A", "Advanced", 3, "THEORY"),
                new SeedQuestion("Which keyword is used to prevent method overriding?", "final", "static", "private",
                        "sealed", "A", "Advanced", 3, "THEORY"),
                new SeedQuestion("Which collection is thread-safe by default?", "Vector", "ArrayList", "HashSet",
                        "LinkedList", "A", "Advanced", 3, "THEORY"),
                new SeedQuestion("Which method in Object is used for thread synchronization?", "wait()", "sleep()",
                        "stop()", "pause()", "A", "Advanced", 3, "THEORY"),
                new SeedQuestion("Which interface represents a functional interface?", "Runnable", "Serializable",
                        "Cloneable", "Comparable", "A", "Advanced", 3, "THEORY"),
                new SeedQuestion("Which stream terminal operation reduces to a single value?", "reduce", "map", "filter",
                        "peek", "A", "Advanced", 3, "THEORY"),
                new SeedQuestion("Which type erasure affects generic information at runtime?", "Type erasure",
                        "Type inference", "Type casting", "Type checking", "A", "Advanced", 3, "THEORY"),
                new SeedQuestion("Which GC is designed for low pause times in modern JVMs?", "G1", "Serial", "Parallel",
                        "CMS", "A", "Advanced", 3, "THEORY"),
                new SeedQuestion("Which keyword is used to declare a sealed class in Java 17?", "sealed", "final",
                        "abstract", "secure", "A", "Advanced", 3, "THEORY"),
                new SeedQuestion("Which exception is unchecked?", "NullPointerException", "IOException",
                        "SQLException", "FileNotFoundException", "A", "Advanced", 3, "THEORY"),
                new SeedQuestion("Output: int x = 5; System.out.println(x++);", "5", "6", "Error", "4", "A", "Beginner", 1, "PSEUDO_CODE"),
                new SeedQuestion("Output: System.out.println(10 / 4);", "2", "2.5", "2.0", "Error", "A", "Beginner", 1, "PSEUDO_CODE"),
                new SeedQuestion("Result: boolean b = (5 > 3) && (2 < 1);", "false", "true", "Error", "null", "A", "Beginner", 1, "PSEUDO_CODE"),
                new SeedQuestion("Output: String s = null; System.out.println(s + \"hi\");", "nullhi", "hi", "Error", "null hi", "A", "Beginner", 1, "PSEUDO_CODE"),
                new SeedQuestion("Result: int a = 10, b = 20; a = b; System.out.println(a);", "20", "10", "Error", "30", "A", "Beginner", 1, "PSEUDO_CODE"),
                new SeedQuestion("Output: for(int i=0; i<3; i++) { if(i==1) continue; System.out.print(i); }", "02", "012", "12", "023", "A", "Intermediate", 2, "PSEUDO_CODE"),
                new SeedQuestion("Result: String s1 = \"abc\", s2 = \"abc\"; System.out.println(s1 == s2);", "true", "false", "Error", "null", "A", "Intermediate", 2, "PSEUDO_CODE"),
                new SeedQuestion("Output: int[] arr = {1, 2, 3}; System.out.println(arr.length);", "3", "2", "4", "Error", "A", "Intermediate", 2, "PSEUDO_CODE"),
                new SeedQuestion("Output: try { throw new Exception(); } catch(Exception e) { System.out.println(\"caught\"); }", "caught", "Error", "None", "null", "A", "Intermediate", 2, "PSEUDO_CODE"),
                new SeedQuestion("Result: int x = 5; x += 3 * 2;", "11", "16", "10", "Error", "A", "Intermediate", 2, "PSEUDO_CODE"),
                new SeedQuestion("Output: static int x = 0; void m() { x++; }", "1", "0", "2", "Error", "A", "Advanced", 3, "PSEUDO_CODE"),
                new SeedQuestion("Result: List<Integer> list = List.of(1); list.add(2);", "Exception (Immutable)", " [1, 2]", "Error", "null", "A", "Advanced", 3, "PSEUDO_CODE"),
                new SeedQuestion("Output: Stream.of(1, 2, 3).filter(x -> x > 1).count();", "2", "3", "1", "Error", "A", "Advanced", 3, "PSEUDO_CODE"),
                new SeedQuestion("Result: \"Java\".substring(1, 3);", "av", "Ja", "Jav", "ava", "A", "Advanced", 3, "PSEUDO_CODE"),
                new SeedQuestion("Output: Object obj = \"hi\"; System.out.println(obj instanceof String);", "true", "false", "Error", "null", "A", "Advanced", 3, "PSEUDO_CODE"));
    }
    private List<SeedQuestion> sqlSeeds() {
        return List.of(
                new SeedQuestion("Which SQL keyword is used to read data from a table?", "SELECT", "GET", "READ",
                        "FETCH", "A", "Beginner", 1, "THEORY"),
                new SeedQuestion("Which SQL keyword is used to add a new row?", "INSERT", "ADD", "PUT", "CREATE", "A",
                        "Beginner", 1, "THEORY"),
                new SeedQuestion("Which SQL keyword is used to modify existing rows?", "UPDATE", "SET", "CHANGE",
                        "ALTER", "A", "Beginner", 1, "THEORY"),
                new SeedQuestion("Which SQL keyword removes rows?", "DELETE", "REMOVE", "DROP", "ERASE", "A", "Beginner",
                        1, "THEORY"),
                new SeedQuestion("Which clause filters rows?", "WHERE", "FILTER", "WHEN", "IF", "A", "Beginner", 1, "THEORY"),
                new SeedQuestion("Which clause sorts results?", "ORDER BY", "SORT BY", "GROUP BY", "ARRANGE", "A",
                        "Beginner", 1, "THEORY"),
                new SeedQuestion("Which function counts rows?", "COUNT", "SUM", "TOTAL", "NUM", "A", "Beginner", 1, "THEORY"),
                new SeedQuestion("A primary key does what?", "Uniquely identifies a row", "Allows null values",
                        "Allows duplicates", "Sorts the table", "A", "Beginner", 1, "THEORY"),
                new SeedQuestion("LIKE is used for what?", "Pattern matching", "Joining tables", "Sorting", "Aggregation",
                        "A", "Beginner", 1, "THEORY"),
                new SeedQuestion("AND is used to do what?", "Combine conditions", "Negate conditions", "Aggregate",
                        "Select columns", "A", "Beginner", 1, "THEORY"),
                new SeedQuestion("Which join returns all rows from both tables where possible?", "FULL OUTER JOIN",
                        "INNER JOIN", "LEFT JOIN", "CROSS JOIN", "A", "Intermediate", 2, "THEORY"),
                new SeedQuestion("Which clause groups rows for aggregation?", "GROUP BY", "ORDER BY", "HAVING", "LIMIT",
                        "A", "Intermediate", 2, "THEORY"),
                new SeedQuestion("Which clause filters groups?", "HAVING", "WHERE", "GROUP BY", "SELECT", "A",
                        "Intermediate", 2, "THEORY"),
                new SeedQuestion("What does COUNT(*) return?", "Number of rows", "Sum of a column", "Maximum value",
                        "Minimum value", "A", "Intermediate", 2, "THEORY"),
                new SeedQuestion("Which constraint ensures values are unique?", "UNIQUE", "NOT NULL", "CHECK", "DEFAULT",
                        "A", "Intermediate", 2, "THEORY"),
                new SeedQuestion("Normalization reduces what?", "Data redundancy", "Query speed", "Index size",
                        "Permissions", "A", "Intermediate", 2, "THEORY"),
                new SeedQuestion("Which statement creates an index?", "CREATE INDEX", "ADD INDEX", "MAKE INDEX",
                        "INDEX CREATE", "A", "Intermediate", 2, "THEORY"),
                new SeedQuestion("Which command saves changes in a transaction?", "COMMIT", "SAVE", "END", "FINISH", "A",
                        "Intermediate", 2, "THEORY"),
                new SeedQuestion("Which isolation level allows nonrepeatable reads but not dirty reads?",
                        "READ COMMITTED", "READ UNCOMMITTED", "REPEATABLE READ", "SERIALIZABLE", "A", "Intermediate", 2, "THEORY"),
                new SeedQuestion("Which set operator removes duplicates?", "UNION", "UNION ALL", "INTERSECT", "EXCEPT",
                        "A", "Intermediate", 2, "THEORY"),
                new SeedQuestion("Which index type is commonly used for full-text search?", "FULLTEXT", "BTREE",
                        "HASH", "CLUSTERED", "A", "Advanced", 3, "THEORY"),
                new SeedQuestion("What does ACID stand for?", "Atomicity, Consistency, Isolation, Durability",
                        "Availability, Consistency, Integrity, Durability", "Accuracy, Consistency, Isolation, Data",
                        "Atomicity, Concurrency, Isolation, Dependency", "A", "Advanced", 3, "THEORY"),
                new SeedQuestion("Which command grants privileges to a user?", "GRANT", "ALLOW", "PERMIT", "GIVE", "A",
                        "Advanced", 3, "THEORY"),
                new SeedQuestion("Which join is optimized for matching rows with null-safe comparison?",
                        "LEFT JOIN with IS NULL", "INNER JOIN", "CROSS JOIN", "SELF JOIN", "A", "Advanced", 3, "THEORY"),
                new SeedQuestion("Which clause limits result count?", "LIMIT", "TOP", "FETCH", "COUNT", "A", "Advanced",
                        3, "THEORY"),
                new SeedQuestion("What does a clustered index define?", "Physical row order", "Hash buckets",
                        "Foreign key relationship", "View definition", "A", "Advanced", 3, "THEORY"),
                new SeedQuestion("Which is a window function?", "ROW_NUMBER()", "COUNT()", "AVG()", "SUM()", "A",
                        "Advanced", 3, "THEORY"),
                new SeedQuestion("Which normal form removes transitive dependencies?", "3NF", "1NF", "2NF", "BCNF", "A",
                        "Advanced", 3, "THEORY"),
                new SeedQuestion("Which SQL command creates a view?", "CREATE VIEW", "MAKE VIEW", "NEW VIEW",
                        "VIEW CREATE", "A", "Advanced", 3, "THEORY"),
                new SeedQuestion("Which keyword is used to start a transaction explicitly?", "START TRANSACTION",
                        "BEGIN", "OPEN", "TRANSACTION", "A", "Advanced", 3, "THEORY"),
                new SeedQuestion("Which constraint prevents NULL values?", "NOT NULL", "UNIQUE", "CHECK", "DEFAULT",
                        "A", "Beginner", 1, "THEORY"),
                new SeedQuestion("Which command changes table structure?", "ALTER TABLE", "UPDATE TABLE",
                        "CHANGE TABLE", "MODIFY TABLE", "A", "Intermediate", 2, "THEORY"),
                new SeedQuestion("Which function returns smallest value?", "MIN", "SMALL", "LEAST", "LOW", "A",
                        "Beginner", 1, "THEORY"),
                new SeedQuestion("Which command returns only unique values?", "DISTINCT", "UNIQUE", "DIFFERENT",
                        "SINGLE", "A", "Beginner", 1, "THEORY"),
                new SeedQuestion("Which clause filters groups?", "HAVING", "WHERE", "GROUP BY", "IF", "A",
                        "Advanced", 3, "THEORY"),
                new SeedQuestion("Result: SELECT 5 % 2;", "1", "2", "0", "2.5", "A", "Beginner", 1, "PSEUDO_CODE"),
                new SeedQuestion("Effect: DELETE FROM table; (no WHERE)", "Deletes all rows", "Deletes first row",
                        "Error", "Nothing", "A", "Beginner", 1, "PSEUDO_CODE"),
                new SeedQuestion("Result: SELECT 'A' || 'B';", "AB", "A B", "Error", "None", "A", "Beginner", 1, "PSEUDO_CODE"),
                new SeedQuestion("Result: SELECT LEN('SQL'); (Generic)", "3", "2", "4", "Error", "A", "Beginner", 1, "PSEUDO_CODE"),
                new SeedQuestion("Effect: TRUNCATE TABLE users;", "Removes all rows (fast)", "Removes table structure",
                        "Deletes some rows", "Resets ID only", "A", "Intermediate", 2, "PSEUDO_CODE"),
                new SeedQuestion("Result: SELECT COUNT(id) FROM t; (1 row is null)", "Total rows - 1", "Total rows",
                        "Error", "0", "A", "Intermediate", 2, "PSEUDO_CODE"),
                new SeedQuestion("Result: SELECT COALESCE(NULL, 1, 2);", "1", "2", "NULL", "Error", "A",
                        "Intermediate", 2, "PSEUDO_CODE"),
                new SeedQuestion("Result of 1/2 in many SQL DBs (integer div):", "0", "0.5", "1", "Error", "A",
                        "Intermediate", 2, "PSEUDO_CODE"),
                new SeedQuestion("Result: SELECT UPPER('sql');", "SQL", "sql", "Sql", "Error", "A", "Intermediate", 2, "PSEUDO_CODE"),
                new SeedQuestion("Effect: DROP TABLE users;", "Removes structure and data", "Removes data only",
                        "Removes structure only", "Error", "A", "Intermediate", 2, "PSEUDO_CODE"),
                new SeedQuestion("Result: SELECT SUBSTR('Java', 1, 2); (1-indexed)", "Ja", "av", "Jav", "Error", "A",
                        "Advanced", 3, "PSEUDO_CODE"),
                new SeedQuestion("Result: SELECT 10 BETWEEN 1 AND 20;", "True/1", "False/0", "Error", "None", "A",
                        "Advanced", 3, "PSEUDO_CODE"),
                new SeedQuestion("Result: SELECT ROUND(15.6);", "16", "15", "15.0", "Error", "A", "Advanced", 3, "PSEUDO_CODE"),
                new SeedQuestion("Result: SELECT ABS(-10);", "10", "-10", "0", "Error", "A", "Advanced", 3, "PSEUDO_CODE"),
                new SeedQuestion("Result: SELECT POWER(2, 3);", "8", "6", "9", "Error", "A", "Advanced", 3, "PSEUDO_CODE"),
                new SeedQuestion("Result: SELECT 10 / 3;", "3", "3.33", "Error", "10", "A", "Beginner", 1, "PSEUDO_CODE"),
                new SeedQuestion("Result: SELECT 'A' < 'B';", "True/1", "False/0", "Error", "null", "A", "Beginner", 1, "PSEUDO_CODE"),
                new SeedQuestion("Result: SELECT REPLACE('ABC', 'B', 'X');", "AXC", "ABC", "AC", "Error", "A", "Beginner", 1, "PSEUDO_CODE"),
                new SeedQuestion("Effect: INSERT INTO t (a) VALUES (1), (2);", "Adds 2 rows", "Adds 1 row", "Error", "None", "A", "Beginner", 1, "PSEUDO_CODE"),
                new SeedQuestion("Result: SELECT LENGTH('');", "0", "null", "1", "Error", "A", "Beginner", 1, "PSEUDO_CODE"),
                new SeedQuestion("Result: SELECT FLOOR(1.9);", "1", "2", "1.0", "Error", "A", "Intermediate", 2, "PSEUDO_CODE"),
                new SeedQuestion("Result: SELECT CEIL(1.1);", "2", "1", "1.0", "Error", "A", "Intermediate", 2, "PSEUDO_CODE"),
                new SeedQuestion("Result: SELECT ABS(-5);", "5", "-5", "0", "Error", "A", "Intermediate", 2, "PSEUDO_CODE"),
                new SeedQuestion("Result: SELECT 'Hi' || NULL;", "NULL or 'Hi'", "Hi", "Error", "None", "A", "Intermediate", 2, "PSEUDO_CODE"),
                new SeedQuestion("Result: SELECT MOD(10, 3);", "1", "3", "3.33", "0", "A", "Intermediate", 2, "PSEUDO_CODE"),
                new SeedQuestion("Result: SELECT EXTRACT(YEAR FROM '2023-01-01');", "2023", "1", "01", "Error", "A", "Advanced", 3, "PSEUDO_CODE"),
                new SeedQuestion("Result: SELECT LEAST(1, 5, 2);", "1", "5", "2", "Error", "A", "Advanced", 3, "PSEUDO_CODE"),
                new SeedQuestion("Result: SELECT GREATEST(1, 5, 2);", "5", "1", "2", "Error", "A", "Advanced", 3, "PSEUDO_CODE"),
                new SeedQuestion("Result: SELECT ROUND(1.234, 2);", "1.23", "1.2", "1.24", "Error", "A", "Advanced", 3, "PSEUDO_CODE"),
                new SeedQuestion("Result: SELECT COALESCE(NULL, NULL, 'A');", "A", "NULL", "Error", "None", "A", "Advanced", 3, "PSEUDO_CODE"));
    }
    private List<SeedQuestion> htmlSeeds() {
        return List.of(
                new SeedQuestion("Which tag defines the largest heading?", "<h1>", "<head>", "<title>", "<header>", "A",
                        "Beginner", 1, "THEORY"),
                new SeedQuestion("Which tag defines a paragraph?", "<p>", "<para>", "<text>", "<paragraph>", "A",
                        "Beginner", 1, "THEORY"),
                new SeedQuestion("Which tag creates a hyperlink?", "<a>", "<link>", "<href>", "<url>", "A", "Beginner",
                        1, "THEORY"),
                new SeedQuestion("Which tag is used to display an image?", "<img>", "<image>", "<pic>", "<src>", "A",
                        "Beginner", 1, "THEORY"),
                new SeedQuestion("Which tag inserts a line break?", "<br>", "<lb>", "<break>", "<line>", "A",
                        "Beginner", 1, "THEORY"),
                new SeedQuestion("Which tag creates an ordered list?", "<ol>", "<ul>", "<li>", "<list>", "A",
                        "Beginner", 1, "THEORY"),
                new SeedQuestion("Which tag defines a list item?", "<li>", "<ul>", "<ol>", "<item>", "A", "Beginner", 1, "THEORY"),
                new SeedQuestion("Which tag defines a form?", "<form>", "<input>", "<field>", "<submit>", "A",
                        "Beginner", 1, "THEORY"),
                new SeedQuestion("Which tag defines a table row?", "<tr>", "<td>", "<th>", "<row>", "A", "Beginner", 1, "THEORY"),
                new SeedQuestion("Which attribute sets the link target?", "target", "href", "src", "rel", "A",
                        "Beginner", 1, "THEORY"),
                new SeedQuestion("Which input type masks text?", "password", "text", "hidden", "email", "A",
                        "Intermediate", 2, "THEORY"),
                new SeedQuestion("Which tag defines navigation content?", "<nav>", "<menu>", "<section>", "<aside>", "A",
                        "Intermediate", 2, "THEORY"),
                new SeedQuestion("Which attribute provides alternate text for images?", "alt", "title", "aria", "desc",
                        "A", "Intermediate", 2, "THEORY"),
                new SeedQuestion("Which element embeds video?", "<video>", "<media>", "<movie>", "<player>", "A",
                        "Intermediate", 2, "THEORY"),
                new SeedQuestion("Which declaration defines the document type?", "<!DOCTYPE html>", "<doctype>",
                        "<html5>", "<doc>", "A", "Intermediate", 2, "THEORY"),
                new SeedQuestion("Which tag groups form controls with a caption?", "<fieldset>", "<group>", "<legend>",
                        "<section>", "A", "Intermediate", 2, "THEORY"),
                new SeedQuestion("Which attribute makes an input required?", "required", "mandatory", "validate",
                        "needed", "A", "Intermediate", 2, "THEORY"),
                new SeedQuestion("Which element defines metadata about the document?", "<meta>", "<head>", "<header>",
                        "<info>", "A", "Intermediate", 2, "THEORY"),
                new SeedQuestion("Which attribute opens a link in a new tab?", "target=\"_blank\"", "new", "blank",
                        "rel", "A", "Intermediate", 2, "THEORY"),
                new SeedQuestion("Which tag is used for a definition list?", "<dl>", "<def>", "<list>", "<dd>", "A",
                        "Intermediate", 2, "THEORY"),
                new SeedQuestion("Which attribute associates a label with an input?", "for", "id", "name", "aria", "A",
                        "Advanced", 3, "THEORY"),
                new SeedQuestion("Which element is used for responsive images?", "<picture>", "<imgset>", "<srcset>",
                        "<media>", "A", "Advanced", 3, "THEORY"),
                new SeedQuestion("Which attribute enables lazy loading of images?", "loading=\"lazy\"", "lazy",
                        "defer", "async", "A", "Advanced", 3, "THEORY"),
                new SeedQuestion("Which element defines a time or date value?", "<time>", "<date>", "<timestamp>",
                        "<meta>", "A", "Advanced", 3, "THEORY"),
                new SeedQuestion("Which attribute provides a hint for input autocomplete?", "autocomplete", "autofill",
                        "suggest", "complete", "A", "Advanced", 3, "THEORY"),
                new SeedQuestion("Which element is used for in-page disclosure widgets?", "<details>", "<summary>",
                        "<toggle>", "<disclosure>", "A", "Advanced", 3, "THEORY"),
                new SeedQuestion("Which attribute ensures an input is read-only?", "readonly", "disabled", "locked",
                        "static", "A", "Advanced", 3, "THEORY"),
                new SeedQuestion("Which element defines a figure caption?", "<figcaption>", "<caption>", "<legend>",
                        "<label>", "A", "Advanced", 3, "THEORY"),
                new SeedQuestion("Which attribute specifies media for a stylesheet link?", "media", "type", "rel",
                        "scope", "A", "Advanced", 3, "THEORY"),
                new SeedQuestion("Which element is used to mark up a standalone piece of content?", "<article>",
                        "<section>", "<aside>", "<div>", "A", "Advanced", 3, "THEORY"),
                new SeedQuestion("Which attribute provides unique ID?", "id", "class", "name", "tag", "A", "Beginner", 1, "THEORY"),
                new SeedQuestion("Which tag defines external content container?", "embed", "external", "link", "object",
                        "A", "Intermediate", 2, "THEORY"),
                new SeedQuestion("Which HTML5 element is used for footer?", "footer", "bottom", "end", "section", "A",
                        "Beginner", 1, "THEORY"),
                new SeedQuestion("Which attribute makes input mandatory?", "required", "needed", "validate", "must",
                        "A", "Beginner", 1, "THEORY"),
                new SeedQuestion("Which tag is for multi-line input?", "textarea", "input", "text", "box", "A",
                        "Advanced", 3, "THEORY"),
                new SeedQuestion("Code for checkbox?", "<input type='checkbox'>", "<checkbox>", "<input checkbox>",
                        "None", "A", "Beginner", 1, "PSEUDO_CODE"),
                new SeedQuestion("Default button type in a form?", "submit", "button", "reset", "cancel", "A",
                        "Beginner", 1, "PSEUDO_CODE"),
                new SeedQuestion("Result of <b><i>Text</i></b>?", "Bold and Italic", "Bold only", "Italic only", "Error",
                        "A", "Beginner", 1, "PSEUDO_CODE"),
                new SeedQuestion("Correct link syntax?", "<a href='url'>Text</a>", "<a link='url'>Text</a>", "<a>url</a>",
                        "None", "A", "Beginner", 1, "PSEUDO_CODE"),
                new SeedQuestion("HTML for a comment?", "<!-- content -->", "/* content */", "# content", "// content",
                        "A", "Intermediate", 2, "PSEUDO_CODE"),
                new SeedQuestion("Attribute to group radio buttons?", "name", "id", "value", "type", "A",
                        "Intermediate", 2, "PSEUDO_CODE"),
                new SeedQuestion("Unordered list tag?", "<ul>", "<ol>", "<li>", "<list>", "A", "Intermediate", 2, "PSEUDO_CODE"),
                new SeedQuestion("Tag for dropdown list?", "<select>", "<dropdown>", "<list>", "<option>", "A",
                        "Intermediate", 2, "PSEUDO_CODE"),
                new SeedQuestion("Tag for dropdown items?", "<option>", "<item>", "<select-item>", "None", "A",
                        "Intermediate", 2, "PSEUDO_CODE"),
                new SeedQuestion("Which tag groups header content?", "<header>", "<head>", "<top>", "<nav>", "A",
                        "Intermediate", 2, "PSEUDO_CODE"),
                new SeedQuestion("Attribute for favicon link?", "rel='icon'", "rel='favicon'", "href='favicon'",
                        "None", "A", "Advanced", 3, "PSEUDO_CODE"),
                new SeedQuestion("How to disable an input?", "disabled", "readonly", "hidden", "None", "A",
                        "Advanced", 3, "PSEUDO_CODE"),
                new SeedQuestion("Attribute for image path?", "src", "href", "link", "path", "A", "Advanced", 3, "PSEUDO_CODE"),
                new SeedQuestion("Attribute for video autoplay?", "autoplay", "play", "auto", "None", "A", "Advanced",
                        3, "PSEUDO_CODE"),
                new SeedQuestion("Tag for independent content?", "<article>", "<section>", "<div>", "<span>", "A",
                        "Advanced", 3, "PSEUDO_CODE"),
                new SeedQuestion("Result: <a href='#'>Top</a>?", "Internal page link", "External link", "Error", "None", "A", "Beginner", 1, "PSEUDO_CODE"),
                new SeedQuestion("Syntax: <img src='img.jpg' alt='logo'>?", "Correct", "Missing closing tag", "Missing title", "Error", "A", "Beginner", 1, "PSEUDO_CODE"),
                new SeedQuestion("Code for a submit button?", "<input type='submit'>", "<button submit>", "<submit>", "None", "A", "Beginner", 1, "PSEUDO_CODE"),
                new SeedQuestion("Tag for a footer?", "<footer>", "<bottom>", "<end>", "<section>", "A", "Beginner", 1, "PSEUDO_CODE"),
                new SeedQuestion("Default list type for <ul>?", "Bullet points", "Numbers", "Letters", "None", "A", "Beginner", 1, "PSEUDO_CODE"),
                new SeedQuestion("Effect: <input type='text' disabled>?", "Cannot type in it", "Hidden", "Read-only but clickable", "Error", "A", "Intermediate", 2, "PSEUDO_CODE"),
                new SeedQuestion("Result: <table><tr><td>1</td></tr></table>?", "1x1 table cell", "1 row only", "Error", "None", "A", "Intermediate", 2, "PSEUDO_CODE"),
                new SeedQuestion("Syntax for a radio group?", "Same name attribute", "Same id attribute", "Same value", "None", "A", "Intermediate", 2, "PSEUDO_CODE"),
                new SeedQuestion("Tag for a section header?", "<h2>", "<header>", "<h3>", "None", "A", "Intermediate", 2, "PSEUDO_CODE"),
                new SeedQuestion("Attribute to specify image width?", "width='100'", "style='100'", "size='100'", "None", "A", "Intermediate", 2, "PSEUDO_CODE"),
                new SeedQuestion("Tag for embedded video with controls?", "<video controls>", "<video>", "<media controls>", "None", "A", "Advanced", 3, "PSEUDO_CODE"),
                new SeedQuestion("Code for a dropdown with 2 items?", "<select><option/><option/></select>", "<dropdown>", "<list>", "None", "A", "Advanced", 3, "PSEUDO_CODE"),
                new SeedQuestion("Attribute to pre-check a checkbox?", "checked", "selected", "active", "None", "A", "Advanced", 3, "PSEUDO_CODE"),
                new SeedQuestion("Correct tag for main navigation?", "<nav>", "<menu>", "<header>", "None", "A", "Advanced", 3, "PSEUDO_CODE"),
                new SeedQuestion("Effect: <meta charset='UTF-8'>?", "Sets character encoding", "Sets language", "Error", "None", "A", "Advanced", 3, "PSEUDO_CODE"));
    }
    private List<SeedQuestion> cssSeeds() {
        return List.of(
                new SeedQuestion("Which property sets text color?", "color", "font-color", "text-color", "foreground",
                        "A", "Beginner", 1, "THEORY"),
                new SeedQuestion("Which property sets background color?", "background-color", "bgcolor", "background",
                        "image", "A", "Beginner", 1, "THEORY"),
                new SeedQuestion("Which selector targets an element by id?", "#id", ".id", "id*", "[id]", "A",
                        "Beginner", 1, "THEORY"),
                new SeedQuestion("Which selector targets a class?", ".class", "#class", "class*", "[class]", "A",
                        "Beginner", 1, "THEORY"),
                new SeedQuestion("Which property sets font size?", "font-size", "text-size", "size", "font", "A",
                        "Beginner", 1, "THEORY"),
                new SeedQuestion("Which property adds space inside an element?", "padding", "margin", "border", "gap",
                        "A", "Beginner", 1, "THEORY"),
                new SeedQuestion("Which property adds space outside an element?", "margin", "padding", "space",
                        "outline", "A", "Beginner", 1, "THEORY"),
                new SeedQuestion("Which property makes text bold?", "font-weight", "text-bold", "bold", "font-style",
                        "A", "Beginner", 1, "THEORY"),
                new SeedQuestion("Which unit is relative to the root font size?", "rem", "em", "px", "%", "A",
                        "Beginner", 1, "THEORY"),
                new SeedQuestion("Which property sets the border color?", "border-color", "border-style",
                        "border-width", "outline-color", "A", "Beginner", 1, "THEORY"),
                new SeedQuestion("Which display value uses flexbox?", "flex", "grid", "block", "inline", "A",
                        "Intermediate", 2, "THEORY"),
                new SeedQuestion("Which property aligns flex items along the main axis?", "justify-content",
                        "align-items", "align-content", "justify-items", "A", "Intermediate", 2, "THEORY"),
                new SeedQuestion("Which property aligns flex items along the cross axis?", "align-items",
                        "justify-content", "align-content", "justify-items", "A", "Intermediate", 2, "THEORY"),
                new SeedQuestion("Which pseudo-class selects the first child?", ":first-child", ":first",
                        ":child-first", ":first-of-type", "A", "Intermediate", 2, "THEORY"),
                new SeedQuestion("Which position value keeps an element stuck during scroll?", "position: sticky",
                        "position: fixed", "position: absolute", "float: left", "A", "Intermediate", 2, "THEORY"),
                new SeedQuestion("Which property creates rounded corners?", "border-radius", "rounding", "corner-radius",
                        "border-curve", "A", "Intermediate", 2, "THEORY"),
                new SeedQuestion("Which property controls stacking order?", "z-index", "stack-order", "layer", "index",
                        "A", "Intermediate", 2, "THEORY"),
                new SeedQuestion("Which media feature targets maximum width?", "max-width", "width", "max-device-width",
                        "min-width", "A", "Intermediate", 2, "THEORY"),
                new SeedQuestion("Which property creates a grid container?", "display: grid", "grid-template",
                        "display: grid-container", "grid", "A", "Intermediate", 2, "THEORY"),
                new SeedQuestion("Which box-sizing value includes border and padding in size?",
                        "box-sizing: border-box", "box-sizing: content-box", "border-box", "padding-box", "A",
                        "Intermediate", 2, "THEORY"),
                new SeedQuestion("Which property defines grid columns?", "grid-template-columns", "grid-columns",
                        "grid-auto-columns", "grid-column", "A", "Advanced", 3, "THEORY"),
                new SeedQuestion("Which function creates CSS variables?", "var()", "calc()", "env()", "attr()", "A",
                        "Advanced", 3, "THEORY"),
                new SeedQuestion("Which property controls animation timing?", "animation-timing-function",
                        "animation-time", "animation-speed", "animation-delay", "A", "Advanced", 3, "THEORY"),
                new SeedQuestion("Which property makes an element stick to viewport after scroll?", "position: sticky",
                        "position: fixed", "position: relative", "position: absolute", "A", "Advanced", 3, "THEORY"),
                new SeedQuestion("Which property blends two background layers?", "background-blend-mode",
                        "background-mode", "mix-blend-mode", "blend-background", "A", "Advanced", 3, "THEORY"),
                new SeedQuestion("Which pseudo-class targets focus within an element?", ":focus-within", ":focus",
                        ":active", ":focus-visible", "A", "Advanced", 3, "THEORY"),
                new SeedQuestion("Which property defines the gap between grid rows?", "row-gap", "grid-gap",
                        "column-gap", "gap-row", "A", "Advanced", 3, "THEORY"),
                new SeedQuestion("Which unit is based on viewport width?", "vw", "vh", "vmin", "vmax", "A",
                        "Advanced", 3, "THEORY"),
                new SeedQuestion("Which property applies a blur effect?", "filter: blur()", "blur", "backdrop-filter",
                        "opacity", "A", "Advanced", 3, "THEORY"),
                new SeedQuestion("Which property changes stacking context?", "z-index", "order", "stack",
                        "position-index", "A", "Advanced", 3, "THEORY"),
                new SeedQuestion("Which property changes font?", "font-family", "text-font", "font-style", "None",
                        "A", "Beginner", 1, "THEORY"),
                new SeedQuestion("Which property sets opacity?", "opacity", "transparent", "filter", "None", "A",
                        "Intermediate", 2, "THEORY"),
                new SeedQuestion("Which property sets left margin?", "margin-left", "padding-left", "left-margin",
                        "None", "A", "Beginner", 1, "THEORY"),
                new SeedQuestion("Which property sets text size?", "font-size", "text-size", "size", "None", "A",
                        "Beginner", 1, "THEORY"),
                new SeedQuestion("Which property adds space inside border?", "padding", "margin", "border", "None",
                        "A", "Beginner", 1, "THEORY"),
                new SeedQuestion("Result: margin: 10px 5px 20px 15px; (Left?)", "15px", "5px", "10px", "20px", "A",
                        "Beginner", 1, "PSEUDO_CODE"),
                new SeedQuestion("How to hide but keep space?", "visibility: hidden", "display: none", "opacity: 0",
                        "None", "A", "Beginner", 1, "PSEUDO_CODE"),
                new SeedQuestion("How to hide and remove space?", "display: none", "visibility: hidden", "opacity: 0",
                        "None", "A", "Beginner", 1, "PSEUDO_CODE"),
                new SeedQuestion("Result: font-weight: 700;", "Bold", "Normal", "Lighter", "None", "A", "Beginner", 1, "PSEUDO_CODE"),
                new SeedQuestion("Result: color: #FF0000;", "Red", "Blue", "Green", "None", "A", "Intermediate", 2, "PSEUDO_CODE"),
                new SeedQuestion("Selector for all <p> inside <div>?", "div p", "div + p", "div > p", "div.p", "A",
                        "Intermediate", 2, "PSEUDO_CODE"),
                new SeedQuestion("Result: width: calc(100% - 20px);", "100% minus 20px", "80%", "Error", "None", "A",
                        "Intermediate", 2, "PSEUDO_CODE"),
                new SeedQuestion("Which property for text shadow?", "text-shadow", "box-shadow", "shadow-text", "None",
                        "A", "Intermediate", 2, "PSEUDO_CODE"),
                new SeedQuestion("Result: cursor: pointer;", "Hand icon", "Arrow icon", "Cross icon", "None", "A",
                        "Intermediate", 2, "PSEUDO_CODE"),
                new SeedQuestion("How to select visited links?", "a:visited", "a:hover", "a:link", "a:active", "A",
                        "Intermediate", 2, "PSEUDO_CODE"),
                new SeedQuestion("Result: text-transform: uppercase;", "ALL CAPS", "all small", "Capitalize", "None",
                        "A", "Advanced", 3, "PSEUDO_CODE"),
                new SeedQuestion("Result: overflow: scroll;", "Adds scrollbars", "Hides content", "Shows content",
                        "None", "A", "Advanced", 3, "PSEUDO_CODE"),
                new SeedQuestion("How to select every second <li>?", "li:nth-child(2n)", "li:nth-child(2)", "li:even",
                        "None", "A", "Advanced", 3, "PSEUDO_CODE"),
                new SeedQuestion("Result: border: 1px solid black;", "1px black line", "Black dots", "Error", "None", "A",
                        "Advanced", 3, "PSEUDO_CODE"),
                new SeedQuestion("How to rotate element 90deg?", "transform: rotate(90deg)", "rotate: 90", "turn: 90",
                        "None", "A", "Advanced", 3, "PSEUDO_CODE"),
                new SeedQuestion("Result: margin: 10px 20px;", "Top/Bottom 10px, Left/Right 20px", "Top/Left 10px", "Error", "None", "A", "Beginner", 1, "PSEUDO_CODE"),
                new SeedQuestion("Result: color: rgba(255, 0, 0, 0.5);", "Semi-transparent Red", "Solid Red", "Pink", "Error", "A", "Beginner", 1, "PSEUDO_CODE"),
                new SeedQuestion("Selector for first paragraph?", "p:first-of-type", "p:first", "p.first", "None", "A", "Beginner", 1, "PSEUDO_CODE"),
                new SeedQuestion("How to make text uppercase?", "text-transform: uppercase", "font-style: upper", "text-case: upper", "None", "A", "Beginner", 1, "PSEUDO_CODE"),
                new SeedQuestion("Code for a dashed border?", "border-style: dashed", "border: dashed", "border-line: dash", "None", "A", "Beginner", 1, "PSEUDO_CODE"),
                new SeedQuestion("Result: display: inline-block;", "Inline but allows width/height", "Stretches to full width", "Hidden", "None", "A", "Intermediate", 2, "PSEUDO_CODE"),
                new SeedQuestion("How to center child in flex parent?", "justify-content: center; align-items: center;", "align: center", "margin: auto", "None", "A", "Intermediate", 2, "PSEUDO_CODE"),
                new SeedQuestion("Effect: position: absolute; top: 0;?", "Moves to top of closest positioned ancestor", "Moves to top of body", "Stays in place", "None", "A", "Intermediate", 2, "PSEUDO_CODE"),
                new SeedQuestion("Selector for even rows in table?", "tr:nth-child(even)", "tr:even", "tr.even", "None", "A", "Intermediate", 2, "PSEUDO_CODE"),
                new SeedQuestion("How to remove underline from links?", "text-decoration: none", "border: none", "font-style: normal", "None", "A", "Intermediate", 2, "PSEUDO_CODE"),
                new SeedQuestion("Result: grid-template-columns: repeat(3, 1fr);", "3 equal columns", "1 column repeated", "3 columns of 1px", "Error", "A", "Advanced", 3, "PSEUDO_CODE"),
                new SeedQuestion("How to apply transition to all properties?", "transition: all 0.3s", "animate: all", "transition-duration: 0.3", "None", "A", "Advanced", 3, "PSEUDO_CODE"),
                new SeedQuestion("How to add shadow to a box?", "box-shadow: 2px 2px 5px grey", "shadow: 2px", "text-shadow: 2px", "None", "A", "Advanced", 3, "PSEUDO_CODE"),
                new SeedQuestion("Which unit is 1% of viewport height?", "vh", "vw", "vmin", "rem", "A", "Advanced", 3, "PSEUDO_CODE"),
                new SeedQuestion("How to change mouse cursor to hand?", "cursor: pointer", "mouse: pointer", "cursor: hand", "None", "A", "Advanced", 3, "PSEUDO_CODE"));
    }
    private List<SeedQuestion> javaScriptSeeds() {
        return List.of(
                new SeedQuestion("Which keyword declares a mutable block-scoped variable?", "let", "var", "const",
                        "function", "A", "Beginner", 1, "THEORY"),
                new SeedQuestion("Which method outputs text to the console?", "console.log", "print", "log", "echo", "A",
                        "Beginner", 1, "THEORY"),
                new SeedQuestion("Which operator is strict equality?", "===", "==", "=", "!=", "A", "Beginner", 1, "THEORY"),
                new SeedQuestion("Which value represents an intentional empty value?", "null", "undefined", "empty",
                        "zero", "A", "Beginner", 1, "THEORY"),
                new SeedQuestion("Which function parses a JSON string?", "JSON.parse", "JSON.stringify", "parseJSON",
                        "toJSON", "A", "Beginner", 1, "THEORY"),
                new SeedQuestion("Which array method adds an item to the end?", "push", "append", "add", "insert", "A",
                        "Beginner", 1, "THEORY"),
                new SeedQuestion("Which keyword defines a function?", "function", "def", "func", "lambda", "A",
                        "Beginner", 1, "THEORY"),
                new SeedQuestion("Which statement loops while a condition is true?", "while", "for", "loop", "do", "A",
                        "Beginner", 1, "THEORY"),
                new SeedQuestion("Which symbol starts a single-line comment?", "//", "/*", "#", "--", "A", "Beginner", 1, "THEORY"),
                new SeedQuestion("Which object represents the browser window?", "window", "document", "navigator",
                        "screen", "A", "Beginner", 1, "THEORY"),
                new SeedQuestion("Which array method creates a new array by transforming items?", "map", "forEach",
                        "filter", "reduce", "A", "Intermediate", 2, "THEORY"),
                new SeedQuestion("Which keyword is used to create a class?", "class", "object", "prototype", "new", "A",
                        "Intermediate", 2, "THEORY"),
                new SeedQuestion("Which promise method runs after resolve or reject?", "finally", "then", "catch", "all",
                        "A", "Intermediate", 2, "THEORY"),
                new SeedQuestion("What is the output of typeof []?", "object", "array", "list", "collection", "A",
                        "Intermediate", 2, "THEORY"),
                new SeedQuestion("Which statement prevents fall-through in a switch?", "break", "stop", "return", "exit",
                        "A", "Intermediate", 2, "THEORY"),
                new SeedQuestion("Which expression deep copies simple JSON data?",
                        "JSON.parse(JSON.stringify(obj))", "Object.assign", "Array.slice", "structuredClone", "A",
                        "Intermediate", 2, "THEORY"),
                new SeedQuestion("Which operator spreads an array into elements?", "...", "??", "::", "=>", "A",
                        "Intermediate", 2, "THEORY"),
                new SeedQuestion("Which method selects the first matching DOM element?", "document.querySelector",
                        "getElementById", "querySelectorAll", "getElements", "A", "Intermediate", 2, "THEORY"),
                new SeedQuestion("Which event fires when the DOM is ready?", "DOMContentLoaded", "load", "ready",
                        "onload", "A", "Intermediate", 2, "THEORY"),
                new SeedQuestion("Which keyword enables an async function?", "async", "await", "promise", "defer", "A",
                        "Intermediate", 2, "THEORY"),
                new SeedQuestion("Which method creates a new array with elements that pass a test?", "filter",
                        "map", "reduce", "slice", "A", "Advanced", 3, "THEORY"),
                new SeedQuestion("Which operator null-coalesces values?", "??", "||", "&&", "?:", "A", "Advanced", 3, "THEORY"),
                new SeedQuestion("Which API schedules a callback before the next repaint?", "requestAnimationFrame",
                        "setTimeout", "setInterval", "queueMicrotask", "A", "Advanced", 3, "THEORY"),
                new SeedQuestion("Which method creates a promise that resolves when all input promises resolve?",
                        "Promise.all", "Promise.any", "Promise.race", "Promise.resolve", "A", "Advanced", 3, "THEORY"),
                new SeedQuestion("Which statement imports a named export?", "import { x } from 'm'", "import x from 'm'",
                        "require('m')", "include x from 'm'", "A", "Advanced", 3, "THEORY"),
                new SeedQuestion("Which method freezes an object?", "Object.freeze", "Object.seal", "Object.prevent",
                        "Object.lock", "A", "Advanced", 3, "THEORY"),
                new SeedQuestion("Which function converts a value to a number?", "Number()", "String()", "Boolean()",
                        "Object()", "A", "Advanced", 3, "THEORY"),
                new SeedQuestion("Which keyword accesses a class constructor?", "constructor", "init", "new", "this",
                        "A", "Advanced", 3, "THEORY"),
                new SeedQuestion("Which built-in is used for high resolution time?", "performance.now", "Date.now",
                        "Date.getTime", "performance.time", "A", "Advanced", 3, "THEORY"),
                new SeedQuestion("Which statement exports a default value?", "export default x", "export x",
                        "module.exports = x", "export { x as default }", "A", "Advanced", 3, "THEORY"),
                new SeedQuestion("Which method removes last element?", "pop", "push", "shift", "None", "A", "Beginner", 1, "THEORY"),
                new SeedQuestion("Value/Type equality operator?", "===", "==", "=", "None", "A", "Beginner", 1, "THEORY"),
                new SeedQuestion("Keyword for constant?", "const", "final", "static", "None", "A", "Beginner", 1, "THEORY"),
                new SeedQuestion("Function to parse string to int?", "parseInt", "Number", "toInt", "None", "A",
                        "Intermediate", 2, "THEORY"),
                new SeedQuestion("Keyword to skip loop iteration?", "continue", "break", "skip", "None", "A",
                        "Advanced", 3, "THEORY"),
                new SeedQuestion("Output: console.log(typeof NaN);", "number", "NaN", "undefined", "object", "A",
                        "Beginner", 1, "PSEUDO_CODE"),
                new SeedQuestion("Result: 0.1 + 0.2 === 0.3", "false", "true", "Error", "None", "A", "Beginner", 1, "PSEUDO_CODE"),
                new SeedQuestion("Result: [1,2].map(x => x*2)", "[2,4]", "2,4", "Error", "None", "A", "Beginner", 1, "PSEUDO_CODE"),
                new SeedQuestion("Result: '5' + 1", "51", "6", "Error", "None", "A", "Beginner", 1, "PSEUDO_CODE"),
                new SeedQuestion("Result: '5' - 1", "4", "51", "Error", "None", "A", "Beginner", 1, "PSEUDO_CODE"),
                new SeedQuestion("Output: [].length", "0", "undefined", "Error", "None", "A", "Intermediate", 2, "PSEUDO_CODE"),
                new SeedQuestion("Result: !!'abc'", "true", "false", "Error", "None", "A", "Intermediate", 2, "PSEUDO_CODE"),
                new SeedQuestion("Result: true + true", "2", "true", "Error", "None", "A", "Intermediate", 2, "PSEUDO_CODE"),
                new SeedQuestion("Is 'value' in {value: 1}?", "true", "false", "Error", "None", "A", "Intermediate", 2, "PSEUDO_CODE"),
                new SeedQuestion("Result: 10 == '10'", "true", "false", "Error", "None", "A", "Intermediate", 2, "PSEUDO_CODE"),
                new SeedQuestion("Result: [1,2].reduce((a,b)=>a+b)", "3", "[1,2]", "Error", "None", "A", "Advanced", 3, "PSEUDO_CODE"),
                new SeedQuestion("Is Array.isArray([]) true?", "true", "false", "Error", "None", "A", "Advanced", 3, "PSEUDO_CODE"),
                new SeedQuestion("Result: String(123)", "123", "'123'", "Error", "None", "A", "Advanced", 3, "PSEUDO_CODE"),
                new SeedQuestion("Result: Boolean(0)", "false", "true", "Error", "None", "A", "Advanced", 3, "PSEUDO_CODE"),
                new SeedQuestion("Result: Math.max(1,2,3)", "3", "1", "Error", "None", "A", "Advanced", 3, "PSEUDO_CODE"),
                new SeedQuestion("Result: 5 == '5'?", "true", "false", "Error", "None", "A", "Beginner", 1, "PSEUDO_CODE"),
                new SeedQuestion("Result: 5 === '5'?", "false", "true", "Error", "None", "A", "Beginner", 1, "PSEUDO_CODE"),
                new SeedQuestion("Output: console.log(typeof []);", "object", "array", "null", "None", "A", "Beginner", 1, "PSEUDO_CODE"),
                new SeedQuestion("Result: Boolean('')?", "false", "true", "undefined", "None", "A", "Beginner", 1, "PSEUDO_CODE"),
                new SeedQuestion("Output: console.log(1 + '2');", "12", "3", "Error", "None", "A", "Beginner", 1, "PSEUDO_CODE"),
                new SeedQuestion("Result: [1,2,3].splice(1,1); (Returns?)", "[2]", "[1]", "[2,3]", "None", "A", "Intermediate", 2, "PSEUDO_CODE"),
                new SeedQuestion("Result: 'abc'.split('');", "['a','b','c']", "['abc']", "Error", "None", "A", "Intermediate", 2, "PSEUDO_CODE"),
                new SeedQuestion("Output: (function(){ var x=1; })(); console.log(x);", "Error (ReferenceError)", "1", "undefined", "None", "A", "Intermediate", 2, "PSEUDO_CODE"),
                new SeedQuestion("Result: [1,2,3].includes(2);", "true", "false", "Error", "None", "A", "Intermediate", 2, "PSEUDO_CODE"),
                new SeedQuestion("Output: console.log(0.1 + 0.2 == 0.3);", "false", "true", "Error", "None", "A", "Intermediate", 2, "PSEUDO_CODE"),
                new SeedQuestion("Result: await Promise.resolve(5);", "5", "Promise object", "Error", "None", "A", "Advanced", 3, "PSEUDO_CODE"),
                new SeedQuestion("Result: Object.keys({a:1, b:2}).length;", "2", "3", "Error", "None", "A", "Advanced", 3, "PSEUDO_CODE"),
                new SeedQuestion("Output: console.log(typeof null);", "object", "null", "undefined", "None", "A", "Advanced", 3, "PSEUDO_CODE"),
                new SeedQuestion("Result: [10, 5, 8].sort(); (Default?)", "[10, 5, 8]", "[5, 8, 10]", "Error", "None", "A", "Advanced", 3, "PSEUDO_CODE"),
                new SeedQuestion("Result: JSON.stringify({a:1});", "{\"a\":1}", "{a:1}", "Error", "None", "A", "Advanced", 3, "PSEUDO_CODE"));
    }
    private List<SeedQuestion> aptitudeSeeds() {
        return List.of(
                new SeedQuestion("If a = 5 and b = 3, what is a + b?", "8", "7", "9", "5", "A", "Beginner", 1),
                new SeedQuestion("Simplify: 12 / 4", "3", "4", "6", "2", "A", "Beginner", 1),
                new SeedQuestion("Average of 2, 4, 6 is?", "4", "3", "5", "6", "A", "Beginner", 1),
                new SeedQuestion("10% of 200 is?", "20", "10", "30", "40", "A", "Beginner", 1),
                new SeedQuestion("If 3x = 15, x = ?", "5", "3", "15", "45", "A", "Beginner", 1),
                new SeedQuestion("Which is an even number?", "14", "13", "15", "11", "A", "Beginner", 1),
                new SeedQuestion("Square of 9 is?", "81", "72", "90", "99", "A", "Beginner", 1),
                new SeedQuestion("How many minutes are in 2 hours?", "120", "60", "90", "100", "A", "Beginner", 1),
                new SeedQuestion("If a train travels 60 km in 1 hour, speed is?", "60 km/h", "30 km/h", "90 km/h",
                        "120 km/h", "A", "Beginner", 1),
                new SeedQuestion("If cost price is 50 and selling price is 40, the result is?", "10 loss",
                        "10 profit", "No profit", "5 profit", "A", "Beginner", 1),
                new SeedQuestion("If the ratio is 2:3 and total is 25, larger part is?", "15", "10", "12", "13", "A",
                        "Intermediate", 2),
                new SeedQuestion("Simple interest on 1000 at 5% for 2 years is?", "100", "50", "150", "200", "A",
                        "Intermediate", 2),
                new SeedQuestion("If x + y = 10 and x - y = 2, x = ?", "6", "4", "8", "5", "A", "Intermediate", 2),
                new SeedQuestion("Probability of getting head in a fair coin is?", "1/2", "1/3", "1/4", "2/3", "A",
                        "Intermediate", 2),
                new SeedQuestion("LCM of 4 and 6 is?", "12", "24", "6", "10", "A", "Intermediate", 2),
                new SeedQuestion("If speed doubles, time becomes?", "Half", "Double", "Same", "Quarter", "A",
                        "Intermediate", 2),
                new SeedQuestion("Percent increase from 50 to 60 is?", "20%", "10%", "15%", "25%", "A", "Intermediate",
                        2),
                new SeedQuestion("If 5 workers finish a job in 10 days, 10 workers take?", "5 days", "10 days",
                        "20 days", "2 days", "A", "Intermediate", 2),
                new SeedQuestion("Mixture of 1L water and 1L juice has water percentage of?", "50%", "25%", "75%",
                        "100%", "A", "Intermediate", 2),
                new SeedQuestion("Solve: 3^2 + 4^2 = ?", "25", "14", "7", "12", "A", "Intermediate", 2),
                new SeedQuestion("If A can do a job in 10 days and B in 15 days, together they take?", "6 days", "8 days",
                        "12 days", "5 days", "A", "Advanced", 3),
                new SeedQuestion("If a shirt marked 800 is sold at 20% discount, selling price is?", "640", "600", "620",
                        "660", "A", "Advanced", 3),
                new SeedQuestion("If a number is increased by 20% and then decreased by 20%, net change is?", "4% decrease",
                        "0%", "4% increase", "2% decrease", "A", "Advanced", 3),
                new SeedQuestion("Compound interest on 1000 at 10% for 2 years is?", "210", "200", "220", "230", "A",
                        "Advanced", 3),
                new SeedQuestion("The ratio of ages of A and B is 3:4. After 6 years it becomes 4:5. A's current age?",
                        "18", "24", "12", "30", "A", "Advanced", 3),
                new SeedQuestion("If 2/3 of a number is 30, the number is?", "45", "40", "50", "60", "A", "Advanced", 3),
                new SeedQuestion("A car travels 150 km in 3 hours. Average speed is?", "50 km/h", "45 km/h", "60 km/h",
                        "55 km/h", "A", "Advanced", 3),
                new SeedQuestion("If the sum of first 10 natural numbers is?", "55", "50", "60", "45", "A", "Advanced", 3),
                new SeedQuestion("If a box has 5 red and 5 blue balls, probability of picking red is?", "1/2", "1/4",
                        "2/3", "1/5", "A", "Advanced", 3),
                new SeedQuestion("If x% of 200 equals 50, x is?", "25", "20", "30", "40", "A", "Advanced", 3),
                new SeedQuestion("If a = 12 and b = 5, what is a - b?", "7", "5", "8", "6", "A", "Beginner", 1),
                new SeedQuestion("30% of 500 is?", "150", "15", "50", "100", "A", "Beginner", 1),
                new SeedQuestion("Next in sequence: 10, 20, 30, ?", "40", "35", "50", "45", "A", "Beginner", 1),
                new SeedQuestion("Square root of 144 is?", "12", "14", "10", "16", "A", "Beginner", 1),
                new SeedQuestion("If 4x = 24, x is?", "6", "4", "8", "12", "A", "Beginner", 1),
                new SeedQuestion("Ratio of 10 to 50 simplified is?", "1:5", "1:4", "2:5", "1:10", "A", "Intermediate", 2),
                new SeedQuestion("Average of 10, 20, 30 is?", "20", "15", "25", "30", "A", "Intermediate", 2),
                new SeedQuestion("If selling price is 120 and cost is 100, profit percent is?", "20%", "10%", "15%", "25%", "A", "Intermediate", 2),
                new SeedQuestion("Simple interest on 500 at 10% for 1 year is?", "50", "5", "10", "100", "A", "Intermediate", 2),
                new SeedQuestion("Radius of a circle is 7, diameter is?", "14", "7", "21", "28", "A", "Intermediate", 2),
                new SeedQuestion("Probability of picking an Ace from a deck (52 cards) is?", "1/13", "1/52", "1/4", "4/13", "A", "Advanced", 3),
                new SeedQuestion("If x^2 = 625, x is?", "25", "15", "35", "20", "A", "Advanced", 3),
                new SeedQuestion("LCM of 12 and 15 is?", "60", "30", "120", "180", "A", "Advanced", 3),
                new SeedQuestion("A can do a job in 6 days, together with B in 4 days. B takes?", "12 days", "8 days", "10 days", "6 days", "A", "Advanced", 3),
                new SeedQuestion("3 pipes fill a tank in 10h, 15h, 30h. Together they take?", "5h", "6h", "8h", "4h", "A", "Advanced", 3));
    }
    private List<SeedQuestion> verbalSeeds() {
        return List.of(
                new SeedQuestion("Choose the synonym of 'happy'.", "Joyful", "Sad", "Angry", "Tired", "A", "Beginner", 1),
                new SeedQuestion("Choose the antonym of 'begin'.", "End", "Start", "Initiate", "Launch", "A", "Beginner",
                        1),
                new SeedQuestion("Fill in: She ___ to school.", "Go", "Goes", "Going", "Gone", "B", "Beginner", 1),
                new SeedQuestion("Which word is a noun?", "Book", "Run", "Quickly", "Blue", "A", "Beginner", 1),
                new SeedQuestion("Plural of 'child' is?", "Children", "Childs", "Childes", "Childrens", "A", "Beginner",
                        1),
                new SeedQuestion("Correct spelling is?", "Receive", "Recieve", "Receeve", "Receiv", "A", "Beginner", 1),
                new SeedQuestion("Choose the correct article: ___ apple.", "An", "A", "The", "No article", "A",
                        "Beginner", 1),
                new SeedQuestion("Choose the past tense of 'write'.", "Wrote", "Writed", "Write", "Written", "A",
                        "Beginner", 1),
                new SeedQuestion("Opposite of 'hot' is?", "Cold", "Warm", "Heat", "Chill", "A", "Beginner", 1),
                new SeedQuestion("Choose the correct word: ___ is a place.", "There", "Their", "They're", "Thare", "A",
                        "Beginner", 1),
                new SeedQuestion("Synonym of 'brief' is?", "Concise", "Long", "Slow", "Weak", "A", "Intermediate", 2),
                new SeedQuestion("Antonym of 'expand' is?", "Contract", "Extend", "Grow", "Spread", "A", "Intermediate",
                        2),
                new SeedQuestion("Choose the correct sentence.", "He doesn't like apples.",
                        "He don't like apples.", "He isn't like apples.", "He doesn't likes apples.", "A",
                        "Intermediate", 2),
                new SeedQuestion("Select the correctly spelled word.", "Accommodation", "Accomodation", "Accomadation",
                        "Accommdation", "A", "Intermediate", 2),
                new SeedQuestion("Fill in: Neither the manager nor the employees ___ present.", "Were", "Was", "Is",
                        "Are", "A", "Intermediate", 2),
                new SeedQuestion("Choose the word closest in meaning to 'obsolete'.", "Outdated", "New", "Fast", "Active",
                        "A", "Intermediate", 2),
                new SeedQuestion("Identify the adverb.", "Quickly", "Quick", "Quickness", "Quicken", "A",
                        "Intermediate", 2),
                new SeedQuestion("Choose correct preposition: interested ___ music.", "In", "On", "At", "For", "A",
                        "Intermediate", 2),
                new SeedQuestion("Choose correct word: ___ raining.", "It's", "Its", "Its'", "It", "A", "Intermediate",
                        2),
                new SeedQuestion("Meaning of idiom 'break the ice'.", "Start conversation", "Break something",
                        "Stop talking", "Freeze", "A", "Intermediate", 2),
                new SeedQuestion("Choose the word that best fits: He is ___ to his parents.", "obedient", "obedience",
                        "obey", "obeying", "A", "Advanced", 3),
                new SeedQuestion("Antonym of 'transparent' is?", "Opaque", "Clear", "Visible", "Bright", "A", "Advanced",
                        3),
                new SeedQuestion("Choose the correct sentence.", "Each of the players has a jersey.",
                        "Each of the players have a jersey.", "Each of the player have a jersey.",
                        "Each players has a jersey.", "A", "Advanced", 3),
                new SeedQuestion("Choose the correct word: The effect was quite _____.", "noticeable", "noticable",
                        "noticeble", "notiseable", "A", "Advanced", 3),
                new SeedQuestion("Synonym of 'candid' is?", "Frank", "Hidden", "Silent", "Careful", "A", "Advanced", 3),
                new SeedQuestion("Identify the correct usage: She is good ___ mathematics.", "at", "in", "on", "for", "A",
                        "Advanced", 3),
                new SeedQuestion("Choose the correct pair: Neither of the answers ___ correct.", "is", "are", "were",
                        "be", "A", "Advanced", 3),
                new SeedQuestion("Meaning of 'once in a blue moon'?", "Very rarely", "Often", "Never", "Sometimes", "A",
                        "Advanced", 3),
                new SeedQuestion("Choose the correct word: He made a ___ decision.", "rash", "raze", "raise", "race", "A",
                        "Advanced", 3),
                new SeedQuestion("Choose the correct sentence.", "Had I known, I would have helped.",
                        "Had I knew, I would have helped.", "Had I know, I would have helped.",
                        "Had I known, I would helped.", "A", "Advanced", 3),
                new SeedQuestion("Synonym of 'Abundant'?", "Plentiful", "Scarce", "Rare", "Small", "A", "Beginner", 1),
                new SeedQuestion("Antonym of 'Brave'?", "Cowardly", "Strong", "Heroic", "Bold", "A", "Beginner", 1),
                new SeedQuestion("Plural of 'Mouse'?", "Mice", "Mouses", "Mices", "Mouse", "A", "Beginner", 1),
                new SeedQuestion("Correct spelling?", "Library", "Libery", "Librery", "Libray", "A", "Beginner", 1),
                new SeedQuestion("Fill: 'They ___ playing football.'", "Are", "Is", "Am", "Was", "A", "Beginner", 1),
                new SeedQuestion("Synonym of 'Diligent'?", "Hardworking", "Lazy", "Slow", "Smart", "A", "Intermediate", 2),
                new SeedQuestion("Antonym of 'Guilty'?", "Innocent", "Bad", "Pure", "Free", "A", "Intermediate", 2),
                new SeedQuestion("Correct word: 'The ___ of the book is great.'", "Content", "Contest", "Context", "Contact", "A", "Intermediate", 2),
                new SeedQuestion("Fill: 'I have been here ___ 2 hours.'", "For", "Since", "In", "At", "A", "Intermediate", 2),
                new SeedQuestion("Plural of 'Criterion'?", "Criteria", "Criterions", "Criterias", "Criterion", "A", "Intermediate", 2),
                new SeedQuestion("Meaning of 'Burn the midnight oil'?", "Work late", "Sleep late", "Wake early", "Burn oil", "A", "Advanced", 3),
                new SeedQuestion("Choose: 'None of the students ___ passed.'", "Has", "Have", "Are", "Were", "A", "Advanced", 3),
                new SeedQuestion("Synonym of 'Ephemeral'?", "Short-lived", "Permanent", "Eternal", "Slow", "A", "Advanced", 3),
                new SeedQuestion("Antonym of 'Meticulous'?", "Careless", "Careful", "Slow", "Fast", "A", "Advanced", 3),
                new SeedQuestion("Choose correct: 'Between you and ___.'", "Me", "I", "Mine", "Ours", "A", "Advanced", 3));
    }
    private List<SeedQuestion> reasoningSeeds() {
        return List.of(
                new SeedQuestion("Find the next number: 2, 4, 6, 8, ?", "10", "12", "9", "11", "A", "Beginner", 1),
                new SeedQuestion("Which is different: square, circle, triangle, apple?", "Apple", "Square", "Circle",
                        "Triangle", "A", "Beginner", 1),
                new SeedQuestion("If all cats are animals and Tom is a cat, Tom is an?", "Animal", "Plant", "Bird", "Fish",
                        "A", "Beginner", 1),
                new SeedQuestion("Day after Monday is?", "Tuesday", "Wednesday", "Sunday", "Thursday", "A", "Beginner", 1),
                new SeedQuestion("Odd one out: red, blue, green, table.", "Table", "Red", "Blue", "Green", "A",
                        "Beginner", 1),
                new SeedQuestion("Find missing: A, C, E, ?", "G", "F", "H", "I", "A", "Beginner", 1),
                new SeedQuestion("If 3 + 4 = 7, then 5 + 6 = ?", "11", "10", "12", "9", "A", "Beginner", 1),
                new SeedQuestion("Opposite direction of north is?", "South", "East", "West", "Up", "A", "Beginner", 1),
                new SeedQuestion("If today is Friday, tomorrow is?", "Saturday", "Thursday", "Sunday", "Monday", "A",
                        "Beginner", 1),
                new SeedQuestion("Which comes first alphabetically?", "Apple", "Banana", "Cherry", "Date", "A",
                        "Beginner", 1),
                new SeedQuestion("Find the next number: 1, 4, 9, 16, ?", "25", "36", "20", "18", "A", "Intermediate", 2),
                new SeedQuestion("If A=1, B=2, C=3, then D equals?", "4", "5", "6", "7", "A", "Intermediate", 2),
                new SeedQuestion("Conclusion for: Some flowers fade. All roses are flowers. Therefore, some roses fade.",
                        "Not necessarily true", "Not possible", "Always true", "False", "A", "Intermediate", 2),
                new SeedQuestion("Find the odd one: 2, 3, 5, 9, 11", "9", "2", "3", "5", "A", "Intermediate", 2),
                new SeedQuestion("If 5 workers build 5 walls in 5 days, 1 worker builds 1 wall in?", "5 days", "1 day",
                        "10 days", "25 days", "A", "Intermediate", 2),
                new SeedQuestion("Find the next letter: A, D, G, J, ?", "M", "L", "K", "N", "A", "Intermediate", 2),
                new SeedQuestion("All squares are rectangles. All rectangles are polygons. Squares are?",
                        "Polygons", "Circles", "Triangles", "Lines", "A", "Intermediate", 2),
                new SeedQuestion("Which number is missing: 3, 6, 9, ?, 15", "12", "10", "11", "13", "A",
                        "Intermediate", 2),
                new SeedQuestion("If 1=3, 2=5, 3=7, then 4=?", "9", "8", "10", "11", "A", "Intermediate", 2),
                new SeedQuestion("Statement: Some pens are pencils. Conclusion: Some pencils are pens.", "True", "False",
                        "Uncertain", "Invalid", "A", "Intermediate", 2),
                new SeedQuestion("Find the next number: 3, 9, 27, 81, ?", "243", "162", "108", "324", "A", "Advanced", 3),
                new SeedQuestion("If all A are B and some B are C, can we say some A are C?", "Not necessarily", "Yes",
                        "No", "Always", "A", "Advanced", 3),
                new SeedQuestion("Find the odd one: 1, 4, 9, 16, 20", "20", "1", "4", "9", "A", "Advanced", 3),
                new SeedQuestion("If SOUTH is coded as UPWIS, NORTH is coded as?", "QPTXL", "OPSWL", "QPSWL", "RPTWL",
                        "A", "Advanced", 3),
                new SeedQuestion("Find the missing letter: B, E, H, K, ?", "N", "M", "L", "O", "A", "Advanced", 3),
                new SeedQuestion("If 5 machines make 5 toys in 5 minutes, 100 machines make 100 toys in?", "5 minutes",
                        "100 minutes", "20 minutes", "50 minutes", "A", "Advanced", 3),
                new SeedQuestion("Which statement is a valid conclusion? All birds have wings. Sparrow is a bird.",
                        "Sparrow has wings", "Sparrow is not a bird", "All wings are birds", "None", "A", "Advanced", 3),
                new SeedQuestion("Find the next number: 2, 3, 5, 8, 12, ?", "17", "18", "16", "15", "A", "Advanced", 3),
                new SeedQuestion("If 1st Jan is Monday, 1st Feb is?", "Thursday", "Friday", "Wednesday", "Saturday", "A",
                        "Advanced", 3),
                new SeedQuestion("Find the missing number in: 7, 14, 28, 56, ?", "112", "84", "98", "104", "A",
                        "Advanced", 3),
                new SeedQuestion("Next in sequence: 100, 90, 80, ?", "70", "75", "60", "65", "A", "Beginner", 1),
                new SeedQuestion("If Apple is fruit, Carrot is?", "Vegetable", "Fruit", "Root", "Nut", "A", "Beginner", 1),
                new SeedQuestion("Next: A1, B2, C3, ?", "D4", "E5", "D5", "E4", "A", "Beginner", 1),
                new SeedQuestion("Opposite of 'Truth'?", "Lie", "Fact", "Story", "Peace", "A", "Beginner", 1),
                new SeedQuestion("Odd one out: Dog, Cat, Fish, Car?", "Car", "Dog", "Cat", "Fish", "A", "Beginner", 1),
                new SeedQuestion("Missing in: 1, 3, 5, ?, 9", "7", "6", "8", "10", "A", "Intermediate", 2),
                new SeedQuestion("Next letter: Z, Y, X, W, ?", "V", "U", "T", "S", "A", "Intermediate", 2),
                new SeedQuestion("If Clock shows 3:00, angle between hands is?", "90", "180", "120", "0", "A", "Intermediate", 2),
                new SeedQuestion("If RED is 27, BLUE is?", "40", "30", "50", "20", "A", "Intermediate", 2),
                new SeedQuestion("If some A are B, and some B are C, can some A be C?", "Maybe", "Yes", "No", "Always", "A", "Intermediate", 2),
                new SeedQuestion("Find pattern: 2, 6, 12, 20, ?", "30", "28", "32", "26", "A", "Advanced", 3),
                new SeedQuestion("If JANUARY is 7, MARCH is?", "5", "6", "4", "7", "A", "Advanced", 3),
                new SeedQuestion("Next in sequence: 1, 1, 2, 3, 5, ?", "8", "6", "7", "9", "A", "Advanced", 3),
                new SeedQuestion("If code for ACE is 135, code for BDF is?", "246", "234", "123", "345", "A", "Advanced", 3),
                new SeedQuestion("How many triangles in a square with both diagonals drawn?", "8", "4", "6", "10", "A", "Advanced", 3));
    }
    private void saveQuizQuestion(Technology tech, String text, String a, String b, String c, String d, String correct,
            String diff, Integer level, String type) {
        QuizQuestion q = new QuizQuestion();
        q.setTechnology(tech);
        q.setQuestionText(text);
        q.setOptionA(a);
        q.setOptionB(b);
        q.setOptionC(c);
        q.setOptionD(d);
        q.setCorrectAnswer(correct);
        q.setDifficulty(diff);
        q.setLevel(level);
        q.setQuestionType(type);
        quizQuestionRepository.save(q);
    }
    @Override
    public List<TechnologyDTO> getAllTechnologies() {
        return technologyRepository.findAll().stream()
                .map(t -> new TechnologyDTO(t.getId(), t.getName(), t.getDescription()))
                .collect(Collectors.toList());
    }
    @Override
    public List<QuizQuestionDTO> getQuizQuestionsByLevel(Long technologyId, Integer level) {
        Technology tech = technologyRepository.findById(technologyId)
                .orElseThrow(() -> new RuntimeException("Technology not found"));
        if (level > 1) {
            User user = getCurrentUser();
            if (!isLevelUnlocked(user, tech.getId(), level)) {
                throw new RuntimeException("Clear the previous level to unlock Level " + level);
            }
        }
        List<QuizQuestion> filtered = quizQuestionRepository.findByTechnologyAndLevel(tech, level);
        if (filtered.size() > QUIZ_QUESTION_COUNT) {
            Collections.shuffle(filtered);
            filtered = filtered.subList(0, QUIZ_QUESTION_COUNT);
        }
        return filtered.stream().map(this::mapToQuizDTO).collect(Collectors.toList());
    }
    @Override
    public List<QuizQuestionDTO> getExamQuestions(Long technologyId) {
        Technology tech = technologyRepository.findById(technologyId)
                .orElseThrow(() -> new RuntimeException("Technology not found"));
        List<QuizQuestion> allQuestions = quizQuestionRepository.findByTechnology(tech);
        List<QuizQuestion> theoryQuestions = allQuestions.stream()
                .filter(q -> "THEORY".equals(q.getQuestionType()))
                .collect(Collectors.toList());
        List<QuizQuestion> pseudoCodeQuestions = allQuestions.stream()
                .filter(q -> "PSEUDO_CODE".equals(q.getQuestionType()))
                .collect(Collectors.toList());
        Collections.shuffle(theoryQuestions);
        Collections.shuffle(pseudoCodeQuestions);
        List<QuizQuestion> selected = new ArrayList<>();
        selected.addAll(theoryQuestions.subList(0, Math.min(theoryQuestions.size(), THEORY_QUESTION_COUNT)));
        selected.addAll(pseudoCodeQuestions.subList(0, Math.min(pseudoCodeQuestions.size(), PSEUDO_CODE_COUNT)));
        if (selected.size() < EXAM_QUESTION_COUNT) {
            List<QuizQuestion> remaining = new ArrayList<>(allQuestions);
            remaining.removeAll(selected);
            Collections.shuffle(remaining);
            selected.addAll(remaining.subList(0, Math.min(remaining.size(), EXAM_QUESTION_COUNT - selected.size())));
        }
        return selected.stream().map(this::mapToQuizDTO).collect(Collectors.toList());
    }
    private QuizQuestionDTO mapToQuizDTO(QuizQuestion q) {
        QuizQuestionDTO dto = new QuizQuestionDTO();
        dto.setId(q.getId());
        dto.setQuestionText(q.getQuestionText());
        dto.setOptionA(q.getOptionA());
        dto.setOptionB(q.getOptionB());
        dto.setOptionC(q.getOptionC());
        dto.setOptionD(q.getOptionD());
        dto.setCorrectAnswer(q.getCorrectAnswer());
        dto.setDifficulty(q.getDifficulty());
        dto.setLevel(q.getLevel());
        dto.setQuestionType(q.getQuestionType());
        return dto;
    }
    @Override
    @Transactional
    public AssessmentResultDTO submitQuiz(User user, QuizSubmissionDTO submission) {
        Technology tech = technologyRepository.findById(submission.getTechnologyId())
                .orElseThrow(() -> new RuntimeException("Technology not found"));
        int level = submission.getLevel() != null ? submission.getLevel() : 1;
        int correctCount = 0;
        List<QuizQuestion> questions = quizQuestionRepository.findByTechnology(tech).stream()
                .filter(q -> q.getLevel().equals(level))
                .collect(Collectors.toList());
        Map<Long, String> answers = submission.getAnswers();
        if (answers == null) {
            answers = Map.of();
        }
        int totalQuestions = 0;
        for (QuizQuestion q : questions) {
            if (!answers.containsKey(q.getId())) {
                continue;
            }
            totalQuestions++;
            String userAnswer = answers.get(q.getId());
            if (userAnswer != null && userAnswer.equalsIgnoreCase(q.getCorrectAnswer())) {
                correctCount++;
            }
        }
        int previousMaxScore = quizAttemptRepository.findByUserAndTechnology(user, tech).stream()
                .filter(a -> a.getLevel().equals(level) && a.getScore() != null)
                .mapToInt(QuizAttempt::getScore)
                .max().orElse(0);
        int scoreEarned = correctCount * 10;
        int netScoreToAdd = Math.max(0, scoreEarned - previousMaxScore);
        double percentage = totalQuestions == 0 ? 0.0 : (correctCount * 100.0) / totalQuestions;
        boolean passed = percentage >= PASS_PERCENT_THRESHOLD;
        QuizAttempt attempt = new QuizAttempt();
        attempt.setUser(user);
        attempt.setTechnology(tech);
        attempt.setScore(scoreEarned);
        attempt.setTotalQuestions(totalQuestions);
        attempt.setPercentage(percentage);
        attempt.setPassed(passed);
        attempt.setLevel(level);
        attempt.setCompletedAt(LocalDateTime.now());
        attempt.setCreatedBy(user.getEmail());
        quizAttemptRepository.save(attempt);
        if (passed && netScoreToAdd > 0) {
            updateUserRanking(user, netScoreToAdd);
            updateTechnologyScore(user, tech, netScoreToAdd);
        }
        if (passed) {
            updateUserLevelProgress(user, tech, submission.getLevel());
        }
        return new AssessmentResultDTO(scoreEarned, totalQuestions, correctCount, percentage, passed);
    }
    @Override
    public List<CodingProblemDTO> getCodingProblemsByLevel(Long technologyId, Integer level) {
        Technology tech = technologyRepository.findById(technologyId)
                .orElseThrow(() -> new RuntimeException("Technology not found"));
        if (level > 1) {
            User user = getCurrentUser();
            if (!isLevelUnlocked(user, tech.getId(), level)) {
                throw new RuntimeException("Clear the previous level to unlock Level " + level);
            }
        }
        List<CodingProblem> list = codingProblemRepository.findByTechnologyAndLevel(tech, level);
        return list.stream()
                .map(p -> {
                    CodingProblemDTO dto = new CodingProblemDTO();
                    dto.setId(p.getId());
                    dto.setTitle(p.getTitle());
                    dto.setDescription(p.getDescription());
                    dto.setBaseCode(p.getBaseCode());
                    dto.setOptionA(p.getOptionA());
                    dto.setOptionB(p.getOptionB());
                    dto.setOptionC(p.getOptionC());
                    dto.setOptionD(p.getOptionD());
                    dto.setCorrectAnswer(p.getCorrectAnswer());
                    dto.setPoints(p.getPoints());
                    dto.setLevel(p.getLevel());
                    return dto;
                }).collect(Collectors.toList());
    }
    @Override
    @Transactional
    public Integer submitCoding(User user, CodingSubmissionDTO submission) {
        CodingProblem problem = codingProblemRepository.findById(submission.getProblemId())
                .orElseThrow(() -> new RuntimeException("Problem not found"));
        boolean passes = false;
        if (submission.getSelectedOption() != null && 
            submission.getSelectedOption().equalsIgnoreCase(problem.getCorrectAnswer())) {
            passes = true;
        }
        int previousMaxScore = codingSubmissionRepository.findByUser(user).stream()
                .filter(s -> s.getProblem().getId().equals(problem.getId()) && s.getScoreEarned() != null)
                .mapToInt(CodingSubmission::getScoreEarned)
                .max().orElse(0);
        int scoreEarned = passes ? problem.getPoints() : 0;
        int netScoreToAdd = Math.max(0, scoreEarned - previousMaxScore);
        CodingSubmission sub = new CodingSubmission();
        sub.setUser(user);
        sub.setProblem(problem);
        sub.setSubmittedCode(submission.getSubmittedCode());
        sub.setResult(passes ? "PASS" : "FAIL");
        sub.setScoreEarned(scoreEarned);
        sub.setSubmittedAt(LocalDateTime.now());
        sub.setCreatedBy(user.getEmail());
        codingSubmissionRepository.save(sub);
        if (passes && netScoreToAdd > 0) {
            updateUserRanking(user, netScoreToAdd);
            updateTechnologyScore(user, problem.getTechnology(), netScoreToAdd);
        }
        if (passes) {
            updateUserLevelProgress(user, problem.getTechnology(), problem.getLevel());
        }
        return scoreEarned;
    }
    @Override
    @Transactional
    public AssessmentResultDTO submitCodingAssessment(User user, CodingAssessmentSubmissionDTO submission) {
        Technology tech = technologyRepository.findById(submission.getTechnologyId())
                .orElseThrow(() -> new RuntimeException("Technology not found"));
        List<CodingProblem> problems = codingProblemRepository.findByTechnology(tech).stream()
                .filter(p -> p.getLevel().equals(submission.getLevel()))
                .collect(Collectors.toList());
        Map<Long, String> answers = submission.getAnswers();
        if (answers == null) {
            answers = Map.of();
        }
        int correctCount = 0;
        int totalQuestions = problems.size();
        int totalPointsAvailable = 0;
        int scoreEarned = 0;
        int netScoreToAdd = 0;
        for (CodingProblem p : problems) {
            totalPointsAvailable += p.getPoints();
            if (answers.containsKey(p.getId())) {
                String userAnswer = answers.get(p.getId());
                if (userAnswer != null && userAnswer.equalsIgnoreCase(p.getCorrectAnswer())) {
                    correctCount++;
                    scoreEarned += p.getPoints();
                    int prevMax = codingSubmissionRepository.findByUser(user).stream()
                            .filter(sub -> "PASS".equals(sub.getResult()) && sub.getProblem().getId().equals(p.getId()) && sub.getScoreEarned() != null)
                            .mapToInt(CodingSubmission::getScoreEarned)
                            .max().orElse(0);
                    netScoreToAdd += Math.max(0, p.getPoints() - prevMax);
                }
            }
        }
        double percentage = totalQuestions == 0 ? 0 : (correctCount * 100.0) / totalQuestions;
        boolean passed = percentage >= PASS_PERCENT_THRESHOLD;
        for (CodingProblem p : problems) {
            if (answers.containsKey(p.getId())) {
                String userAnswer = answers.get(p.getId());
                boolean isCorrect = userAnswer != null && userAnswer.equalsIgnoreCase(p.getCorrectAnswer());
                CodingSubmission sub = new CodingSubmission();
                sub.setUser(user);
                sub.setProblem(p);
                sub.setSubmittedCode(userAnswer != null ? userAnswer : "");
                sub.setResult(isCorrect ? "PASS" : "FAIL");
                sub.setScoreEarned(isCorrect ? p.getPoints() : 0);
                sub.setSubmittedAt(LocalDateTime.now());
                sub.setCreatedBy(user.getEmail());
                codingSubmissionRepository.save(sub);
            }
        }
        int finalScore = passed ? scoreEarned : 0;
        if (passed && netScoreToAdd > 0) {
            updateUserRanking(user, netScoreToAdd);
            updateTechnologyScore(user, tech, netScoreToAdd);
        }
        if (passed) {
            updateUserLevelProgress(user, tech, submission.getLevel());
        }
        return new AssessmentResultDTO(finalScore, totalQuestions, correctCount, percentage, passed);
    }
    @Override
    @Transactional
    public ExamAttemptDTO startExam(User user, Long technologyId) {
        Technology tech = technologyRepository.findById(technologyId)
                .orElseThrow(() -> new RuntimeException("Technology not found"));
        ExamAttempt attempt = new ExamAttempt();
        attempt.setUser(user);
        attempt.setTechnology(tech);
        attempt.setStartedAt(LocalDateTime.now());
        attempt.setCameraAccessGranted(true);
        attempt.setProctoringStatus("OK");
        attempt.setCreatedBy(user.getEmail());
        ExamAttempt saved = examAttemptRepository.save(attempt);
        ExamAttemptDTO dto = new ExamAttemptDTO();
        dto.setId(saved.getId());
        dto.setTechnologyName(tech.getName());
        dto.setStartedAt(saved.getStartedAt());
        dto.setProctoringStatus(saved.getProctoringStatus());
        return dto;
    }
    @Override
    @Transactional
    public AssessmentResultDTO submitExam(User user, Long examAttemptId, QuizSubmissionDTO submission) {
        ExamAttempt attempt = examAttemptRepository.findById(examAttemptId)
                .orElseThrow(() -> new RuntimeException("Exam attempt not found"));
        if (!attempt.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized submission");
        }
        Technology tech = attempt.getTechnology();
        int correctCount = 0;
        List<QuizQuestion> questions = quizQuestionRepository.findByTechnology(tech);
        Map<Long, String> answers = submission.getAnswers();
        if (answers == null) {
            answers = Map.of();
        }
        int totalQuestions = 0;
        for (QuizQuestion q : questions) {
            if (!answers.containsKey(q.getId())) {
                continue;
            }
            totalQuestions++;
            String userAnswer = answers.get(q.getId());
            if (userAnswer != null && userAnswer.equalsIgnoreCase(q.getCorrectAnswer())) {
                correctCount++;
            }
        }
        int previousMaxScore = examAttemptRepository.findByUserAndTechnology(user, tech).stream()
                .filter(a -> a.getScore() != null)
                .mapToInt(ExamAttempt::getScore)
                .max().orElse(0);
        int scoreEarned = correctCount * 20;
        int netScoreToAdd = Math.max(0, scoreEarned - previousMaxScore);
        double percentage = totalQuestions == 0 ? 0.0 : (correctCount * 100.0) / totalQuestions;
        boolean passed = percentage >= PASS_PERCENT_THRESHOLD;
        attempt.setScore(scoreEarned);
        attempt.setTotalQuestions(totalQuestions);
        attempt.setPercentage(percentage);
        attempt.setPassed(passed);
        attempt.setCompletedAt(LocalDateTime.now());
        examAttemptRepository.save(attempt);
        if (passed && netScoreToAdd > 0) {
            updateUserRanking(user, netScoreToAdd);
            updateTechnologyScore(user, tech, netScoreToAdd);
        }
        if (passed) {
            updateUserLevelProgress(user, tech, 1);
        }
        return new AssessmentResultDTO(scoreEarned, totalQuestions, correctCount, percentage, passed);
    }
    @Override
    public UserRankingDTO getUserRanking(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        UserRanking ranking = userRankingRepository.findById(userId).orElseGet(() -> {
            UserRanking newRank = new UserRanking();
            newRank.setUser(user);
            newRank.setTotalScore(0);
            newRank.setMindBuzzRank("Beginner");
            return userRankingRepository.save(newRank);
        });
        UserRankingDTO dto = new UserRankingDTO();
        dto.setUserId(userId);
        dto.setUserName(user.getName());
        dto.setTotalScore(ranking.getTotalScore());
        dto.setMindBuzzRank(ranking.getMindBuzzRank());
        List<TechnologyScoreDTO> techScores = technologyScoreRepository.findByUser(user).stream()
                .map(ts -> {
                    Integer level = userLevelProgressRepository.findByUserAndTechnology(user, ts.getTechnology())
                            .map(UserLevelProgress::getHighestLevelReached)
                            .orElse(1);
                    return new TechnologyScoreDTO(ts.getTechnology().getName(), ts.getTotalScore(), level);
                })
                .collect(Collectors.toList());
        dto.setTechnologyScores(techScores);
        return dto;
    }
    @Override
    public List<QuizAttemptHistoryDTO> getQuizHistory(User user) {
        return quizAttemptRepository.findByUserAndCompletedAtIsNotNullOrderByCompletedAtDesc(user).stream()
                .map(attempt -> {
                    QuizAttemptHistoryDTO dto = new QuizAttemptHistoryDTO();
                    dto.setId(attempt.getId());
                    dto.setTechnologyName(attempt.getTechnology().getName());
                    dto.setLevel(attempt.getLevel());
                    dto.setScore(attempt.getScore());
                    dto.setTotalQuestions(attempt.getTotalQuestions());
                    dto.setPercentage(attempt.getPercentage());
                    dto.setPassed(attempt.getPassed());
                    dto.setCompletedAt(attempt.getCompletedAt());
                    return dto;
                })
                .collect(Collectors.toList());
    }
    @Override
    public List<ExamAttemptHistoryDTO> getExamHistory(User user) {
        return examAttemptRepository.findByUserAndCompletedAtIsNotNullOrderByCompletedAtDesc(user).stream()
                .map(attempt -> {
                    ExamAttemptHistoryDTO dto = new ExamAttemptHistoryDTO();
                    dto.setId(attempt.getId());
                    dto.setTechnologyName(attempt.getTechnology().getName());
                    dto.setScore(attempt.getScore());
                    dto.setTotalQuestions(attempt.getTotalQuestions());
                    dto.setPercentage(attempt.getPercentage());
                    dto.setPassed(attempt.getPassed());
                    dto.setCompletedAt(attempt.getCompletedAt());
                    return dto;
                })
                .collect(Collectors.toList());
    }
    @Override
    public List<CodingAttemptHistoryDTO> getCodingHistory(User user) {
        List<CodingSubmission> submissions = codingSubmissionRepository.findByUser(user);
        Map<String, List<CodingSubmission>> groupedSubmissions = submissions.stream()
                .collect(Collectors.groupingBy(sub ->
                        sub.getProblem().getTechnology().getName() + "_" +
                        sub.getSubmittedAt().truncatedTo(java.time.temporal.ChronoUnit.MINUTES).toString()
                ));
        return groupedSubmissions.values().stream()
                .map(group -> {
                    CodingSubmission firstSub = group.get(0);
                    int totalScore = group.stream().mapToInt(CodingSubmission::getScoreEarned).sum();
                    int totalPossible = group.stream().mapToInt(sub -> sub.getProblem().getPoints()).sum();
                    CodingAttemptHistoryDTO dto = new CodingAttemptHistoryDTO();
                    dto.setId(firstSub.getId()); 
                    dto.setTechnologyName(firstSub.getProblem().getTechnology().getName());
                    if (group.size() > 1) {
                        dto.setProblemTitle("Assessment (" + group.size() + " challenges)");
                        double percentage = totalPossible == 0 ? 0 : (totalScore * 100.0) / totalPossible;
                        dto.setResult(percentage >= PASS_PERCENT_THRESHOLD ? "PASS" : "FAIL");
                    } else {
                        dto.setProblemTitle(firstSub.getProblem().getTitle());
                        dto.setResult(firstSub.getResult());
                    }
                    dto.setLevel(firstSub.getProblem().getLevel());
                    dto.setScoreEarned(totalScore);
                    dto.setSubmittedAt(firstSub.getSubmittedAt());
                    return dto;
                })
                .sorted((a, b) -> b.getSubmittedAt().compareTo(a.getSubmittedAt()))
                .collect(Collectors.toList());
    }
    private void updateUserRanking(User user, int scoreToAdd) {
        if (user == null || user.getId() == null) {
            return;
        }
        UserRanking ranking = userRankingRepository.findById(user.getId()).orElseGet(() -> {
            UserRanking newRank = new UserRanking();
            newRank.setUser(user);
            newRank.setTotalScore(0);
            return newRank;
        });
        if (ranking.getUser() == null) {
            ranking.setUser(user);
        }
        Integer currentScore = ranking.getTotalScore();
        if (currentScore == null) {
            currentScore = 0;
        }
        ranking.setTotalScore(currentScore + scoreToAdd);
        int total = ranking.getTotalScore();
        if (total >= 14385)
            ranking.setMindBuzzRank("Expert");
        else if (total >= 10395)
            ranking.setMindBuzzRank("Advanced");
        else if (total >= 6405)
            ranking.setMindBuzzRank("Intermediate");
        else
            ranking.setMindBuzzRank("Beginner");
        userRankingRepository.save(ranking);
    }
    private void updateTechnologyScore(User user, Technology tech, int scoreToAdd) {
        if (user == null || tech == null) {
            return;
        }
        TechnologyScore ts = technologyScoreRepository.findByUserAndTechnology(user, tech)
                .orElseGet(() -> {
                    TechnologyScore newTs = new TechnologyScore();
                    newTs.setUser(user);
                    newTs.setTechnology(tech);
                    newTs.setTotalScore(0);
                    return newTs;
                });
        Integer currentScore = ts.getTotalScore();
        if (currentScore == null) {
            currentScore = 0;
        }
        ts.setTotalScore(currentScore + scoreToAdd);
        technologyScoreRepository.save(ts);
    }
    @Override
    public boolean isLevelUnlocked(User user, Long technologyId, Integer level) {
        if (level == null || level <= 1)
            return true;
        Technology tech = technologyRepository.findById(technologyId)
                .orElseThrow(() -> new RuntimeException("Technology not found"));
        return userLevelProgressRepository.findByUserAndTechnology(user, tech)
                .map(p -> p.getHighestLevelReached() >= level)
                .orElse(false);
    }
    @Override
    public java.util.Map<Long, Integer> getUserLevelProgress(User user) {
        return userLevelProgressRepository.findByUser(user).stream()
                .collect(java.util.stream.Collectors.toMap(
                        p -> p.getTechnology().getId(),
                        UserLevelProgress::getHighestLevelReached
                ));
    }
    private void updateUserLevelProgress(User user, Technology tech, Integer levelCompleted) {
        if (user == null || tech == null || levelCompleted == null)
            return;
        UserLevelProgress progress = userLevelProgressRepository.findByUserAndTechnology(user, tech)
                .orElseGet(() -> {
                    UserLevelProgress newProgress = new UserLevelProgress();
                    newProgress.setUser(user);
                    newProgress.setTechnology(tech);
                    newProgress.setHighestLevelReached(1);
                    return newProgress;
                });
        Integer currentHighest = progress.getHighestLevelReached();
        if (currentHighest == null) {
            currentHighest = 1;
        }
        if (levelCompleted.equals(currentHighest)) {
            boolean quizPassed = quizAttemptRepository.existsByUserAndTechnologyAndLevelAndPassedTrue(user, tech, levelCompleted);
            boolean codingPassed = codingSubmissionRepository.existsByUserAndProblem_TechnologyAndProblem_LevelAndResult(user, tech, levelCompleted, "PASS");
            TechnologyScore ts = technologyScoreRepository.findByUserAndTechnology(user, tech).orElse(null);
            int currentScore = (ts != null) ? ts.getTotalScore() : 0;
            boolean canUnlock = false;
            if (levelCompleted == 1) {
                boolean examPassed = examAttemptRepository.existsByUserAndTechnologyAndPassedTrue(user, tech);
                if (quizPassed && codingPassed && examPassed && currentScore >= 6405) {
                    canUnlock = true;
                }
            } else if (levelCompleted == 2) {
                if (quizPassed && codingPassed && currentScore >= 3990) {
                    canUnlock = true;
                }
            } else if (levelCompleted == 3) {
                if (quizPassed && codingPassed && currentScore >= 3990) {
                    canUnlock = true;
                }
            }
            if (canUnlock) {
                progress.setHighestLevelReached(levelCompleted + 1);
                progress.setUpdatedAt(LocalDateTime.now());
                userLevelProgressRepository.save(progress);
            }
        }
    }
    private User getCurrentUser() {
        org.springframework.security.core.Authentication auth = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new RuntimeException("User not authenticated");
        }
        String email = auth.getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
    private void seedTechnologyCoding(String techName, List<SeedCodingProblem> seeds) {
        technologyRepository.findByName(techName).ifPresent(tech -> {
            List<CodingProblem> existing = codingProblemRepository.findByTechnology(tech);
            Set<String> existingTitles = existing.stream()
                    .map(CodingProblem::getTitle)
                    .collect(Collectors.toSet());
            for (SeedCodingProblem seed : seeds) {
                if (existingTitles.contains(seed.title))
                    continue;
                CodingProblem p = new CodingProblem();
                p.setTechnology(tech);
                p.setTitle(seed.title);
                p.setDescription(seed.description);
                p.setBaseCode(seed.code);
                p.setOptionA(seed.a);
                p.setOptionB(seed.b);
                p.setOptionC(seed.c);
                p.setOptionD(seed.d);
                p.setCorrectAnswer(seed.correct);
                p.setPoints(seed.points);
                p.setLevel(seed.level);
                codingProblemRepository.save(p);
                existingTitles.add(seed.title);
            }
        });
    }
    private List<SeedCodingProblem> javaCodingSeeds() {
        return List.of(
            new SeedCodingProblem("Inheritance & Constructors", "What is the output of the following Java code?", 
                "class A { A() { System.out.print(\"A\"); } }\nclass B extends A { B() { System.out.print(\"B\"); } }\npublic class Test { public static void main(String[] args) { new B(); } }",
                "AB", "BA", "A", "B", "A", 50, 1),
            new SeedCodingProblem("Static & Initialization", "What is the output?",
                "public class Test {\n  static { System.out.print(\"S\"); }\n  { System.out.print(\"I\"); }\n  Test() { System.out.print(\"C\"); }\n  public static void main(String[] args) { new Test(); }\n}",
                "SIC", "SCI", "SIC", "CSI", "A", 50, 1),
            new SeedCodingProblem("String & Equals", "Predict the output of the comparison.",
                "String s1 = \"Java\";\nString s2 = new String(\"Java\");\nSystem.out.print((s1 == s2) + \" \" + s1.equals(s2));",
                "false true", "true true", "true false", "false false", "A", 50, 1),
            new SeedCodingProblem("Stream API filter-map", "What does this stream operation produce?",
                "List<Integer> list = List.of(1, 2, 3, 4);\nSystem.out.println(list.stream().filter(x -> x % 2 == 0).map(x -> x * x).count());",
                "2", "4", "16", "1", "A", 50, 1),
            new SeedCodingProblem("Exception Propagation", "What is printed in the catch block?",
                "try { int x = 10/0; } catch(ArithmeticException e) { System.out.print(\"A\"); } catch(Exception e) { System.out.print(\"E\"); } finally { System.out.print(\"F\"); }",
                "AF", "AEF", "EF", "A", "A", 50, 1),
            new SeedCodingProblem("Thread.start() vs run()", "What is the output sequence?",
                "Thread t1 = new Thread(() -> System.out.print(\"T\"));\nt1.run(); System.out.print(\"M\");",
                "TM", "MT", "T", "Error", "A", 50, 1),
            new SeedCodingProblem("Overloading & Null", "Which method is called?",
                "public class Test {\n  static void m(Object o) { System.out.print(\"O\"); }\n  static void m(String s) { System.out.print(\"S\"); }\n  public static void main(String[] args) { m(null); }\n}",
                "S", "O", "Error", "None", "A", 50, 1),
            new SeedCodingProblem("Try-with-resources", "What is the output when multiple resources are closed?",
                "class R implements AutoCloseable { String n; R(String n){this.n=n;} public void close(){System.out.print(n);} }\npublic class Test { public static void main(String[] args) { try(R r1=new R(\"1\"); R r2=new R(\"2\")){} } }",
                "21", "12", "1", "2", "A", 50, 1),
            new SeedCodingProblem("Varargs Overloading", "Which method is preferred?",
                "public class Test {\n  static void m(int... x) { System.out.print(\"V\"); }\n  static void m(int x, int y) { System.out.print(\"F\"); }\n  public static void main(String[] args) { m(1, 2); }\n}",
                "F", "V", "Error", "Both", "A", 50, 1),
            new SeedCodingProblem("Finalize & GC", "Will the message be printed?",
                "public class Test {\n  protected void finalize() { System.out.print(\"F\"); }\n  public static void main(String[] args) { new Test(); System.gc(); }\n}",
                "Maybe F", "Always F", "Never F", "Error", "A", 50, 1),
            new SeedCodingProblem("Inner Class Scope", "Accessing variable from inner class.",
                "public class Test {\n  int x = 10;\n  class Inner { int x = 20; void m() { System.out.print(x); } }\n  public static void main(String[] args) { new Test().new Inner().m(); }\n}",
                "20", "10", "Error", "30", "A", 50, 1),
            new SeedCodingProblem("Enum Values", "Predict the result.",
                "enum E { A, B; E() { System.out.print(\"1\"); } }\npublic class Test { public static void main(String[] args) { E e = E.A; } }",
                "11", "1", "A", "Error", "A", 50, 1),
            new SeedCodingProblem("Optional API", "Handling empty optional.",
                "Optional<String> o = Optional.empty();\nSystem.out.print(o.orElseGet(() -> \"A\") + o.orElse(\"B\"));",
                "AB", "AA", "BB", "Error", "A", 50, 1),
            new SeedCodingProblem("CompletableFuture", "What is printed?",
                "CompletableFuture.supplyAsync(() -> \"H\").thenAccept(System.out.print);\nThread.sleep(100);",
                "H", "None", "Error", "Async", "A", 50, 1),
            new SeedCodingProblem("Generics Runtime", "Predict the result.",
                "List<String> l1 = new ArrayList<>();\nList<Integer> l2 = new ArrayList<>();\nSystem.out.print(l1.getClass() == l2.getClass());",
                "true", "false", "Error", "null", "A", 50, 1),
            new SeedCodingProblem("AtomicInteger", "Predict the value after increment.",
                "AtomicInteger i = new AtomicInteger(0);\ni.incrementAndGet();\nSystem.out.print(i.getAndIncrement());",
                "1", "2", "0", "3", "A", 50, 1),
            new SeedCodingProblem("Map ComputeIfAbsent", "Predict the map value.",
                "Map<String, Integer> map = new HashMap<>();\nmap.computeIfAbsent(\"A\", k -> 1);\nmap.computeIfAbsent(\"A\", k -> 2);\nSystem.out.print(map.get(\"A\"));",
                "1", "2", "3", "Error", "A", 50, 1),
            new SeedCodingProblem("Functional Interface", "Predict the output of lambda.",
                "BinaryOperator<Integer> op = (a, b) -> a + b;\nSystem.out.print(op.apply(5, 10));",
                "15", "510", "Error", "null", "A", 50, 1),
            new SeedCodingProblem("Method Reference", "Predict the result.",
                "List<String> list = Arrays.asList(\"A\", \"B\");\nlist.forEach(System.out::print);",
                "AB", "A B", "BA", "Error", "A", 50, 1),
            new SeedCodingProblem("Switch Pattern Matching (Java 17+)", "Predict the case.",
                "Object obj = \"hi\";\nString res = switch(obj) { case String s -> \"S\"; case Integer i -> \"I\"; default -> \"D\"; };\nSystem.out.print(res);",
                "S", "I", "D", "Error", "A", 50, 3),
            new SeedCodingProblem("Record Class (Java 14+)", "Predict the output.",
                "record Point(int x, int y) {}\nPoint p = new Point(1, 2);\nSystem.out.print(p.x());",
                "1", "2", "p.x", "Error", "A", 50, 2),
            new SeedCodingProblem("Sealed Interfaces", "Predict validity.",
                "sealed interface I permits C {}\nfinal class C implements I {}\npublic class Test { public static void main(String[] args) { System.out.print(\"V\"); } }",
                "V", "Error", "Compile error", "None", "A", 50, 3),
            new SeedCodingProblem("Reflection API", "Predict private field access.",
                "Field f = Test.class.getDeclaredField(\"x\");\nf.setAccessible(true);\nSystem.out.print(f.getName());",
                "x", "Error", "Private", "None", "A", 50, 3),
            new SeedCodingProblem("ArrayStoreException", "Predict the runtime result.",
                "Object[] arr = new String[5];\narr[0] = 10;",
                "ArrayStoreException", "Success", "Compile Error", "None", "A", 50, 3),
            new SeedCodingProblem("Collections.unmodifiableList", "Predict modification result.",
                "List<Integer> list = new ArrayList<>();\nList<Integer> ul = Collections.unmodifiableList(list);\nul.add(1);",
                "UnsupportedOperationException", "Success", "Compile Error", "None", "A", 50, 2),
            new SeedCodingProblem("PriorityQueue Order", "Predict the first polled element.",
                "PriorityQueue<Integer> pq = new PriorityQueue<>();\npq.add(10); pq.add(5); pq.add(15);\nSystem.out.print(pq.poll());",
                "5", "10", "15", "Error", "A", 50, 2),
            new SeedCodingProblem("ReentrantLock", "Predict the lock status.",
                "ReentrantLock lock = new ReentrantLock();\nlock.lock(); System.out.print(lock.isHeldByCurrentThread());",
                "true", "false", "Error", "null", "A", 50, 3),
            new SeedCodingProblem("ForkJoin Framework", "Predict common pool parallelism.",
                "System.out.print(ForkJoinPool.commonPool().getParallelism() > 0);",
                "true", "false", "Error", "1", "A", 50, 3),
            new SeedCodingProblem("Local Variable Type Inference (var)", "Predict validity.",
                "var x = 10;\nSystem.out.print(x);",
                "10", "Error", "hi", "None", "A", 50, 1),
            new SeedCodingProblem("Interface Default Methods", "Predict priority.",
                "interface I { default void m() { System.out.print(\"I\"); } }\nclass C implements I { public void m() { System.out.print(\"C\"); } }\npublic class Test { public static void main(String[] args) { new C().m(); } }",
                "C", "I", "Error", "Both", "A", 50, 2)
        );
    }
    private List<SeedCodingProblem> sqlCodingSeeds() {
        return List.of(
            new SeedCodingProblem("Inner Join Result", "Predict the number of rows returned.",
                "Table A (id): 1, 2, 2\nTable B (id): 2, 2, 3\nSELECT * FROM A INNER JOIN B ON A.id = B.id;",
                "4", "2", "3", "6", "A", 50, 1),
            new SeedCodingProblem("Left Join Nulls", "What is the output for missing matches?",
                "Table U (id, name): 1:'A', 2:'B'\nTable P (uid, val): 1:10\nSELECT name, val FROM U LEFT JOIN P ON U.id = P.uid;",
                "A:10, B:NULL", "A:10, B:0", "A:10", "Error", "A", 50, 1),
            new SeedCodingProblem("Group By Having", "Predict the filtered groups.",
                "Table S (id, score): 1:80, 2:90, 3:70\nSELECT COUNT(*) FROM S GROUP BY id HAVING AVG(score) > 75;",
                "2", "3", "1", "0", "A", 50, 1),
            new SeedCodingProblem("Coalesce Logic", "What is the result of this expression?",
                "SELECT COALESCE(NULL, NULL, 'Third', 'Fourth');",
                "Third", "Fourth", "NULL", "Error", "A", 50, 1),
            new SeedCodingProblem("Union vs Union All", "Predict the count of records.",
                "Table X: 1, 2\nTable Y: 2, 3\nSELECT id FROM X UNION SELECT id FROM Y;",
                "3", "4", "2", "Error", "A", 50, 1),
            new SeedCodingProblem("Subquery In clause", "Predict which records are returned.",
                "Table T: 1, 2, 3\nSELECT id FROM T WHERE id IN (SELECT id FROM T WHERE id > 1);",
                "2, 3", "1, 2, 3", "1", "None", "A", 50, 1),
            new SeedCodingProblem("Case Statement", "Predict the transform result.",
                "SELECT CASE WHEN 10 > 20 THEN 'A' ELSE 'B' END;",
                "B", "A", "NULL", "Error", "A", 50, 1),
            new SeedCodingProblem("Distinct & Nulls", "How many rows are returned?",
                "Table T (val): 1, 1, NULL, NULL\nSELECT DISTINCT val FROM T;",
                "2", "1", "4", "Error", "A", 50, 1),
            new SeedCodingProblem("Window Function ROW_NUMBER", "Predict the generated rank.",
                "Table T (id): 10, 20, 30\nSELECT id, ROW_NUMBER() OVER(ORDER BY id DESC) as rn FROM T;",
                "30:1, 20:2, 10:3", "10:1, 20:2, 30:3", "Error", "None", "A", 50, 1),
            new SeedCodingProblem("Like Pattern Matching", "Which pattern matches 'Database'?",
                "SELECT 'Database' LIKE 'D%b_se';",
                "True", "False", "Error", "NULL", "A", 50, 1),
            new SeedCodingProblem("Self Join Logic", "Predict the output of matching rows within same table.",
                "Table E (id, mid): 1:NULL, 2:1, 3:1\nSELECT COUNT(*) FROM E e1 JOIN E e2 ON e1.id = e2.mid;",
                "2", "3", "1", "0", "A", 50, 1),
            new SeedCodingProblem("Char vs Varchar", "Predict the length comparison.",
                "CREATE TABLE T (c CHAR(5), v VARCHAR(5));\nINSERT INTO T VALUES ('A', 'A');\nSELECT LENGTH(c), LENGTH(v) FROM T;",
                "5, 1", "1, 1", "5, 5", "Error", "A", 50, 1),
            new SeedCodingProblem("Delete vs Truncate", "What happens to the ID sequence?",
                "TRUNCATE TABLE T; vs DELETE FROM T;",
                "Truncate resets ID sequence", "Delete resets ID sequence", "Both reset", "None reset", "A", 50, 1),
            new SeedCodingProblem("Cross Join Count", "Table A: 3 rows, Table B: 4 rows. Count result?",
                "SELECT * FROM A CROSS JOIN B;",
                "12", "7", "1", "Error", "A", 50, 1),
            new SeedCodingProblem("Order By Multiple", "Predict the primary sort.",
                "Data: (2,A), (1,B), (1,A)\nSELECT * FROM T ORDER BY 1, 2;",
                "(1,A), (1,B), (2,A)", "(1,B), (1,A), (2,A)", "Error", "None", "A", 50, 1),
            new SeedCodingProblem("Aggregation on Nulls", "What is SUM(val)?",
                "Table T (val): 10, NULL, 20\nSELECT SUM(val) FROM T;",
                "30", "NULL", "Error", "0", "A", 50, 1),
            new SeedCodingProblem("Date Extraction", "Predict the month from '2023-05-15'.",
                "SELECT EXTRACT(MONTH FROM '2023-05-15');",
                "5", "15", "2023", "Error", "A", 50, 1),
            new SeedCodingProblem("View behavior", "Does updating a view update underlying table?",
                "CREATE VIEW V AS SELECT * FROM T;\nUPDATE V SET val=1 WHERE id=1;",
                "Yes", "No", "Error", "Only if indexed", "A", 50, 2),
            new SeedCodingProblem("Exists vs In", "Performance with large subquery.",
                "SELECT * FROM T WHERE EXISTS (SELECT 1 FROM U WHERE U.id = T.id);",
                "Generally faster than IN for large sets", "Same as IN", "Slower than IN", "Error", "A", 50, 3),
            new SeedCodingProblem("Full Outer Join", "Predict total row count.",
                "A: 1,2 | B: 2,3\nSELECT * FROM A FULL OUTER JOIN B ON A.id = B.id;",
                "3", "4", "2", "Error", "A", 50, 3),
            new SeedCodingProblem("Intersect logic", "Predict common records.",
                "A: 1,2 | B: 2,3\nSELECT id FROM A INTERSECT SELECT id FROM B;",
                "2", "1, 2, 3", "None", "Error", "A", 50, 1),
            new SeedCodingProblem("Except/Minus logic", "Predict distinct difference.",
                "A: 1,2 | B: 2,3 | SELECT id FROM A EXCEPT SELECT id FROM B;",
                "1", "2", "3", "None", "A", 50, 2),
            new SeedCodingProblem("PrimaryKey constraint", "Can a Primary Key be NULL?",
                "ALTER TABLE T ADD PRIMARY KEY (id);",
                "Never", "Yes, if unique", "Yes, if first", "Error", "A", 50, 1),
            new SeedCodingProblem("Check Constraint", "Predict error on insert.",
                "ALTER TABLE T ADD CHECK (age > 18);\nINSERT INTO T (age) VALUES (15);",
                "Constraint Violation Error", "Success", "NULL", "None", "A", 50, 2),
            new SeedCodingProblem("Default values", "What is inserted if omitted?",
                "CREATE TABLE T (id INT, status VARCHAR(10) DEFAULT 'Active');\nINSERT INTO T (id) VALUES (1);",
                "1, 'Active'", "1, NULL", "Error", "1, ''", "A", 50, 1),
            new SeedCodingProblem("Unique constraint Nulls", "Can multiple rows have NULL in Unique column?",
                "Table T (email UNIQUE): NULL, NULL",
                "Yes (usually)", "No", "Depends on DB", "Error", "A", 50, 3),
            new SeedCodingProblem("Transaction Rollback", "What is the final state?",
                "BEGIN; INSERT INTO T VALUES (1); ROLLBACK; SELECT COUNT(*) FROM T;",
                "0", "1", "Error", "None", "A", 50, 2),
            new SeedCodingProblem("Stored Procedure call", "Correct syntax to execute.",
                "EXEC sp_GetData;",
                "Correct in SQL Server", "Correct in MySQL", "Correct in Oracle", "None", "A", 50, 2),
            new SeedCodingProblem("Index performance", "Which query is SARGable?",
                "SELECT * FROM T WHERE col = 5;",
                "col = 5", "YEAR(col) = 2023", "col + 1 = 10", "None", "A", 50, 3),
            new SeedCodingProblem("Group concat function", "Predict result for 'A', 'B' in group.",
                "SELECT GROUP_CONCAT(name) FROM T;",
                "A,B", "AB", "Error", "None", "A", 50, 2)
        );
    }
    private List<SeedCodingProblem> htmlCodingSeeds() {
        return List.of(
            new SeedCodingProblem("Nesting Validity", "Is this HTML structure valid?",
                "<p><div>Test</div></p>",
                "No (p cannot contain div)", "Yes", "Depends on CSS", "None", "A", 50, 2),
            new SeedCodingProblem("Anchor Tag Attributes", "Predict the behavior.",
                "<a href='#' target='_blank'>Link</a>",
                "Opens in new tab/window", "Opens in same tab", "Downloads file", "Error", "A", 50, 1),
            new SeedCodingProblem("List Type markers", "Which tag is used for bullet points?",
                "<ul><li>Item</li></ul>",
                "Bullets", "Numbers", "Letters", "None", "A", 50, 1),
            new SeedCodingProblem("Self-Closing Tags", "Select the valid self-closing tag.",
                "Code: <br>", "<br>", "<p>", "<div>", "<a>", "A", 50, 1),
            new SeedCodingProblem("Alt Attribute Purpose", "What is the role of 'alt' in <img>?",
                "<img src='x' alt='y'>", "Accessibility & Error fallback", "Tooltip text", "Image title", "None", "A", 50, 1),
            new SeedCodingProblem("Input type Email", "Predict browser validation behavior.",
                "<input type='email'>",
                "Checks for @ symbol", "Restricts any char", "No validation", "Error", "A", 50, 2),
            new SeedCodingProblem("Form Method POST", "How is data sent?",
                "<form method='POST'>",
                "In HTTP request body", "In URL parameters", "Encrypted automatically", "None", "A", 50, 1),
            new SeedCodingProblem("Iframe Security", "Which attribute restricts iframe actions?",
                "<iframe sandbox></iframe>",
                "sandbox", "restrict", "secure", "None", "A", 50, 1),
            new SeedCodingProblem("Data Attributes", "Correct syntax for custom data.",
                "<div data-user-id='1'></div>",
                "data-*", "user-*", "id-*", "None", "A", 50, 1),
            new SeedCodingProblem("Meta Viewport", "Purpose of initial-scale=1.",
                "<meta name='viewport' content='width=device-width, initial-scale=1'>",
                "Sets default zoom to 100%", "Disables zoom", "Sets width to 1000px", "None", "A", 50, 1),
            new SeedCodingProblem("Semantic Main Tag", "How many <main> tags per page?",
                "<main id='content'></main>",
                "Exactly one", "Multiple allowed", "Zero", "None", "A", 50, 1),
            new SeedCodingProblem("Button type Submit", "What is the default type inside a form?",
                "<button>Go</button>",
                "submit", "button", "reset", "cancel", "A", 50, 1),
            new SeedCodingProblem("Table Row/Cell", "Which tag defines a data cell?",
                "<td>Value</td>",
                "<td>", "<th>", "<tr>", "<tc>", "A", 50, 1),
            new SeedCodingProblem("Description List", "Correct tag for term definition.",
                "<dl><dt>Term</dt><dd>Definition</dd></dl>",
                "<dd>", "<dt>", "<dl>", "<li>", "A", 50, 1),
            new SeedCodingProblem("Progress Bar", "Correct tag for progress.",
                "<progress value='50' max='100'></progress>",
                "<progress>", "<meter>", "<range>", "None", "A", 50, 1),
            new SeedCodingProblem("Details & Summary", "Wait is the default state?",
                "<details><summary>Label</summary>Text</details>",
                "Collapsed", "Expanded", "Hidden", "Error", "A", 50, 3),
            new SeedCodingProblem("Script Async vs Defer", "Which executes after DOM is parsed?",
                "<script defer src='...'></script>",
                "defer", "async", "Both", "None", "A", 50, 3),
            new SeedCodingProblem("Style Tag Location", "Which of these is a valid location for <style>?",
                "<style> definition", "Inside <head>", "Inside <body>", "Both", "None", "A", 50, 1),
            new SeedCodingProblem("Favicon type", "Correct rel value.",
                "<link rel='icon' type='image/x-icon' href='...'>",
                "icon", "favicon", "shortcut", "None", "A", 50, 2),
            new SeedCodingProblem("Audio controls", "How to show audio player controls?",
                "<audio controls></audio>",
                "controls attribute", "play=true", "ui=show", "None", "A", 50, 2),
            new SeedCodingProblem("Nav Tag Role", "Correct ARIA role for <nav>?",
                "<nav role='navigation'></nav>",
                "navigation", "menu", "search", "None", "A", 50, 3),
            new SeedCodingProblem("Section vs Article", "Which is better for a blog post?",
                "<article>Blog Post</article>",
                "<article>", "<section>", "<div>", "<aside>", "A", 50, 2),
            new SeedCodingProblem("Label For attribute", "Connect to input with id='user'.",
                "<label for='user'>Name</label>",
                "for='user'", "id='user'", "name='user'", "None", "A", 50, 2),
            new SeedCodingProblem("FieldSet Legend", "Purpose of <legend> tag.",
                "<fieldset><legend>Title</legend></fieldset>",
                "Caption for fieldset", "Button for fieldset", "Error text", "None", "A", 50, 2),
            new SeedCodingProblem("Select Multiple", "How to allow multiple selections?",
                "<select multiple></select>",
                "multiple attribute", "multi=true", "rows=5", "None", "A", 50, 1),
            new SeedCodingProblem("Textarea rows/cols", "How to set initial size?",
                "<textarea rows='5' cols='30'></textarea>",
                "rows and cols", "width and height", "size", "None", "A", 50, 1),
            new SeedCodingProblem("Canvas API", "Is canvas for vector or raster graphics?",
                "<canvas></canvas>",
                "Raster (pixel-based)", "Vector", "Both", "None", "A", 50, 3),
            new SeedCodingProblem("SVG Embedding", "Correct way to use inline SVG.",
                "<svg>...</svg>",
                "Directly in HTML", "Inside <img>", "Only via iframe", "None", "A", 50, 3),
            new SeedCodingProblem("Tabindex Focus", "How to make a div focusable?",
                "<div tabindex='0'></div>",
                "tabindex='0'", "focus=true", "role='button'", "None", "A", 50, 3),
            new SeedCodingProblem("Hidden Input", "Does visibility:hidden remove it from form submission?",
                "<input type='hidden' value='secret'>",
                "No, it is still submitted", "Yes, it is excluded", "Depends on Method", "Error", "A", 50, 2)
        );
    }
    private List<SeedCodingProblem> cssCodingSeeds() {
        return List.of(
            new SeedCodingProblem("Specificity Calculation", "Which selector has higher specificity?",
                ".class1 { color: red; }\n#id1 { color: blue; }\ndiv { color: green; }",
                "#id1", ".class1", "div", "All same", "A", 50, 1),
            new SeedCodingProblem("Box Model sizing", "What is the total width if box-sizing is border-box?",
                "div { width: 100px; padding: 10px; border: 5px solid; }",
                "100px", "130px", "115px", "110px", "A", 50, 2),
            new SeedCodingProblem("Flexbox centering", "Which property centers along main axis?",
                "display: flex; justify-content: center;",
                "justify-content", "align-items", "align-content", "center", "A", 50, 1),
            new SeedCodingProblem("Display None vs Hidden", "Which one removes the element from document flow?",
                "display: none; vs visibility: hidden;",
                "display: none", "visibility: hidden", "Both", "None", "A", 50, 1),
            new SeedCodingProblem("Position Absolute", "Relative to what if no relative parent?",
                "position: absolute;",
                "Viewport / HTML", "Parent div", "Closest neighbor", "None", "A", 50, 1),
            new SeedCodingProblem("Z-Index Context", "Does z-index work on static elements?",
                "position: static; z-index: 999;",
                "No", "Yes", "Depends on stack", "None", "A", 50, 1),
            new SeedCodingProblem("Grid Fraction Unit", "Meaning of 1fr in grid-template-columns.",
                "grid-template-columns: 1fr 2fr;",
                "Fraction of available space", "Fixed width", "1 pixel", "None", "A", 50, 1),
            new SeedCodingProblem("REM vs EM", "Difference between rem and em.",
                "font-size: 2rem;",
                "rem is root-based, em is parent-based", "rem is fixed, em is fluid", "Same", "None", "A", 50, 1),
            new SeedCodingProblem("CSS Variables", "Valid syntax for variable usage.",
                "color: var(--primary-color);",
                "var(--name)", "$name", "@name", "None", "A", 50, 1),
            new SeedCodingProblem("Pseudo-elements", "Selector for first line of text.",
                "p::first-line { ... }",
                "::first-line", ":first-line", "::line-1", "None", "A", 50, 1),
            new SeedCodingProblem("Animations Keyframes", "Correct syntax to define animation.",
                "@keyframes slide { from { left: 0; } to { left: 100px; } }",
                "@keyframes", "@animation", "@slide", "None", "A", 50, 1),
            new SeedCodingProblem("Transform Rotate", "Which axis does rotate(45deg) use by default?",
                "transform: rotate(45deg);",
                "Z-axis (2D center)", "X-axis", "Y-axis", "None", "A", 50, 1),
            new SeedCodingProblem("Object-fit Cover", "Behavior on <img> tag.",
                "img { width: 100%; height: 200px; object-fit: cover; }",
                "Scales & crops to fill", "Stretches to fit", "Shows full image with borders", "None", "A", 50, 1),
            new SeedCodingProblem("Calc Function", "Valid usage of calc().",
                "width: calc(100% - 20px);",
                "calc(100% - 20px)", "calc(100%-20px)", "calc(100 - 20)", "None", "A", 50, 1),
            new SeedCodingProblem("Media Queries", "Selector for mobile first design.",
                "@media (min-width: 768px)",
                "min-width", "max-width", "device-width", "None", "A", 50, 1),
            new SeedCodingProblem("Box-shadow parameters", "What is the 3rd numerical value?",
                "box-shadow: 10px 10px 5px #000;",
                "Blur radius", "Spread radius", "Horizontal offset", "Vertical offset", "A", 50, 2),
            new SeedCodingProblem("Border-radius Circle", "Value to make a square a circle.",
                "border-radius: 50%;",
                "50%", "100%", "circle", "None", "A", 50, 1),
            new SeedCodingProblem("Opacity vs RGBA", "Does opacity affect child elements?",
                "opacity: 0.5;",
                "Yes, children become transparent", "No", "Only text", "None", "A", 50, 3),
            new SeedCodingProblem("Attribute Selectors", "Select input with type='text'.",
                "input[type='text']",
                "input[type='text']", "input(type='text')", "input.text", "None", "A", 50, 2),
            new SeedCodingProblem("Overflow Auto", "Behavior when content is larger than container.",
                "overflow: auto;",
                "Shows scrollbar only if needed", "Always shows scrollbar", "Hides content", "None", "A", 50, 1),
            new SeedCodingProblem("List-style-type", "Remove default record bullets.",
                "list-style-type: none;",
                "none", "hidden", "0", "None", "A", 50, 1),
            new SeedCodingProblem("Pointer-events None", "Behavior on click.",
                "pointer-events: none;",
                "Click passes through", "Click is blocked", "Disabled state", "None", "A", 50, 3),
            new SeedCodingProblem("User-select None", "Effect on UI.",
                "user-select: none;",
                "Prevents text selection", "Prevents click", "Prevents hover", "None", "A", 50, 2),
            new SeedCodingProblem("Backdrop-filter", "Apply blur to background through element.",
                "backdrop-filter: blur(5px);",
                "backdrop-filter", "background-filter", "blur-bg", "None", "A", 50, 3),
            new SeedCodingProblem("Aspect-ratio Property", "Fix ratio without height.",
                "aspect-ratio: 16 / 9;",
                "aspect-ratio", "ratio", "dim", "None", "A", 50, 3),
            new SeedCodingProblem("Container Queries", "Relative to parent container size.",
                "@container (min-width: 400px)",
                "@container", "@media-parent", "@query", "None", "A", 50, 3),
            new SeedCodingProblem("Inherit Keyword", "Force value from parent.",
                "color: inherit;",
                "inherit", "parent", "from", "None", "A", 50, 2),
            new SeedCodingProblem("Important Flag", "Syntax to override specificity.",
                "color: red !important;",
                "!important", "important!", "@force", "None", "A", 50, 1),
            new SeedCodingProblem("Gradient Linear", "Which direction is 90deg?",
                "background: linear-gradient(90deg, red, blue);",
                "To the right", "To the left", "To bottom", "To top", "A", 50, 2),
            new SeedCodingProblem("Font-weight Bolder", "Is bolder a specific weight?",
                "font-weight: bolder;",
                "Relative to parent", "Same as 700", "Same as bold", "None", "A", 50, 3)
        );
    }
    private List<SeedCodingProblem> jsCodingSeeds() {
        return List.of(
            new SeedCodingProblem("Closure Scope", "Predict the output of the closer.",
                "function x(){ var a = 7; function y(){ console.log(a); } return y; } var z = x(); z();",
                "7", "undefined", "null", "Error", "A", 50, 1),
            new SeedCodingProblem("Hoisting behavior", "Predict value before declaration.",
                "console.log(a); var a = 10;",
                "undefined", "10", "Error", "ReferenceError", "A", 50, 1),
            new SeedCodingProblem("Temporal Dead Zone", "Predict let hoisting.",
                "console.log(b); let b = 20;",
                "ReferenceError", "undefined", "20", "Error", "A", 50, 1),
            new SeedCodingProblem("This keyword arrow function", "Predict lexical this.",
                "const obj = { val: 10, print: () => console.log(this.val) }; obj.print();",
                "undefined (or global)", "10", "Error", "null", "A", 50, 1),
            new SeedCodingProblem("Equality vs Identity", "Predict the result.",
                "0 == false",
                "true false", "true true", "false false", "false true", "A", 50, 1),
            new SeedCodingProblem("Array Map returning", "Predict result array length.",
                "const a = [1, 2, 3]; const b = a.map(x => { if(x>1) return x; });",
                "[undefined, 2, 3]", "[2, 3]", "[1, 2, 3]", "Error", "A", 50, 1),
            new SeedCodingProblem("Promises Chaining", "Predict the final value.",
                "Promise.resolve(5).then(x => x + 1).then(x => { throw x; }).catch(x => x + 10);",
                "16", "6", "Error", "5", "A", 50, 1),
            new SeedCodingProblem("Async Await sequence", "Predict log order.",
                "console.log(1); (async() => { await null; console.log(4); })(); console.log(3);",
                "1 3 4", "1 4 3", "4 1 3", "None", "A", 50, 1),
            new SeedCodingProblem("Set Object unique", "Predict set size.",
                "const s = new Set(); s.add(1); s.add('1'); s.add({a:1}); s.add({a:1});",
                "4", "2", "3", "Error", "A", 50, 1),
            new SeedCodingProblem("Spread Operator Objects", "Predict merged object.",
                "const o1 = {a:1, b:2}; const o2 = {...o1, b:3}; console.log(o2.b);",
                "3", "2", "1", "Error", "A", 50, 1),
            new SeedCodingProblem("Destructuring deep", "Predict extract value.",
                "const user = { details: { name: 'A' } }; const { details: { name } } = user;",
                "A", "details", "undefined", "Error", "A", 50, 1),
            new SeedCodingProblem("Typeof Null", "What is the return value?",
                "console.log(typeof null);",
                "object", "null", "undefined", "None", "A", 50, 1),
            new SeedCodingProblem("NaN comparison", "Is NaN equal to NaN?",
                "console.log(NaN === NaN);",
                "false", "true", "Error", "undefined", "A", 50, 1),
            new SeedCodingProblem("Strict Mode", "Effect of assigning to undeclared var.",
                "'use strict'; x = 10;",
                "ReferenceError", "Success", "undefined", "Error", "A", 50, 1),
            new SeedCodingProblem("Event Loop", "Timeout vs Promise microtask.",
                "setTimeout(() => console.log(1), 0); Promise.resolve().then(() => console.log(2)); console.log(3);",
                "3 2 1", "3 1 2", "1 2 3", "2 3 1", "A", 50, 1),
            new SeedCodingProblem("Call Apply Bind", "Which one returns a function?",
                "const f = obj.m.bind(obj);",
                "bind", "call", "apply", "None", "A", 50, 1),
            new SeedCodingProblem("Array Reduce", "Predict sum with initial value.",
                "[1, 2].reduce((acc, curr) => acc + curr, 10);",
                "13", "3", "10", "Error", "A", 50, 1),
            new SeedCodingProblem("Object.freeze vs Seal", "Can you add new property to frozen object?",
                "Object.freeze(obj); obj.newVal = 1;",
                "No", "Yes", "Only in non-strict", "Error", "A", 50, 3),
            new SeedCodingProblem("Logical OR Assignment", "Predict result for x ||= 10.",
                "let x = 0; x ||= 10;",
                "10", "0", "false", "Error", "A", 50, 3),
            new SeedCodingProblem("Optional Chaining", "Predict result for null access.",
                "const o = null; console.log(o?.name);",
                "undefined", "null", "Error", "ReferenceError", "A", 50, 2),
            new SeedCodingProblem("String Template Literals", "Predict computed expression.",
                "const x = 5; console.log(`Val: ${x + 5}`);",
                "Val: 10", "Val: 55", "Val: ${x+5}", "Error", "A", 50, 1),
            new SeedCodingProblem("Generator Functions", "Predict output of next().",
                "function* g(){ yield 1; } const it = g(); console.log(it.next().value);",
                "1", "undefined", "null", "Error", "A", 50, 3),
            new SeedCodingProblem("Proxy Object", "Trap for get operation.",
                "const p = new Proxy({}, { get: () => 42 }); console.log(p.any);",
                "42", "undefined", "null", "Error", "A", 50, 3),
            new SeedCodingProblem("IIFE", "Predict the self-execution.",
                "(function(){ console.log(1); })();",
                "1", "None", "Error", "undefined", "A", 50, 1),
            new SeedCodingProblem("JSON Parse result", "Predict type of parsed JSON.",
                "typeof JSON.parse('{\"a\":1}');",
                "object", "string", "JSON", "Error", "A", 50, 1),
            new SeedCodingProblem("Default Parameters", "Predict result for undefined arg.",
                "function m(x=10){ return x; } m(undefined);",
                "10", "null", "Error", "undefined", "A", 50, 2),
            new SeedCodingProblem("Symbol Uniqueness", "Predict result of Symbol comparison.",
                "Symbol('A') === Symbol('A')", "false", "true", "Error", "null", "A", 50, 3),
            new SeedCodingProblem("Array Sort Default", "Predict sort order of [1, 10, 2].",
                "[1, 10, 2].sort();",
                "[1, 10, 2]", "[1, 2, 10]", "[10, 1, 2]", "Error", "A", 50, 2),
            new SeedCodingProblem("Object Values", "Predict length of values array.",
                "Object.values({a:1, b:2}).length;",
                "2", "1", "0", "Error", "A", 50, 1),
            new SeedCodingProblem("Function Length", "What does function.length return?",
                "function m(a, b=1, ...c){} console.log(m.length);",
                "1", "2", "3", "0", "A", 50, 3)
        );
    }
    private static class SeedCodingProblem {
        private final String title;
        private final String description;
        private final String code;
        private final String a, b, c, d, correct;
        private final Integer points, level;
        private SeedCodingProblem(String title, String description, String code, String a, String b, String c, String d, String correct, Integer points, Integer level) {
            this.title = title;
            this.description = description;
            this.code = code;
            this.a = a;
            this.b = b;
            this.c = c;
            this.d = d;
            this.correct = correct;
            this.points = points;
            this.level = level;
        }
    }
    private static class SeedQuestion {
        private final String text;
        private final String a;
        private final String b;
        private final String c;
        private final String d;
        private final String correct;
        private final String difficulty;
        private final Integer level;
        private final String type;
        private SeedQuestion(String text, String a, String b, String c, String d, String correct, String difficulty,
                Integer level) {
            this(text, a, b, c, d, correct, difficulty, level, "THEORY");
        }
        private SeedQuestion(String text, String a, String b, String c, String d, String correct, String difficulty,
                Integer level, String type) {
            this.text = text;
            this.a = a;
            this.b = b;
            this.c = c;
            this.d = d;
            this.correct = correct;
            this.difficulty = difficulty;
            this.level = level;
            this.type = type;
        }
    }
}
