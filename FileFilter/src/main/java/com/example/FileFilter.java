package com.example;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

public class FileFilter {

    private static boolean isInteger(String s) {
        if (s == null || s.isEmpty()) return false;
        try {
            Long.parseLong(s);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private static boolean isFloat(String s) {
        if (s == null || s.isEmpty()) return false;
        try {
            Double.parseDouble(s);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    static class IntStats {
        long count = 0, min = Long.MAX_VALUE, max = Long.MIN_VALUE, sum = 0;
    }

    static class FloatStats {
        long count = 0;
        double min = Double.POSITIVE_INFINITY, max = Double.NEGATIVE_INFINITY, sum = 0.0;
    }

    static class StringStats {
        long count = 0;
        int minLength = Integer.MAX_VALUE, maxLength = 0;
    }

    public static void main(String[] args) {
        if (args.length == 0) {
            System.err.println("Usage: java -jar file-filter.jar [-s] file1 [file2 ...]");
            return;
        }

        List<String> inputFiles = new ArrayList<>();
            boolean shortStats = false;
            boolean fullStats = false;
            boolean appendMode = false;
            String outputPath = ".";
            String prefix = "";
             

            for (int i = 0; i < args.length; i++) {
                String arg = args[i];
                if ("-s".equals(arg)) {
                    shortStats = true;
                } else if ("-f".equals(arg)) {
                    fullStats = true;
                } else if ("-o".equals(arg)) {
                    
                    i++;
                    if (i >= args.length) {
                        System.err.println("Error: missing path after -o");
                        return;
                    }
                    outputPath = args[i];
                } else if ("-p".equals(arg)) {
                        i++;
                        if (i >= args.length) {
                            System.err.println("Error: missing prefix after -p");
                            return;
                        }
                        prefix = args[i];
                } else if ("-a".equals(arg)) {
                            appendMode = true;
                                
                } else {
                    
                    inputFiles.add(arg);
                }
            }

            
            if (!shortStats && !fullStats) {
                shortStats = true;
            }

        if (inputFiles.isEmpty()) {
            System.err.println("Error: no input files specified");
            return;
        }
     
        Path outputDir;
        try {
            outputDir = Paths.get(outputPath);
            Files.createDirectories(outputDir); 
        } catch (IOException e) {
            System.err.println("Error: cannot create output directory '" + outputPath + "': " + e.getMessage());
            return;
        }

            IntStats intStats = new IntStats();
            FloatStats floatStats = new FloatStats();
            StringStats stringStats = new StringStats();
            BufferedWriter intWriter = null;
            BufferedWriter floatWriter = null;
            BufferedWriter stringWriter = null;

            for (String fileName : inputFiles) {
                Path file = Paths.get(fileName);
                if (!Files.exists(file)) {
                    System.err.println("Error: input file not found: " + fileName);
                    continue;
                }

                try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        if (isInteger(line)) {
                            if (intWriter == null) {
                                Path outPath = outputDir.resolve(prefix + "integers.txt");
                                try {
                                    if (appendMode) {
                                        intWriter = Files.newBufferedWriter(
                                            outPath,
                                            StandardCharsets.UTF_8,
                                            StandardOpenOption.CREATE,
                                            StandardOpenOption.APPEND
                                        );
                                    } else {
                                        intWriter = Files.newBufferedWriter(
                                            outPath,
                                            StandardCharsets.UTF_8,
                                            StandardOpenOption.CREATE,
                                            StandardOpenOption.WRITE,
                                            StandardOpenOption.TRUNCATE_EXISTING
                                        );
                                    }
                                } catch (IOException e) {
                                    System.err.println("Failed to create integers.txt: " + e.getMessage());
                                    continue;
                                }
                            }
                            try {
                                intWriter.write(line);
                                intWriter.newLine();
                                long val = Long.parseLong(line);
                                intStats.count++;
                                if (val < intStats.min) intStats.min = val;
                                if (val > intStats.max) intStats.max = val;
                                intStats.sum += val;
                            } catch (IOException e) {
                                System.err.println("Write error (integers): " + e.getMessage());
                            }
                        }
                        else if (isFloat(line)) {
                            if (floatWriter == null) {
                                Path outPath = outputDir.resolve(prefix + "floats.txt");
                                try {
                                    if (appendMode) {
                                        floatWriter = Files.newBufferedWriter(
                                            outPath,
                                            StandardCharsets.UTF_8,
                                            StandardOpenOption.CREATE,
                                            StandardOpenOption.APPEND
                                        );
                                    } else {
                                        floatWriter = Files.newBufferedWriter(
                                            outPath,
                                            StandardCharsets.UTF_8,
                                            StandardOpenOption.CREATE,
                                            StandardOpenOption.WRITE,
                                            StandardOpenOption.TRUNCATE_EXISTING
                                        );
                                    }
                                } catch (IOException e) {
                                    System.err.println("Failed to create floats.txt: " + e.getMessage());
                                    continue;
                                }
                            }
                            try {
                                floatWriter.write(line);
                                floatWriter.newLine();
                                double val = Double.parseDouble(line);
                                floatStats.count++;
                                if (val < floatStats.min) floatStats.min = val;
                                if (val > floatStats.max) floatStats.max = val;
                                floatStats.sum += val;
                            } catch (IOException e) {
                                System.err.println("Write error (floats): " + e.getMessage());
                            }
                        }
                        else {
                            if (stringWriter == null) {
                                Path outPath = outputDir.resolve(prefix + "strings.txt");
                                try {
                                    if (appendMode) {
                                        stringWriter = Files.newBufferedWriter(
                                            outPath,
                                            StandardCharsets.UTF_8,
                                            StandardOpenOption.CREATE,
                                            StandardOpenOption.APPEND
                                        );
                                    } else {
                                        stringWriter = Files.newBufferedWriter(
                                            outPath,
                                            StandardCharsets.UTF_8,
                                            StandardOpenOption.CREATE,
                                            StandardOpenOption.WRITE,
                                            StandardOpenOption.TRUNCATE_EXISTING
                                        );
                                    }
                                } catch (IOException e) {
                                    System.err.println("Failed to create strings.txt: " + e.getMessage());
                                    continue;
                                }
                            }
                            try {
                                stringWriter.write(line);
                                stringWriter.newLine();
                                stringStats.count++;
                                int len = line.length();
                                if (len < stringStats.minLength) stringStats.minLength = len;
                                if (len > stringStats.maxLength) stringStats.maxLength = len;
                            } catch (IOException e) {
                                System.err.println("Write error (strings): " + e.getMessage());
                            }
                        }
                    }
                } catch (IOException e) {
                    System.err.println("Cannot read file: " + fileName + " - " + e.getMessage());
                }
            }
            try {
                if (intWriter != null) intWriter.close();
                if (floatWriter != null) floatWriter.close();
                if (stringWriter != null) stringWriter.close();
            } catch (IOException e) {
                System.err.println("Error closing output files: " + e.getMessage());
            }

        // Print statistics
        System.out.println("Statistics:");

            // Integers
            if (intStats.count > 0) {
                if (shortStats) {
                    System.out.println("Integers: " + intStats.count);
                } else {
                    double avg = (double) intStats.sum / intStats.count;
                    System.out.println("Integers: " + intStats.count + " items");
                    System.out.println("  Min: " + intStats.min);
                    System.out.println("  Max: " + intStats.max);
                    System.out.println("  Sum: " + intStats.sum);
                    System.out.println("  Avg: " + avg);
                }
            }

            // Floats
            if (floatStats.count > 0) {
                if (shortStats) {
                    System.out.println("Floats: " + floatStats.count);
                } else {
                    double avg = floatStats.sum / floatStats.count;
                    System.out.println("Floats: " + floatStats.count + " items");
                    System.out.println("  Min: " + floatStats.min);
                    System.out.println("  Max: " + floatStats.max);
                    System.out.println("  Sum: " + floatStats.sum);
                    System.out.println("  Avg: " + avg);
                }
            }

            // Strings
            if (stringStats.count > 0) {
                if (shortStats) {
                    System.out.println("Strings: " + stringStats.count);
                } else {
                    System.out.println("Strings: " + stringStats.count + " items");
                    System.out.println("  Shortest: " + stringStats.minLength + " chars");
                    System.out.println("  Longest: " + stringStats.maxLength + " chars");
                }
            }

            System.out.println("Done.");
    }
}