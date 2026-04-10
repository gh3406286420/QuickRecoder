package org.example;
// import com.toedter.calendar.JDateChooser;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Main extends JFrame {
    // 常量定义
    private static final String DEFAULT_STORAGE_PATH = System.getProperty("user.home") + File.separator + "快捷记录器.txt";
    private static final String STATS_TIME_PATH = System.getProperty("user.home") + File.separator + "记录时间统计.txt";
    private static final String STATS_LABEL_PATH = System.getProperty("user.home") + File.separator + "标签时间统计.txt";
    private static final String QUOTES_STORAGE_PATH = System.getProperty("user.home") + File.separator + "语录录存储.txt";
    private static final String TODO_STORAGE_PATH = System.getProperty("user.home") + File.separator + "待办事项.txt";
    private static final String CONFIG_PATH = System.getProperty("user.home") + File.separator + "QuickRecordConfig.txt"; // 配置文件路径
    private static final String HEATMAP_DATA_PATH = System.getProperty("user.home") + File.separator + "热力图数据.txt"; // 热力图数据存储路径
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("MM.dd");
    private static final SimpleDateFormat FULL_DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd");

    // 主题相关常量
    private static final String DEFAULT_THEME = "Acryl";
    private static final Map<String, String> THEME_MAP = new HashMap<>();
    static {
        // JTattoo主题
        THEME_MAP.put("Acryl", "com.jtattoo.plaf.acryl.AcrylLookAndFeel");
        THEME_MAP.put("Aluminium", "com.jtattoo.plaf.aluminium.AluminiumLookAndFeel");
        THEME_MAP.put("Bernstein", "com.jtattoo.plaf.bernstein.BernsteinLookAndFeel");
        THEME_MAP.put("Fast", "com.jtattoo.plaf.fast.FastLookAndFeel");
        THEME_MAP.put("Graphite", "com.jtattoo.plaf.graphite.GraphiteLookAndFeel");
        THEME_MAP.put("HiFi", "com.jtattoo.plaf.hifi.HiFiLookAndFeel");
        THEME_MAP.put("Luna", "com.jtattoo.plaf.luna.LunaLookAndFeel");
        THEME_MAP.put("McWin", "com.jtattoo.plaf.mcwin.McWinLookAndFeel");
        THEME_MAP.put("Mint", "com.jtattoo.plaf.mint.MintLookAndFeel");
        THEME_MAP.put("Smart", "com.jtattoo.plaf.smart.SmartLookAndFeel");
        THEME_MAP.put("Texture", "com.jtattoo.plaf.texture.TextureLookAndFeel");

        // FlatLaf主题
        THEME_MAP.put("Flat Light", "com.formdev.flatlaf.FlatLightLaf");
        THEME_MAP.put("Flat Dark", "com.formdev.flatlaf.FlatDarkLaf");
        THEME_MAP.put("Flat IntelliJ", "com.formdev.flatlaf.FlatIntelliJLaf");
        THEME_MAP.put("Flat Darcula", "com.formdev.flatlaf.FlatDarculaLaf");
        THEME_MAP.put("Material Darker", "com.formdev.flatlaf.intellijthemes.materialthemeuilite.FlatMaterialDarkerIJTheme");
        THEME_MAP.put("Material Lighter", "com.formdev.flatlaf.intellijthemes.materialthemeuilite.FlatMaterialLighterIJTheme");
        THEME_MAP.put("Arc Orange", "com.formdev.flatlaf.intellijthemes.FlatArcOrangeIJTheme");
        THEME_MAP.put("Cyan Light", "com.formdev.flatlaf.intellijthemes.FlatCyanLightIJTheme");
        THEME_MAP.put("Dracula", "com.formdev.flatlaf.intellijthemes.FlatDraculaIJTheme");
        THEME_MAP.put("One Dark", "com.formdev.flatlaf.intellijthemes.FlatOneDarkIJTheme");

        // Darcula主题
        THEME_MAP.put("Darcula", "com.github.weisj.darklaf.theme.DarculaTheme");
        THEME_MAP.put("IntelliJ", "com.github.weisj.darklaf.theme.IntelliJTheme");
        THEME_MAP.put("Solarized Dark", "com.github.weisj.darklaf.theme.SolarizedDarkTheme");
        THEME_MAP.put("Solarized Light", "com.github.weisj.darklaf.theme.SolarizedLightTheme");
    }
    // 日期格式常量（确保已存在）


    // 颜色配置（默认值与当前值分离）
    private static final Color DEFAULT_BACKGROUND_COLOR = new Color(30, 30, 30);
    private static final Color DEFAULT_text_COLOR = Color.WHITE;
    private static final Color DEFAULT_BUTTON_TEXT_COLOR = new Color(13, 22, 27);
    private static final Color DEFAULT_HIGHLIGHT_COLOR = new Color(255, 255, 100);
    private static final Color DEFAULT_BUTTON_BG_COLOR = new Color(50, 50, 50);
    private static final Color DEFAULT_OPTION_text_COLOR = Color.BLACK;
    private Color backgroundColor = DEFAULT_BACKGROUND_COLOR;
    private Color textColor = DEFAULT_text_COLOR;
    private Color accentColor = DEFAULT_BUTTON_TEXT_COLOR;
    private Color highlightColor = DEFAULT_HIGHLIGHT_COLOR;
    private Color buttonColor = DEFAULT_BUTTON_BG_COLOR;
    private final Color optiontextColor = DEFAULT_OPTION_text_COLOR;

    // 组件
    private JTextPane textPane;
    private String storagePath = DEFAULT_STORAGE_PATH;
    private String statsTimePath = STATS_TIME_PATH;
    private String statsLabelPath = STATS_LABEL_PATH;
    private String quotesStoragePath = QUOTES_STORAGE_PATH;
    private String todoStoragePath = TODO_STORAGE_PATH;
    private JPanel searchPanel;
    private JTextField searchField;
    private final List<Highlight> currentHighlights = new ArrayList<>();
    private int currentHighlightIndex = -1;
    private final Set<String> existingKeys = new HashSet<>();
    private final Set<String> existingLabels = new HashSet<>();
    private marqueePanel marqueePanel;
    private final List<String> quotesList = new ArrayList<>();
    private javax.swing.Timer marqueeTimer;
    private JTextField todoContentField; // 待办内容输入框（标准化输入）
    private JTextField todoDateField; // 待办日期输入框（标准化输入）
    private JTextArea todoListArea;
    private JLabel daysLeftLabel;
    private JButton saveEditButton; // 新增：确认修改修改按钮
    // 新增：文本修改状态标记
    private String currentTheme = DEFAULT_THEME; // 当前选择的主题

    // 数据结构
    private final Map<String, Map<String, List<TimeEntry>>> timeData = new HashMap<>();
    private final Map<String, Map<String, String>> contentData = new HashMap<>();
    private final Map<Integer, Map<String, Double>> yearlyDailyTotalTime = new HashMap<>(); // 按年份组织的每日总时间
    private final Map<String, Double> dailyTotalTime = new HashMap<>(); // 保持兼容性的当前年份数据
    private Map<String, Map<String, Double>> timeOfDayStats = new HashMap<>();
    private final Map<String, Map<String, Double>> labelStats = new HashMap<>();
    private List<TodoItem> todoItems = new ArrayList<>();

    public Main() {
        super("QuickRecord");
        loadConfig(); // 优先加载配置（存储地址+颜色）
        initializeUI();
        loadData();
        loadHeatmapData(); // 加载热力图数据
        loadquotes();
        loadTodoItems();
        updateTextPane();
        startMarquee();
        updateTodoDaysLeft();
    }

    private void initializeUI() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 800);
        setLocationRelativeTo(null);
        getContentPane().setBackground(backgroundColor);
        setLayout(new BorderLayout());

        // 顶部面板
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(backgroundColor);
        topPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JLabel dateLabel = new JLabel(DATE_FORMAT.format(new Date()));
        dateLabel.setForeground(textColor);
        topPanel.add(dateLabel, BorderLayout.WEST);

        marqueePanel = new marqueePanel();
        marqueePanel.setBackground(buttonColor);
        marqueePanel.setPreferredSize(new Dimension(getWidth(), 30));
        topPanel.add(marqueePanel, BorderLayout.CENTER);

        JButton randomQuoteButton = new JButton("随机");
        styleButton(randomQuoteButton);
        randomQuoteButton.addActionListener(e -> showRandomQuote());
        topPanel.add(randomQuoteButton, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);

        // 主内容面板
        JPanel mainContentPanel = new JPanel(new BorderLayout());
        mainContentPanel.setBackground(backgroundColor);

// 左侧功能按钮面板
        JPanel leftPanelWrapper = new JPanel(new BorderLayout());
        leftPanelWrapper.setBackground(backgroundColor);
        leftPanelWrapper.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel leftPanel = new JPanel(new GridLayout(0, 1, 10, 10)); // 0行表示自动计算行数，1列
        leftPanel.setBackground(backgroundColor);

// 统计按钮组
        JPanel statsButtonPanel = new JPanel(new BorderLayout());
        JButton statsButton = new JButton("统计");
        styleButton(statsButton);
        statsButton.addActionListener(e -> showStatsPanel(false));

        JButton yearHeatmapButton = new JButton("年度热力图");
        styleButton(yearHeatmapButton);
        yearHeatmapButton.setPreferredSize(new Dimension(120, 25));
        yearHeatmapButton.addActionListener(e -> showStatsPanel(true));

        statsButtonPanel.add(statsButton, BorderLayout.CENTER);
        statsButtonPanel.add(yearHeatmapButton, BorderLayout.SOUTH);
        leftPanel.add(statsButtonPanel);

// 其他功能按钮
        JButton addContentButton = new JButton("添加内容块");
        styleButton(addContentButton);
        addContentButton.addActionListener(e -> showAddContentDialog(null, null, null));
        leftPanel.add(addContentButton);

        JButton addTimeButton = new JButton("添加时间块");
        styleButton(addTimeButton);
        addTimeButton.addActionListener(e -> showAddTimeDialog(null, null, null));
        leftPanel.add(addTimeButton);


        JButton settingButton = new JButton("设置存储地址");
        styleButton(settingButton);
        settingButton.addActionListener(e -> showStorageSettingsDialog());
        leftPanel.add(settingButton);

        JButton colorSettingButton = new JButton("设置颜色");
        styleButton(colorSettingButton);
        colorSettingButton.addActionListener(e -> showColorSettingsDialog());
        leftPanel.add(colorSettingButton);

        JButton quoteSettingButton = new JButton("设置语录");
        styleButton(quoteSettingButton);
        quoteSettingButton.addActionListener(e -> showQuoteSettingsDialog());
        leftPanel.add(quoteSettingButton);

        JButton switchtextButton = new JButton("新建/切换文本");
        styleButton(switchtextButton);
        switchtextButton.addActionListener(e -> showSwitchtextDialog());
        leftPanel.add(switchtextButton);

        JButton closeButton = new JButton("关闭");
        styleButton(closeButton);
        closeButton.addActionListener(e -> {
            saveConfig(); // 关闭时保存配置
            System.exit(0);
        });
        leftPanel.add(closeButton);

        // 风格切换按钮
        JButton themeButton = new JButton("切换风格");
        styleButton(themeButton);
        themeButton.addActionListener(e -> showThemeSelectionDialog());
        leftPanel.add(themeButton);


        // 将按钮面板添加到滚动面板
        JScrollPane leftScrollPane = new JScrollPane(leftPanel);
        leftScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        leftScrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        leftScrollPane.setBorder(null);
        leftScrollPane.getVerticalScrollBar().setUnitIncrement(16);

        // 将滚动面板添加到包装面板
        leftPanelWrapper.add(leftScrollPane, BorderLayout.CENTER);

        // 将包装面板添加到主内容面板
        mainContentPanel.add(leftPanelWrapper, BorderLayout.WEST);

        // 右侧容器（文本区+待办区）
        JPanel rightContainer = new JPanel(new BorderLayout());
        rightContainer.setBackground(backgroundColor);

        // 搜索面板
        searchPanel = new JPanel(new BorderLayout(5, 5));
        searchPanel.setBackground(backgroundColor);
        searchPanel.setBorder(new EmptyBorder(5, 10, 5, 10));
        searchPanel.setVisible(false);

        searchField = new JTextField();
        searchField.setBackground(buttonColor);
        searchField.setForeground(textColor);
        searchField.addActionListener(e -> searchtext());

        JPanel searchButtonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        searchButtonPanel.setBackground(backgroundColor);

        JButton searchButton = new JButton("🔍");
        styleButton(searchButton);
        searchButton.addActionListener(e -> searchtext());

        JButton prevButton = new JButton("↑");
        styleButton(prevButton);
        prevButton.addActionListener(e -> goToPrevHighlight());

        JButton nextButton = new JButton("↓");
        styleButton(nextButton);
        nextButton.addActionListener(e -> goToNextHighlight());

        JButton clearButton = new JButton("✕");
        styleButton(clearButton);
        clearButton.addActionListener(e -> clearHighlights());

        searchButtonPanel.add(searchButton);
        searchButtonPanel.add(prevButton);
        searchButtonPanel.add(nextButton);
        searchButtonPanel.add(clearButton);

        searchPanel.add(searchField, BorderLayout.CENTER);
        searchPanel.add(searchButtonPanel, BorderLayout.EAST);

        rightContainer.add(searchPanel, BorderLayout.NORTH);

        // 文本面板（新增：添加确认修改按钮的面板）
        JPanel textPanel = new JPanel(new BorderLayout());
        textPanel.setBackground(backgroundColor);
        textPanel.setBorder(new EmptyBorder(10, 0, 10, 10));

        textPane = new JTextPane();
        textPane.setEditable(true);
        textPane.setBackground(backgroundColor);
        textPane.setForeground(textColor); // 应用文档文字颜色
        textPane.setBorder(new EmptyBorder(10, 10, 10, 10));

        StyledDocument doc = textPane.getStyledDocument();
        SimpleAttributeSet attrs = new SimpleAttributeSet();
        StyleConstants.setLineSpacing(attrs, 0.2f);
        StyleConstants.setLeftIndent(attrs, 0);
        doc.setParagraphAttributes(0, doc.getLength(), attrs, false);

        // 新增：文本修改监听器（增加修改状态标记）
        textPane.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                saveEditButton.setVisible(true);
                handletextFormatting();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                saveEditButton.setVisible(true);
                handletextFormatting();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                saveEditButton.setVisible(true);
                handletextFormatting();
            }
        });

        JScrollPane scrollPane = new JScrollPane(textPane);
        scrollPane.setBackground(backgroundColor);
        scrollPane.setBorder(BorderFactory.createLineBorder(buttonColor));
        textPanel.add(scrollPane, BorderLayout.CENTER);
