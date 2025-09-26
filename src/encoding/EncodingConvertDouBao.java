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

public class EncodingConvertDouBao extends JFrame {
    private JTextField filePathField;
    private JButton toUtf8Btn, toGbkBtn;
    private File selectedFile;
    private JLabel statusLabel;

    // 颜色定义
    private static final Color PRIMARY_COLOR = new Color(66, 133, 244); // 蓝色主色调
    private static final Color SECONDARY_COLOR = new Color(52, 168, 83); // 绿色辅助色
    private static final Color WARNING_COLOR = new Color(244, 180, 0); // 警告色
    private static final Color DROP_ZONE_COLOR = new Color(232, 240, 254); // 拖放区域背景色
    private static final Color TEXT_COLOR = new Color(51, 51, 51); // 文本颜色

    // 字体定义
    private static final Font TITLE_FONT = new Font("Microsoft YaHei", Font.BOLD, 18);
    private static final Font NORMAL_FONT = new Font("Microsoft YaHei", Font.PLAIN, 14);
    private static final Font BUTTON_FONT = new Font("Microsoft YaHei", Font.BOLD, 14);

    public EncodingConvertDouBao() {
        setTitle("文件编码转换工具");
        setSize(600, 400);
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

        // 设置拖放功能
        new DropTarget(filePathField, new DropTargetAdapter() {
            @Override
            public void dragEnter(DropTargetDragEvent dtde) {
                // 拖入时改变背景色，提供视觉反馈
                filePathField.setBackground(new Color(200, 220, 255));
                dtde.acceptDrag(DnDConstants.ACTION_COPY);
            }

            @Override
            public void dragExit(DropTargetEvent dte) {
                // 拖出时恢复背景色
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
                        statusLabel.setText("已选择文件: " + selectedFile.getName());
                        statusLabel.setForeground(SECONDARY_COLOR);
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                    statusLabel.setText("文件拖放失败: " + ex.getMessage());
                    statusLabel.setForeground(Color.RED);
                } finally {
                    // 恢复背景色
                    filePathField.setBackground(DROP_ZONE_COLOR);
                }
            }
        });

        // 转换按钮 - 转为UTF-8
        toUtf8Btn = createStyledButton("转换为 UTF-8", PRIMARY_COLOR);
        toUtf8Btn.addActionListener(e -> convertEncoding("UTF-8"));

        // 转换按钮 - 转为GBK
        toGbkBtn = createStyledButton("转换为 GBK", new Color(230, 126, 34));
        toGbkBtn.addActionListener(e -> convertEncoding("GBK"));

        // 状态标签
        statusLabel = new JLabel("请拖入文件进行编码转换");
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
        button.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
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
        // 使用BorderLayout作为主布局
        setLayout(new BorderLayout(10, 10));
        setBackground(Color.WHITE);

