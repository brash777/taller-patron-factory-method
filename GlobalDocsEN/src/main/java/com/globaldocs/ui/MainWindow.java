package com.globaldocs.ui;

import com.globaldocs.batch.BatchProcessor;
import com.globaldocs.batch.BatchResult;
import com.globaldocs.factory.DocumentProcessorFactory;
import com.globaldocs.factory.FactoryRegistry;
import com.globaldocs.model.*;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class MainWindow extends JFrame {

    private static final Color BG_DARK        = new Color(15, 17, 26);
    private static final Color BG_PANEL       = new Color(22, 25, 37);
    private static final Color BG_CARD        = new Color(30, 34, 50);
    private static final Color ACCENT_BLUE    = new Color(64, 130, 255);
    private static final Color ACCENT_GREEN   = new Color(52, 199, 89);
    private static final Color ACCENT_RED     = new Color(255, 69, 58);
    private static final Color ACCENT_YELLOW  = new Color(255, 214, 10);
    private static final Color TEXT_PRIMARY   = new Color(235, 237, 250);
    private static final Color TEXT_SECONDARY = new Color(130, 140, 170);
    private static final Color BORDER_COLOR   = new Color(45, 50, 70);

    private static final Font FONT_TITLE  = new Font("SansSerif", Font.BOLD, 22);
    private static final Font FONT_HEADER = new Font("SansSerif", Font.BOLD, 13);
    private static final Font FONT_BODY   = new Font("SansSerif", Font.PLAIN, 13);
    private static final Font FONT_MONO   = new Font("Monospaced", Font.PLAIN, 12);
    private static final Font FONT_SMALL  = new Font("SansSerif", Font.PLAIN, 11);

    private JComboBox<Country> comboCountry;
    private JComboBox<DocumentType> comboType;
    private JComboBox<FileFormat> comboFormat;
    private JTextField fieldName;
    private JTextField fieldSize;
    private JTextArea areaLogs;
    private JTable documentTable;
    private DefaultTableModel tableModel;
    private JLabel labelStats;
    private JPanel panelBatchQueue;
    private JLabel labelQueueCount;

    private final List<ProcessingResult> history = new ArrayList<>();
    private final BatchProcessor batchProcessor = new BatchProcessor();

    public MainWindow() {
        setTitle("GlobalDocs Solutions - Business Document Processing System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1280, 820);
        setMinimumSize(new Dimension(1000, 700));
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_DARK);
        setLayout(new BorderLayout(0, 0));
        buildUI();
        setVisible(true);
    }

    private void buildUI() {
        add(buildHeader(), BorderLayout.NORTH);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                buildLeftPanel(), buildRightPanel());
        splitPane.setDividerLocation(400);
        splitPane.setDividerSize(4);
        splitPane.setBorder(null);
        splitPane.setBackground(BG_DARK);
        add(splitPane, BorderLayout.CENTER);

        add(buildStatusBar(), BorderLayout.SOUTH);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout(20, 0));
        header.setBackground(BG_PANEL);
        header.setBorder(new CompoundBorder(
                new MatteBorder(0, 0, 1, 0, BORDER_COLOR),
                new EmptyBorder(14, 24, 14, 24)));

        JPanel titleGroup = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        titleGroup.setBackground(BG_PANEL);

        JLabel dot = new JLabel("●");
        dot.setForeground(ACCENT_BLUE);
        dot.setFont(new Font("SansSerif", Font.BOLD, 18));

        JLabel title = new JLabel("GlobalDocs Solutions");
        title.setFont(FONT_TITLE);
        title.setForeground(TEXT_PRIMARY);

        JLabel subtitle = new JLabel("  |  Business Document Processing System");
        subtitle.setFont(FONT_BODY);
        subtitle.setForeground(TEXT_SECONDARY);

        titleGroup.add(dot);
        titleGroup.add(title);
        titleGroup.add(subtitle);
        header.add(titleGroup, BorderLayout.WEST);

        JPanel badgeGroup = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        badgeGroup.setBackground(BG_PANEL);
        for (Country c : Country.values()) {
            badgeGroup.add(buildBadge(c.getCode()));
        }
        header.add(badgeGroup, BorderLayout.EAST);

        return header;
    }

    private JLabel buildBadge(String text) {
        JLabel badge = new JLabel(text);
        badge.setFont(new Font("SansSerif", Font.BOLD, 11));
        badge.setForeground(TEXT_SECONDARY);
        badge.setBorder(new CompoundBorder(
                new LineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(3, 8, 3, 8)));
        badge.setOpaque(true);
        badge.setBackground(BG_CARD);
        return badge;
    }

    private JPanel buildLeftPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(BG_DARK);
        panel.setBorder(new EmptyBorder(16, 16, 16, 8));
        panel.add(buildFormCard(), BorderLayout.NORTH);
        panel.add(buildBatchCard(), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildFormCard() {
        JPanel card = createCard("New Document");

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(BG_CARD);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 4, 5, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        fieldName    = createTextField("e.g. Invoice-2024-001.pdf");
        comboCountry = createComboBox(Country.values());
        comboType    = createComboBox(DocumentType.values());
        comboFormat  = createComboBox(FileFormat.values());
        fieldSize    = createTextField("e.g. 2048000");

        addFormRow(form, gbc, 0, "File name:", fieldName);
        addFormRow(form, gbc, 1, "Country:", comboCountry);
        addFormRow(form, gbc, 2, "Document type:", comboType);
        addFormRow(form, gbc, 3, "Format:", comboFormat);
        addFormRow(form, gbc, 4, "Size (bytes):", fieldSize);

        JPanel buttons = new JPanel(new GridLayout(1, 2, 8, 0));
        buttons.setBackground(BG_CARD);
        buttons.setBorder(new EmptyBorder(8, 0, 0, 0));

        JButton btnProcess  = createButton("Process Document", ACCENT_BLUE);
        JButton btnAddBatch = createButton("Add to Batch", BG_PANEL);

        btnProcess.addActionListener(e -> onProcessDocument());
        btnAddBatch.addActionListener(e -> onAddToBatch());

        buttons.add(btnProcess);
        buttons.add(btnAddBatch);

        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2;
        gbc.insets = new Insets(10, 4, 0, 4);
        form.add(buttons, gbc);

        card.add(form, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildBatchCard() {
        JPanel card = createCard("Batch Processing");

        labelQueueCount = new JLabel("Queue: 0 documents");
        labelQueueCount.setFont(FONT_SMALL);
        labelQueueCount.setForeground(TEXT_SECONDARY);

        panelBatchQueue = new JPanel();
        panelBatchQueue.setLayout(new BoxLayout(panelBatchQueue, BoxLayout.Y_AXIS));
        panelBatchQueue.setBackground(new Color(18, 20, 32));
        panelBatchQueue.setBorder(new EmptyBorder(8, 8, 8, 8));

        JScrollPane scroll = new JScrollPane(panelBatchQueue);
        scroll.getViewport().setBackground(new Color(18, 20, 32));
        scroll.setBorder(new LineBorder(BORDER_COLOR, 1));
        scroll.setPreferredSize(new Dimension(0, 120));

        JButton btnRunBatch = createButton("Run Full Batch", ACCENT_GREEN);
        btnRunBatch.addActionListener(e -> onRunBatch());

        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(BG_CARD);
        top.add(labelQueueCount, BorderLayout.WEST);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBackground(BG_CARD);
        bottom.setBorder(new EmptyBorder(8, 0, 0, 0));
        bottom.add(btnRunBatch);

        card.add(top, BorderLayout.NORTH);
        card.add(scroll, BorderLayout.CENTER);
        card.add(bottom, BorderLayout.SOUTH);

        return card;
    }

    private JPanel buildRightPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(BG_DARK);
        panel.setBorder(new EmptyBorder(16, 8, 16, 16));
        panel.add(buildTableCard(), BorderLayout.CENTER);
        panel.add(buildLogsCard(), BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildTableCard() {
        JPanel card = createCard("Processed Documents History");

        String[] columns = {"ID", "Name", "Type", "Format", "Country", "Status", "Code", "Time"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        documentTable = new JTable(tableModel);
        documentTable.setBackground(new Color(18, 20, 32));
        documentTable.setForeground(TEXT_PRIMARY);
        documentTable.setFont(FONT_SMALL);
        documentTable.setRowHeight(28);
        documentTable.setGridColor(BORDER_COLOR);
        documentTable.setSelectionBackground(new Color(64, 130, 255, 60));
        documentTable.setSelectionForeground(TEXT_PRIMARY);
        documentTable.setShowVerticalLines(false);
        documentTable.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        documentTable.setIntercellSpacing(new Dimension(0, 1));

        JTableHeader tableHeader = documentTable.getTableHeader();
        tableHeader.setBackground(BG_PANEL);
        tableHeader.setForeground(TEXT_SECONDARY);
        tableHeader.setFont(FONT_SMALL);
        tableHeader.setBorder(new MatteBorder(0, 0, 1, 0, BORDER_COLOR));

        documentTable.getColumnModel().getColumn(0).setPreferredWidth(70);
        documentTable.getColumnModel().getColumn(1).setPreferredWidth(200);
        documentTable.getColumnModel().getColumn(2).setPreferredWidth(140);
        documentTable.getColumnModel().getColumn(3).setPreferredWidth(55);
        documentTable.getColumnModel().getColumn(4).setPreferredWidth(80);
        documentTable.getColumnModel().getColumn(5).setPreferredWidth(80);
        documentTable.getColumnModel().getColumn(6).setPreferredWidth(160);
        documentTable.getColumnModel().getColumn(7).setPreferredWidth(60);

        documentTable.setDefaultRenderer(Object.class, new StatusCellRenderer());
        documentTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = documentTable.getSelectedRow();
                if (row >= 0 && row < history.size()) {
                    showResultLogs(history.get(row));
                }
            }
        });

        JScrollPane scroll = new JScrollPane(documentTable);
        scroll.setBorder(new LineBorder(BORDER_COLOR, 1));
        scroll.getViewport().setBackground(new Color(18, 20, 32));

        labelStats = new JLabel("Total: 0  |  Successful: 0  |  Failed: 0  |  Rate: 0.0%");
        labelStats.setFont(FONT_SMALL);
        labelStats.setForeground(TEXT_SECONDARY);
        labelStats.setBorder(new EmptyBorder(6, 0, 0, 0));

        card.add(scroll, BorderLayout.CENTER);
        card.add(labelStats, BorderLayout.SOUTH);

        return card;
    }

    private JPanel buildLogsCard() {
        JPanel card = createCard("Processing Detail");
        card.setPreferredSize(new Dimension(0, 210));

        areaLogs = new JTextArea();
        areaLogs.setEditable(false);
        areaLogs.setBackground(new Color(10, 12, 20));
        areaLogs.setForeground(new Color(100, 220, 130));
        areaLogs.setFont(FONT_MONO);
        areaLogs.setLineWrap(true);
        areaLogs.setWrapStyleWord(true);
        areaLogs.setBorder(new EmptyBorder(8, 10, 8, 10));
        areaLogs.setText("> System ready. Enter a document to process.");

        JScrollPane scroll = new JScrollPane(areaLogs);
        scroll.setBorder(new LineBorder(BORDER_COLOR, 1));

        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildStatusBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(BG_PANEL);
        bar.setBorder(new CompoundBorder(
                new MatteBorder(1, 0, 0, 0, BORDER_COLOR),
                new EmptyBorder(6, 20, 6, 20)));

        JLabel left = new JLabel("Factory Method Pattern  |  Colombia (DIAN)  |  Mexico (SAT)  |  Argentina (AFIP)  |  Chile (SII)");
        left.setFont(FONT_SMALL);
        left.setForeground(TEXT_SECONDARY);

        JLabel right = new JLabel("Formats: .pdf .doc .docx .md .csv .txt .xlsx");
        right.setFont(FONT_SMALL);
        right.setForeground(TEXT_SECONDARY);

        bar.add(left, BorderLayout.WEST);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    private void onProcessDocument() {
        Document doc = buildDocumentFromForm();
        if (doc == null) return;

        DocumentProcessorFactory factory = FactoryRegistry.getFactory(doc.getCountry());
        ProcessingResult result = factory.process(doc);

        history.add(result);
        addResultToTable(result);
        showResultLogs(result);
        updateStats();
    }

    private void onAddToBatch() {
        Document doc = buildDocumentFromForm();
        if (doc == null) return;

        batchProcessor.addDocument(doc);

        JLabel item = new JLabel(doc.getName() + "  [" + doc.getCountry().getCode() + "]");
        item.setFont(FONT_SMALL);
        item.setForeground(TEXT_SECONDARY);
        item.setBorder(new EmptyBorder(2, 4, 2, 4));
        panelBatchQueue.add(item);
        panelBatchQueue.revalidate();
        panelBatchQueue.repaint();

        labelQueueCount.setText("Queue: " + batchProcessor.getQueueSize() + " document(s)");
        appendLog("> Document added to batch: " + doc.getName());
    }

    private void onRunBatch() {
        if (batchProcessor.getQueueSize() == 0) {
            appendLog("> Queue is empty. Add documents first.");
            return;
        }

        int total = batchProcessor.getQueueSize();
        appendLog("> Processing batch of " + total + " documents...");

        BatchResult batchResult = batchProcessor.processAll();

        for (ProcessingResult r : batchResult.getResults()) {
            history.add(r);
            addResultToTable(r);
        }

        updateStats();
        panelBatchQueue.removeAll();
        panelBatchQueue.revalidate();
        panelBatchQueue.repaint();
        labelQueueCount.setText("Queue: 0 documents");

        appendLog("> Batch completed: " + batchResult.getSuccessful() + "/" + batchResult.getTotal()
                + " successful  |  Rate: " + String.format("%.1f%%", batchResult.getSuccessRate()));
    }

    private Document buildDocumentFromForm() {
        String name   = fieldName.getText().trim();
        String sizStr = fieldSize.getText().trim();

        if (name.isEmpty()) {
            showError("Please enter the file name.");
            return null;
        }

        long size;
        try {
            size = Long.parseLong(sizStr);
            if (size <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            showError("Size must be a positive number in bytes.\nExample: 2048000");
            return null;
        }

        Country country     = (Country) comboCountry.getSelectedItem();
        DocumentType type   = (DocumentType) comboType.getSelectedItem();
        FileFormat format   = (FileFormat) comboFormat.getSelectedItem();

        return new Document(name, type, format, country, size);
    }

    private void addResultToTable(ProcessingResult r) {
        Document d = r.getDocument();
        tableModel.addRow(new Object[]{
                d.getId(),
                d.getName(),
                d.getType().getDisplayName(),
                d.getFormat().getExtension(),
                d.getCountry().getName(),
                d.getStatus().getDisplayName(),
                d.getValidationCode() != null ? d.getValidationCode() : "-",
                r.getProcessingTimeMs() + " ms"
        });
        int last = tableModel.getRowCount() - 1;
        documentTable.scrollRectToVisible(documentTable.getCellRect(last, 0, true));
    }

    private void showResultLogs(ProcessingResult result) {
        Document d = result.getDocument();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("HH:mm:ss");
        StringBuilder sb = new StringBuilder();

        sb.append("> [").append(result.getProcessedAt().format(fmt)).append("] ");
        sb.append(d.getName()).append(" | ").append(d.getCountry().getName()).append("\n");
        sb.append("  Status: ").append(d.getStatus().getDisplayName());
        sb.append("  |  Time: ").append(result.getProcessingTimeMs()).append(" ms\n");
        sb.append("  Size: ").append(d.getFormattedSize()).append("\n");
        sb.append("\n> LOGS:\n");
        result.getLogs().forEach(l -> sb.append("  ").append(l).append("\n"));

        if (!result.getErrors().isEmpty()) {
            sb.append("\n> ERRORS:\n");
            result.getErrors().forEach(e -> sb.append("  [ERROR] ").append(e).append("\n"));
        }
        if (d.getValidationCode() != null) {
            sb.append("\n> Code: ").append(d.getValidationCode()).append("\n");
        }

        areaLogs.setText(sb.toString());
        areaLogs.setCaretPosition(0);
    }

    private void appendLog(String msg) {
        areaLogs.append("\n" + msg);
    }

    private void updateStats() {
        long successful = history.stream().filter(ProcessingResult::isSuccessful).count();
        long failed     = history.size() - successful;
        double rate     = history.isEmpty() ? 0 : (successful * 100.0 / history.size());
        labelStats.setText(String.format(
                "Total: %d  |  Successful: %d  |  Failed: %d  |  Rate: %.1f%%",
                history.size(), successful, failed, rate));
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Validation Error", JOptionPane.WARNING_MESSAGE);
    }

    private JPanel createCard(String title) {
        JPanel card = new JPanel(new BorderLayout(0, 10));
        card.setBackground(BG_CARD);
        card.setBorder(new CompoundBorder(
                new LineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(14, 16, 14, 16)));

        JLabel lbl = new JLabel(title);
        lbl.setFont(FONT_HEADER);
        lbl.setForeground(TEXT_PRIMARY);
        lbl.setBorder(new CompoundBorder(
                new MatteBorder(0, 0, 1, 0, BORDER_COLOR),
                new EmptyBorder(0, 0, 10, 0)));
        card.add(lbl, BorderLayout.NORTH);
        return card;
    }

    private <T> JComboBox<T> createComboBox(T[] items) {
        JComboBox<T> combo = new JComboBox<>(items);
        combo.setBackground(new Color(18, 20, 32));
        combo.setForeground(TEXT_PRIMARY);
        combo.setFont(FONT_BODY);
        combo.setBorder(new LineBorder(BORDER_COLOR, 1));
        combo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                setBackground(isSelected ? ACCENT_BLUE : new Color(18, 20, 32));
                setForeground(TEXT_PRIMARY);
                setFont(FONT_BODY);
                setBorder(new EmptyBorder(4, 10, 4, 10));
                return this;
            }
        });
        return combo;
    }

    private JTextField createTextField(String tooltip) {
        JTextField field = new JTextField();
        field.setBackground(new Color(18, 20, 32));
        field.setForeground(TEXT_PRIMARY);
        field.setFont(FONT_BODY);
        field.setCaretColor(TEXT_PRIMARY);
        field.setBorder(new CompoundBorder(
                new LineBorder(BORDER_COLOR, 1),
                new EmptyBorder(6, 10, 6, 10)));
        field.setToolTipText(tooltip);
        return field;
    }

    private JButton createButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(FONT_HEADER);
        btn.setBorder(new CompoundBorder(
                new LineBorder(bg.brighter(), 1, true),
                new EmptyBorder(9, 16, 9, 16)));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { btn.setBackground(bg.brighter()); }
            @Override public void mouseExited(MouseEvent e)  { btn.setBackground(bg); }
        });
        return btn;
    }

    private void addFormRow(JPanel form, GridBagConstraints gbc, int row, String label, JComponent field) {
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 1; gbc.weightx = 0;
        gbc.insets = new Insets(5, 4, 5, 10);
        JLabel lbl = new JLabel(label);
        lbl.setFont(FONT_BODY);
        lbl.setForeground(TEXT_SECONDARY);
        form.add(lbl, gbc);

        gbc.gridx = 1; gbc.weightx = 1;
        gbc.insets = new Insets(5, 0, 5, 4);
        form.add(field, gbc);
    }

    private class StatusCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setBackground(isSelected
                    ? new Color(64, 130, 255, 40)
                    : (row % 2 == 0 ? new Color(18, 20, 32) : new Color(22, 25, 38)));
            setForeground(TEXT_PRIMARY);
            setBorder(new EmptyBorder(0, 8, 0, 8));

            if (column == 5 && value != null) {
                switch (value.toString()) {
                    case "Completed" -> setForeground(ACCENT_GREEN);
                    case "Error", "Rejected" -> setForeground(ACCENT_RED);
                    case "Processing", "Validating" -> setForeground(ACCENT_YELLOW);
                }
            }
            return this;
        }
    }
}
