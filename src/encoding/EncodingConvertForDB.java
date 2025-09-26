package encoding;

import javax.swing.*;
import java.awt.*;
import java.awt.datatransfer.DataFlavor;
import java.awt.dnd.*;
import java.io.File;
import java.nio.ByteBuffer;
import java.nio.charset.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class EncodingConvertForDB extends JFrame {
    private JTextField filePathField;
    private JButton toUtf8Btn, toGbkBtn, toUnicodeEscapeBtn;
    private File selectedFile;
    private JLabel statusLabel;
    private JLabel detectedEncodingLabel;

    // 颜色定义
    private static final Color PRIMARY_COLOR = new Color(66, 133, 244); // 蓝色(UTF-8)
    private static final Color SECONDARY_COLOR = new Color(52, 168, 83); // 绿色(GBK)
    private static final Color UNICODE_COLOR = new Color(156, 39, 176); // 紫色(Unicode转义)
    private static final Color WARNING_COLOR = new Color(244, 180, 0); // 警告色
    private static final Color DROP_ZONE_COLOR = new Color(232, 240, 254); // 拖放区域背景色
    private static final Color TEXT_COLOR = new Color(51, 51, 51); // 文本颜色

    // 字体定义
    private static final Font TITLE_FONT = new Font("Microsoft YaHei", Font.BOLD, 18);
    private static final Font NORMAL_FONT = new Font("Microsoft YaHei", Font.PLAIN, 14);
    private static final Font BUTTON_FONT = new Font("Microsoft YaHei", Font.BOLD, 14);

    public EncodingConvertForDB() {
        setTitle("文件编码转换工具");
        setSize(700, 450);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        initComponents();
        layoutComponents();
    }

    private void initComponents() {
        // 文件路径显示框
        filePathField = new JTextField("拖拽文件到这里...");
        filePathField.setEditable(false);
        filePathField.setFont(NORMAL_FONT);
        filePathField.setForeground(TEXT_COLOR);
        filePathField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(PRIMARY_COLOR, 2),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        filePathField.setBackground(DROP_ZONE_COLOR);

        // 源编码显示标签
        detectedEncodingLabel = new JLabel("检测到的文件编码: 未选择文件");
        detectedEncodingLabel.setFont(new Font("Microsoft YaHei", Font.PLAIN, 13));
        detectedEncodingLabel.setForeground(new Color(102, 102, 102));

        // 拖放功能（拖放后检测编码）
        new DropTarget(filePathField, new DropTargetAdapter() {
            @Override
            public void dragEnter(DropTargetDragEvent dtde) {
                filePathField.setBackground(new Color(200, 220, 255));
                dtde.acceptDrag(DnDConstants.ACTION_COPY);
            }

            @Override
            public void dragExit(DropTargetEvent dte) {
                filePathField.setBackground(DROP_ZONE_COLOR);
            }

            public void drop(DropTargetDropEvent dtde) {
                try {
                    dtde.acceptDrop(DnDConstants.ACTION_COPY);
                    java.util.List<File> droppedFiles =
                            (java.util.List<File>) dtde.getTransferable().getTransferData(DataFlavor.javaFileListFlavor);
                    if (!droppedFiles.isEmpty()) {
                        selectedFile = droppedFiles.get(0);
                        filePathField.setText(selectedFile.getAbsolutePath());

                        // 检测编码并显示
                        byte[] bytes = Files.readAllBytes(selectedFile.toPath());
                        Charset detectedCharset = detectEncoding(bytes);
                        String encodingName = getDisplayName(detectedCharset.name());
                        detectedEncodingLabel.setText("检测到的文件编码: " + encodingName);

                        statusLabel.setText("已选择文件: " + selectedFile.getName());
                        statusLabel.setForeground(SECONDARY_COLOR);
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                    statusLabel.setText("文件拖放失败: " + ex.getMessage());
                    statusLabel.setForeground(Color.RED);
                } finally {
                    filePathField.setBackground(DROP_ZONE_COLOR);
                }
            }
        });

        // 转换按钮（明确区分Unicode转义序列）
        toUtf8Btn = createStyledButton("转为 UTF-8", PRIMARY_COLOR);
        toUtf8Btn.addActionListener(e -> convertEncoding("UTF-8", "UTF-8编码"));

        toGbkBtn = createStyledButton("转为 GBK", new Color(230, 126, 34));
        toGbkBtn.addActionListener(e -> convertEncoding("GBK", "GBK编码"));


        toUnicodeEscapeBtn = createStyledButton("转为 Unicode转义（\\uXXXX）", UNICODE_COLOR);
        toUnicodeEscapeBtn.addActionListener(e -> convertToUnicodeEscape());

        // 状态标签
        statusLabel = new JLabel("请拖入文件进行转换（支持UTF-8、GBK与Unicode转义序列互转）");
        statusLabel.setFont(NORMAL_FONT);
        statusLabel.setForeground(TEXT_COLOR);
    }

    /**
     * 创建样式统一的按钮
     */
    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(BUTTON_FONT);
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        // 悬停效果
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor.darker());
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor);
            }
        });

        return button;
    }

    private void layoutComponents() {
        setLayout(new BorderLayout(10, 10));
        setBackground(Color.WHITE);

        ((JPanel) getContentPane()).setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // 标题面板
        JPanel titlePanel = new JPanel();
        titlePanel.setBackground(Color.WHITE);
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));

        JLabel titleLabel = new JLabel("文件编码转换工具");
        titleLabel.setFont(TITLE_FONT);
        titleLabel.setForeground(PRIMARY_COLOR);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel descLabel = new JLabel("支持 UTF-8、GBK 与 Unicode转义序列（\\uXXXX）互转");
        descLabel.setFont(NORMAL_FONT);
        descLabel.setForeground(TEXT_COLOR);
        descLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        titlePanel.add(titleLabel);
        titlePanel.add(Box.createVerticalStrut(5));
        titlePanel.add(descLabel);

        // 源编码信息面板
        JPanel encodingInfoPanel = new JPanel();
        encodingInfoPanel.setBackground(Color.WHITE);
        encodingInfoPanel.setLayout(new FlowLayout(FlowLayout.LEFT));
        encodingInfoPanel.add(detectedEncodingLabel);

        // 说明面板（解释Unicode转义序列）
        JPanel infoPanel = new JPanel();
        infoPanel.setBackground(Color.WHITE);
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));

        JLabel infoLabel1 = new JLabel("• Unicode转义序列：将字符转换为\\uXXXX形式（如\"跳转\"→\"\\u8df3\\u8f6c\"）");
        JLabel infoLabel2 = new JLabel("• 支持任意编码文件 ←→ Unicode转义序列 双向转换");

        infoLabel1.setFont(new Font("Microsoft YaHei", Font.PLAIN, 12));
        infoLabel2.setFont(new Font("Microsoft YaHei", Font.PLAIN, 12));
        infoLabel1.setForeground(new Color(102, 102, 102));
        infoLabel2.setForeground(new Color(102, 102, 102));

        infoPanel.add(infoLabel1);
        infoPanel.add(infoLabel2);

        // 按钮面板
        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 15, 10));
        buttonPanel.add(toUtf8Btn);
        buttonPanel.add(toGbkBtn);
        buttonPanel.add(toUnicodeEscapeBtn);

        // 状态面板
        JPanel statusPanel = new JPanel();
        statusPanel.setBackground(Color.WHITE);
        statusPanel.setLayout(new FlowLayout(FlowLayout.LEFT));
        statusPanel.add(statusLabel);

        // 组装面板
        add(titlePanel, BorderLayout.NORTH);
        add(infoPanel, BorderLayout.PAGE_START);
        add(encodingInfoPanel, BorderLayout.LINE_START);
        add(filePathField, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.PAGE_END);
        add(statusPanel, BorderLayout.SOUTH);
    }

    /**
     * 转换为UTF-8或GBK编码
     */
    private void convertEncoding(String targetEncoding, String displayName) {
        if (selectedFile == null) {
            showMessage("请先拖入一个文件！", WARNING_COLOR);
            return;
        }

        try {
            statusLabel.setText("正在转换为" + displayName + "...");
            statusLabel.setForeground(WARNING_COLOR);
            setButtonsEnabled(false);

            Path path = selectedFile.toPath();
            byte[] bytes = Files.readAllBytes(path);

            // 检测源编码（支持识别Unicode转义序列文件）
            Charset sourceCharset = detectEncoding(bytes);
            String sourceName = getDisplayName(sourceCharset.name());

            // 读取文件内容（如果是Unicode转义序列，先解析为普通字符）
            String content = new String(bytes, sourceCharset);
            content = unescapeUnicode(content);

            // 转换为目标编码
            Charset targetCharset = Charset.forName(targetEncoding);
            byte[] targetBytes = content.getBytes(targetCharset);

            // 构建新文件名
            String newFileName = generateNewFileName(targetEncoding.toLowerCase());

            Path out = Paths.get(selectedFile.getParent(), newFileName);
            Files.write(out, targetBytes);

            showMessage("转换成功！\n源编码：" + sourceName + " → 目标编码：" + displayName + "\n新文件：" + newFileName, SECONDARY_COLOR);
            resetFileSelection();

        } catch (Exception ex) {
            ex.printStackTrace();
            showMessage("转换失败: " + ex.getMessage(), Color.RED);
        } finally {
            setButtonsEnabled(true);
        }
    }


    private void convertToUnicodeEscape() {
        if (selectedFile == null) {
            showMessage("请先拖入一个文件！", WARNING_COLOR);
            return;
        }

        try {
            statusLabel.setText("正在转换为Unicode转义序列...");
            statusLabel.setForeground(WARNING_COLOR);
            setButtonsEnabled(false);

            Path path = selectedFile.toPath();
            byte[] bytes = Files.readAllBytes(path);

            // 检测源编码并读取内容
            Charset sourceCharset = detectEncoding(bytes);
            String sourceName = getDisplayName(sourceCharset.name());
            String content = new String(bytes, sourceCharset);

            String escapedContent = escapeUnicode(content);

            // Unicode转义序列文件用UTF-8存储（兼容ASCII）
            byte[] targetBytes = escapedContent.getBytes(StandardCharsets.UTF_8);

            // 构建新文件名
            String newFileName = generateNewFileName("unicode_escape");

            Path out = Paths.get(selectedFile.getParent(), newFileName);
            Files.write(out, targetBytes);

            showMessage("转换成功！\n源编码：" + sourceName + " → 目标：Unicode转义序列\n新文件：" + newFileName, SECONDARY_COLOR);
            resetFileSelection();

        } catch (Exception ex) {
            ex.printStackTrace();
            showMessage("转换失败: " + ex.getMessage(), Color.RED);
        } finally {
            setButtonsEnabled(true);
        }
    }


    private String escapeUnicode(String input) {
        StringBuilder sb = new StringBuilder();
        for (char c : input.toCharArray()) {
            if (c < 128) {
                sb.append(c);
            } else {
                sb.append(String.format("\\u%04x", (int) c));
            }
        }
        return sb.toString();
    }


    private String unescapeUnicode(String input) {
        StringBuilder sb = new StringBuilder();
        int i = 0;
        while (i < input.length()) {
            if (input.startsWith("\\u", i)) {
                if (i + 6 <= input.length()) {
                    String hex = input.substring(i + 2, i + 6);
                    try {
                        char c = (char) Integer.parseInt(hex, 16);
                        sb.append(c);
                        i += 6;
                        continue;
                    } catch (NumberFormatException e) {
                        // 不是有效的十六进制，按普通字符处理
                    }
                }
            }
            // 普通字符
            sb.append(input.charAt(i));
            i++;
        }
        return sb.toString();
    }

    /**
     * 生成新文件名
     */
    private String generateNewFileName(String suffix) {
        String originalName = selectedFile.getName();
        int extIndex = originalName.lastIndexOf('.');

        if (extIndex > 0) {
            String namePart = originalName.substring(0, extIndex);
            String extPart = originalName.substring(extIndex);
            return namePart + "_to_" + suffix + extPart;
        } else {
            return originalName + "_to_" + suffix;
        }
    }

    /**
     * 重置文件选择状态
     */
    private void resetFileSelection() {
        filePathField.setText("");
        detectedEncodingLabel.setText("检测到的文件编码: 未选择文件");
        selectedFile = null;
    }

    /**
     * 编码检测逻辑
     */
    private Charset detectEncoding(byte[] bytes) {
        // 先尝试UTF-8
        try {
            CharsetDecoder decoderUTF8 = StandardCharsets.UTF_8.newDecoder();
            decoderUTF8.onMalformedInput(CodingErrorAction.REPORT);
            decoderUTF8.onUnmappableCharacter(CodingErrorAction.REPORT);
            decoderUTF8.decode(ByteBuffer.wrap(bytes));
            return StandardCharsets.UTF_8;
        } catch (CharacterCodingException e) {
            // 再尝试GBK
            try {
                CharsetDecoder decoderGBK = Charset.forName("GBK").newDecoder();
                decoderGBK.onMalformedInput(CodingErrorAction.REPORT);
                decoderGBK.onUnmappableCharacter(CodingErrorAction.REPORT);
                decoderGBK.decode(ByteBuffer.wrap(bytes));
                return Charset.forName("GBK");
            } catch (CharacterCodingException e2) {
                // 默认为系统默认编码
                return Charset.defaultCharset();
            }
        }
    }

    /**
     * 显示编码的友好名称
     */
    private String getDisplayName(String encoding) {
        if (encoding.equals("UTF-8")) {
            return "UTF-8";
        } else if (encoding.equals("GBK")) {
            return "GBK";
        }
        return encoding;
    }

    private void setButtonsEnabled(boolean enabled) {
        toUtf8Btn.setEnabled(enabled);
        toGbkBtn.setEnabled(enabled);
        toUnicodeEscapeBtn.setEnabled(enabled);
    }

    private void showMessage(String text, Color color) {
        statusLabel.setText(text.split("\n")[0]);
        statusLabel.setForeground(color);

        JOptionPane.showMessageDialog(this, text,
                text.contains("失败") ? "错误" : "转换结果",
                text.contains("失败") ? JOptionPane.ERROR_MESSAGE : JOptionPane.INFORMATION_MESSAGE);
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(() -> new EncodingConvertForDB().setVisible(true));
    }
}
