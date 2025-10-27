import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * RecursiveFileSearch - A program that recursively searches for files within a directory tree.
 *
 * Specifications:
 * - Purpose: Search for one or multiple files in a directory and its subdirectories
 * - Input: Directory path, file name(s), and optional case-sensitivity flag
 * - Output: Full paths to all matching files and occurrence counts
 * - Search Method: Depth-first recursive traversal of directory tree
 * - Features: Multiple file search, occurrence counting, case-sensitive/insensitive matching
 * - Error Handling: Invalid directories, permission issues, null inputs
 *
 * Time Complexity Analysis:
 * - Time Complexity: O(n) where n is the number of files and directories
 * - Space Complexity: O(d) where d is the maximum depth of directory tree (recursion stack)
 *
 * @author Software Construction Lab
 * @version 2.0
 */
public class RecursiveFileSearch {

    // Stores search results: filename -> list of full paths
    private Map<String, List<String>> searchResults;

    // Stores occurrence count for each file
    private Map<String, Integer> occurrenceCount;

    // Flag for case-sensitive search
    private boolean caseSensitive;

    /**
     * Constructor to initialize the RecursiveFileSearch object.
     *
     * @param caseSensitive true for case-sensitive search, false otherwise
     */
    public RecursiveFileSearch(boolean caseSensitive) {
        this.searchResults = new HashMap<>();
        this.occurrenceCount = new HashMap<>();
        this.caseSensitive = caseSensitive;
    }

