package com.withwind.Stars;

import java.awt.BorderLayout;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.BufferedInputStream;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileWriter;
import java.io.IOError;
import java.io.IOException;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.nio.charset.Charset;
import java.time.LocalDateTime;
import java.util.Scanner;
import java.util.SortedMap;
import java.util.logging.Logger;
import java.util.prefs.Preferences;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.Timer;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import javax.swing.border.EtchedBorder;

import com.withwind.utils.BinaryFileIO;
import com.withwind.utils.List;


/**
 * A swing application.
 * You can create its instance with the file path.
 * It use Default LookAndFeel.
 * StateTip will show now OS name,file length(if file exists),the file path,encoding.
 * Override toString() to show now OS name,file length(if file exists),the file path,encoding.
 * 
 * @author YuLiWind
 * @version 1.6
 * @see javax.swing
 * @see java.io
 * */
@com.withwind.Stars.Stars.ByWithWind
public final class Stars extends Object {
	//The IO will use.
	private File file;
	private static final Preferences preferences = Preferences.systemNodeForPackage(Stars.class);
	private static final Logger errlog = Logger.getLogger("com.withwind.Stars.Stars");
	//The Frame
	private JFrame stars = new JFrame("Stars");
	//The MenuBar
	private JMenuBar menu = new JMenuBar();
	private Charset encoding = Charset.forName("GBK");
	//FileMenu
	private JMenu filemenu;
	private JMenuItem newmenu;
	private JMenuItem openmenu;
	private JMenuItem savemenu;
	private JMenuItem saveasmenu;
	private JMenuItem exitmenu;
	//EditMenu
	private JMenu editmenu;
	private JMenuItem undomenu;
	private JMenuItem cutmenu;
	private JMenuItem copymenu;
	private JMenuItem pastemenu;
	private JMenuItem sreachmenu;
	private JMenuItem replacemenu;
	private JMenuItem allmenu;
	private JMenuItem datemenu;
	//EncodingMenu
	private JMenu encodingmenu;
	private JMenuItem GBKmenu;
	private JMenuItem Unicodemenu;
	private JMenuItem UTF_8menu;
	private JMenuItem ACSIImenu;
	private JMenuItem aboutencodingmenu;
	//FormatMenu
	private JMenu formatmenu;
	private JMenuItem automenu;
	private JMenuItem fontmenu;
	//ViewMenu
	private JMenu viewmenu;
	private JMenuItem statemenu;
	//ModeMenu
	private JMenu modemenu;
	private JMenuItem javamenu;
	private JMenuItem nativemenu;
	//AboutMenu
	private JMenu aboutmenu;
	private JMenuItem helpmenu;
	private JMenuItem About;
	//In TextArea PopupMenu
	private JPopupMenu texteditmenu;
	private JMenuItem undo2;
	private JMenuItem cut2;
	private JMenuItem copy2;
	private JMenuItem paste2;
	private JMenuItem all2;
	private JMenuItem date2;

	//TextArea in ScrollPane
	private JTextArea Text;
	private JScrollPane ScrollPane;
	//State show at Label
	private JLabel staus;
	//FileChooser
	private JFileChooser getfile;
	//FontChooser
	private MQFontChooser choosefont;
	//Now OS.Name
	private String osname = System.getProperty("os.name");
	//StateMenu is visible
	private boolean state = false;
	//A SerachTask will submit to EDT thread.
	private Runnable searchtask;

	//Parse now Flag.
	private enum Flag {
		New, Opened, Saved, Changed
	}

	private enum Mode {
		Native, Java
	}

	private Mode mode = Mode.Java;

	private Flag now = Flag.New;

	//The Frame x,y,width.higth
	private int x = 300;
	private int y = 300;
	private int width = 600;
	private int height = 420;

	//serialVersionUID
	private static final long serialVersionUID = 'Y';

	//A size.
	private static final int _1MB = 1024 * 1024;

	//
	private static Stars instance;
	
	//toString return
	private String message;

	static{
		errlog.info(System.getProperty("java.library.path"));
	}
	
