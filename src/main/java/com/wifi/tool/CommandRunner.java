package com.wifi.tool;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

public class CommandRunner {
    public String runCommand(String... commandParts) throws IOException {
        ProcessBuilder builder = new ProcessBuilder(commandParts);
        builder.redirectErrorStream(true);

        Process process = builder.start();
        
        StringBuilder output = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                output.append(line).append(System.lineSeparator());
            }
        }

        return output.toString();
    }
    
    public String[] getSampleCommand() {
        String os = System.getProperty("os.name").toLowerCase();
        if (os.contains("win")) {
            return new String[] { "whoami" };
        } else {
            return new String[] { "whoami" };
        }
    }
}
