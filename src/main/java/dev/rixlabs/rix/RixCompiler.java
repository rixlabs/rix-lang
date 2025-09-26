package dev.rixlabs.rix;

import org.antlr.v4.runtime.*;
import org.antlr.v4.runtime.tree.*;
import dev.rixlabs.rix.rixLexer;
import dev.rixlabs.rix.rixParser;

import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Main entry point for the Rix programming language compiler.
 * 
 * Usage: java dev.rixlabs.rix.RixCompiler <file.rix>
 * 
 * This is the initial version that focuses on lexical analysis and parsing.
 * It reads a Rix source file, tokenizes it, parses it, and displays the results.
 */
public class RixCompiler {
    
    private static final String VERSION = "0.1.0";
    private static final String LANGUAGE = "Rix";
    
    public static void main(String[] args) {
        System.out.println(LANGUAGE + " Compiler v" + VERSION);
        System.out.println("================================");
        
        if (args.length == 0) {
            printUsage();
            System.exit(1);
        }
        
        String filename = args[0];
        
        // Check if file exists and has .rix extension
        if (!isValidRixFile(filename)) {
            System.err.println("Error: File must exist and have .rix extension");
            System.exit(1);
        }
        
        try {
            System.out.println("Compiling: " + filename);
            compile(filename);
            
        } catch (IOException e) {
            System.err.println("Error reading file: " + e.getMessage());
            System.exit(1);
        } catch (Exception e) {
            System.err.println("Compilation error: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
    
    /**
     * Main compilation pipeline.
     * For now, this just performs lexical analysis and parsing.
     */
    private static void compile(String filename) throws IOException {
        // Read the source file
        String sourceCode = readFile(filename);
        System.out.println("\nSource code:");
        System.out.println("------------");
        System.out.println(sourceCode);
        System.out.println();
        
        // Create ANTLR input stream
        CharStream input = CharStreams.fromString(sourceCode);
        
        // Phase 1: Lexical Analysis
        System.out.println("=== LEXICAL ANALYSIS ===");
        performLexicalAnalysis(input);
        
        // Reset input stream for parsing
        input = CharStreams.fromString(sourceCode);
        
        // Phase 2: Parsing
        System.out.println("\n=== PARSING ===");
        performParsing(input);
    }
    
    /**
     * Perform lexical analysis and display tokens.
     */
    private static void performLexicalAnalysis(CharStream input) {
        // Create lexer
        rixLexer lexer = new rixLexer(input);
        
        // Get all tokens
        CommonTokenStream tokens = new CommonTokenStream(lexer);
        tokens.fill(); // Load all tokens
        
        System.out.println("Tokens found:");
        System.out.println("-------------");
        
        for (Token token : tokens.getTokens()) {
            if (token.getType() == Token.EOF) {
                System.out.println("EOF");
                break;
            }
            
            String tokenType = lexer.getVocabulary().getDisplayName(token.getType());
            String tokenText = token.getText();
            int line = token.getLine();
            int column = token.getCharPositionInLine();
            
            System.out.printf("%-12s '%s' at %d:%d%n", 
                tokenType, tokenText, line, column);
        }
        
        System.out.println("Total tokens: " + (tokens.size() - 1)); // -1 for EOF
    }
    
    /**
     * Perform parsing and display parse tree.
     */
    private static void performParsing(CharStream input) {
        // Create lexer and parser
        rixLexer lexer = new rixLexer(input);
        CommonTokenStream tokens = new CommonTokenStream(lexer);
        rixParser parser = new rixParser(tokens);
        
        // Add error listener to catch syntax errors
        parser.removeErrorListeners(); // Remove default console error listener
        parser.addErrorListener(new RixErrorListener());
        
        // Parse starting from the 'program' rule
        ParseTree tree = parser.program();
        
        // Display parse tree
        System.out.println("Parse tree:");
        System.out.println("-----------");
        System.out.println(tree.toStringTree(parser));
        
        // Count syntax errors
        int syntaxErrors = parser.getNumberOfSyntaxErrors();
        if (syntaxErrors == 0) {
            System.out.println("\n✓ Parsing completed successfully!");
        } else {
            System.out.println("\n✗ Parsing completed with " + syntaxErrors + " error(s)");
        }
    }
    
    /**
     * Custom error listener for better error reporting.
     */
    private static class RixErrorListener extends BaseErrorListener {
        @Override
        public void syntaxError(Recognizer<?, ?> recognizer, 
                              Object offendingSymbol, 
                              int line, 
                              int charPositionInLine, 
                              String msg, 
                              RecognitionException e) {
            System.err.printf("Syntax error at line %d:%d - %s%n", 
                line, charPositionInLine, msg);
        }
    }
    
    /**
     * Read entire file content as string.
     */
    private static String readFile(String filename) throws IOException {
        Path path = Paths.get(filename);
        return Files.readString(path);
    }
    
    /**
     * Check if the file exists and has .rix extension.
     */
    private static boolean isValidRixFile(String filename) {
        Path path = Paths.get(filename);
        return Files.exists(path) && 
               Files.isRegularFile(path) && 
               filename.toLowerCase().endsWith(".rix");
    }
    
    /**
     * Print usage information.
     */
    private static void printUsage() {
        System.out.println("Usage: java " + RixCompiler.class.getName() + " <file.rix>");
        System.out.println();
        System.out.println("Arguments:");
        System.out.println("  <file.rix>  Path to the Rix source file to compile");
        System.out.println();
        System.out.println("Examples:");
        System.out.println("  java " + RixCompiler.class.getName() + " hello.rix");
        System.out.println("  java " + RixCompiler.class.getName() + " examples/test.rix");
    }
}
