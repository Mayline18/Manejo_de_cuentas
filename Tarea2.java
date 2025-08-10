package tarea2;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.text.Normalizer;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

public class Tarea2 extends JFrame {
    private JTextArea textArea;
    private File currentFile = null;

    public Tarea2() {
        setTitle("Analizador de Texto - Clave Murciélago");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);
        initUI();
    }

    private void initUI() {
        textArea = new JTextArea();
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
        JScrollPane scroll = new JScrollPane(textArea);
        add(scroll, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton processBtn = new JButton("Procesar");
        processBtn.addActionListener(e -> procesarTexto());
        bottom.add(processBtn);
        add(bottom, BorderLayout.SOUTH);

        JMenuBar menuBar = new JMenuBar();

        JMenu archivoMenu = new JMenu("Archivo");
        JMenuItem abrirItem = new JMenuItem("Abrir...");
        abrirItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_O, InputEvent.CTRL_DOWN_MASK));
        abrirItem.addActionListener(e -> abrirArchivo());
        JMenuItem guardarItem = new JMenuItem("Guardar");
        guardarItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_S, InputEvent.CTRL_DOWN_MASK));
        guardarItem.addActionListener(e -> guardarArchivo(false));
        JMenuItem guardarComoItem = new JMenuItem("Guardar como...");
        guardarComoItem.addActionListener(e -> guardarArchivo(true));
        archivoMenu.add(abrirItem);
        archivoMenu.add(guardarItem);
        archivoMenu.add(guardarComoItem);

        JMenu editarMenu = new JMenu("Editar");
        JMenuItem copiarItem = new JMenuItem("Copiar");
        copiarItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_C, InputEvent.CTRL_DOWN_MASK));
        copiarItem.addActionListener(e -> textArea.copy());
        JMenuItem cortarItem = new JMenuItem("Cortar");
        cortarItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_X, InputEvent.CTRL_DOWN_MASK));
        cortarItem.addActionListener(e -> textArea.cut());
        JMenuItem pegarItem = new JMenuItem("Pegar");
        pegarItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_V, InputEvent.CTRL_DOWN_MASK));
        pegarItem.addActionListener(e -> textArea.paste());
        JMenuItem buscarItem = new JMenuItem("Buscar...");
        buscarItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F, InputEvent.CTRL_DOWN_MASK));
        buscarItem.addActionListener(e -> buscarTexto());
        JMenuItem reemplazarItem = new JMenuItem("Reemplazar...");
        reemplazarItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_H, InputEvent.CTRL_DOWN_MASK));
        reemplazarItem.addActionListener(e -> reemplazarTexto());

        editarMenu.add(copiarItem);
        editarMenu.add(cortarItem);
        editarMenu.add(pegarItem);
        editarMenu.addSeparator();
        editarMenu.add(buscarItem);
        editarMenu.add(reemplazarItem);

        menuBar.add(archivoMenu);
        menuBar.add(editarMenu);
        setJMenuBar(menuBar);
    }

    private void abrirArchivo() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("Archivos de texto (*.txt)", "txt"));
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File f = chooser.getSelectedFile();
            try (BufferedReader br = new BufferedReader(new FileReader(f))) {
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) {
                    sb.append(line).append("\n");
                }
                textArea.setText(sb.toString());
                currentFile = f;
                setTitle("Analizador de Texto - " + currentFile.getName());
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Error al abrir archivo:\n" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void guardarArchivo(boolean guardarComo) {
        if (currentFile == null || guardarComo) {
            JFileChooser chooser = new JFileChooser();
            chooser.setFileFilter(new FileNameExtensionFilter("Archivos de texto (*.txt)", "txt"));
            if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                File f = chooser.getSelectedFile();
                if (!f.getName().toLowerCase().endsWith(".txt")) {
                    f = new File(f.getParentFile(), f.getName() + ".txt");
                }
                currentFile = f;
            } else {
                return;
            }
        }
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(currentFile))) {
            bw.write(textArea.getText());
            setTitle("Analizador de Texto - " + currentFile.getName());
            JOptionPane.showMessageDialog(this, "Archivo guardado correctamente.", "Guardado", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error al guardar archivo:\n" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void buscarTexto() {
        String texto = textArea.getText();
        if (texto.isEmpty()) {
            JOptionPane.showMessageDialog(this, "El área de texto está vacía.", "Buscar", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String palabra = JOptionPane.showInputDialog(this, "Ingrese la palabra o texto a buscar:", "Buscar", JOptionPane.QUESTION_MESSAGE);
        if (palabra == null || palabra.isEmpty()) return;

        String lower = texto.toLowerCase();
        String target = palabra.toLowerCase();
        int index = lower.indexOf(target);
        if (index < 0) {
            JOptionPane.showMessageDialog(this, "No se encontró: " + palabra, "Buscar", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int count = 0, pos = 0;
        while ((pos = lower.indexOf(target, pos)) >= 0) {
            count++;
            pos += target.length();
        }
        textArea.requestFocus();
        textArea.select(index, index + palabra.length());
        JOptionPane.showMessageDialog(this, "Se encontraron " + count + " ocurrencias de: " + palabra, "Buscar", JOptionPane.INFORMATION_MESSAGE);
    }

    private void reemplazarTexto() {
        String texto = textArea.getText();
        if (texto.isEmpty()) {
            JOptionPane.showMessageDialog(this, "El área de texto está vacía.", "Reemplazar", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        JPanel panel = new JPanel(new GridLayout(2, 2));
        JTextField buscarField = new JTextField();
        JTextField reemplazarField = new JTextField();
        panel.add(new JLabel("Buscar:"));
        panel.add(buscarField);
        panel.add(new JLabel("Reemplazar por:"));
        panel.add(reemplazarField);
        if (JOptionPane.showConfirmDialog(this, panel, "Reemplazar", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;

        String buscar = buscarField.getText();
        String reemplazar = reemplazarField.getText();
        if (buscar.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Texto a buscar vacío.", "Reemplazar", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String lowerText = texto.toLowerCase();
        String lowerBuscar = buscar.toLowerCase();
        int pos = 0, count = 0;
        while ((pos = lowerText.indexOf(lowerBuscar, pos)) >= 0) {
            count++;
            pos += lowerBuscar.length();
        }
        if (count == 0) {
            JOptionPane.showMessageDialog(this, "No se encontraron ocurrencias.", "Reemplazar", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String escaped = java.util.regex.Pattern.quote(buscar);
        String nuevo = texto.replaceAll("(?i)" + escaped, java.util.regex.Matcher.quoteReplacement(reemplazar));
        textArea.setText(nuevo);
        JOptionPane.showMessageDialog(this, "Se reemplazaron " + count + " ocurrencias.", "Reemplazar", JOptionPane.INFORMATION_MESSAGE);
    }

    private void procesarTexto() {
        String original = textArea.getText();
        if (original == null) original = "";
        int charactersTotal = original.length();
        int charactersNoSpaces = original.replace(" ", "").length();
        String[] lines = original.split("\\R");
        int lineCount = original.isEmpty() ? 0 : lines.length;

        String trimmed = original.trim();
        int wordCount = trimmed.isEmpty() ? 0 : trimmed.split("\\s+").length;

        int vowels = 0, consonants = 0;
        String normalized = Normalizer.normalize(original, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        for (char c : normalized.toCharArray()) {
            if (Character.isLetter(c)) {
                if ("aeiouAEIOU".indexOf(c) >= 0) vowels++;
                else consonants++;
            }
        }

        Map<String, Integer> freq = new HashMap<>();
        String[] tokens = normalized.toLowerCase().split("\\W+");
        for (String t : tokens) {
            if (!t.isEmpty()) freq.put(t, freq.getOrDefault(t, 0) + 1);
        }
        List<Map.Entry<String, Integer>> topWords = freq.entrySet()
                .stream().sorted((a, b) -> b.getValue() - a.getValue())
                .limit(5).toList();

        String murcielago = traducirMurcielago(original);

        StringBuilder sb = new StringBuilder();
        sb.append("Líneas: ").append(lineCount).append("\n");
        sb.append("Palabras: ").append(wordCount).append("\n");
        sb.append("Caracteres (total): ").append(charactersTotal).append("\n");
        sb.append("Caracteres (sin espacios): ").append(charactersNoSpaces).append("\n");
        sb.append("Vocales: ").append(vowels).append("\n");
        sb.append("Consonantes: ").append(consonants).append("\n\n");
        sb.append("Palabras más frecuentes:\n");
        topWords.forEach(e -> sb.append("  ").append(e.getKey()).append(": ").append(e.getValue()).append("\n"));
        sb.append("\nTraducción Murciélago:\n").append(murcielago);

        JTextArea resultArea = new JTextArea(sb.toString());
        resultArea.setEditable(false);
        resultArea.setLineWrap(true);
        resultArea.setWrapStyleWord(true);
        JScrollPane sp = new JScrollPane(resultArea);
        sp.setPreferredSize(new Dimension(600, 400));
        JOptionPane.showMessageDialog(this, sp, "Resultados", JOptionPane.INFORMATION_MESSAGE);
    }

    private String traducirMurcielago(String texto) {
        String normalized = Normalizer.normalize(texto, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        Map<Character, Character> map = Map.of(
                'm','0','u','1','r','2','c','3','i','4','e','5','l','6','a','7','g','8','o','9'
        );
        StringBuilder out = new StringBuilder();
        for (char ch : normalized.toCharArray()) {
            char lower = Character.toLowerCase(ch);
            out.append(map.getOrDefault(lower, ch));
        }
        return out.toString();
    }

    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) {}
        SwingUtilities.invokeLater(() -> new Tarea2().setVisible(true));
    }
}
