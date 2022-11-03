package walterjr.robot;

import walterjr.script.GenerateData;

import java.awt.*;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.StringSelection;
import java.awt.datatransfer.UnsupportedFlavorException;
import java.awt.event.KeyEvent;
import java.io.IOException;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static java.awt.event.KeyEvent.*;
import static walterjr.script.Util.getFileContentAsString;

public class OcaScraper {
    public static Robot ROBOT;
    public static final int SHORT = 90;
    public static final int MEDIUM = 400;
    public static final int LONG = 500;
    public static final int XLONG = 1000;
    public static final String SCRIPT_LOCATION = "oca/min.js";

    static {
        try {
            ROBOT = new Robot();
        } catch (AWTException e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        execute();
    }

    private static void execute() {
        List<PageDetail> links = getData("links2.txt");
        visitAll(links);
    }

    public static List<PageDetail> getData(String filename) {
        List<PageDetail> data = new ArrayList<>();

        URL resource = GenerateData.class.getClassLoader().getResource(filename);
        // null check
        if (resource == null) {
            System.out.println("File not found");
            throw new RuntimeException();
        }
        try (Stream<String> stream = Files.lines(Path.of(resource.toURI()))) {
            List<String> lines = stream.collect(Collectors.toList());
            lines.forEach(l -> {
                if (l.startsWith("#")) {
                    return;
                }
                String[] strings = l.split(",");
                data.add(new PageDetail(Integer.parseInt(strings[1]), Integer.parseInt(strings[2]), strings[0]));
            });
        } catch (IOException | URISyntaxException e) {
            e.printStackTrace();
        }
        return data;
    }

    private static void visitAll(List<PageDetail> detail) {
        detail.forEach(OcaScraper::visit);
    }

    private static void visit(PageDetail detail) {
        System.out.printf("%s: start %s\n", LocalDateTime.now(), detail.url);
        openInBrowser(detail);
        System.out.printf("%s: finish\n", LocalDateTime.now());
    }

    private static void openInBrowser(PageDetail detail) {
        launchBrowser(detail.url);

        // wait for site to load. 5 sec is not sufficient during rush hour
        wait(7000);
        doScrape(detail);
    }

    private static void launchBrowser(String link) {
        try {
            Runtime.getRuntime().exec("C:\\Program Files\\Mozilla Firefox\\firefox.exe " + link);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static void doScrape(PageDetail detail) {
        reveal();

        // setup javascript
        executeScript(getFileContentAsString(SCRIPT_LOCATION));

        wait(MEDIUM);
        doShortcut(AltTab);
        // go to top

        wait(SHORT);
        clickPosition(new Point(300, 400));

        // move to home position
        wait(SHORT);
        doShortcut(CtrlHome);
        wait(SHORT);
        performKeyboardShortcut(VK_HOME);
        wait(SHORT);

        for (int i = 0; i < detail.rowCount; i++) {
            scrapeRow(detail);
            // go to first column of next row
            wait(SHORT);
            performKeyboardShortcut(VK_DOWN);
            wait(SHORT);
            performKeyboardShortcut(VK_HOME);
            wait(SHORT);
            performKeyboardShortcut(VK_HOME);
        }
    }

    /**
     * scrape a row. require the pointer to be in the first column
     */
    private static void scrapeRow(PageDetail detail) {

        for (int i = 0; i < detail.colCount; i++) {
            wait(MEDIUM);

            if (i >= 6 && i < detail.colCount - 1) {
                // catching answers (A,B,...)
                executeScript(String.format("data.answers['%s'] = readFormulaBar();",
                        Character.toString(65 + i - 6))
                );
            } else if (i == detail.colCount - 1) {
                executeScript(String.format("data.%s = readFormulaBar();",
                        "explanation")
                );
            } else {
                // metadata
                executeScript(String.format("data.%s = readFormulaBar();",
                        Util.LIST_COLS.get(i))
                );
            }
            // alt tab back to browser and move to next cell
            doShortcut(AltTab);
            wait(MEDIUM);
            performKeyboardShortcut(VK_RIGHT);
        }
        executeScript("console.log(data);datas.push(structuredClone(data));sendData(data);data = {answers:{}}");
        wait(MEDIUM);
        // alt tab back to browser
        doShortcut(AltTab);
    }

    /**
     * reveal all html not rendered in the page
     * since microsoft really want their stuff hidden
     */
    private static void reveal() {

        int x = 300, y = 400;
        clickPosition(new Point(x, y));

        wait(SHORT);
        // send control shift c inspect elements
        doShortcut(CtrlShiftC);

        // move around a bit so the office's js renders out html
        for (int i = 0; i < 2; i++) {
            wait(MEDIUM);
            ROBOT.mouseMove(x + i * 5, y);
        }

        wait(MEDIUM);
        performMouse(BUTTON1_DOWN_MASK);

        // click back to the excel
        wait(MEDIUM);
        ROBOT.mouseMove(x, y + 150);
        performMouse(BUTTON1_DOWN_MASK);
    }

    private static int countRows() {
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();

        doShortcut(CtrlEnd);
        wait(MEDIUM);
        performKeyboardShortcut(VK_HOME);
        wait(MEDIUM);
        performKeyboardShortcut(VK_HOME);
        wait(MEDIUM);

        executeScript("setClipboard();");

        clickPosition(new Point(
                (int) screenSize.getWidth() / 2,
                (int) screenSize.getHeight() / 2));
        wait(MEDIUM);

        String val = getClipboardContent();
        return Integer.parseInt(val.trim());
    }

    private static String getClipboardContent() {
        try {
            return (String) Toolkit
                    .getDefaultToolkit()
                    .getSystemClipboard()
                    .getData(DataFlavor.stringFlavor);
        } catch (UnsupportedFlavorException | IOException e) {
            e.printStackTrace();
        }
        return "";
    }

    private static void performKeyboardShortcut(int... keys) {
        for (int i = 0; i < keys.length; i++) {
            wait(SHORT);
            ROBOT.keyPress(keys[i]);
        }
        for (int i = keys.length - 1; i >= 0; i--) {
            wait(SHORT);
            ROBOT.keyRelease(keys[i]);
        }
    }

    private static void performMouse(int button) {
        ROBOT.mousePress(button);
        ROBOT.mouseRelease(button);
    }

    public static void wait(int ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    private static void doShortcut(int alias) {
        switch (alias) {
            case CtrlShiftK:
                performKeyboardShortcut(VK_CONTROL, VK_SHIFT, VK_K);
                break;
            case CtrlShiftC:
                performKeyboardShortcut(VK_CONTROL, VK_SHIFT, VK_C);
                break;
            case CtrlV:
                performKeyboardShortcut(VK_CONTROL, VK_V);
                break;
            case AltTab:
                performKeyboardShortcut(VK_ALT, VK_TAB);
                break;
            case CtrlEnd:
                performKeyboardShortcut(VK_CONTROL, VK_END);
                break;
            case CtrlHome:
                performKeyboardShortcut(VK_CONTROL, VK_HOME);
                break;
            case CtrlPgDown:
                performKeyboardShortcut(VK_CONTROL, VK_PAGE_DOWN);
                break;
            default:
                throw new RuntimeException("No shortcut available");
        }
    }

    public static final int CtrlShiftK = 0;
    public static final int CtrlV = 1;
    public static final int CtrlShiftC = 2;
    public static final int AltTab = 3;
    public static final int CtrlEnd = 4;
    public static final int CtrlHome = 5;
    public static final int CtrlPgDown = 6;


    private static void executeScript(String script) {
        pasteIntoConsole(script);
        wait(SHORT);
        performKeyboardShortcut(VK_CONTROL, VK_ENTER);
    }

    /**
     * open and paste text into console
     *
     * @param script text to paste into console
     */
    private static void pasteIntoConsole(String script) {
        doShortcut(CtrlShiftK);
        wait(SHORT);
        sendText(script);
    }

    /**
     * load text into clipboard and paste using ctrl v
     *
     * @param text text content
     */
    private static void sendText(String text) {
        Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
        // clear clipboard
        clipboard.setContents(new StringSelection(""), null);

        StringSelection stringSelection = new StringSelection(text);
        clipboard.setContents(stringSelection, stringSelection);
        performKeyboardShortcut(VK_CONTROL, KeyEvent.VK_V);
    }

    private static Point getCurrentMousePosition() {
        return MouseInfo.getPointerInfo().getLocation();
    }

    private static void clickPosition(Point loc) {
        ROBOT.mouseMove(loc.x, loc.y);
        performMouse(BUTTON1_DOWN_MASK);
    }

    private static void focusBack(Point loc) {
        ROBOT.mouseMove(loc.x, loc.y);
        performMouse(BUTTON1_DOWN_MASK);
    }
}

class PageDetail {
    public int rowCount;
    public int colCount;
    public String url;

    public PageDetail(int rowCount, int colCount, String url) {
        this.rowCount = rowCount;
        this.colCount = colCount;
        this.url = url;
    }

    @Override
    public String toString() {
        return "PageDetail{" +
                "rowCount=" + rowCount +
                ", colCount=" + colCount +
                ", url='" + url + '\'' +
                '}';
    }
}
