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

public class EncodingConvertThree extends JFrame {
    private JTextField filePathField;
    private JButton toUtf8Btn, toGbkBtn, toUnicodeBtn;
    private File selectedFile;
    private JLabel statusLabel;
    private JLabel detectedEncodingLabel; // 显示检测到的源编码

    // 颜色定义
    private static final Color PRIMARY_COLOR = new Color(66, 133, 244); // 蓝色(UTF-8)
    private static final Color SECONDARY_COLOR = new Color(52, 168, 83); // 绿色(GBK)
    private static final Color UNICODE_COLOR = new Color(156, 39, 176); // 紫色(Unicode)
    private static final Color WARNING_COLOR = new Color(244, 180, 0); // 警告色
    private static final Color DROP_ZONE_COLOR = new Color(232, 240, 254); // 拖放区域背景色
    private static final Color TEXT_COLOR = new Color(51, 51, 51); // 文本颜色

    // 字体定义
    private static final Font TITLE_FONT = new Font("Microsoft YaHei", Font.BOLD, 18);
    private static final Font NORMAL_FONT = new Font("Microsoft YaHei", Font.PLAIN, 14);
    private static final Font BUTTON_FONT = new Font("Microsoft YaHei", Font.BOLD, 14);

    public EncodingConvertThree() {
        setTitle("文件编码转换工具");
        setSize(700, 450);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        // 初始化UI组件
        initComponents();

        // 组装界面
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

        // 设置拖放功能（拖放后自动检测编码）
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

                        // 拖放后立即检测编码并显示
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

        // 转换按钮（明确支持互转）
        toUtf8Btn = createStyledButton("转为 UTF-8", PRIMARY_COLOR);
        toUtf8Btn.addActionListener(e -> convertEncoding("UTF-8", "UTF-8"));

        toGbkBtn = createStyledButton("转为 GBK", new Color(230, 126, 34));
        toGbkBtn.addActionListener(e -> convertEncoding("GBK", "GBK"));

        toUnicodeBtn = createStyledButton("转为 Unicode (UTF-16)", UNICODE_COLOR);
        toUnicodeBtn.addActionListener(e -> convertEncoding("UTF-16", "Unicode(UTF-16)"));

        // 状态标签
        statusLabel = new JLabel("请拖入文件进行转换（支持UTF-8、GBK、Unicode三种编码互转）");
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

        // 添加悬停效果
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

        JLabel descLabel = new JLabel("支持 UTF-8、GBK、Unicode 三种编码完全互转");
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
        infoPanel.setLayout(new FlowLayout(FlowLayout.LEFT));

        JLabel infoLabel = new JLabel("提示: 拖入文件后会自动检测编码，点击目标编码按钮即可完成转换");
        infoLabel.setFont(new Font("Microsoft YaHei", Font.PLAIN, 12));
        infoLabel.setForeground(new Color(102, 102, 102));
        infoPanel.add(infoLabel);

        // 按钮面板
        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 15, 10));
        buttonPanel.add(toUtf8Btn);
        buttonPanel.add(toGbkBtn);
        buttonPanel.add(toUnicodeBtn);

        // 状态面板
        JPanel statusPanel = new JPanel();
        statusPanel.setBackground(Color.WHITE);
        statusPanel.setLayout(new FlowLayout(FlowLayout.LEFT));
        statusPanel.add(statusLabel);

        // 组装所有面板（添加编码信息面板）
        add(titlePanel, BorderLayout.NORTH);
        add(infoPanel, BorderLayout.PAGE_START);
        add(encodingInfoPanel, BorderLayout.LINE_START);
        add(filePathField, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.PAGE_END);
        add(statusPanel, BorderLayout.SOUTH);
    }

    /**
     * 核心转换方法：支持任意编码转任意目标编码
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

            // 1. 检测源编码（关键步骤：确保准确识别）
            Charset sourceCharset = detectEncoding(bytes);
            String sourceName = getDisplayName(sourceCharset.name());

            // 2. 验证目标编码
            Charset targetCharset;
            try {
                targetCharset = Charset.forName(targetEncoding);
            } catch (IllegalCharsetNameException e) {
                showMessage("不支持的目标编码: " + targetEncoding, Color.RED);
                return;
            }

            // 3. 如果源编码与目标编码相同，无需转换
            if (sourceCharset.name().equalsIgnoreCase(targetEncoding) ||
                    (sourceCharset.name().startsWith("UTF-16") && targetEncoding.equals("UTF-16"))) {
                showMessage("文件已是" + displayName + "编码（源编码：" + sourceName + "）", TEXT_COLOR);
                return;
            }

            // 4. 执行转换（核心逻辑）
            String content = new String(bytes, sourceCharset); // 用源编码读取内容
            byte[] targetBytes = content.getBytes(targetCharset); // 用目标编码写入内容

            // 5. 构建新文件名
            String originalName = selectedFile.getName();
            String newFileName;
            int extIndex = originalName.lastIndexOf('.');

            String encodingSuffix = targetEncoding.equals("UTF-16") ? "unicode" : targetEncoding.toLowerCase();

            if (extIndex > 0) {
                String namePart = originalName.substring(0, extIndex);
                String extPart = originalName.substring(extIndex);
                newFileName = namePart + "_to_" + encodingSuffix + extPart;
            } else {
                newFileName = originalName + "_to_" + encodingSuffix;
            }

            Path out = Paths.get(selectedFile.getParent(), newFileName);
            Files.write(out, targetBytes);

            showMessage("转换成功！\n源编码：" + sourceName + " → 目标编码：" + displayName + "\n新文件：" + newFileName, SECONDARY_COLOR);
            filePathField.setText("");
            detectedEncodingLabel.setText("检测到的文件编码: 未选择文件");
            selectedFile = null;

        } catch (Exception ex) {
            ex.printStackTrace();
            showMessage("转换失败: " + ex.getMessage(), Color.RED);
        } finally {
            setButtonsEnabled(true);
        }
    }

    /**
     * 编码检测核心逻辑（优化准确性）
     */
    private Charset detectEncoding(byte[] bytes) {
        // 1. 检测UTF-16 BOM（Unicode的典型编码方式）
        if (bytes.length >= 2) {
            // UTF-16LE BOM (FF FE)
            if (bytes[0] == (byte)0xFF && bytes[1] == (byte)0xFE) {
                return Charset.forName("UTF-16LE");
            }
            // UTF-16BE BOM (FE FF)
            if (bytes[0] == (byte)0xFE && bytes[1] == (byte)0xFF) {
                return Charset.forName("UTF-16BE");
            }
        }

        // 2. 检测无BOM的UTF-16
        try {
            // 尝试UTF-16LE
            CharsetDecoder decoderLE = Charset.forName("UTF-16LE").newDecoder();
            decoderLE.onMalformedInput(CodingErrorAction.REPORT);
            decoderLE.onUnmappableCharacter(CodingErrorAction.REPORT);
            decoderLE.decode(ByteBuffer.wrap(bytes));
            return Charset.forName("UTF-16LE");
        } catch (CharacterCodingException e) {
            try {
                // 尝试UTF-16BE
                CharsetDecoder decoderBE = Charset.forName("UTF-16BE").newDecoder();
                decoderBE.onMalformedInput(CodingErrorAction.REPORT);
                decoderBE.onUnmappableCharacter(CodingErrorAction.REPORT);
                decoderBE.decode(ByteBuffer.wrap(bytes));
                return Charset.forName("UTF-16BE");
            } catch (CharacterCodingException e2) {
                // 3. 检测UTF-8
                try {
                    CharsetDecoder decoderUTF8 = StandardCharsets.UTF_8.newDecoder();
                    decoderUTF8.onMalformedInput(CodingErrorAction.REPORT);
                    decoderUTF8.onUnmappableCharacter(CodingErrorAction.REPORT);
                    decoderUTF8.decode(ByteBuffer.wrap(bytes));
                    return StandardCharsets.UTF_8;
                } catch (CharacterCodingException e3) {
                    // 4. 默认为GBK（中文环境常见编码）
                    return Charset.forName("GBK");
                }
            }
        }
    }

    /**
     * 显示编码的友好名称
     */
    private String getDisplayName(String encoding) {
        if (encoding.startsWith("UTF-16")) {
            return "Unicode(UTF-16)";
        } else if (encoding.equals("UTF-8")) {
            return "UTF-8";
        } else if (encoding.equals("GBK")) {
            return "GBK";
        }
        return encoding;
    }

    private void setButtonsEnabled(boolean enabled) {
        toUtf8Btn.setEnabled(enabled);
        toGbkBtn.setEnabled(enabled);
        toUnicodeBtn.setEnabled(enabled);
    }

    private void showMessage(String text, Color color) {
        statusLabel.setText(text.split("\n")[0]); // 只显示第一行到状态栏
        statusLabel.setForeground(color);

        JOptionPane.showMessageDialog(this, text,
                text.contains("失败") ? "错误" : "转换结果",
                text.contains("失败") ? JOptionPane.ERROR_MESSAGE : JOptionPane.INFORMATION_MESSAGE);
    }

    public static void main(String[] args) {
        try {
            // 使用系统原生外观，避免跨平台样式问题
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(() -> new EncodingConvertThree().setVisible(true));
    }
}
