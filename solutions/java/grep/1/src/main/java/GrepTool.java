import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

class GrepTool {

    String grep(String expression, List<String> flags, List<String> files) {
        Set<String> activeFlags = new HashSet<>(flags);

        boolean lineNumbers     = activeFlags.contains("-n");
        boolean onlyFilenames   = activeFlags.contains("-l");
        boolean caseInsensitive = activeFlags.contains("-i");
        boolean invertMatch     = activeFlags.contains("-v");
        boolean matchEntire     = activeFlags.contains("-x");
        boolean multipleFiles   = files.size() > 1;

        String target = caseInsensitive ? expression.toLowerCase() : expression;
        List<String> results = new ArrayList<>();

        for (String file : files) {
            List<String> lines;
            try {
                lines = Files.readAllLines(Path.of(file));
            } catch (IOException e) {
                throw new RuntimeException("Erro ao ler o arquivo: " + file, e);
            }

            for (int i = 0; i < lines.size(); i++) {
                String originalLine = lines.get(i);
                String candidate = caseInsensitive ? originalLine.toLowerCase() : originalLine;

                boolean isMatch = matchEntire
                        ? candidate.equals(target)
                        : candidate.contains(target);

                if (invertMatch) {
                    isMatch = !isMatch;
                }

                if (isMatch) {
                    if (onlyFilenames) {
                        results.add(file);
                        break; // Curto-circuito: pula para o próximo arquivo
                    }

                    StringBuilder output = new StringBuilder();
                    if (multipleFiles) {
                        output.append(file).append(":");
                    }
                    if (lineNumbers) {
                        output.append(i + 1).append(":");
                    }
                    output.append(originalLine);

                    results.add(output.toString());
                }
            }
        }

        return String.join("\n", results);
    }
}