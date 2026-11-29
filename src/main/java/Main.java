import picocli.CommandLine;

import static java.lang.IO.println;

void main() {
    new CommandLine(new MainCLI()).execute();
}