    /**
     * Main method - entry point of the program.
     *
     * Usage: java RecursiveFileSearch <directory_path> <file1> [file2 file3 ...] [-i]
     *
     * @param args Command-line arguments
     *             args[0]: Directory path to search
     *             args[1..n]: File names to search for
     *             -i (optional): Flag for case-insensitive search
     */
    public static void main(String[] args) {
        // Validate command-line arguments
        if (args.length < 2) {
            System.out.println("Usage: java RecursiveFileSearch <directory_path> <file1> [file2 ...] [-i]");
            System.out.println("  -i : Case-insensitive search (optional)");
            System.exit(1);
        }

        try {
            // Parse command-line arguments
            String directoryPath = args[0];
            List<String> fileNames = new ArrayList<>();
            boolean caseSensitive = true;

            // Extract file names and check for case-insensitive flag
            for (int i = 1; i < args.length; i++) {
                if (args[i].equals("-i")) {
                    caseSensitive = false;
                } else {
                    fileNames.add(args[i]);
                }
            }

            // Validate that at least one file name is provided
            if (fileNames.isEmpty()) {
                System.out.println("Error: At least one file name must be specified.");
                System.exit(1);
            }

            // Display search configuration
            System.out.println("=== Recursive File Search ===");
            System.out.println("Directory: " + directoryPath);
            System.out.println("Searching for: " + fileNames);
            System.out.println("Case-sensitive: " + caseSensitive);
            System.out.println("============================\n");

            // Create search instance and perform search
            RecursiveFileSearch searcher = new RecursiveFileSearch(caseSensitive);
            searcher.searchMultipleFiles(directoryPath, fileNames);

            // Display results
            searcher.displayResults();

        } catch (Exception e) {
            System.err.println("An error occurred: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Searches for multiple files in the specified directory and its subdirectories.
     *
     * Preconditions:
     * - directoryPath is a valid path string
     * - fileNames list is not empty
     *
     * Postconditions:
     * - searchResults contains all matching file paths
     * - occurrenceCount contains counts for each found file
     *
     * @param directoryPath The root directory path to start the search
     * @param fileNames List of file names to search for
     */
    public void searchMultipleFiles(String directoryPath, List<String> fileNames) {
        // Validate input parameters
        if (directoryPath == null) {
            System.err.println("Error: Directory path cannot be null.");
            return;
        }

        if (fileNames == null || fileNames.isEmpty()) {
            System.err.println("Error: File names list cannot be null or empty.");
            return;
        }

        // Validate directory path
        File directory = new File(directoryPath);

        if (!directory.exists()) {
            System.err.println("Error: Directory '" + directoryPath + "' does not exist.");
            return;
        }

        if (!directory.isDirectory()) {
            System.err.println("Error: '" + directoryPath + "' is not a directory.");
            return;
        }

        // Initialize data structures for each file
        for (String fileName : fileNames) {
            searchResults.put(fileName, new ArrayList<>());
            occurrenceCount.put(fileName, 0);
        }

        // Start recursive search
        recursiveSearch(directory, fileNames);
    }

    /**
     * Recursively searches for files in the directory tree.
     *
     * Algorithm: Depth-first search (DFS)
     * Time Complexity: O(n) where n is the number of files and directories
     * Space Complexity: O(d) where d is the maximum depth of directory tree (recursion stack)
     *
     * Preconditions:
     * - directory is a valid File object
     * - fileNames is not null
     *
     * Postconditions:
     * - All matching files are added to searchResults
     * - occurrenceCount is updated for each match
     *
     * @param directory The current directory to search
     * @param fileNames List of file names to search for
     */
    private void recursiveSearch(File directory, List<String> fileNames) {
        try {
            // Get all files and subdirectories in the current directory
            File[] files = directory.listFiles();

            // Handle cases where listFiles() returns null (permission issues, etc.)
            if (files == null) {
                System.err.println("Warning: Unable to access directory: " + directory.getAbsolutePath());
                return;
            }

            // Process each file/directory
            for (File file : files) {
                try {
                    // If it's a directory, recurse into it
                    if (file.isDirectory()) {
                        recursiveSearch(file, fileNames);
                    } else {
                        // If it's a file, check if it matches any of the target files
                        checkFileMatch(file, fileNames);
                    }
                } catch (SecurityException e) {
                    // Handle permission issues for individual files
                    System.err.println("Warning: Access denied for: " + file.getAbsolutePath());
                }
            }
        } catch (SecurityException e) {
            // Handle permission issues for the directory
            System.err.println("Warning: Access denied for directory: " + directory.getAbsolutePath());
        }
    }

    /**
     * Checks if the current file matches any of the target file names.
     *
     * Preconditions:
     * - file is a valid File object representing a regular file
     * - fileNames is not null
     *
     * Postconditions:
     * - If match found, file path is added to searchResults
     * - occurrenceCount is incremented for matched files
     *
     * @param file The file to check
     * @param fileNames List of file names to match against
     */
    private void checkFileMatch(File file, List<String> fileNames) {
        String fileName = file.getName();

        for (String targetName : fileNames) {
            boolean matches;

            // Perform case-sensitive or case-insensitive comparison
            if (caseSensitive) {
                matches = fileName.equals(targetName);
            } else {
                matches = fileName.equalsIgnoreCase(targetName);
            }

            // If match found, record the result
            if (matches) {
                String fullPath = file.getAbsolutePath();
                searchResults.get(targetName).add(fullPath);
                occurrenceCount.put(targetName, occurrenceCount.get(targetName) + 1);
            }
        }
    }

    /**
     * Displays the search results in a formatted manner.
     *
     * Postconditions:
     * - All search results are printed to console
     * - Occurrence counts are displayed
     * - Appropriate messages shown for files not found
     */
    public void displayResults() {
        System.out.println("\n=== Search Results ===\n");

        boolean anyFileFound = false;

        for (String fileName : searchResults.keySet()) {
            List<String> paths = searchResults.get(fileName);
            int count = occurrenceCount.get(fileName);

            if (count > 0) {
                anyFileFound = true;
                System.out.println("File: " + fileName);
                System.out.println("Occurrences: " + count);
                System.out.println("Locations:");

                for (String path : paths) {
                    System.out.println("  - " + path);
                }
                System.out.println();
            } else {
                System.out.println("File: " + fileName);
                System.out.println("Status: NOT FOUND");
                System.out.println();
            }
        }

        if (!anyFileFound) {
            System.out.println("No matching files were found.");
        }

        System.out.println("======================");
    }

    /**
     * Gets the search results map.
     *
     * @return Map containing file names and their corresponding paths
     */
    public Map<String, List<String>> getSearchResults() {
        return new HashMap<>(searchResults);
    }

    /**
     * Gets the occurrence count map.
     *
     * @return Map containing file names and their occurrence counts
     */
    public Map<String, Integer> getOccurrenceCount() {
        return new HashMap<>(occurrenceCount);
    }
}