	/**
	 * 
	 * */
	{
		try {
			UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
			init();
			initSreachTask();
			System.loadLibrary("Stars");
		} catch (UnsatisfiedLinkError e) {
			JOptionPane.showMessageDialog(stars, 
					"\u7f3a\u5c11\u52a8\u6001\u94fe\u63a5\u5e93Stars,"
					+ "\u65e0\u6cd5\u4f7f\u7528\u672c\u5730\u65b9\u6cd5.");
			nativemenu.setEnabled(false);
			errlog.info(e.toString());
		} catch (ClassNotFoundException 
				| InstantiationException
				| IllegalAccessException
				| UnsupportedLookAndFeelException e) {
			errlog.finest(e.toString());
		}
	}

	/**
	 * The constructor with none param will create a new Stars. 
	 *@author YuLiWind
	 *	 */
	public Stars() {}

	/**
	 * The constructor with one param will create a new Stars opened file.
	 * @param filepath The path's file will open after window show.
	 * @author WithWind
	 */
	public Stars(String filepath) {
		file = new File(filepath);
		if (file.exists() && file.canRead())
			non_openfile();
		else
			file = null;
	}


	private void init() {
		SwingUtilities.invokeLater(() -> {
			/* ---------Create the UI.--------- */
			filemenu = new JMenu("\u6587\u4EF6&F");
			newmenu = filemenu.add("\u65B0\u5EFA&N");
			openmenu = filemenu.add("\u6253\u5F00&O");
			savemenu = filemenu.add("\u4FDD\u5B58&S");
			saveasmenu = filemenu.add("\u53E6\u5B58\u4E3A&P");
			filemenu.addSeparator();
			exitmenu = filemenu.add("\u9000\u51FA&E");
			menu.add(filemenu);

			editmenu = new JMenu("\u7F16\u8F91&E");
			undomenu = editmenu.add("\u64A4\u9500&Z");
			editmenu.addSeparator();
			cutmenu = editmenu.add("\u526A\u5207&X");
			copymenu = editmenu.add("\u590D\u5236&C");
			pastemenu = editmenu.add("\u7C98\u8D34&V");
			editmenu.addSeparator();
			sreachmenu = editmenu.add("\u641c\u7d22&S");
			replacemenu = editmenu.add("\u66ff\u6362&R");
			editmenu.addSeparator();
			allmenu = editmenu.add("\u5168\u9009&A");
			datemenu = editmenu.add("\u65F6\u95F4&D");
			menu.add(editmenu);

			texteditmenu = new JPopupMenu();
			undo2 = texteditmenu.add("\u64A4\u9500&Z");
			texteditmenu.addSeparator();
			cut2 = texteditmenu.add("\u526A\u5207&X");
			copy2 = texteditmenu.add("\u590D\u5236&C");
			paste2 = texteditmenu.add("\u7C98\u8D34&V");
			texteditmenu.addSeparator();
			all2 = texteditmenu.add("\u5168\u9009&A");
			date2 = texteditmenu.add("\u65F6\u95F4&D");

			encodingmenu = new JMenu("\u7F16\u7801&F");
			GBKmenu = encodingmenu.add("GBK&G");
			Unicodemenu = encodingmenu.add("Unicode&U");
			UTF_8menu = encodingmenu.add("UTF-8&8");
			ACSIImenu = encodingmenu.add("ACSII&A");
			encodingmenu.addSeparator();
			aboutencodingmenu = encodingmenu.add("\u5173\u4E8E\u7F16\u7801");
			menu.add(encodingmenu);

			formatmenu = new JMenu("\u683C\u5F0F&F");
			automenu = formatmenu.add("\u81EA\u52A8\u6362\u884C&A");
			fontmenu = formatmenu.add("\u5B57\u4F53&F");
			menu.add(formatmenu);

			viewmenu = new JMenu("\u67E5\u770B&V");
			statemenu = viewmenu.add("\u72B6\u6001&S");
			menu.add(viewmenu);

			modemenu = new JMenu("\u66ff\u6362&M");
			javamenu = modemenu.add("Java");
			nativemenu = modemenu.add("\u672c\u5730\u65b9\u6cd5(C/C++)");
			menu.add(modemenu);

			aboutmenu = new JMenu("\u5173\u4E8E&A");
			helpmenu = aboutmenu.add("\u5E2E\u52A9&H");
			About = aboutmenu.add("\u5173\u4E8EStars");
			menu.add(aboutmenu);

			aboutmenu.setToolTipText("You find an egg :).");



			stars.setJMenuBar(menu);


			if (file != null)
				non_openfile();
			Text = new JTextArea();
			ScrollPane = new JScrollPane(Text);
			getfile = new JFileChooser();
			stars.add(ScrollPane, BorderLayout.CENTER);
			staus = new JLabel("", SwingConstants.RIGHT);

			Text.setToolTipText("Try right click to show popupmenu.");

			if(file != null)
				message = osname + " | " + "File Size(bytes):" + file.length() + 
				" | " + (file.getAbsolutePath()) + " | " + encoding.toString();
			message = osname + " | " + "File Size(bytes):" + 0 + 
					" | new | " + encoding.toString();

			loadini();
			
			stars.setBounds(x, y, width, height);
			stars.setVisible(true);
			stars.setIconImage(new ImageIcon(this.getClass().getResource("YYDS.jpg")).getImage());

			stars.addWindowListener(new WindowAdapter() {
				@Override
				public void windowClosing(WindowEvent e) {
					closingdo();
				}
			});


			Text.addKeyListener(new KeyAdapter() {
				@Override
				public void keyPressed(KeyEvent e) {
					if (e.getKeyCode() == KeyEvent.VK_ENTER ||
						e.getKeyCode() == KeyEvent.VK_ALT ||
						e.getKeyCode() == KeyEvent.VK_SHIFT ||
						e.getKeyCode() == KeyEvent.VK_TAB ||
						e.getKeyCode() == KeyEvent.VK_SPACE ||
						e.getKeyCode() == KeyEvent.VK_CAPS_LOCK ||
						e.getKeyCode() == KeyEvent.VK_CONTROL)
						return;
					else if (now != Flag.New && file != null) {
						stars.setTitle("*" + file.getAbsolutePath());
						now = Flag.Changed;
					} else if (now == Flag.New)
						now = Flag.Changed;
				}
			});

			Text.addMouseListener(new MouseAdapter() {
				@Override
				public void mouseReleased(MouseEvent e) {
					if(e.isMetaDown())
						texteditmenu.show(Text, e.getX(), e.getY());
				}
			});


			newmenu.addActionListener(event -> newfile());
			openmenu.addActionListener(event -> openfile());
			savemenu.addActionListener(event -> savefile());
			saveasmenu.addActionListener(event -> saveasfile());
			exitmenu.addActionListener(event -> System.exit(0));

			newmenu.setAccelerator(KeyStroke.getKeyStroke("ctrl N"));
			openmenu.setAccelerator(KeyStroke.getKeyStroke("ctrl O"));
			savemenu.setAccelerator(KeyStroke.getKeyStroke("ctrl S"));
			saveasmenu.setAccelerator(KeyStroke.getKeyStroke("ctrl P"));
			exitmenu.setAccelerator(KeyStroke.getKeyStroke("ctrl E"));

			cutmenu.addActionListener(event -> Text.cut());
			copymenu.addActionListener(event -> Text.copy());
			pastemenu.addActionListener(event -> Text.paste());
			allmenu.addActionListener(event -> Text.selectAll());
			sreachmenu.addActionListener(event -> Search());
			replacemenu.addActionListener(event -> Search());
			datemenu.addActionListener(event -> Text.setText(Text.getText() + LocalDateTime.now().toString()));

			cutmenu.setAccelerator(KeyStroke.getKeyStroke("crtl X"));
			undomenu.setAccelerator(KeyStroke.getKeyStroke("ctrl Z"));
			copymenu.setAccelerator(KeyStroke.getKeyStroke("ctrl C"));
			pastemenu.setAccelerator(KeyStroke.getKeyStroke("ctrl V"));
			allmenu.setAccelerator(KeyStroke.getKeyStroke("ctrl A"));

			cut2.addActionListener(event -> Text.cut());
			copy2.addActionListener(event -> Text.copy());
			paste2.addActionListener(event -> Text.paste());
			all2.addActionListener(event -> Text.selectAll());
			date2.addActionListener(event -> Text.setText(Text.getText() + LocalDateTime.now().toString()));

			GBKmenu.addActionListener(event -> encoding = Charset.forName("GBK"));
			Unicodemenu.addActionListener(event -> encoding = Charset.forName("Unicode"));
			UTF_8menu.addActionListener(event -> encoding = Charset.forName("UTF-8"));
			ACSIImenu.addActionListener(event -> encoding = Charset.forName("ACSII"));
			aboutencodingmenu.addActionListener(event -> available());

			automenu.addActionListener(event -> setLineWarp());

			statemenu.addActionListener(event -> statepublish());
			fontmenu.addActionListener(event -> choosefont());

			javamenu.addActionListener(event -> {
				mode = Mode.Java;
				encodingmenu.setEnabled(true);
			});
			nativemenu.addActionListener(event -> {
				mode = Mode.Native;
				encodingmenu.setEnabled(false);
			});

			helpmenu.addActionListener(event -> JOptionPane.showMessageDialog(stars,
					"\u5FEB\u522B\u8FF7\u604B\u54E5,\u8D81\u54E5\u8FD8\u4E0D\u662F\u4F20\u8BF4.\n"
					+ "Tip:\u7F16\u7801\u8F6C\u6362\u4E0D\u4E00\u5B9A100%\u51C6\u786E",
					"\u5E2E\u52A9", JOptionPane.DEFAULT_OPTION));
			About.addActionListener(event -> JOptionPane.showMessageDialog(stars,
					"\u56E0\u8BEF\u5220\u6E90\u7801\u4E00\u6012\u4E4B\u4E0B\u91CD\u5199\u7684\u7248\u672C.\n"
					+ "\u4FEE\u8BA2\u4E86\u8BB8\u591ABug.\u65B0\u52A0\u4E86\u4E00\u4E9B\u529F\u80FD.\n"
					+ "\u6B22\u8FCE\u628Aerr.log\u53D1\u9001\u81F3:\n"
					+ "yuli10124@outlook.com\n\u795D\t\u5B89\u597D.",
					"\u5173\u4E8EStars", JOptionPane.DEFAULT_OPTION));
		});

		var savepreferences = new Timer(10000, event -> saveini() );
		
		savepreferences.start();

		
	}

