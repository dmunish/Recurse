import java.util.*;

/**
 * StringPermutations - A program that generates all permutations of a given string.
 *
 * Specifications:
 * - Purpose: Generate all possible permutations of an input string
 * - Input: String to permute, options for duplicates and algorithm choice
 * - Output: List of all permutations with performance metrics
 * - Methods: Recursive (backtracking) and Non-recursive (iterative)
 * - Features: Duplicate handling, performance comparison, time complexity analysis
 *
 * Time Complexity Analysis:
 * - Recursive Algorithm: O(n! * n) where n is string length
 *   - n! permutations to generate
 *   - Each permutation takes O(n) time to construct
 * - Non-Recursive Algorithm: O(n! * n) - same complexity, different approach
 * - Space Complexity: O(n! * n) for storing all permutations
 *
 * Error Handling:
 * - Null input validation
 * - Empty string handling
 * - Invalid command-line arguments
 *
 * @author Software Construction Lab
 * @version 2.0
 */
public class StringPermutations {

    private List<String> permutations;
    private long executionTime;
    private boolean allowDuplicates;

    /**
     * Constructor to initialize the StringPermutations object.
     *
     * @param allowDuplicates true to include duplicate permutations, false to exclude
     */
    public StringPermutations(boolean allowDuplicates) {
        this.permutations = new ArrayList<>();
        this.executionTime = 0;
        this.allowDuplicates = allowDuplicates;
    }

