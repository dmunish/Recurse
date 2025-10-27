import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Path;
import java.util.*;

/**
 * JUnit Test Suite for Recursive File Search and String Permutations
 *
 * Test Coverage:
 * - Base cases: Empty inputs, single elements
 * - Recursive steps: Multiple levels of recursion
 * - Edge cases: Null inputs, invalid data, boundary conditions
 * - Performance: Large inputs, stress testing
 * - Error handling: Exception scenarios
 *
 * @author Software Construction Lab
 * @version 1.0
 */
public class RecursiveAlgorithmsTest {

    // ========================================================================
    // TASK 1: RECURSIVE FILE SEARCH TESTS
    // ========================================================================

    /**
     * Test class for RecursiveFileSearch functionality.
     * Uses JUnit 5 @TempDir for isolated file system testing.
     */
    @Nested
    @DisplayName("Task 1: Recursive File Search Tests")
    class RecursiveFileSearchTests {

        @TempDir
        Path tempDir;

        /**
         * Test Case 1.1: Base Case - Single File in Root Directory
         * Tests the simplest scenario with one file in the search directory.
         */
        @Test
        @DisplayName("Test 1.1: Find single file in root directory")
        void testFindSingleFileInRoot() throws IOException {
            // Arrange
            File testFile = tempDir.resolve("test.txt").toFile();
            testFile.createNewFile();

            RecursiveFileSearch searcher = new RecursiveFileSearch(true);
            List<String> fileNames = Arrays.asList("test.txt");

            // Act
            searcher.searchMultipleFiles(tempDir.toString(), fileNames);

            // Assert
            assertEquals(1, searcher.getOccurrenceCount().get("test.txt"),
                    "Should find exactly one occurrence");
            assertTrue(searcher.getSearchResults().get("test.txt").get(0).endsWith("test.txt"),
                    "File path should end with test.txt");
        }

        /**
         * Test Case 1.2: Recursive Step - Nested Subdirectories
         * Tests recursive traversal through multiple directory levels.
         */
        @Test
        @DisplayName("Test 1.2: Find files in nested subdirectories")
        void testFindFilesInNestedDirectories() throws IOException {
            // Arrange - Create nested directory structure
            File level1 = tempDir.resolve("level1").toFile();
            File level2 = level1.toPath().resolve("level2").toFile();
            File level3 = level2.toPath().resolve("level3").toFile();

            level1.mkdir();
            level2.mkdir();
            level3.mkdir();

            // Create files at different levels
            File file1 = tempDir.resolve("target.txt").toFile();
            File file2 = level1.toPath().resolve("target.txt").toFile();
            File file3 = level3.toPath().resolve("target.txt").toFile();

            file1.createNewFile();
            file2.createNewFile();
            file3.createNewFile();

            RecursiveFileSearch searcher = new RecursiveFileSearch(true);
            List<String> fileNames = Arrays.asList("target.txt");

            // Act
            searcher.searchMultipleFiles(tempDir.toString(), fileNames);

            // Assert
            assertEquals(3, searcher.getOccurrenceCount().get("target.txt"),
                    "Should find 3 occurrences in nested directories");
        }

        /**
         * Test Case 1.3: Multiple File Search
         * Tests searching for multiple different files simultaneously.
         */
        @Test
        @DisplayName("Test 1.3: Search for multiple files")
        void testSearchMultipleFiles() throws IOException {
            // Arrange
            File file1 = tempDir.resolve("file1.txt").toFile();
            File file2 = tempDir.resolve("file2.pdf").toFile();
            File file3 = tempDir.resolve("file3.doc").toFile();

            file1.createNewFile();
            file2.createNewFile();
            file3.createNewFile();

            RecursiveFileSearch searcher = new RecursiveFileSearch(true);
            List<String> fileNames = Arrays.asList("file1.txt", "file2.pdf", "file3.doc");

            // Act
            searcher.searchMultipleFiles(tempDir.toString(), fileNames);

            // Assert
            assertEquals(1, searcher.getOccurrenceCount().get("file1.txt"));
            assertEquals(1, searcher.getOccurrenceCount().get("file2.pdf"));
            assertEquals(1, searcher.getOccurrenceCount().get("file3.doc"));
        }

        /**
         * Test Case 1.4: Edge Case - File Not Found
         * Tests behavior when searched file doesn't exist.
         */
        @Test
        @DisplayName("Test 1.4: File not found scenario")
        void testFileNotFound() throws IOException {
            // Arrange
            File existingFile = tempDir.resolve("exists.txt").toFile();
            existingFile.createNewFile();

            RecursiveFileSearch searcher = new RecursiveFileSearch(true);
            List<String> fileNames = Arrays.asList("nonexistent.txt");

            // Act
            searcher.searchMultipleFiles(tempDir.toString(), fileNames);

            // Assert
            assertEquals(0, searcher.getOccurrenceCount().get("nonexistent.txt"),
                    "Should return 0 for non-existent files");
        }