	private void loadini() {
		
		x = preferences.getInt("x", 300);
		y = preferences.getInt("y", 300);
		width = preferences.getInt("width", 600);
		height = preferences.getInt("height", 420);
		
		String path = preferences.get("LastFilePath", null);
		errlog.info(String.valueOf(x));
		errlog.info(String.valueOf(y));
		errlog.info(String.valueOf(width));
		errlog.info(String.valueOf(height));
		
		if(path == null) {
			newfile();
			return;
		}
		file = new File(path);
		non_openfile();
		
	}

	private void saveini() {
		
		preferences.putInt("x", stars.getLocation().x);
		preferences.putInt("y", stars.getLocation().y);
		preferences.putInt("width", stars.getWidth());
		preferences.putInt("height", stars.getHeight());
		if(file != null)
			preferences.put("LasFilePath", file.getAbsolutePath());
		preferences.put("Egg", Stars.class.getName());
		
		errlog.info(String.valueOf(x));
		errlog.info(String.valueOf(y));
		errlog.info(String.valueOf(width));
		errlog.info(String.valueOf(height));
		
	}

	private void newfile() {
		stars.setTitle("new - Star");
		file = null;
		Text.setText(null);
	}

	private void openfile() {
		int result = getfile.showOpenDialog(stars);
		if (result == JFileChooser.APPROVE_OPTION)
			file = getfile.getSelectedFile();
		else
			return;
		if (file.canRead()) {
			ReadTask task = new ReadTask();
			task.execute();
			stars.setTitle(file.getAbsolutePath() + " - Stars");
			now = Flag.Opened;
		} else
			JOptionPane.showMessageDialog(stars,
					"\u8BE5\u6587\u4EF6\u4E0D\u652F\u6301\u8BE5\u64CD\u4F5C!"
					+ "(\u662F\u5426\u88AB\u5176\u5B83\u8FDB\u7A0B\u9501\u5B9A?)");
	}

