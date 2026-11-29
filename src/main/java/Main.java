import picocli.CommandLine;

import static java.lang.IO.print;
import static java.lang.IO.println;

void main() {
    try (Scanner scanner = new Scanner(System.in)) {
    println("Pokemon CLI ready. Type 'get <name>' or 'exit' to quit.");
    while (true) {
        print("> ");
        if (!scanner.hasNextLine()) {
            break;
        }
        String line = scanner.nextLine().trim();
        if (line.isEmpty()) {
            continue;
        }
        if (line.equalsIgnoreCase("exit") || line.equalsIgnoreCase("quit")) {
            break;
        }
        String[] args = line.split("\\s+");
        new CommandLine(new MainCLI()).execute(args);
    }
}
}