// 新增：标签点击监听器（点击“早上/中午/晚上”弹出时间块窗口，点击其他标签弹出内容块窗口）
        textPane.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 1) { // 单击标签
                    try {
                        // 获取点击位置对应的文档偏移量
                        int offset = textPane.viewToModel(e.getPoint());
                        StyledDocument doc = textPane.getStyledDocument();
                        String text = doc.getText(0, doc.getLength());

                        // 找到点击行的起始和结束位置
                        int lineStart = offset;
                        while (lineStart > 0 && text.charAt(lineStart - 1) != '\n') {
                            lineStart--;
                        }
                        int lineEnd = offset;
                        while (lineEnd < text.length() && text.charAt(lineEnd) != '\n') {
                            lineEnd++;
                        }
                        String clickedLine = text.substring(lineStart, lineEnd).trim();

                        // 1. 点击“早上/中午/晚上”标签：弹出添加时间块窗口
                        if (clickedLine.startsWith("早上:") || clickedLine.startsWith("中午:") || clickedLine.startsWith("晚上:")) {
                            String timeLabel = clickedLine.split(":")[0]; // 提取“早上/中午/晚上”
                            // 查找当前行对应的日期（向上找最近的日期行）
                            String currentDate = null;
                            int dateLineStart = lineStart - 1;
                            while (dateLineStart >= 0) {
                                // 找到上一行的起始位置
                                int prevLineEnd = dateLineStart;
                                while (prevLineEnd > 0 && text.charAt(prevLineEnd - 1) != '\n') {
                                    prevLineEnd--;
                                }
                                String prevLine = text.substring(prevLineEnd, dateLineStart + 1).trim();
                                if (isDateLine(prevLine)) {
                                    currentDate = prevLine;
                                    break;
                                }
                                dateLineStart = prevLineEnd - 1;
                            }
                            // 没有找到日期则用当前日期
                            if (currentDate == null) {
                                currentDate = DATE_FORMAT.format(new Date());
                            }
                            // 弹出时间块窗口（编辑模式，若有现有数据则加载）
                            showAddTimeDialog(currentDate, timeLabel, getTimeEntryFromLine(currentDate, timeLabel, clickedLine));
                        }
                        // 2. 点击普通标签（key: content）：弹出添加内容块窗口
                        else if (clickedLine.contains(":") && !isDateLine(clickedLine)) {
                            String[] keyValue = clickedLine.split(":", 2);
                            if (keyValue.length == 2) {
                                String key = keyValue[0].trim();
                                String content = keyValue[1].trim();
                                // 查找当前行对应的日期
                                String currentDate = null;
                                int dateLineStart = lineStart - 1;
                                while (dateLineStart >= 0) {
                                    int prevLineEnd = dateLineStart;
                                    while (prevLineEnd > 0 && text.charAt(prevLineEnd - 1) != '\n') {
                                        prevLineEnd--;
                                    }
                                    String prevLine = text.substring(prevLineEnd, dateLineStart + 1).trim();
                                    if (isDateLine(prevLine)) {
                                        currentDate = prevLine;
                                        break;
                                    }
                                    dateLineStart = prevLineEnd - 1;
                                }
                                if (currentDate == null) {
                                    currentDate = DATE_FORMAT.format(new Date());
                                }
                                // 弹出内容块窗口（编辑模式）
                                showAddContentDialog(currentDate, key, content);
                            }
                        }
                    } catch (BadLocationException ex) {
                        ex.printStackTrace();
                    }
                }
            }
        });
        // 新增：确认修改按钮（默认隐藏）
        saveEditButton = new JButton("确认修改");
        styleButton(saveEditButton);
        saveEditButton.setVisible(false);
        saveEditButton.addActionListener(e -> {
            // 解析文本面板内容到数据结构
            parseTextPaneContent();
            // 保存数据
            saveData();
            // 更新状态
            saveEditButton.setVisible(false);
            JOptionPane.showMessageDialog(Main.this, "修改已保存");
        });
        // 按钮定位到右下角
        JPanel editButtonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        editButtonPanel.setBackground(backgroundColor);
        editButtonPanel.add(saveEditButton);
        textPanel.add(editButtonPanel, BorderLayout.SOUTH);

        rightContainer.add(textPanel, BorderLayout.CENTER);

        // 待办事项区域（改进：降低高度+标准化输入+支持修改）
        JPanel todoPanel = new JPanel(new BorderLayout());
        todoPanel.setBackground(backgroundColor);
        todoPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        todoPanel.setPreferredSize(new Dimension(rightContainer.getWidth(), 180)); // 调整高度容纳修改按钮

        // 待办输入区（标准化：内容框+日期选择器）
        JPanel todoTopPanel = new JPanel(new BorderLayout(5, 5));
        todoTopPanel.setBackground(backgroundColor);

        JPanel todoInputPanel = new JPanel(new BorderLayout(5, 0));
        todoInputPanel.setBackground(backgroundColor);

        // 待办内容输入框
        todoContentField = new JTextField("请输入待办内容");
        todoContentField.setBackground(buttonColor);
        todoContentField.setForeground(textColor);
        todoContentField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (todoContentField.getText().equals("请输入待办内容")) {
                    todoContentField.setText("");
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (todoContentField.getText().isEmpty()) {
                    todoContentField.setText("请输入待办内容");
                }
            }
        });

        // 日期输入框（替代日期选择器）
        todoDateField = new JTextField(FULL_DATE_FORMAT.format(new Date()));
        todoDateField.setBackground(buttonColor);
        todoDateField.setForeground(textColor);
        todoDateField.setPreferredSize(new Dimension(120, 25));
        todoDateField.setToolTipText("请输入日期格式：yyyy-MM-dd");
        todoDateField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                // 验证日期格式
                try {
                    FULL_DATE_FORMAT.parse(todoDateField.getText());
                } catch (ParseException ex) {
                    JOptionPane.showMessageDialog(Main.this, "日期格式格式不正确: " + todoDateField.getText() + "\n请使用格式：yyyy-MM-dd");
                    todoDateField.setText(FULL_DATE_FORMAT.format(new Date()));
                }
            }
        });

// 待办操作按钮组（修改后：3列，新增删除按钮）
        JPanel todoBtnPanel = new JPanel(new GridLayout(1, 3, 5, 0)); // 列数从2→3
        todoBtnPanel.setBackground(backgroundColor);

        JButton addTodoButton = new JButton("添加待办");
        styleButton(addTodoButton);
        addTodoButton.addActionListener(e -> addTodoItem());
        addTodoButton.setPreferredSize(new Dimension(100, 25));

        JButton editTodoButton = new JButton("修改选中");
        styleButton(editTodoButton);
        editTodoButton.addActionListener(e -> editSelectedTodo());
        editTodoButton.setPreferredSize(new Dimension(100, 25));

// 新增：删除选中待办按钮
        JButton deleteTodoButton = new JButton("删除选中");
        styleButton(deleteTodoButton);
        deleteTodoButton.addActionListener(e -> deleteSelectedTodo());
        deleteTodoButton.setPreferredSize(new Dimension(100, 25));

// 按钮顺序：添加 → 修改 → 删除
        todoBtnPanel.add(addTodoButton);
        todoBtnPanel.add(editTodoButton);
        todoBtnPanel.add(deleteTodoButton); // 新增按钮加入面板
        todoInputPanel.add(todoBtnPanel, BorderLayout.SOUTH);

        // 待办列表（改为可选中）
// 1. 先定义并初始化 todoListArea（可选中的文本区域）
        todoListArea = new JTextArea() {
            // 重写选中逻辑（之前提供的代码）
            @Override
            public void setSelectionStart(int selectionStart) {         int start = selectionStart;
                // 自动定位到行首
                while (start > 0 && getText().charAt(start - 1) != '\n') {
                    start--;
                }
                super.setSelectionStart(start); }
            @Override
            public void setSelectionEnd(int selectionEnd) {         int end = selectionEnd;
                // 自动定位到行尾（包含换行符）
                while (end < getText().length() && getText().charAt(end) != '\n') {
                    end++;
                }
                // 如果不是最后一行，包含换行符；最后一行则选中到结尾
                if (end < getText().length()) {
                    end++; // 包含换行符，确保整行选中
                }
                super.setSelectionEnd(end); }
        };
// 设置 todoListArea 的属性（背景、前景、选中样式等）
        todoListArea.setEditable(false);
        todoListArea.setBackground(buttonColor);
        todoListArea.setForeground(textColor);
        todoListArea.setSelectionColor(highlightColor);
        todoListArea.setSelectedTextColor(optiontextColor);
        todoListArea.setFocusable(true);
        todoListArea.setCursor(Cursor.getPredefinedCursor(Cursor.TEXT_CURSOR));

// 添加鼠标监听（自动选中整行）
        todoListArea.addMouseListener(new MouseAdapter() {    @Override
        public void mouseClicked(MouseEvent e) {
            // 计算点击位置对应的文本偏移量
            int offset = todoListArea.viewToModel(e.getPoint());
            // 自动选中当前行
            int start = offset;
            while (start > 0 && todoListArea.getText().charAt(start - 1) != '\n') {
                start--;
            }
            int end = offset;
            while (end < todoListArea.getText().length() && todoListArea.getText().charAt(end) != '\n') {
                end++;
            }
            if (end < todoListArea.getText().length()) {
                end++; // 包含换行符
            }
            todoListArea.setSelectionStart(start);
            todoListArea.setSelectionEnd(end);
        }});

// 2. 定义并初始化 todoScroll（必须在 todoListArea 之后）
        JScrollPane todoScroll = new JScrollPane(todoListArea);
        todoScroll.setPreferredSize(new Dimension(todoScroll.getWidth(), 100));

