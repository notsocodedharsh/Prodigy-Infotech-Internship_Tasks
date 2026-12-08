import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

/**
 * Temperature Converter with a Swing GUI.
 * Converts between Celsius, Fahrenheit, and Kelvin.
 */
public class TemperatureConverter extends JFrame {

    private enum Unit {
        CELSIUS("Celsius", "°C", -273.15),
        FAHRENHEIT("Fahrenheit", "°F", -459.67),
        KELVIN("Kelvin", "K", 0.0);

        final String label;
        final String symbol;
        final double absoluteZero;

        Unit(String label, String symbol, double absoluteZero) {
            this.label = label;
            this.symbol = symbol;
            this.absoluteZero = absoluteZero;
        }

        @Override
        public String toString() {
            return label + " (" + symbol + ")";
        }
    }

    private final JTextField inputField = new JTextField(10);
    private final JComboBox<Unit> unitBox = new JComboBox<>(Unit.values());
    private final JLabel resultLabel1 = new JLabel(" ");
    private final JLabel resultLabel2 = new JLabel(" ");
    private final JLabel messageLabel = new JLabel(" ");

    public TemperatureConverter() {
        super("Temperature Converter");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        buildUi();
        pack();
        setMinimumSize(getSize());
        setLocationRelativeTo(null); // centre on screen
    }

    private void buildUi() {
        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        // --- Title ---
        JLabel title = new JLabel("Temperature Converter", SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 18f));
        root.add(title, BorderLayout.NORTH);

        // --- Input area ---
        JPanel inputPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0;
        inputPanel.add(new JLabel("Temperature:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        inputPanel.add(inputField, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.fill = GridBagConstraints.NONE;
        inputPanel.add(new JLabel("Original unit:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        inputPanel.add(unitBox, gbc);

        JButton convertButton = new JButton("Convert");
        JButton clearButton = new JButton("Clear");
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        buttons.add(convertButton);
        buttons.add(clearButton);
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.NONE; gbc.anchor = GridBagConstraints.CENTER;
        inputPanel.add(buttons, gbc);

        // --- Results area ---
        JPanel resultPanel = new JPanel(new GridLayout(3, 1, 0, 4));
        resultPanel.setBorder(BorderFactory.createTitledBorder("Result"));
        Font resultFont = resultLabel1.getFont().deriveFont(Font.BOLD, 15f);
        resultLabel1.setFont(resultFont);
        resultLabel2.setFont(resultFont);
        messageLabel.setForeground(new Color(180, 0, 0));
        resultPanel.add(resultLabel1);
        resultPanel.add(resultLabel2);
        resultPanel.add(messageLabel);

        JPanel center = new JPanel(new BorderLayout(0, 10));
        center.add(inputPanel, BorderLayout.NORTH);
        center.add(resultPanel, BorderLayout.CENTER);
        root.add(center, BorderLayout.CENTER);

        setContentPane(root);

        // --- Actions ---
        convertButton.addActionListener(this::onConvert);
        inputField.addActionListener(this::onConvert); // pressing Enter converts
        clearButton.addActionListener(e -> {
            inputField.setText("");
            clearResults();
            inputField.requestFocusInWindow();
        });
        getRootPane().setDefaultButton(convertButton);
    }

    private void onConvert(ActionEvent e) {
        clearResults();

        String text = inputField.getText().trim();
        if (text.isEmpty()) {
            messageLabel.setText("Please enter a temperature value.");
            return;
        }

        double value;
        try {
            value = Double.parseDouble(text);
        } catch (NumberFormatException ex) {
            messageLabel.setText("\"" + text + "\" is not a valid number.");
            return;
        }

        Unit from = (Unit) unitBox.getSelectedItem();
        if (value < from.absoluteZero) {
            messageLabel.setText("Below absolute zero (" + from.absoluteZero + " " + from.symbol + ").");
            return;
        }

        double celsius = toCelsius(value, from);
        JLabel[] outputs = {resultLabel1, resultLabel2};
        int i = 0;
        for (Unit target : Unit.values()) {
            if (target == from) continue;
            double converted = fromCelsius(celsius, target);
            outputs[i++].setText(String.format("%.2f %s  (%s)", converted, target.symbol, target.label));
        }
    }

    private void clearResults() {
        resultLabel1.setText(" ");
        resultLabel2.setText(" ");
        messageLabel.setText(" ");
    }

    private static double toCelsius(double value, Unit unit) {
        switch (unit) {
            case FAHRENHEIT: return (value - 32) * 5.0 / 9.0;
            case KELVIN:     return value - 273.15;
            default:         return value;
        }
    }

    private static double fromCelsius(double celsius, Unit unit) {
        switch (unit) {
            case FAHRENHEIT: return celsius * 9.0 / 5.0 + 32;
            case KELVIN:     return celsius + 273.15;
            default:         return celsius;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // fall back to default look and feel
            }
            new TemperatureConverter().setVisible(true);
        });
    }
}