        // 添加内边距
        ((JPanel) getContentPane()).setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // 标题面板
        JPanel titlePanel = new JPanel();
        titlePanel.setBackground(Color.WHITE);
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));

        JLabel titleLabel = new JLabel("文件编码转换工具");
        titleLabel.setFont(TITLE_FONT);
        titleLabel.setForeground(PRIMARY_COLOR);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel descLabel = new JLabel("支持 UTF-8 与 GBK 编码互转");
        descLabel.setFont(NORMAL_FONT);
        descLabel.setForeground(TEXT_COLOR);
        descLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        titlePanel.add(titleLabel);
        titlePanel.add(Box.createVerticalStrut(5));
        titlePanel.add(descLabel);

        // 说明面板
        JPanel infoPanel = new JPanel();
        infoPanel.setBackground(Color.WHITE);
        infoPanel.setLayout(new FlowLayout(FlowLayout.LEFT));

        JLabel infoLabel = new JLabel("提示: 选择文件后点击相应按钮进行编码转换，转换后的文件将保存在原文件目录");
        infoLabel.setFont(new Font("Microsoft YaHei", Font.PLAIN, 12));
        infoLabel.setForeground(new Color(102, 102, 102));
        infoPanel.add(infoLabel);

        // 按钮面板
        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 10));
        buttonPanel.add(toUtf8Btn);
        buttonPanel.add(toGbkBtn);

        // 状态面板
        JPanel statusPanel = new JPanel();
        statusPanel.setBackground(Color.WHITE);
        statusPanel.setLayout(new FlowLayout(FlowLayout.LEFT));
        statusPanel.add(statusLabel);

        // 组装所有面板
        add(titlePanel, BorderLayout.NORTH);
        add(infoPanel, BorderLayout.PAGE_START);
        add(filePathField, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.PAGE_END);
        add(statusPanel, BorderLayout.SOUTH);
    }

    private void convertEncoding(String targetEncodingName) {
        if (selectedFile == null) {
            showMessage("请先拖入一个文件！", WARNING_COLOR);
            return;
        }

        try {
            // 显示转换中状态
            statusLabel.setText("正在转换编码...");
            statusLabel.setForeground(WARNING_COLOR);
            toUtf8Btn.setEnabled(false);
            toGbkBtn.setEnabled(false);

            Path path = selectedFile.toPath();
            byte[] bytes = Files.readAllBytes(path);

            // 检测原始编码
            Charset sourceCharset = detectEncoding(bytes);
            Charset targetCharset = Charset.forName(targetEncodingName);

            // 如果源编码与目标编码相同，直接提示
            if (sourceCharset.name().equals(targetCharset.name())) {
                showMessage("文件已是" + targetEncodingName + "编码，无需转换", TEXT_COLOR);
                return;
            }

            String content = new String(bytes, sourceCharset);

            // 构建新文件名（在原文件名后添加编码标识）
            String originalName = selectedFile.getName();
            String newFileName;
            int extIndex = originalName.lastIndexOf('.');

            if (extIndex > 0) {
                String namePart = originalName.substring(0, extIndex);
                String extPart = originalName.substring(extIndex);
                newFileName = namePart + "_" + targetEncodingName.toLowerCase() + extPart;
            } else {
                newFileName = originalName + "_" + targetEncodingName.toLowerCase();
            }

            Path out = Paths.get(selectedFile.getParent(), newFileName);
            Files.write(out, content.getBytes(targetCharset));

            showMessage("转换完成！新文件：" + newFileName, SECONDARY_COLOR);
            filePathField.setText("");
            selectedFile = null;

        } catch (Exception ex) {
            ex.printStackTrace();
            showMessage("转换失败: " + ex.getMessage(), Color.RED);
        } finally {
            // 恢复按钮状态
            toUtf8Btn.setEnabled(true);
            toGbkBtn.setEnabled(true);
        }
    }

    /**
     * 显示状态消息
     */
    private void showMessage(String text, Color color) {
        statusLabel.setText(text);
        statusLabel.setForeground(color);

        // 显示对话框消息
        JOptionPane.showMessageDialog(this, text,
                text.contains("失败") ? "错误" : "提示",
                text.contains("失败") ? JOptionPane.ERROR_MESSAGE : JOptionPane.INFORMATION_MESSAGE);
    }

    // 检测编码
    private Charset detectEncoding(byte[] bytes) {
        try {
            CharsetDecoder decoder = StandardCharsets.UTF_8.newDecoder();
            decoder.onMalformedInput(CodingErrorAction.REPORT);
            decoder.onUnmappableCharacter(CodingErrorAction.REPORT);
            decoder.decode(ByteBuffer.wrap(bytes));
            return StandardCharsets.UTF_8;
        } catch (CharacterCodingException e) {
            // 解码失败，回退到 GBK
            return Charset.forName("GBK");
        }
    }

    public static void main(String[] args) {
        // 设置界面风格
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(() -> new EncodingConverter().setVisible(true));
    }
}
