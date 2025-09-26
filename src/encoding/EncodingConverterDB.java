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

public class EncodingConverterDB extends JFrame {
    private JTextField filePathField;
    private JButton browseBtn, toUtf8Btn, toGbkBtn, toUnicodeEscapeBtn;
    private File selectedFile;
    private JLabel statusLabel;
    private JLabel detectedEncodingLabel;

    // 颜色定义
    private static final Color PRIMARY_COLOR = new Color(66, 133, 244); // 蓝色(UTF-8标识)
    private static final Color SECONDARY_COLOR = new Color(52, 168, 83); // 绿色(成功状态)
    private static final Color WARNING_COLOR = new Color(244, 180, 0); // 警告色
    private static final Color DROP_ZONE_COLOR = new Color(232, 240, 254); // 拖放区域背景色
    private static final Color TEXT_COLOR = new Color(51, 51, 51); // 文本颜色
    private static final Color BUTTON_COLOR = new Color(0, 0, 255); // 按钮颜色改为黑色

    // 字体定义
    private static final Font TITLE_FONT = new Font("Microsoft YaHei", Font.BOLD, 18);
    private static final Font NORMAL_FONT = new Font("Microsoft YaHei", Font.PLAIN, 14);
    private static final Font BUTTON_FONT = new Font("Microsoft YaHei", Font.BOLD, 14);

    public EncodingConverterDB() {
        setTitle("文件编码转换工具");
        setSize(750, 480);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        initComponents();
        layoutComponents();
    }

    private void initComponents() {
        // 文件路径显示框
        filePathField = new JTextField("拖拽文件到这里，或点击浏览文件...");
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

        // 设置拖放功能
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
                        handleSelectedFile(droppedFiles.get(0));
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

        // 按钮 - 浏览文件（新增功能）
        browseBtn = createStyledButton("浏览文件", BUTTON_COLOR);
        browseBtn.addActionListener(e -> browseFile());

        // 转换按钮（颜色改为黑色）
        toUtf8Btn = createStyledButton("转为 UTF-8", BUTTON_COLOR);
        toUtf8Btn.addActionListener(e -> convertEncoding("UTF-8", "UTF-8编码"));

        toGbkBtn = createStyledButton("转为 GBK", BUTTON_COLOR);
        toGbkBtn.addActionListener(e -> convertEncoding("GBK", "GBK编码"));

        toUnicodeEscapeBtn = createStyledButton("转为 Unicode转义（\\uXXXX）", BUTTON_COLOR);
        toUnicodeEscapeBtn.addActionListener(e -> convertToUnicodeEscape());

        // 状态标签
        statusLabel = new JLabel("请选择文件进行转换（支持UTF-8、GBK与Unicode转义序列互转）");
        statusLabel.setFont(NORMAL_FONT);
        statusLabel.setForeground(TEXT_COLOR);
    }

    /**
     * 创建样式统一的按钮（颜色改为黑色）
     */
    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(BUTTON_FONT);
        button.setBackground(bgColor);
        button.setForeground(Color.RED); // 白色文字与黑色背景形成对比
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        // 悬停效果：从黑色变为深灰色
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(60, 60, 60)); // 深灰色
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor); // 恢复黑色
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

        // 说明面板
        JPanel infoPanel = new JPanel();
        infoPanel.setBackground(Color.WHITE);
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));

        JLabel infoLabel1 = new JLabel("• 支持两种文件选择方式：拖拽文件到上方区域，或点击\"浏览文件\"按钮");
        JLabel infoLabel2 = new JLabel("• Unicode转义序列：将字符转换为\\uXXXX形式（如\"跳转\"→\"\\u8df3\\u8f6c\"）");

        infoLabel1.setFont(new Font("Microsoft YaHei", Font.PLAIN, 12));
        infoLabel2.setFont(new Font("Microsoft YaHei", Font.PLAIN, 12));
        infoLabel1.setForeground(new Color(102, 102, 102));
        infoLabel2.setForeground(new Color(102, 102, 102));

        infoPanel.add(infoLabel1);
        infoPanel.add(infoLabel2);

        // 按钮面板（添加浏览文件按钮）
        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 15, 10));
        buttonPanel.add(browseBtn); // 浏览文件按钮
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
     * 新增：浏览选择文件功能
     */
    private void browseFile() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
        fileChooser.setDialogTitle("选择要转换的文件");

        // 设置当前目录为用户桌面
        fileChooser.setCurrentDirectory(new File(System.getProperty("user.home") + "/Desktop"));

        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File selected = fileChooser.getSelectedFile();
            handleSelectedFile(selected);
        }
    }

    /**
     * 处理选中的文件（共用逻辑：拖放和浏览都调用此方法）
     */
    private void handleSelectedFile(File file) {
        try {
            selectedFile = file;
            filePathField.setText(selectedFile.getAbsolutePath());

            // 检测编码并显示
            byte[] bytes = Files.readAllBytes(selectedFile.toPath());
            Charset detectedCharset = detectEncoding(bytes);
            String encodingName = getDisplayName(detectedCharset.name());
            detectedEncodingLabel.setText("检测到的文件编码: " + encodingName);

            statusLabel.setText("已选择文件: " + selectedFile.getName());
            statusLabel.setForeground(SECONDARY_COLOR);
        } catch (Exception ex) {
            ex.printStackTrace();
            statusLabel.setText("文件选择失败: " + ex.getMessage());
            statusLabel.setForeground(Color.RED);
        }
    }

    /**
     * 转换为UTF-8或GBK编码
     */
    private void convertEncoding(String targetEncoding, String displayName) {
        if (selectedFile == null) {
            showMessage("请先选择一个文件！", WARNING_COLOR);
            return;
        }

        try {
            statusLabel.setText("正在转换为" + displayName + "...");
            statusLabel.setForeground(WARNING_COLOR);
            setButtonsEnabled(false);

            Path path = selectedFile.toPath();
            byte[] bytes = Files.readAllBytes(path);

            // 检测源编码
            Charset sourceCharset = detectEncoding(bytes);
            String sourceName = getDisplayName(sourceCharset.name());

            // 读取文件内容（解析Unicode转义序列）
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
            showMessage("请先选择一个文件！", WARNING_COLOR);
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

            // 转换为Unicode转义序列
            String escapedContent = escapeUnicode(content);

            // 用UTF-8存储转义序列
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
        filePathField.setText("拖拽文件到这里，或点击浏览文件...");
        detectedEncodingLabel.setText("检测到的文件编码: 未选择文件");
        selectedFile = null;
    }

    /**
     * 编码检测逻辑
     */
    private Charset detectEncoding(byte[] bytes) {
        // 尝试UTF-8
        try {
            CharsetDecoder decoderUTF8 = StandardCharsets.UTF_8.newDecoder();
            decoderUTF8.onMalformedInput(CodingErrorAction.REPORT);
            decoderUTF8.onUnmappableCharacter(CodingErrorAction.REPORT);
            decoderUTF8.decode(ByteBuffer.wrap(bytes));
            return StandardCharsets.UTF_8;
        } catch (CharacterCodingException e) {
            // 尝试GBK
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
        browseBtn.setEnabled(enabled);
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

        SwingUtilities.invokeLater(() -> new EncodingConverterDB().setVisible(true));
    }
}