	private void non_openfile() {
		ReadTask task = new ReadTask();
		task.execute();
		stars.setTitle(file.getAbsolutePath() + " - Stars");
		now = Flag.Opened;
	}

	private void savefile() {
		if (file == null) {
			int result = getfile.showOpenDialog(stars);
			if (result == JFileChooser.APPROVE_OPTION)
				file = getfile.getSelectedFile();
			if (file.canWrite()) {
				WriteTask task = new WriteTask();
				task.execute();
				stars.setTitle(file.getAbsolutePath() + " - Stars");
				now = Flag.Saved;
			} else
				JOptionPane.showMessageDialog(stars,
						"\u8BE5\u6587\u4EF6\u4E0D\u652F\u6301\u8BE5\u64CD\u4F5C!"
						+ "(\u662F\u5426\u88AB\u5176\u5B83\u8FDB\u7A0B\u9501\u5B9A?)");
		}
	}


	private void saveasfile() {
		int result = getfile.showSaveDialog(stars);
		if (result == JFileChooser.APPROVE_OPTION)
			file = getfile.getSelectedFile();
		else
			return;
		if (file.canWrite()) {
			WriteTask task = new WriteTask();
			task.execute();
			stars.setTitle(file.getAbsolutePath() + " - Stars");
			now = Flag.Saved;
		} else
			JOptionPane.showMessageDialog(stars,
					"\u8BE5\u6587\u4EF6\u4E0D\u652F\u6301\u8BE5\u64CD\u4F5C!"
					+ "(\u662F\u5426\u88AB\u5176\u5B83\u8FDB\u7A0B\u9501\u5B9A?)");
	}