// 3. 最后将 todoScroll 添加到父容器（此时 todoScroll 已正确定义）
        todoTopPanel.add(todoInputPanel, BorderLayout.NORTH);
        todoTopPanel.add(todoScroll, BorderLayout.CENTER); // 此时不会报错

        // 剩余天数提示
        daysLeftLabel = new JLabel("距离最近截止日期剩余天数：-- 天");
        daysLeftLabel.setForeground(textColor);
        daysLeftLabel.setHorizontalAlignment(SwingConstants.CENTER);

        todoPanel.add(todoTopPanel, BorderLayout.CENTER);
        todoPanel.add(daysLeftLabel, BorderLayout.SOUTH);

        rightContainer.add(todoPanel, BorderLayout.SOUTH);

        mainContentPanel.add(rightContainer, BorderLayout.CENTER);

        add(mainContentPanel, BorderLayout.CENTER);
    }

    /**
     * 新增：解析文本面板内容到数据结构
     */
    private void parseTextPaneContent() {
        // 清空原有数据
        timeData.clear();
        contentData.clear();
        existingKeys.clear();
        existingLabels.clear();

        String text = textPane.getText();
        String[] lines = text.split("\n");
        String currentDate = null;

        for (String line : lines) {
            line = line.trim();
            if (line.isEmpty()) continue;

            // 识别日期行
            if (isDateLine(line)) {
                currentDate = line;
                continue;
            }

            if (currentDate == null) continue;

            // 识别时间块行（早上/中午/晚上）
            if (line.startsWith("早上:") || line.startsWith("中午:") || line.startsWith("晚上:")) {
                parseTimeBlockLine(currentDate, line);
            }
            // 识别内容块行（key: value）
            else {
                int colonIndex = line.indexOf(":");
                if (colonIndex > 0) {
                    String key = line.substring(0, colonIndex).trim();
                    String content = line.substring(colonIndex + 1).trim();
                    contentData.computeIfAbsent(currentDate, k -> new HashMap<>()).put(key, content);
                    existingKeys.add(key);
                }
            }
        }
        loadStatsData();
    }
    
    /**
     * 公共方法：获取文本内容
     * @return 文本内容
     */
    public String getTextContent() {
        return textPane.getText();
    }
    
    /**
     * 公共方法：设置文本内容
     * @param content 要设置的文本内容
     */
    public void setTextContent(String content) {
        textPane.setText(content);
        parseTextPaneContent();
        saveData();
    }
    
    /**
     * 公共方法：获取待办事项列表
     * @return 待办事项列表
     */
    public List<TodoItem> getTodoItems() {
        return todoItems;
    }
    
    /**
     * 公共方法：添加待办事项
     * @param content 待办事项内容
     * @param deadline 截止日期
     */
    public void addTodoItem(String content, Date deadline) {
        todoItems.add(new TodoItem(content, deadline));
        Collections.sort(todoItems, Comparator.comparing(TodoItem::deadline));
        saveTodoItems();
        updateTodoDaysLeft();
    }
    
    /**
     * 公共方法：更新待办事项
     * @param index 待办事项索引
     * @param content 新的内容
     * @param deadline 新的截止日期
     */
    public void updateTodoItem(int index, String content, Date deadline) {
        if (index >= 0 && index < todoItems.size()) {
            todoItems.set(index, new TodoItem(content, deadline));
            Collections.sort(todoItems, Comparator.comparing(TodoItem::deadline));
            saveTodoItems();
            updateTodoDaysLeft();
        }
    }
    
    /**
     * 公共方法：删除待办事项
     * @param index 待办事项索引
     */
    public void deleteTodoItem(int index) {
        if (index >= 0 && index < todoItems.size()) {
            todoItems.remove(index);
            saveTodoItems();
            updateTodoDaysLeft();
        }
    }
    
    /**
     * 公共方法：获取随机语录
     * @return 随机语录
     */
    public String getRandomQuote() {
        if (quotesList.isEmpty()) {
            return "欢迎使用 QuickRecorder";
        }
        int randomIndex = new Random().nextInt(quotesList.size());
        return quotesList.get(randomIndex);
    }

    /**
     * 新增：删除选中的待办事项
     */
    private void deleteSelectedTodo() {
        int start = todoListArea.getSelectionStart();
        int end = todoListArea.getSelectionEnd();

        if (start >= end || todoItems.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请先选中一个待办事项");
            return;
        }

        String selectedtext = todoListArea.getSelectedText();
        if (selectedtext == null) {
            JOptionPane.showMessageDialog(this, "请先选中一个待办事项");
            return;
        }

        try {
            // 提取选中的待办序号
            int index = Integer.parseInt(selectedtext.substring(0, selectedtext.indexOf("."))) - 1;
            if (index >= 0 && index < todoItems.size()) {
                // 确认删除
                int confirm = JOptionPane.showConfirmDialog(
                        this,
                        "确定要删除选中的待办事项吗？",
                        "确认删除",
                        JOptionPane.YES_NO_OPTION
                );
                if (confirm == JOptionPane.YES_OPTION) {
                    todoItems.remove(index);
                    updateTodoListDisplay();
                    saveTodoItems();
                    updateTodoDaysLeft();
                    JOptionPane.showMessageDialog(this, "已删除");
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "请完整选中一个待办事项");
        }
    }

    /**
     * 优化：修改选中的待办事项，确保更新后按钮状态正确恢复
     */
    /**
     * 优化：修改选中的待办事项，确保更新后按钮状态正确恢复
     */
    private void editSelectedTodo() {
        int start = todoListArea.getSelectionStart();
        int end = todoListArea.getSelectionEnd();

        if (start >= end || todoItems.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请先选中一个待办事项");
            return;
        }

        String selectedtext = todoListArea.getSelectedText();
        if (selectedtext == null) {
            JOptionPane.showMessageDialog(this, "请先选中一个待办事项");
            return;
        }

        try {
            // 提取选中项的索引（格式：1. 内容... → 取数字部分）
            int index = Integer.parseInt(selectedtext.substring(0, selectedtext.indexOf("."))) - 1;
            if (index >= 0 && index < todoItems.size()) {
                TodoItem item = todoItems.get(index);
                // 调用修改窗口，传入原始数据
                showTodoDialog(true, index, item.content(), item.deadline());
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "请完整选中一个待办事项（例如：选中“1. 完成作业”）");
        }
    }
    /**
     * 新增：更新待办事项
     */
    /**
     * 待办事项更新逻辑（editSelectedTodo方法依赖此方法）
     */
    private void updateTodoItem(int index) {
        String newContent = todoContentField.getText().trim();
        Date newDeadline = null;
        try {
            newDeadline = FULL_DATE_FORMAT.parse(todoDateField.getText().trim());
        } catch (ParseException e) {
            JOptionPane.showMessageDialog(this, "日期格式格式不正确: " + todoDateField.getText() + "\n请使用格式：yyyy-MM-dd");
            return;
        }

        if (newContent.isEmpty() || newContent.equals("请输入待办内容")) {
            JOptionPane.showMessageDialog(this, "请输入待办内容");
            return;
        }

        if (newDeadline == null) {
            JOptionPane.showMessageDialog(this, "请选择截止日期");
            return;
        }

        // 更新待办列表中的指定项
        todoItems.set(index, new TodoItem(newContent, newDeadline));
        // 按截止日期重新排序
        Collections.sort(todoItems, Comparator.comparing(TodoItem::deadline));
        // 清空输入框
        todoContentField.setText("请输入待办内容");
        // 刷新显示、保存数据、更新天数提示
        updateTodoListDisplay();
        saveTodoItems();
        updateTodoDaysLeft();
        JOptionPane.showMessageDialog(this, "待办事项已更新");
    }

    /**
     * 按钮样式统一设置
     */
    private void styleButton(JButton button) {
        button.setBackground(buttonColor);
        button.setForeground(accentColor);
        button.setBorder(BorderFactory.createLineBorder(accentColor, 1));
        button.setOpaque(true);
        button.setFocusPainted(false);
    }

    /**
     * 统一的待办事项输入/修改窗口
     * @param isEdit 是否为修改模式
     * @param index 待修改项的索引（-1表示新增）
     * @param originalContent 原始内容（修改模式时使用）
     * @param originalDeadline 原始截止日期（修改模式时使用）
     */
    private void showTodoDialog(boolean isEdit, int index, String originalContent, Date originalDeadline) {
        // 创建对话框
        JDialog dialog = new JDialog(this, isEdit ? "修改待办事项" : "添加待办事项", true);
        dialog.setSize(400, 250);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(10, 10));
        dialog.getContentPane().setBackground(backgroundColor);
        ((JPanel) dialog.getContentPane()).setBorder(new EmptyBorder(15, 15, 15, 15));

        // 标题
        JLabel titleLabel = new JLabel(isEdit ? "修改待办事项（格式：内容描述）" : "添加待办事项（格式：内容描述）");
        titleLabel.setForeground(textColor);
        titleLabel.setFont(new Font("SimHei", Font.BOLD, 14));
        dialog.add(titleLabel, BorderLayout.NORTH);

        // 内容输入面板
        JPanel contentPanel = new JPanel(new BorderLayout(5, 15));
        contentPanel.setBackground(backgroundColor);

        // 待办内容输入
        JPanel inputPanel = new JPanel(new BorderLayout(5, 5));
        inputPanel.setBackground(backgroundColor);
        JLabel contentLabel = new JLabel("待办内容：");
        contentLabel.setForeground(textColor);
        JTextField contentField = new JTextField(isEdit ? originalContent : "");
        contentField.setBackground(buttonColor);
        contentField.setForeground(textColor);
        inputPanel.add(contentLabel, BorderLayout.WEST);
        inputPanel.add(contentField, BorderLayout.CENTER);

        // 截止日期输入
        JPanel datePanel = new JPanel(new BorderLayout(5, 5));
        datePanel.setBackground(backgroundColor);
        JLabel dateLabel = new JLabel("截止日期：");
        dateLabel.setForeground(textColor);
        JTextField dateField = new JTextField();
        dateField.setBackground(buttonColor);
        dateField.setForeground(textColor);
        dateField.setPreferredSize(new Dimension(120, 25));
        dateField.setToolTipText("请输入日期格式：yyyy-MM-dd");

        // 设置默认日期（修改模式用原始日期，新增模式用当前日期）
        if (isEdit && originalDeadline != null) {
            dateField.setText(FULL_DATE_FORMAT.format(originalDeadline));
        } else {
            dateField.setText(FULL_DATE_FORMAT.format(new Date()));
        }

        // 添加日期格式验证
        dateField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                try {
                    FULL_DATE_FORMAT.parse(dateField.getText());
                } catch (ParseException ex) {
                    JOptionPane.showMessageDialog(dialog, "日期格式格式不正确: " + dateField.getText() + "\n请使用格式：yyyy-MM-dd");
                    dateField.setText(FULL_DATE_FORMAT.format(new Date()));
                }
            }
        });

        datePanel.add(dateLabel, BorderLayout.WEST);
        datePanel.add(dateField, BorderLayout.CENTER);

        contentPanel.add(inputPanel, BorderLayout.NORTH);
        contentPanel.add(datePanel, BorderLayout.CENTER);
        dialog.add(contentPanel, BorderLayout.CENTER);

        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setBackground(backgroundColor);

        JButton confirmBtn = new JButton(isEdit ? "确认修改" : "确认添加");
        styleButton(confirmBtn);
        confirmBtn.addActionListener(e -> {
            String content = contentField.getText().trim();
            Date deadline;
            try {
                deadline = FULL_DATE_FORMAT.parse(dateField.getText().trim());
            } catch (ParseException ex) {
                JOptionPane.showMessageDialog(dialog, "日期格式格式不正确: " + dateField.getText() + "\n请使用格式：yyyy-MM-dd");
                return;
            }

            // 校验输入
            if (content.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "请输入待办内容");
                return;
            }
            if (deadline == null) {
                JOptionPane.showMessageDialog(dialog, "请选择截止日期");
                return;
            }

            // 处理逻辑
            if (isEdit && index >= 0) {
                // 修改模式：更新指定项
                todoItems.set(index, new TodoItem(content, deadline));
            } else {
                // 新增模式：添加新项
                todoItems.add(new TodoItem(content, deadline));
            }

            // 排序、刷新、保存
            todoItems.sort(Comparator.comparing(TodoItem::deadline));
            updateTodoListDisplay();
            saveTodoItems();
            updateTodoDaysLeft();
            dialog.dispose();
        });

        JButton cancelBtn = new JButton("取消");
        styleButton(cancelBtn);
        cancelBtn.addActionListener(e -> dialog.dispose());

        buttonPanel.add(confirmBtn);
        buttonPanel.add(cancelBtn);
        dialog.add(buttonPanel, BorderLayout.SOUTH);

        dialog.setVisible(true);
    }
    /**
     * 简化后的文本格式化：仅保留基础样式，无长度限制和强制换行
     */
    private void handletextFormatting() {
        SwingUtilities.invokeLater(() -> {
            try {
                StyledDocument doc = textPane.getStyledDocument();

                // 临时移除监听器避免循环
                DocumentListener[] listeners = ((AbstractDocument) doc).getDocumentListeners();
                for (DocumentListener listener : listeners) {
                    doc.removeDocumentListener(listener);
                }

                // 仅应用基础文本颜色和缩进
                SimpleAttributeSet defaultAttr = new SimpleAttributeSet();
                StyleConstants.setLeftIndent(defaultAttr, 0);
                StyleConstants.setForeground(defaultAttr, textColor);
                doc.setParagraphAttributes(0, doc.getLength(), defaultAttr, true);

                // 恢复监听器
                for (DocumentListener listener : listeners) {
                    doc.addDocumentListener(listener);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }
    /**
     * 存储地址设置对话框 - 改进：每个地址添加浏览按钮
     */
    private void showStorageSettingsDialog() {
        JDialog dialog = new JDialog(this, "设置存储地址", true);
        dialog.setSize(600, 350);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());
        dialog.getContentPane().setBackground(backgroundColor);
        JPanel contentPane = (JPanel) dialog.getContentPane();
        contentPane.setBackground(backgroundColor);
        contentPane.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel titleLabel = new JLabel("设置所有文件的存储路径");
        titleLabel.setForeground(textColor);
        titleLabel.setFont(new Font("Dialog", Font.BOLD, 16));
        titleLabel.setBorder(new EmptyBorder(0, 0, 15, 0));

        // 路径设置面板（改进：使用BorderLayout确保按钮可见）
        JPanel pathPanel = new JPanel(new GridBagLayout());
        pathPanel.setBackground(backgroundColor);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.weightx = 0;

        // 主存储路径
        gbc.gridy = 0;
        JLabel mainLabel = new JLabel("主记录文件路径:");
        mainLabel.setForeground(textColor);
        pathPanel.add(mainLabel, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        JTextField mainField = new JTextField(storagePath);
        mainField.setBackground(buttonColor);
        mainField.setForeground(textColor);
        pathPanel.add(mainField, gbc);

        gbc.gridx = 2;
        gbc.weightx = 0;
        JButton mainBrowse = new JButton("浏览");
        styleButton(mainBrowse);
        mainBrowse.addActionListener(e -> choosePath(mainField));
        pathPanel.add(mainBrowse, gbc);

        // 时间统计路径
        gbc.gridx = 0;
        gbc.gridy = 1;
        JLabel timeLabel = new JLabel("时间统计文件路径:");
        timeLabel.setForeground(textColor);
        pathPanel.add(timeLabel, gbc);

        gbc.gridx = 1;
        JTextField timeField = new JTextField(statsTimePath);
        timeField.setBackground(buttonColor);
        timeField.setForeground(textColor);
        pathPanel.add(timeField, gbc);

        gbc.gridx = 2;
        JButton timeBrowse = new JButton("浏览");
        styleButton(timeBrowse);
        timeBrowse.addActionListener(e -> choosePath(timeField));
        pathPanel.add(timeBrowse, gbc);

        // 标签统计路径
        gbc.gridx = 0;
        gbc.gridy = 2;
        JLabel labelLabel = new JLabel("标签统计文件路径:");
        labelLabel.setForeground(textColor);
        pathPanel.add(labelLabel, gbc);

        gbc.gridx = 1;
        JTextField labelField = new JTextField(statsLabelPath);
        labelField.setBackground(buttonColor);
        labelField.setForeground(textColor);
        pathPanel.add(labelField, gbc);

        gbc.gridx = 2;
        JButton labelBrowse = new JButton("浏览");
        styleButton(labelBrowse);
        labelBrowse.addActionListener(e -> choosePath(labelField));
        pathPanel.add(labelBrowse, gbc);

        // 语录存储路径
        gbc.gridx = 0;
        gbc.gridy = 3;
        JLabel quoteLabel = new JLabel("语录存储文件路径:");
        quoteLabel.setForeground(textColor);
        pathPanel.add(quoteLabel, gbc);

        gbc.gridx = 1;
        JTextField quoteField = new JTextField(quotesStoragePath);
        quoteField.setBackground(buttonColor);
        quoteField.setForeground(textColor);
        pathPanel.add(quoteField, gbc);

        gbc.gridx = 2;
        JButton quoteBrowse = new JButton("浏览");
        styleButton(quoteBrowse);
        quoteBrowse.addActionListener(e -> choosePath(quoteField));
        pathPanel.add(quoteBrowse, gbc);

        // 待办事项路径
        gbc.gridx = 0;
        gbc.gridy = 4;
        JLabel todoLabel = new JLabel("待办事项文件路径:");
        todoLabel.setForeground(textColor);
        pathPanel.add(todoLabel, gbc);

        gbc.gridx = 1;
        JTextField todoField = new JTextField(todoStoragePath);
        todoField.setBackground(buttonColor);
        todoField.setForeground(textColor);
        pathPanel.add(todoField, gbc);

        gbc.gridx = 2;
        JButton todoBrowse = new JButton("浏览");
        styleButton(todoBrowse);
        todoBrowse.addActionListener(e -> choosePath(todoField));
        pathPanel.add(todoBrowse, gbc);

        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(backgroundColor);
        JButton confirmBtn = new JButton("确认");
        styleButton(confirmBtn);
        confirmBtn.addActionListener(e -> {
            storagePath = mainField.getText().trim();
            statsTimePath = timeField.getText().trim();
            statsLabelPath = labelField.getText().trim();
            quotesStoragePath = quoteField.getText().trim();
            todoStoragePath = todoField.getText().trim();
            saveConfig(); // 保存配置
            loadData();
            loadquotes();
            loadTodoItems();
            updateTextPane();
            dialog.dispose();
        });

        JButton cancelBtn = new JButton("取消");
        styleButton(cancelBtn);
        cancelBtn.addActionListener(e -> dialog.dispose());

        buttonPanel.add(confirmBtn);
        buttonPanel.add(cancelBtn);

        // 组装对话框
        dialog.add(titleLabel, BorderLayout.NORTH);
        dialog.add(new JScrollPane(pathPanel), BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    /**
     * 颜色设置对话框（增加默认按钮）
     */
    private void showColorSettingsDialog() {
        JDialog dialog = new JDialog(this, "设置颜色", true);
        dialog.setSize(500, 400);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());
        dialog.getContentPane().setBackground(backgroundColor);
        JPanel contentPane = (JPanel) dialog.getContentPane();
        contentPane.setBackground(backgroundColor);
        contentPane.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel titleLabel = new JLabel("设置程序颜色");
        titleLabel.setForeground(textColor);
        titleLabel.setFont(new Font("Dialog", Font.BOLD, 16));
        titleLabel.setBorder(new EmptyBorder(0, 0, 15, 0));
        dialog.add(titleLabel, BorderLayout.NORTH);

        // 颜色设置面板
        JPanel colorPanel = new JPanel(new GridLayout(5, 2, 10, 15));
        colorPanel.setBackground(backgroundColor);

        // 背景颜色
        JLabel bgLabel = new JLabel("背景颜色:");
        bgLabel.setForeground(textColor);
        JButton bgBtn = new JButton("选择");
        styleButton(bgBtn);
        bgBtn.setBackground(backgroundColor);
        bgBtn.setForeground(textColor);
        bgBtn.addActionListener(e -> {
            Color newColor = JColorChooser.showDialog(dialog, "选择背景颜色", backgroundColor);
            if (newColor != null) {
                backgroundColor = newColor;
                bgBtn.setBackground(backgroundColor);
            }
        });

        // 文本颜色（改进：增加文字颜色设置）
        JLabel textLabel = new JLabel("文字颜色:");
        textLabel.setForeground(textColor);
        JButton textBtn = new JButton("选择");
        styleButton(textBtn);
        textBtn.setBackground(textColor);
        textBtn.addActionListener(e -> {
            Color newColor = JColorChooser.showDialog(dialog, "选择文字颜色", textColor);
            if (newColor != null) {
                textColor = newColor;
                textBtn.setBackground(textColor);
            }
        });

        // 按钮背景颜色
        JLabel buttonBgLabel = new JLabel("按钮背景颜色:");
        buttonBgLabel.setForeground(textColor);
        JButton buttonBgBtn = new JButton("选择");
        styleButton(buttonBgBtn);
        buttonBgBtn.setBackground(buttonColor);
        buttonBgBtn.addActionListener(e -> {
            Color newColor = JColorChooser.showDialog(dialog, "选择按钮背景颜色", buttonColor);
            if (newColor != null) {
                buttonColor = newColor;
                buttonBgBtn.setBackground(buttonColor);
            }
        });

        // 按钮文字颜色
        JLabel buttonFgLabel = new JLabel("按钮文字颜色:");
        buttonFgLabel.setForeground(textColor);
        JButton buttonFgBtn = new JButton("选择");
        styleButton(buttonFgBtn);
        buttonFgBtn.setBackground(accentColor);
        buttonFgBtn.addActionListener(e -> {
            Color newColor = JColorChooser.showDialog(dialog, "选择按钮文字颜色", accentColor);
            if (newColor != null) {
                accentColor = newColor;
                buttonFgBtn.setBackground(accentColor);
            }
        });

        // 高亮颜色
        JLabel highlightLabel = new JLabel("高亮颜色:");
        highlightLabel.setForeground(textColor);
        JButton highlightBtn = new JButton("选择");
        styleButton(highlightBtn);
        highlightBtn.setBackground(highlightColor);
        highlightBtn.addActionListener(e -> {
            Color newColor = JColorChooser.showDialog(dialog, "选择高亮颜色", highlightColor);
            if (newColor != null) {
                highlightColor = newColor;
                highlightBtn.setBackground(highlightColor);
            }
        });

        colorPanel.add(bgLabel);
        colorPanel.add(bgBtn);
        colorPanel.add(textLabel);
        colorPanel.add(textBtn);
        colorPanel.add(buttonBgLabel);
        colorPanel.add(buttonBgBtn);
        colorPanel.add(buttonFgLabel);
        colorPanel.add(buttonFgBtn);
        colorPanel.add(highlightLabel);
        colorPanel.add(highlightBtn);

        // 按钮面板（增加默认按钮）
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(backgroundColor);

        JButton defaultBtn = new JButton("默认");
        styleButton(defaultBtn);
        defaultBtn.addActionListener(e -> {
            // 恢复默认颜色
            backgroundColor = DEFAULT_BACKGROUND_COLOR;
            textColor = DEFAULT_text_COLOR;
            accentColor = DEFAULT_BUTTON_TEXT_COLOR;
            highlightColor = DEFAULT_HIGHLIGHT_COLOR;
            buttonColor = DEFAULT_BUTTON_BG_COLOR;

            // 更新按钮显示
            bgBtn.setBackground(backgroundColor);
            textBtn.setBackground(textColor);
            buttonBgBtn.setBackground(buttonColor);
            buttonFgBtn.setBackground(accentColor);
            highlightBtn.setBackground(highlightColor);
        });

        JButton confirmBtn = new JButton("确认");
        styleButton(confirmBtn);
        confirmBtn.addActionListener(e -> {
            updateAllComponentColors();
            saveConfig(); // 保存颜色配置
            dialog.dispose();
        });

        JButton cancelBtn = new JButton("取消");
        styleButton(cancelBtn);
        cancelBtn.addActionListener(e -> dialog.dispose());

        buttonPanel.add(defaultBtn);
        buttonPanel.add(confirmBtn);
        buttonPanel.add(cancelBtn);

        dialog.add(colorPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    /**
     * 更新所有组件颜色（包含文档文字颜色）
     */
    private void updateAllComponentColors() {
        getContentPane().setBackground(backgroundColor);
        textPane.setForeground(textColor); // 更新文档文字颜色
        updateComponentColors(getContentPane());
        revalidate();
        repaint();
    }

    private void updateComponentColors(Component component) {
        if (component instanceof JPanel) {
            component.setBackground(backgroundColor);
        } else if (component instanceof JLabel) {
            component.setForeground(textColor);
        } else if (component instanceof JButton button) {
            button.setBackground(buttonColor);
            button.setForeground(accentColor);
            button.setBorder(BorderFactory.createLineBorder(accentColor, 1));
        } else if (component instanceof JTextField || component instanceof JTextArea) {
            JTextComponent textComponent = (JTextComponent) component;
            textComponent.setBackground(buttonColor);
            textComponent.setForeground(textColor);
        } else if (component instanceof JScrollPane) {
            component.setBackground(backgroundColor);
        }

        if (component instanceof Container) {
            for (Component child : ((Container) component).getComponents()) {
                updateComponentColors(child);
            }
        }
    }

    /**
     * 语录设置对话框
     */
    private void showQuoteSettingsDialog() {
        JDialog dialog = new JDialog(this, "设置语录", true);
        dialog.setSize(600, 400);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());
        dialog.getContentPane().setBackground(backgroundColor);
        JPanel contentPane = (JPanel) dialog.getContentPane();
        contentPane.setBackground(backgroundColor);
        contentPane.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel titleLabel = new JLabel("设置滚动语录（每行一条）");
        titleLabel.setForeground(textColor);
        titleLabel.setFont(new Font("Dialog", Font.BOLD, 16));
        titleLabel.setBorder(new EmptyBorder(0, 0, 15, 0));
        dialog.add(titleLabel, BorderLayout.NORTH);

        JTextArea quoteArea = new JTextArea();
        quoteArea.setBackground(buttonColor);
        quoteArea.setForeground(textColor);
        quoteArea.setLineWrap(true);
        quoteArea.setWrapStyleWord(true);

        // 加载现有语录
        StringBuilder quotesSb = new StringBuilder();
        for (String quote : quotesList) {
            quotesSb.append(quote).append("\n");
        }
        quoteArea.setText(quotesSb.toString().trim());

        JScrollPane scrollPane = new JScrollPane(quoteArea);
        dialog.add(scrollPane, BorderLayout.CENTER);

        // 底部路径设置
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBackground(backgroundColor);
        bottomPanel.setBorder(new EmptyBorder(10, 0, 0, 0));

        JLabel pathLabel = new JLabel("存储路径:");
        pathLabel.setForeground(textColor);

        JTextField pathField = new JTextField(quotesStoragePath);
        pathField.setBackground(buttonColor);
        pathField.setForeground(textColor);

        JButton browseButton = new JButton("浏览...");
        styleButton(browseButton);
        browseButton.addActionListener(e -> choosePath(pathField));

        JPanel pathPanel = new JPanel(new BorderLayout(5, 5));
        pathPanel.setBackground(backgroundColor);
        pathPanel.add(pathLabel, BorderLayout.WEST);
        pathPanel.add(pathField, BorderLayout.CENTER);
        pathPanel.add(browseButton, BorderLayout.EAST);

        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(backgroundColor);

        JButton confirmButton = new JButton("确认");
        styleButton(confirmButton);
        confirmButton.addActionListener(e -> {
            String[] quotes = quoteArea.getText().split("\n");
            quotesList.clear();
            for (String quote : quotes) {
                if (!quote.trim().isEmpty()) {
                    quotesList.add(quote.trim());
                }
            }
            quotesStoragePath = pathField.getText().trim();
            savequotes();
            showRandomQuote();
            dialog.dispose();
        });

        JButton cancelButton = new JButton("取消");
        styleButton(cancelButton);
        cancelButton.addActionListener(e -> dialog.dispose());

        buttonPanel.add(confirmButton);
        buttonPanel.add(cancelButton);

        bottomPanel.add(pathPanel, BorderLayout.NORTH);
        bottomPanel.add(buttonPanel, BorderLayout.SOUTH);

        dialog.add(bottomPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    /**
     * 新建/切换文本对话框
     */
    private void showSwitchtextDialog() {
        JDialog dialog = new JDialog(this, "新建/切换文本", true);
        dialog.setSize(500, 200);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());
        dialog.getContentPane().setBackground(backgroundColor);
        JPanel contentPane = (JPanel) dialog.getContentPane();
        contentPane.setBackground(backgroundColor);
        contentPane.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel titleLabel = new JLabel("选择操作");
        titleLabel.setForeground(textColor);
        titleLabel.setFont(new Font("Dialog", Font.BOLD, 16));
        titleLabel.setBorder(new EmptyBorder(0, 0, 15, 0));
        dialog.add(titleLabel, BorderLayout.NORTH);

        JPanel contentPanel = new JPanel(new GridLayout(2, 1, 10, 10));
        contentPanel.setBackground(backgroundColor);

        JLabel currentPathLabel = new JLabel("当前文件: " + storagePath);
        currentPathLabel.setForeground(textColor);
        currentPathLabel.setBorder(new EmptyBorder(0, 0, 10, 0));

        JPanel buttonPanel = new JPanel(new GridLayout(1, 2, 10, 10));
        buttonPanel.setBackground(backgroundColor);

        JButton newButton = new JButton("新建文本");
        styleButton(newButton);
        newButton.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setCurrentDirectory(new File(System.getProperty("user.home")));
            fileChooser.setDialogTitle("新建记录文件");
            fileChooser.setFileSelectionMode(JFileChooser.FILES_ONLY);

            if (fileChooser.showSaveDialog(dialog) == JFileChooser.APPROVE_OPTION) {
                String newPath = fileChooser.getSelectedFile().getAbsolutePath();
                if (!newPath.endsWith(".txt")) {
                    newPath += ".txt";
                }
                saveData();
                storagePath = newPath;
                saveConfig(); // 保存新路径
                loadData();
                updateTextPane();
                dialog.dispose();
            }
        });

        JButton switchButton = new JButton("切换文本");
        styleButton(switchButton);
        switchButton.addActionListener(e -> {
            String path = chooseFilePath();
            if (path != null) {
                saveData();
                storagePath = path;
                saveConfig(); // 保存切换后的路径
                loadData();
                updateTextPane();
                dialog.dispose();
            }
        });

        buttonPanel.add(newButton);
        buttonPanel.add(switchButton);

        contentPanel.add(currentPathLabel);
        contentPanel.add(buttonPanel);

        dialog.add(contentPanel, BorderLayout.CENTER);
        dialog.setVisible(true);
    }

    /**
     * 通用文件选择
     */
    private String chooseFilePath() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setCurrentDirectory(new File(System.getProperty("user.home")));
        fileChooser.setDialogTitle("选择记录文件");
        fileChooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
        fileChooser.setAcceptAllFileFilterUsed(false);

        if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            return fileChooser.getSelectedFile().getAbsolutePath();
        }
        return null;
    }

    /**
     * 路径选择辅助方法
     */
    private void choosePath(JTextField field) {
        JFileChooser chooser = new JFileChooser();
        chooser.setCurrentDirectory(new File(System.getProperty("user.home")));
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            field.setText(chooser.getSelectedFile().getAbsolutePath());
        }
    }

    private void searchtext() {
        clearHighlights();
        String searchtext = searchField.getText().trim();
        if (searchtext.isEmpty()) return;

        String text = textPane.getText();
        String patterntext = searchtext.replace("*", ".*?").replace("?", ".");
        Pattern pattern = Pattern.compile(patterntext, Pattern.CASE_INSENSITIVE);
        Matcher matcher = pattern.matcher(text);

        StyledDocument doc = textPane.getStyledDocument();
        SimpleAttributeSet highlightAttr = new SimpleAttributeSet();
        StyleConstants.setBackground(highlightAttr, highlightColor);
        StyleConstants.setForeground(highlightAttr, optiontextColor);

        while (matcher.find()) {
            int start = matcher.start();
            int end = matcher.end();
            try {
                if (end > doc.getLength()) end = doc.getLength();
                if (start < end) {
                    doc.setCharacterAttributes(start, end - start, highlightAttr, false);
                    currentHighlights.add(new Highlight(start, end));
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        if (!currentHighlights.isEmpty()) {
            currentHighlightIndex = 0;
            scrollToHighlight(currentHighlightIndex);
            JOptionPane.showMessageDialog(this,
                    "找到 " + currentHighlights.size() + " 个匹配项",
                    "搜索结果",
                    JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this,
                    "未找到匹配项",
                    "搜索结果",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void goToPrevHighlight() {
        if (currentHighlights.isEmpty()) return;
        currentHighlightIndex = (currentHighlightIndex - 1 + currentHighlights.size()) % currentHighlights.size();
        scrollToHighlight(currentHighlightIndex);
    }

    private void goToNextHighlight() {
        if (currentHighlights.isEmpty()) return;
        currentHighlightIndex = (currentHighlightIndex + 1) % currentHighlights.size();
        scrollToHighlight(currentHighlightIndex);
    }

    private void scrollToHighlight(int index) {
        Highlight h = currentHighlights.get(index);
        Rectangle viewRect;
        try {
            viewRect = textPane.modelToView(h.start);
        } catch (BadLocationException e) {
            throw new RuntimeException(e);
        }
        if (viewRect != null) {
            viewRect.y -= 50;
            textPane.scrollRectToVisible(viewRect);
            highlightCurrentMatch(index);
        }
    }

    private void highlightCurrentMatch(int index) {
        StyledDocument doc = textPane.getStyledDocument();
        SimpleAttributeSet normalHighlight = new SimpleAttributeSet();
        StyleConstants.setBackground(normalHighlight, highlightColor);
        StyleConstants.setForeground(normalHighlight, optiontextColor);

        SimpleAttributeSet currentHighlight = new SimpleAttributeSet();
        StyleConstants.setBackground(currentHighlight, Color.ORANGE);
        StyleConstants.setForeground(currentHighlight, optiontextColor);

        for (int i = 0; i < currentHighlights.size(); i++) {
            Highlight h = currentHighlights.get(i);
            try {
                doc.setCharacterAttributes(h.start, h.end - h.start,
                        i == index ? currentHighlight : normalHighlight, false);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private void clearHighlights() {
        StyledDocument doc = textPane.getStyledDocument();
        SimpleAttributeSet normalAttr = new SimpleAttributeSet();
        StyleConstants.setBackground(normalAttr, backgroundColor);
        StyleConstants.setForeground(normalAttr, textColor);

        for (Highlight h : currentHighlights) {
            try {
                doc.setCharacterAttributes(h.start, h.end - h.start, normalAttr, false);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        currentHighlights.clear();
        currentHighlightIndex = -1;
        searchField.setText("");
    }

    /**
     * 时间块对话框
     */
    private void showAddTimeDialog(String dateStr, String key, TimeEntry entryToEdit) {
        JDialog dialog = new JDialog(this, entryToEdit == null ? "添加时间块" : "编辑时间块", true);
        dialog.setSize(500, 400);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());
        dialog.getContentPane().setBackground(backgroundColor);

        JPanel datePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        datePanel.setBackground(backgroundColor);
        datePanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JLabel dateLabel = new JLabel("日期: ");
        dateLabel.setForeground(textColor);
        JButton dateButton = new JButton(dateStr != null ? dateStr : DATE_FORMAT.format(new Date()));
        styleButton(dateButton);
        dateButton.addActionListener(e -> {
            String selectedDate = showDatePicker(dateButton.getText());
            if (selectedDate != null) {
                dateButton.setText(selectedDate);
            }
        });

        datePanel.add(dateLabel);
        datePanel.add(dateButton);
        dialog.add(datePanel, BorderLayout.NORTH);

        JPanel contentPanel = new JPanel(new GridBagLayout());
        contentPanel.setBackground(backgroundColor);
        contentPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0;
        gbc.gridy = 0;
        JLabel keyLabel = new JLabel("时间段: ");
        keyLabel.setForeground(textColor);
        contentPanel.add(keyLabel, gbc);

        gbc.gridx = 1;
        gbc.gridy = 0;
        JComboBox<String> keyCombo = getStringJComboBox(key);
        contentPanel.add(keyCombo, gbc);

        gbc.gridx = 2;
        gbc.gridy = 0;
        JLabel classLabel = new JLabel("课时: ");
        classLabel.setForeground(textColor);
        contentPanel.add(classLabel, gbc);

        gbc.gridx = 3;
        gbc.gridy = 0;
        Integer[] classOptions = new Integer[16];
        for (int i = 0; i < 16; i++) {
            classOptions[i] = i + 1;
        }
        JComboBox<Integer> classCombo = new JComboBox<>(classOptions);
        classCombo.setBackground(buttonColor);
        classCombo.setForeground(optiontextColor);

        // 设置默认课时递增
        if (entryToEdit != null) {
            classCombo.setSelectedItem(entryToEdit.classHour());
        } else {
            // 获取当前日期
            String currentDate = dateButton.getText();
            int defaultClassHour = 1; // 默认课时为1

            // 查找当天是否有时间块记录
            if (timeData.containsKey(currentDate)) {
                // 遍历所有时间段，找出最大的课时号
                int maxClassHour = 0;
                Map<String, List<TimeEntry>> timeEntriesMap = timeData.get(currentDate);
                for (List<TimeEntry> timeEntries : timeEntriesMap.values()) {
                    for (TimeEntry entry : timeEntries) {
                        if (entry.classHour() > maxClassHour) {
                            maxClassHour = entry.classHour();
                        }
                    }
                }
                // 设置默认课时为最大课时+1
                defaultClassHour = maxClassHour + 1;
                // 确保不超过最大课时选项
                if (defaultClassHour > 16) {
                    defaultClassHour = 1; // 如果超过16，重置为1
                }
            }
            classCombo.setSelectedItem(defaultClassHour);
        }
        contentPanel.add(classCombo, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        JLabel timeLabel = new JLabel("时间(分钟): ");
        timeLabel.setForeground(textColor);
        contentPanel.add(timeLabel, gbc);

        gbc.gridx = 1;
        gbc.gridy = 1;
        JTextField timeField = new JTextField(10);
        timeField.setBackground(buttonColor);
        timeField.setForeground(textColor);
        if (entryToEdit != null) {
            timeField.setText(String.valueOf(entryToEdit.minutes()));
        } else {
            timeField.setText("60");
        }
        contentPanel.add(timeField, gbc);

        gbc.gridx = 2;
        gbc.gridy = 1;
        JLabel labelLabel = new JLabel("标签: ");
        labelLabel.setForeground(textColor);
        contentPanel.add(labelLabel, gbc);

        gbc.gridx = 3;
        gbc.gridy = 1;
        JComboBox<String> labelCombo = new JComboBox<>(existingLabels.toArray(new String[0]));
        labelCombo.setBackground(buttonColor);
        labelCombo.setForeground(optiontextColor);
        labelCombo.setEditable(true);
        if (entryToEdit != null && entryToEdit.label() != null) {
            labelCombo.setSelectedItem(entryToEdit.label());
        }
        contentPanel.add(labelCombo, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 1;
        JLabel contentLabel = new JLabel("内容: ");
        contentLabel.setForeground(textColor);
        contentPanel.add(contentLabel, gbc);

        gbc.gridx = 1;
        gbc.gridy = 2;
        gbc.gridwidth = 3;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;
        JTextArea contentArea = new JTextArea(5, 30);
        contentArea.setBackground(buttonColor);
        contentArea.setForeground(textColor);
        contentArea.setLineWrap(true);
        JScrollPane contentScroll = new JScrollPane(contentArea);
        if (entryToEdit != null) {
            contentArea.setText(entryToEdit.content());
        }
        contentPanel.add(contentScroll, gbc);

        dialog.add(contentPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(backgroundColor);
        buttonPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JButton confirmButton = new JButton("确认");
        styleButton(confirmButton);
        confirmButton.addActionListener(e -> {
            String date = dateButton.getText();
            String selectedKey = (String) keyCombo.getSelectedItem();
            int classHour = (Integer) classCombo.getSelectedItem();
            String timeStr = timeField.getText();
            String label = (String) labelCombo.getSelectedItem();
            String content = contentArea.getText().trim();

            if (selectedKey == null || selectedKey.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "请选择时间段");
                return;
            }

            double minutes;
            try {
                minutes = Double.parseDouble(timeStr);
                if (minutes <= 0) {
                    throw new NumberFormatException();
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "请输入有效的时间");
                return;
            }

            if (content.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "请输入内容");
                return;
            }

            if (label != null && !label.trim().isEmpty()) {
                label = label.trim();
                existingLabels.add(label);
            } else {
                label = null;
            }

            if (entryToEdit != null) {
                removeTimeEntry(date, selectedKey, entryToEdit);
            }

            TimeEntry newEntry = new TimeEntry(classHour, minutes, label, content);
            addTimeEntry(date, selectedKey, newEntry);

            dialog.dispose();
            saveData();
            updateTextPane();
        });

        buttonPanel.add(confirmButton);
        dialog.add(buttonPanel, BorderLayout.SOUTH);

        dialog.setVisible(true);
    }

    private JComboBox<String> getStringJComboBox(String key) {
        String[] timeOptions = {"早上", "中午", "晚上"};
        JComboBox<String> keyCombo = new JComboBox<>(timeOptions);
        keyCombo.setBackground(buttonColor);
        keyCombo.setForeground(optiontextColor);

        // 根据实际时间判断早中晚，并设置默认值
        if (key != null) {
            keyCombo.setSelectedItem(key);
        } else {
            Calendar calendar = Calendar.getInstance();
            int hour = calendar.get(Calendar.HOUR_OF_DAY);
            if (hour >= 5 && hour < 12) {
                keyCombo.setSelectedItem("早上");
            } else if (hour >= 12 && hour < 18) {
                keyCombo.setSelectedItem("中午");
            } else {
                keyCombo.setSelectedItem("晚上");
            }
        }
        return keyCombo;
    }

    /**
     * 内容块对话框
     */
    private void showAddContentDialog(String dateStr, String key, String contentToEdit) {
        JDialog dialog = new JDialog(this, contentToEdit == null ? "添加内容块" : "编辑内容块", true);
        dialog.setSize(500, 300);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());
        dialog.getContentPane().setBackground(backgroundColor);

        JPanel datePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        datePanel.setBackground(backgroundColor);
        datePanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JLabel dateLabel = new JLabel("日期: ");
        dateLabel.setForeground(textColor);
        JButton dateButton = new JButton(dateStr != null ? dateStr : DATE_FORMAT.format(new Date()));
        styleButton(dateButton);
        dateButton.addActionListener(e -> {
            String selectedDate = showDatePicker(dateButton.getText());
            if (selectedDate != null) {
                dateButton.setText(selectedDate);
            }
        });

        datePanel.add(dateLabel);
        datePanel.add(dateButton);
        dialog.add(datePanel, BorderLayout.NORTH);

        JPanel contentPanel = new JPanel(new GridBagLayout());
        contentPanel.setBackground(backgroundColor);
        contentPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0;
        gbc.gridy = 0;
        JLabel keyLabel = new JLabel("Key: ");
        keyLabel.setForeground(textColor);
        contentPanel.add(keyLabel, gbc);

        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 0.5;
        JComboBox<String> keyCombo = new JComboBox<>(existingKeys.toArray(new String[0]));
        keyCombo.setBackground(buttonColor);
        keyCombo.setForeground(optiontextColor);
        keyCombo.setEditable(true);
        if (key != null) {
            keyCombo.setSelectedItem(key);
        }
        contentPanel.add(keyCombo, gbc);

        gbc.gridx = 2;
        gbc.gridy = 0;
        gbc.weightx = 0.5;
        JTextField customKeyField = new JTextField(10);
        customKeyField.setBackground(buttonColor);
        customKeyField.setForeground(textColor);
        contentPanel.add(customKeyField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        gbc.weightx = 0;
        JLabel contentLabel = new JLabel("内容: ");
        contentLabel.setForeground(textColor);
        contentPanel.add(contentLabel, gbc);

        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;
        JTextArea contentArea = new JTextArea(5, 30);
        contentArea.setBackground(buttonColor);
        contentArea.setForeground(textColor);
        contentArea.setLineWrap(true);
        JScrollPane contentScroll = new JScrollPane(contentArea);
        if (contentToEdit != null) {
            contentArea.setText(contentToEdit);
        }
        contentPanel.add(contentScroll, gbc);

        dialog.add(contentPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(backgroundColor);
        buttonPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JButton confirmButton = new JButton("确认");
        styleButton(confirmButton);
        confirmButton.addActionListener(e -> {
            String date = dateButton.getText();
            String selectedKey = (String) keyCombo.getSelectedItem();
            String customKey = customKeyField.getText().trim();

            String keyToUse = customKey.isEmpty() ?
                    (selectedKey != null ? selectedKey.trim() : null) :
                    customKey;

            if (keyToUse == null || keyToUse.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "请选择或输入Key");
                return;
            }

            String content = contentArea.getText().trim();
            if (content.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "请输入内容");
                return;
            }

            existingKeys.add(keyToUse);

            if (contentToEdit != null && key != null) {
                if (contentData.containsKey(date)) {
                    contentData.get(date).remove(key);
                    if (contentData.get(date).isEmpty()) {
                        contentData.remove(date);
                    }
                }
            }

            contentData.computeIfAbsent(date, k -> new HashMap<>()).put(keyToUse, content);

            dialog.dispose();
            saveData();
            updateTextPane();
        });

        buttonPanel.add(confirmButton);
        dialog.add(buttonPanel, BorderLayout.SOUTH);

        dialog.setVisible(true);
    }
    /**
     * 新增：从点击的时间块行中提取TimeEntry（用于编辑模式）
     */
    private TimeEntry getTimeEntryFromLine(String date, String timeLabel, String line) {
        if (!timeData.containsKey(date) || !timeData.get(date).containsKey(timeLabel)) {
            return null;
        }
        // 解析行中的课时、时间、标签、内容（匹配原数据格式）
        String contentPart = line.split(":", 2)[1].trim();
        Pattern classPattern = Pattern.compile("(\\d+)\\[(.*?)]");
        Matcher classMatcher = classPattern.matcher(contentPart);
        if (classMatcher.find()) {
            try {
                int classHour = Integer.parseInt(classMatcher.group(1));
                String entriesStr = classMatcher.group(2);
                Pattern entryPattern = Pattern.compile("(\\d+(\\.\\d+)?)\\((.*?)\\)");
                Matcher entryMatcher = entryPattern.matcher(entriesStr);
                if (entryMatcher.find()) {
                    double minutes = Double.parseDouble(entryMatcher.group(1));
                    String entryContent = entryMatcher.group(3);
                    String label = null;
                    String taskContent = entryContent;
                    int labelColonIndex = entryContent.indexOf(":");
                    if (labelColonIndex > 0) {
                        label = entryContent.substring(0, labelColonIndex).trim();
                        taskContent = entryContent.substring(labelColonIndex + 1).trim();
                    }
                    // 查找匹配的TimeEntry（返回第一个匹配项）
                    for (TimeEntry entry : timeData.get(date).get(timeLabel)) {
                        if (entry.classHour() == classHour && entry.minutes() == minutes &&
                                entry.label().equals(label) && entry.content().equals(taskContent)) {
                            return entry;
                        }
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return null;
    }

    /**
     * 日期选择器（使用文本框输入）
     */
    private String showDatePicker(String initialDate) {
        try {
            // 解析初始日期
            Date initDate = DATE_FORMAT.parse(initialDate);
            JTextField dateField = new JTextField(DATE_FORMAT.format(initDate));
            dateField.setBackground(buttonColor);
            dateField.setForeground(textColor);
            dateField.setPreferredSize(new Dimension(100, 25));
            dateField.setToolTipText("请输入日期格式：MM.dd");

            // 弹窗布局
            JPanel panel = new JPanel(new BorderLayout(10, 10));
            panel.setBackground(backgroundColor);
            JLabel label = new JLabel("选择日期（MM.dd）：");
            label.setForeground(textColor);
            panel.add(label, BorderLayout.NORTH);
            panel.add(dateField, BorderLayout.CENTER);

            // 显示确认弹窗
            int result = JOptionPane.showConfirmDialog(
                    this,
                    panel,
                    "日期选择",
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE
            );

            if (result == JOptionPane.OK_OPTION) {
                String inputDate = dateField.getText().trim();
                try {
                    Date selectedDate = DATE_FORMAT.parse(inputDate);
                    return DATE_FORMAT.format(selectedDate);
                } catch (ParseException e) {
                    JOptionPane.showMessageDialog(this, "日期格式格式不正确: " + inputDate + "\n请使用格式：MM.dd");
                    return showDatePicker(initialDate); // 重新显示日期选择器
                }
            }
        } catch (ParseException e) {
            JOptionPane.showMessageDialog(this, "无效的初始日期，使用当前日期");
            return DATE_FORMAT.format(new Date());
        }
        return null;
    }
    /**
     * 统计面板（适配力扣风格热力图）
     */
    private void showStatsPanel(boolean showYearHeatmap) {
        JDialog dialog = new JDialog(this, showYearHeatmap ? "年度热力图" : "统计分析", true);
        dialog.setSize(800, 600);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());
        dialog.getContentPane().setBackground(backgroundColor);

        // 顶部面板（添加年份选择器）
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        topPanel.setBackground(Color.WHITE);

        // 年份选择器
        JComboBox<Integer> yearComboBox = null;
        if (showYearHeatmap) {
            // 创建年份下拉框（显示2025年到2030年）
            yearComboBox = new JComboBox<>();
            for (int i = 2025; i <= 2030; i++) {
                yearComboBox.addItem(i);
            }
            // 默认选中当前年份（如果在范围内）
            Calendar cal = Calendar.getInstance();
            int currentYear = cal.get(Calendar.YEAR);
            if (currentYear >= 2025 && currentYear <= 2030) {
                yearComboBox.setSelectedItem(currentYear);
            } else {
                yearComboBox.setSelectedItem(2025); // 默认选中2025年
            }
            yearComboBox.setFont(new Font("SimHei", Font.PLAIN, 16));

            // 年份标签
            JLabel yearLabel = new JLabel("选择年份:");
            yearLabel.setFont(new Font("SimHei", Font.BOLD, 16));
            yearLabel.setForeground(new Color(50, 50, 50));

            topPanel.add(yearLabel);
            topPanel.add(yearComboBox);
        }

        // 标题
        JLabel titleLabel = new JLabel(showYearHeatmap ? "学习热力图" : "统计分析");
        titleLabel.setFont(new Font("SimHei", Font.BOLD, 18));
        titleLabel.setForeground(new Color(50, 50, 50));
        topPanel.add(titleLabel);

        dialog.add(topPanel, BorderLayout.NORTH);

        // 主内容区域
        JPanel containerPanel = new JPanel(new BorderLayout());
        containerPanel.setBackground(Color.WHITE);

        if (!showYearHeatmap) {
            // 原有非热力图逻辑不变...
            JPanel statsContainer = new JPanel(new BorderLayout());
            statsContainer.setBackground(backgroundColor);

            JPanel leftStatsPanel = new JPanel(new BorderLayout());
            leftStatsPanel.setBackground(backgroundColor);

            // 第一次迭代：增加日均时间显示
            String totalTimeText = calculateTotalTime();
            String avgTimeText = calculateAverageTime();
            JPanel timeInfoPanel = getJPanel(totalTimeText, avgTimeText);

            leftStatsPanel.add(timeInfoPanel, BorderLayout.NORTH);

            PieChartPanel pieChart = new PieChartPanel();
            leftStatsPanel.add(pieChart, BorderLayout.CENTER);

            statsContainer.add(leftStatsPanel, BorderLayout.WEST);

            JPanel legendPanel = new JPanel();
            legendPanel.setBackground(backgroundColor);
            legendPanel.setLayout(new BoxLayout(legendPanel, BoxLayout.Y_AXIS));
            legendPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
            statsContainer.add(legendPanel, BorderLayout.CENTER);

            String[] statsOptions = {"按标签统计", "按时间段统计"};
            JComboBox<String> statsCombo = new JComboBox<>(statsOptions);
            statsCombo.setBackground(buttonColor);
            statsCombo.setForeground(optiontextColor);
            statsCombo.addActionListener(e -> {
                String selection = (String) statsCombo.getSelectedItem();
                if ("按标签统计".equals(selection)) {
                    pieChart.setData(getLabelStatsData());
                    updateLegend(legendPanel, pieChart.getData());
                    pieChart.repaint();
                } else if ("按时间段统计".equals(selection)) {
                    pieChart.setData(getTimeOfDayStatsData());
                    updateLegend(legendPanel, pieChart.getData());
                    pieChart.repaint();
                }
            });
            topPanel.add(statsCombo);

            pieChart.setData(getLabelStatsData());
            updateLegend(legendPanel, pieChart.getData());
            containerPanel.add(statsContainer, BorderLayout.CENTER);
        } else {
            // 年度热力图占满主区域
            int selectedYear = (Integer) yearComboBox.getSelectedItem();
            
            // 确保热力图数据已加载
            if (yearlyDailyTotalTime.isEmpty()) {
                loadHeatmapData();
            }
            
            YearCalendarHeatmapPanel heatmapPanel = new YearCalendarHeatmapPanel(selectedYear);

            // 添加年份选择事件监听
            final JComboBox<Integer> finalYearComboBox = yearComboBox;
            yearComboBox.addActionListener(e -> {
                int newYear = (Integer) finalYearComboBox.getSelectedItem();
                // 确保热力图数据已加载
                if (!yearlyDailyTotalTime.containsKey(newYear)) {
                    loadHeatmapData();
                }
                containerPanel.removeAll();
                YearCalendarHeatmapPanel newHeatmapPanel = new YearCalendarHeatmapPanel(newYear);
                containerPanel.add(newHeatmapPanel, BorderLayout.CENTER);
                containerPanel.revalidate();
                containerPanel.repaint();
            });

            containerPanel.add(heatmapPanel, BorderLayout.CENTER);
        }

        dialog.add(containerPanel, BorderLayout.CENTER);
        dialog.setVisible(true);
    }

    private JPanel getJPanel(String totalTimeText, String avgTimeText) {
        JLabel totalTimeLabel = new JLabel("总时间: " + totalTimeText);
        JLabel avgTimeLabel = new JLabel("日均时间: " + avgTimeText);
        totalTimeLabel.setForeground(textColor);
        avgTimeLabel.setForeground(textColor);
        totalTimeLabel.setHorizontalAlignment(SwingConstants.CENTER);
        avgTimeLabel.setHorizontalAlignment(SwingConstants.CENTER);

        JPanel timeInfoPanel = new JPanel(new GridLayout(2, 1));
        timeInfoPanel.setBackground(backgroundColor);
        timeInfoPanel.add(totalTimeLabel);
        timeInfoPanel.add(avgTimeLabel);
        return timeInfoPanel;
    }

    /**
     * 更新统计图例
     */
    private void updateLegend(JPanel legendPanel, Map<String, Double> data) {
        legendPanel.removeAll();

        if (data.isEmpty()) {
            JLabel emptyLabel = new JLabel("没有数据");
            emptyLabel.setForeground(textColor);
            legendPanel.add(emptyLabel);
            return;
        }

        double total = data.values().stream().mapToDouble(Double::doubleValue).sum();

        for (Map.Entry<String, Double> entry : data.entrySet()) {
            JPanel itemPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            itemPanel.setBackground(backgroundColor);

            JLabel colorLabel = new JLabel("    ");
            colorLabel.setOpaque(true);
            colorLabel.setBackground(PieChartPanel.getColorForIndex(legendPanel.getComponentCount()));

            String name = entry.getKey();
            double value = entry.getValue();
            double hours = value / 60;
            double percentage = (value / total) * 100;

            JLabel textLabel = new JLabel(
                    String.format("%s: %.1fh (%.1f%%)", name, hours, percentage)
            );
            textLabel.setForeground(textColor);

            itemPanel.add(colorLabel);
            itemPanel.add(textLabel);
            legendPanel.add(itemPanel);
        }

        legendPanel.revalidate();
        legendPanel.repaint();
    }

    /**
     * 计算总时间
     */
    private String calculateTotalTime() {
        double totalMinutes = 0;
        for (double minutes : dailyTotalTime.values()) {
            totalMinutes += minutes;
        }

        int hours = (int) (totalMinutes / 60);
        int minutes = (int) (totalMinutes % 60);
        return String.format("%dh%dm", hours, minutes);
    }

    /**
     * 第一次迭代：新增计算日均时间
     */
    private String calculateAverageTime() {
        if (dailyTotalTime.isEmpty()) {
            return "0h0m";
        }

        double totalMinutes = 0;
        for (double minutes : dailyTotalTime.values()) {
            totalMinutes += minutes;
        }

        int days = dailyTotalTime.size();
        double avgMinutes = totalMinutes / days;

        int hours = (int) (avgMinutes / 60);
        int minutes = (int) (avgMinutes % 60);
        return String.format("%dh%dm", hours, minutes);
    }

    /**
     * 数据统计相关
     */
    private Map<String, Double> getLabelStatsData() {
        Map<String, Double> result = new HashMap<>();
        for (Map.Entry<String, Map<String, Double>> labelEntry : labelStats.entrySet()) {
            String label = labelEntry.getKey();
            double total = 0;
            for (double minutes : labelEntry.getValue().values()) {
                total += minutes;
            }
            if (total > 0) {
                result.put(label, total);
            }
        }
        return result;
    }

    private Map<String, Double> getTimeOfDayStatsData() {
        Map<String, Double> result = new HashMap<>();
        for (Map.Entry<String, Map<String, Double>> dateEntry : timeOfDayStats.entrySet()) {
            for (Map.Entry<String, Double> timeEntry : dateEntry.getValue().entrySet()) {
                String timeOfDay = timeEntry.getKey();
                result.put(timeOfDay, result.getOrDefault(timeOfDay, 0.0) + timeEntry.getValue());
            }
        }
        return result;
    }

    private void addTimeEntry(String date, String timeOfDay, TimeEntry entry) {
        timeData.computeIfAbsent(date, k -> new HashMap<>())
                .computeIfAbsent(timeOfDay, k -> new ArrayList<>())
                .add(entry);

        timeOfDayStats.computeIfAbsent(date, k -> new HashMap<>())
                .put(timeOfDay, timeOfDayStats.get(date).getOrDefault(timeOfDay, 0.0) + entry.minutes());

        if (entry.label() != null) {
            labelStats.computeIfAbsent(entry.label(), k -> new HashMap<>())
                    .put(date, labelStats.get(entry.label()).getOrDefault(date, 0.0) + entry.minutes());
        }

        double dayTotal = 0;
        if (timeOfDayStats.containsKey(date)) {
            for (double time : timeOfDayStats.get(date).values()) {
                dayTotal += time;
            }
        }
        
        // 获取当前年份
        int currentYear = Calendar.getInstance().get(Calendar.YEAR);
        
        dailyTotalTime.put(date, dayTotal);
        yearlyDailyTotalTime.computeIfAbsent(currentYear, k -> new HashMap<>()).put(date, dayTotal);
        
        // 保存更新后的数据
        saveHeatmapData();
    }

    private void removeTimeEntry(String date, String timeOfDay, TimeEntry entry) {
        if (timeData.containsKey(date) && timeData.get(date).containsKey(timeOfDay)) {
            timeData.get(date).get(timeOfDay).remove(entry);

            if (timeData.get(date).get(timeOfDay).isEmpty()) {
                timeData.get(date).remove(timeOfDay);

                if (timeData.get(date).isEmpty()) {
                    timeData.remove(date);
                }
            }
        }

        updateStatsAfterRemoval(date, timeOfDay, entry);
    }

    private void updateStatsAfterRemoval(String date, String timeOfDay, TimeEntry entry) {
        if (timeOfDayStats.containsKey(date) && timeOfDayStats.get(date).containsKey(timeOfDay)) {
            double newTime = timeOfDayStats.get(date).get(timeOfDay) - entry.minutes();
            if (newTime <= 0) {
                timeOfDayStats.get(date).remove(timeOfDay);
                if (timeOfDayStats.get(date).isEmpty()) {
                    timeOfDayStats.remove(date);
                }
            } else {
                timeOfDayStats.get(date).put(timeOfDay, newTime);
            }
        }

        if (entry.label() != null && labelStats.containsKey(entry.label()) && labelStats.get(entry.label()).containsKey(date)) {
            double newTime = labelStats.get(entry.label()).get(date) - entry.minutes();
            if (newTime <= 0) {
                labelStats.get(entry.label()).remove(date);
                if (labelStats.get(entry.label()).isEmpty()) {
                    labelStats.remove(entry.label());
                }
            } else {
                labelStats.get(entry.label()).put(date, newTime);
            }
        }

        double dayTotal = 0;
        if (timeOfDayStats.containsKey(date)) {
            for (double time : timeOfDayStats.get(date).values()) {
                dayTotal += time;
            }
        }

        // 获取当前年份
        int currentYear = Calendar.getInstance().get(Calendar.YEAR);
        
        if (dayTotal <= 0) {
            dailyTotalTime.remove(date);
            if (yearlyDailyTotalTime.containsKey(currentYear)) {
                yearlyDailyTotalTime.get(currentYear).remove(date);
            }
        } else {
            dailyTotalTime.put(date, dayTotal);
            yearlyDailyTotalTime.computeIfAbsent(currentYear, k -> new HashMap<>()).put(date, dayTotal);
        }
        
        // 保存更新后的数据
        saveHeatmapData();
    }

    /**
     * 更新文本面板
     */
    private void updateTextPane() {
        StringBuilder sb = new StringBuilder();

        List<String> dates = new ArrayList<>(timeData.keySet());
        dates.addAll(contentData.keySet());
        dates.sort((d1, d2) -> {
            try {
                return DATE_FORMAT.parse(d2).compareTo(DATE_FORMAT.parse(d1));
            } catch (ParseException e) {
                return d1.compareTo(d2);
            }
        });

        Set<String> addedDates = new HashSet<>();

        for (String date : dates) {
            if (addedDates.contains(date)) continue;
            addedDates.add(date);

            sb.append(date).append("\n");

            if (timeData.containsKey(date)) {
                Map<String, List<TimeEntry>> timeEntries = timeData.get(date);

                for (String timeOfDay : Arrays.asList("早上", "中午", "晚上")) {
                    if (timeEntries.containsKey(timeOfDay)) {
                        sb.append(timeOfDay).append(": ");

                        Map<Integer, List<TimeEntry>> classGroups = new HashMap<>();
                        for (TimeEntry entry : timeEntries.get(timeOfDay)) {
                            classGroups.computeIfAbsent(entry.classHour(), k -> new ArrayList<>()).add(entry);
                        }

                        List<Integer> classHours = new ArrayList<>(classGroups.keySet());
                        Collections.sort(classHours);

                        for (int i = 0; i < classHours.size(); i++) {
                            int classHour = classHours.get(i);
                            sb.append(classHour).append("[");

                            List<TimeEntry> entries = classGroups.get(classHour);
                            for (int j = 0; j < entries.size(); j++) {
                                TimeEntry entry = entries.get(j);
                                sb.append(entry.minutes()).append("(");
                                if (entry.label() != null) {
                                    sb.append(entry.label()).append(": ");
                                }
                                sb.append(entry.content()).append(")");

                                if (j < entries.size() - 1) {
                                    sb.append(" ");
                                }
                            }

                            sb.append("]");

                            if (i < classHours.size() - 1) {
                                sb.append(" ");
                            }
                        }

                        sb.append("\n");
                    }
                }
            }

            if (contentData.containsKey(date)) {
                Map<String, String> contentEntries = contentData.get(date);

                List<String> sortedKeys = new ArrayList<>(contentEntries.keySet());
                Collections.sort(sortedKeys);

                for (String key : sortedKeys) {
                    // 改进：内容行添加制表符
                    sb.append("\t").append(key).append(": ").append(contentEntries.get(key)).append("\n");
                }
            }

            sb.append("\n");
        }

        textPane.setText(sb.toString());
        handletextFormatting();
    }

    /**
     * 数据加载与保存
     */
    private void loadData() {
        timeData.clear();
        contentData.clear();
        dailyTotalTime.clear();
        timeOfDayStats.clear();
        labelStats.clear();
        yearlyDailyTotalTime.clear();
        existingKeys.clear();
        existingLabels.clear();

        try (BufferedReader br = new BufferedReader(new FileReader(storagePath))) {
            String line;
            String currentDate = null;

            while ((line = br.readLine()) != null) {
                line = line.trim();
                // 改进：处理可能存在的制表符
                line = line.replace("\t", "");
                if (line.isEmpty()) continue;

                if (isDateLine(line)) {
                    currentDate = line;
                    continue;
                }

                if (currentDate == null) continue;

                if (line.startsWith("早上:") || line.startsWith("中午:") || line.startsWith("晚上:")) {
                    parseTimeBlockLine(currentDate, line);
                } else {
                    int colonIndex = line.indexOf(":");
                    if (colonIndex > 0) {
                        String key = line.substring(0, colonIndex).trim();
                        String content = line.substring(colonIndex + 1).trim();
                        contentData.computeIfAbsent(currentDate, k -> new HashMap<>()).put(key, content);
                        existingKeys.add(key);
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("首次运行，未找到数据文件，将创建新文件。");
        }

        loadStatsData();
    }

    private boolean isDateLine(String line) {
        try {
            DATE_FORMAT.parse(line);
            return true;
        } catch (ParseException e) {
            return false;
        }
    }

    private void parseTimeBlockLine(String date, String line) {
        int colonIndex = line.indexOf(":");
        if (colonIndex <= 0) return;

        String timeOfDay = line.substring(0, colonIndex).trim();
        String content = line.substring(colonIndex + 1).trim();

        Pattern classPattern = Pattern.compile("(\\d+)\\[(.*?)]");
        Matcher classMatcher = classPattern.matcher(content);

        while (classMatcher.find()) {
            try {
                int classHour = Integer.parseInt(classMatcher.group(1));
                String entriesStr = classMatcher.group(2);

                Pattern entryPattern = Pattern.compile("(\\d+(\\.\\d+)?)\\((.*?)\\)");
                Matcher entryMatcher = entryPattern.matcher(entriesStr);

                while (entryMatcher.find()) {
                    double minutes = Double.parseDouble(entryMatcher.group(1));
                    String entryContent = entryMatcher.group(3);

                    String label = null;
                    String taskContent = entryContent;
                    int labelColonIndex = entryContent.indexOf(":");
                    if (labelColonIndex > 0) {
                        label = entryContent.substring(0, labelColonIndex).trim();
                        taskContent = entryContent.substring(labelColonIndex + 1).trim();
                        existingLabels.add(label);
                    }

                    TimeEntry entry = new TimeEntry(classHour, minutes, label, taskContent);
                    addTimeEntry(date, timeOfDay, entry);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * 从文件加载热力图数据
     */
    private void loadHeatmapData() {
        yearlyDailyTotalTime.clear();
        
        try (BufferedReader br = new BufferedReader(new FileReader(HEATMAP_DATA_PATH))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                
                String[] parts = line.split(",");
                if (parts.length >= 3) {
                    try {
                        int year = Integer.parseInt(parts[0]);
                        String date = parts[1]; // 格式: MM.dd
                        double minutes = Double.parseDouble(parts[2]);
                        
                        // 存储到按年份组织的数据结构中
                        yearlyDailyTotalTime.computeIfAbsent(year, k -> new HashMap<>()).put(date, minutes);
                    } catch (NumberFormatException e) {
                        System.out.println("解析热力图数据行失败: " + line);
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("未找到热力图数据文件或读取失败，将创建新文件。");
        }
    }

    /**
     * 保存热力图数据到文件
     */
    private void saveHeatmapData() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(HEATMAP_DATA_PATH))) {
            bw.write("# 热力图数据格式: 年份,月.日,学习分钟数\n");
            
            // 遍历所有年份的数据
            for (Map.Entry<Integer, Map<String, Double>> yearEntry : yearlyDailyTotalTime.entrySet()) {
                int year = yearEntry.getKey();
                
                for (Map.Entry<String, Double> dateEntry : yearEntry.getValue().entrySet()) {
                    String date = dateEntry.getKey();
                    double minutes = dateEntry.getValue();
                    
                    // 只保存有数据的记录
                    if (minutes > 0) {
                        bw.write(year + "," + date + "," + minutes + "\n");
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("保存热力图数据失败: " + e.getMessage());
        }
    }

    private void loadStatsData() {
        dailyTotalTime.clear();
        timeOfDayStats.clear();
        labelStats.clear();

        // 获取当前年份
        int currentYear = Calendar.getInstance().get(Calendar.YEAR);
        
        for (Map.Entry<String, Map<String, List<TimeEntry>>> dateEntry : timeData.entrySet()) {
            String date = dateEntry.getKey();
            double dayTotal = 0;

            for (Map.Entry<String, List<TimeEntry>> timeEntry : dateEntry.getValue().entrySet()) {
                String timeOfDay = timeEntry.getKey();
                double timeOfDayTotal = 0;

                for (TimeEntry entry : timeEntry.getValue()) {
                    timeOfDayTotal += entry.minutes();

                    if (entry.label() != null) {
                        labelStats.computeIfAbsent(entry.label(), k -> new HashMap<>())
                                .put(date, labelStats.get(entry.label()).getOrDefault(date, 0.0) + entry.minutes());
                    }
                }

                timeOfDayStats.computeIfAbsent(date, k -> new HashMap<>()).put(timeOfDay, timeOfDayTotal);
                dayTotal += timeOfDayTotal;
            }

            // 同时更新兼容的dailyTotalTime和按年份组织的数据
            dailyTotalTime.put(date, dayTotal);
            yearlyDailyTotalTime.computeIfAbsent(currentYear, k -> new HashMap<>()).put(date, dayTotal);
        }
        
        // 不再加载现有热力图数据，避免重复计算
        // loadHeatmapData();
        
        // 保存更新后的数据
        saveHeatmapData();
    }

    private void saveData() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(storagePath))) {
            List<String> dates = new ArrayList<>(timeData.keySet());
            dates.addAll(contentData.keySet());
            dates.sort((d1, d2) -> {
                try {
                    return DATE_FORMAT.parse(d2).compareTo(DATE_FORMAT.parse(d1));
                } catch (ParseException e) {
                    return d1.compareTo(d2);
                }
            });

            Set<String> addedDates = new HashSet<>();

            for (String date : dates) {
                if (addedDates.contains(date)) continue;
                addedDates.add(date);

                bw.write(date);
                bw.newLine();

                if (timeData.containsKey(date)) {
                    Map<String, List<TimeEntry>> timeEntries = timeData.get(date);

                    for (String timeOfDay : Arrays.asList("早上", "中午", "晚上")) {
                        if (timeEntries.containsKey(timeOfDay)) {
                            bw.write(timeOfDay + ": ");

                            Map<Integer, List<TimeEntry>> classGroups = new HashMap<>();
                            for (TimeEntry entry : timeEntries.get(timeOfDay)) {
                                classGroups.computeIfAbsent(entry.classHour(), k -> new ArrayList<>()).add(entry);
                            }

                            List<Integer> classHours = new ArrayList<>(classGroups.keySet());
                            Collections.sort(classHours);

                            for (int i = 0; i < classHours.size(); i++) {
                                int classHour = classHours.get(i);
                                bw.write(classHour + "[");

                                List<TimeEntry> entries = classGroups.get(classHour);
                                for (int j = 0; j < entries.size(); j++) {
                                    TimeEntry entry = entries.get(j);
                                    bw.write(entry.minutes() + "(");
                                    if (entry.label() != null) {
                                        bw.write(entry.label() + ": ");
                                    }
                                    bw.write(entry.content() + ")");

                                    if (j < entries.size() - 1) {
                                        bw.write(" ");
                                    }
                                }

                                bw.write("]");

                                if (i < classHours.size() - 1) {
                                    bw.write(" ");
                                }
                            }

                            bw.newLine();
                        }
                    }
                }

                if (contentData.containsKey(date)) {
                    Map<String, String> contentEntries = contentData.get(date);

                    List<String> sortedKeys = new ArrayList<>(contentEntries.keySet());
                    Collections.sort(sortedKeys);

                    for (String key : sortedKeys) {
                        // 改进：保存时移除制表符，避免重复添加
                        bw.write(key + ": " + contentEntries.get(key));
                        bw.newLine();
                    }
                }

                bw.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "保存数据失败: " + e.getMessage());
        }

        saveStatsData();
    }

    private void saveStatsData() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(statsTimePath))) {
            for (Map.Entry<String, Double> entry : dailyTotalTime.entrySet()) {
                bw.write(entry.getKey() + "=" + entry.getValue());
                bw.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(statsLabelPath))) {
            for (Map.Entry<String, Map<String, Double>> labelEntry : labelStats.entrySet()) {
                String label = labelEntry.getKey();
                for (Map.Entry<String, Double> dateEntry : labelEntry.getValue().entrySet()) {
                    bw.write(label + "|" + dateEntry.getKey() + "=" + dateEntry.getValue());
                    bw.newLine();
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * 语录相关
     */
    private void loadquotes() {
        quotesList.clear();
        try (BufferedReader br = new BufferedReader(new FileReader(quotesStoragePath))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    quotesList.add(line.trim());
                }
            }
        } catch (IOException e) {
            quotesList.add("欢迎使用快捷记录器");
            quotesList.add("记录生活的每一个瞬间");
            savequotes();
        }
    }

    private void savequotes() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(quotesStoragePath))) {
            for (String quote : quotesList) {
                bw.write(quote);
                bw.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void startMarquee() {
        if (marqueeTimer != null) {
            marqueeTimer.stop();
        }

        marqueeTimer = new javax.swing.Timer(50, e -> marqueePanel.scroll());
        marqueeTimer.start();

        if (!quotesList.isEmpty()) {
            marqueePanel.setText(quotesList.get(0));
        }
    }

    private void showRandomQuote() {
        if (quotesList.isEmpty()) return;
        int randomIndex = new Random().nextInt(quotesList.size());
        marqueePanel.setText(quotesList.get(randomIndex));
    }

    /**
     * 待办事项（改进：标准化输入）
     */
    private void loadTodoItems() {
        todoItems.clear();
        try (BufferedReader br = new BufferedReader(new FileReader(todoStoragePath))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;

                String[] parts = line.split("\\|", 2);
                if (parts.length == 2) {
                    try {
                        Date deadline = FULL_DATE_FORMAT.parse(parts[1].trim());
                        todoItems.add(new TodoItem(parts[0].trim(), deadline));
                    } catch (ParseException e) {
                        // 忽略格式错误
                    }
                }
            }
        } catch (IOException e) {
            // 首次使用无文件
        }

        updateTodoListDisplay();
    }

    private void saveTodoItems() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(todoStoragePath))) {
            for (TodoItem item : todoItems) {
                bw.write(item.content() + "|" + FULL_DATE_FORMAT.format(item.deadline()));
                bw.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void addTodoItem() {
        showTodoDialog(false, -1, null, null);
    }

    /**
     * 更新待办列表显示（统一格式）
     */
    private void updateTodoListDisplay() {
        if (todoItems.isEmpty()) {
            todoListArea.setText("没有待办事项");
            return;
        }

        StringBuilder sb = new StringBuilder();
        Date today = new Date();
        long todayTime = today.getTime();

        for (int i = 0; i < todoItems.size(); i++) {
            TodoItem item = todoItems.get(i);
            // 统一日期格式：yyyy-MM-dd
            String dateStr = FULL_DATE_FORMAT.format(item.deadline());

            // 计算剩余天数
            long diff = item.deadline().getTime() - todayTime;
            long days = diff / (1000 * 60 * 60 * 24);

            String status = days >= 0 ?
                    (days == 0 ? "今天截止" : days + "天后截止") :
                    "已逾期" + (-days) + "天";

            // 统一显示格式：序号. 内容（日期）- 状态
            sb.append(String.format("%d. %s（%s）- %s\n",
                    i + 1, item.content(), dateStr, status));
        }

        todoListArea.setText(sb.toString());
    }

    private void updateTodoDaysLeft() {
        if (todoItems.isEmpty()) {
            daysLeftLabel.setText("没有待办事项");
            return;
        }

        Date today = new Date();
        long todayTime = today.getTime();
        TodoItem nearestItem = null;
        long minDays = Long.MAX_VALUE;

        for (TodoItem item : todoItems) {
            long diff = item.deadline().getTime() - todayTime;
            long days = diff / (1000 * 60 * 60 * 24);

            if (days >= 0 && days < minDays) {
                minDays = days;
                nearestItem = item;
            }
        }

        if (nearestItem != null) {
            daysLeftLabel.setText("距离最近截止日期（" + FULL_DATE_FORMAT.format(nearestItem.deadline()) + "）剩余：" + minDays + " 天");
        } else {
            daysLeftLabel.setText("所有待办事项都已逾期");
        }
    }

    /**
     * 配置文件相关（改进1和3：保存地址和颜色设置）
     */
    private void loadConfig() {
        File configFile = new File(CONFIG_PATH);
        if (!configFile.exists()) return;

        try (BufferedReader br = new BufferedReader(new FileReader(configFile))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;

                String[] parts = line.split("=", 2);
                if (parts.length != 2) continue;

                switch (parts[0]) {
                    case "storagePath":
                        storagePath = parts[1];
                        break;
                    case "statsTimePath":
                        statsTimePath = parts[1];
                        break;
                    case "statsLabelPath":
                        statsLabelPath = parts[1];
                        break;
                    case "quotesStoragePath":
                        quotesStoragePath = parts[1];
                        break;
                    case "todoStoragePath":
                        todoStoragePath = parts[1];
                        break;
                    case "backgroundColor":
                        try {
                            backgroundColor = new Color(Integer.parseInt(parts[1]));
                        } catch (Exception e) { /* 忽略错误，使用默认 */ }
                        break;
                    case "textColor":
                        try {
                            textColor = new Color(Integer.parseInt(parts[1]));
                        } catch (Exception e) { /* 忽略错误，使用默认 */ }
                        break;
                    case "accentColor":
                        try {
                            accentColor = new Color(Integer.parseInt(parts[1]));
                        } catch (Exception e) { /* 忽略错误，使用默认 */ }
                        break;
                    case "highlightColor":
                        try {
                            highlightColor = new Color(Integer.parseInt(parts[1]));
                        } catch (Exception e) { /* 忽略错误，使用默认 */ }
                        break;
                    case "buttonColor":
                        try {
                            buttonColor = new Color(Integer.parseInt(parts[1]));
                        } catch (Exception e) { /* 忽略错误，使用默认 */ }
                        break;
                    case "theme":
                        currentTheme = parts[1];
                        break;
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void saveConfig() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(CONFIG_PATH))) {
            bw.write("storagePath=" + storagePath + "\n");
            bw.write("statsTimePath=" + statsTimePath + "\n");
            bw.write("statsLabelPath=" + statsLabelPath + "\n");
            bw.write("quotesStoragePath=" + quotesStoragePath + "\n");
            bw.write("todoStoragePath=" + todoStoragePath + "\n");
            bw.write("backgroundColor=" + backgroundColor.getRGB() + "\n");
            bw.write("textColor=" + textColor.getRGB() + "\n");
            bw.write("accentColor=" + accentColor.getRGB() + "\n");
            bw.write("highlightColor=" + highlightColor.getRGB() + "\n");
            bw.write("buttonColor=" + buttonColor.getRGB() + "\n");
            bw.write("theme=" + currentTheme + "\n");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
         * 内部类定义
         */
        private record TimeEntry(int classHour, double minutes, String label, String content) {
    }

    private static class Highlight {
        int start;
        int end;

        Highlight(int start, int end) {
            this.start = start;
            this.end = end;
        }
    }

    public record TodoItem(String content, Date deadline) {
    }

    private class marqueePanel extends JPanel {
        private String text = "";
        private int scrollPosition = 0;

        public marqueePanel() {
            setBackground(buttonColor);
            setForeground(textColor);
        }

        public void setText(String newtext) {
            this.text = newtext;
            scrollPosition = 0;
            repaint();
        }

        public void scroll() {
            scrollPosition++;
            if (scrollPosition > getWidth() + gettextWidth(text)) {
                scrollPosition = 0;
            }
            repaint();
        }

        private int gettextWidth(String text) {
            FontMetrics metrics = getFontMetrics(getFont());
            return metrics.stringWidth(text);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            g.setColor(textColor);

            int textWidth = gettextWidth(text);
            int x = scrollPosition - textWidth;

            g.drawString(text, x, getHeight() / 2 + g.getFontMetrics().getHeight() / 4);

            if (x + textWidth < getWidth()) {
                g.drawString(text, x + textWidth + 50, getHeight() / 2 + g.getFontMetrics().getHeight() / 4);
            }
        }
    }

    private class PieChartPanel extends JPanel {
        private Map<String, Double> data = new HashMap<>();

        public PieChartPanel() {
            setBackground(Main.this.backgroundColor);
            setPreferredSize(new Dimension(300, 300));
        }

        public void setData(Map<String, Double> newData) {
            this.data = new HashMap<>(newData);
            repaint();
        }

        public Map<String, Double> getData() {
            return new HashMap<>(data);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (data.isEmpty()) {
                g.setColor(Main.this.textColor);
                g.drawString("没有数据可显示", getWidth() / 2 - 50, getHeight() / 2);
                return;
            }

            double total = data.values().stream().mapToDouble(Double::doubleValue).sum();
            if (total <= 0) return;

            int diameter = Math.min(getWidth(), getHeight()) - 40;
            int x = (getWidth() - diameter) / 2;
            int y = (getHeight() - diameter) / 2;

            double startAngle = 0;
            int index = 0;

            for (double value : data.values()) {
                double percentage = value / total;
                int arcAngle = (int) (percentage * 360);

                g.setColor(getColorForIndex(index));
                g.fillArc(x, y, diameter, diameter, (int) startAngle, arcAngle);

                g.setColor(Color.BLACK);
                g.drawArc(x, y, diameter, diameter, (int) startAngle, arcAngle);

                startAngle += arcAngle;
                index++;
            }
        }

        // 存储已使用的颜色，确保唯一性
        private static final Map<Integer, Color> usedColors = new HashMap<>();

        public static Color getColorForIndex(int index) {
            // 如果已经为该索引生成过颜色，直接返回
            if (usedColors.containsKey(index)) {
                return usedColors.get(index);
            }

            // 基础颜色集合
            Color[] baseColors = {
                    // 红色系
                    new Color(255, 99, 132),
                    new Color(255, 159, 164),
                    new Color(255, 99, 71),
                    new Color(220, 20, 60),

                    // 蓝色系
                    new Color(54, 162, 235),
                    new Color(70, 130, 180),
                    new Color(100, 149, 237),
                    new Color(30, 144, 255),

                    // 黄色系
                    new Color(255, 206, 86),
                    new Color(255, 215, 0),
                    new Color(255, 193, 37),
                    new Color(238, 203, 173),

                    // 绿色系
                    new Color(75, 192, 192),
                    new Color(46, 139, 87),
                    new Color(60, 179, 113),
                    new Color(32, 178, 170),

                    // 紫色系
                    new Color(153, 102, 255),
                    new Color(138, 43, 226),
                    new Color(147, 112, 219),
                    new Color(186, 85, 211),

                    // 橙色系
                    new Color(255, 159, 64),
                    new Color(255, 140, 0),
                    new Color(255, 165, 0),
                    new Color(255, 127, 80),

                    // 粉色系
                    new Color(255, 182, 193),
                    new Color(255, 105, 180),
                    new Color(219, 112, 147),
                    new Color(255, 20, 147),

                    // 青色系
                    new Color(0, 206, 209),
                    new Color(64, 224, 208),
                    new Color(72, 209, 204),
                    new Color(127, 255, 212),

                    // 棕色系
                    new Color(210, 105, 30),
                    new Color(184, 134, 11),
                    new Color(205, 133, 63),
                    new Color(244, 164, 96),

                    // 灰色系
                    new Color(128, 128, 128),
                    new Color(169, 169, 169),
                    new Color(192, 192, 192),
                    new Color(105, 105, 105)
            };

            // 如果索引在基础颜色范围内，使用基础颜色
            if (index < baseColors.length) {
                usedColors.put(index, baseColors[index]);
                return baseColors[index];
            }

            // 对于超出基础颜色范围的索引，动态生成唯一颜色
            // 使用黄金角度分布算法生成视觉上均匀分布的颜色
            float hue = (index * 137.5f) % 360;  // 黄金角度约137.5度
            float saturation = 0.7f + (index % 3) * 0.1f;  // 饱和度在0.7-1.0之间变化
            float brightness = 0.7f + (index % 5) * 0.06f;  // 亮度在0.7-1.0之间变化

            // 将HSB转换为RGB
            Color generatedColor = Color.getHSBColor(hue/360f, saturation, brightness);

            // 存储并返回生成的颜色
            usedColors.put(index, generatedColor);
            return generatedColor;
        }
    }

    private class CalendarHeatmapPanel extends JPanel {
        private static final int DAYS_IN_MONTH = 31;
        private static final int COLUMNS = 7;
        private static final int ROWS = 5;

        public CalendarHeatmapPanel() {
            setBackground(backgroundColor);
            setLayout(new GridLayout(ROWS, COLUMNS, 2, 2));

            ToolTipManager.sharedInstance().setInitialDelay(100);
            ToolTipManager.sharedInstance().setDismissDelay(5000);

            addMouseMotionListener(new MouseMotionAdapter() {
                @Override
                public void mouseMoved(MouseEvent e) {
                    int cellWidth = getWidth() / COLUMNS;
                    int cellHeight = getHeight() / ROWS;
                    int col = e.getX() / cellWidth;
                    int row = e.getY() / cellHeight;
                    int day = row * COLUMNS + col + 1;

                    if (day <= DAYS_IN_MONTH) {
                        Calendar cal = Calendar.getInstance();
                        int currentMonth = cal.get(Calendar.MONTH) + 1;
                        String dateStr = String.format("%02d.%02d", currentMonth, day);

                        if (dailyTotalTime.containsKey(dateStr)) {
                            double hours = dailyTotalTime.get(dateStr) / 60;
                            String tooltip = String.format("%s: %.1fh", dateStr, hours);
                            setToolTipText(tooltip);
                            return;
                        }
                    }

                    setToolTipText(null);
                }
            });

            for (int i = 0; i < ROWS * COLUMNS; i++) {
                JPanel cell = new JPanel();
                cell.setOpaque(true);
                add(cell);
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            Calendar cal = Calendar.getInstance();
            int currentMonth = cal.get(Calendar.MONTH) + 1;

            Component[] cells = getComponents();
            for (int i = 0; i < cells.length && i < DAYS_IN_MONTH; i++) {
                int day = i + 1;
                String dateStr = String.format("%02d.%02d", currentMonth, day);

                Color baseColor = new Color(100, 100, 100);

                if (dailyTotalTime.containsKey(dateStr)) {
                    double hours = dailyTotalTime.get(dateStr) / 60;
                    double normalized = Math.min(hours / 16, 1.0);

                    int green = 100 + (int) (155 * normalized);
                    int red = 100 - (int) (50 * normalized);
                    int blue = 100 - (int) (50 * normalized);
                    baseColor = new Color(red, green, blue);
                }

                cells[i].setBackground(baseColor);
            }
        }
    }

    /*
      改进5：年度热力图占满窗口
     */
    /**
     * 力扣风格年度热力图面板（深色背景、蓝绿渐变、周月标签、hover详情）
     */
    private class YearCalendarHeatmapPanel extends JPanel {
        // 绿色渐变体系（从灰色基底到深绿色）
        private static final Color[] HEATMAP_COLORS = {
                new Color(230, 230, 230),  // 无数据（灰色基底）
                new Color(210, 240, 210),  // 少量（浅绿）
                new Color(160, 230, 160),  // 中等（中浅绿）
                new Color(100, 210, 100),  // 较多（中绿）
                new Color(50, 190, 50),    // 大量（深绿）
                new Color(0, 160, 0)       // 极多（浓绿）
        };
        private static final String[] MONTH_LABELS = {"1月", "2月", "3月", "4月", "5月", "6月", "7月", "8月", "9月", "10月", "11月", "12月"};
        private static final int WEEKS_PER_MONTH = 6; // 每个月固定6行格子

        // 支持默认构造器（显示当前年份）
        public YearCalendarHeatmapPanel() {
            this(Calendar.getInstance().get(Calendar.YEAR));
        }

        // 支持指定年份的构造器
        public YearCalendarHeatmapPanel(int year) {
            // 显示的年份

            setBackground(Color.WHITE);
            setLayout(new BorderLayout(10, 10));
            setBorder(new EmptyBorder(15, 15, 15, 15));

            // 主容器：垂直排列所有月份
            JPanel monthsContainer = new JPanel();
            monthsContainer.setLayout(new BoxLayout(monthsContainer, BoxLayout.Y_AXIS));
            monthsContainer.setBackground(Color.WHITE);
            add(new JScrollPane(monthsContainer), BorderLayout.CENTER);

            // 生成每个月的热力图区域
            for (int month = 0; month < 12; month++) {
                JPanel monthPanel = new JPanel();
                monthPanel.setLayout(new BorderLayout(5, 5));
                monthPanel.setBackground(Color.WHITE);
                monthPanel.setBorder(new EmptyBorder(0, 0, 20, 0));

                // 月份标题
                JLabel monthLabel = new JLabel(MONTH_LABELS[month], SwingConstants.LEFT);
                monthLabel.setFont(new Font("SimHei", Font.BOLD, 16));
                monthLabel.setForeground(new Color(50, 50, 50));
                monthPanel.add(monthLabel, BorderLayout.NORTH);

                // 星期标签（周一到周日）
                JPanel weekLabels = getJPanel();
                monthPanel.add(weekLabels, BorderLayout.CENTER);

                // 当月格子区域（6周×7天）
                JPanel daysGrid = new JPanel(new GridLayout(WEEKS_PER_MONTH, 7, 2, 2));
                daysGrid.setBackground(Color.WHITE);

                // 计算当月第一天是星期几（1=周一，7=周日）
                Calendar cal = Calendar.getInstance();
                cal.set(year, month, 1);
                int firstDayOfWeek = cal.get(Calendar.DAY_OF_WEEK) - 1; // 转换为0=周日
                firstDayOfWeek = firstDayOfWeek == 0 ? 7 : firstDayOfWeek; // 修正为1=周一
                int maxDay = cal.getActualMaximum(Calendar.DAY_OF_MONTH); // 当月总天数

                // 填充当月格子
                int dayCount = 1;
                for (int week = 0; week < WEEKS_PER_MONTH; week++) {
                    for (int dayOfWeek = 1; dayOfWeek <= 7; dayOfWeek++) {
                        JPanel dayCell = new JPanel();
                        dayCell.setOpaque(true);
                        dayCell.setPreferredSize(new Dimension(25, 25));

                        // 非当月日期：透明背景
                        if (week == 0 && dayOfWeek < firstDayOfWeek) {
                            dayCell.setBackground(new Color(255, 255, 255, 0));
                            daysGrid.add(dayCell);
                            continue;
                        }

                        // 超过当月总天数：透明背景
                        if (dayCount > maxDay) {
                            dayCell.setBackground(new Color(255, 255, 255, 0));
                            daysGrid.add(dayCell);
                            continue;
                        }

                        // 当月有效日期：计算颜色
                        String dateStr = String.format("%02d.%02d", month + 1, dayCount);
                        
                        // 从按年份组织的数据中获取对应年份的数据
                        double minutes = 0.0;
                        if (yearlyDailyTotalTime.containsKey(year)) {
                            minutes = yearlyDailyTotalTime.get(year).getOrDefault(dateStr, 0.0);
                        }
                        double dailyHours = minutes / 60;

                        // 根据学习时长选择颜色
                        int colorIndex = 0; // 默认灰色
                        if (dailyHours > 0) colorIndex = 1;
                        if (dailyHours >= 1) colorIndex = 2;
                        if (dailyHours >= 3) colorIndex = 3;
                        if (dailyHours >= 5) colorIndex = 4;
                        if (dailyHours >= 8) colorIndex = 5;
                        dayCell.setBackground(HEATMAP_COLORS[colorIndex]);

                        // 鼠标悬停显示详情
                        String tooltip = String.format(
                                "%d年%s\n学习时长: %.1f小时",
                                year,
                                dateStr,
                                dailyHours
                        );
                        dayCell.setToolTipText(tooltip);

                        // 鼠标悬浮高亮边框
                        dayCell.addMouseListener(new MouseAdapter() {
                            @Override
                            public void mouseEntered(MouseEvent e) {
                                dayCell.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY, 1));
                            }

                            @Override
                            public void mouseExited(MouseEvent e) {
                                dayCell.setBorder(BorderFactory.createEmptyBorder());
                            }
                        });

                        daysGrid.add(dayCell);
                        dayCount++;
                    }
                }

                monthPanel.add(daysGrid, BorderLayout.SOUTH);
                monthsContainer.add(monthPanel);
            }

            // 底部图例说明
            JPanel legendPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
            legendPanel.setBackground(Color.WHITE);
            legendPanel.setBorder(new EmptyBorder(10, 0, 0, 0));

            JLabel legendTitle = new JLabel("学习时长: ");
            legendTitle.setFont(new Font("SimHei", Font.PLAIN, 12));
            legendPanel.add(legendTitle);

            String[] legendTexts = {"无记录", "<1小时", "1-3小时", "3-5小时", "5-8小时", ">8小时"};
            for (int i = 0; i < HEATMAP_COLORS.length; i++) {
                JPanel colorBlock = new JPanel();
                colorBlock.setPreferredSize(new Dimension(15, 15));
                colorBlock.setBackground(HEATMAP_COLORS[i]);
                colorBlock.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1));
                legendPanel.add(colorBlock);

                JLabel text = new JLabel(legendTexts[i]);
                text.setFont(new Font("SimHei", Font.PLAIN, 11));
                legendPanel.add(text);
            }

            add(legendPanel, BorderLayout.SOUTH);
        }

        private static JPanel getJPanel() {
            JPanel weekLabels = new JPanel(new GridLayout(1, 7, 2, 2));
            weekLabels.setBackground(Color.WHITE);
            String[] weekdays = {"一", "二", "三", "四", "五", "六", "日"};
            for (String day : weekdays) {
                JLabel label = new JLabel(day, SwingConstants.CENTER);
                label.setFont(new Font("SimHei", Font.PLAIN, 10));
                label.setForeground(new Color(100, 100, 100));
                weekLabels.add(label);
            }
            return weekLabels;
        }
    }

    /**
     * 设置应用程序主题
     * @param themeName 主题名称
     */
    public void setTheme(String themeName) {
        try {
            if (THEME_MAP.containsKey(themeName)) {
                String themeClass = THEME_MAP.get(themeName);

                // 处理Darcula主题
                switch (themeName) {
                    case "Darcula" -> {
                        try {
                            // 1. 重置UI管理器
                            UIManager.put("ClassLoader", Thread.currentThread().getContextClassLoader());
                            UIManager.getDefaults().clear();
                            UIManager.getLookAndFeelDefaults().clear();

                            // 2. 确保DarkLaf已安装
                            if (!com.github.weisj.darklaf.LafManager.isInstalled()) {
                                com.github.weisj.darklaf.LafManager.install();
                            }

                            // 3. 设置Darcula主题
                            com.github.weisj.darklaf.LafManager.setTheme(new com.github.weisj.darklaf.theme.DarculaTheme());

                            // 4. 更新L&F
                            com.github.weisj.darklaf.LafManager.updateLaf();

                            // 5. 强制更新所有窗口
                            for (Window window : Window.getWindows()) {
                                SwingUtilities.updateComponentTreeUI(window);
                                if (window instanceof JFrame) {
                                    ((JFrame) window).pack();
                                    window.validate();
                                    window.repaint();
                                }
                            }

                            // 6. 刷新所有组件
                            SwingUtilities.invokeLater(() -> {
                                for (Window window : Window.getWindows()) {
                                    window.revalidate();
                                    window.repaint();
                                }
                            });

                        } catch (Exception e) {
                            System.err.println("无法加载Darcula主题: " + e.getMessage());
                            e.printStackTrace();
                            try {
                                // 使用FlatLaf的Darcula主题作为备用
                                UIManager.setLookAndFeel("com.formdev.flatlaf.intellijthemes.FlatDarculaLaf");
                                for (Window window : Window.getWindows()) {
                                    SwingUtilities.updateComponentTreeUI(window);
                                    if (window instanceof JFrame) {
                                        window.pack();
                                    }
                                }
                            } catch (Exception ex) {
                                System.err.println("备用方案也失败: " + ex.getMessage());
                            }
                        }
                    }
                    case "IntelliJ" -> {
                        try {
                            // 确保使用正确的类加载器
                            UIManager.put("ClassLoader", Thread.currentThread().getContextClassLoader());

                            // 尝试使用FlatLaf的基础IntelliJ主题
                            try {
                                UIManager.setLookAndFeel("com.formdev.flatlaf.FlatIntelliJLaf");
                            } catch (Exception ex) {
                                // 如果基础主题不可用，尝试使用主题包中的主题
                                UIManager.setLookAndFeel("com.formdev.flatlaf.intellijthemes.FlatIntelliJLaf");
                            }

                            // 强制更新所有窗口
                            for (Window window : Window.getWindows()) {
                                SwingUtilities.updateComponentTreeUI(window);
                                if (window instanceof JFrame) {
                                    ((JFrame) window).pack();
                                }
                            }

                            // 刷新所有组件
                            SwingUtilities.invokeLater(() -> {
                                for (Window window : Window.getWindows()) {
                                    window.revalidate();
                                    window.repaint();
                                }
                            });

                        } catch (Exception e) {
                            System.err.println("无法加载IntelliJ主题: " + e.getMessage());
                            e.printStackTrace();

                            try {
                                // 使用基础暗色主题作为备用
                                UIManager.setLookAndFeel("com.formdev.flatlaf.FlatDarkLaf");
                                for (Window window : Window.getWindows()) {
                                    SwingUtilities.updateComponentTreeUI(window);
                                    if (window instanceof JFrame) {
                                        window.pack();
                                    }
                                }
                            } catch (Exception ex) {
                                System.err.println("无法加载暗色主题: " + ex.getMessage());
                                try {
                                    // 最后尝试使用系统默认主题
                                    UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
                                    for (Window window : Window.getWindows()) {
                                        SwingUtilities.updateComponentTreeUI(window);
                                    }
                                } catch (Exception exc) {
                                    System.err.println("无法加载任何主题: " + exc.getMessage());
                                }
                            }
                        }
                    }
                    case "Solarized Dark" -> {
                        try {
                            // 确保使用正确的类加载器
                            UIManager.put("ClassLoader", Thread.currentThread().getContextClassLoader());

                            // 确保DarkLaf已安装
                            if (!com.github.weisj.darklaf.LafManager.isInstalled()) {
                                com.github.weisj.darklaf.LafManager.install();
                            }

                            // 设置Solarized Dark主题
                            com.github.weisj.darklaf.LafManager.setTheme(new com.github.weisj.darklaf.theme.SolarizedDarkTheme());
                            com.github.weisj.darklaf.LafManager.updateLaf();

                            // 强制更新所有窗口
                            for (Window window : Window.getWindows()) {
                                SwingUtilities.updateComponentTreeUI(window);
                                if (window instanceof JFrame) {
                                    window.pack();
                                }
                            }

                            // 刷新所有组件
                            SwingUtilities.invokeLater(() -> {
                                for (Window window : Window.getWindows()) {
                                    window.revalidate();
                                    window.repaint();
                                }
                            });

                        } catch (Exception e) {
                            System.err.println("无法加载Solarized Dark主题: " + e.getMessage());
                            e.printStackTrace();

                            try {
                                // 使用FlatLaf的Dark主题作为备用
                                UIManager.setLookAndFeel("com.formdev.flatlaf.FlatDarkLaf");
                                for (Window window : Window.getWindows()) {
                                    SwingUtilities.updateComponentTreeUI(window);
                                    if (window instanceof JFrame) {
                                        window.pack();
                                    }
                                }
                            } catch (Exception ex) {
                                System.err.println("备用加载方案也失败: " + ex.getMessage());
                                try {
                                    // 最后尝试使用系统默认主题
                                    UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
                                    for (Window window : Window.getWindows()) {
                                        SwingUtilities.updateComponentTreeUI(window);
                                    }
                                } catch (Exception exc) {
                                    System.err.println("无法加载任何主题: " + exc.getMessage());
                                }
                            }
                        }
                    }
                    case "Solarized Light" -> {
                        try {
                            // 确保使用正确的类加载器
                            UIManager.put("ClassLoader", Thread.currentThread().getContextClassLoader());

                            // 确保DarkLaf已安装
                            if (!com.github.weisj.darklaf.LafManager.isInstalled()) {
                                com.github.weisj.darklaf.LafManager.install();
                            }

                            // 设置Solarized Light主题
                            com.github.weisj.darklaf.LafManager.setTheme(new com.github.weisj.darklaf.theme.SolarizedLightTheme());
                            com.github.weisj.darklaf.LafManager.updateLaf();

                            // 强制更新所有窗口
                            for (Window window : Window.getWindows()) {
                                SwingUtilities.updateComponentTreeUI(window);
                                if (window instanceof JFrame) {
                                    window.pack();
                                }
                            }

                            // 刷新所有组件
                            SwingUtilities.invokeLater(() -> {
                                for (Window window : Window.getWindows()) {
                                    window.revalidate();
                                    window.repaint();
                                }
                            });

                        } catch (Exception e) {
                            System.err.println("无法加载Solarized Light主题: " + e.getMessage());
                            e.printStackTrace();

                            try {
                                // 使用FlatLaf的Light主题作为备用
                                UIManager.setLookAndFeel("com.formdev.flatlaf.FlatLightLaf");
                                for (Window window : Window.getWindows()) {
                                    SwingUtilities.updateComponentTreeUI(window);
                                    if (window instanceof JFrame) {
                                        window.pack();
                                    }
                                }
                            } catch (Exception ex) {
                                System.err.println("备用加载方案也失败: " + ex.getMessage());
                                try {
                                    // 最后尝试使用系统默认主题
                                    UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
                                    for (Window window : Window.getWindows()) {
                                        SwingUtilities.updateComponentTreeUI(window);
                                    }
                                } catch (Exception exc) {
                                    System.err.println("无法加载任何主题: " + exc.getMessage());
                                }
                            }
                        }
                    }
                    default -> {
                        // 其他标准主题
                        try {
                            UIManager.setLookAndFeel(themeClass);
                            for (Window window : Window.getWindows()) {
                                SwingUtilities.updateComponentTreeUI(window);
                            }
                        } catch (Exception e) {
                            System.err.println("无法加载主题: " + e.getMessage());
                        }
                    }
                }

                currentTheme = themeName;
                SwingUtilities.updateComponentTreeUI(this);
                saveConfig(); // 保存主题设置到配置文件
            }
        } catch (Exception e) {
            e.printStackTrace();
            // 如果设置失败，则使用系统默认外观
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                SwingUtilities.updateComponentTreeUI(this);
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
    }

    /**
     * 显示主题选择对话框
     */
    private void showThemeSelectionDialog() {
        JDialog themeDialog = new JDialog(this, "选择主题", true);
        themeDialog.setSize(350, 500);
        themeDialog.setLocationRelativeTo(this);
        themeDialog.setLayout(new BorderLayout());

        // 创建选项卡面板
        JTabbedPane tabbedPane = new JTabbedPane();

        // JTattoo主题选项卡
        DefaultListModel<String> jtattooModel = new DefaultListModel<>();
        for (String themeName : THEME_MAP.keySet()) {
            if (!themeName.startsWith("Flat") && !themeName.equals("Material Darker") && 
                !themeName.equals("Material Lighter") && !themeName.equals("Arc Orange") && 
                !themeName.equals("Cyan Light") && !themeName.equals("Dracula") && 
                !themeName.equals("One Dark")) {
                jtattooModel.addElement(themeName);
            }
        }

        JList<String> jtattooList = new JList<>(jtattooModel);
        jtattooList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        jtattooList.setSelectedValue(currentTheme, true);
        JScrollPane jtattooScrollPane = new JScrollPane(jtattooList);
        tabbedPane.addTab("JTattoo", jtattooScrollPane);

        // FlatLaf主题选项卡
        DefaultListModel<String> flatlafModel = new DefaultListModel<>();
        for (String themeName : THEME_MAP.keySet()) {
            if (themeName.startsWith("Flat") || themeName.equals("Material Darker") || 
                themeName.equals("Material Lighter") || themeName.equals("Arc Orange") || 
                themeName.equals("Cyan Light") || themeName.equals("Dracula") || 
                themeName.equals("One Dark") || themeName.equals("Darcula") || 
                themeName.equals("IntelliJ") || themeName.startsWith("Solarized")) {
                flatlafModel.addElement(themeName);
            }
        }

        JList<String> flatlafList = new JList<>(flatlafModel);
        flatlafList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        flatlafList.setSelectedValue(currentTheme, true);
        JScrollPane flatlafScrollPane = new JScrollPane(flatlafList);
        tabbedPane.addTab("FlatLaf", flatlafScrollPane);

        // 添加选项卡面板到对话框
        themeDialog.add(tabbedPane, BorderLayout.CENTER);

        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton applyButton = new JButton("应用");
        JButton cancelButton = new JButton("取消");

        applyButton.addActionListener(e -> {
            String selectedTheme = null;
            if (tabbedPane.getSelectedIndex() == 0) {
                // JTattoo选项卡
                selectedTheme = jtattooList.getSelectedValue();
            } else {
                // FlatLaf选项卡
                selectedTheme = flatlafList.getSelectedValue();
            }

            if (selectedTheme != null && !selectedTheme.equals(currentTheme)) {
                setTheme(selectedTheme);
            }
            themeDialog.dispose();
        });

        cancelButton.addActionListener(e -> themeDialog.dispose());

        buttonPanel.add(applyButton);
        buttonPanel.add(cancelButton);
        themeDialog.add(buttonPanel, BorderLayout.SOUTH);

        themeDialog.setVisible(true);
    }

    /**
     * 每日学习时长柱状图面板
     */
    private class DailyBarChartPanel extends JPanel {
        private final List<String> dates = new ArrayList<>();
        private final Map<String, Map<String, Double>> dailyLabelData = new HashMap<>();

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            if (dates.isEmpty()) {
                g2d.setColor(textColor);
                g2d.drawString("没有数据可显示", getWidth() / 2 - 50, getHeight() / 2);
                g2d.dispose();
                return;
            }

            // 绘制坐标轴
            int padding = 60;
            int legendWidth = 200; // 图例宽度
            int chartWidth = getWidth() - 2 * padding - legendWidth; // 为图例预留空间
            int chartHeight = getHeight() - 2 * padding - 30; // 额外空间用于图例

            g2d.setColor(textColor);
            g2d.drawLine(padding, padding, padding, getHeight() - padding - 30); // Y轴
            g2d.drawLine(padding, getHeight() - padding - 30, getWidth() - padding - legendWidth, getHeight() - padding - 30); // X轴

            // 计算最大值
            double maxValue = 0;
            for (String date : dates) {
                double dayTotal = dailyTotalTime.getOrDefault(date, 0.0);
                if (dayTotal > maxValue) {
                    maxValue = dayTotal;
                }
            }
            if (maxValue <= 0) maxValue = 60.0; // 默认1小时

            // 绘制Y轴刻度
            int yTicks = 5;
            for (int i = 0; i <= yTicks; i++) {
                int y = getHeight() - padding - 30 - (i * chartHeight / yTicks);
                g2d.setColor(textColor);
                g2d.drawString(String.format("%.1fh", maxValue * i / yTicks / 60.0), 5, y + 5);

                g2d.setColor(new Color(220, 220, 220));
                g2d.drawLine(padding, y, getWidth() - padding, y);
            }

            // 绘制柱状图
            int barWidth = chartWidth / (dates.size() * 2);

            for (int i = 0; i < dates.size(); i++) {
                String date = dates.get(i);
                double dayTotal = dailyTotalTime.getOrDefault(date, 0.0);

                int x = padding + (i * chartWidth / dates.size()) + barWidth / 2;
                int barHeight = (int) (dayTotal / maxValue * chartHeight);
                int y = getHeight() - padding - 30 - barHeight;

                // 绘制总时长柱子
                g2d.setColor(new Color(200, 200, 200));
                g2d.fillRect(x, y, barWidth, barHeight);

                // 获取该日期的标签数据
                Map<String, Double> labelData = dailyLabelData.get(date);
                if (labelData != null && !labelData.isEmpty()) {
                    // 绘制各标签的堆叠柱子
                    int labelY = y;
                    int labelIndex = 0;
                    for (Map.Entry<String, Double> labelEntry : labelData.entrySet()) {
                        double labelValue = labelEntry.getValue();
                        int labelHeight = (int) (labelValue / maxValue * chartHeight);

                        g2d.setColor(PieChartPanel.getColorForIndex(labelIndex));
                        g2d.fillRect(x, labelY, barWidth, labelHeight);

                        labelY += labelHeight;
                        labelIndex++;
                    }
                }

                // 绘制X轴标签
                g2d.setColor(textColor);
                g2d.drawString(date, x + barWidth / 2 - 15, getHeight() - padding - 10);

                // 在柱子顶部显示总时长
                if (dayTotal > 0) {
                    g2d.drawString(String.format("%.1fh", dayTotal / 60.0), 
                                 x + barWidth / 2 - 15, y - 5);
                }
            }

            // 添加标题
            g2d.setColor(textColor);
            g2d.setFont(new Font("SimHei", Font.BOLD, 16));
            g2d.drawString("最近30天每日学习时长及标签占比", getWidth() / 2 - 120, 30);

            // 添加图例
            g2d.setFont(new Font("SimHei", Font.PLAIN, 12));
            int legendX = getWidth() - legendWidth + 20; // 使用预留的图例空间
            int legendY = padding + 30;

            // 获取所有标签
            Set<String> allLabels = new HashSet<>();
            for (Map<String, Double> labelData : dailyLabelData.values()) {
                allLabels.addAll(labelData.keySet());
            }

            // 绘制图例标题
            g2d.setColor(textColor);
            g2d.drawString("标签图例:", legendX, legendY - 10);

            // 绘制图例
            int labelIndex = 0;
            int maxLabelsToShow = Math.min(allLabels.size(), 10); // 最多显示10个标签
            for (String label : allLabels) {
                if (labelIndex >= maxLabelsToShow) break;

                g2d.setColor(PieChartPanel.getColorForIndex(labelIndex));
                g2d.fillRect(legendX, legendY + labelIndex * 25, 15, 15);

                g2d.setColor(textColor);
                String displayLabel = label.length() > 15 ? label.substring(0, 15) + "..." : label;
                g2d.drawString(displayLabel, legendX + 20, legendY + labelIndex * 25 + 12);

                labelIndex++;
            }

            // 如果标签太多，显示提示
            if (allLabels.size() > maxLabelsToShow) {
                g2d.setColor(textColor);
                g2d.drawString("... 还有 " + (allLabels.size() - maxLabelsToShow) + " 个标签", 
                              legendX, legendY + maxLabelsToShow * 25 + 15);
            }

            g2d.dispose();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Main app = new Main();
            app.setTheme(app.currentTheme);
            app.setVisible(true);
        });
    }
}
