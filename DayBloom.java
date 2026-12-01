import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.*;

public class DayBloom extends JFrame {
    private final Color NAVY = new Color(32, 38, 62);
    private final Color WHITE = Color.WHITE;
    private final Color BG = new Color(247, 249, 253);
    private final Color MUTED = new Color(108, 116, 138);
    private final Color PURPLE = new Color(133, 82, 196);
    private final Color BLUE = new Color(55, 125, 240);
    private final Color TEAL = new Color(24, 166, 153);
    private final Color CORAL = new Color(239, 103, 91);
    private final Color YELLOW = new Color(245, 181, 48);
    private final Color GREEN = new Color(55, 170, 96);

    private final ArrayList<Task> tasks = new ArrayList<>();
    private final HashMap<LocalDate, ArrayList<String>> events = new HashMap<>();
    private final HashMap<String, Color> categoryColors = new HashMap<>();
    private JPanel mainPanel;
    private JLabel greetingLabel;
    private JLabel dateLabel;
    private int monthOffset = 0;
    private javax.swing.Timer animationTimer;
    private float hue = 0.55f;

    private static final String DATA_FILE = "daybloom_data.dat";

    static class Task implements Serializable {
        String name, time, category;
        boolean done;
        Task(String name, String time, String category) {
            this.name = name; this.time = time; this.category = category; this.done = false;
        }
    }

    public DayBloom() {
        setTitle("DayBloom - Student Life Planner");
        setSize(1180, 760);
        setMinimumSize(new Dimension(980, 650));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(BG);

        categoryColors.put("Study", BLUE);
        categoryColors.put("Health", TEAL);
        categoryColors.put("Personal", PURPLE);
        categoryColors.put("Important", CORAL);
        categoryColors.put("Fun", YELLOW);

        loadData();
        if (tasks.isEmpty()) addStarterTasks();

        add(createHeader(), BorderLayout.NORTH);
        add(createSidebar(), BorderLayout.WEST);
        mainPanel = new JPanel(new BorderLayout());
        mainPanel.setOpaque(false);
        add(mainPanel, BorderLayout.CENTER);

        showHome();
        startHeaderAnimation();
        setVisible(true);
    }

    private void addStarterTasks() {
        tasks.add(new Task("Review lecture notes", "09:00", "Study"));
        tasks.add(new Task("Complete project work", "11:30", "Important"));
        tasks.add(new Task("Take a short break", "14:00", "Health"));
        tasks.add(new Task("Read for 20 minutes", "18:00", "Personal"));
    }

    private JPanel createHeader() {
        GradientPanel header = new GradientPanel(new Color(37, 48, 82), new Color(92, 58, 151));
        header.setLayout(new BorderLayout());
        header.setBorder(new EmptyBorder(16, 25, 16, 25));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        left.setOpaque(false);
        JLabel logo = new JLabel("🌸 DayBloom");
        logo.setForeground(Color.WHITE);
        logo.setFont(new Font("SansSerif", Font.BOLD, 27));
        greetingLabel = new JLabel("  |  Make today count");
        greetingLabel.setForeground(new Color(225, 230, 245));
        greetingLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        left.add(logo); left.add(greetingLabel);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        right.setOpaque(false);
        dateLabel = new JLabel(LocalDate.now().format(DateTimeFormatter.ofPattern("EEE, dd MMM yyyy")));
        dateLabel.setForeground(Color.WHITE);
        dateLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        JButton save = headerButton("💾 Save");
        save.addActionListener(e -> { saveData(); toast("DayBloom saved successfully", TEAL); });
        right.add(dateLabel); right.add(save);

        header.add(left, BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);
        return header;
    }

    private JButton headerButton(String text) {
        JButton b = new JButton(text);
        b.setForeground(Color.WHITE);
        b.setBackground(new Color(255,255,255,45));
        b.setOpaque(true);
        b.setFocusPainted(false);
        b.setBorder(new LineBorder(new Color(255,255,255,80), 1, true));
        b.setFont(new Font("SansSerif", Font.BOLD, 12));
        return b;
    }