	private void closingdo() {
		saveini();
		//filesave();
		switch (now) {
		case New:
			System.exit(0);
			break;
		case Changed:
			if (file == null) {
				int result = JOptionPane.showConfirmDialog(stars,
					"\u662F\u5426\u4FDD\u5B58\u81F3\u65E0\u6807\u9898.txt?",
					"\u63D0\u793A",
					JOptionPane.YES_NO_CANCEL_OPTION);
				if (result == JOptionPane.OK_OPTION) {
					file = new File("." + File.separator + "\u65E0\u6807\u9898.txt");
					savefile();
					System.exit(0);
				} else
					System.exit(0);
			} else {
				int result = JOptionPane.showConfirmDialog(stars,
					"\u662F\u5426\u4FDD\u5B58\u81F3" + file.getAbsolutePath() + "?",
					"\u63D0\u793A",
					JOptionPane.YES_NO_CANCEL_OPTION);
				if (result == JOptionPane.OK_OPTION) {
					savefile();
					System.exit(0);
				} else
					System.exit(0);
			}
			break;
		case Opened:
			System.exit(0);
			break;
		case Saved:
			System.exit(0);
			break;
		default:
			System.exit(0);
			break;
		}
	}


	private void statepublish() {
		if (file != null && now != Flag.New) {
			staus.setText(osname + " | " + "File Size(bytes):" + file.length() + " | " + (file.getAbsolutePath()) + " | "
					+ encoding.toString());
			staus.setBorder(BorderFactory.createEtchedBorder(EtchedBorder.LOWERED));
			if (!state) {
				stars.add(staus, BorderLayout.SOUTH);
				stars.setSize(stars.getWidth(), stars.getHeight() + 20);
				state = true;
			} else {
				stars.remove(staus);
				stars.repaint();
				state = false;
			}
		} else if (now == Flag.New)
			staus.setText("Not open a file." + " | " + encoding);
		else
			return;
	}


