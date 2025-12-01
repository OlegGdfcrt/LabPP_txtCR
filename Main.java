import java.io.*;
import java.util.*;

class FileHandler {
    private String inputFileName;
    private String outputFileName;

    public FileHandler(String inputFileName, String outputFileName) {
        this.inputFileName = inputFileName;
        this.outputFileName = outputFileName;
    }

    public String readText() throws IOException {
        StringBuilder text = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new FileReader(inputFileName))) {
            String line;
            while ((line = reader.readLine()) != null) {
                text.append(line).append("\n");
            }
        }
        return text.toString();
    }

    public void writeText(String text) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(outputFileName))) {
            writer.write(text);
        }
    }
}

class TextJustifier {
    private int lineWidth;

    public TextJustifier(int lineWidth) {
        this.lineWidth = lineWidth;
    }

    public String justifyText(String text) {
        String[] paragraphs = text.split("\n", -1);
        List<String> justifiedLines = new ArrayList<>();

        for (String paragraph : paragraphs) {
            List<String> tokens = tokenize(paragraph);
            List<String> currentLine = new ArrayList<>();
            int currentLineLength = 0;

            for (String token : tokens) {
                boolean isWord = !token.trim().isEmpty();

                if (isWord) {
                    int potentialLength = currentLineLength + token.length();

                    if (potentialLength <= lineWidth) {
                        currentLine.add(token);
                        currentLineLength += token.length();
                    } else {
                        if (!currentLine.isEmpty()) {
                            String justifiedLine = justifyLine(currentLine, currentLineLength, false);
                            justifiedLines.add(justifiedLine);
                        }

                        if (token.length() > lineWidth) {
                            List<String> brokenWords = breakLongWord(token, lineWidth);
                            for (String wordPart : brokenWords) {
                                justifiedLines.add(wordPart);
                            }
                            currentLine.clear();
                            currentLineLength = 0;
                        } else {
                            currentLine.clear();
                            currentLine.add(token);
                            currentLineLength = token.length();
                        }
                    }
                } else {
                    if (!currentLine.isEmpty()) {
                        int potentialLength = currentLineLength + token.length();
                        if (potentialLength <= lineWidth) {
                            currentLine.add(token);
                            currentLineLength += token.length();
                        } else {
                            String justifiedLine = justifyLine(currentLine, currentLineLength, false);
                            justifiedLines.add(justifiedLine);
                            currentLine.clear();
                            currentLineLength = 0;
                        }
                    }
                }
            }

            if (!currentLine.isEmpty()) {
                String justifiedLine = justifyLine(currentLine, currentLineLength, true);
                justifiedLines.add(justifiedLine);
            }

            justifiedLines.add("");
        }

        if (!justifiedLines.isEmpty() && justifiedLines.get(justifiedLines.size() - 1).isEmpty()) {
            justifiedLines.remove(justifiedLines.size() - 1);
        }

        return String.join("\n", justifiedLines);
    }

    private List<String> tokenize(String text) {
        List<String> tokens = new ArrayList<>();
        StringBuilder currentToken = new StringBuilder();
        boolean inWord = false;

        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);

            if (Character.isWhitespace(c)) {
                if (inWord) {
                    tokens.add(currentToken.toString());
                    currentToken = new StringBuilder();
                    inWord = false;
                }
                currentToken.append(c);
            } else {
                if (!inWord) {
                    if (currentToken.length() > 0) {
                        tokens.add(currentToken.toString());
                        currentToken = new StringBuilder();
                    }
                    inWord = true;
                }
                currentToken.append(c);
            }
        }

        if (currentToken.length() > 0) {
            tokens.add(currentToken.toString());
        }

        return tokens;
    }

    private List<String> breakLongWord(String word, int width) {
        List<String> parts = new ArrayList<>();
        int start = 0;

        while (start < word.length()) {
            int end = Math.min(start + width, word.length());
            parts.add(word.substring(start, end));
            start = end;
        }

        return parts;
    }

    private String justifyLine(List<String> tokens, int lineLength, boolean isLastLine) {
        List<String> words = new ArrayList<>();
        for (String token : tokens) {
            if (!token.trim().isEmpty()) {
                words.add(token.trim());
            }
        }

        if (words.size() == 0) {
            return "";
        }

        if (words.size() == 1 || isLastLine) {
            StringBuilder line = new StringBuilder();
            for (String token : tokens) {
                line.append(token);
            }
            return line.toString();
        }

        int wordsLength = 0;
        for (String word : words) {
            wordsLength += word.length();
        }

        int totalSpacesNeeded = lineWidth - wordsLength;
        int gapsCount = words.size() - 1;

        if (gapsCount == 0) {
            return words.get(0);
        }

        int baseSpaces = totalSpacesNeeded / gapsCount;
        int extraSpaces = totalSpacesNeeded % gapsCount;

        StringBuilder justifiedLine = new StringBuilder();

        for (int i = 0; i < words.size(); i++) {
            justifiedLine.append(words.get(i));

            if (i < gapsCount) {
                for (int j = 0; j < baseSpaces; j++) {
                    justifiedLine.append(' ');
                }

                if (i < extraSpaces) {
                    justifiedLine.append(' ');
                }
            }
        }

        return justifiedLine.toString();
    }
}

class TextAlignment {
    public static void main(String[] args) throws IOException {
        Scanner scanner = new Scanner(System.in);

        System.out.print("Введите ширину строки для выравнивания: ");
        int width = scanner.nextInt();

        FileHandler fileHandler = new FileHandler("input.txt", "output.txt");
        TextJustifier justifier = new TextJustifier(width);

        String inputText = fileHandler.readText();
        String justifiedText = justifier.justifyText(inputText);

        fileHandler.writeText(justifiedText);

        scanner.close();
    }
}