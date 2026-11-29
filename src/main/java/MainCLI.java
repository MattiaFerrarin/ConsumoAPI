import picocli.CommandLine;

import java.io.IOException;

import static java.lang.IO.println;

@CommandLine.Command(name = "pokemon", mixinStandardHelpOptions = true, version = "1.0", description = "Pokemon CLI")
public class MainCLI implements Runnable {
    @CommandLine.Parameters(index = "0", description = "Command: get")
    private String command;

    @CommandLine.Parameters(index = "1", description = "Parameter: pokemon name")
    private String parameter;

    @Override
    public void run(){
        API api = new API();
        parameter = parameter.toLowerCase();
        switch (command.toLowerCase()){
            case "get":
                Pokemon pokemon;
                try {
                    pokemon = api.getPokemonByName(parameter);
                    println(pokemon);
                } catch (IOException e) {
                    println("IOException: "+e.getMessage());
                    return;
                } catch (InterruptedException e) {
                    println("InterruptedException: "+e.getMessage());
                    return;
                }
        }
    }
}
