package encoding;

import javax.swing.*;
import java.awt.*;
import java.awt.dnd.*;
import java.awt.datatransfer.*;
import java.io.File;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.util.List;

public class EncodingConverterChatGpt extends JFrame {

    private File selectedFile;
    private JComboBox<String> sourceCharsetBox;
    private JComboBox<String> targetCharsetBox;

    public EncodingConverterChatGpt() {
        setTitle("文件编码转换工具");
        setSize(500, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // 支持的编码
        String[] encodings = {"UTF-8", "GBK", "UTF-16"};

        // 界面布局
        JPanel panel = new JPanel(new BorderLayout());

        // 顶部 - 文件选择按钮
        JButton chooseButton = new JButton("选择文件");
        JLabel fileLabel = new JLabel("未选择文件", JLabel.CENTER);

        chooseButton.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            int result = chooser.showOpenDialog(this);
            if (result == JFileChooser.APPROVE_OPTION) {
                selectedFile = chooser.getSelectedFile();
                fileLabel.setText("已选择文件: " + selectedFile.getName());
            }
        });

        JPanel topPanel = new JPanel();
        topPanel.add(chooseButton);
        topPanel.add(fileLabel);

        // 中间 - 拖拽区域
        JTextArea dropArea = new JTextArea("拖拽文件到这里");
        dropArea.setEditable(false);
        dropArea.setBackground(Color.LIGHT_GRAY);
        dropArea.setFont(new Font("宋体", Font.BOLD, 16));
        dropArea.setDragEnabled(true);

        // 拖拽支持
        new DropTarget(dropArea, new DropTargetListener() {
            @Override
            public void dragEnter(DropTargetDragEvent dtde) {}
            @Override
            public void dragOver(DropTargetDragEvent dtde) {}
            @Override
            public void dropActionChanged(DropTargetDragEvent dtde) {}
            @Override
            public void dragExit(DropTargetEvent dte) {}
            @Override
            public void drop(DropTargetDropEvent dtde) {
                dtde.acceptDrop(DnDConstants.ACTION_COPY);
                try {
                    Transferable t = dtde.getTransferable();
                    List<File> droppedFiles = (List<File>) t.getTransferData(DataFlavor.javaFileListFlavor);
                    if (!droppedFiles.isEmpty()) {
                        selectedFile = droppedFiles.get(0);
                        fileLabel.setText("已选择文件: " + selectedFile.getName());
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        });

        // 底部 - 转换操作
        JPanel bottomPanel = new JPanel();
        sourceCharsetBox = new JComboBox<>(encodings);
        targetCharsetBox = new JComboBox<>(encodings);
        JButton convertButton = new JButton("开始转换");

        convertButton.addActionListener(e -> convertFile());

        bottomPanel.add(new JLabel("源编码:"));
        bottomPanel.add(sourceCharsetBox);
        bottomPanel.add(new JLabel("目标编码:"));
        bottomPanel.add(targetCharsetBox);
        bottomPanel.add(convertButton);

        // 加到面板
        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(dropArea), BorderLayout.CENTER);
        panel.add(bottomPanel, BorderLayout.SOUTH);

        add(panel);
    }

    private void convertFile() {
        if (selectedFile == null) {
            JOptionPane.showMessageDialog(this, "请先选择文件", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String sourceCharset = (String) sourceCharsetBox.getSelectedItem();
        String targetCharset = (String) targetCharsetBox.getSelectedItem();

        if (sourceCharset.equals(targetCharset)) {
            JOptionPane.showMessageDialog(this, "源编码和目标编码不能相同", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            // 按源编码读取
            byte[] bytes = Files.readAllBytes(selectedFile.toPath());
            String content = new String(bytes, Charset.forName(sourceCharset));

            // 按目标编码写出
            File newFile = new File(selectedFile.getParent(),
                    selectedFile.getName() + "_" + targetCharset + ".txt");
            Files.write(newFile.toPath(), content.getBytes(Charset.forName(targetCharset)));

            JOptionPane.showMessageDialog(this, "转换成功！新文件: " + newFile.getName(),
                    "成功", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "转换失败: " + ex.getMessage(),
                    "错误", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new EncodingConverterChatGpt().setVisible(true);
        });
    }
}