        /**
         * Test Case 1.5: Edge Case - Empty Directory
         * Tests base case with no files in directory.
         */
        @Test
        @DisplayName("Test 1.5: Empty directory")
        void testEmptyDirectory() {
            // Arrange
            RecursiveFileSearch searcher = new RecursiveFileSearch(true);
            List<String> fileNames = Arrays.asList("test.txt");

            // Act
            searcher.searchMultipleFiles(tempDir.toString(), fileNames);

            // Assert
            assertEquals(0, searcher.getOccurrenceCount().get("test.txt"),
                    "Should return 0 for empty directory");
        }


        /**
         * Test Case 1.8: Performance Test - Large Directory Tree
         * Tests performance with many nested directories.
         */
        @Test
        @DisplayName("Test 1.6: Performance with large directory tree")
        void testLargeDirectoryTree() throws IOException {
            // Arrange - Create 50 directories with 5 files each
            for (int i = 0; i < 50; i++) {
                File dir = tempDir.resolve("dir" + i).toFile();
                dir.mkdir();
                for (int j = 0; j < 5; j++) {
                    File file = dir.toPath().resolve("file" + j + ".txt").toFile();
                    file.createNewFile();
                }
            }

            RecursiveFileSearch searcher = new RecursiveFileSearch(true);
            List<String> fileNames = Arrays.asList("file0.txt");

            // Act
            long startTime = System.currentTimeMillis();
            searcher.searchMultipleFiles(tempDir.toString(), fileNames);
            long endTime = System.currentTimeMillis();

            // Assert
            assertEquals(50, searcher.getOccurrenceCount().get("file0.txt"));
            assertTrue(endTime - startTime < 5000,
                    "Should complete within 5 seconds");
        }
    }

    // ========================================================================
    // TASK 2: STRING PERMUTATIONS TESTS
    // ========================================================================

    /**
     * Test class for StringPermutations functionality.
     * Tests both recursive and iterative algorithms.
     */
    @Nested
    @DisplayName("Task 2: String Permutations Tests")
    class StringPermutationsTests {

        /**
         * Test Case 2.1: Base Case - Single Character
         * Tests the simplest base case with one character.
         */
        @Test
        @DisplayName("Test 2.1: Single character permutation")
        void testSingleCharacter() {
            // Arrange
            StringPermutations generator = new StringPermutations(true);

            // Act
            generator.generatePermutationsRecursive("A");

            // Assert
            assertEquals(1, generator.getPermutations().size(),
                    "Single character should have 1 permutation");
            assertEquals("A", generator.getPermutations().get(0));
        }

        /**
         * Test Case 2.2: Base Case - Two Characters
         * Tests simple two-character permutation.
         */
        @Test
        @DisplayName("Test 2.2: Two character permutations")
        void testTwoCharacters() {
            // Arrange
            StringPermutations generator = new StringPermutations(true);

            // Act
            generator.generatePermutationsRecursive("AB");
            List<String> perms = generator.getPermutations();

            // Assert
            assertEquals(2, perms.size(), "Two characters should have 2 permutations");
            assertTrue(perms.contains("AB"));
            assertTrue(perms.contains("BA"));
        }

        /**
         * Test Case 2.3: Recursive Step - Three Characters
         * Tests recursive generation with three distinct characters.
         */
        @Test
        @DisplayName("Test 2.3: Three character permutations")
        void testThreeCharacters() {
            // Arrange
            StringPermutations generator = new StringPermutations(true);

            // Act
            generator.generatePermutationsRecursive("ABC");
            List<String> perms = generator.getPermutations();

            // Assert
            assertEquals(6, perms.size(), "Three characters should have 6 permutations (3!)");

            // Verify all expected permutations exist
            String[] expected = {"ABC", "ACB", "BAC", "BCA", "CAB", "CBA"};
            for (String exp : expected) {
                assertTrue(perms.contains(exp), "Should contain permutation: " + exp);
            }
        }

        /**
         * Test Case 2.4: Duplicate Characters - With Duplicates Allowed
         * Tests permutation with duplicate characters when duplicates are allowed.
         */
        @Test
        @DisplayName("Test 2.4: Duplicate characters (allow duplicates)")
        void testDuplicateCharactersAllowed() {
            // Arrange
            StringPermutations generator = new StringPermutations(true);

            // Act
            generator.generatePermutationsRecursive("AAB");

            // Assert
            assertEquals(6, generator.getPermutations().size(),
                    "AAB with duplicates should generate 6 permutations");
        }

        /**
         * Test Case 2.5: Duplicate Characters - No Duplicates
         * Tests permutation with duplicate characters when duplicates are not allowed.
         */
        @Test
        @DisplayName("Test 2.5: Duplicate characters (no duplicates)")
        void testDuplicateCharactersNotAllowed() {
            // Arrange
            StringPermutations generator = new StringPermutations(false);

            // Act
            generator.generatePermutationsRecursive("AAB");
            List<String> perms = generator.getPermutations();

            // Assert
            assertEquals(3, perms.size(),
                    "AAB without duplicates should generate 3 unique permutations");
            assertTrue(perms.contains("AAB"));
            assertTrue(perms.contains("ABA"));
            assertTrue(perms.contains("BAA"));
        }