	private void setLineWarp() {
		if(Text.getLineWrap())
			Text.setLineWrap(false);
		Text.setLineWrap(true);
	}


	private void choosefont() {
		choosefont = new MQFontChooser();
		int result = choosefont.showFontDialog(stars);
		if (result == MQFontChooser.APPROVE_OPTION) {
			stars.setFont(choosefont.getSelectFont());
			menu.setFont(choosefont.getSelectFont());
			Text.setFont(choosefont.getSelectFont());
		}
	}


	private void available() {
		try {
			var message = new StringBuilder();
			SortedMap<String, Charset> map = Charset.availableCharsets();
			for (String alias : map.keySet())
				message.append(alias).append("\n");
			File charset = new File("." + File.separator + "charset.txt");
			if (charset.exists())
				charset.createNewFile();
			@SuppressWarnings("resource")
			BufferedWriter out = new BufferedWriter(new FileWriter(charset, encoding));
			out.write(message.toString());
			out.close();
			JOptionPane.showMessageDialog(stars, "\u652F\u6301\u7684\u7F16\u7801\u5982\u4E0B:\u4FDD\u5B58charset.txt");
		} catch (Exception e) {
			errlog.finest(e.toString());
		}
	}
	
	
	private class ProgressData{
		
		@SuppressWarnings("unused")
		public int linenumber;
		public String line;
		
	}
	
	private class ReadTask extends SwingWorker<String, ProgressData> {
		
		private final StringBuilder text = new StringBuilder();
		
		
		@Override
		protected String doInBackground() throws IOException{
			Text.setEditable(false);
			try(var in = new Scanner(new BufferedInputStream(new FileInputStream(file)), encoding)){
				while(in.hasNextLine()) {
					int lineNum = 0;
					String line = in.nextLine();
					lineNum++;
					text.append(line).append("\n");
					ProgressData data = new ProgressData();
					data.line = line;
					data.linenumber = lineNum;
					super.publish(data);
				}
			}
			
			return text.toString();
		}
		
		@SuppressWarnings("unused")
		public void process(List<ProgressData> data) {
			var builder = new StringBuilder();
			for(var d : data)
				builder.append(d.line).append("\n");
			Text.append(builder.toString());
		}
		
		@Override
		public void done() {
			try {
				Text.setText(get());
				Text.setEditable(true);
				message = osname + " | " + "File Size(bytes):" + file.length() + 
						" | " + (file.getAbsolutePath()) + " | " + encoding.toString();
				staus.setText(message);
			} catch(Exception e) {
				JOptionPane.showMessageDialog(stars, e.toString());
			}
		}
		
		
		/*
		@Override
		protected String doInBackground() throws Exception {
			if(file.length() >= 100 * _1MB)
				JOptionPane.showMessageDialog(stars, "File length(bytes) is too large.Can't open it.");
			message = osname + " | " + "File Size(bytes):" + file.length() + 
					" | " + (file.getAbsolutePath()) + " | " + encoding.toString();
			if (mode == Mode.Java) {
				SwingUtilities.invokeLater(() -> {
					Text.setEditable(false);
					editmenu.setEnabled(false);
				});
				return BinaryFileIO.read(file, encoding);	
			}
			
			try {
				return open(file.getAbsolutePath());
			} catch (Exception e) {
				errlog.finest(e.toString());
			}
			
			return null;
		}

		@Override
		public synchronized void done() {
			try {
				Text.setEditable(true);
				editmenu.setEnabled(true);
				Text.setText(get());
				staus.setText(message);
			} catch (InterruptedException | ExecutionException e) {
				errlog.finest(e.toString());
			}
		}
			*/
	}

	private class WriteTask extends SwingWorker<Void, Void> {
		private String text = null;

