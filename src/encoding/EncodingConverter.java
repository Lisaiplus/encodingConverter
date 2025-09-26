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

public class EncodingConverter extends JFrame {
    private JTextField filePathField;
    private JButton toUtf8Btn, toGbkBtn;
    private File selectedFile;

    public EncodingConverter() {
        setTitle("文件编码转换工具 (UTF-8 <-> GBK)");
        setSize(520, 520);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        filePathField = new JTextField("拖拽文件到这里...");
        filePathField.setEditable(false);

        new DropTarget(filePathField, new DropTargetAdapter() {
            public void drop(DropTargetDropEvent dtde) {
                try {
                    dtde.acceptDrop(DnDConstants.ACTION_COPY);
                    java.util.List<File> droppedFiles =
                            (java.util.List<File>) dtde.getTransferable().getTransferData(DataFlavor.javaFileListFlavor);
                    if (!droppedFiles.isEmpty()) {
                        selectedFile = droppedFiles.get(0);
                        filePathField.setText(selectedFile.getAbsolutePath());
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        });

        toUtf8Btn = new JButton("转换为 UTF-8");
        toGbkBtn = new JButton("转换为 GBK");
        toUtf8Btn.addActionListener(e -> convertEncoding("UTF-8"));
        toGbkBtn.addActionListener(e -> convertEncoding("GBK"));

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(toUtf8Btn);
        buttonPanel.add(toGbkBtn);

        add(filePathField, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void convertEncoding(String targetEncodingName) {
        if (selectedFile == null) {
            JOptionPane.showMessageDialog(this, "请先拖入一个文件！");
            return;
        }
        try {
            Path path = selectedFile.toPath();
            byte[] bytes = Files.readAllBytes(path);

            // 简单检测原始编码（尝试用 UTF-8 解码，有错误则认为是 GBK）
            Charset sourceCharset = detectEncoding(bytes);
            Charset targetCharset = Charset.forName(targetEncodingName);

            String content = new String(bytes, sourceCharset);

            String newFileName = selectedFile.getParent() + File.separator
                    + selectedFile.getName() + (targetEncodingName.equals("UTF-8") ? "_utf8" : "_gbk");

            // 保留原文件扩展名（如果有）
            String ext = "";
            int idx = selectedFile.getName().lastIndexOf('.');
            if (idx >= 0) {
                ext = selectedFile.getName().substring(idx);
            }
            Path out = Paths.get(newFileName + ext);

            Files.write(out, content.getBytes(targetCharset));

            JOptionPane.showMessageDialog(this, "转换完成！新文件：" + out.toString());
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "转换失败: " + ex.getMessage());
        }
    }

    // 用 CharsetDecoder 报错策略来检测是否为 UTF-8（若不能正确解码则认为是 GBK）
    private Charset detectEncoding(byte[] bytes) {
        try {
            CharsetDecoder decoder = StandardCharsets.UTF_8.newDecoder();
            decoder.onMalformedInput(CodingErrorAction.REPORT);
            decoder.onUnmappableCharacter(CodingErrorAction.REPORT);
            decoder.decode(ByteBuffer.wrap(bytes));
            return StandardCharsets.UTF_8;
        } catch (CharacterCodingException e) {
            // 解码失败，回退到 GBK（你可以改为其他默认）
            return Charset.forName("GBK");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new EncodingConverter().setVisible(true));
    }
}