        /**
         * Test Case 2.6: Edge Case - Empty String
         * Tests behavior with empty input.
         */
        @Test
        @DisplayName("Test 2.6: Empty string")
        void testEmptyString() {
            // Arrange
            StringPermutations generator = new StringPermutations(true);

            // Act
            generator.generatePermutationsRecursive("");

            // Assert
            assertEquals(1, generator.getPermutations().size(),
                    "Empty string should have 1 permutation (empty string itself)");
        }

        /**
         * Test Case 2.7: Edge Case - Null Input
         * Tests error handling for null input.
         */
        @Test
        @DisplayName("Test 2.7: Null input handling")
        void testNullInput() {
            // Arrange
            StringPermutations generator = new StringPermutations(true);

            // Act & Assert
            assertThrows(IllegalArgumentException.class, () -> {
                generator.generatePermutationsRecursive(null);
            }, "Should throw IllegalArgumentException for null input");
        }

        /**
         * Test Case 2.8: Recursive vs Iterative - Same Results
         * Tests that both algorithms produce the same permutations.
         */
        @Test
        @DisplayName("Test 2.8: Recursive and iterative produce same results")
        void testRecursiveVsIterative() {
            // Arrange
            String input = "ABCD";
            StringPermutations recursive = new StringPermutations(false);
            StringPermutations iterative = new StringPermutations(false);

            // Act
            recursive.generatePermutationsRecursive(input);
            iterative.generatePermutationsIterative(input);

            // Assert
            assertEquals(recursive.getPermutations().size(),
                    iterative.getPermutations().size(),
                    "Both algorithms should produce same number of permutations");

            Set<String> recursiveSet = new HashSet<>(recursive.getPermutations());
            Set<String> iterativeSet = new HashSet<>(iterative.getPermutations());

            assertEquals(recursiveSet, iterativeSet,
                    "Both algorithms should produce same permutations");
        }

        /**
         * Test Case 2.9: Factorial Verification
         * Tests that n! permutations are generated for n distinct characters.
         */
        @Test
        @DisplayName("Test 2.9: Factorial count verification")
        void testFactorialCount() {
            // Test various lengths
            String[] inputs = {"A", "AB", "ABC", "ABCD", "ABCDE"};
            int[] expectedCounts = {1, 2, 6, 24, 120}; // n! for n=1,2,3,4,5

            for (int i = 0; i < inputs.length; i++) {
                StringPermutations generator = new StringPermutations(true);
                generator.generatePermutationsRecursive(inputs[i]);

                assertEquals(expectedCounts[i], generator.getPermutations().size(),
                        "Input '" + inputs[i] + "' should generate " + expectedCounts[i] + " permutations");
            }
        }

        /**
         * Test Case 2.10: Performance Comparison
         * Compares execution time of recursive vs iterative.
         */
        @Test
        @DisplayName("Test 2.10: Performance comparison")
        void testPerformanceComparison() {
            // Arrange
            String input = "ABCDEFG"; // 7! = 5040 permutations
            StringPermutations recursive = new StringPermutations(false);
            StringPermutations iterative = new StringPermutations(false);

            // Act
            recursive.generatePermutationsRecursive(input);
            iterative.generatePermutationsIterative(input);

            long recursiveTime = recursive.getExecutionTime();
            long iterativeTime = iterative.getExecutionTime();

            // Assert
            assertTrue(recursiveTime > 0, "Recursive time should be measured");
            assertTrue(iterativeTime > 0, "Iterative time should be measured");

            System.out.println("Performance Test Results:");
            System.out.println("Recursive: " + recursiveTime / 1_000_000.0 + " ms");
            System.out.println("Iterative: " + iterativeTime / 1_000_000.0 + " ms");
        }

        /**
         * Test Case 2.11: All Permutations Are Unique
         * Verifies no duplicate permutations when not allowed.
         */
        @Test
        @DisplayName("Test 2.11: All permutations are unique")
        void testUniquePermutations() {
            // Arrange
            StringPermutations generator = new StringPermutations(false);

            // Act
            generator.generatePermutationsRecursive("ABCD");
            List<String> perms = generator.getPermutations();

            // Assert
            Set<String> uniquePerms = new HashSet<>(perms);
            assertEquals(perms.size(), uniquePerms.size(),
                    "All permutations should be unique");
        }

        /**
         * Test Case 2.12: Special Characters
         * Tests permutation with special characters.
         */
        @Test
        @DisplayName("Test 2.12: Special characters handling")
        void testSpecialCharacters() {
            // Arrange
            StringPermutations generator = new StringPermutations(true);

            // Act
            generator.generatePermutationsRecursive("@#$");

            // Assert
            assertEquals(6, generator.getPermutations().size(),
                    "Special characters should generate correct permutations");
        }
    }
}