		@Override
		protected synchronized Void doInBackground() throws Exception {
			if (mode == Mode.Java) {
				SwingUtilities.invokeAndWait(() -> {
					text = Text.getText();
					Text.setEditable(false);
					editmenu.setEnabled(false);
				});
				BinaryFileIO.write(file, encoding, text);
			} else
				save(file.getAbsolutePath(), Text.getText());
			return null;
		}

		@Override
		public synchronized void done() {
			Text.setEditable(true);
			editmenu.setEnabled(true);
			staus.setText(osname + " | " + "File Size(bytes):" + file.length() + 
					" | " + (file.getAbsolutePath()) + " | "
					+ encoding.toString());
		}
	}

	@Override
	public String toString() {
		return message;
	}

	private void Search() {
		SwingUtilities.invokeLater(searchtask);
	}
	
	private void initSreachTask() {
		searchtask = () -> {
			final JDialog findDialog = new JDialog(stars, "\u641c\u7d22\u4e0e\u66ff\u6362", false);
			Container con = findDialog.getContentPane();
			con.setLayout(new FlowLayout(FlowLayout.LEFT));
			JLabel searchContentLabel = new JLabel("\u67e5\u627e\u5185\u5bb9(N):");
			JLabel replaceContentLabel = new JLabel("\u66ff\u6362\u4e3a(P):");
			final JTextField findText = new JTextField(22);
			final JTextField replaceText = new JTextField(22);
			final JCheckBox matchcase = new JCheckBox("\u533a\u5206\u5927\u5c0f\u5199");
			ButtonGroup bGroup = new ButtonGroup();
			final JRadioButton up = new JRadioButton("\u5411\u4e0a\u67e5\u627e(U)");
			final JRadioButton down = new JRadioButton("\u5411\u4e0b\u67e5\u627e(D)");
			down.setSelected(true);
			bGroup.add(up);
			bGroup.add(down);
			JButton searchNext = new JButton("\u67e5\u627e\u4e0b\u4e00\u4e2a(F)");
			JButton replace = new JButton("\u66ff\u6362(R)");
			final JButton replaceAll = new JButton("\u5168\u90e8\u66ff\u6362(A)");
			searchNext.setPreferredSize(new Dimension(110, 22));
			replace.setPreferredSize(new Dimension(110, 22));
			replaceAll.setPreferredSize(new Dimension(110, 22));

			replace.addActionListener(event -> {
				now = Flag.Changed;
				if (replaceText.getText().length() == 0 && Text.getSelectedText() != null)
					Text.replaceSelection("");
				if (replaceText.getText().length() > 0 && Text.getSelectedText() != null)
					Text.replaceSelection(replaceText.getText());
			});


			replaceAll.addActionListener(event -> {
				now = Flag.Changed;
				Text.setCaretPosition(0);
				int a = 0;
				int b = 0;
				int replaceCount = 0;

				if (findText.getText().length() == 0) {
					JOptionPane.showMessageDialog(findDialog, "\u8bf7\u586b\u5199\u67e5\u627e\u5185\u5bb9!", "\u63d0\u793a", JOptionPane.WARNING_MESSAGE);
					findText.requestFocus(true);
					return;
				}
				while (a > -1) {

					int FindStartPos = Text.getCaretPosition();
					String str1, str2, str3, str4, strA, strB;
					str1 = Text.getText();
					str2 = str1.toLowerCase();
					str3 = findText.getText();
					str4 = str3.toLowerCase();

					if (matchcase.isSelected()) {
						strA = str1;
						strB = str3;
					} else {
						strA = str2;
						strB = str4;
					}

					if (up.isSelected()) {
						if (Text.getSelectedText() == null)
							a = strA.lastIndexOf(strB, FindStartPos - 1);
						else
							a = strA.lastIndexOf(strB, FindStartPos - findText.getText().length() - 1);
					} else if (down.isSelected())
						if (Text.getSelectedText() == null)
							a = strA.indexOf(strB, FindStartPos);
						else
							a = strA.indexOf(strB, FindStartPos - findText.getText().length() + 1);

					if (a > -1) {
						if (up.isSelected()) {
							Text.setCaretPosition(a);
							b = findText.getText().length();
							Text.select(a, a + b);
						} else if (down.isSelected()) {
							Text.setCaretPosition(a);
							b = findText.getText().length();
							Text.select(a, a + b);
						}
					} else if (replaceCount == 0)
						JOptionPane.showMessageDialog(findDialog, "\u627e\u4e0d\u5230\u67e5\u627e\u7684\u5185\u5bb9!", "Stars", JOptionPane.INFORMATION_MESSAGE);
					else
						JOptionPane.showMessageDialog(findDialog, "\u6210\u529f\u66ff\u6362" + replaceCount + "\u4e2a\u5339\u914d\u5185\u5bb9!", "\u66ff\u6362\u6210\u529f",
								JOptionPane.INFORMATION_MESSAGE);
					if (replaceText.getText().length() == 0 && Text.getSelectedText() != null) {
						Text.replaceSelection("");
						replaceCount++;
					}
					if (replaceText.getText().length() > 0 && Text.getSelectedText() != null) {
						Text.replaceSelection(replaceText.getText());
						replaceCount++;
					}
				}
			});

			searchNext.addActionListener(event -> {
				int a = 0, b = 0;
				int FindStartPos = Text.getCaretPosition();
				String str1, str2, str3, str4, strA, strB;
				str1 = Text.getText();
				str2 = str1.toLowerCase();
				str3 = findText.getText();
				str4 = str3.toLowerCase();
				if (matchcase.isSelected()) {
					strA = str1;
					strB = str3;
				} else {
					strA = str2;
					strB = str4;
				}	

				if (up.isSelected()) {
					if (Text.getSelectedText() == null)
						a = strA.lastIndexOf(strB, FindStartPos - 1);
					else
						a = strA.lastIndexOf(strB, FindStartPos - findText.getText().length() - 1);
				} else if (down.isSelected())
					if (Text.getSelectedText() == null)
						a = strA.indexOf(strB, FindStartPos);
					else
						a = strA.indexOf(strB, FindStartPos - findText.getText().length() + 1);
				if (a > -1) {
					if (up.isSelected()) {
						Text.setCaretPosition(a);
						b = findText.getText().length();
						Text.select(a, a + b);
					} else if (down.isSelected()) {
						Text.setCaretPosition(a);
						b = findText.getText().length();
						Text.select(a, a + b);
					}
				} else
					JOptionPane.showMessageDialog(stars, "\u627e\u4e0d\u5230\u6307\u5b9a\u5185\u5bb9!", "Stars", JOptionPane.INFORMATION_MESSAGE);
			});
			JButton cancel = new JButton("取消");
			cancel.setPreferredSize(new Dimension(110, 22));
			cancel.addActionListener(e -> findDialog.dispose());

			JPanel bottomPanel = new JPanel();
			JPanel centerPanel = new JPanel();
			JPanel topPanel = new JPanel();

			JPanel direction = new JPanel();
			direction.setBorder(BorderFactory.createTitledBorder("\u65b9\u5411"));
			direction.add(up);
			direction.add(down);
			direction.setPreferredSize(new Dimension(250, 120));
			JPanel replacePanel = new JPanel();
			replacePanel.setLayout(new GridLayout(2, 1));
			replacePanel.add(replace);
			replacePanel.add(replaceAll);

			topPanel.add(searchContentLabel);
			topPanel.add(findText);
			topPanel.add(searchNext);
			centerPanel.add(replaceContentLabel);
			centerPanel.add(replaceText);
			centerPanel.add(replacePanel);
			bottomPanel.add(matchcase);
			bottomPanel.add(direction);
			bottomPanel.add(cancel);
			con.add(topPanel);
			con.add(centerPanel);
			con.add(bottomPanel);

			findDialog.pack();
			findDialog.setVisible(true);
		};
	}
	

	private native String open(String filepath) throws IOError;

	private native void save(String filepath, String text) throws IOError;
	
	
	public String getFlag() {
		return now.toString();
	}


	@Retention(RetentionPolicy.CLASS)
	public @interface ByWithWind {
		String date() default "2022.8.15";
	}

}
