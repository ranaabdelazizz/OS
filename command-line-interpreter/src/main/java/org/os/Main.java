package org.os;
import java.io.*;
import java.nio.file.*;
import java.util.Scanner;
import java.util.Arrays;
import org.os.Commands;


public class Main {
    private static Path currentDirectory = Paths.get(System.getProperty("user.dir"));

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Commands commands = new Commands();

        System.out.println("Welcome to our Command line interpreter using Java. Type 'help' for available commands.");

        while (true) {
            System.out.print(currentDirectory + " > ");
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) {
                continue;
            }
            String[] command = input.split("\\s+");

            if(input.contains(">")) {
                commands.redirect(input);
                continue;
            }

            try {


                switch (command[0]) {
                    case "exit":
                        System.out.println("Exiting CLI...");
                        scanner.close();
                        return;
                    case "help":
                        commands.help();
                        break;
                    case "pwd":
                        commands.pwd(currentDirectory);
                        break;
                    case "cd":
                        currentDirectory = commands.cd(command, currentDirectory);
                        break;
                    case "ls":
                    {
                        boolean showAll = false;
                        boolean recursive = false;
                        for (int i = 1; i < command.length; i++) {
                            if (command[i].startsWith("-")) {
                                showAll |= command[i].contains("a");
                                recursive |= command[i].contains("r");
                            }
                        }
                        if (recursive) {
                            commands.lsr(currentDirectory);
                        } else if (showAll) {
                            commands.lsa(currentDirectory);
                        } else {
                            commands.ls(currentDirectory);
                        }
                        break;
                    }
                    case "ls-a":
                        commands.lsa(currentDirectory);
                        break;
                    case "ls-r":
                        commands.lsr(currentDirectory);
                        break;
                    case "mkdir":
                        commands.mkdir(command, currentDirectory);
                        break;
                    case "rmdir":
                        commands.rmdir(command, currentDirectory);
                        break;
                    case "touch":
                        if (command.length > 1) {
                            commands.touch(command[1], currentDirectory); // Pass only the second element
                        } else {
                            System.out.println("Usage: touch <filename>");
                        }
                        break;
                    case "mv":
                        commands.mv(command, currentDirectory);
                        break;
                    case "rm":
                        if (command.length > 1) {
                            commands.rm(command[1], currentDirectory); // Pass only the second element
                        } else {
                            System.out.println("Usage: rm <filename>");
                        }
                        break;
                    case "cat":
                        commands.cat(command, currentDirectory);
                        break;
                    case "grep":
                        if (command.length >= 3) {
                            commands.grep(command, currentDirectory); // Pass the full command array
                        } else {
                            System.out.println("Usage: grep <pattern> <filename>");
                        }
                        break;
                    case "zip":
                        if (command.length >= 3) {
                            commands.zip(command, currentDirectory);
                        } else {
                            System.out.println("Usage: zip <archive_name> <file1> [file2] ...");
                        }
                        break;
                    case "unzip":
                        if (command.length >= 2) {
                            commands.unzip(command, currentDirectory);
                        } else {
                            System.out.println("Usage: unzip <archive_name> [destination_directory]");
                        }
                        break;
                    case "cp":
                        commands.cp(command, currentDirectory);
                        break;
                    case "echo":
                        commands.echo(command, currentDirectory);
                        break;

                    default:
                        System.out.println("Unknown command: '" + command[0] + "' , please try again or use 'help' to browse available commands.");
                }
            } catch (Exception e) {
                // Handle generic exceptions, including IOException if thrown from any command methods
                System.err.println("An error occurred: " + e.getMessage());
            }
        }
    }
}