    private JPanel createSidebar() {
        JPanel side = new JPanel();
        side.setPreferredSize(new Dimension(215, 0));
        side.setBackground(NAVY);
        side.setBorder(new EmptyBorder(22, 14, 22, 14));
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));

        JLabel section = new JLabel("  MY DAY");
        section.setForeground(new Color(150, 160, 190));
        section.setFont(new Font("SansSerif", Font.BOLD, 11));
        side.add(section);
        side.add(Box.createVerticalStrut(12));

        side.add(navButton("🏠  Home", this::showHome, PURPLE));
        side.add(navButton("🗓  Schedule", this::showSchedule, BLUE));
        side.add(navButton("📅  Calendar", this::showCalendar, CORAL));
        side.add(navButton("💚  Health", this::showHealth, TEAL));
        side.add(Box.createVerticalStrut(18));

        JLabel section2 = new JLabel("  TOOLS");
        section2.setForeground(new Color(150, 160, 190));
        section2.setFont(new Font("SansSerif", Font.BOLD, 11));
        side.add(section2);
        side.add(Box.createVerticalStrut(12));
        side.add(navButton("➕  Quick Task", () -> quickTaskDialog(), YELLOW));
        side.add(navButton("🎨  Color Theme", () -> themeDialog(), CORAL));

        side.add(Box.createVerticalGlue());
        JLabel quote = new JLabel("<html><div style='text-align:center'>Small steps.<br>Big dreams.<br><br>🌈 Keep blooming.</div></html>");
        quote.setAlignmentX(Component.CENTER_ALIGNMENT);
        quote.setForeground(new Color(185, 190, 215));
        quote.setFont(new Font("SansSerif", Font.PLAIN, 12));
        side.add(quote);
        return side;
    }

    private JButton navButton(String text, Runnable action, Color accent) {
        JButton b = new JButton(text);
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        b.setPreferredSize(new Dimension(185, 44));
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setForeground(new Color(230, 234, 245));
        b.setBackground(NAVY);
        b.setBorder(new EmptyBorder(10, 13, 10, 10));
        b.setFocusPainted(false);
        b.setFont(new Font("SansSerif", Font.BOLD, 13));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addActionListener(e -> action.run());
        b.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { b.setBackground(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 55)); b.setForeground(Color.WHITE); }
            public void mouseExited(MouseEvent e) { b.setBackground(NAVY); b.setForeground(new Color(230, 234, 245)); }
        });
        return b;
    }

    private JPanel page(String title, String subtitle, Color accent) {
        mainPanel.removeAll();
        JPanel page = new JPanel(new BorderLayout(16, 16));
        page.setOpaque(false);
        page.setBorder(new EmptyBorder(24, 28, 24, 28));

        JPanel heading = new JPanel(new BorderLayout());
        heading.setOpaque(false);
        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        JLabel h = new JLabel(title);
        h.setFont(new Font("SansSerif", Font.BOLD, 30));
        h.setForeground(NAVY);
        JLabel s = new JLabel(subtitle);
        s.setFont(new Font("SansSerif", Font.PLAIN, 14));
        s.setForeground(MUTED);
        titles.add(h); titles.add(Box.createVerticalStrut(5)); titles.add(s);
        heading.add(titles, BorderLayout.WEST);
        JPanel accentBar = new JPanel();
        accentBar.setPreferredSize(new Dimension(8, 58));
        accentBar.setBackground(accent);
        heading.add(accentBar, BorderLayout.EAST);
        page.add(heading, BorderLayout.NORTH);

        mainPanel.add(page, BorderLayout.CENTER);
        mainPanel.revalidate(); mainPanel.repaint();
        return page;
    }

    private RoundedPanel card(Color color) {
        RoundedPanel p = new RoundedPanel(20, color);
        p.setBorder(new EmptyBorder(18, 20, 18, 20));
        return p;
    }

    private JLabel label(String text, int size, Color color, boolean bold) {
        JLabel l = new JLabel(text);
        l.setForeground(color);
        l.setFont(new Font("SansSerif", bold ? Font.BOLD : Font.PLAIN, size));
        return l;
    }

    private JButton actionButton(String text, Color color, Runnable action) {
        JButton b = new JButton(text);
        b.setBackground(color); b.setForeground(Color.WHITE); b.setOpaque(true);
        b.setFocusPainted(false); b.setBorder(new EmptyBorder(11, 17, 11, 17));
        b.setFont(new Font("SansSerif", Font.BOLD, 12));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addActionListener(e -> action.run());
        b.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { b.setBackground(color.brighter()); }
            public void mouseExited(MouseEvent e) { b.setBackground(color); }
        });
        return b;
    }

    private void showHome() {
        JPanel page = page("Your Day at a Glance 🌈", "A colorful overview of your student life.", PURPLE);
        JPanel body = new JPanel(); body.setOpaque(false); body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));

        int done = completedCount();
        int total = tasks.size();
        int percent = total == 0 ? 0 : done * 100 / total;

        JPanel stats = new JPanel(new GridLayout(1, 4, 12, 12)); stats.setOpaque(false);
        stats.add(statCard("TASKS", String.valueOf(total), BLUE, "📌"));
        stats.add(statCard("DONE", String.valueOf(done), GREEN, "✓"));
        stats.add(statCard("PROGRESS", percent + "%", PURPLE, "⚡"));
        stats.add(statCard("EVENTS", String.valueOf(eventCount()), CORAL, "📅"));
        body.add(stats);
        body.add(Box.createVerticalStrut(18));

        RoundedPanel progress = card(Color.WHITE);
        progress.setLayout(new BoxLayout(progress, BoxLayout.Y_AXIS));
        progress.add(label("Today's Progress", 18, NAVY, true));
        progress.add(Box.createVerticalStrut(12));
        JProgressBar bar = new JProgressBar(0, 100);
        bar.setValue(0); bar.setStringPainted(true); bar.setString(percent + "%");
        bar.setForeground(PURPLE); bar.setBackground(new Color(232, 235, 242));
        bar.setPreferredSize(new Dimension(500, 25)); bar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 25));
        progress.add(bar);
        progress.add(Box.createVerticalStrut(8));
        progress.add(label(done + " of " + total + " tasks completed", 12, MUTED, false));
        body.add(progress);
        javax.swing.Timer t = new javax.swing.Timer(12, null);
        t.addActionListener(e -> { int v = bar.getValue(); if (v < percent) bar.setValue(v + 1); else t.stop(); });
        t.start();
        body.add(Box.createVerticalStrut(18));

        JPanel lower = new JPanel(new GridLayout(1, 2, 14, 14)); lower.setOpaque(false);
        RoundedPanel quote = card(new Color(255, 246, 210));
        quote.add(label("☀ Today's energy", 18, new Color(130, 90, 15), true));
        quote.add(Box.createVerticalStrut(8));
        quote.add(label("You don't need a perfect day.\nJust a meaningful one.", 14, new Color(120, 105, 70), false));
        RoundedPanel colors = card(new Color(231, 247, 255));
        colors.add(label("🎨 Your DayBloom palette", 18, new Color(38, 100, 130), true));
        colors.add(Box.createVerticalStrut(8));
        JPanel dots = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0)); dots.setOpaque(false);
        Color[] cs = {CORAL, YELLOW, GREEN, TEAL, BLUE, PURPLE};
        for (Color c : cs) { JLabel dot = new JLabel("●"); dot.setFont(new Font("SansSerif", Font.BOLD, 25)); dot.setForeground(c); dots.add(dot); }
        colors.add(dots);
        lower.add(quote); lower.add(colors);
        body.add(lower);
        body.add(Box.createVerticalStrut(18));
        body.add(actionButton("Open Today's Schedule →", PURPLE, this::showSchedule));
        page.add(body, BorderLayout.CENTER);
    }

    private RoundedPanel statCard(String title, String value, Color accent, String icon) {
        RoundedPanel p = card(Color.WHITE); p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.add(label(icon + "  " + title, 11, accent, true));
        p.add(Box.createVerticalStrut(7)); p.add(label(value, 26, NAVY, true));
        return p;
    }

    private void showSchedule() {
        JPanel page = page("Today's Schedule ☀️", "Plan your tasks, categorize them and celebrate progress.", BLUE);
        JPanel body = new JPanel(); body.setOpaque(false); body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));

        RoundedPanel addCard = card(Color.WHITE); addCard.setLayout(new BorderLayout(10, 10));
        JTextField task = new JTextField(); task.setBorder(new LineBorder(new Color(220, 225, 235), 1, true)); task.setPreferredSize(new Dimension(300, 38));
        JTextField time = new JTextField(); time.setBorder(new LineBorder(new Color(220, 225, 235), 1, true)); time.setPreferredSize(new Dimension(100, 38));
        JComboBox<String> category = new JComboBox<>(new String[]{"Study", "Health", "Personal", "Important", "Fun"});
        JButton add = actionButton("+ Add Task", BLUE, () -> { if (!task.getText().trim().isEmpty()) { tasks.add(new Task(task.getText().trim(), time.getText().trim().isEmpty() ? "Anytime" : time.getText().trim(), (String)category.getSelectedItem())); saveData(); showSchedule(); } });
        JPanel fields = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0)); fields.setOpaque(false);
        fields.add(task); fields.add(time); fields.add(category); fields.add(add);
        addCard.add(fields, BorderLayout.CENTER); body.add(addCard); body.add(Box.createVerticalStrut(15));

        RoundedPanel list = card(Color.WHITE); list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        list.add(label("YOUR TASKS", 13, BLUE, true)); list.add(Box.createVerticalStrut(10));
        if (tasks.isEmpty()) list.add(label("No tasks yet. Add something you want to accomplish!", 14, MUTED, false));
        for (int i = 0; i < tasks.size(); i++) {
            final int index = i; Task t = tasks.get(i);
            JPanel row = new JPanel(new BorderLayout(10, 0)); row.setOpaque(false); row.setBorder(new EmptyBorder(6, 0, 6, 0));
            JCheckBox cb = new JCheckBox(t.name); cb.setSelected(t.done); cb.setOpaque(false); cb.setForeground(NAVY); cb.setFont(new Font("SansSerif", Font.PLAIN, 14));
            cb.addActionListener(e -> { tasks.get(index).done = cb.isSelected(); saveData(); if (allDone()) celebrate(); showSchedule(); });
            JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 7, 0)); right.setOpaque(false);
            JLabel timeLabel = label(t.time, 12, MUTED, false);
            JLabel cat = new JLabel(t.category); cat.setForeground(Color.WHITE); cat.setOpaque(true); cat.setBackground(categoryColors.getOrDefault(t.category, PURPLE)); cat.setBorder(new EmptyBorder(4,8,4,8));
            JButton del = new JButton("✕"); del.setForeground(CORAL); del.setFocusPainted(false); del.setBorder(new EmptyBorder(5,8,5,8)); del.setContentAreaFilled(false);
            del.addActionListener(e -> { tasks.remove(index); saveData(); showSchedule(); });
            right.add(cat); right.add(timeLabel); right.add(del);
            row.add(cb, BorderLayout.CENTER); row.add(right, BorderLayout.EAST); list.add(row); list.add(new JSeparator());
        }
        body.add(list); body.add(Box.createVerticalStrut(15));
        JPanel tips = new JPanel(new GridLayout(1, 3, 12, 12)); tips.setOpaque(false);
        tips.add(tip("🔥 Focus", "Start with the most important task.", CORAL));
        tips.add(tip("💧 Health", "Take breaks and drink water.", TEAL));
        tips.add(tip("🎉 Reward", "Celebrate small wins.", YELLOW));
        body.add(tips);
        page.add(body, BorderLayout.CENTER);
    }

    private RoundedPanel tip(String title, String desc, Color accent) {
        RoundedPanel p = card(Color.WHITE); p.add(label(title, 15, accent, true)); p.add(Box.createVerticalStrut(5)); p.add(label(desc, 12, MUTED, false)); return p;
    }

    private void showCalendar() {
        JPanel page = page("Your Calendar 📅", "Add events, deadlines and personal plans.", CORAL);
        JPanel body = new JPanel(new BorderLayout(10, 10)); body.setOpaque(false);
        YearMonth month = YearMonth.now().plusMonths(monthOffset);
        JPanel top = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 5)); top.setOpaque(false);
        JButton prev = new JButton("‹"); JButton next = new JButton("›");
        JLabel name = label(month.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH) + " " + month.getYear(), 20, NAVY, true);
        prev.addActionListener(e -> { monthOffset--; showCalendar(); }); next.addActionListener(e -> { monthOffset++; showCalendar(); });
        top.add(prev); top.add(name); top.add(next); body.add(top, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(0, 7, 7, 7)); grid.setBackground(BG); grid.setBorder(new EmptyBorder(8,8,8,8));
        String[] days = {"MON","TUE","WED","THU","FRI","SAT","SUN"};
        for (String d : days) grid.add(label(d, 11, CORAL, true));
        int first = month.atDay(1).getDayOfWeek().getValue() - 1;
        for (int i=0;i<first;i++) grid.add(new JLabel(""));
        for (int d=1; d<=month.lengthOfMonth(); d++) {
            LocalDate date = month.atDay(d); boolean today = date.equals(LocalDate.now());
            String marker = events.containsKey(date) ? " •" : "";
            JButton b = new JButton(d + marker); b.setFocusPainted(false); b.setBackground(today ? new Color(232, 220, 255) : Color.WHITE); b.setForeground(NAVY); b.setBorder(new LineBorder(today ? PURPLE : new Color(225,228,235), 1, true));
            b.addActionListener(e -> eventDialog(date)); grid.add(b);
        }
        RoundedPanel calendar = card(Color.WHITE); calendar.setLayout(new BorderLayout()); calendar.add(grid, BorderLayout.CENTER);
        body.add(calendar, BorderLayout.CENTER); page.add(body, BorderLayout.CENTER);
    }

    private void eventDialog(LocalDate date) {
        String existing = "";
        if (events.containsKey(date)) existing = "\nExisting: " + String.join(", ", events.get(date));
        String value = JOptionPane.showInputDialog(this, "Event for " + date + existing + "\n\nEnter event name:");
        if (value != null && !value.trim().isEmpty()) { events.computeIfAbsent(date,k->new ArrayList<>()).add(value.trim()); saveData(); }
        showCalendar();
    }

    private void showHealth() {
        JPanel page = page("Health & Wellness 💚", "Build healthy habits alongside your academic goals.", TEAL);
        JPanel body = new JPanel(new GridLayout(2, 2, 15, 15)); body.setOpaque(false);
        body.add(healthCard("👟 STEPS", "Daily movement", "Connect a supported Android health source later.", BLUE));
        body.add(healthCard("💧 WATER", "Hydration", "Remember to drink water regularly.", TEAL));
        body.add(healthCard("🪑 POSTURE", "Study breaks", "Stand and stretch after long sitting.", CORAL));
        body.add(healthCard("🌙 SLEEP", "Rest", "Good sleep supports focus and memory.", PURPLE));
        page.add(body, BorderLayout.CENTER);
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT)); bottom.setOpaque(false);
        bottom.add(actionButton("⌚ Smartwatch Setup", TEAL, () -> JOptionPane.showMessageDialog(this, "The desktop version is prepared for a future Android/Health Connect companion.\nActual watch data syncing requires a supported Android health integration.")));
        page.add(bottom, BorderLayout.SOUTH);
    }

    private RoundedPanel healthCard(String title, String sub, String desc, Color accent) {
        RoundedPanel p = card(Color.WHITE); p.add(label(title, 18, accent, true)); p.add(Box.createVerticalStrut(5)); p.add(label(sub, 13, NAVY, true)); p.add(Box.createVerticalStrut(7)); p.add(label(desc, 12, MUTED, false)); return p;
    }

    private void quickTaskDialog() {
        JPanel p = new JPanel(new GridLayout(0,1,6,6)); JTextField n = new JTextField(); JTextField t = new JTextField(); JComboBox<String> c = new JComboBox<>(new String[]{"Study","Health","Personal","Important","Fun"});
        p.add(new JLabel("Task name:")); p.add(n); p.add(new JLabel("Time:")); p.add(t); p.add(new JLabel("Category:")); p.add(c);
        int result = JOptionPane.showConfirmDialog(this,p,"Quick Task",JOptionPane.OK_CANCEL_OPTION);
        if(result==JOptionPane.OK_OPTION && !n.getText().trim().isEmpty()){tasks.add(new Task(n.getText().trim(),t.getText().trim().isEmpty()?"Anytime":t.getText().trim(),(String)c.getSelectedItem()));saveData();showSchedule();}
    }

    private void themeDialog() {
        String[] themes = {"Rainbow","Ocean","Sunset","Jungle","Berry","Golden"};
        String choice = (String) JOptionPane.showInputDialog(this,"Choose an accent style:","DayBloom Colors",JOptionPane.PLAIN_MESSAGE,null,themes,themes[0]);
        if(choice==null)return;
        Color accent=switch(choice){case "Ocean"->BLUE;case "Sunset"->CORAL;case "Jungle"->TEAL;case "Berry"->PURPLE;case "Golden"->YELLOW;default->new Color(120,90,210);};
        toast(choice + " theme selected • accent changed to " + colorName(accent),accent);
    }

    private String colorName(Color c){ if(c.equals(BLUE))return"blue";if(c.equals(CORAL))return"coral";if(c.equals(TEAL))return"teal";if(c.equals(PURPLE))return"purple";return"gold"; }

    private int completedCount(){int n=0;for(Task t:tasks)if(t.done)n++;return n;}
    private int eventCount(){int n=0;for(ArrayList<String> e:events.values())n+=e.size();return n;}
    private boolean allDone(){return !tasks.isEmpty()&&completedCount()==tasks.size();}

    private void celebrate(){
        JOptionPane.showMessageDialog(this,"🎉 Amazing!\nAll your tasks are completed!\n\n🌈 You bloomed today! 🌸","DayBloom Celebration",JOptionPane.INFORMATION_MESSAGE);
    }

    private void toast(String message, Color color){
        final JWindow w=new JWindow(this); JPanel p=new JPanel(new BorderLayout());p.setBackground(color);p.setBorder(new EmptyBorder(10,18,10,18));JLabel l=label(message,12,Color.WHITE,true);p.add(l);w.add(p);w.pack();Point pt=getLocationOnScreen();w.setLocation(pt.x+getWidth()-w.getWidth()-25,pt.y+getHeight()-w.getHeight()-25);w.setAlwaysOnTop(true);w.setVisible(true);javax.swing.Timer t=new javax.swing.Timer(1800,e->w.dispose());t.setRepeats(false);t.start();
    }

    private void startHeaderAnimation(){
        animationTimer=new javax.swing.Timer(70,e->{
            hue+=0.002f;if(hue>1)hue=0;
            // Refresh only the decorative header background, keeping the interface responsive.
            Component c=getContentPane().getComponent(0);
            if(c instanceof GradientPanel gp){gp.setAnimatedHue(hue);gp.repaint();}
        });
        animationTimer.start();
    }

    private void saveData(){
        try(ObjectOutputStream out=new ObjectOutputStream(new FileOutputStream(DATA_FILE))){out.writeObject(tasks);out.writeObject(events);}catch(Exception ignored){}
    }

    @SuppressWarnings("unchecked")
    private void loadData(){
        File f=new File(DATA_FILE); if(!f.exists())return;
        try(ObjectInputStream in=new ObjectInputStream(new FileInputStream(f))){tasks.addAll((ArrayList<Task>)in.readObject());events.putAll((HashMap<LocalDate,ArrayList<String>>)in.readObject());}catch(Exception ignored){}
    }

    @Override public void dispose(){saveData();if(animationTimer!=null)animationTimer.stop();super.dispose();}

    public static void main(String[] args){SwingUtilities.invokeLater(DayBloom::new);}

    static class RoundedPanel extends JPanel {
        private final int radius; private final Color bg;
        RoundedPanel(int radius, Color bg){this.radius=radius;this.bg=bg;setOpaque(false);}
        protected void paintComponent(Graphics g){Graphics2D g2=(Graphics2D)g.create();g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);g2.setColor(bg);g2.fillRoundRect(0,0,getWidth(),getHeight(),radius,radius);g2.dispose();super.paintComponent(g);}
    }

    static class GradientPanel extends JPanel {
        private Color a,b; private float hue=0.55f;
        GradientPanel(Color a,Color b){this.a=a;this.b=b;setOpaque(false);}
        void setAnimatedHue(float h){hue=h;}
        protected void paintComponent(Graphics g){Graphics2D g2=(Graphics2D)g.create();g2.setRenderingHint(RenderingHints.KEY_RENDERING,RenderingHints.VALUE_RENDER_QUALITY);Color c1=Color.getHSBColor(hue,0.58f,0.55f);Color c2=Color.getHSBColor((hue+0.16f)%1f,0.62f,0.68f);g2.setPaint(new GradientPaint(0,0,c1,getWidth(),getHeight(),c2));g2.fillRect(0,0,getWidth(),getHeight());g2.dispose();super.paintComponent(g);}
    }
}