    /**
     * Main method - entry point of the program.
     *
     * Usage: java StringPermutations <string> [-d] [-i]
     *
     * @param args Command-line arguments
     *             args[0]: String to permute
     *             -d: Allow duplicate permutations (optional)
     *             -i: Use iterative (non-recursive) algorithm (optional)
     */
    public static void main(String[] args) {
        // Validate command-line arguments
        if (args.length < 1) {
            System.out.println("Usage: java StringPermutations <string> [-d] [-i]");
            System.out.println("  -d : Allow duplicate permutations (optional)");
            System.out.println("  -i : Use iterative algorithm (optional)");
            System.exit(1);
        }

        try {
            // Parse command-line arguments
            String input = args[0];
            boolean allowDuplicates = false;
            boolean useIterative = false;

            for (int i = 1; i < args.length; i++) {
                if (args[i].equals("-d")) {
                    allowDuplicates = true;
                } else if (args[i].equals("-i")) {
                    useIterative = true;
                }
            }

            // Display configuration
            System.out.println("=== String Permutation Generator ===");
            System.out.println("Input String: \"" + input + "\"");
            System.out.println("String Length: " + input.length());
            System.out.println("Allow Duplicates: " + allowDuplicates);
            System.out.println("Algorithm: " + (useIterative ? "Iterative" : "Recursive"));
            System.out.println("====================================\n");

            // Validate input
            if (input.isEmpty()) {
                System.out.println("Empty string - generating single permutation (empty string)");
                System.out.println("Total Permutations: 1");
                System.out.println("Permutation: \"\"");
                System.exit(0);
            }

            // Create permutation generator
            StringPermutations generator = new StringPermutations(allowDuplicates);

            // Generate permutations using selected algorithm
            if (useIterative) {
                generator.generatePermutationsIterative(input);
            } else {
                generator.generatePermutationsRecursive(input);
            }

            // Display results
            generator.displayResults();

            // Performance comparison for larger strings
            if (input.length() >= 5 && input.length() <= 10) {
                System.out.println("\n=== Performance Comparison ===");
                performanceComparison(input, allowDuplicates);
            }

        } catch (Exception e) {
            System.err.println("An error occurred: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Generates all permutations using recursive backtracking algorithm.
     *
     * Algorithm: Backtracking with character swapping
     * Time Complexity: O(n! * n) - n! permutations, each takes O(n) to build
     * Space Complexity: O(n) for recursion stack + O(n! * n) for results
     *
     * Preconditions:
     * - input is not null
     *
     * Postconditions:
     * - permutations list contains all valid permutations
     * - executionTime is set with algorithm runtime
     *
     * @param input The string to generate permutations for
     * @throws IllegalArgumentException if input is null
     */
    public void generatePermutationsRecursive(String input) {
        if (input == null) {
            throw new IllegalArgumentException("Input string cannot be null");
        }

        permutations.clear();
        long startTime = System.nanoTime();

        // Handle empty string case
        if (input.isEmpty()) {
            permutations.add("");
            long endTime = System.nanoTime();
            executionTime = endTime - startTime;
            return;
        }

        // Convert string to char array for swapping
        char[] chars = input.toCharArray();

        // Use appropriate helper based on duplicate handling
        if (allowDuplicates) {
            generatePermutationsRecursiveHelper(chars, 0);
        } else {
            Set<String> uniquePerms = new HashSet<>();
            generatePermutationsRecursiveHelperWithSet(chars, 0, uniquePerms);
            permutations.addAll(uniquePerms);
        }

        long endTime = System.nanoTime();
        executionTime = endTime - startTime;
    }

    /**
     * Recursive helper function for generating permutations (allows duplicates).
     *
     * Algorithm: Backtracking
     * - Fix one character at position 'index'
     * - Recursively generate permutations for remaining characters
     * - Backtrack by swapping characters back
     *
     * @param chars Character array being permuted
     * @param index Current position being fixed
     */
    private void generatePermutationsRecursiveHelper(char[] chars, int index) {
        // Base case: reached end of string, add permutation
        if (index == chars.length - 1) {
            permutations.add(new String(chars));
            return;
        }

        // Recursive case: try all possible characters at current position
        for (int i = index; i < chars.length; i++) {
            // Swap characters to fix chars[i] at position 'index'
            swap(chars, index, i);

            // Recursively generate permutations for remaining positions
            generatePermutationsRecursiveHelper(chars, index + 1);

            // Backtrack: swap back to restore original order
            swap(chars, index, i);
        }
    }

    /**
     * Recursive helper function for generating unique permutations using Set.
     *
     * @param chars Character array being permuted
     * @param index Current position being fixed
     * @param uniquePerms Set to store unique permutations
     */
    private void generatePermutationsRecursiveHelperWithSet(char[] chars, int index, Set<String> uniquePerms) {
        // Base case: reached end of string, add permutation to set
        if (index == chars.length - 1) {
            uniquePerms.add(new String(chars));
            return;
        }

        // Recursive case: try all possible characters at current position
        for (int i = index; i < chars.length; i++) {
            // Swap characters to fix chars[i] at position 'index'
            swap(chars, index, i);

            // Recursively generate permutations for remaining positions
            generatePermutationsRecursiveHelperWithSet(chars, index + 1, uniquePerms);

            // Backtrack: swap back to restore original order
            swap(chars, index, i);
        }
    }

    /**
     * Generates all permutations using iterative (non-recursive) algorithm.
     *
     * Algorithm: Heap's Algorithm (iterative version)
     * Time Complexity: O(n! * n) - same as recursive
     * Space Complexity: O(n) for control array + O(n! * n) for results
     *
     * Advantage: No recursion stack overhead, more memory efficient for deep recursion
     *
     * @param input The string to generate permutations for
     * @throws IllegalArgumentException if input is null
     */
    public void generatePermutationsIterative(String input) {
        if (input == null) {
            throw new IllegalArgumentException("Input string cannot be null");
        }

        permutations.clear();
        long startTime = System.nanoTime();

        // Handle empty string case
        if (input.isEmpty()) {
            permutations.add("");
            long endTime = System.nanoTime();
            executionTime = endTime - startTime;
            return;
        }

        char[] chars = input.toCharArray();

        // Use appropriate generation method based on duplicate handling
        if (allowDuplicates) {
            generateAllPermutationsIterative(chars);
        } else {
            generateUniquePermutationsIterative(chars);
        }

        long endTime = System.nanoTime();
        executionTime = endTime - startTime;
    }

    /**
     * Generates all permutations including duplicates using iterative approach.
     *
     * @param chars Character array to permute
     */
    private void generateAllPermutationsIterative(char[] chars) {
        int n = chars.length;
        int[] indexes = new int[n];
        Arrays.fill(indexes, 0);

        // Add initial permutation
        permutations.add(new String(chars));

        int i = 0;
        while (i < n) {
            if (indexes[i] < i) {
                // Swap based on even/odd index
                swap(chars, i % 2 == 0 ? 0 : indexes[i], i);
                permutations.add(new String(chars));
                indexes[i]++;
                i = 0;
            } else {
                indexes[i] = 0;
                i++;
            }
        }
    }

    /**
     * Generates only unique permutations using iterative approach.
     *
     * @param chars Character array to permute
     */
    private void generateUniquePermutationsIterative(char[] chars) {
        Set<String> uniquePerms = new HashSet<>();
        int n = chars.length;
        int[] indexes = new int[n];
        Arrays.fill(indexes, 0);

        // Add initial permutation
        uniquePerms.add(new String(chars));

        int i = 0;
        while (i < n) {
            if (indexes[i] < i) {
                // Swap based on even/odd index
                swap(chars, i % 2 == 0 ? 0 : indexes[i], i);
                uniquePerms.add(new String(chars));
                indexes[i]++;
                i = 0;
            } else {
                indexes[i] = 0;
                i++;
            }
        }

        permutations.addAll(uniquePerms);
    }

    /**
     * Swaps two characters in a char array.
     *
     * @param chars The character array
     * @param i First index
     * @param j Second index
     */
    private void swap(char[] chars, int i, int j) {
        char temp = chars[i];
        chars[i] = chars[j];
        chars[j] = temp;
    }

    /**
     * Displays the generated permutations and performance metrics.
     */
    public void displayResults() {
        System.out.println("=== Results ===");
        System.out.println("Total Permutations: " + permutations.size());
        System.out.println("Execution Time: " + formatTime(executionTime));
        System.out.println("\nPermutations:");

        // Display permutations in organized format
        int count = 0;
        for (String perm : permutations) {
            System.out.print(perm + "  ");
            count++;
            if (count % 10 == 0) {
                System.out.println();
            }
        }

        // Ensure proper formatting if last line isn't complete
        if (count % 10 != 0) {
            System.out.println();
        }
        System.out.println("===============");
    }

    /**
     * Formats nanoseconds into readable time format.
     *
     * @param nanos Time in nanoseconds
     * @return Formatted time string
     */
    private String formatTime(long nanos) {
        if (nanos < 1000) {
            return nanos + " ns";
        } else if (nanos < 1_000_000) {
            return String.format("%.2f μs", nanos / 1000.0);
        } else if (nanos < 1_000_000_000) {
            return String.format("%.2f ms", nanos / 1_000_000.0);
        } else {
            return String.format("%.2f s", nanos / 1_000_000_000.0);
        }
    }

    /**
     * Compares performance between recursive and iterative algorithms.
     *
     * @param input The string to test
     * @param allowDuplicates Whether to allow duplicates
     */
    private static void performanceComparison(String input, boolean allowDuplicates) {
        // Test recursive approach
        StringPermutations recursiveGen = new StringPermutations(allowDuplicates);
        recursiveGen.generatePermutationsRecursive(input);
        long recursiveTime = recursiveGen.executionTime;

        // Test iterative approach
        StringPermutations iterativeGen = new StringPermutations(allowDuplicates);
        iterativeGen.generatePermutationsIterative(input);
        long iterativeTime = iterativeGen.executionTime;

        // Display comparison
        System.out.println("Recursive Time: " + recursiveGen.formatTime(recursiveTime));
        System.out.println("Iterative Time: " + iterativeGen.formatTime(iterativeTime));

        double ratio = (double) recursiveTime / iterativeTime;
        System.out.printf("Speed Ratio (Recursive/Iterative): %.2fx\n", ratio);

        if (recursiveTime < iterativeTime) {
            System.out.println("Recursive approach was faster!");
        } else if (iterativeTime < recursiveTime) {
            System.out.println("Iterative approach was faster!");
        } else {
            System.out.println("Both approaches performed equally!");
        }
    }

    /**
     * Gets the list of generated permutations.
     *
     * @return List of all permutations
     */
    public List<String> getPermutations() {
        return new ArrayList<>(permutations);
    }

    /**
     * Gets the execution time of the last permutation generation.
     *
     * @return Execution time in nanoseconds
     */
    public long getExecutionTime() {
        return executionTime;
    }
}