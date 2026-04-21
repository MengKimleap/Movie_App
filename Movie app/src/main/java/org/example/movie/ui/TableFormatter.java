package org.example.movie.ui;

import java.util.ArrayList;
import java.util.List;

public class TableFormatter {
    public String render(List<String> headers, List<List<String>> rows) {
        int columns = headers.size();
        int[] widths = new int[columns];

        for (int i = 0; i < columns; i++) {
            widths[i] = headers.get(i).length();
        }
        for (List<String> row : rows) {
            for (int i = 0; i < columns; i++) {
                String value = i < row.size() ? row.get(i) : "";
                widths[i] = Math.max(widths[i], value.length());
            }
        }

        StringBuilder out = new StringBuilder();
        String border = border(widths);
        out.append(border).append(System.lineSeparator());
        out.append(renderRow(headers, widths)).append(System.lineSeparator());
        out.append(border).append(System.lineSeparator());

        for (List<String> row : rows) {
            out.append(renderRow(padRow(row, columns), widths)).append(System.lineSeparator());
        }

        out.append(border);
        return out.toString();
    }

    private List<String> padRow(List<String> row, int columns) {
        List<String> padded = new ArrayList<>(columns);
        for (int i = 0; i < columns; i++) {
            padded.add(i < row.size() ? row.get(i) : "");
        }
        return padded;
    }

    private String renderRow(List<String> row, int[] widths) {
        StringBuilder sb = new StringBuilder("|");
        for (int i = 0; i < widths.length; i++) {
            String value = row.get(i);
            sb.append(' ').append(padRight(value, widths[i])).append(" |");
        }
        return sb.toString();
    }

    private String border(int[] widths) {
        StringBuilder sb = new StringBuilder("+");
        for (int width : widths) {
            sb.append("-").append("-".repeat(width)).append("-+");
        }
        return sb.toString();
    }

    private String padRight(String value, int width) {
        if (value.length() >= width) {
            return value;
        }
        return value + " ".repeat(width - value.length());
    }
}

